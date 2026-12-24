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
 * Maximum likelihood estimator of {@link PoissonDist}: the estimate of {@code lambda} is the mean of the samples.
 * <p>
 * Samples cannot be fitted if there are none, any of them is negative, or all of them are 0.
 * </p>
 */
final class PoissonEstimator implements DistributionEstimator<PoissonDist> {

    /**
     * {@inheritDoc}
     */
    @Override
    public DistributionType getType() {
        return DistributionType.POISSON;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<PoissonDist> estimate(final SampleSummary samples) {
        // the minimum of an empty summary is NaN
        if (!(samples.min() >= 0.0)) {
            return Optional.empty();
        }
        final var lambda = samples.mean();
        return lambda > 0.0 && Double.isFinite(lambda) ? Optional.of(new PoissonDist(lambda)) : Optional.empty();
    }

    /**
     * {@inheritDoc}
     * <p>
     * Non-integer points, such as the merged points of a summary, are evaluated using the gamma function.
     * </p>
     */
    @Override
    public double logP(final double x, final PoissonDist distribution) {
        if (!(x >= 0.0 && x < Double.POSITIVE_INFINITY)) {
            return Double.NEGATIVE_INFINITY;
        }
        final var lambda = distribution.getLambda();
        return x * Math.log(lambda) - lambda - Gamma.gammln(x + 1.0);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Non-integer points are rounded down.
     * </p>
     */
    @Override
    public double cdf(final double x, final PoissonDist distribution) throws MaxIterationsExceededException {
        return distribution.cdf((int) Math.floor(x));
    }
}
