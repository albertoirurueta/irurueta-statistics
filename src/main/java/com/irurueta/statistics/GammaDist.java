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
 * Contains methods to work with gamma distributions of shape {@code alpha > 0} and rate {@code beta > 0}, whose
 * support is {@code x >= 0}:
 * <ul>
 *     <li>density: {@code beta^alpha x^(alpha - 1) exp(-beta x) / G(alpha)}, where {@code G} is the gamma
 *     function;</li>
 *     <li>cumulative distribution function: {@code P(alpha, beta x)}, where {@code P} is the regularized lower
 *     incomplete gamma function;</li>
 *     <li>inverse cumulative distribution function: {@code y / beta}, where {@code P(alpha, y) = p};</li>
 *     <li>mean: {@code alpha / beta};</li>
 *     <li>variance: {@code alpha / beta^2}.</li>
 * </ul>
 * <p>
 * This class is based in Numerical Recipes 3rd ed. section 6.14.9.
 * </p>
 * <p>
 * Instances are serializable and can be deep copied following the contract of {@link Copyable}.
 * </p>
 */
public final class GammaDist implements ContinuousDistribution, Copyable<GammaDist> {
    /**
     * Version of the serialized form of this class.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Name of the shape parameter used in error messages.
     */
    private static final String ALPHA_NAME = "alpha";

    /**
     * Name of the rate parameter used in error messages.
     */
    private static final String BETA_NAME = "beta";

    /**
     * Shape parameter.
     */
    private double alpha;

    /**
     * Rate parameter.
     */
    private double beta;

    /**
     * Constructor.
     *
     * @param alpha shape parameter, finite and greater than zero.
     * @param beta  rate parameter, finite and greater than zero.
     * @throws IllegalArgumentException if any parameter is not finite or not greater than zero.
     */
    public GammaDist(final double alpha, final double beta) {
        this.alpha = DistributionValidator.requirePositive(alpha, ALPHA_NAME);
        this.beta = DistributionValidator.requirePositive(beta, BETA_NAME);
    }

    /**
     * Copy constructor.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    public GammaDist(final GammaDist other) {
        alpha = other.alpha;
        beta = other.beta;
    }

    /**
     * Gets the shape parameter.
     *
     * @return shape parameter.
     */
    public double getAlpha() {
        return alpha;
    }

    /**
     * Sets the shape parameter.
     *
     * @param alpha shape parameter, finite and greater than zero.
     * @throws IllegalArgumentException if the value is not finite or not greater than zero.
     */
    public void setAlpha(final double alpha) {
        this.alpha = DistributionValidator.requirePositive(alpha, ALPHA_NAME);
    }

    /**
     * Gets the rate parameter.
     *
     * @return rate parameter.
     */
    public double getBeta() {
        return beta;
    }

    /**
     * Sets the rate parameter.
     *
     * @param beta rate parameter, finite and greater than zero.
     * @throws IllegalArgumentException if the value is not finite or not greater than zero.
     */
    public void setBeta(final double beta) {
        this.beta = DistributionValidator.requirePositive(beta, BETA_NAME);
    }

    /**
     * Evaluates the probability density function (p.d.f.) of a gamma distribution.
     *
     * @param x     point where the p.d.f. is evaluated.
     * @param alpha shape parameter, finite and greater than zero.
     * @param beta  rate parameter, finite and greater than zero.
     * @return density at {@code x}, 0 for negative values. At zero it is {@link Double#POSITIVE_INFINITY} if
     * {@code alpha < 1}, {@code beta} if {@code alpha = 1} and 0 if {@code alpha > 1}.
     * @throws IllegalArgumentException if any parameter is not finite or not greater than zero.
     */
    public static double p(final double x, final double alpha, final double beta) {
        DistributionValidator.requirePositive(alpha, ALPHA_NAME);
        DistributionValidator.requirePositive(beta, BETA_NAME);

        if (x < 0.0) {
            return 0.0;
        }
        if (x == 0.0) {
            return densityAtOrigin(alpha, beta);
        }

        final var z = beta * x;
        if (Double.isInfinite(z)) {
            return 0.0;
        }

        // the logarithm of z is split so that it remains finite when the product underflows
        final var logBeta = Math.log(beta);
        return Math.exp(logBeta + (alpha - 1.0) * (logBeta + Math.log(x)) - z - Gamma.gammln(alpha));
    }

    /**
     * Evaluates the probability density function (p.d.f.) of this distribution.
     *
     * @param x point where the p.d.f. is evaluated.
     * @return density at {@code x}.
     */
    @Override
    public double p(final double x) {
        return p(x, alpha, beta);
    }

    /**
     * Evaluates the cumulative distribution function (c.d.f.) of a gamma distribution.
     *
     * @param x     point where the c.d.f. is evaluated.
     * @param alpha shape parameter, finite and greater than zero.
     * @param beta  rate parameter, finite and greater than zero.
     * @return probability of the random variable being lower than or equal to {@code x}.
     * @throws IllegalArgumentException       if any parameter is not finite or not greater than zero.
     * @throws MaxIterationsExceededException if the numerical computation does not converge.
     */
    public static double cdf(final double x, final double alpha, final double beta)
            throws MaxIterationsExceededException {
        DistributionValidator.requirePositive(alpha, ALPHA_NAME);
        DistributionValidator.requirePositive(beta, BETA_NAME);

        if (Double.isNaN(x)) {
            return Double.NaN;
        }
        if (x <= 0.0) {
            return 0.0;
        }

        final var z = beta * x;
        if (Double.isInfinite(z)) {
            return 1.0;
        }

        return new Gamma().gammp(alpha, z);
    }

    /**
     * Evaluates the cumulative distribution function (c.d.f.) of this distribution.
     *
     * @param x point where the c.d.f. is evaluated.
     * @return probability of the random variable being lower than or equal to {@code x}.
     * @throws MaxIterationsExceededException if the numerical computation does not converge.
     */
    @Override
    public double cdf(final double x) throws MaxIterationsExceededException {
        return cdf(x, alpha, beta);
    }

    /**
     * Evaluates the inverse cumulative distribution function of a gamma distribution.
     *
     * @param p     probability, between 0 and 1 (both excluded).
     * @param alpha shape parameter, finite and greater than zero.
     * @param beta  rate parameter, finite and greater than zero.
     * @return value {@code x} for which the c.d.f. is equal to {@code p}.
     * @throws IllegalArgumentException       if {@code p} is outside its domain, or if any parameter is not finite or
     *                                        not greater than zero.
     * @throws MaxIterationsExceededException if the numerical computation does not converge.
     */
    public static double invcdf(final double p, final double alpha, final double beta)
            throws MaxIterationsExceededException {
        DistributionValidator.requireProbability(p);
        DistributionValidator.requirePositive(alpha, ALPHA_NAME);
        DistributionValidator.requirePositive(beta, BETA_NAME);

        return new Gamma().invgammp(p, alpha) / beta;
    }

    /**
     * Evaluates the inverse cumulative distribution function of this distribution.
     *
     * @param p probability, between 0 and 1 (both excluded).
     * @return value {@code x} for which the c.d.f. is equal to {@code p}.
     * @throws IllegalArgumentException       if {@code p} is outside its domain.
     * @throws MaxIterationsExceededException if the numerical computation does not converge.
     */
    @Override
    public double invcdf(final double p) throws MaxIterationsExceededException {
        return invcdf(p, alpha, beta);
    }

    /**
     * Gets the mean of this distribution.
     *
     * @return the mean, which is {@link Double#POSITIVE_INFINITY} if it exceeds the range of a double.
     */
    @Override
    public double getMean() {
        return alpha / beta;
    }

    /**
     * Gets the variance of this distribution.
     *
     * @return the variance, which is {@link Double#POSITIVE_INFINITY} if it exceeds the range of a double.
     */
    @Override
    public double getVariance() {
        // divided twice to avoid overflow or underflow of the squared rate
        return alpha / beta / beta;
    }

    /**
     * Creates a deep copy of this instance.
     *
     * @return a new instance with the same parameters.
     */
    @Override
    public GammaDist copy() {
        return new GammaDist(this);
    }

    /**
     * Replaces the state of this instance with the state of provided instance.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    @Override
    public void copyFrom(final GammaDist other) {
        alpha = other.alpha;
        beta = other.beta;
    }

    /**
     * Copies the state of this instance into provided instance. It is equivalent to {@code result.copyFrom(this)}.
     *
     * @param result instance where the copy is stored.
     * @throws NullPointerException if {@code result} is {@code null}.
     */
    @Override
    public void copyTo(final GammaDist result) {
        result.copyFrom(this);
    }

    /**
     * Computes the limit of the density at zero.
     *
     * @param alpha shape parameter.
     * @param beta  rate parameter.
     * @return the limit of the density at zero.
     */
    private static double densityAtOrigin(final double alpha, final double beta) {
        if (alpha < 1.0) {
            return Double.POSITIVE_INFINITY;
        }
        return alpha > 1.0 ? 0.0 : beta;
    }
}
