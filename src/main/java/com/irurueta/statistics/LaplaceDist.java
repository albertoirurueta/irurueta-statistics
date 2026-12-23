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
 * Laplace (i.e. double exponential) distribution with location {@code mu} and scale {@code b}.
 * <p>
 * The support is the whole real line, the density is {@code e^(-|x - mu| / b) / (2b)}, and the cumulative
 * distribution function is {@code e^((x - mu) / b) / 2} for {@code x <= mu} and
 * {@code 1 - e^(-(x - mu) / b) / 2} for {@code x > mu}. The mean is {@code mu} and the variance is {@code 2b^2}.
 * </p>
 * <p>
 * Instances are serializable and can be deep copied following the contract of {@link Copyable}.
 * </p>
 */
public final class LaplaceDist implements ContinuousDistribution, Copyable<LaplaceDist> {

    /**
     * Version of the serialized form of this class.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Name of the location parameter, used in error messages.
     */
    private static final String MU_NAME = "mu";

    /**
     * Name of the scale parameter, used in error messages.
     */
    private static final String B_NAME = "b";

    /**
     * Location parameter.
     */
    private double mu;

    /**
     * Scale parameter.
     */
    private double b;

    /**
     * Constructor.
     *
     * @param mu location parameter, must be finite.
     * @param b  scale parameter, must be finite and greater than zero.
     * @throws IllegalArgumentException if any parameter is invalid.
     */
    public LaplaceDist(final double mu, final double b) {
        this.mu = DistributionValidator.requireFinite(mu, MU_NAME);
        this.b = DistributionValidator.requirePositive(b, B_NAME);
    }

    /**
     * Copy constructor.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    public LaplaceDist(final LaplaceDist other) {
        mu = other.mu;
        b = other.b;
    }

    /**
     * Evaluates the probability density function of a Laplace distribution, {@code e^(-|x - mu| / b) / (2b)}.
     *
     * @param x  point where the density is evaluated.
     * @param mu location parameter, must be finite.
     * @param b  scale parameter, must be finite and greater than zero.
     * @return the density, 0 at infinities and {@code NaN} if {@code x} is {@code NaN}.
     * @throws IllegalArgumentException if any parameter is invalid.
     */
    public static double p(final double x, final double mu, final double b) {
        DistributionValidator.requireFinite(mu, MU_NAME);
        DistributionValidator.requirePositive(b, B_NAME);
        return 0.5 * Math.exp(-Math.abs(x - mu) / b) / b;
    }

    /**
     * Evaluates the probability density function of this distribution.
     *
     * @param x point where the density is evaluated.
     * @return the density, 0 at infinities and {@code NaN} if {@code x} is {@code NaN}.
     */
    @Override
    public double p(final double x) {
        return p(x, mu, b);
    }

    /**
     * Evaluates the cumulative distribution function of a Laplace distribution, computed by halves around
     * {@code mu}.
     *
     * @param x  point where the c.d.f. is evaluated.
     * @param mu location parameter, must be finite.
     * @param b  scale parameter, must be finite and greater than zero.
     * @return probability of being lower than or equal to {@code x}, or {@code NaN} if {@code x} is {@code NaN}.
     * @throws IllegalArgumentException if any parameter is invalid.
     */
    public static double cdf(final double x, final double mu, final double b) {
        DistributionValidator.requireFinite(mu, MU_NAME);
        DistributionValidator.requirePositive(b, B_NAME);
        final var z = (x - mu) / b;
        return z <= 0.0 ? 0.5 * Math.exp(z) : 1.0 - 0.5 * Math.exp(-z);
    }

    /**
     * Evaluates the cumulative distribution function of this distribution.
     *
     * @param x point where the c.d.f. is evaluated.
     * @return probability of being lower than or equal to {@code x}, or {@code NaN} if {@code x} is {@code NaN}.
     */
    @Override
    public double cdf(final double x) {
        return cdf(x, mu, b);
    }

    /**
     * Evaluates the inverse cumulative distribution function of a Laplace distribution: {@code mu + b log(2p)}
     * for {@code p <= 1/2} and {@code mu - b log(2(1 - p))} otherwise.
     *
     * @param p  probability, between 0 and 1 (both excluded).
     * @param mu location parameter, must be finite.
     * @param b  scale parameter, must be finite and greater than zero.
     * @return value whose c.d.f. is {@code p}.
     * @throws IllegalArgumentException if {@code p} or any parameter is invalid.
     */
    public static double invcdf(final double p, final double mu, final double b) {
        DistributionValidator.requireProbability(p);
        DistributionValidator.requireFinite(mu, MU_NAME);
        DistributionValidator.requirePositive(b, B_NAME);
        return p <= 0.5 ? mu + b * Math.log(2.0 * p) : mu - b * Math.log(2.0 * (1.0 - p));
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
        return invcdf(p, mu, b);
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
     * @param mu location parameter, must be finite.
     * @throws IllegalArgumentException if value is invalid (this instance is left unmodified).
     */
    public void setMu(final double mu) {
        this.mu = DistributionValidator.requireFinite(mu, MU_NAME);
    }

    /**
     * Gets the scale parameter.
     *
     * @return scale parameter.
     */
    public double getB() {
        return b;
    }

    /**
     * Sets the scale parameter.
     *
     * @param b scale parameter, must be finite and greater than zero.
     * @throws IllegalArgumentException if value is invalid (this instance is left unmodified).
     */
    public void setB(final double b) {
        this.b = DistributionValidator.requirePositive(b, B_NAME);
    }

    /**
     * Gets the mean, which is {@code mu}.
     *
     * @return the mean.
     */
    @Override
    public double getMean() {
        return mu;
    }

    /**
     * Gets the variance, which is {@code 2b^2}.
     *
     * @return the variance.
     */
    @Override
    public double getVariance() {
        return 2.0 * b * b;
    }

    /**
     * Creates a deep copy of this instance.
     *
     * @return a new instance with the same parameters.
     */
    @Override
    public LaplaceDist copy() {
        return new LaplaceDist(this);
    }

    /**
     * Replaces the state of this instance with the state of provided instance.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    @Override
    public void copyFrom(final LaplaceDist other) {
        mu = other.mu;
        b = other.b;
    }

    /**
     * Copies the state of this instance into provided instance.
     *
     * @param result instance where the copy is stored.
     * @throws NullPointerException if {@code result} is {@code null}.
     */
    @Override
    public void copyTo(final LaplaceDist result) {
        result.copyFrom(this);
    }
}
