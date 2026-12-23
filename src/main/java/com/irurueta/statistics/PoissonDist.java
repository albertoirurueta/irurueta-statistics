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
 * Contains methods to work with Poisson distributions of mean {@code lambda > 0}, which give the probability of the
 * number {@code k} of events in an interval. Their support is {@code k = 0, 1, 2, ...}:
 * <ul>
 *     <li>probability mass function: {@code exp(-lambda) lambda^k / k!};</li>
 *     <li>cumulative distribution function: {@code P(X <= k) = Q(k + 1, lambda)}, where {@code Q} is the regularized
 *     upper incomplete gamma function;</li>
 *     <li>inverse cumulative distribution function: the smallest {@code k} for which {@code cdf(k) >= p};</li>
 *     <li>mean: {@code lambda};</li>
 *     <li>variance: {@code lambda}.</li>
 * </ul>
 * <p>
 * This class is based in Numerical Recipes 3rd ed. section 6.14.13. Note that Numerical Recipes defines the cumulative
 * distribution function of discrete distributions as {@code P(X < k)}, whereas this class uses {@code P(X <= k)}.
 * </p>
 * <p>
 * Instances are serializable and can be deep copied following the contract of {@link Copyable}.
 * </p>
 */
public final class PoissonDist implements DiscreteDistribution, Copyable<PoissonDist> {
    /**
     * Version of the serialized form of this class.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Name of the parameter used in error messages.
     */
    private static final String LAMBDA_NAME = "lambda";

    /**
     * Mean number of events.
     */
    private double lambda;

    /**
     * Constructor.
     *
     * @param lambda mean number of events, finite and greater than zero.
     * @throws IllegalArgumentException if the parameter is not finite or not greater than zero.
     */
    public PoissonDist(final double lambda) {
        this.lambda = DistributionValidator.requirePositive(lambda, LAMBDA_NAME);
    }

    /**
     * Copy constructor.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    public PoissonDist(final PoissonDist other) {
        lambda = other.lambda;
    }

    /**
     * Gets the mean number of events.
     *
     * @return mean number of events.
     */
    public double getLambda() {
        return lambda;
    }

    /**
     * Sets the mean number of events.
     *
     * @param lambda mean number of events, finite and greater than zero.
     * @throws IllegalArgumentException if the value is not finite or not greater than zero.
     */
    public void setLambda(final double lambda) {
        this.lambda = DistributionValidator.requirePositive(lambda, LAMBDA_NAME);
    }

    /**
     * Evaluates the probability mass function of a Poisson distribution.
     *
     * @param k      value where the probability is evaluated.
     * @param lambda mean number of events, finite and greater than zero.
     * @return probability of the random variable being equal to {@code k}, 0 for negative values.
     * @throws IllegalArgumentException if the parameter is not finite or not greater than zero.
     */
    public static double p(final int k, final double lambda) {
        DistributionValidator.requirePositive(lambda, LAMBDA_NAME);

        if (k < 0) {
            return 0.0;
        }

        // ln k! is obtained as ln G(k + 1), computed in double precision to avoid overflow
        return Math.exp(-lambda + k * Math.log(lambda) - Gamma.gammln(k + 1.0));
    }

    /**
     * Evaluates the probability mass function of this distribution.
     *
     * @param k value where the probability is evaluated.
     * @return probability of the random variable being equal to {@code k}.
     */
    @Override
    public double p(final int k) {
        return p(k, lambda);
    }

    /**
     * Evaluates the cumulative distribution function (c.d.f.) of a Poisson distribution.
     *
     * @param k      value where the c.d.f. is evaluated.
     * @param lambda mean number of events, finite and greater than zero.
     * @return probability of the random variable being lower than or equal to {@code k}.
     * @throws IllegalArgumentException       if the parameter is not finite or not greater than zero.
     * @throws MaxIterationsExceededException if the numerical computation does not converge.
     */
    public static double cdf(final int k, final double lambda) throws MaxIterationsExceededException {
        DistributionValidator.requirePositive(lambda, LAMBDA_NAME);

        if (k < 0) {
            return 0.0;
        }

        return new Gamma().gammq(k + 1.0, lambda);
    }

    /**
     * Evaluates the cumulative distribution function (c.d.f.) of this distribution.
     *
     * @param k value where the c.d.f. is evaluated.
     * @return probability of the random variable being lower than or equal to {@code k}.
     * @throws MaxIterationsExceededException if the numerical computation does not converge.
     */
    @Override
    public double cdf(final int k) throws MaxIterationsExceededException {
        return cdf(k, lambda);
    }

    /**
     * Evaluates the inverse cumulative distribution function of a Poisson distribution.
     *
     * @param p      probability, between 0 and 1 (both excluded).
     * @param lambda mean number of events, finite and greater than zero.
     * @return smallest {@code k} for which {@code cdf(k) >= p}, limited to {@link Integer#MAX_VALUE}.
     * @throws IllegalArgumentException       if {@code p} is outside its domain, or if the parameter is not finite or
     *                                        not greater than zero.
     * @throws MaxIterationsExceededException if the numerical computation does not converge.
     */
    public static int invcdf(final double p, final double lambda) throws MaxIterationsExceededException {
        DistributionValidator.requireProbability(p);
        DistributionValidator.requirePositive(lambda, LAMBDA_NAME);

        // the search starts at the mean, the narrowing conversion saturates for large values
        return DiscreteQuantileSearch.search(p, (int) lambda, Integer.MAX_VALUE, k -> cdf(k, lambda));
    }

    /**
     * Evaluates the inverse cumulative distribution function of this distribution.
     *
     * @param p probability, between 0 and 1 (both excluded).
     * @return smallest {@code k} for which {@code cdf(k) >= p}, limited to {@link Integer#MAX_VALUE}.
     * @throws IllegalArgumentException       if {@code p} is outside its domain.
     * @throws MaxIterationsExceededException if the numerical computation does not converge.
     */
    @Override
    public int invcdf(final double p) throws MaxIterationsExceededException {
        return invcdf(p, lambda);
    }

    /**
     * Gets the mean of this distribution.
     *
     * @return the mean.
     */
    @Override
    public double getMean() {
        return lambda;
    }

    /**
     * Gets the variance of this distribution.
     *
     * @return the variance.
     */
    @Override
    public double getVariance() {
        return lambda;
    }

    /**
     * Creates a deep copy of this instance.
     *
     * @return a new instance with the same parameter.
     */
    @Override
    public PoissonDist copy() {
        return new PoissonDist(this);
    }

    /**
     * Replaces the state of this instance with the state of provided instance.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    @Override
    public void copyFrom(final PoissonDist other) {
        lambda = other.lambda;
    }

    /**
     * Copies the state of this instance into provided instance. It is equivalent to {@code result.copyFrom(this)}.
     *
     * @param result instance where the copy is stored.
     * @throws NullPointerException if {@code result} is {@code null}.
     */
    @Override
    public void copyTo(final PoissonDist result) {
        result.copyFrom(this);
    }
}
