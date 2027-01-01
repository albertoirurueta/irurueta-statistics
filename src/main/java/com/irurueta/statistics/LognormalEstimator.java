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
 * Maximum likelihood estimator of a {@link LognormalDist}: the mean and standard deviation, dividing by the number of
 * samples, of their logarithms. It cannot be fitted if there are no samples, any of them is not positive, or all of
 * them are equal.
 */
final class LognormalEstimator implements DistributionEstimator<LognormalDist> {

    /**
     * Logarithm of the square root of two pi.
     */
    private static final double LOG_SQRT_TWO_PI = 0.5 * Math.log(2.0 * Math.PI);

    /**
     * {@inheritDoc}
     */
    @Override
    public DistributionType getType() {
        return DistributionType.LOGNORMAL;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<LognormalDist> estimate(final SampleSummary samples) {
        final var min = samples.min();
        // comparisons with NaN, obtained when there are no samples, are false
        if (!(min > 0.0 && min < samples.max())) {
            return Optional.empty();
        }
        final var count = (double) samples.getCount();
        final var mu = samples.sum(x -> Math.log(x) / count);
        final var variance = samples.sum(x -> {
            final var diff = Math.log(x) - mu;
            return diff * diff / count;
        });
        // different samples can have equal logarithms
        return variance > 0.0 ? Optional.of(new LognormalDist(mu, Math.sqrt(variance))) : Optional.empty();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double logP(final double x, final LognormalDist distribution) {
        if (!(x > 0.0) || x == Double.POSITIVE_INFINITY) {
            return Double.NEGATIVE_INFINITY;
        }
        final var sig = distribution.getSig();
        final var logX = Math.log(x);
        final var z = (logX - distribution.getMu()) / sig;
        return -0.5 * z * z - logX - Math.log(sig) - LOG_SQRT_TWO_PI;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double cdf(final double x, final LognormalDist distribution) {
        return distribution.cdf(x);
    }
}
