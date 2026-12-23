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

import java.util.Objects;

/**
 * Kolmogorov-Smirnov distribution, which has no parameters and is supported on positive values. Its cumulative
 * distribution function is
 * {@code P(z) = 1 - 2 sum_{k=1}^{inf} (-1)^(k-1) exp(-2 k^2 z^2)}, which is equivalent to
 * {@code P(z) = (sqrt(2 pi) / z) sum_{k=1}^{inf} exp(-(2k - 1)^2 pi^2 / (8 z^2))}. The second series converges
 * faster for small values of {@code z} and the first one for large values.
 * This class is based in code of Numerical Recipes 3rd ed. section 6.14.12.
 * <p>
 * This is the limiting distribution of the scaled Kolmogorov-Smirnov statistic {@code sqrt(N) D}, where {@code D}
 * is the maximum distance between the cumulative distributions being compared and {@code N} is the (effective)
 * number of samples. For a finite number of samples, a better approximation is obtained by evaluating this
 * distribution at {@code (sqrt(N) + 0.12 + 0.11 / sqrt(N)) D}.
 * </p>
 * <p>
 * The density and both cumulative functions are also available as static methods named as in Numerical Recipes
 * ({@code pdfks}, {@code pks}, {@code qks}, {@code invpks} and {@code invqks}).
 * </p>
 * <p>
 * Instances are serializable and can be deep copied following the contract of {@link Copyable}.
 * </p>
 */
public final class KSDist implements ContinuousDistribution, Copyable<KSDist> {

    /**
     * Version of the serialized form of this class.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Value of {@code z} from which the alternating series is used instead of the small {@code z} series.
     */
    private static final double SERIES_THRESHOLD = 1.18;

    /**
     * Number of terms of both series, enough to reach machine precision on each side of the threshold.
     */
    private static final int SERIES_TERMS = 5;

    /**
     * Factor {@code pi^2 / 8} of the exponents of the small {@code z} series.
     */
    private static final double EXPONENT_FACTOR = Math.PI * Math.PI / 8.0;

    /**
     * Logarithm of {@code sqrt(2 pi)}.
     */
    private static final double LOG_SQRT_TWO_PI = 0.5 * Math.log(2.0 * Math.PI);

    /**
     * Factor of the density of the alternating series.
     */
    private static final double DENSITY_FACTOR = 8.0;

    /**
     * Value of {@code z} beyond which the complementary c.d.f. underflows to zero, used as upper end of the initial
     * bracket of the inverse functions.
     */
    private static final double MAX_QUANTILE = 20.0;

    /**
     * Relative size of the step at which the inverse functions are considered to have converged.
     */
    private static final double TOLERANCE = 1e-15;

    /**
     * Maximum number of iterations of the inverse functions.
     */
    private static final int MAX_ITERATIONS = 200;

    /**
     * Mean of the distribution, {@code sqrt(pi / 2) ln(2)}.
     */
    private static final double MEAN = Math.sqrt(0.5 * Math.PI) * Math.log(2.0);

    /**
     * Variance of the distribution, {@code pi^2 / 12 - mean^2}.
     */
    private static final double VARIANCE = Math.PI * Math.PI / 12.0 - MEAN * MEAN;

    /**
     * Constructor.
     */
    public KSDist() {
    }

    /**
     * Copy constructor. This distribution has no parameters, hence there is no state to be copied.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    public KSDist(final KSDist other) {
        Objects.requireNonNull(other);
    }

    /**
     * Evaluates the probability density function (p.d.f.) of the Kolmogorov-Smirnov distribution.
     *
     * @param z value where the p.d.f. is evaluated.
     * @return density at {@code z}, 0 if {@code z} is negative, zero or infinite, or {@code NaN} if {@code z} is
     * {@code NaN}.
     */
    public static double pdfks(final double z) {
        if (Double.isNaN(z)) {
            return Double.NaN;
        }
        if (z <= 0.0) {
            return 0.0;
        }
        return z < SERIES_THRESHOLD ? smallDensity(z) : largeDensity(z);
    }

    /**
     * Evaluates the cumulative distribution function {@code P(z)} of the Kolmogorov-Smirnov distribution.
     *
     * @param z value where the c.d.f. is evaluated.
     * @return probability of being lower than or equal to {@code z}, 0 if {@code z} is negative or zero, or
     * {@code NaN} if {@code z} is {@code NaN}.
     */
    public static double pks(final double z) {
        if (Double.isNaN(z)) {
            return Double.NaN;
        }
        if (z <= 0.0) {
            return 0.0;
        }
        return z < SERIES_THRESHOLD ? smallSeries(z) : 1.0 - largeSeries(z);
    }

    /**
     * Evaluates the complementary cumulative distribution function {@code Q(z) = 1 - P(z)} of the Kolmogorov-Smirnov
     * distribution, keeping the relative precision of small values.
     *
     * @param z value where the function is evaluated.
     * @return probability of being greater than {@code z}, 1 if {@code z} is negative or zero, or {@code NaN} if
     * {@code z} is {@code NaN}.
     */
    public static double qks(final double z) {
        if (Double.isNaN(z)) {
            return Double.NaN;
        }
        if (z <= 0.0) {
            return 1.0;
        }
        return z < SERIES_THRESHOLD ? 1.0 - smallSeries(z) : largeSeries(z);
    }

    /**
     * Evaluates the inverse of the cumulative distribution function {@link #pks(double)}.
     *
     * @param p probability, between 0 and 1 (both excluded).
     * @return value {@code z} for which {@code P(z)} is equal to {@code p}.
     * @throws IllegalArgumentException if {@code p} is not between 0 and 1 (both excluded).
     */
    public static double invpks(final double p) {
        DistributionValidator.requireProbability(p);

        return solve(p, 1.0 - p);
    }

    /**
     * Evaluates the inverse of the complementary cumulative distribution function {@link #qks(double)}.
     *
     * @param q complementary probability, between 0 and 1 (both excluded).
     * @return value {@code z} for which {@code Q(z)} is equal to {@code q}.
     * @throws IllegalArgumentException if {@code q} is not between 0 and 1 (both excluded).
     */
    public static double invqks(final double q) {
        DistributionValidator.requireProbability(q);

        return solve(1.0 - q, q);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double p(final double x) {
        return pdfks(x);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double cdf(final double x) {
        return pks(x);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double invcdf(final double p) {
        return invpks(p);
    }

    /**
     * Gets the mean of this distribution, {@code sqrt(pi / 2) ln(2)}.
     *
     * @return mean of this distribution.
     */
    @Override
    public double getMean() {
        return MEAN;
    }

    /**
     * Gets the variance of this distribution, {@code pi^2 / 12 - mean^2}.
     *
     * @return variance of this distribution.
     */
    @Override
    public double getVariance() {
        return VARIANCE;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public KSDist copy() {
        return new KSDist(this);
    }

    /**
     * {@inheritDoc}
     * This distribution has no parameters, hence there is no state to be copied.
     */
    @Override
    public void copyFrom(final KSDist other) {
        Objects.requireNonNull(other);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void copyTo(final KSDist result) {
        result.copyFrom(this);
    }

    /**
     * Evaluates the c.d.f. with the series suited for small values. The factor {@code sqrt(2 pi) / z} and the first
     * exponential are combined through logarithms, so that tiny values do not become {@code NaN}.
     *
     * @param z positive value below the series threshold.
     * @return value of the c.d.f.
     */
    private static double smallSeries(final double z) {
        final var w = EXPONENT_FACTOR / (z * z);
        final var lead = Math.exp(LOG_SQRT_TWO_PI - Math.log(z) - w);
        if (lead == 0.0) {
            return 0.0;
        }

        var sum = 0.0;
        for (var k = 1; k <= SERIES_TERMS; k++) {
            final var odd = 2.0 * k - 1.0;
            sum += Math.exp(-(odd * odd - 1.0) * w);
        }
        return lead * sum;
    }

    /**
     * Evaluates the density as the derivative of the series suited for small values.
     *
     * @param z positive value below the series threshold.
     * @return value of the density.
     */
    private static double smallDensity(final double z) {
        final var w = EXPONENT_FACTOR / (z * z);
        final var lead = Math.exp(LOG_SQRT_TWO_PI - 2.0 * Math.log(z) - w);
        if (lead == 0.0) {
            return 0.0;
        }

        var sum = 0.0;
        for (var k = 1; k <= SERIES_TERMS; k++) {
            final var odd = 2.0 * k - 1.0;
            final var square = odd * odd;
            sum += Math.exp(-(square - 1.0) * w) * (2.0 * square * w - 1.0);
        }
        return lead * sum;
    }

    /**
     * Evaluates the complementary c.d.f. with the alternating series.
     *
     * @param z value equal to or greater than the series threshold.
     * @return value of the complementary c.d.f.
     */
    private static double largeSeries(final double z) {
        var sum = 0.0;
        var sign = 1.0;
        for (var k = 1; k <= SERIES_TERMS; k++) {
            sum += sign * Math.exp(-2.0 * k * k * z * z);
            sign = -sign;
        }
        return 2.0 * sum;
    }

    /**
     * Evaluates the density as the derivative of the alternating series.
     *
     * @param z value equal to or greater than the series threshold.
     * @return value of the density.
     */
    private static double largeDensity(final double z) {
        var sum = 0.0;
        var sign = 1.0;
        for (var k = 1; k <= SERIES_TERMS; k++) {
            sum += sign * k * k * Math.exp(-2.0 * k * k * z * z);
            sign = -sign;
        }
        // for huge z the product below would be infinity times zero
        return sum == 0.0 ? 0.0 : DENSITY_FACTOR * z * sum;
    }

    /**
     * Finds the value of {@code z} having the provided probabilities, solving for whichever is smaller. Newton steps
     * are taken on the logarithm of the function, which converges quickly in the tails, inside a bracket that shrinks
     * on every iteration. When a step leaves the bracket, it is bisected.
     *
     * @param p probability {@code P(z)}.
     * @param q complementary probability {@code Q(z)}.
     * @return value of {@code z}.
     */
    private static double solve(final double p, final double q) {
        final var lower = p <= 0.5;
        final var target = lower ? p : q;

        var lo = 0.0;
        var hi = MAX_QUANTILE;
        // initial guess taken from the first term of the corresponding series
        var z = lower ? Math.sqrt(-EXPONENT_FACTOR / Math.log(p))
                : Math.sqrt(0.5 * (Math.log(2.0) - Math.log(q)));
        for (var i = 0; i < MAX_ITERATIONS; i++) {
            final var value = lower ? pks(z) : qks(z);
            // P increases with z whereas Q decreases
            if ((value > target) == lower) {
                hi = z;
            } else {
                lo = z;
            }

            final var slope = lower ? pdfks(z) : -pdfks(z);
            final var delta = Math.log(value / target) * value / slope;
            if (Math.abs(delta) <= TOLERANCE * z) {
                return z - delta;
            }

            var next = z - delta;
            if (!(next > lo && next < hi)) {
                next = 0.5 * (lo + hi);
            }
            z = next;
        }
        return z;
    }
}
