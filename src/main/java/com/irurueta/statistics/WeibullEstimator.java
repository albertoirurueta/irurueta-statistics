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
 * Maximum likelihood estimator of Weibull distributions.
 * <p>
 * The shape {@code k} is the root of {@code sum(x^k ln x) / sum(x^k) - 1 / k = mean(ln x)}, and the scale is
 * {@code lambda = mean(x^k)^(1 / k)}. Samples are divided by their maximum so that powers do not overflow. Samples
 * must be positive and not all equal.
 * </p>
 */
final class WeibullEstimator implements DistributionEstimator<WeibullDist> {

    /**
     * Numerator of the lower end of the bracket of the shape, divided by minus the mean logarithm.
     */
    private static final double LOWER_BRACKET = 0.5;

    /**
     * Value added to the number of samples to obtain the numerator of the upper end of the bracket of the shape.
     */
    private static final double UPPER_MARGIN = 2.0;

    /**
     * {@inheritDoc}
     */
    @Override
    public DistributionType getType() {
        return DistributionType.WEIBULL;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<WeibullDist> estimate(final SampleSummary samples) throws MaxIterationsExceededException {
        final var min = samples.min();
        final var max = samples.max();
        if (!(min > 0.0 && max > min)) {
            return Optional.empty();
        }

        final var size = samples.size();
        final var logs = new double[size];
        final var weights = new double[size];
        for (var i = 0; i < size; i++) {
            logs[i] = GammaEstimator.logRatio(samples.value(i), max);
            weights[i] = samples.weight(i);
        }

        final var count = (double) samples.getCount();
        final var d = -samples.sum(x -> GammaEstimator.logRatio(x, max)) / count;
        final var upper = (count + UPPER_MARGIN) / d;
        if (!(d > 0.0 && Double.isFinite(upper))) {
            return Optional.empty();
        }

        // the function is negative below 1 / d and positive above (count / e + 1) / d
        final var k = RootFinder.find(shape -> equation(shape, d, logs, weights), LOWER_BRACKET / d, upper);

        var powers = 0.0;
        for (var i = 0; i < size; i++) {
            powers += weights[i] * Math.exp(k * logs[i]);
        }
        final var lambda = max * Math.exp(Math.log(powers / count) / k);
        if (!(lambda > 0.0 && Double.isFinite(lambda))) {
            return Optional.empty();
        }
        return Optional.of(new WeibullDist(lambda, k));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double logP(final double x, final WeibullDist distribution) {
        final var lambda = distribution.getLambda();
        final var k = distribution.getK();
        if (x < 0.0 || x == Double.POSITIVE_INFINITY) {
            return Double.NEGATIVE_INFINITY;
        }
        if (x == 0.0) {
            return Math.log(distribution.p(x));
        }

        final var logZ = GammaEstimator.logRatio(x, lambda);
        final var power = Math.exp(k * logZ);
        return Double.isInfinite(power)
                ? Double.NEGATIVE_INFINITY
                : Math.log(k) - Math.log(lambda) + (k - 1.0) * logZ - power;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double cdf(final double x, final WeibullDist distribution) {
        return distribution.cdf(x);
    }

    /**
     * Evaluates the equation of the shape, which increases with it.
     *
     * @param k       shape.
     * @param d       minus the mean of the logarithms.
     * @param logs    logarithms of the points divided by the maximum, none of them positive.
     * @param weights number of samples of each point.
     * @return value of the equation.
     */
    private static double equation(final double k, final double d, final double[] logs, final double[] weights) {
        var numerator = 0.0;
        var denominator = 0.0;
        for (var i = 0; i < logs.length; i++) {
            final var power = weights[i] * Math.exp(k * logs[i]);
            numerator += power * logs[i];
            denominator += power;
        }
        return numerator / denominator - 1.0 / k + d;
    }
}
