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
 * Contains methods to work with binomial distributions: the number of successes {@code k} obtained in {@code n > 0}
 * independent trials, each of them succeeding with probability {@code 0 < q < 1}. Its support is the integers
 * {@code 0 <= k <= n}.
 * <ul>
 *     <li>probability mass function: {@code n! / (k! (n - k)!) q^k (1 - q)^(n - k)};</li>
 *     <li>cumulative distribution function: {@code P(X <= k) = I_{1 - q}(n - k, k + 1)} for {@code 0 <= k < n},
 *     where {@code I} is the regularized incomplete beta function, and 1 for {@code k >= n};</li>
 *     <li>inverse cumulative distribution function: the smallest {@code k} whose c.d.f. reaches the probability;</li>
 *     <li>mean: {@code n q};</li>
 *     <li>variance: {@code n q (1 - q)}.</li>
 * </ul>
 * <p>
 * The success probability {@code q} is named {@code successProbability} in this class, to avoid confusion with the
 * probability mass function {@code p}.
 * </p>
 * <p>
 * The accuracy of the probability mass function decreases as {@code n} grows, because it is computed from differences
 * of logarithms of factorials, and the accuracy of the cumulative distribution function is that of {@link Beta},
 * which also decreases for very large parameters.
 * </p>
 * <p>
 * This class is based in Numerical Recipes 3rd ed. section 6.14.14. Note that <i>Numerical Recipes</i> defines the
 * cumulative distribution function as {@code P(X < k)}, while this class uses {@code P(X <= k)}.
 * </p>
 * <p>
 * Instances are serializable and can be deep copied following the contract of {@link Copyable}.
 * </p>
 */
public final class BinomialDist implements DiscreteDistribution, Copyable<BinomialDist> {
    /**
     * Version of the serialized form of this class.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Number of trials.
     */
    private int n;

    /**
     * Probability of success of each trial.
     */
    private double successProbability;

    /**
     * Constructor.
     *
     * @param n                  number of trials, greater than zero.
     * @param successProbability probability of success of each trial, between 0 and 1 (both excluded).
     * @throws IllegalArgumentException if any parameter is outside its domain.
     */
    public BinomialDist(final int n, final double successProbability) {
        this.n = requireTrials(n);
        this.successProbability = DistributionValidator.requireProbability(successProbability);
    }

    /**
     * Copy constructor.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    public BinomialDist(final BinomialDist other) {
        n = other.n;
        successProbability = other.successProbability;
    }

    /**
     * Gets the number of trials.
     *
     * @return number of trials.
     */
    public int getN() {
        return n;
    }

    /**
     * Sets the number of trials.
     *
     * @param n number of trials, greater than zero.
     * @throws IllegalArgumentException if the value is not greater than zero.
     */
    public void setN(final int n) {
        this.n = requireTrials(n);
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
     * @param successProbability probability of success, between 0 and 1 (both excluded).
     * @throws IllegalArgumentException if the value is outside its domain.
     */
    public void setSuccessProbability(final double successProbability) {
        this.successProbability = DistributionValidator.requireProbability(successProbability);
    }

    /**
     * Evaluates the probability mass function of a binomial distribution.
     *
     * @param k                  number of successes.
     * @param n                  number of trials, greater than zero.
     * @param successProbability probability of success of each trial, between 0 and 1 (both excluded).
     * @return probability of obtaining {@code k} successes, 0 outside {@code [0, n]}.
     * @throws IllegalArgumentException if any parameter is outside its domain.
     */
    public static double p(final int k, final int n, final double successProbability) {
        requireTrials(n);
        DistributionValidator.requireProbability(successProbability);

        if (k < 0 || k > n) {
            return 0.0;
        }

        return Math.exp(Gamma.factln(n) - Gamma.factln(k) - Gamma.factln(n - k)
                + k * Math.log(successProbability) + (n - k) * Math.log1p(-successProbability));
    }

    /**
     * Evaluates the probability mass function of this distribution.
     *
     * @param k number of successes.
     * @return probability of obtaining {@code k} successes.
     */
    @Override
    public double p(final int k) {
        return p(k, n, successProbability);
    }

    /**
     * Evaluates the cumulative distribution function (c.d.f.) of a binomial distribution.
     *
     * @param k                  number of successes.
     * @param n                  number of trials, greater than zero.
     * @param successProbability probability of success of each trial, between 0 and 1 (both excluded).
     * @return probability of obtaining {@code k} successes or less.
     * @throws IllegalArgumentException       if any parameter is outside its domain.
     * @throws MaxIterationsExceededException if the numerical computation does not converge.
     */
    public static double cdf(final int k, final int n, final double successProbability)
            throws MaxIterationsExceededException {
        requireTrials(n);
        DistributionValidator.requireProbability(successProbability);

        if (k < 0) {
            return 0.0;
        }
        if (k >= n) {
            return 1.0;
        }

        return Beta.betai((double) n - k, k + 1.0, 1.0 - successProbability);
    }

    /**
     * Evaluates the cumulative distribution function (c.d.f.) of this distribution.
     *
     * @param k number of successes.
     * @return probability of obtaining {@code k} successes or less.
     * @throws MaxIterationsExceededException if the numerical computation does not converge.
     */
    @Override
    public double cdf(final int k) throws MaxIterationsExceededException {
        return cdf(k, n, successProbability);
    }

    /**
     * Evaluates the inverse cumulative distribution function of a binomial distribution.
     *
     * @param p                  probability, between 0 and 1 (both excluded).
     * @param n                  number of trials, greater than zero.
     * @param successProbability probability of success of each trial, between 0 and 1 (both excluded).
     * @return smallest number of successes {@code k} for which the c.d.f. is greater than or equal to {@code p}.
     * @throws IllegalArgumentException       if {@code p} or any parameter is outside its domain.
     * @throws MaxIterationsExceededException if the numerical computation does not converge.
     */
    public static int invcdf(final double p, final int n, final double successProbability)
            throws MaxIterationsExceededException {
        DistributionValidator.requireProbability(p);
        requireTrials(n);
        DistributionValidator.requireProbability(successProbability);

        // the search starts at the mean
        final var guess = (int) Math.round(n * successProbability);
        return DiscreteQuantileSearch.search(p, guess, n, k -> cdf(k, n, successProbability));
    }

    /**
     * Evaluates the inverse cumulative distribution function of this distribution.
     *
     * @param p probability, between 0 and 1 (both excluded).
     * @return smallest number of successes {@code k} for which the c.d.f. is greater than or equal to {@code p}.
     * @throws IllegalArgumentException       if {@code p} is outside its domain.
     * @throws MaxIterationsExceededException if the numerical computation does not converge.
     */
    @Override
    public int invcdf(final double p) throws MaxIterationsExceededException {
        return invcdf(p, n, successProbability);
    }

    /**
     * Gets the mean of this distribution.
     *
     * @return the mean.
     */
    @Override
    public double getMean() {
        return n * successProbability;
    }

    /**
     * Gets the variance of this distribution.
     *
     * @return the variance.
     */
    @Override
    public double getVariance() {
        return n * successProbability * (1.0 - successProbability);
    }

    /**
     * Creates a deep copy of this instance.
     *
     * @return a new instance with the same parameters.
     */
    @Override
    public BinomialDist copy() {
        return new BinomialDist(this);
    }

    /**
     * Replaces the state of this instance with the state of provided instance.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    @Override
    public void copyFrom(final BinomialDist other) {
        n = other.n;
        successProbability = other.successProbability;
    }

    /**
     * Copies the state of this instance into provided instance. It is equivalent to {@code result.copyFrom(this)}.
     *
     * @param result instance where the copy is stored.
     * @throws NullPointerException if {@code result} is {@code null}.
     */
    @Override
    public void copyTo(final BinomialDist result) {
        result.copyFrom(this);
    }

    /**
     * Checks that the number of trials is greater than zero.
     *
     * @param n number of trials.
     * @return the validated number of trials.
     * @throws IllegalArgumentException if the value is not greater than zero.
     */
    private static int requireTrials(final int n) {
        if (n <= 0) {
            throw new IllegalArgumentException("n must be greater than 0");
        }
        return n;
    }
}
