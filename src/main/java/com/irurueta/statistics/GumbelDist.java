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
 * Gumbel distribution (maximum version) with location {@code mu} and scale {@code beta}, used to model the maximum of
 * a number of samples. Its support is the whole real line.
 * <p>
 * With {@code z = (x - mu) / beta}, the density is {@code exp(-(z + exp(-z))) / beta}, the cumulative distribution
 * function is {@code exp(-exp(-z))} and its inverse is {@code mu - beta * log(-log(p))}.
 * </p>
 * <p>
 * Instances are serializable and can be deep copied following the contract of {@link Copyable}.
 * </p>
 */
public final class GumbelDist implements ContinuousDistribution, Copyable<GumbelDist> {

    /**
     * Version of the serialized form of this class.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Euler-Mascheroni constant.
     */
    private static final double EULER_MASCHERONI = 0.5772156649015328606;

    /**
     * Factor relating the variance with the squared scale, that is {@code pi^2 / 6}.
     */
    private static final double VARIANCE_FACTOR = Math.PI * Math.PI / 6.0;

    /**
     * Name of the location parameter used in error messages.
     */
    private static final String MU_NAME = "mu";

    /**
     * Name of the scale parameter used in error messages.
     */
    private static final String BETA_NAME = "beta";

    /**
     * Location parameter, which is the mode of the distribution.
     */
    private double mu;

    /**
     * Scale parameter.
     */
    private double beta;

    /**
     * Constructor.
     *
     * @param mu   location parameter.
     * @param beta scale parameter.
     * @throws IllegalArgumentException if {@code mu} is not finite, or {@code beta} is not finite and greater than
     *                                  zero.
     */
    public GumbelDist(final double mu, final double beta) {
        this.mu = DistributionValidator.requireFinite(mu, MU_NAME);
        this.beta = DistributionValidator.requirePositive(beta, BETA_NAME);
    }

    /**
     * Copy constructor.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    public GumbelDist(final GumbelDist other) {
        mu = other.mu;
        beta = other.beta;
    }

    /**
     * Gets the location parameter.
     *
     * @return location parameter.
     */
    public double getMu() {
        return mu;
    }

    /**
     * Sets the location parameter.
     *
     * @param mu location parameter.
     * @throws IllegalArgumentException if {@code mu} is not finite (this instance is left unmodified).
     */
    public void setMu(final double mu) {
        this.mu = DistributionValidator.requireFinite(mu, MU_NAME);
    }

    /**
     * Gets the scale parameter.
     *
     * @return scale parameter.
     */
    public double getBeta() {
        return beta;
    }

    /**
     * Sets the scale parameter.
     *
     * @param beta scale parameter.
     * @throws IllegalArgumentException if {@code beta} is not finite and greater than zero (this instance is left
     *                                  unmodified).
     */
    public void setBeta(final double beta) {
        this.beta = DistributionValidator.requirePositive(beta, BETA_NAME);
    }

    /**
     * Evaluates the probability density function of a Gumbel distribution.
     *
     * @param x    point where the density is evaluated.
     * @param mu   location parameter.
     * @param beta scale parameter.
     * @return density at {@code x}, 0 at infinities, or {@code NaN} if {@code x} is {@code NaN}.
     * @throws IllegalArgumentException if {@code mu} is not finite, or {@code beta} is not finite and greater than
     *                                  zero.
     */
    public static double p(final double x, final double mu, final double beta) {
        final var z = standardize(x, mu, beta);
        // z + exp(-z) is -infinity + infinity at z = -infinity, which would give NaN
        if (Double.isInfinite(z)) {
            return 0.0;
        }
        return Math.exp(-(z + Math.exp(-z))) / beta;
    }

    /**
     * Evaluates the probability density function of this distribution.
     *
     * @param x point where the density is evaluated.
     * @return density at {@code x}, 0 at infinities, or {@code NaN} if {@code x} is {@code NaN}.
     */
    @Override
    public double p(final double x) {
        return p(x, mu, beta);
    }

    /**
     * Evaluates the cumulative distribution function of a Gumbel distribution.
     *
     * @param x    point where the c.d.f. is evaluated.
     * @param mu   location parameter.
     * @param beta scale parameter.
     * @return probability of being lower than or equal to {@code x}, or {@code NaN} if {@code x} is {@code NaN}.
     * @throws IllegalArgumentException if {@code mu} is not finite, or {@code beta} is not finite and greater than
     *                                  zero.
     */
    public static double cdf(final double x, final double mu, final double beta) {
        return Math.exp(-Math.exp(-standardize(x, mu, beta)));
    }

    /**
     * Evaluates the cumulative distribution function of this distribution.
     *
     * @param x point where the c.d.f. is evaluated.
     * @return probability of being lower than or equal to {@code x}, or {@code NaN} if {@code x} is {@code NaN}.
     */
    @Override
    public double cdf(final double x) {
        return cdf(x, mu, beta);
    }

    /**
     * Evaluates the inverse cumulative distribution function of a Gumbel distribution.
     *
     * @param p    probability, between 0 and 1 (both excluded).
     * @param mu   location parameter.
     * @param beta scale parameter.
     * @return value for which the c.d.f. is equal to {@code p}.
     * @throws IllegalArgumentException if {@code p} is not between 0 and 1 (both excluded), {@code mu} is not finite,
     *                                  or {@code beta} is not finite and greater than zero.
     */
    public static double invcdf(final double p, final double mu, final double beta) {
        DistributionValidator.requireProbability(p);
        DistributionValidator.requireFinite(mu, MU_NAME);
        DistributionValidator.requirePositive(beta, BETA_NAME);
        return mu - beta * Math.log(-Math.log(p));
    }

    /**
     * Evaluates the inverse cumulative distribution function of this distribution.
     *
     * @param p probability, between 0 and 1 (both excluded).
     * @return value for which the c.d.f. is equal to {@code p}.
     * @throws IllegalArgumentException if {@code p} is not between 0 and 1 (both excluded).
     */
    @Override
    public double invcdf(final double p) {
        return invcdf(p, mu, beta);
    }

    /**
     * Gets the mean of this distribution, {@code mu + gamma * beta}, where {@code gamma} is the Euler-Mascheroni
     * constant.
     *
     * @return the mean.
     */
    @Override
    public double getMean() {
        return mu + EULER_MASCHERONI * beta;
    }

    /**
     * Gets the variance of this distribution, {@code pi^2 * beta^2 / 6}.
     *
     * @return the variance.
     */
    @Override
    public double getVariance() {
        return VARIANCE_FACTOR * beta * beta;
    }

    /**
     * Creates a deep copy of this instance.
     *
     * @return a new instance with the same parameters.
     */
    @Override
    public GumbelDist copy() {
        return new GumbelDist(this);
    }

    /**
     * Replaces the state of this instance with the state of provided instance.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    @Override
    public void copyFrom(final GumbelDist other) {
        mu = other.mu;
        beta = other.beta;
    }

    /**
     * Copies the state of this instance into provided instance. It is equivalent to {@code result.copyFrom(this)}.
     *
     * @param result instance where the copy is stored.
     * @throws NullPointerException if {@code result} is {@code null}.
     */
    @Override
    public void copyTo(final GumbelDist result) {
        result.copyFrom(this);
    }

    /**
     * Validates the parameters and computes the standardized value {@code (x - mu) / beta}.
     *
     * @param x    point to be standardized.
     * @param mu   location parameter.
     * @param beta scale parameter.
     * @return the standardized value.
     * @throws IllegalArgumentException if {@code mu} is not finite, or {@code beta} is not finite and greater than
     *                                  zero.
     */
    private static double standardize(final double x, final double mu, final double beta) {
        DistributionValidator.requireFinite(mu, MU_NAME);
        DistributionValidator.requirePositive(beta, BETA_NAME);
        return (x - mu) / beta;
    }
}
