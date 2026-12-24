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
 * Maximum likelihood estimator of a {@link NormalDist}: the mean of the samples, and the square root of their variance
 * divided by their number. It cannot be fitted if there are no samples, all of them are equal, or their variance is
 * not finite.
 */
final class NormalEstimator implements DistributionEstimator<NormalDist> {

    /**
     * Logarithm of the square root of two pi.
     */
    private static final double LOG_SQRT_TWO_PI = 0.5 * Math.log(2.0 * Math.PI);

    /**
     * {@inheritDoc}
     */
    @Override
    public DistributionType getType() {
        return DistributionType.NORMAL;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<NormalDist> estimate(final SampleSummary samples) {
        final var mean = samples.mean();
        final var variance = samples.variance();
        // comparisons with NaN, obtained when there are no samples, are false
        return variance > 0.0 && Double.isFinite(variance)
                ? Optional.of(new NormalDist(mean, Math.sqrt(variance))) : Optional.empty();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double logP(final double x, final NormalDist distribution) {
        if (Double.isNaN(x)) {
            return Double.NEGATIVE_INFINITY;
        }
        final var sig = distribution.getStandardDeviation();
        final var z = (x - distribution.getMean()) / sig;
        return -0.5 * z * z - Math.log(sig) - LOG_SQRT_TWO_PI;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double cdf(final double x, final NormalDist distribution) {
        return distribution.cdf(x);
    }
}
