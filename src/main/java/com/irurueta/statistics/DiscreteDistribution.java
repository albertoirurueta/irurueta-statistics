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

import java.io.Serializable;

/**
 * A discrete probability distribution of an integer random variable {@code X}, whose parameters are held by the
 * implementing instance.
 * <p>
 * The cumulative distribution function is defined as {@code cdf(k) = P(X <= k)}, including the probability of
 * {@code k}. Note that <i>Numerical Recipes, 3rd Edition</i> defines it for discrete distributions as
 * {@code P(X < k)} instead, so the value it gives at {@code k} corresponds to {@code cdf(k - 1)} here.
 * </p>
 * <p>
 * Implementations follow these conventions:
 * </p>
 * <ul>
 *     <li><b>Support.</b> Supports start at 0. For negative {@code k} both {@code p(k)} and {@code cdf(k)} are 0.
 *     Outside the support no exception is thrown: the probability is 0, and the cumulative distribution function is
 *     0 below the support and 1 above it.</li>
 *     <li><b>Probability domain.</b> {@code invcdf} accepts only {@code 0 < p < 1} and throws
 *     {@link IllegalArgumentException} otherwise.</li>
 *     <li><b>Moments.</b> {@code getMean} and {@code getVariance} return {@link Double#NaN} when the moment is
 *     undefined, and {@link Double#POSITIVE_INFINITY} when it is divergent.</li>
 * </ul>
 * <p>
 * Implementations whose computations cannot fail to converge override {@code cdf} and {@code invcdf} without a
 * {@code throws} clause.
 * </p>
 */
public interface DiscreteDistribution extends Serializable {

    /**
     * Evaluates the probability mass function of this distribution, that is {@code P(X = k)}.
     *
     * @param k value where the probability is evaluated.
     * @return probability of the random variable being equal to {@code k}.
     */
    double p(int k);

    /**
     * Evaluates the cumulative distribution function (c.d.f.) of this distribution, that is {@code P(X <= k)}.
     *
     * @param k value where the c.d.f. is evaluated.
     * @return probability of the random variable being lower than or equal to {@code k}.
     * @throws MaxIterationsExceededException if the numerical computation does not converge.
     */
    double cdf(int k) throws MaxIterationsExceededException;

    /**
     * Evaluates the inverse cumulative distribution function of this distribution.
     *
     * @param p probability, between 0 and 1 (both excluded).
     * @return smallest {@code k} for which {@code cdf(k) >= p}.
     * @throws IllegalArgumentException       if {@code p} is outside its domain.
     * @throws MaxIterationsExceededException if the numerical computation does not converge.
     */
    int invcdf(double p) throws MaxIterationsExceededException;

    /**
     * Gets the mean of this distribution.
     *
     * @return the mean, {@code NaN} if it is undefined or {@link Double#POSITIVE_INFINITY} if it is divergent.
     */
    double getMean();

    /**
     * Gets the variance of this distribution.
     *
     * @return the variance, {@code NaN} if it is undefined or {@link Double#POSITIVE_INFINITY} if it is divergent.
     */
    double getVariance();
}
