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
 * Logistic distribution with mean {@code mu} and standard deviation {@code sig}, as defined in Numerical Recipes
 * 3rd ed. section 6.14.4. Its support is the whole real line.
 * <p>
 * With {@code z = pi (x - mu) / (sqrt(3) sig)}:
 * </p>
 * <ul>
 *     <li>density: {@code p(x) = pi e^(-z) / (sqrt(3) sig (1 + e^(-z))^2)}</li>
 *     <li>cumulative distribution: {@code cdf(x) = 1 / (1 + e^(-z))}</li>
 *     <li>inverse cumulative distribution: {@code invcdf(p) = mu + (sqrt(3) sig / pi) log(p / (1 - p))}</li>
 *     <li>mean: {@code mu}</li>
 *     <li>variance: {@code sig^2}</li>
 * </ul>
 * <p>
 * Note that {@code sig} is the standard deviation, not the scale parameter {@code s = sig sqrt(3) / pi} often used to
 * define this distribution.
 * </p>
 * <p>
 * Instances are serializable and can be deep copied following the contract of {@link Copyable}. They are not
 * thread-safe.
 * </p>
 */
public final class LogisticDist implements ContinuousDistribution, Copyable<LogisticDist> {
    /**
     * Version of the serialized form of this class.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Ratio between the scale parameter of the distribution and its standard deviation.
     */
    private static final double SCALE_FACTOR = Math.sqrt(3.0) / Math.PI;

    /**
     * Lowest probability for which the inverse c.d.f. is computed around the median.
     */
    private static final double CENTRAL_MIN_PROBABILITY = 0.25;

    /**
     * Highest probability for which the inverse c.d.f. is computed around the median.
     */
    private static final double CENTRAL_MAX_PROBABILITY = 0.75;

    /**
     * Name of the mean parameter, used in error messages.
     */
    private static final String MU_NAME = "mu";

    /**
     * Name of the standard deviation parameter, used in error messages.
     */
    private static final String SIG_NAME = "sig";

    /**
     * Mean of the distribution.
     */
    private double mu;

    /**
     * Standard deviation of the distribution.
     */
    private double sig;

    /**
     * Constructor.
     *
     * @param mu  mean of the distribution. Must be finite.
     * @param sig standard deviation of the distribution. Must be finite and greater than zero.
     * @throws IllegalArgumentException if any parameter is invalid.
     */
    public LogisticDist(final double mu, final double sig) {
        this.mu = DistributionValidator.requireFinite(mu, MU_NAME);
        this.sig = DistributionValidator.requirePositive(sig, SIG_NAME);
    }

    /**
     * Copy constructor.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    public LogisticDist(final LogisticDist other) {
        mu = other.mu;
        sig = other.sig;
    }

    /**
     * Gets the location parameter of the distribution, which is its mean.
     *
     * @return mean of the distribution.
     */
    public double getMu() {
        return mu;
    }

    /**
     * Sets the location parameter of the distribution, which is its mean.
     *
     * @param mu mean of the distribution. Must be finite.
     * @throws IllegalArgumentException if {@code mu} is not finite (this instance is left unmodified).
     */
    public void setMu(final double mu) {
        this.mu = DistributionValidator.requireFinite(mu, MU_NAME);
    }

    /**
     * Gets the standard deviation of the distribution.
     *
     * @return standard deviation of the distribution.
     */
    public double getSig() {
        return sig;
    }

    /**
     * Sets the standard deviation of the distribution.
     *
     * @param sig standard deviation of the distribution. Must be finite and greater than zero.
     * @throws IllegalArgumentException if {@code sig} is invalid (this instance is left unmodified).
     */
    public void setSig(final double sig) {
        this.sig = DistributionValidator.requirePositive(sig, SIG_NAME);
    }

    /**
     * Evaluates the probability density function of a logistic distribution.
     *
     * @param x   value where the density is evaluated.
     * @param mu  mean of the distribution. Must be finite.
     * @param sig standard deviation of the distribution. Must be finite and greater than zero.
     * @return density at {@code x}, 0 at infinity or {@code NaN} if {@code x} is {@code NaN}.
     * @throws IllegalArgumentException if any parameter is invalid.
     */
    public static double p(final double x, final double mu, final double sig) {
        DistributionValidator.requireFinite(mu, MU_NAME);
        DistributionValidator.requirePositive(sig, SIG_NAME);

        final var scale = SCALE_FACTOR * sig;
        // the density is symmetric, so the decaying exponential is used to avoid overflow
        final var e = Math.exp(-Math.abs((x - mu) / scale));
        final var denominator = 1.0 + e;
        return e / (denominator * denominator) / scale;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double p(final double x) {
        return p(x, mu, sig);
    }

    /**
     * Evaluates the cumulative distribution function of a logistic distribution.
     *
     * @param x   value where the c.d.f. is evaluated.
     * @param mu  mean of the distribution. Must be finite.
     * @param sig standard deviation of the distribution. Must be finite and greater than zero.
     * @return probability of being lower than or equal to {@code x}, or {@code NaN} if {@code x} is {@code NaN}.
     * @throws IllegalArgumentException if any parameter is invalid.
     */
    public static double cdf(final double x, final double mu, final double sig) {
        DistributionValidator.requireFinite(mu, MU_NAME);
        DistributionValidator.requirePositive(sig, SIG_NAME);

        final var z = (x - mu) / (SCALE_FACTOR * sig);
        final var e = Math.exp(-Math.abs(z));
        return (z >= 0.0 ? 1.0 : e) / (1.0 + e);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double cdf(final double x) {
        return cdf(x, mu, sig);
    }

    /**
     * Evaluates the inverse cumulative distribution function of a logistic distribution.
     *
     * @param p   probability, between 0 and 1 (both excluded).
     * @param mu  mean of the distribution. Must be finite.
     * @param sig standard deviation of the distribution. Must be finite and greater than zero.
     * @return value whose c.d.f. is {@code p}.
     * @throws IllegalArgumentException if {@code p} or any parameter is invalid.
     */
    public static double invcdf(final double p, final double mu, final double sig) {
        DistributionValidator.requireProbability(p);
        DistributionValidator.requireFinite(mu, MU_NAME);
        DistributionValidator.requirePositive(sig, SIG_NAME);

        return mu + SCALE_FACTOR * sig * logit(p);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double invcdf(final double p) {
        return invcdf(p, mu, sig);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double getMean() {
        return mu;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double getVariance() {
        return sig * sig;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public LogisticDist copy() {
        return new LogisticDist(this);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void copyFrom(final LogisticDist other) {
        mu = other.mu;
        sig = other.sig;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void copyTo(final LogisticDist result) {
        result.copyFrom(this);
    }

    /**
     * Computes {@code log(p / (1 - p))} without losing relative precision near the median, where it vanishes.
     *
     * @param p probability, between 0 and 1 (both excluded).
     * @return the log-odds of {@code p}.
     */
    private static double logit(final double p) {
        if (p >= CENTRAL_MIN_PROBABILITY && p <= CENTRAL_MAX_PROBABILITY) {
            // 2 p - 1 is exact in this range
            return Math.log1p((2.0 * p - 1.0) / (1.0 - p));
        }
        return Math.log(p) - Math.log1p(-p);
    }
}
