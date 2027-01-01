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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Random;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Tests of {@link TriangularEstimator}.
 */
class TriangularEstimatorTest {

    /**
     * Seed of the randomizers.
     */
    private static final int SEED = 1;

    /**
     * Minimum of the distribution.
     */
    private static final double A = -2.0;

    /**
     * Maximum of the distribution.
     */
    private static final double B = 5.0;

    /**
     * Mode of the distribution.
     */
    private static final double C = 1.0;

    /**
     * Largest error of the estimated ends.
     */
    private static final double END_TOLERANCE = 0.1;

    /**
     * Largest error of the estimated mode.
     */
    private static final double MODE_TOLERANCE = 0.15;

    /**
     * Number of samples compared with the brute force search.
     */
    private static final int GRID_SAMPLES = 50;

    /**
     * Number of values of each end tried by the brute force search.
     */
    private static final int GRID_SIZE = 80;

    /**
     * Largest distance of an end to the extreme samples tried by the brute force search, relative to their range.
     */
    private static final double GRID_SPAN = 1.0;

    /**
     * Error of the likelihood attributed to rounding and to the tolerance of the search.
     */
    private static final double LIKELIHOOD_TOLERANCE = 1e-7;

    /**
     * Offset much larger than the range of the samples.
     */
    private static final double OFFSET = 1e12;

    /**
     * Distinct values of the weighted samples.
     */
    private static final double[] VALUES = {0.5, 1.0, 2.0, 2.5, 3.0, 4.5, 7.0, 8.0};

    /**
     * Repetitions of the weighted samples.
     */
    private static final int[] WEIGHTS = {1, 2, 3, 4, 3, 2, 1, 1};

    /**
     * Samples whose most likely mode is the smallest one.
     */
    private static final double[] DECREASING = {0.0, 0.0, 0.0, 0.0, 1.0, 1.0, 1.0, 2.0, 2.0, 3.0};

    /**
     * Samples whose most likely mode is the largest one.
     */
    private static final double[] INCREASING = {0.0, 1.0, 1.0, 2.0, 2.0, 2.0, 3.0, 3.0, 3.0, 3.0};

    /**
     * Parameters of a triangular distribution.
     */
    private static final EstimatorTestHelper.Parameters<TriangularDist> PARAMETERS =
            new EstimatorTestHelper.Parameters<>(d -> new double[]{d.getA(), d.getB(), d.getC()},
                    v -> new TriangularDist(v[0], v[1], v[2]));

    /**
     * Estimator under test.
     */
    private final TriangularEstimator estimator = new TriangularEstimator();

    /**
     * The type is triangular.
     */
    @Test
    void getType_whenCalled_returnsTriangular() {
        assertEquals(DistributionType.TRIANGULAR, estimator.getType());
    }

    /**
     * Parameters are recovered from samples, including modes at both ends.
     */
    @ParameterizedTest
    @CsvSource({"-2.0, 5.0, 1.0", "-2.0, 5.0, -2.0", "-2.0, 5.0, 5.0", "10.0, 11.0, 10.9"})
    void estimate_whenSamplesAreTriangular_recoversParameters(final double a, final double b, final double c)
            throws MaxIterationsExceededException {
        final var expected = new TriangularDist(a, b, c);
        final var values = new TriangularRandomizer(new Random(SEED), expected)
                .nextDoubles(EstimatorTestHelper.SAMPLES);

        EstimatorTestHelper.assertRecovers(estimator, PARAMETERS, values, expected, END_TOLERANCE, END_TOLERANCE,
                MODE_TOLERANCE);
    }

    /**
     * No solution of a brute force search is more likely than the estimate.
     */
    @ParameterizedTest
    @CsvSource({"1, 1.0", "2, 1.0", "3, -2.0", "4, 5.0", "5, -1.5", "6, 4.5", "7, 1.0", "8, 3.0"})
    void estimate_whenComparedWithBruteForce_isNotLessLikely(final int seed, final double c)
            throws MaxIterationsExceededException {
        final var values = new TriangularRandomizer(new Random(seed), new TriangularDist(A, B, c))
                .nextDoubles(GRID_SAMPLES);
        final var samples = EstimatorTestHelper.summarize(values);

        final var estimate = estimator.estimate(samples).orElseThrow();

        final var best = bruteForce(samples);
        final var actual = likelihood(estimate, samples);
        assertTrue(actual >= best - LIKELIHOOD_TOLERANCE, () -> actual + " < " + best);
    }

    /**
     * A decreasing histogram gives a mode equal to the minimum of the support.
     */
    @Test
    void estimate_whenSamplesDecrease_placesModeAtMinimum() throws MaxIterationsExceededException {
        final var samples = EstimatorTestHelper.summarize(DECREASING);

        final var estimate = EstimatorTestHelper.assertMaximumLikelihood(estimator, PARAMETERS, samples);

        assertEquals(samples.min(), estimate.getA());
        assertEquals(samples.min(), estimate.getC());
        assertTrue(estimate.getB() > samples.max());
    }

    /**
     * An increasing histogram gives a mode equal to the maximum of the support.
     */
    @Test
    void estimate_whenSamplesIncrease_placesModeAtMaximum() throws MaxIterationsExceededException {
        final var samples = EstimatorTestHelper.summarize(INCREASING);

        final var estimate = EstimatorTestHelper.assertMaximumLikelihood(estimator, PARAMETERS, samples);

        assertEquals(samples.max(), estimate.getB());
        assertEquals(samples.max(), estimate.getC());
        assertTrue(estimate.getA() < samples.min());
    }

    /**
     * Two distinct values are enough, and the extreme samples have positive density.
     */
    @Test
    void estimate_whenThereAreTwoDistinctValues_returnsFeasibleDistribution() throws MaxIterationsExceededException {
        final var estimate = estimator.estimate(EstimatorTestHelper.summarize(A, B, B)).orElseThrow();

        assertTrue(Double.isFinite(estimator.logP(A, estimate)));
        assertTrue(Double.isFinite(estimator.logP(B, estimate)));
    }

    /**
     * Extreme samples keep a positive density when the range is tiny compared with their magnitude.
     */
    @Test
    void estimate_whenRangeIsSmallComparedToValues_returnsFeasibleDistribution()
            throws MaxIterationsExceededException {
        final var values = Arrays.stream(VALUES).map(v -> OFFSET + v * Math.ulp(OFFSET) * 2.0).toArray();

        final var estimate = estimator.estimate(EstimatorTestHelper.summarize(values)).orElseThrow();

        for (final var value : values) {
            assertTrue(Double.isFinite(estimator.logP(value, estimate)), () -> "logP(" + value + ")");
        }
    }

    /**
     * Each call returns a new instance.
     */
    @Test
    void estimate_whenCalledTwice_returnsDifferentInstances() throws MaxIterationsExceededException {
        final var samples = EstimatorTestHelper.summarize(VALUES);

        assertNotSame(estimator.estimate(samples).orElseThrow(), estimator.estimate(samples).orElseThrow());
    }

    /**
     * Weighted points are equivalent to repeated samples.
     */
    @Test
    void estimate_whenSamplesAreRepeated_honoursWeights() throws MaxIterationsExceededException {
        EstimatorTestHelper.assertWeightsAsRepetitions(estimator, PARAMETERS, VALUES, WEIGHTS);
    }

    /**
     * No samples, constant samples and ranges that overflow cannot be fitted.
     */
    @Test
    void estimate_whenSamplesCannotBeFitted_returnsEmpty() throws MaxIterationsExceededException {
        EstimatorTestHelper.assertEmpty(estimator);
        EstimatorTestHelper.assertEmpty(estimator, C);
        EstimatorTestHelper.assertEmpty(estimator, C, C, C);
        EstimatorTestHelper.assertEmpty(estimator, -Double.MAX_VALUE, 0.0, Double.MAX_VALUE);
        EstimatorTestHelper.assertEmpty(estimator, 0.0, Double.MAX_VALUE / 2.0, Double.MAX_VALUE,
                -Double.MAX_VALUE / 2.0);
    }

    /**
     * The logarithm of the density matches the density, and is finite when it underflows.
     */
    @Test
    void logP_whenInsideSupport_returnsLogarithmOfDensity() {
        EstimatorTestHelper.assertLogP(estimator, new TriangularDist(A, B, C), Math.nextUp(A), 0.0, C, 2.0,
                Math.nextDown(B));
        EstimatorTestHelper.assertLogP(estimator, new TriangularDist(A, B, A), A, C);
        EstimatorTestHelper.assertLogP(estimator, new TriangularDist(A, B, B), C, B);
        EstimatorTestHelper.assertLogP(estimator, new TriangularDist(0.0, Double.MAX_VALUE, 1.0),
                Double.MIN_VALUE);
    }

    /**
     * The logarithm is negative infinity where the density is zero.
     */
    @Test
    void logP_whenDensityIsZero_returnsNegativeInfinity() {
        EstimatorTestHelper.assertOutsideSupport(estimator, new TriangularDist(A, B, C), Math.nextDown(A), A, B,
                Math.nextUp(B), Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY);
    }

    /**
     * The cumulative distribution function is that of the distribution.
     */
    @Test
    void cdf_whenCalled_returnsDistributionCdf() {
        final var distribution = new TriangularDist(A, B, C);

        assertEquals(distribution.cdf(C), estimator.cdf(C, distribution));
    }

    /**
     * Computes the logarithm of the likelihood.
     *
     * @param distribution distribution to be evaluated.
     * @param samples      samples.
     * @return logarithm of the likelihood.
     */
    private double likelihood(final TriangularDist distribution, final SampleSummary samples) {
        return samples.sum(x -> estimator.logP(x, distribution));
    }

    /**
     * Searches the most likely distribution over a grid of ends, finer close to the extreme samples, trying all samples
     * as modes, and both ends.
     *
     * @param samples samples.
     * @return largest logarithm of the likelihood found.
     */
    private double bruteForce(final SampleSummary samples) {
        final var range = samples.max() - samples.min();
        var best = Double.NEGATIVE_INFINITY;
        for (var i = 0; i <= GRID_SIZE; i++) {
            final var a = samples.min() - range * GRID_SPAN * Math.pow((double) i / GRID_SIZE, 2.0);
            for (var j = 0; j <= GRID_SIZE; j++) {
                final var b = samples.max() + range * GRID_SPAN * Math.pow((double) j / GRID_SIZE, 2.0);
                best = Math.max(best, likelihood(new TriangularDist(a, b, a), samples));
                best = Math.max(best, likelihood(new TriangularDist(a, b, b), samples));
                for (var k = 0; k < samples.size(); k++) {
                    best = Math.max(best, likelihood(new TriangularDist(a, b, samples.value(k)), samples));
                }
            }
        }
        return best;
    }
}
