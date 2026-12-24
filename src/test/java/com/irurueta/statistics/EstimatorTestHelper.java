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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import java.util.function.Function;

/**
 * Utility methods used by the tests of the implementations of {@link DistributionEstimator}.
 * <p>
 * Distributions must implement {@link ContinuousDistribution} or {@link DiscreteDistribution} for their logarithms
 * to be compared with their densities or masses.
 */
final class EstimatorTestHelper {

    /**
     * Number of samples that estimator tests are expected to draw to verify the recovery of parameters.
     */
    static final int SAMPLES = 20000;

    /**
     * Relative change applied to each parameter to verify that the likelihood is maximum. It is also the absolute
     * change applied to parameters whose magnitude is below it.
     */
    private static final double PERTURBATION = 0.01;

    /**
     * Relative tolerance between the logarithm of the density and {@code logP}.
     */
    private static final double LOG_TOLERANCE = 1e-9;

    /**
     * Relative increase of the log likelihood that is attributed to rounding.
     */
    private static final double LIKELIHOOD_TOLERANCE = 1e-12;

    /**
     * Relative tolerance between the estimates obtained from weighted samples and from separate samples.
     */
    private static final double WEIGHT_TOLERANCE = 1e-6;

    /**
     * Prevents instantiation of this utility class.
     */
    private EstimatorTestHelper() {
    }

    /**
     * Builds an exact summary of some samples, whatever their number.
     *
     * @param values samples.
     * @return summary of the samples.
     */
    static SampleSummary summarize(final double... values) {
        final var summary = new SampleSummary(Math.max(SampleSummary.MIN_CAPACITY, values.length));
        for (final var value : values) {
            summary.add(value);
        }
        return summary;
    }

    /**
     * Asserts that {@code logP} is the logarithm of the density or mass at points of the support. Where the density
     * or mass underflows, {@code logP} only needs to be finite.
     *
     * @param <D>          type of the distribution.
     * @param estimator    estimator to be verified.
     * @param distribution distribution to be evaluated.
     * @param points       points of the support; integers for discrete distributions.
     */
    static <D> void assertLogP(final DistributionEstimator<D> estimator, final D distribution,
            final double... points) {
        for (final var x : points) {
            final var p = density(distribution, x);
            final var actual = estimator.logP(x, distribution);
            assertTrue(Double.isFinite(actual), () -> "logP(" + x + ") is not finite: " + actual);
            // subnormal values have lost precision, so their logarithm cannot be compared
            if (p >= Double.MIN_NORMAL) {
                final var expected = Math.log(p);
                assertEquals(expected, actual, LOG_TOLERANCE * Math.max(1.0, Math.abs(expected)),
                        () -> "logP(" + x + ")");
            }
        }
    }

    /**
     * Asserts that {@code logP} is negative infinity at points outside the support.
     *
     * @param <D>          type of the distribution.
     * @param estimator    estimator to be verified.
     * @param distribution distribution to be evaluated.
     * @param points       points outside the support.
     */
    static <D> void assertOutsideSupport(final DistributionEstimator<D> estimator, final D distribution,
            final double... points) {
        for (final var x : points) {
            assertEquals(Double.NEGATIVE_INFINITY, estimator.logP(x, distribution), () -> "logP(" + x + ")");
        }
    }

    /**
     * Asserts that samples can be fitted, and that changing any single parameter of the estimate by 1% does not
     * raise their likelihood. Changes giving invalid parameters are skipped.
     *
     * @param <D>        type of the distribution.
     * @param estimator  estimator to be verified.
     * @param parameters access to the parameters of the distribution.
     * @param samples    samples to be fitted.
     * @return the estimated distribution.
     * @throws MaxIterationsExceededException if the estimator does not converge.
     */
    static <D> D assertMaximumLikelihood(final DistributionEstimator<D> estimator, final Parameters<D> parameters,
            final SampleSummary samples) throws MaxIterationsExceededException {
        final var estimate = estimate(estimator, samples);
        final var values = parameters.values().apply(estimate);
        assertEquals(estimator.getType().getParameterCount(), values.length, "number of parameters");
        assertArrayEquals(values, parameters.values().apply(parameters.factory().apply(values.clone())),
                "parameters are not preserved when the distribution is rebuilt");

        final var best = logLikelihood(estimator, estimate, samples);
        assertTrue(Double.isFinite(best), () -> "log likelihood is not finite: " + best);
        final var limit = best + LIKELIHOOD_TOLERANCE * Math.max(1.0, Math.abs(best));
        for (var i = 0; i < values.length; i++) {
            final var step = step(values[i], parameters.integerIndices().contains(i));
            for (final var change : new double[]{-step, step}) {
                final var changed = values.clone();
                changed[i] += change;
                final D other;
                try {
                    other = parameters.factory().apply(changed);
                } catch (final IllegalArgumentException e) {
                    continue;
                }
                final var likelihood = logLikelihood(estimator, other, samples);
                final var index = i;
                assertTrue(likelihood <= limit, () -> "changing parameter " + index + " from " + values[index]
                        + " to " + changed[index] + " raises the log likelihood from " + best + " to "
                        + likelihood);
            }
        }
        return estimate;
    }

    /**
     * Asserts that the parameters estimated from samples are close to the true ones, and that they maximize the
     * likelihood.
     *
     * @param <D>        type of the distribution.
     * @param estimator  estimator to be verified.
     * @param parameters access to the parameters of the distribution.
     * @param values     samples drawn from the true distribution, typically {@link #SAMPLES} values of a seeded
     *                   randomizer.
     * @param expected   true distribution.
     * @param tolerances largest absolute error of each parameter.
     * @return the estimated distribution.
     * @throws MaxIterationsExceededException if the estimator does not converge.
     */
    static <D> D assertRecovers(final DistributionEstimator<D> estimator, final Parameters<D> parameters,
            final double[] values, final D expected, final double... tolerances)
            throws MaxIterationsExceededException {
        final var estimate = assertMaximumLikelihood(estimator, parameters, summarize(values));
        final var expectedValues = parameters.values().apply(expected);
        final var actualValues = parameters.values().apply(estimate);
        assertEquals(expectedValues.length, tolerances.length, "number of tolerances");
        for (var i = 0; i < expectedValues.length; i++) {
            final var index = i;
            assertEquals(expectedValues[i], actualValues[i], tolerances[i], () -> "parameter " + index);
        }
        return estimate;
    }

    /**
     * Asserts that weights are honoured: the estimate from repeated samples, which the summary holds as weighted
     * points, equals the one from the same samples held as separate points of weight 1. The latter are obtained by
     * moving the repetitions down by a few units in the last place (up for values not above zero). The weighted
     * estimate is also verified to maximize the weighted likelihood.
     * <p>
     * The largest weight should be well below half of the number of samples, since estimators are allowed to depend
     * on it.
     *
     * @param <D>        type of the distribution.
     * @param estimator  estimator to be verified.
     * @param parameters access to the parameters of the distribution.
     * @param values     distinct sample values.
     * @param weights    number of repetitions of each value.
     * @throws MaxIterationsExceededException if the estimator does not converge.
     */
    static <D> void assertWeightsAsRepetitions(final DistributionEstimator<D> estimator,
            final Parameters<D> parameters, final double[] values, final int[] weights)
            throws MaxIterationsExceededException {
        assertEquals(values.length, weights.length, "number of weights");
        var total = 0;
        for (final var weight : weights) {
            total += weight;
        }

        final var repeated = new double[total];
        final var separate = new double[total];
        var n = 0;
        for (var i = 0; i < values.length; i++) {
            final var direction = values[i] > 0.0 ? Double.NEGATIVE_INFINITY : Double.POSITIVE_INFINITY;
            var moved = values[i];
            for (var j = 0; j < weights[i]; j++) {
                repeated[n] = values[i];
                separate[n] = moved;
                moved = Math.nextAfter(moved, direction);
                n++;
            }
        }

        final var weighted = summarize(repeated);
        final var unweighted = summarize(separate);
        assertTrue(weighted.size() < unweighted.size(), "no value is repeated");

        final var expected = parameters.values().apply(estimate(estimator, unweighted));
        final var actual = parameters.values().apply(assertMaximumLikelihood(estimator, parameters, weighted));
        for (var i = 0; i < expected.length; i++) {
            final var index = i;
            assertEquals(expected[i], actual[i], WEIGHT_TOLERANCE * Math.max(1.0, Math.abs(expected[i])),
                    () -> "parameter " + index);
        }
    }

    /**
     * Asserts that samples cannot be fitted.
     *
     * @param <D>       type of the distribution.
     * @param estimator estimator to be verified.
     * @param values    samples.
     * @throws MaxIterationsExceededException if the estimator does not converge.
     */
    static <D> void assertEmpty(final DistributionEstimator<D> estimator, final double... values)
            throws MaxIterationsExceededException {
        final var result = estimator.estimate(summarize(values));
        assertTrue(result.isEmpty(), () -> "unexpected estimate: " + result);
    }

    /**
     * Estimates a distribution that must be possible to fit.
     *
     * @param <D>       type of the distribution.
     * @param estimator estimator.
     * @param samples   samples to be fitted.
     * @return the estimated distribution.
     * @throws MaxIterationsExceededException if the estimator does not converge.
     */
    private static <D> D estimate(final DistributionEstimator<D> estimator, final SampleSummary samples)
            throws MaxIterationsExceededException {
        final var result = estimator.estimate(samples);
        assertTrue(result.isPresent(), "the distribution could not be fitted");
        return result.orElseThrow();
    }

    /**
     * Computes the weighted log likelihood of some samples.
     *
     * @param <D>          type of the distribution.
     * @param estimator    estimator providing the logarithm of the density or mass.
     * @param distribution distribution to be evaluated.
     * @param samples      samples.
     * @return natural logarithm of the likelihood.
     */
    private static <D> double logLikelihood(final DistributionEstimator<D> estimator, final D distribution,
            final SampleSummary samples) {
        final var result = samples.sum(x -> estimator.logP(x, distribution));
        assertTrue(!Double.isNaN(result), "log likelihood is NaN");
        return result;
    }

    /**
     * Computes the change to be applied to a parameter.
     *
     * @param value   value of the parameter.
     * @param integer whether the parameter only takes integer values.
     * @return positive change.
     */
    private static double step(final double value, final boolean integer) {
        final var magnitude = Math.abs(value);
        if (integer) {
            return Math.max(1.0, Math.rint(PERTURBATION * magnitude));
        }
        return magnitude < PERTURBATION ? PERTURBATION : PERTURBATION * magnitude;
    }

    /**
     * Evaluates the density or mass of a distribution.
     *
     * @param distribution distribution to be evaluated.
     * @param x            point to be evaluated; an integer for discrete distributions.
     * @return density or mass.
     */
    private static double density(final Object distribution, final double x) {
        return switch (distribution) {
            case ContinuousDistribution continuous -> continuous.p(x);
            case DiscreteDistribution discrete -> {
                assertEquals(Math.rint(x), x, "point of a discrete distribution is not an integer");
                yield discrete.p((int) x);
            }
            default -> throw new IllegalArgumentException("unsupported distribution: " + distribution);
        };
    }

    /**
     * Access to the parameters of a distribution as an array.
     *
     * @param <D>            type of the distribution.
     * @param values         gets the parameters of a distribution, empty if it has none.
     * @param factory        builds a distribution from its parameters, throwing
     *                       {@link IllegalArgumentException} if they are not valid.
     * @param integerIndices positions of the parameters that only take integer values.
     */
    record Parameters<D>(Function<D, double[]> values, Function<double[], D> factory, Set<Integer> integerIndices) {

        /**
         * Creates the access to the parameters of a distribution without integer parameters.
         *
         * @param values  gets the parameters of a distribution.
         * @param factory builds a distribution from its parameters.
         */
        Parameters(final Function<D, double[]> values, final Function<double[], D> factory) {
            this(values, factory, Set.of());
        }
    }
}
