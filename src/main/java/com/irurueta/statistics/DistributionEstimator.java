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

import java.util.Optional;

/**
 * Maximum likelihood estimator of the parameters of a distribution, together with the evaluations needed to
 * measure how well the estimated distribution fits a set of samples.
 *
 * @param <D> type of the distribution.
 */
interface DistributionEstimator<D> {

    /**
     * Gets the type of the estimated distribution.
     *
     * @return type of distribution.
     */
    DistributionType getType();

    /**
     * Computes the maximum likelihood estimate of the distribution. Estimated parameters that are not finite or not
     * valid give an empty result, never an exception.
     *
     * @param samples summary of the samples.
     * @return the estimated distribution, or empty if the distribution cannot be fitted to the samples.
     * @throws MaxIterationsExceededException if an iterative method does not converge.
     */
    Optional<D> estimate(SampleSummary samples) throws MaxIterationsExceededException;

    /**
     * Evaluates the natural logarithm of the density (continuous distributions) or of the probability mass
     * (discrete distributions). The result is finite wherever the density or mass is positive, even if it
     * underflows.
     *
     * @param x            point to be evaluated.
     * @param distribution distribution to be evaluated.
     * @return logarithm of the density or mass.
     */
    double logP(double x, D distribution);

    /**
     * Evaluates the cumulative distribution function.
     *
     * @param x            point to be evaluated.
     * @param distribution distribution to be evaluated.
     * @return probability of being lower than or equal to {@code x}.
     * @throws MaxIterationsExceededException if the cumulative distribution function cannot be computed.
     */
    double cdf(double x, D distribution) throws MaxIterationsExceededException;
}
