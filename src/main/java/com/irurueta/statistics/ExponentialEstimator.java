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
 * Maximum likelihood estimator of an {@link ExponentialDist}: its rate is the inverse of the mean of the samples. It
 * cannot be fitted if there are no samples, any of them is negative, or the inverse of their mean is not finite, as
 * when all of them are zero.
 */
final class ExponentialEstimator implements DistributionEstimator<ExponentialDist> {

    /**
     * {@inheritDoc}
     */
    @Override
    public DistributionType getType() {
        return DistributionType.EXPONENTIAL;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<ExponentialDist> estimate(final SampleSummary samples) {
        // comparisons with NaN, obtained when there are no samples, are false
        if (!(samples.min() >= 0.0)) {
            return Optional.empty();
        }
        final var beta = 1.0 / samples.mean();
        return beta > 0.0 && Double.isFinite(beta) ? Optional.of(new ExponentialDist(beta)) : Optional.empty();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double logP(final double x, final ExponentialDist distribution) {
        if (!(x >= 0.0)) {
            return Double.NEGATIVE_INFINITY;
        }
        final var beta = distribution.getBeta();
        return Math.log(beta) - beta * x;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double cdf(final double x, final ExponentialDist distribution) {
        return distribution.cdf(x);
    }
}
