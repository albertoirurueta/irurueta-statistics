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
 * Contains methods to work with Weibull distributions of scale {@code lambda > 0} and shape {@code k > 0}, whose
 * support is {@code x >= 0}. With {@code z = x / lambda}:
 * <ul>
 *     <li>density: {@code (k / lambda) z^(k - 1) exp(-z^k)};</li>
 *     <li>cumulative distribution function: {@code 1 - exp(-z^k)};</li>
 *     <li>inverse cumulative distribution function: {@code lambda (-log(1 - p))^(1 / k)};</li>
 *     <li>mean: {@code lambda G(1 + 1 / k)}, where {@code G} is the gamma function;</li>
 *     <li>variance: {@code lambda^2 (G(1 + 2 / k) - G(1 + 1 / k)^2)}.</li>
 * </ul>
 * <p>
 * This class is based in Numerical Recipes 3rd ed. section 6.14.6.
 * </p>
 * <p>
 * Instances are serializable and can be deep copied following the contract of {@link Copyable}.
 * </p>
 */
public final class WeibullDist implements ContinuousDistribution, Copyable<WeibullDist> {
    /**
     * Version of the serialized form of this class.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Name of the scale parameter used in error messages.
     */
    private static final String LAMBDA_NAME = "lambda";

    /**
     * Name of the shape parameter used in error messages.
     */
    private static final String K_NAME = "k";

    /**
     * Largest value of {@code 1 / k} for which the variance is computed with a series expansion.
     */
    private static final double SERIES_THRESHOLD = 0.02;

    /**
     * Values of the Riemann zeta function at 2, 3, ..., 12, used by the series expansion of the variance.
     */
    private static final double[] ZETA = {
        1.6449340668482264, 1.2020569031595943, 1.0823232337111382, 1.03692775514337, 1.0173430619844492,
        1.008349277381923, 1.0040773561979444, 1.0020083928260821, 1.000994575127818, 1.0004941886041194,
        1.000246086553308
    };

    /**
     * Scale parameter.
     */
    private double lambda;

    /**
     * Shape parameter.
     */
    private double k;

    /**
     * Constructor.
     *
     * @param lambda scale parameter, finite and greater than zero.
     * @param k      shape parameter, finite and greater than zero.
     * @throws IllegalArgumentException if any parameter is not finite or not greater than zero.
     */
    public WeibullDist(final double lambda, final double k) {
        this.lambda = DistributionValidator.requirePositive(lambda, LAMBDA_NAME);
        this.k = DistributionValidator.requirePositive(k, K_NAME);
    }

    /**
     * Copy constructor.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    public WeibullDist(final WeibullDist other) {
        lambda = other.lambda;
        k = other.k;
    }

    /**
     * Gets the scale parameter.
     *
     * @return scale parameter.
     */
    public double getLambda() {
        return lambda;
    }

    /**
     * Sets the scale parameter.
     *
     * @param lambda scale parameter, finite and greater than zero.
     * @throws IllegalArgumentException if the value is not finite or not greater than zero.
     */
    public void setLambda(final double lambda) {
        this.lambda = DistributionValidator.requirePositive(lambda, LAMBDA_NAME);
    }

    /**
     * Gets the shape parameter.
     *
     * @return shape parameter.
     */
    public double getK() {
        return k;
    }

    /**
     * Sets the shape parameter.
     *
     * @param k shape parameter, finite and greater than zero.
     * @throws IllegalArgumentException if the value is not finite or not greater than zero.
     */
    public void setK(final double k) {
        this.k = DistributionValidator.requirePositive(k, K_NAME);
    }

    /**
     * Evaluates the probability density function (p.d.f.) of a Weibull distribution.
     *
     * @param x      point where the p.d.f. is evaluated.
     * @param lambda scale parameter, finite and greater than zero.
     * @param k      shape parameter, finite and greater than zero.
     * @return density at {@code x}, 0 for negative values. At zero it is {@link Double#POSITIVE_INFINITY} if
     * {@code k < 1}, {@code 1 / lambda} if {@code k = 1} and 0 if {@code k > 1}.
     * @throws IllegalArgumentException if any parameter is not finite or not greater than zero.
     */
    public static double p(final double x, final double lambda, final double k) {
        DistributionValidator.requirePositive(lambda, LAMBDA_NAME);
        DistributionValidator.requirePositive(k, K_NAME);

        if (x < 0.0) {
            return 0.0;
        }

        final var z = x / lambda;
        if (z == 0.0) {
            return densityAtOrigin(lambda, k);
        }

        final var zk = Math.pow(z, k);
        if (Double.isInfinite(zk)) {
            return 0.0;
        }

        return k / lambda * Math.exp((k - 1.0) * Math.log(z) - zk);
    }

    /**
     * Evaluates the probability density function (p.d.f.) of this distribution.
     *
     * @param x point where the p.d.f. is evaluated.
     * @return density at {@code x}.
     */
    @Override
    public double p(final double x) {
        return p(x, lambda, k);
    }

    /**
     * Evaluates the cumulative distribution function (c.d.f.) of a Weibull distribution.
     *
     * @param x      point where the c.d.f. is evaluated.
     * @param lambda scale parameter, finite and greater than zero.
     * @param k      shape parameter, finite and greater than zero.
     * @return probability of the random variable being lower than or equal to {@code x}.
     * @throws IllegalArgumentException if any parameter is not finite or not greater than zero.
     */
    public static double cdf(final double x, final double lambda, final double k) {
        DistributionValidator.requirePositive(lambda, LAMBDA_NAME);
        DistributionValidator.requirePositive(k, K_NAME);

        if (x <= 0.0) {
            return 0.0;
        }

        return -Math.expm1(-Math.pow(x / lambda, k));
    }

    /**
     * Evaluates the cumulative distribution function (c.d.f.) of this distribution.
     *
     * @param x point where the c.d.f. is evaluated.
     * @return probability of the random variable being lower than or equal to {@code x}.
     */
    @Override
    public double cdf(final double x) {
        return cdf(x, lambda, k);
    }

    /**
     * Evaluates the inverse cumulative distribution function of a Weibull distribution.
     *
     * @param p      probability, between 0 and 1 (both excluded).
     * @param lambda scale parameter, finite and greater than zero.
     * @param k      shape parameter, finite and greater than zero.
     * @return value {@code x} for which the c.d.f. is equal to {@code p}.
     * @throws IllegalArgumentException if {@code p} is outside its domain, or if any parameter is not finite or not
     *                                  greater than zero.
     */
    public static double invcdf(final double p, final double lambda, final double k) {
        DistributionValidator.requireProbability(p);
        DistributionValidator.requirePositive(lambda, LAMBDA_NAME);
        DistributionValidator.requirePositive(k, K_NAME);

        return lambda * Math.pow(-Math.log1p(-p), 1.0 / k);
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
        return invcdf(p, lambda, k);
    }

    /**
     * Gets the mean of this distribution.
     *
     * @return the mean, which is {@link Double#POSITIVE_INFINITY} if it exceeds the range of a double.
     */
    @Override
    public double getMean() {
        return Math.exp(Math.log(lambda) + Gamma.gammln(1.0 + 1.0 / k));
    }

    /**
     * Gets the variance of this distribution.
     *
     * @return the variance, which is {@link Double#POSITIVE_INFINITY} if it exceeds the range of a double.
     */
    @Override
    public double getVariance() {
        final var x = 1.0 / k;
        final var logSecondMoment = Gamma.gammln(1.0 + 2.0 * x);
        // ratio of the squared first moment to the second one is exp(-d), where d is the value below
        final var d = x <= SERIES_THRESHOLD
                ? logMomentsDifference(x)
                : logSecondMoment - 2.0 * Gamma.gammln(1.0 + x);

        return Math.exp(2.0 * Math.log(lambda) + logSecondMoment + Math.log(-Math.expm1(-d)));
    }

    /**
     * Creates a deep copy of this instance.
     *
     * @return a new instance with the same parameters.
     */
    @Override
    public WeibullDist copy() {
        return new WeibullDist(this);
    }

    /**
     * Replaces the state of this instance with the state of provided instance.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    @Override
    public void copyFrom(final WeibullDist other) {
        lambda = other.lambda;
        k = other.k;
    }

    /**
     * Copies the state of this instance into provided instance. It is equivalent to {@code result.copyFrom(this)}.
     *
     * @param result instance where the copy is stored.
     * @throws NullPointerException if {@code result} is {@code null}.
     */
    @Override
    public void copyTo(final WeibullDist result) {
        result.copyFrom(this);
    }

    /**
     * Computes the limit of the density at zero.
     *
     * @param lambda scale parameter.
     * @param k      shape parameter.
     * @return the limit of the density at zero.
     */
    private static double densityAtOrigin(final double lambda, final double k) {
        if (k < 1.0) {
            return Double.POSITIVE_INFINITY;
        }
        return k > 1.0 ? 0.0 : 1.0 / lambda;
    }

    /**
     * Computes {@code ln G(1 + 2x) - 2 ln G(1 + x)} for small {@code x} with its Taylor series
     * {@code sum((-1)^n zeta(n) (2^n - 2) x^n / n, n >= 2)}. Subtracting the logarithms of the gamma function
     * directly cancels: the difference is of order {@code x^2} while the error of each logarithm does not decrease
     * with {@code x}.
     *
     * @param x inverse of the shape parameter, not greater than {@link #SERIES_THRESHOLD}.
     * @return the difference of logarithms.
     */
    private static double logMomentsDifference(final double x) {
        var sum = 0.0;
        var power = x;
        var twoPower = 2.0;
        var sign = -1.0;
        var n = 1;
        for (final var zeta : ZETA) {
            n++;
            power *= x;
            twoPower *= 2.0;
            sign = -sign;
            sum += sign * zeta * (twoPower - 2.0) * power / n;
        }
        return sum;
    }
}
