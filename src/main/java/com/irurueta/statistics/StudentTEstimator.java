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

import java.util.Optional;

/**
 * Maximum likelihood estimator of {@link StudentTDist}, found numerically on standardized samples.
 * <p>
 * The likelihood is unbounded for small degrees of freedom: a location at a value repeated {@code m} times out of
 * {@code n}, with a scale tending to zero, raises it without limit when {@code nu < m / (n - m)}. For this reason the
 * degrees of freedom are restricted to {@code [max(0.1, 2 / (n - 1), 2 m / (n - m)), 1e6]}, and no estimate exists
 * when that range is empty. An estimate on either end of the range is not an unrestricted maximum; in particular,
 * {@code nu = 1e6} means that the samples are not distinguishable from normal ones.
 */
final class StudentTEstimator implements DistributionEstimator<StudentTDist> {

    /**
     * Smallest degrees of freedom ever estimated.
     */
    private static final double MIN_NU = 0.1;

    /**
     * Largest degrees of freedom ever estimated.
     */
    private static final double MAX_NU = 1e6;

    /**
     * Degrees of freedom of the starting points.
     */
    private static final double[] START_NU = {1.0, 5.0, 30.0};

    /**
     * Scales of standardized samples of the starting points, matching their interquartile range.
     */
    private static final double[] START_SCALE = {0.5, 0.69, 0.73};

    /**
     * Initial displacements of location, logarithm of the scale and transformed degrees of freedom.
     */
    private static final double[] STEP = {0.25, 0.25, 0.1};

    /**
     * Factor of one half.
     */
    private static final double HALF = 0.5;

    /**
     * {@inheritDoc}
     */
    @Override
    public DistributionType getType() {
        return DistributionType.STUDENT_T;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<StudentTDist> estimate(final SampleSummary samples) throws MaxIterationsExceededException {
        final var standardized = StandardizedSamples.of(samples);
        if (standardized.isEmpty()) {
            return Optional.empty();
        }
        final var n = (double) samples.getCount();
        final var m = (double) samples.maxWeight();
        final var lowerNu = Math.max(MIN_NU, Math.max(2.0 / (n - 1.0), 2.0 * m / (n - m)));
        if (!(lowerNu <= MAX_NU)) {
            return Optional.empty();
        }

        // the degrees of freedom are searched as u = ln(1 + 1 / nu), which behaves as 1 / nu for large values,
        // where the likelihood is flat in nu, and as -ln(nu) for small ones
        final var minU = Math.log1p(1.0 / MAX_NU);
        final var maxU = Math.log1p(1.0 / lowerNu);
        final var data = standardized.get();
        final var starts = new double[START_NU.length][];
        for (var i = 0; i < starts.length; i++) {
            final var u = Math.clamp(Math.log1p(1.0 / START_NU[i]), minU, maxU);
            starts[i] = new double[]{0.0, Math.log(START_SCALE[i]), u};
        }
        final var solution = LikelihoodMinimizer.minimize(
                v -> {
                    final var u = Math.clamp(v[2], minU, maxU);
                    final var excess = v[2] - u;
                    final var nu = 1.0 / Math.expm1(u);
                    final var scale = Math.exp(v[1]);
                    final var tails = data.mean(z -> log1pRatio((z - v[0]) / scale, nu));
                    return v[1] - logNormalization(nu) + HALF * (nu + 1.0) * tails + excess * excess;
                },
                STEP, starts);

        final var nu = Math.clamp(1.0 / Math.expm1(Math.clamp(solution[2], minU, maxU)), lowerNu, MAX_NU);
        final var mu = data.location(solution[0]);
        final var sig = data.scale(Math.exp(solution[1]));
        return Double.isFinite(mu) && sig > 0.0 && Double.isFinite(sig)
                ? Optional.of(new StudentTDist(nu, mu, sig)) : Optional.empty();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double logP(final double x, final StudentTDist distribution) {
        final var nu = distribution.getNu();
        final var sig = distribution.getSig();
        final var t = (x - distribution.getMu()) / sig;
        return logNormalization(nu) - HALF * (nu + 1.0) * log1pRatio(t, nu) - Math.log(sig);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double cdf(final double x, final StudentTDist distribution) throws MaxIterationsExceededException {
        return distribution.cdf(x);
    }

    /**
     * Computes the logarithm of the normalization of the density of unit scale.
     *
     * @param nu degrees of freedom.
     * @return logarithm of the density at the location.
     */
    private static double logNormalization(final double nu) {
        return -LogBeta.logBeta(HALF * nu, HALF) - HALF * Math.log(nu);
    }

    /**
     * Computes the logarithm of {@code 1 + t^2 / nu} without overflow.
     *
     * @param t  standardized value.
     * @param nu degrees of freedom.
     * @return logarithm of {@code 1 + t^2 / nu}.
     */
    private static double log1pRatio(final double t, final double nu) {
        final var r = Math.abs(t) / Math.sqrt(nu);
        if (r <= 1.0) {
            return Math.log1p(r * r);
        }
        final var inverse = 1.0 / r;
        return 2.0 * Math.log(r) + Math.log1p(inverse * inverse);
    }
}
