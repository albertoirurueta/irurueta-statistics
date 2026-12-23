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
 * Geometric distribution of the number of failures before the first success in a sequence of independent trials, each
 * one succeeding with probability {@code s}, where {@code 0 < s < 1}. It is supported on {@code k = 0, 1, 2, ...}.
 * <p>
 * The probability mass function is {@code p(k) = s (1 - s)^k} and the cumulative distribution function is
 * {@code cdf(k) = P(X <= k) = 1 - (1 - s)^(k + 1)}. Both are 0 for negative {@code k}.
 * </p>
 * <p>
 * The success probability is accessed with {@link #getSuccessProbability()} and
 * {@link #setSuccessProbability(double)}, to avoid confusion with the probability mass function {@code p}.
 * </p>
 * <p>
 * Instances are serializable and can be deep copied following the contract of {@link Copyable}.
 * </p>
 */
public final class GeometricDist implements DiscreteDistribution, Copyable<GeometricDist> {

    /**
     * Version of the serialized form of this class.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Name of the success probability parameter, used in error messages.
     */
    private static final String SUCCESS_PROBABILITY_NAME = "successProbability";

    /**
     * Probability of success of each trial.
     */
    private double successProbability;

    /**
     * Constructor.
     *
     * @param successProbability probability of success of each trial.
     * @throws IllegalArgumentException if {@code successProbability} is not between 0 and 1 (both excluded).
     */
    public GeometricDist(final double successProbability) {
        this.successProbability = requireSuccessProbability(successProbability);
    }

    /**
     * Copy constructor.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    public GeometricDist(final GeometricDist other) {
        successProbability = other.successProbability;
    }

    /**
     * Gets the probability of success of each trial.
     *
     * @return probability of success.
     */
    public double getSuccessProbability() {
        return successProbability;
    }

    /**
     * Sets the probability of success of each trial.
     *
     * @param successProbability probability of success of each trial.
     * @throws IllegalArgumentException if {@code successProbability} is not between 0 and 1 (both excluded) (this
     *                                  instance is left unmodified).
     */
    public void setSuccessProbability(final double successProbability) {
        this.successProbability = requireSuccessProbability(successProbability);
    }

    /**
     * Evaluates the probability mass function of a geometric distribution,
     * {@code s (1 - s)^k} for {@code k >= 0} and 0 otherwise.
     *
     * @param k                  number of failures where the probability is evaluated.
     * @param successProbability probability of success of each trial.
     * @return probability of having exactly {@code k} failures before the first success.
     * @throws IllegalArgumentException if {@code successProbability} is not between 0 and 1 (both excluded).
     */
    public static double p(final int k, final double successProbability) {
        requireSuccessProbability(successProbability);
        if (k < 0) {
            return 0.0;
        }
        return successProbability * Math.exp(k * Math.log1p(-successProbability));
    }

    /**
     * Evaluates the probability mass function of this distribution.
     *
     * @param k number of failures where the probability is evaluated.
     * @return probability of having exactly {@code k} failures before the first success.
     */
    @Override
    public double p(final int k) {
        return p(k, successProbability);
    }

    /**
     * Evaluates the cumulative distribution function of a geometric distribution,
     * {@code 1 - (1 - s)^(k + 1)} for {@code k >= 0} and 0 otherwise.
     *
     * @param k                  number of failures where the cumulative distribution function is evaluated.
     * @param successProbability probability of success of each trial.
     * @return probability of having at most {@code k} failures before the first success.
     * @throws IllegalArgumentException if {@code successProbability} is not between 0 and 1 (both excluded).
     */
    public static double cdf(final int k, final double successProbability) {
        requireSuccessProbability(successProbability);
        if (k < 0) {
            return 0.0;
        }
        return -Math.expm1((k + 1.0) * Math.log1p(-successProbability));
    }

    /**
     * Evaluates the cumulative distribution function of this distribution.
     *
     * @param k number of failures where the cumulative distribution function is evaluated.
     * @return probability of having at most {@code k} failures before the first success.
     */
    @Override
    public double cdf(final int k) {
        return cdf(k, successProbability);
    }

    /**
     * Evaluates the inverse cumulative distribution function of a geometric distribution, that is the smallest
     * {@code k} for which {@code cdf(k) >= p}.
     * <p>
     * The value is obtained from the closed form {@code ceil(log(1 - p) / log(1 - s)) - 1} and corrected by at most one
     * step against the cumulative distribution function to absorb rounding errors. Results larger than
     * {@link Integer#MAX_VALUE} are limited to that value. Where {@code p} is so close to 1 that many consecutive
     * values of the cumulative distribution function round to the same number, the result follows the closed form and
     * might not be the first of those values.
     * </p>
     *
     * @param p                  probability, between 0 and 1 (both excluded).
     * @param successProbability probability of success of each trial.
     * @return smallest number of failures whose cumulative distribution function reaches {@code p}.
     * @throws IllegalArgumentException if {@code p} or {@code successProbability} are not between 0 and 1 (both
     *                                  excluded).
     */
    public static int invcdf(final double p, final double successProbability) {
        DistributionValidator.requireProbability(p);
        requireSuccessProbability(successProbability);

        final var estimate = Math.ceil(Math.log1p(-p) / Math.log1p(-successProbability)) - 1.0;
        // the conversion to int saturates at Integer.MAX_VALUE
        final var k = Math.max((int) estimate, 0);
        if (k > 0 && cdf(k - 1, successProbability) >= p) {
            return k - 1;
        }
        if (k < Integer.MAX_VALUE && cdf(k, successProbability) < p) {
            return k + 1;
        }
        return k;
    }

    /**
     * Evaluates the inverse cumulative distribution function of this distribution.
     *
     * @param p probability, between 0 and 1 (both excluded).
     * @return smallest number of failures whose cumulative distribution function reaches {@code p}, limited to
     * {@link Integer#MAX_VALUE}.
     * @throws IllegalArgumentException if {@code p} is not between 0 and 1 (both excluded).
     */
    @Override
    public int invcdf(final double p) {
        return invcdf(p, successProbability);
    }

    /**
     * Gets the mean of this distribution, {@code (1 - s) / s}.
     *
     * @return the mean.
     */
    @Override
    public double getMean() {
        return (1.0 - successProbability) / successProbability;
    }

    /**
     * Gets the variance of this distribution, {@code (1 - s) / s^2}.
     *
     * @return the variance.
     */
    @Override
    public double getVariance() {
        return getMean() / successProbability;
    }

    /**
     * Creates a deep copy of this instance.
     *
     * @return a new instance with the same success probability.
     */
    @Override
    public GeometricDist copy() {
        return new GeometricDist(this);
    }

    /**
     * Replaces the state of this instance with the state of provided instance.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    @Override
    public void copyFrom(final GeometricDist other) {
        successProbability = other.successProbability;
    }

    /**
     * Copies the state of this instance into provided instance. It is equivalent to {@code result.copyFrom(this)}.
     *
     * @param result instance where the copy is stored.
     * @throws NullPointerException if {@code result} is {@code null}.
     */
    @Override
    public void copyTo(final GeometricDist result) {
        result.copyFrom(this);
    }

    /**
     * Checks that a success probability is strictly between zero and one.
     *
     * @param successProbability probability to be checked.
     * @return the validated probability.
     * @throws IllegalArgumentException if it is NaN, lower than or equal to zero, or greater than or equal to one.
     */
    private static double requireSuccessProbability(final double successProbability) {
        if (Double.isNaN(successProbability) || successProbability <= 0.0 || successProbability >= 1.0) {
            throw new IllegalArgumentException(
                    SUCCESS_PROBABILITY_NAME + " must be between 0.0 and 1.0, both excluded");
        }
        return successProbability;
    }
}
