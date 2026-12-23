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

/**
 * Continuous uniform distribution on the interval {@code [a, b]}, with {@code a < b}.
 * <p>
 * Its density is {@code 1 / (b - a)} and its cumulative distribution function is {@code (x - a) / (b - a)} on the
 * support {@code [a, b]}. Outside the support the density is 0, and the cumulative distribution function is 0 below
 * {@code a} and 1 above {@code b}. Both limits must be finite, and so must be the width {@code b - a}.
 * </p>
 * <p>
 * Instances are serializable and can be deep copied following the contract of {@link Copyable}.
 * </p>
 */
public final class UniformDist implements ContinuousDistribution, Copyable<UniformDist> {

    /**
     * Version of the serialized form of this class.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Denominator of the variance, which is the squared width of the support divided by this value.
     */
    private static final double VARIANCE_DENOMINATOR = 12.0;

    /**
     * Lower limit of the support.
     */
    private double a;

    /**
     * Upper limit of the support.
     */
    private double b;

    /**
     * Constructor.
     *
     * @param a lower limit of the support.
     * @param b upper limit of the support.
     * @throws IllegalArgumentException if a limit is NaN or infinite, if {@code a >= b}, or if the width
     *                                  {@code b - a} is not finite.
     */
    public UniformDist(final double a, final double b) {
        requireRange(a, b);
        this.a = a;
        this.b = b;
    }

    /**
     * Copy constructor.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    public UniformDist(final UniformDist other) {
        a = other.a;
        b = other.b;
    }

    /**
     * Gets the lower limit of the support.
     *
     * @return lower limit of the support.
     */
    public double getA() {
        return a;
    }

    /**
     * Gets the upper limit of the support.
     *
     * @return upper limit of the support.
     */
    public double getB() {
        return b;
    }

    /**
     * Sets both limits of the support at once, so that the new range does not need to overlap the previous one.
     * This instance is left unmodified if the range is rejected.
     *
     * @param newA lower limit of the support.
     * @param newB upper limit of the support.
     * @throws IllegalArgumentException if a limit is NaN or infinite, if {@code newA >= newB}, or if the width
     *                                  {@code newB - newA} is not finite.
     */
    public void setRange(final double newA, final double newB) {
        requireRange(newA, newB);
        a = newA;
        b = newB;
    }

    /**
     * Evaluates the probability density function (p.d.f.) of a uniform distribution on {@code [a, b]}.
     *
     * @param x value where the p.d.f. is evaluated.
     * @param a lower limit of the support.
     * @param b upper limit of the support.
     * @return {@code 1 / (b - a)} if {@code x} belongs to {@code [a, b]}, 0 outside it, or NaN if {@code x} is NaN.
     * @throws IllegalArgumentException if the range {@code [a, b]} is not valid.
     */
    public static double p(final double x, final double a, final double b) {
        requireRange(a, b);
        if (Double.isNaN(x)) {
            return Double.NaN;
        }
        if (x < a || x > b) {
            return 0.0;
        }
        return 1.0 / (b - a);
    }

    /**
     * Evaluates the probability density function (p.d.f.) of this distribution.
     *
     * @param x value where the p.d.f. is evaluated.
     * @return density at {@code x}, or NaN if {@code x} is NaN.
     */
    @Override
    public double p(final double x) {
        return p(x, a, b);
    }

    /**
     * Evaluates the cumulative distribution function (c.d.f.) of a uniform distribution on {@code [a, b]}.
     *
     * @param x value where the c.d.f. is evaluated.
     * @param a lower limit of the support.
     * @param b upper limit of the support.
     * @return probability of the random variable being lower than or equal to {@code x}, or NaN if {@code x} is NaN.
     * @throws IllegalArgumentException if the range {@code [a, b]} is not valid.
     */
    public static double cdf(final double x, final double a, final double b) {
        requireRange(a, b);
        if (Double.isNaN(x)) {
            return Double.NaN;
        }
        if (x <= a) {
            return 0.0;
        }
        if (x >= b) {
            return 1.0;
        }
        return (x - a) / (b - a);
    }

    /**
     * Evaluates the cumulative distribution function (c.d.f.) of this distribution.
     *
     * @param x value where the c.d.f. is evaluated.
     * @return probability of the random variable being lower than or equal to {@code x}, or NaN if {@code x} is NaN.
     */
    @Override
    public double cdf(final double x) {
        return cdf(x, a, b);
    }

    /**
     * Evaluates the inverse cumulative distribution function of a uniform distribution on {@code [a, b]}, which is
     * {@code a + p (b - a)}.
     *
     * @param p probability, between 0 and 1 (both excluded).
     * @param a lower limit of the support.
     * @param b upper limit of the support.
     * @return value for which the c.d.f. is equal to {@code p}.
     * @throws IllegalArgumentException if {@code p} is outside its domain or the range {@code [a, b]} is not valid.
     */
    public static double invcdf(final double p, final double a, final double b) {
        DistributionValidator.requireProbability(p);
        requireRange(a, b);
        // rounding must not place the result beyond the upper limit
        return Math.min(a + p * (b - a), b);
    }

    /**
     * Evaluates the inverse cumulative distribution function of this distribution.
     *
     * @param p probability, between 0 and 1 (both excluded).
     * @return value for which the c.d.f. is equal to {@code p}.
     * @throws IllegalArgumentException if {@code p} is outside its domain.
     */
    @Override
    public double invcdf(final double p) {
        return invcdf(p, a, b);
    }

    /**
     * Gets the mean of this distribution, {@code (a + b) / 2}.
     *
     * @return the mean.
     */
    @Override
    public double getMean() {
        // each limit is halved first so that the sum cannot overflow
        return 0.5 * a + 0.5 * b;
    }

    /**
     * Gets the variance of this distribution, {@code (b - a)^2 / 12}.
     *
     * @return the variance, which is {@link Double#POSITIVE_INFINITY} if it overflows.
     */
    @Override
    public double getVariance() {
        final var width = b - a;
        return width * width / VARIANCE_DENOMINATOR;
    }

    /**
     * Creates a deep copy of this instance.
     *
     * @return a new instance with the same limits.
     */
    @Override
    public UniformDist copy() {
        return new UniformDist(this);
    }

    /**
     * Replaces the state of this instance with the state of provided instance.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    @Override
    public void copyFrom(final UniformDist other) {
        a = other.a;
        b = other.b;
    }

    /**
     * Copies the state of this instance into provided instance. It is equivalent to {@code result.copyFrom(this)}.
     *
     * @param result instance where the copy is stored.
     * @throws NullPointerException if {@code result} is {@code null}.
     */
    @Override
    public void copyTo(final UniformDist result) {
        result.copyFrom(this);
    }

    /**
     * Checks that the limits define a valid support.
     *
     * @param a lower limit of the support.
     * @param b upper limit of the support.
     * @throws IllegalArgumentException if a limit is NaN or infinite, if {@code a >= b}, or if the width
     *                                  {@code b - a} is not finite.
     */
    private static void requireRange(final double a, final double b) {
        DistributionValidator.requireFinite(a, "a");
        DistributionValidator.requireFinite(b, "b");
        if (a >= b) {
            throw new IllegalArgumentException("a must be lower than b");
        }
        DistributionValidator.requireFinite(b - a, "b - a");
    }
}
