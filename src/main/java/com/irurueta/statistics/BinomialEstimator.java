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
 * Maximum likelihood estimator of {@link BinomialDist}.
 * <p>
 * For a number of trials {@code n}, the likelihood is maximized by the success probability {@code mean / n}. The
 * estimate of {@code n} is the integer, not lower than the largest sample, maximizing the resulting profile
 * likelihood {@code L(n)}. It is the first one for which {@code L(n + 1) <= L(n)}, which is bracketed by doubling
 * the step from the largest sample and then found by bisection. The difference {@code ln L(n + 1) - ln L(n)} is
 * computed directly, in a form that does not lose precision for large {@code n}.
 * </p>
 * <p>
 * Samples cannot be fitted if:
 * </p>
 * <ul>
 *     <li>there are none, or any of them is negative;</li>
 *     <li>their variance is not smaller than their mean, as the likelihood has then no finite maximum (this includes
 *     samples that are all 0);</li>
 *     <li>all of them are equal, as the success probability would be 1;</li>
 *     <li>the estimate of {@code n} exceeds {@link Integer#MAX_VALUE}.</li>
 * </ul>
 */
final class BinomialEstimator implements DistributionEstimator<BinomialDist> {

    /**
     * Value from which {@code t ln(1 + 1 / t)} is differenced using its series expansion.
     */
    private static final double SERIES_THRESHOLD = 100.0;

    /**
     * Coefficient of the term of order 1 of the series {@code t ln(1 + 1 / t) = 1 - u/2 + u^2/3 - u^3/4 + u^4/5},
     * where {@code u = 1 / t}.
     */
    private static final double FIRST_COEFFICIENT = -1.0 / 2.0;

    /**
     * Coefficient of the term of order 2 of the series.
     */
    private static final double SECOND_COEFFICIENT = 1.0 / 3.0;

    /**
     * Coefficient of the term of order 3 of the series.
     */
    private static final double THIRD_COEFFICIENT = -1.0 / 4.0;

    /**
     * Coefficient of the term of order 4 of the series.
     */
    private static final double FOURTH_COEFFICIENT = 1.0 / 5.0;

    /**
     * {@inheritDoc}
     */
    @Override
    public DistributionType getType() {
        return DistributionType.BINOMIAL;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<BinomialDist> estimate(final SampleSummary samples) {
        // the minimum of an empty summary is NaN
        final var min = samples.min();
        final var max = samples.max();
        if (!(min >= 0.0 && min < max && max <= Integer.MAX_VALUE)) {
            return Optional.empty();
        }
        final var mean = samples.mean();
        if (!(samples.variance() < mean)) {
            return Optional.empty();
        }

        // bracket the first n at which the likelihood does not increase
        var low = (long) Math.ceil(max);
        var high = low;
        var step = 1L;
        while (increases(samples, mean, high)) {
            if (high == Integer.MAX_VALUE) {
                return Optional.empty();
            }
            low = high;
            high = Math.min(low + step, Integer.MAX_VALUE);
            step *= 2L;
        }
        // the likelihood increases at low, unless both ends are the largest sample
        while (high - low > 1L) {
            final var middle = (low + high) >>> 1;
            if (increases(samples, mean, middle)) {
                low = middle;
            } else {
                high = middle;
            }
        }

        final var n = (int) high;
        final var successProbability = mean / n;
        return successProbability > 0.0 && successProbability < 1.0
                ? Optional.of(new BinomialDist(n, successProbability)) : Optional.empty();
    }

    /**
     * {@inheritDoc}
     * <p>
     * Non-integer points, such as the merged points of a summary, are evaluated using the gamma function.
     * </p>
     */
    @Override
    public double logP(final double x, final BinomialDist distribution) {
        final var n = (double) distribution.getN();
        if (!(x >= 0.0 && x <= n)) {
            return Double.NEGATIVE_INFINITY;
        }
        final var successProbability = distribution.getSuccessProbability();
        return Gamma.gammln(n + 1.0) - Gamma.gammln(x + 1.0) - Gamma.gammln(n - x + 1.0)
                + x * Math.log(successProbability) + (n - x) * Math.log1p(-successProbability);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Non-integer points are rounded down.
     * </p>
     */
    @Override
    public double cdf(final double x, final BinomialDist distribution) throws MaxIterationsExceededException {
        return distribution.cdf((int) Math.floor(x));
    }

    /**
     * Indicates whether the profile log likelihood increases from {@code n} to {@code n + 1} trials. Being
     * {@code N} the number of samples, {@code m} their mean, {@code u = (m - x) / (n + 1 - m)} and
     * {@code g(t) = t ln(1 + 1 / t)}, the difference is {@code sum(u - ln(1 + u)) + N (g(n - m) - g(n))}, where the
     * terms {@code u}, whose sum is 0, are added to remove the first order error.
     *
     * @param samples samples.
     * @param mean    mean of the samples, lower than {@code n}.
     * @param n       number of trials, not lower than the largest sample.
     * @return true if the likelihood of {@code n + 1} trials is larger.
     */
    private static boolean increases(final SampleSummary samples, final double mean, final long n) {
        final var denominator = n + 1.0 - mean;
        final var spread = samples.sum(x -> {
            final var u = (mean - x) / denominator;
            return u - Math.log1p(u);
        });
        return spread + samples.getCount() * difference(n - mean, n, mean) > 0.0;
    }

    /**
     * Computes {@code g(b) - g(a)}, where {@code g(t) = t ln(1 + 1 / t)}. Large arguments use the series expansion of
     * {@code g}, factoring out the difference of their inverses to avoid cancellation.
     *
     * @param b        smallest argument, positive.
     * @param a        largest argument.
     * @param distance value of {@code a - b}.
     * @return the difference.
     */
    private static double difference(final double b, final double a, final double distance) {
        if (b < SERIES_THRESHOLD) {
            return b * Math.log1p(1.0 / b) - a * Math.log1p(1.0 / a);
        }
        final var x = 1.0 / a;
        final var y = 1.0 / b;
        final var x2 = x * x;
        final var y2 = y * y;
        final var factor = FIRST_COEFFICIENT + SECOND_COEFFICIENT * (x + y)
                + THIRD_COEFFICIENT * (x2 + x * y + y2)
                + FOURTH_COEFFICIENT * (x + y) * (x2 + y2);
        return distance / (a * b) * factor;
    }
}
