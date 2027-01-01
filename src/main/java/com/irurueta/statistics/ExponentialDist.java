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
 * Exponential distribution with rate {@code beta}, supported on {@code x >= 0}.
 * <p>
 * The density is {@code p(x) = beta * exp(-beta * x)} and the cumulative distribution function is
 * {@code cdf(x) = 1 - exp(-beta * x)}. This class is based on Numerical Recipes 3rd ed. section 6.14.5.
 * </p>
 * <p>
 * Below the support the density and the cumulative distribution function are 0.
 * </p>
 * <p>
 * Instances are serializable and can be deep copied following the contract of {@link Copyable}.
 * </p>
 */
public final class ExponentialDist implements ContinuousDistribution, Copyable<ExponentialDist> {

    /**
     * Version of the serialized form of this class.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Name of the rate parameter, used in error messages.
     */
    private static final String BETA_NAME = "beta";

    /**
     * Rate of the distribution.
     */
    private double beta;

    /**
     * Constructor.
     *
     * @param beta rate of the distribution.
     * @throws IllegalArgumentException if {@code beta} is not finite and greater than zero.
     */
    public ExponentialDist(final double beta) {
        this.beta = DistributionValidator.requirePositive(beta, BETA_NAME);
    }

    /**
     * Copy constructor.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    public ExponentialDist(final ExponentialDist other) {
        beta = other.beta;
    }

    /**
     * Gets the rate of the distribution.
     *
     * @return rate of the distribution.
     */
    public double getBeta() {
        return beta;
    }

    /**
     * Sets the rate of the distribution.
     *
     * @param beta rate of the distribution.
     * @throws IllegalArgumentException if {@code beta} is not finite and greater than zero (this instance is left
     *                                  unmodified).
     */
    public void setBeta(final double beta) {
        this.beta = DistributionValidator.requirePositive(beta, BETA_NAME);
    }

    /**
     * Evaluates the probability density function of an exponential distribution,
     * {@code beta * exp(-beta * x)} for {@code x >= 0} and 0 otherwise.
     *
     * @param x    point where the density is evaluated.
     * @param beta rate of the distribution.
     * @return density at {@code x}, or {@code NaN} if {@code x} is {@code NaN}.
     * @throws IllegalArgumentException if {@code beta} is not finite and greater than zero.
     */
    public static double p(final double x, final double beta) {
        DistributionValidator.requirePositive(beta, BETA_NAME);
        if (x < 0.0) {
            return 0.0;
        }
        return beta * Math.exp(-beta * x);
    }

    /**
     * Evaluates the probability density function of this distribution.
     *
     * @param x point where the density is evaluated.
     * @return density at {@code x}, or {@code NaN} if {@code x} is {@code NaN}.
     */
    @Override
    public double p(final double x) {
        return p(x, beta);
    }

    /**
     * Evaluates the cumulative distribution function of an exponential distribution,
     * {@code 1 - exp(-beta * x)} for {@code x > 0} and 0 otherwise.
     *
     * @param x    point where the cumulative distribution function is evaluated.
     * @param beta rate of the distribution.
     * @return probability of being lower than or equal to {@code x}, or {@code NaN} if {@code x} is {@code NaN}.
     * @throws IllegalArgumentException if {@code beta} is not finite and greater than zero.
     */
    public static double cdf(final double x, final double beta) {
        DistributionValidator.requirePositive(beta, BETA_NAME);
        if (x <= 0.0) {
            return 0.0;
        }
        return -Math.expm1(-beta * x);
    }

    /**
     * Evaluates the cumulative distribution function of this distribution.
     *
     * @param x point where the cumulative distribution function is evaluated.
     * @return probability of being lower than or equal to {@code x}, or {@code NaN} if {@code x} is {@code NaN}.
     */
    @Override
    public double cdf(final double x) {
        return cdf(x, beta);
    }

    /**
     * Evaluates the inverse cumulative distribution function of an exponential distribution,
     * {@code -log(1 - p) / beta}.
     *
     * @param p    probability, between 0 and 1 (both excluded).
     * @param beta rate of the distribution.
     * @return value whose cumulative distribution function is {@code p}.
     * @throws IllegalArgumentException if {@code p} is not between 0 and 1 (both excluded), or if {@code beta} is not
     *                                  finite and greater than zero.
     */
    public static double invcdf(final double p, final double beta) {
        DistributionValidator.requireProbability(p);
        DistributionValidator.requirePositive(beta, BETA_NAME);
        return -Math.log1p(-p) / beta;
    }

    /**
     * Evaluates the inverse cumulative distribution function of this distribution.
     *
     * @param p probability, between 0 and 1 (both excluded).
     * @return value whose cumulative distribution function is {@code p}.
     * @throws IllegalArgumentException if {@code p} is not between 0 and 1 (both excluded).
     */
    @Override
    public double invcdf(final double p) {
        return invcdf(p, beta);
    }

    /**
     * Gets the mean of this distribution, {@code 1 / beta}.
     *
     * @return the mean.
     */
    @Override
    public double getMean() {
        return 1.0 / beta;
    }

    /**
     * Gets the variance of this distribution, {@code 1 / beta^2}.
     *
     * @return the variance.
     */
    @Override
    public double getVariance() {
        final var mean = getMean();
        return mean * mean;
    }

    /**
     * Creates a deep copy of this instance.
     *
     * @return a new instance with the same rate.
     */
    @Override
    public ExponentialDist copy() {
        return new ExponentialDist(this);
    }

    /**
     * Replaces the state of this instance with the state of provided instance.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    @Override
    public void copyFrom(final ExponentialDist other) {
        beta = other.beta;
    }

    /**
     * Copies the state of this instance into provided instance. It is equivalent to {@code result.copyFrom(this)}.
     *
     * @param result instance where the copy is stored.
     * @throws NullPointerException if {@code result} is {@code null}.
     */
    @Override
    public void copyTo(final ExponentialDist result) {
        result.copyFrom(this);
    }
}
