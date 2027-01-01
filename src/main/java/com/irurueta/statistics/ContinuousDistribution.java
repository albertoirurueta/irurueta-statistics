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
 * A continuous probability distribution of a real random variable {@code X}, whose parameters are held by the
 * implementing instance.
 * <p>
 * Implementations follow these conventions:
 * </p>
 * <ul>
 *     <li><b>Support.</b> Outside the support of the distribution no exception is thrown: the density is 0, and the
 *     cumulative distribution function is 0 below the support and 1 above it.</li>
 *     <li><b>Ends of the support.</b> At a finite end of the support the density is its limit, which may be
 *     {@link Double#POSITIVE_INFINITY}.</li>
 *     <li><b>Infinities and NaN.</b> {@code cdf(-Infinity)} is 0, {@code cdf(+Infinity)} is 1 and
 *     {@code p(-Infinity)} and {@code p(+Infinity)} are 0. {@link Double#NaN} as evaluation point gives
 *     {@code NaN}.</li>
 *     <li><b>Probability domain.</b> {@code invcdf} accepts only {@code 0 < p < 1} and throws
 *     {@link IllegalArgumentException} otherwise.</li>
 *     <li><b>Moments.</b> {@code getMean} and {@code getVariance} return {@code NaN} when the moment is undefined,
 *     and {@link Double#POSITIVE_INFINITY} when it is divergent.</li>
 * </ul>
 * <p>
 * {@link ChiSqDist} predates these conventions and keeps its own behaviour: it throws
 * {@link IllegalArgumentException} for negative values (and its density also for zero) instead of returning 0, it
 * does not give special treatment to infinities or {@code NaN}, and its {@code invcdf} also accepts {@code p = 0}.
 * </p>
 * <p>
 * Implementations whose computations cannot fail to converge override {@code cdf} and {@code invcdf} without a
 * {@code throws} clause.
 * </p>
 */
public interface ContinuousDistribution extends Serializable {

    /**
     * Evaluates the probability density function (p.d.f.) of this distribution.
     *
     * @param x value where the p.d.f. is evaluated.
     * @return density at {@code x}.
     */
    double p(double x);

    /**
     * Evaluates the cumulative distribution function (c.d.f.) of this distribution, that is {@code P(X <= x)}.
     *
     * @param x value where the c.d.f. is evaluated.
     * @return probability of the random variable being lower than or equal to {@code x}.
     * @throws MaxIterationsExceededException if the numerical computation does not converge.
     */
    double cdf(double x) throws MaxIterationsExceededException;

    /**
     * Evaluates the inverse cumulative distribution function of this distribution.
     *
     * @param p probability, between 0 and 1 (both excluded).
     * @return value {@code x} for which the c.d.f. is equal to {@code p}.
     * @throws IllegalArgumentException       if {@code p} is outside its domain.
     * @throws MaxIterationsExceededException if the numerical computation does not converge.
     */
    double invcdf(double p) throws MaxIterationsExceededException;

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
