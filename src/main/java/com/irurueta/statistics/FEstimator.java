/*
 * Copyright (C) 2026 Alberto Irurueta Carro (alberto@irurueta.com)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.irurueta.statistics;

import java.util.Arrays;
import java.util.Comparator;
import java.util.Optional;
import java.util.function.ToDoubleFunction;

/**
 * Maximum likelihood estimator of {@link FDist}, for positive samples, found numerically.
 * <p>
 * Both degrees of freedom are restricted to {@code [0.01, 1e6]}: an estimate on either end of the range is not an
 * unrestricted maximum.
 */
final class FEstimator implements DistributionEstimator<FDist> {

    /**
     * Smallest estimated degrees of freedom.
     */
    private static final double MIN_NU = 0.01;

    /**
     * Largest estimated degrees of freedom.
     */
    private static final double MAX_NU = 1e6;

    /**
     * Smallest value of the transformed degrees of freedom.
     */
    private static final double MIN_U = Math.log1p(1.0 / MAX_NU);

    /**
     * Largest value of the transformed degrees of freedom.
     */
    private static final double MAX_U = Math.log1p(1.0 / MIN_NU);

    /**
     * First degrees of freedom of the candidate starting points.
     */
    private static final double[] START_NU1 = {1.0, 5.0, 50.0};

    /**
     * Second degrees of freedom of the candidate starting points, besides the one given by the mean.
     */
    private static final double[] START_NU2 = {1.0, 10.0, 100.0};

    /**
     * Number of candidate starting points from which a search is made.
     */
    private static final int STARTS = 2;

    /**
     * Initial displacement of the search.
     */
    private static final double STEP = 0.1;

    /**
     * Factor of one half.
     */
    private static final double HALF = 0.5;

    /**
     * {@inheritDoc}
     */
    @Override
    public DistributionType getType() {
        return DistributionType.F;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<FDist> estimate(final SampleSummary samples) throws MaxIterationsExceededException {
        if (samples.getCount() == 0 || !(samples.min() > 0.0) || samples.min() == samples.max()) {
            return Optional.empty();
        }

        final var logs = new double[samples.size()];
        final var fractions = new double[logs.length];
        final var count = (double) samples.getCount();
        var sum = 0.0;
        for (var i = 0; i < logs.length; i++) {
            logs[i] = Math.log(samples.value(i));
            fractions[i] = samples.weight(i) / count;
            sum += fractions[i] * logs[i];
        }
        final var meanLog = sum;

        // parameters are u = ln(1 + 1 / nu), which behaves as 1 / nu for large degrees of freedom, where the
        // likelihood is flat in nu, and as -ln(nu) for small ones
        final ToDoubleFunction<double[]> objective = v -> {
            final var u1 = Math.clamp(v[0], MIN_U, MAX_U);
            final var u2 = Math.clamp(v[1], MIN_U, MAX_U);
            final var a = HALF / Math.expm1(u1);
            final var b = HALF / Math.expm1(u2);
            final var logRatio = Math.log(a / b);
            var tail = 0.0;
            for (var i = 0; i < logs.length; i++) {
                tail += fractions[i] * softplus(logRatio + logs[i]);
            }
            return LogBeta.logBeta(a, b) - a * logRatio - (a - 1.0) * meanLog + (a + b) * tail
                    + (v[0] - u1) * (v[0] - u1) + (v[1] - u2) * (v[1] - u2);
        };

        final var solution = LikelihoodMinimizer.minimize(objective, new double[]{STEP, STEP},
                starts(samples.mean(), objective));

        final var nu1 = toNu(solution[0]);
        final var nu2 = toNu(solution[1]);
        return Double.isFinite(nu1) && Double.isFinite(nu2) ? Optional.of(new FDist(nu1, nu2)) : Optional.empty();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double logP(final double x, final FDist distribution) {
        final var nu1 = distribution.getNu1();
        final var a = HALF * nu1;
        final var b = HALF * distribution.getNu2();
        if (x < 0.0 || x == Double.POSITIVE_INFINITY || x == 0.0 && nu1 > 2.0) {
            return Double.NEGATIVE_INFINITY;
        }
        if (x == 0.0) {
            return nu1 < 2.0 ? Double.POSITIVE_INFINITY : 0.0;
        }
        final var logRatio = Math.log(a) - Math.log(b);
        final var logX = Math.log(x);
        return a * logRatio + (a - 1.0) * logX - (a + b) * softplus(logRatio + logX) - LogBeta.logBeta(a, b);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double cdf(final double x, final FDist distribution) throws MaxIterationsExceededException {
        return distribution.cdf(x);
    }

    /**
     * Chooses the most likely candidate starting points.
     *
     * @param mean      mean of the samples.
     * @param objective negative log likelihood.
     * @return starting points.
     */
    private static double[][] starts(final double mean, final ToDoubleFunction<double[]> objective) {
        // the mean of the distribution is nu2 / (nu2 - 2)
        final var momentNu2 = mean > 1.0 ? Math.clamp(2.0 * mean / (mean - 1.0), MIN_NU, MAX_NU) : MAX_NU;
        final var nu2 = Arrays.copyOf(START_NU2, START_NU2.length + 1);
        nu2[START_NU2.length] = momentNu2;

        final var candidates = new double[START_NU1.length * nu2.length][];
        var n = 0;
        for (final var first : START_NU1) {
            for (final var second : nu2) {
                candidates[n] = new double[]{Math.log1p(1.0 / first), Math.log1p(1.0 / second)};
                n++;
            }
        }
        Arrays.sort(candidates, Comparator.comparingDouble(objective));
        return Arrays.copyOf(candidates, STARTS);
    }

    /**
     * Converts a transformed parameter into degrees of freedom.
     *
     * @param u transformed parameter.
     * @return degrees of freedom, within the allowed range.
     */
    private static double toNu(final double u) {
        return Math.clamp(1.0 / Math.expm1(Math.clamp(u, MIN_U, MAX_U)), MIN_NU, MAX_NU);
    }

    /**
     * Computes {@code ln(1 + e^v)} without overflow.
     *
     * @param v exponent.
     * @return logarithm of one plus the exponential.
     */
    private static double softplus(final double v) {
        return Math.max(v, 0.0) + Math.log1p(Math.exp(-Math.abs(v)));
    }
}
