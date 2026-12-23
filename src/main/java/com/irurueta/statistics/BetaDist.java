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
 * Contains methods to work with Beta distributions of shape parameters {@code alpha > 0} and {@code beta > 0}, whose
 * support is {@code 0 <= x <= 1}. With {@code a = alpha} and {@code b = beta}:
 * <ul>
 *     <li>density: {@code x^(a - 1) (1 - x)^(b - 1) / B(a, b)}, where {@code B} is the beta function;</li>
 *     <li>cumulative distribution function: the regularized incomplete beta function {@code I_x(a, b)};</li>
 *     <li>inverse cumulative distribution function: the inverse on {@code x} of {@code I_x(a, b)};</li>
 *     <li>mean: {@code a / (a + b)};</li>
 *     <li>variance: {@code a b / ((a + b)^2 (a + b + 1))}.</li>
 * </ul>
 * <p>
 * When both parameters are equal to 1 this is the uniform distribution on {@code [0, 1]}.
 * </p>
 * <p>
 * The accuracy of the cumulative distribution function and of its inverse is that of {@link Beta}. Close to
 * {@code x = 1} the spacing between doubles limits how well a probability can be recovered after inverting it, very
 * large parameters reduce the relative accuracy, and a quantile below the range of a double is returned as
 * {@link Double#MIN_VALUE}.
 * </p>
 * <p>
 * This class is based in Numerical Recipes 3rd ed. section 6.14.11.
 * </p>
 * <p>
 * Instances are serializable and can be deep copied following the contract of {@link Copyable}.
 * </p>
 */
public final class BetaDist implements ContinuousDistribution, Copyable<BetaDist> {
    /**
     * Version of the serialized form of this class.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Name of the first shape parameter used in error messages.
     */
    private static final String ALPHA_NAME = "alpha";

    /**
     * Name of the second shape parameter used in error messages.
     */
    private static final String BETA_NAME = "beta";

    /**
     * First shape parameter.
     */
    private double alpha;

    /**
     * Second shape parameter.
     */
    private double beta;

    /**
     * Constructor.
     *
     * @param alpha first shape parameter, finite and greater than zero.
     * @param beta  second shape parameter, finite and greater than zero.
     * @throws IllegalArgumentException if any parameter is not finite or not greater than zero.
     */
    public BetaDist(final double alpha, final double beta) {
        this.alpha = DistributionValidator.requirePositive(alpha, ALPHA_NAME);
        this.beta = DistributionValidator.requirePositive(beta, BETA_NAME);
    }

    /**
     * Copy constructor.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    public BetaDist(final BetaDist other) {
        alpha = other.alpha;
        beta = other.beta;
    }

    /**
     * Gets the first shape parameter.
     *
     * @return first shape parameter.
     */
    public double getAlpha() {
        return alpha;
    }

    /**
     * Sets the first shape parameter.
     *
     * @param alpha first shape parameter, finite and greater than zero.
     * @throws IllegalArgumentException if the value is not finite or not greater than zero.
     */
    public void setAlpha(final double alpha) {
        this.alpha = DistributionValidator.requirePositive(alpha, ALPHA_NAME);
    }

    /**
     * Gets the second shape parameter.
     *
     * @return second shape parameter.
     */
    public double getBeta() {
        return beta;
    }

    /**
     * Sets the second shape parameter.
     *
     * @param beta second shape parameter, finite and greater than zero.
     * @throws IllegalArgumentException if the value is not finite or not greater than zero.
     */
    public void setBeta(final double beta) {
        this.beta = DistributionValidator.requirePositive(beta, BETA_NAME);
    }

    /**
     * Evaluates the probability density function (p.d.f.) of a Beta distribution.
     *
     * @param x     point where the p.d.f. is evaluated.
     * @param alpha first shape parameter, finite and greater than zero.
     * @param beta  second shape parameter, finite and greater than zero.
     * @return density at {@code x}, 0 outside {@code [0, 1]}. At zero it is {@link Double#POSITIVE_INFINITY} if
     * {@code alpha < 1}, {@code beta} if {@code alpha = 1} and 0 if {@code alpha > 1}. At one it is
     * {@link Double#POSITIVE_INFINITY} if {@code beta < 1}, {@code alpha} if {@code beta = 1} and 0 if
     * {@code beta > 1}.
     * @throws IllegalArgumentException if any parameter is not finite or not greater than zero.
     */
    public static double p(final double x, final double alpha, final double beta) {
        DistributionValidator.requirePositive(alpha, ALPHA_NAME);
        DistributionValidator.requirePositive(beta, BETA_NAME);

        if (x < 0.0 || x > 1.0) {
            return 0.0;
        }
        if (x == 0.0) {
            return densityAtEnd(alpha, beta);
        }
        if (x == 1.0) {
            return densityAtEnd(beta, alpha);
        }

        return Math.exp((alpha - 1.0) * Math.log(x) + (beta - 1.0) * Math.log1p(-x)
                + Gamma.gammln(alpha + beta) - Gamma.gammln(alpha) - Gamma.gammln(beta));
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
     * Evaluates the cumulative distribution function (c.d.f.) of a Beta distribution.
     *
     * @param x     point where the c.d.f. is evaluated.
     * @param alpha first shape parameter, finite and greater than zero.
     * @param beta  second shape parameter, finite and greater than zero.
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
        if (x >= 1.0) {
            return 1.0;
        }

        return Beta.betai(alpha, beta, x);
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
     * Evaluates the inverse cumulative distribution function of a Beta distribution.
     *
     * @param p     probability, between 0 and 1 (both excluded).
     * @param alpha first shape parameter, finite and greater than zero.
     * @param beta  second shape parameter, finite and greater than zero.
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

        return Beta.invbetai(p, alpha, beta);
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
     * @return the mean.
     */
    @Override
    public double getMean() {
        return alpha / (alpha + beta);
    }

    /**
     * Gets the variance of this distribution.
     *
     * @return the variance.
     */
    @Override
    public double getVariance() {
        // the product of the parameters is not computed because it may overflow or underflow
        final var sum = alpha + beta;
        return alpha / sum * (beta / sum) / (sum + 1.0);
    }

    /**
     * Creates a deep copy of this instance.
     *
     * @return a new instance with the same parameters.
     */
    @Override
    public BetaDist copy() {
        return new BetaDist(this);
    }

    /**
     * Replaces the state of this instance with the state of provided instance.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    @Override
    public void copyFrom(final BetaDist other) {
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
    public void copyTo(final BetaDist result) {
        result.copyFrom(this);
    }

    /**
     * Computes the limit of the density at one end of the support.
     *
     * @param near shape parameter associated to that end: {@code alpha} at zero and {@code beta} at one.
     * @param far  the other shape parameter.
     * @return the limit of the density.
     */
    private static double densityAtEnd(final double near, final double far) {
        if (near < 1.0) {
            return Double.POSITIVE_INFINITY;
        }
        return near > 1.0 ? 0.0 : far;
    }
}
