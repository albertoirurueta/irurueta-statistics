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
 * Log-normal distribution, that is the distribution of a positive random variable {@code x} whose natural logarithm
 * follows a normal distribution with mean {@code mu} and standard deviation {@code sig}. Both parameters refer to
 * {@code ln x}, not to {@code x}: the mean and variance of the distribution itself are given by {@link #getMean()} and
 * {@link #getVariance()}.
 * <p>
 * The density is {@code p(x) = exp(-(ln x - mu)² / (2 sig²)) / (x sig sqrt(2 pi))} and the support is
 * {@code x > 0}. At {@code x = 0} the density is its limit, 0.
 * </p>
 * <p>
 * This class is based in code of Numerical Recipes 3rd ed. section 6.14.7.
 * </p>
 * <p>
 * Instances are serializable and can be deep copied following the contract of {@link Copyable}.
 * </p>
 */
public final class LognormalDist implements ContinuousDistribution, Copyable<LognormalDist> {
    /**
     * Version of the serialized form of this class.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Square root of 2.
     */
    private static final double SQRT2 = Math.sqrt(2.0);

    /**
     * Term to normalize the Gaussian density of the logarithm so that its integral is one.
     */
    private static final double GAUSSIAN_NORM = 1.0 / Math.sqrt(2.0 * Math.PI);

    /**
     * Name of the location parameter used in error messages.
     */
    private static final String MU_NAME = "mu";

    /**
     * Name of the scale parameter used in error messages.
     */
    private static final String SIG_NAME = "sig";

    /**
     * Mean of the natural logarithm of the random variable.
     */
    private double mu;

    /**
     * Standard deviation of the natural logarithm of the random variable.
     */
    private double sig;

    /**
     * Constructor.
     *
     * @param mu  mean of {@code ln x}.
     * @param sig standard deviation of {@code ln x}.
     * @throws IllegalArgumentException if {@code mu} is not finite, or {@code sig} is not finite and greater than zero.
     */
    public LognormalDist(final double mu, final double sig) {
        this.mu = DistributionValidator.requireFinite(mu, MU_NAME);
        this.sig = DistributionValidator.requirePositive(sig, SIG_NAME);
    }

    /**
     * Copy constructor.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    public LognormalDist(final LognormalDist other) {
        mu = other.mu;
        sig = other.sig;
    }

    /**
     * Evaluates the probability density function (p.d.f.) of a log-normal distribution.
     *
     * @param x   point where the p.d.f. is evaluated.
     * @param mu  mean of {@code ln x}.
     * @param sig standard deviation of {@code ln x}.
     * @return density at {@code x}; 0 if {@code x <= 0} or infinite, {@code NaN} if {@code x} is {@code NaN}.
     * @throws IllegalArgumentException if {@code mu} is not finite, or {@code sig} is not finite and greater than zero.
     */
    public static double p(final double x, final double mu, final double sig) {
        DistributionValidator.requireFinite(mu, MU_NAME);
        DistributionValidator.requirePositive(sig, SIG_NAME);

        if (x <= 0.0 || Double.isInfinite(x)) {
            return 0.0;
        }

        // the division by x is done inside the exponential to avoid overflow and underflow of intermediate values
        final var logX = Math.log(x);
        final var z = (logX - mu) / sig;
        return GAUSSIAN_NORM / sig * Math.exp(-0.5 * z * z - logX);
    }

    /**
     * Evaluates the probability density function (p.d.f.) of this distribution.
     *
     * @param x point where the p.d.f. is evaluated.
     * @return density at {@code x}; 0 if {@code x <= 0} or infinite, {@code NaN} if {@code x} is {@code NaN}.
     */
    @Override
    public double p(final double x) {
        return p(x, mu, sig);
    }

    /**
     * Evaluates the cumulative distribution function (c.d.f.) of a log-normal distribution.
     *
     * @param x   point where the c.d.f. is evaluated.
     * @param mu  mean of {@code ln x}.
     * @param sig standard deviation of {@code ln x}.
     * @return probability of being lower than or equal to {@code x}; 0 if {@code x <= 0}, {@code NaN} if {@code x} is
     * {@code NaN}.
     * @throws IllegalArgumentException if {@code mu} is not finite, or {@code sig} is not finite and greater than zero.
     */
    public static double cdf(final double x, final double mu, final double sig) {
        DistributionValidator.requireFinite(mu, MU_NAME);
        DistributionValidator.requirePositive(sig, SIG_NAME);

        if (x <= 0.0) {
            return 0.0;
        }

        return 0.5 * Erf.erfc(-(Math.log(x) - mu) / (SQRT2 * sig));
    }

    /**
     * Evaluates the cumulative distribution function (c.d.f.) of this distribution.
     *
     * @param x point where the c.d.f. is evaluated.
     * @return probability of being lower than or equal to {@code x}; 0 if {@code x <= 0}, {@code NaN} if {@code x} is
     * {@code NaN}.
     */
    @Override
    public double cdf(final double x) {
        return cdf(x, mu, sig);
    }

    /**
     * Evaluates the inverse cumulative distribution function of a log-normal distribution.
     *
     * @param p   probability, between 0 and 1 (both excluded).
     * @param mu  mean of {@code ln x}.
     * @param sig standard deviation of {@code ln x}.
     * @return value {@code x} for which the c.d.f. is equal to {@code p}.
     * @throws IllegalArgumentException if {@code p} is outside its domain, {@code mu} is not finite, or {@code sig} is
     *                                  not finite and greater than zero.
     */
    public static double invcdf(final double p, final double mu, final double sig) {
        DistributionValidator.requireProbability(p);
        DistributionValidator.requireFinite(mu, MU_NAME);
        DistributionValidator.requirePositive(sig, SIG_NAME);

        return Math.exp(mu - SQRT2 * sig * Erf.inverfc(2.0 * p));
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
        return invcdf(p, mu, sig);
    }

    /**
     * Gets the mean of {@code ln x}.
     *
     * @return mean of {@code ln x}.
     */
    public double getMu() {
        return mu;
    }

    /**
     * Sets the mean of {@code ln x}.
     *
     * @param mu mean of {@code ln x}.
     * @throws IllegalArgumentException if {@code mu} is not finite (this instance is left unmodified).
     */
    public void setMu(final double mu) {
        this.mu = DistributionValidator.requireFinite(mu, MU_NAME);
    }

    /**
     * Gets the standard deviation of {@code ln x}.
     *
     * @return standard deviation of {@code ln x}.
     */
    public double getSig() {
        return sig;
    }

    /**
     * Sets the standard deviation of {@code ln x}.
     *
     * @param sig standard deviation of {@code ln x}.
     * @throws IllegalArgumentException if {@code sig} is not finite and greater than zero (this instance is left
     *                                  unmodified).
     */
    public void setSig(final double sig) {
        this.sig = DistributionValidator.requirePositive(sig, SIG_NAME);
    }

    /**
     * Gets the mean of this distribution, {@code exp(mu + sig² / 2)}.
     *
     * @return the mean, which is {@link Double#POSITIVE_INFINITY} if it overflows.
     */
    @Override
    public double getMean() {
        return Math.exp(mu + 0.5 * sig * sig);
    }

    /**
     * Gets the variance of this distribution, {@code (exp(sig²) - 1) exp(2 mu + sig²)}.
     *
     * @return the variance, which is {@link Double#POSITIVE_INFINITY} if it overflows.
     */
    @Override
    public double getVariance() {
        final var sig2 = sig * sig;
        // equivalent to expm1(sig2) * exp(2 mu + sig2), but it cannot become the NaN product of infinity and zero
        return -Math.expm1(-sig2) * Math.exp(2.0 * (mu + sig2));
    }

    /**
     * Creates a deep copy of this instance.
     *
     * @return a new instance with the same parameters.
     */
    @Override
    public LognormalDist copy() {
        return new LognormalDist(this);
    }

    /**
     * Replaces the state of this instance with the state of provided instance.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    @Override
    public void copyFrom(final LognormalDist other) {
        mu = other.mu;
        sig = other.sig;
    }

    /**
     * Copies the state of this instance into provided instance. It is equivalent to {@code result.copyFrom(this)}.
     *
     * @param result instance where the copy is stored.
     * @throws NullPointerException if {@code result} is {@code null}.
     */
    @Override
    public void copyTo(final LognormalDist result) {
        result.copyFrom(this);
    }
}
