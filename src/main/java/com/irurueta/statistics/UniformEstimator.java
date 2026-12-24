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
 * Maximum likelihood estimator of a {@link UniformDist}: its limits are the minimum and maximum samples. It cannot be
 * fitted if there are no samples, all of them are equal, or the width of their range is not finite.
 */
final class UniformEstimator implements DistributionEstimator<UniformDist> {

    /**
     * {@inheritDoc}
     */
    @Override
    public DistributionType getType() {
        return DistributionType.UNIFORM;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<UniformDist> estimate(final SampleSummary samples) {
        final var a = samples.min();
        final var b = samples.max();
        // comparisons with NaN, obtained when there are no samples, are false
        return a < b && Double.isFinite(b - a) ? Optional.of(new UniformDist(a, b)) : Optional.empty();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double logP(final double x, final UniformDist distribution) {
        final var a = distribution.getA();
        final var b = distribution.getB();
        return x >= a && x <= b ? -Math.log(b - a) : Double.NEGATIVE_INFINITY;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double cdf(final double x, final UniformDist distribution) {
        return distribution.cdf(x);
    }
}
