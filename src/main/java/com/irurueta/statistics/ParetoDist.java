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
 * Pareto (type I) distribution with scale {@code xm > 0} (the minimum value) and shape {@code alpha > 0}.
 * <p>
 * Its support is {@code x >= xm}, where the density and the cumulative distribution function are:
 * </p>
 * <pre>
 * p(x) = alpha * xm^alpha / x^(alpha + 1)
 * cdf(x) = 1 - (xm / x)^alpha
 * </pre>
 * <p>
 * Below {@code xm} both are 0. The mean is {@code alpha * xm / (alpha - 1)} for {@code alpha > 1}, and the variance is
 * {@code xm^2 * alpha / ((alpha - 1)^2 * (alpha - 2))} for {@code alpha > 2}; otherwise they are divergent.
 * </p>
 * <p>
 * Instances are serializable and can be deep copied following the contract of {@link Copyable}. They are not
 * thread-safe.
 * </p>
 */
public final class ParetoDist implements ContinuousDistribution, Copyable<ParetoDist> {
    /**
     * Version of the serialized form of this class.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Name of the scale parameter used in error messages.
     */
    private static final String XM_NAME = "xm";

    /**
     * Name of the shape parameter used in error messages.
     */
    private static final String ALPHA_NAME = "alpha";

    /**
     * Scale parameter, that is, the minimum value of the random variable.
     */
    private double xm;

    /**
     * Shape parameter.
     */
    private double alpha;

    /**
     * Constructor.
     *
     * @param xm    scale parameter, that is, the minimum value of the random variable.
     * @param alpha shape parameter.
     * @throws IllegalArgumentException if {@code xm} or {@code alpha} are not finite or not greater than zero.
     */
    public ParetoDist(final double xm, final double alpha) {
        this.xm = DistributionValidator.requirePositive(xm, XM_NAME);
        this.alpha = DistributionValidator.requirePositive(alpha, ALPHA_NAME);
    }

    /**
     * Copy constructor.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    public ParetoDist(final ParetoDist other) {
        xm = other.xm;
        alpha = other.alpha;
    }

    /**
     * Gets the scale parameter.
     *
     * @return the minimum value of the random variable.
     */
    public double getXm() {
        return xm;
    }

    /**
     * Sets the scale parameter.
     *
     * @param xm minimum value of the random variable.
     * @throws IllegalArgumentException if {@code xm} is not finite or not greater than zero.
     */
    public void setXm(final double xm) {
        this.xm = DistributionValidator.requirePositive(xm, XM_NAME);
    }

    /**
     * Gets the shape parameter.
     *
     * @return the shape parameter.
     */
    public double getAlpha() {
        return alpha;
    }

    /**
     * Sets the shape parameter.
     *
     * @param alpha shape parameter.
     * @throws IllegalArgumentException if {@code alpha} is not finite or not greater than zero.
     */
    public void setAlpha(final double alpha) {
        this.alpha = DistributionValidator.requirePositive(alpha, ALPHA_NAME);
    }

    /**
     * Evaluates the probability density function of a Pareto distribution. At {@code x = xm} it is {@code alpha / xm}.
     *
     * @param x     value where the density is evaluated.
     * @param xm    scale parameter, that is, the minimum value of the random variable.
     * @param alpha shape parameter.
     * @return density at {@code x}.
     * @throws IllegalArgumentException if {@code xm} or {@code alpha} are not finite or not greater than zero.
     */
    public static double p(final double x, final double xm, final double alpha) {
        validate(xm, alpha);
        if (x < xm) {
            return 0.0;
        }
        // NaN is not lower than xm and propagates through the computation
        return alpha * Math.exp(-alpha * logRatio(x, xm)) / x;
    }

    /**
     * Evaluates the probability density function of this distribution.
     *
     * @param x value where the density is evaluated.
     * @return density at {@code x}.
     */
    @Override
    public double p(final double x) {
        return p(x, xm, alpha);
    }

    /**
     * Evaluates the cumulative distribution function of a Pareto distribution.
     *
     * @param x     value where the c.d.f. is evaluated.
     * @param xm    scale parameter, that is, the minimum value of the random variable.
     * @param alpha shape parameter.
     * @return probability of the random variable being lower than or equal to {@code x}.
     * @throws IllegalArgumentException if {@code xm} or {@code alpha} are not finite or not greater than zero.
     */
    public static double cdf(final double x, final double xm, final double alpha) {
        validate(xm, alpha);
        if (x < xm) {
            return 0.0;
        }
        return -Math.expm1(-alpha * logRatio(x, xm));
    }

    /**
     * Evaluates the cumulative distribution function of this distribution.
     *
     * @param x value where the c.d.f. is evaluated.
     * @return probability of the random variable being lower than or equal to {@code x}.
     */
    @Override
    public double cdf(final double x) {
        return cdf(x, xm, alpha);
    }

    /**
     * Evaluates the inverse cumulative distribution function of a Pareto distribution, that is
     * {@code xm * (1 - p)^(-1 / alpha)}.
     *
     * @param p     probability, between 0 and 1 (both excluded).
     * @param xm    scale parameter, that is, the minimum value of the random variable.
     * @param alpha shape parameter.
     * @return value whose c.d.f. is {@code p}.
     * @throws IllegalArgumentException if {@code p} is outside its domain, or {@code xm} or {@code alpha} are not
     *                                  finite or not greater than zero.
     */
    public static double invcdf(final double p, final double xm, final double alpha) {
        validate(xm, alpha);
        DistributionValidator.requireProbability(p);
        return xm * Math.exp(-Math.log1p(-p) / alpha);
    }

    /**
     * Evaluates the inverse cumulative distribution function of this distribution.
     *
     * @param p probability, between 0 and 1 (both excluded).
     * @return value whose c.d.f. is {@code p}.
     * @throws IllegalArgumentException if {@code p} is outside its domain.
     */
    @Override
    public double invcdf(final double p) {
        return invcdf(p, xm, alpha);
    }

    /**
     * Gets the mean of this distribution.
     *
     * @return the mean, or {@link Double#POSITIVE_INFINITY} if {@code alpha <= 1}.
     */
    @Override
    public double getMean() {
        if (alpha <= 1.0) {
            return Double.POSITIVE_INFINITY;
        }
        return xm * (alpha / (alpha - 1.0));
    }

    /**
     * Gets the variance of this distribution.
     *
     * @return the variance, or {@link Double#POSITIVE_INFINITY} if {@code alpha <= 2}.
     */
    @Override
    public double getVariance() {
        if (alpha <= 2.0) {
            return Double.POSITIVE_INFINITY;
        }
        final var factor = xm / (alpha - 1.0);
        return factor * factor * (alpha / (alpha - 2.0));
    }

    /**
     * Creates a deep copy of this instance.
     *
     * @return a new instance with the same parameters.
     */
    @Override
    public ParetoDist copy() {
        return new ParetoDist(this);
    }

    /**
     * Replaces the state of this instance with the state of provided instance.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    @Override
    public void copyFrom(final ParetoDist other) {
        xm = other.xm;
        alpha = other.alpha;
    }

    /**
     * Copies the state of this instance into provided instance.
     *
     * @param result instance where the copy is stored.
     * @throws NullPointerException if {@code result} is {@code null}.
     */
    @Override
    public void copyTo(final ParetoDist result) {
        result.copyFrom(this);
    }

    /**
     * Validates the parameters of the distribution.
     *
     * @param xm    scale parameter, that is, the minimum value of the random variable.
     * @param alpha shape parameter.
     * @throws IllegalArgumentException if {@code xm} or {@code alpha} are not finite or not greater than zero.
     */
    private static void validate(final double xm, final double alpha) {
        DistributionValidator.requirePositive(xm, XM_NAME);
        DistributionValidator.requirePositive(alpha, ALPHA_NAME);
    }

    /**
     * Computes {@code log(x / xm)} keeping precision when {@code x} is close to {@code xm}.
     *
     * @param x  value not lower than {@code xm}.
     * @param xm scale parameter.
     * @return the logarithm of the quotient.
     */
    private static double logRatio(final double x, final double xm) {
        final var result = Math.log1p((x - xm) / xm);
        // the quotient overflows when x and xm differ in too many orders of magnitude
        return Double.isInfinite(result) ? Math.log(x) - Math.log(xm) : result;
    }
}
