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
 * Cauchy (i.e. Lorentzian) distribution with location {@code mu} and scale {@code sig}, having density
 * {@code p(x) = 1 / (pi * sig * (1 + ((x - mu) / sig)^2))} and support on all real values.
 * This class is based in code of Numerical Recipes 3rd ed. section 6.14.2.
 * <p>
 * The mean and variance of this distribution are undefined.
 * </p>
 * <p>
 * Instances are serializable and can be deep copied following the contract of {@link Copyable}.
 * </p>
 */
public final class CauchyDist implements ContinuousDistribution, Copyable<CauchyDist> {

    /**
     * Version of the serialized form of this class.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Name of the location parameter used in error messages.
     */
    private static final String MU_NAME = "mu";

    /**
     * Name of the scale parameter used in error messages.
     */
    private static final String SIG_NAME = "sig";

    /**
     * Probability below which the inverse c.d.f. is computed from the distance to zero.
     */
    private static final double LOWER_TAIL = 0.25;

    /**
     * Probability above which the inverse c.d.f. is computed from the distance to one.
     */
    private static final double UPPER_TAIL = 0.75;

    /**
     * Location (median and mode) of the distribution.
     */
    private double mu;

    /**
     * Scale (half width at half maximum) of the distribution.
     */
    private double sig;

    /**
     * Constructor with location and scale.
     *
     * @param mu  location of the distribution, must be finite.
     * @param sig scale of the distribution, must be finite and greater than zero.
     * @throws IllegalArgumentException if {@code mu} is not finite, or {@code sig} is not finite and greater than
     *                                  zero.
     */
    public CauchyDist(final double mu, final double sig) {
        this.mu = DistributionValidator.requireFinite(mu, MU_NAME);
        this.sig = DistributionValidator.requirePositive(sig, SIG_NAME);
    }

    /**
     * Copy constructor.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    public CauchyDist(final CauchyDist other) {
        mu = other.mu;
        sig = other.sig;
    }

    /**
     * Gets the location of this distribution.
     *
     * @return location of this distribution.
     */
    public double getMu() {
        return mu;
    }

    /**
     * Sets the location of this distribution.
     *
     * @param mu location of the distribution, must be finite.
     * @throws IllegalArgumentException if {@code mu} is not finite (this instance is left unmodified).
     */
    public void setMu(final double mu) {
        this.mu = DistributionValidator.requireFinite(mu, MU_NAME);
    }

    /**
     * Gets the scale of this distribution.
     *
     * @return scale of this distribution.
     */
    public double getSig() {
        return sig;
    }

    /**
     * Sets the scale of this distribution.
     *
     * @param sig scale of the distribution, must be finite and greater than zero.
     * @throws IllegalArgumentException if {@code sig} is not finite and greater than zero (this instance is left
     *                                  unmodified).
     */
    public void setSig(final double sig) {
        this.sig = DistributionValidator.requirePositive(sig, SIG_NAME);
    }

    /**
     * Evaluates the probability density function (p.d.f.) {@code 1 / (pi * sig * (1 + z^2))}, where
     * {@code z = (x - mu) / sig}, of a Cauchy distribution.
     *
     * @param x   value where the p.d.f. is evaluated.
     * @param mu  location of the distribution, must be finite.
     * @param sig scale of the distribution, must be finite and greater than zero.
     * @return density at {@code x}, 0 at infinity, or {@code NaN} if {@code x} is {@code NaN}.
     * @throws IllegalArgumentException if {@code mu} or {@code sig} are not valid.
     */
    public static double p(final double x, final double mu, final double sig) {
        DistributionValidator.requireFinite(mu, MU_NAME);
        DistributionValidator.requirePositive(sig, SIG_NAME);

        final var z = (x - mu) / sig;
        if (Math.abs(z) <= 1.0) {
            return 1.0 / (Math.PI * sig * (1.0 + z * z));
        }

        // written in terms of 1 / z so that z * z cannot overflow before dividing by a small scale
        final var t = 1.0 / z;
        return t / sig * t / (Math.PI * (1.0 + t * t));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double p(final double x) {
        return p(x, mu, sig);
    }

    /**
     * Evaluates the cumulative distribution function (c.d.f.) {@code 0.5 + atan((x - mu) / sig) / pi} of a Cauchy
     * distribution. It is computed with {@code atan2} to keep precision in the far left tail.
     *
     * @param x   value where the c.d.f. is evaluated.
     * @param mu  location of the distribution, must be finite.
     * @param sig scale of the distribution, must be finite and greater than zero.
     * @return probability of being lower than or equal to {@code x}, or {@code NaN} if {@code x} is {@code NaN}.
     * @throws IllegalArgumentException if {@code mu} or {@code sig} are not valid.
     */
    public static double cdf(final double x, final double mu, final double sig) {
        DistributionValidator.requireFinite(mu, MU_NAME);
        DistributionValidator.requirePositive(sig, SIG_NAME);

        return Math.atan2(sig, mu - x) / Math.PI;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double cdf(final double x) {
        return cdf(x, mu, sig);
    }

    /**
     * Evaluates the inverse cumulative distribution function {@code mu + sig * tan(pi * (p - 0.5))} of a Cauchy
     * distribution. In the tails the equivalent cotangent form is used to keep precision.
     *
     * @param p   probability, between 0 and 1 (both excluded).
     * @param mu  location of the distribution, must be finite.
     * @param sig scale of the distribution, must be finite and greater than zero.
     * @return value for which the c.d.f. is equal to {@code p}.
     * @throws IllegalArgumentException if any argument is not valid.
     */
    public static double invcdf(final double p, final double mu, final double sig) {
        DistributionValidator.requireProbability(p);
        DistributionValidator.requireFinite(mu, MU_NAME);
        DistributionValidator.requirePositive(sig, SIG_NAME);

        if (p < LOWER_TAIL) {
            return mu - sig / Math.tan(Math.PI * p);
        }
        if (p > UPPER_TAIL) {
            return mu + sig / Math.tan(Math.PI * (1.0 - p));
        }
        return mu + sig * Math.tan(Math.PI * (p - 0.5));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double invcdf(final double p) {
        return invcdf(p, mu, sig);
    }

    /**
     * Gets the mean, which is undefined for this distribution.
     *
     * @return always {@code NaN}.
     */
    @Override
    public double getMean() {
        return Double.NaN;
    }

    /**
     * Gets the variance, which is undefined for this distribution.
     *
     * @return always {@code NaN}.
     */
    @Override
    public double getVariance() {
        return Double.NaN;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CauchyDist copy() {
        return new CauchyDist(this);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void copyFrom(final CauchyDist other) {
        mu = other.mu;
        sig = other.sig;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void copyTo(final CauchyDist result) {
        result.copyFrom(this);
    }
}
