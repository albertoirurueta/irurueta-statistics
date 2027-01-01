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
 * Maximum likelihood estimator of {@link LogisticDist}, found numerically on standardized samples.
 */
final class LogisticEstimator implements DistributionEstimator<LogisticDist> {

    /**
     * Factor converting the standard deviation into the scale of the distribution.
     */
    private static final double SCALE_FACTOR = Math.sqrt(3.0) / Math.PI;

    /**
     * Starting scale of standardized samples.
     */
    private static final double START_SCALE = 0.5;

    /**
     * Initial displacement of the search.
     */
    private static final double STEP = 0.25;

    /**
     * {@inheritDoc}
     */
    @Override
    public DistributionType getType() {
        return DistributionType.LOGISTIC;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<LogisticDist> estimate(final SampleSummary samples) throws MaxIterationsExceededException {
        final var standardized = StandardizedSamples.of(samples);
        if (standardized.isEmpty()) {
            return Optional.empty();
        }

        // parameters are the location and the logarithm of the scale
        final var data = standardized.get();
        final var solution = LikelihoodMinimizer.minimize(
                v -> {
                    final var scale = Math.exp(v[1]);
                    return v[1] - data.mean(z -> logKernel((z - v[0]) / scale));
                },
                new double[]{STEP, STEP}, new double[]{0.0, Math.log(START_SCALE)});

        final var mu = data.location(solution[0]);
        final var sig = data.scale(Math.exp(solution[1])) / SCALE_FACTOR;
        return Double.isFinite(mu) && sig > 0.0 && Double.isFinite(sig)
                ? Optional.of(new LogisticDist(mu, sig)) : Optional.empty();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double logP(final double x, final LogisticDist distribution) {
        final var scale = SCALE_FACTOR * distribution.getSig();
        return logKernel((x - distribution.getMu()) / scale) - Math.log(scale);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double cdf(final double x, final LogisticDist distribution) {
        return distribution.cdf(x);
    }

    /**
     * Evaluates the logarithm of the density of the standard logistic distribution.
     *
     * @param t point to be evaluated.
     * @return logarithm of the density.
     */
    private static double logKernel(final double t) {
        final var u = Math.abs(t);
        return -u - 2.0 * Math.log1p(Math.exp(-u));
    }
}
