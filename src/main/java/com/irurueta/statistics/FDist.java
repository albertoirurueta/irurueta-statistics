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
 * Contains methods to work with F (Fisher-Snedecor) distributions of {@code nu1 > 0} and {@code nu2 > 0} degrees of
 * freedom, whose support is {@code x >= 0}. With {@code w = nu1 x / (nu2 + nu1 x)}, {@code I} the regularized
 * incomplete beta function and {@code B} the beta function:
 * <ul>
 *     <li>density: {@code w^(nu1 / 2) (1 - w)^(nu2 / 2) / (x B(nu1 / 2, nu2 / 2))};</li>
 *     <li>cumulative distribution function: {@code I_w(nu1 / 2, nu2 / 2)};</li>
 *     <li>inverse cumulative distribution function: {@code nu2 u / (nu1 (1 - u))}, where {@code u} solves
 *     {@code I_u(nu1 / 2, nu2 / 2) = p};</li>
 *     <li>mean: {@code nu2 / (nu2 - 2)} if {@code nu2 > 2}, infinite otherwise;</li>
 *     <li>variance: {@code 2 nu2^2 (nu1 + nu2 - 2) / (nu1 (nu2 - 2)^2 (nu2 - 4))} if {@code nu2 > 4}, infinite
 *     otherwise.</li>
 * </ul>
 * <p>
 * This class is based in Numerical Recipes 3rd ed. section 6.14.10.
 * </p>
 * <p>
 * Instances are serializable and can be deep copied following the contract of {@link Copyable}.
 * </p>
 */
public final class FDist implements ContinuousDistribution, Copyable<FDist> {
    /**
     * Version of the serialized form of this class.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Name of the first degrees of freedom parameter used in error messages.
     */
    private static final String NU1_NAME = "nu1";

    /**
     * Name of the second degrees of freedom parameter used in error messages.
     */
    private static final String NU2_NAME = "nu2";

    /**
     * Value of {@code nu2} above which the variance is finite.
     */
    private static final double VARIANCE_THRESHOLD = 4.0;

    /**
     * Degrees of freedom of the numerator.
     */
    private double nu1;

    /**
     * Degrees of freedom of the denominator.
     */
    private double nu2;

    /**
     * Constructor.
     *
     * @param nu1 degrees of freedom of the numerator, finite and greater than zero.
     * @param nu2 degrees of freedom of the denominator, finite and greater than zero.
     * @throws IllegalArgumentException if any parameter is not finite or not greater than zero.
     */
    public FDist(final double nu1, final double nu2) {
        this.nu1 = DistributionValidator.requirePositive(nu1, NU1_NAME);
        this.nu2 = DistributionValidator.requirePositive(nu2, NU2_NAME);
    }

    /**
     * Copy constructor.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    public FDist(final FDist other) {
        nu1 = other.nu1;
        nu2 = other.nu2;
    }

    /**
     * Gets the degrees of freedom of the numerator.
     *
     * @return degrees of freedom of the numerator.
     */
    public double getNu1() {
        return nu1;
    }

    /**
     * Sets the degrees of freedom of the numerator.
     *
     * @param nu1 degrees of freedom of the numerator, finite and greater than zero.
     * @throws IllegalArgumentException if the value is not finite or not greater than zero.
     */
    public void setNu1(final double nu1) {
        this.nu1 = DistributionValidator.requirePositive(nu1, NU1_NAME);
    }

    /**
     * Gets the degrees of freedom of the denominator.
     *
     * @return degrees of freedom of the denominator.
     */
    public double getNu2() {
        return nu2;
    }

    /**
     * Sets the degrees of freedom of the denominator.
     *
     * @param nu2 degrees of freedom of the denominator, finite and greater than zero.
     * @throws IllegalArgumentException if the value is not finite or not greater than zero.
     */
    public void setNu2(final double nu2) {
        this.nu2 = DistributionValidator.requirePositive(nu2, NU2_NAME);
    }

    /**
     * Evaluates the probability density function (p.d.f.) of an F distribution.
     *
     * @param x   point where the p.d.f. is evaluated.
     * @param nu1 degrees of freedom of the numerator, finite and greater than zero.
     * @param nu2 degrees of freedom of the denominator, finite and greater than zero.
     * @return density at {@code x}, 0 for negative values. At zero it is {@link Double#POSITIVE_INFINITY} if
     * {@code nu1 < 2}, 1 if {@code nu1 = 2} and 0 if {@code nu1 > 2}.
     * @throws IllegalArgumentException if any parameter is not finite or not greater than zero.
     */
    public static double p(final double x, final double nu1, final double nu2) {
        DistributionValidator.requirePositive(nu1, NU1_NAME);
        DistributionValidator.requirePositive(nu2, NU2_NAME);

        if (Double.isNaN(x)) {
            return Double.NaN;
        }
        if (x < 0.0 || x == Double.POSITIVE_INFINITY) {
            return 0.0;
        }
        if (x == 0.0) {
            return densityAtOrigin(nu1);
        }

        final var a = 0.5 * nu1;
        final var b = 0.5 * nu2;

        // logarithms of w and 1 - w are obtained from the odds w / (1 - w), so that none of them cancels
        final var odds = nu1 * x / nu2;
        final var logOdds = Double.isFinite(odds) && odds >= Double.MIN_NORMAL
                ? Math.log(odds)
                : Math.log(nu1) - Math.log(nu2) + Math.log(x);
        final var logSum = Math.log1p(Math.exp(-Math.abs(logOdds)));
        final var logW = Math.min(logOdds, 0.0) - logSum;
        final var logComplement = -Math.max(logOdds, 0.0) - logSum;

        return Math.exp(a * logW + b * logComplement - Math.log(x)
                + Gamma.gammln(a + b) - Gamma.gammln(a) - Gamma.gammln(b));
    }

    /**
     * Evaluates the probability density function (p.d.f.) of this distribution.
     *
     * @param x point where the p.d.f. is evaluated.
     * @return density at {@code x}.
     */
    @Override
    public double p(final double x) {
        return p(x, nu1, nu2);
    }

    /**
     * Evaluates the cumulative distribution function (c.d.f.) of an F distribution.
     *
     * @param x   point where the c.d.f. is evaluated.
     * @param nu1 degrees of freedom of the numerator, finite and greater than zero.
     * @param nu2 degrees of freedom of the denominator, finite and greater than zero.
     * @return probability of the random variable being lower than or equal to {@code x}.
     * @throws IllegalArgumentException       if any parameter is not finite or not greater than zero.
     * @throws MaxIterationsExceededException if convergence cannot be reached.
     */
    public static double cdf(final double x, final double nu1, final double nu2)
            throws MaxIterationsExceededException {
        DistributionValidator.requirePositive(nu1, NU1_NAME);
        DistributionValidator.requirePositive(nu2, NU2_NAME);

        if (Double.isNaN(x)) {
            return Double.NaN;
        }
        if (x <= 0.0) {
            return 0.0;
        }
        if (x == Double.POSITIVE_INFINITY) {
            return 1.0;
        }

        final var a = 0.5 * nu1;
        final var b = 0.5 * nu2;

        // w and its complement are both computed directly, avoiding overflow of nu1 * x and cancellation of 1 - w
        final var product = nu1 * x;
        final double w;
        final double complement;
        if (product <= nu2) {
            final var odds = product / nu2;
            w = odds / (1.0 + odds);
            complement = 1.0 / (1.0 + odds);
        } else {
            final var inverseOdds = Double.isFinite(product) ? nu2 / product : nu2 / nu1 / x;
            w = 1.0 / (1.0 + inverseOdds);
            complement = inverseOdds / (1.0 + inverseOdds);
        }

        if (w < (a + 1.0) / (a + b + 2.0)) {
            return Beta.betai(a, b, w);
        }
        return 1.0 - Beta.betai(b, a, complement);
    }

    /**
     * Evaluates the cumulative distribution function (c.d.f.) of this distribution.
     *
     * @param x point where the c.d.f. is evaluated.
     * @return probability of the random variable being lower than or equal to {@code x}.
     * @throws MaxIterationsExceededException if convergence cannot be reached.
     */
    @Override
    public double cdf(final double x) throws MaxIterationsExceededException {
        return cdf(x, nu1, nu2);
    }

    /**
     * Evaluates the inverse cumulative distribution function of an F distribution.
     *
     * @param p   probability, between 0 and 1 (both excluded).
     * @param nu1 degrees of freedom of the numerator, finite and greater than zero.
     * @param nu2 degrees of freedom of the denominator, finite and greater than zero.
     * @return value {@code x} for which the c.d.f. is equal to {@code p}, which is
     * {@link Double#POSITIVE_INFINITY} if it exceeds the range of a double.
     * @throws IllegalArgumentException       if {@code p} is outside its domain, or if any parameter is not finite or
     *                                        not greater than zero.
     * @throws MaxIterationsExceededException if convergence cannot be reached.
     */
    public static double invcdf(final double p, final double nu1, final double nu2)
            throws MaxIterationsExceededException {
        DistributionValidator.requireProbability(p);
        DistributionValidator.requirePositive(nu1, NU1_NAME);
        DistributionValidator.requirePositive(nu2, NU2_NAME);

        final var a = 0.5 * nu1;
        final var b = 0.5 * nu2;
        final var u = Beta.invbetai(p, a, b);

        // Above 0.5 the complement 1 - u loses precision, so it is obtained by inverting the complementary function.
        // This requires 1 - p, which in turn cannot represent tiny probabilities, so it is only done when the error
        // of 1 - p is smaller than the one of 1 - u.
        if (u > 0.5 && (p >= 0.5 || 1.0 - u < p)) {
            final var complement = Beta.invbetai(1.0 - p, b, a);
            // the smallest double means that the complement is below the range of a double
            if (complement <= Double.MIN_VALUE) {
                return Double.POSITIVE_INFINITY;
            }
            return nu2 / nu1 * ((1.0 - complement) / complement);
        }
        return nu2 / nu1 * (u / (1.0 - u));
    }

    /**
     * Evaluates the inverse cumulative distribution function of this distribution.
     *
     * @param p probability, between 0 and 1 (both excluded).
     * @return value {@code x} for which the c.d.f. is equal to {@code p}.
     * @throws IllegalArgumentException       if {@code p} is outside its domain.
     * @throws MaxIterationsExceededException if convergence cannot be reached.
     */
    @Override
    public double invcdf(final double p) throws MaxIterationsExceededException {
        return invcdf(p, nu1, nu2);
    }

    /**
     * Gets the mean of this distribution.
     *
     * @return the mean, which is {@link Double#POSITIVE_INFINITY} if {@code nu2 <= 2}.
     */
    @Override
    public double getMean() {
        return nu2 > 2.0 ? nu2 / (nu2 - 2.0) : Double.POSITIVE_INFINITY;
    }

    /**
     * Gets the variance of this distribution.
     *
     * @return the variance, which is {@link Double#POSITIVE_INFINITY} if {@code nu2 <= 4}.
     */
    @Override
    public double getVariance() {
        if (nu2 <= VARIANCE_THRESHOLD) {
            return Double.POSITIVE_INFINITY;
        }

        // factors are grouped as ratios to prevent overflow for large degrees of freedom
        final var mean = getMean();
        return 2.0 * mean * mean * (1.0 + (nu2 - 2.0) / nu1) / (nu2 - VARIANCE_THRESHOLD);
    }

    /**
     * Creates a deep copy of this instance.
     *
     * @return a new instance with the same parameters.
     */
    @Override
    public FDist copy() {
        return new FDist(this);
    }

    /**
     * Replaces the state of this instance with the state of provided instance.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    @Override
    public void copyFrom(final FDist other) {
        nu1 = other.nu1;
        nu2 = other.nu2;
    }

    /**
     * Copies the state of this instance into provided instance. It is equivalent to {@code result.copyFrom(this)}.
     *
     * @param result instance where the copy is stored.
     * @throws NullPointerException if {@code result} is {@code null}.
     */
    @Override
    public void copyTo(final FDist result) {
        result.copyFrom(this);
    }

    /**
     * Computes the limit of the density at zero.
     *
     * @param nu1 degrees of freedom of the numerator.
     * @return the limit of the density at zero.
     */
    private static double densityAtOrigin(final double nu1) {
        if (nu1 < 2.0) {
            return Double.POSITIVE_INFINITY;
        }
        return nu1 > 2.0 ? 0.0 : 1.0;
    }
}
