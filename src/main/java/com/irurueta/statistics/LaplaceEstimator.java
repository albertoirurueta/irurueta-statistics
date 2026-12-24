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
 * Maximum likelihood estimator of a {@link LaplaceDist}: the location is the median of the samples, and the scale is
 * their mean absolute deviation from it. It cannot be fitted if there are no samples, all of them are equal, or the
 * deviation is not finite.
 */
final class LaplaceEstimator implements DistributionEstimator<LaplaceDist> {

    /**
     * Logarithm of two.
     */
    private static final double LOG_TWO = Math.log(2.0);

    /**
     * {@inheritDoc}
     */
    @Override
    public DistributionType getType() {
        return DistributionType.LAPLACE;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<LaplaceDist> estimate(final SampleSummary samples) {
        final var mu = samples.median();
        final var count = (double) samples.getCount();
        // each deviation is divided by the count so that the sum cannot overflow
        final var b = samples.sum(x -> Math.abs(x - mu) / count);
        // comparisons with NaN, obtained when there are no samples, are false
        return b > 0.0 && Double.isFinite(b) && Double.isFinite(mu)
                ? Optional.of(new LaplaceDist(mu, b)) : Optional.empty();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double logP(final double x, final LaplaceDist distribution) {
        if (Double.isNaN(x)) {
            return Double.NEGATIVE_INFINITY;
        }
        final var b = distribution.getB();
        return -Math.abs(x - distribution.getMu()) / b - Math.log(b) - LOG_TWO;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double cdf(final double x, final LaplaceDist distribution) {
        return distribution.cdf(x);
    }
}
