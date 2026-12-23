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
 * Estimator of a {@link KSDist}, which has no parameters, so there is nothing to estimate. It cannot be fitted if there
 * are no samples or any of them is not positive.
 * <p>
 * The logarithm of the density takes the leading term of each of the series of {@link KSDist#pdfks(double)} out of the
 * sum, so that it stays finite where the density underflows.
 */
final class KolmogorovSmirnovEstimator implements DistributionEstimator<KSDist> {

    /**
     * Point from which the series for large arguments is used, as in {@link KSDist}.
     */
    private static final double SERIES_THRESHOLD = 1.18;

    /**
     * Number of terms of each series, as in {@link KSDist}.
     */
    private static final int SERIES_TERMS = 5;

    /**
     * Factor of the exponents of the series for small arguments.
     */
    private static final double EXPONENT_FACTOR = Math.PI * Math.PI / 8.0;

    /**
     * Logarithm of the square root of two pi.
     */
    private static final double LOG_SQRT_TWO_PI = 0.5 * Math.log(2.0 * Math.PI);

    /**
     * Logarithm of two.
     */
    private static final double LOG_TWO = Math.log(2.0);

    /**
     * Logarithm of the factor of the density series for large arguments.
     */
    private static final double LOG_EIGHT = Math.log(8.0);

    /**
     * {@inheritDoc}
     */
    @Override
    public DistributionType getType() {
        return DistributionType.KOLMOGOROV_SMIRNOV;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<KSDist> estimate(final SampleSummary samples) {
        // comparisons with NaN, obtained when there are no samples, are false
        return samples.min() > 0.0 ? Optional.of(new KSDist()) : Optional.empty();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double logP(final double x, final KSDist distribution) {
        if (!(x > 0.0)) {
            return Double.NEGATIVE_INFINITY;
        }
        return x < SERIES_THRESHOLD ? smallLogDensity(x) : largeLogDensity(x);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double cdf(final double x, final KSDist distribution) {
        return distribution.cdf(x);
    }

    /**
     * Logarithm of the density obtained from the series for small arguments, taking its first term out of the sum.
     *
     * @param x point to be evaluated, positive.
     * @return logarithm of the density, negative infinity if it cannot be represented.
     */
    private static double smallLogDensity(final double x) {
        final var w = EXPONENT_FACTOR / (x * x);
        if (Double.isInfinite(w)) {
            return Double.NEGATIVE_INFINITY;
        }
        var tail = 0.0;
        for (var k = 2; k <= SERIES_TERMS; k++) {
            final var odd = 2.0 * k - 1.0;
            final var square = odd * odd;
            final var exponential = Math.exp(-(square - 1.0) * w);
            // a huge w would otherwise give the product of zero and infinity
            if (exponential > 0.0) {
                tail += exponential * (2.0 * square * w - 1.0);
            }
        }
        // the logarithm of the first term, 2 w - 1, is split so that it cannot overflow
        return LOG_SQRT_TWO_PI - 2.0 * Math.log(x) - w + LOG_TWO + Math.log(w - 0.5)
                + Math.log1p(tail / (2.0 * w - 1.0));
    }

    /**
     * Logarithm of the density obtained from the series for large arguments, taking its first term out of the sum.
     *
     * @param x point to be evaluated.
     * @return logarithm of the density, negative infinity if it cannot be represented.
     */
    private static double largeLogDensity(final double x) {
        final var square = x * x;
        if (Double.isInfinite(square)) {
            return Double.NEGATIVE_INFINITY;
        }
        var tail = 0.0;
        var sign = -1.0;
        for (var k = 2; k <= SERIES_TERMS; k++) {
            tail += sign * k * k * Math.exp(-2.0 * (k * k - 1.0) * square);
            sign = -sign;
        }
        return LOG_EIGHT + Math.log(x) - 2.0 * square + Math.log1p(tail);
    }
}
