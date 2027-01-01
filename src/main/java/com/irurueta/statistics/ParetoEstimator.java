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
 * Maximum likelihood estimator of a {@link ParetoDist}: its minimum value is the smallest sample, and its shape is the
 * inverse of the mean logarithm of the ratios between the samples and that minimum. It cannot be fitted if there are
 * no samples, any of them is not positive, or all of them are equal.
 */
final class ParetoEstimator implements DistributionEstimator<ParetoDist> {

    /**
     * {@inheritDoc}
     */
    @Override
    public DistributionType getType() {
        return DistributionType.PARETO;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<ParetoDist> estimate(final SampleSummary samples) {
        final var xm = samples.min();
        // comparisons with NaN, obtained when there are no samples, are false
        if (!(xm > 0.0)) {
            return Optional.empty();
        }
        final var count = (double) samples.getCount();
        final var alpha = 1.0 / samples.sum(x -> logRatio(x, xm) / count);
        return alpha > 0.0 && Double.isFinite(alpha) ? Optional.of(new ParetoDist(xm, alpha)) : Optional.empty();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double logP(final double x, final ParetoDist distribution) {
        final var xm = distribution.getXm();
        if (!(x >= xm) || x == Double.POSITIVE_INFINITY) {
            return Double.NEGATIVE_INFINITY;
        }
        final var alpha = distribution.getAlpha();
        return Math.log(alpha) - alpha * logRatio(x, xm) - Math.log(x);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double cdf(final double x, final ParetoDist distribution) {
        return distribution.cdf(x);
    }

    /**
     * Computes the logarithm of the ratio between a value and the minimum value, accurately when both are close.
     *
     * @param x  value, not lower than the minimum one.
     * @param xm minimum value, positive.
     * @return logarithm of {@code x / xm}.
     */
    private static double logRatio(final double x, final double xm) {
        final var result = Math.log1p((x - xm) / xm);
        // the quotient overflows when x and xm differ in too many orders of magnitude
        return Double.isInfinite(result) ? Math.log(x) - Math.log(xm) : result;
    }
}
