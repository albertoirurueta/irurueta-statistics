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
 * Maximum likelihood estimator of {@link GeometricDist}: the estimate of the success probability is
 * {@code 1 / (1 + mean)}.
 * <p>
 * Samples cannot be fitted if there are none, any of them is negative, or all of them are 0, as the success
 * probability would be 1.
 * </p>
 */
final class GeometricEstimator implements DistributionEstimator<GeometricDist> {

    /**
     * {@inheritDoc}
     */
    @Override
    public DistributionType getType() {
        return DistributionType.GEOMETRIC;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<GeometricDist> estimate(final SampleSummary samples) {
        // the minimum of an empty summary is NaN
        if (!(samples.min() >= 0.0)) {
            return Optional.empty();
        }
        final var successProbability = 1.0 / (1.0 + samples.mean());
        return successProbability > 0.0 && successProbability < 1.0
                ? Optional.of(new GeometricDist(successProbability)) : Optional.empty();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double logP(final double x, final GeometricDist distribution) {
        if (!(x >= 0.0 && x < Double.POSITIVE_INFINITY)) {
            return Double.NEGATIVE_INFINITY;
        }
        final var successProbability = distribution.getSuccessProbability();
        return Math.log(successProbability) + x * Math.log1p(-successProbability);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Non-integer points are rounded down.
     * </p>
     */
    @Override
    public double cdf(final double x, final GeometricDist distribution) {
        return distribution.cdf((int) Math.floor(x));
    }
}
