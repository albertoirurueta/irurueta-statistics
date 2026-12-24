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
 * Maximum likelihood estimator of Gumbel (maximum) distributions.
 * <p>
 * The scale is the root of {@code beta = mean(x) - sum(x e^(-x / beta)) / sum(e^(-x / beta))}, and the location is
 * {@code mu = -beta ln(mean(e^(-x / beta)))}. Samples are shifted by their minimum so that exponentials do not
 * overflow, and divided by their range so that sums do not overflow either. Samples must not be all equal, and their
 * range must be finite.
 * </p>
 */
final class GumbelEstimator implements DistributionEstimator<GumbelDist> {

    /**
     * Value added to the number of samples to obtain the divisor of the lower end of the bracket of the scale.
     */
    private static final double LOWER_MARGIN = 2.0;

    /**
     * {@inheritDoc}
     */
    @Override
    public DistributionType getType() {
        return DistributionType.GUMBEL;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<GumbelDist> estimate(final SampleSummary samples) throws MaxIterationsExceededException {
        final var min = samples.min();
        final var range = samples.max() - min;
        if (!(range > 0.0 && Double.isFinite(range))) {
            return Optional.empty();
        }

        final var size = samples.size();
        final var values = new double[size];
        final var weights = new double[size];
        for (var i = 0; i < size; i++) {
            values[i] = (samples.value(i) - min) / range;
            weights[i] = samples.weight(i);
        }

        final var count = (double) samples.getCount();
        final var mean = samples.sum(x -> (x - min) / range) / count;
        // the function is not positive at mean / (count + 2) and not negative at the mean
        final var scale = RootFinder.find(beta -> equation(beta, mean, values, weights),
                mean / (count + LOWER_MARGIN), mean);

        var exponentials = 0.0;
        for (var i = 0; i < size; i++) {
            exponentials += weights[i] * Math.exp(-values[i] / scale);
        }
        final var mu = min - range * scale * Math.log(exponentials / count);
        final var beta = range * scale;
        if (!(beta > 0.0 && Double.isFinite(beta) && Double.isFinite(mu))) {
            return Optional.empty();
        }
        return Optional.of(new GumbelDist(mu, beta));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double logP(final double x, final GumbelDist distribution) {
        final var beta = distribution.getBeta();
        final var z = (x - distribution.getMu()) / beta;
        final var exponential = Math.exp(-z);
        // both terms are infinite at infinite points, which would give NaN
        return Double.isInfinite(z) || Double.isInfinite(exponential)
                ? Double.NEGATIVE_INFINITY
                : -Math.log(beta) - z - exponential;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double cdf(final double x, final GumbelDist distribution) {
        return distribution.cdf(x);
    }

    /**
     * Evaluates the equation of the scale.
     *
     * @param beta    scale.
     * @param mean    mean of the samples.
     * @param values  points, shifted so that the smallest one is zero.
     * @param weights number of samples of each point.
     * @return value of the equation.
     */
    private static double equation(final double beta, final double mean, final double[] values,
            final double[] weights) {
        var numerator = 0.0;
        var denominator = 0.0;
        for (var i = 0; i < values.length; i++) {
            final var exponential = weights[i] * Math.exp(-values[i] / beta);
            numerator += exponential * values[i];
            denominator += exponential;
        }
        return beta - mean + numerator / denominator;
    }
}
