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
 * Maximum likelihood estimator of {@link BetaDist}, for samples strictly inside {@code (0, 1)}, found numerically.
 * <p>
 * No estimate is given when a parameter would exceed {@code 1e8} or be lower than {@code 1e-8}, which only happens
 * for almost degenerate samples.
 */
final class BetaEstimator implements DistributionEstimator<BetaDist> {

    /**
     * Largest absolute value of the logarithm of an estimated parameter.
     */
    private static final double MAX_LOG = Math.log(1e8);

    /**
     * Sum of parameters of the starting point when moments do not give one.
     */
    private static final double DEFAULT_SUM = 2.0;

    /**
     * Initial displacement of the search.
     */
    private static final double STEP = 0.5;

    /**
     * {@inheritDoc}
     */
    @Override
    public DistributionType getType() {
        return DistributionType.BETA;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<BetaDist> estimate(final SampleSummary samples) throws MaxIterationsExceededException {
        if (samples.getCount() == 0 || !(samples.min() > 0.0 && samples.max() < 1.0)
                || samples.min() == samples.max()) {
            return Optional.empty();
        }

        final var count = (double) samples.getCount();
        final var meanLog = samples.sum(Math::log) / count;
        final var meanLogComplement = samples.sum(x -> Math.log1p(-x)) / count;

        // method of moments
        final var mean = samples.mean();
        var sum = mean * (1.0 - mean) / samples.variance() - 1.0;
        if (!(sum > 0.0 && Double.isFinite(sum))) {
            sum = DEFAULT_SUM;
        }
        final var start = new double[]{
                Math.clamp(Math.log(mean * sum), -MAX_LOG, MAX_LOG),
                Math.clamp(Math.log((1.0 - mean) * sum), -MAX_LOG, MAX_LOG)};

        // parameters are the logarithms of alpha and beta
        final var solution = LikelihoodMinimizer.minimize(
                v -> {
                    final var u = Math.clamp(v[0], -MAX_LOG, MAX_LOG);
                    final var w = Math.clamp(v[1], -MAX_LOG, MAX_LOG);
                    final var alpha = Math.exp(u);
                    final var beta = Math.exp(w);
                    return LogBeta.logBeta(alpha, beta) - (alpha - 1.0) * meanLog - (beta - 1.0) * meanLogComplement
                            + (v[0] - u) * (v[0] - u) + (v[1] - w) * (v[1] - w);
                },
                new double[]{STEP, STEP}, start, new double[]{0.0, 0.0});

        if (!(Math.abs(solution[0]) < MAX_LOG && Math.abs(solution[1]) < MAX_LOG)) {
            return Optional.empty();
        }
        return Optional.of(new BetaDist(Math.exp(solution[0]), Math.exp(solution[1])));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double logP(final double x, final BetaDist distribution) {
        if (x < 0.0 || x > 1.0) {
            return Double.NEGATIVE_INFINITY;
        }
        final var alpha = distribution.getAlpha();
        final var beta = distribution.getBeta();
        // a unit exponent is skipped, since 0 times an infinite logarithm is NaN
        final var first = alpha == 1.0 ? 0.0 : (alpha - 1.0) * Math.log(x);
        final var second = beta == 1.0 ? 0.0 : (beta - 1.0) * Math.log1p(-x);
        return first + second - LogBeta.logBeta(alpha, beta);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double cdf(final double x, final BetaDist distribution) throws MaxIterationsExceededException {
        return distribution.cdf(x);
    }
}
