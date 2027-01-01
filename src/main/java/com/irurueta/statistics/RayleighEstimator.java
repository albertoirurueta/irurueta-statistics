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
 * Maximum likelihood estimator of a {@link RayleighDist}, whose squared scale is half the mean of the squared samples.
 * It cannot be fitted if there are no samples or any of them is not positive.
 */
final class RayleighEstimator implements DistributionEstimator<RayleighDist> {

    /**
     * {@inheritDoc}
     */
    @Override
    public DistributionType getType() {
        return DistributionType.RAYLEIGH;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<RayleighDist> estimate(final SampleSummary samples) {
        // comparisons with NaN, obtained when there are no samples, are false
        if (!(samples.min() > 0.0)) {
            return Optional.empty();
        }
        // samples are divided by their maximum so that their squares neither overflow nor underflow
        final var max = samples.max();
        final var count = (double) samples.getCount();
        final var meanSquare = samples.sum(x -> {
            final var ratio = x / max;
            return ratio * ratio / count;
        });
        final var sig = max * Math.sqrt(0.5 * meanSquare);
        return sig > 0.0 && Double.isFinite(sig) ? Optional.of(new RayleighDist(sig)) : Optional.empty();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double logP(final double x, final RayleighDist distribution) {
        if (!(x > 0.0) || x == Double.POSITIVE_INFINITY) {
            return Double.NEGATIVE_INFINITY;
        }
        final var sig = distribution.getSig();
        final var z = x / sig;
        // the logarithm of z is not used, because z can underflow
        return Math.log(x) - 2.0 * Math.log(sig) - 0.5 * z * z;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double cdf(final double x, final RayleighDist distribution) {
        return distribution.cdf(x);
    }
}
