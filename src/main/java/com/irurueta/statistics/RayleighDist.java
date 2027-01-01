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
 * Rayleigh distribution with scale parameter {@code sigma}.
 * <p>
 * It is the distribution of the Euclidean norm of a two-dimensional vector whose components are independent Gaussian
 * variables with zero mean and standard deviation {@code sigma}. Its support is {@code x >= 0}, where:
 * </p>
 * <ul>
 *     <li>density: {@code p(x) = x / sigma^2 * exp(-x^2 / (2 * sigma^2))}</li>
 *     <li>cumulative distribution function: {@code cdf(x) = 1 - exp(-x^2 / (2 * sigma^2))}</li>
 *     <li>inverse cumulative distribution function: {@code invcdf(p) = sigma * sqrt(-2 * log(1 - p))}</li>
 *     <li>mean: {@code sigma * sqrt(pi / 2)}</li>
 *     <li>variance: {@code (4 - pi) * sigma^2 / 2}</li>
 * </ul>
 * <p>
 * Below the support both the density and the cumulative distribution function are 0.
 * </p>
 * <p>
 * Instances are serializable and can be deep copied following the contract of {@link Copyable}.
 * </p>
 */
public final class RayleighDist implements ContinuousDistribution, Copyable<RayleighDist> {
    /**
     * Version of the serialized form of this class.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Name of the scale parameter used in error messages.
     */
    private static final String SIG_NAME = "sig";

    /**
     * Factor of the variance, {@code (4 - pi) / 2}.
     */
    private static final double VARIANCE_FACTOR = 0.5 * (4.0 - Math.PI);

    /**
     * Factor of the mean, {@code sqrt(pi / 2)}.
     */
    private static final double MEAN_FACTOR = Math.sqrt(0.5 * Math.PI);

    /**
     * Scale parameter.
     */
    private double sig;

    /**
     * Constructor.
     *
     * @param sig scale parameter.
     * @throws IllegalArgumentException if {@code sig} is not finite or not greater than zero.
     */
    public RayleighDist(final double sig) {
        this.sig = DistributionValidator.requirePositive(sig, SIG_NAME);
    }

    /**
     * Copy constructor. Initializes a distribution with the state of provided instance.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    public RayleighDist(final RayleighDist other) {
        sig = other.sig;
    }

    /**
     * Gets the scale parameter.
     *
     * @return scale parameter.
     */
    public double getSig() {
        return sig;
    }

    /**
     * Sets the scale parameter.
     *
     * @param sig scale parameter.
     * @throws IllegalArgumentException if {@code sig} is not finite or not greater than zero (this instance is left
     *                                  unmodified).
     */
    public void setSig(final double sig) {
        this.sig = DistributionValidator.requirePositive(sig, SIG_NAME);
    }

    /**
     * Evaluates the probability density function (p.d.f.) of a Rayleigh distribution.
     *
     * @param x   value where the p.d.f. is evaluated.
     * @param sig scale parameter.
     * @return density at {@code x}, 0 for {@code x <= 0} or infinite {@code x}, and {@code NaN} if {@code x} is
     * {@code NaN}.
     * @throws IllegalArgumentException if {@code sig} is not finite or not greater than zero.
     */
    public static double p(final double x, final double sig) {
        DistributionValidator.requirePositive(sig, SIG_NAME);
        if (x <= 0.0) {
            return 0.0;
        }

        final var z = x / sig;
        final var exponential = Math.exp(-0.5 * z * z);
        // an underflowed exponential would otherwise be multiplied by a possibly infinite factor
        return exponential == 0.0 ? 0.0 : z / sig * exponential;
    }

    /**
     * Evaluates the probability density function (p.d.f.) of this distribution.
     *
     * @param x value where the p.d.f. is evaluated.
     * @return density at {@code x}, 0 for {@code x <= 0} or infinite {@code x}, and {@code NaN} if {@code x} is
     * {@code NaN}.
     */
    @Override
    public double p(final double x) {
        return p(x, sig);
    }

    /**
     * Evaluates the cumulative distribution function (c.d.f.) of a Rayleigh distribution.
     *
     * @param x   value where the c.d.f. is evaluated.
     * @param sig scale parameter.
     * @return probability of the random variable being lower than or equal to {@code x}, or {@code NaN} if {@code x}
     * is {@code NaN}.
     * @throws IllegalArgumentException if {@code sig} is not finite or not greater than zero.
     */
    public static double cdf(final double x, final double sig) {
        DistributionValidator.requirePositive(sig, SIG_NAME);
        if (x <= 0.0) {
            return 0.0;
        }

        final var z = x / sig;
        return -Math.expm1(-0.5 * z * z);
    }

    /**
     * Evaluates the cumulative distribution function (c.d.f.) of this distribution.
     *
     * @param x value where the c.d.f. is evaluated.
     * @return probability of the random variable being lower than or equal to {@code x}, or {@code NaN} if {@code x}
     * is {@code NaN}.
     */
    @Override
    public double cdf(final double x) {
        return cdf(x, sig);
    }

    /**
     * Evaluates the inverse cumulative distribution function of a Rayleigh distribution.
     *
     * @param p   probability, between 0 and 1 (both excluded).
     * @param sig scale parameter.
     * @return value {@code x} for which the c.d.f. is equal to {@code p}.
     * @throws IllegalArgumentException if {@code p} is outside its domain, or if {@code sig} is not finite or not
     *                                  greater than zero.
     */
    public static double invcdf(final double p, final double sig) {
        DistributionValidator.requireProbability(p);
        DistributionValidator.requirePositive(sig, SIG_NAME);
        return sig * Math.sqrt(-2.0 * Math.log1p(-p));
    }

    /**
     * Evaluates the inverse cumulative distribution function of this distribution.
     *
     * @param p probability, between 0 and 1 (both excluded).
     * @return value {@code x} for which the c.d.f. is equal to {@code p}.
     * @throws IllegalArgumentException if {@code p} is outside its domain.
     */
    @Override
    public double invcdf(final double p) {
        return invcdf(p, sig);
    }

    /**
     * Gets the mean of this distribution.
     *
     * @return the mean.
     */
    @Override
    public double getMean() {
        return MEAN_FACTOR * sig;
    }

    /**
     * Gets the variance of this distribution.
     *
     * @return the variance.
     */
    @Override
    public double getVariance() {
        return VARIANCE_FACTOR * sig * sig;
    }

    /**
     * Creates a deep copy of this instance.
     *
     * @return a new instance with the same scale parameter.
     */
    @Override
    public RayleighDist copy() {
        return new RayleighDist(this);
    }

    /**
     * Replaces the state of this instance with the state of provided instance.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    @Override
    public void copyFrom(final RayleighDist other) {
        sig = other.sig;
    }

    /**
     * Copies the state of this instance into provided instance. It is equivalent to {@code result.copyFrom(this)}.
     *
     * @param result instance where the copy is stored.
     * @throws NullPointerException if {@code result} is {@code null}.
     */
    @Override
    public void copyTo(final RayleighDist result) {
        result.copyFrom(this);
    }
}
