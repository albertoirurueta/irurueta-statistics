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
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Tests of {@link BinomialEstimator}.
 */
class BinomialEstimatorTest {

    /**
     * Seed of the randomizer.
     */
    private static final int SEED = 1;

    /**
     * Number of trials of the distribution.
     */
    private static final int N = 5;

    /**
     * Success probability of the distribution.
     */
    private static final double PROBABILITY = 0.6;

    /**
     * Largest error of the estimated number of trials.
     */
    private static final double N_TOLERANCE = 0.5;

    /**
     * Largest error of the estimated success probability.
     */
    private static final double TOLERANCE = 0.01;

    /**
     * Number of trials for which the mass at 0 underflows.
     */
    private static final int LARGE_N = 2000;

    /**
     * Point between two integers.
     */
    private static final double BETWEEN = 2.5;

    /**
     * Distinct values of the weighted samples.
     */
    private static final double[] VALUES = {2.0, 3.0, 4.0, 5.0, 6.0};

    /**
     * Repetitions of the weighted samples.
     */
    private static final int[] WEIGHTS = {2, 4, 5, 3, 1};

    /**
     * Largest number of trials of the exhaustive search.
     */
    private static final int SEARCH_LIMIT = 2000;

    /**
     * Value around which large samples are built.
     */
    private static final double LARGE_MEAN = 1e9;

    /**
     * Relative error allowed for the estimate of a large number of trials.
     */
    private static final double LARGE_TOLERANCE = 1e-6;

    /**
     * Parameters of the distribution.
     */
    private static final EstimatorTestHelper.Parameters<BinomialDist> PARAMETERS =
            new EstimatorTestHelper.Parameters<>(d -> new double[]{d.getN(), d.getSuccessProbability()},
                    v -> new BinomialDist((int) v[0], v[1]), Set.of(0));

    /**
     * Estimator being tested.
     */
    private final BinomialEstimator estimator = new BinomialEstimator();

    /**
     * The type is binomial.
     */
    @Test
    void getType_whenCalled_returnsBinomial() {
        assertEquals(DistributionType.BINOMIAL, estimator.getType());
    }

    /**
     * The true parameters are recovered from random samples.
     */
    @Test
    void estimate_whenSamplesAreRandom_recoversParameters() throws MaxIterationsExceededException {
        final var expected = new BinomialDist(N, PROBABILITY);
        final var values = new BinomialRandomizer(new Random(SEED), expected)
                .nextDoubles(EstimatorTestHelper.SAMPLES);

        EstimatorTestHelper.assertRecovers(estimator, PARAMETERS, values, expected, N_TOLERANCE, TOLERANCE);
    }

    /**
     * Weighted points count as repeated samples.
     */
    @Test
    void estimate_whenSamplesAreRepeated_usesWeights() throws MaxIterationsExceededException {
        EstimatorTestHelper.assertWeightsAsRepetitions(estimator, PARAMETERS, VALUES, WEIGHTS);
    }

    /**
     * The estimated number of trials is the best one found by an exhaustive search.
     *
     * @param low    smallest sample.
     * @param middle intermediate sample.
     * @param high   largest sample.
     * @param weight repetitions of the intermediate sample.
     */
    @ParameterizedTest
    @CsvSource({"0, 1, 2, 2", "0, 3, 7, 1", "90, 100, 112, 3", "0, 5, 11, 1", "4, 5, 6, 1", "0, 9, 10, 20"})
    void estimate_whenSamplesAreUnderdispersed_matchesExhaustiveSearch(final double low, final double middle,
            final double high, final int weight) {
        final var values = new double[weight + 2];
        Arrays.fill(values, middle);
        values[0] = low;
        values[1] = high;
        final var samples = EstimatorTestHelper.summarize(values);

        final var estimate = estimator.estimate(samples);

        var best = 0;
        var bestLikelihood = Double.NEGATIVE_INFINITY;
        for (var n = (int) high; n <= SEARCH_LIMIT; n++) {
            final var distribution = new BinomialDist(n, samples.mean() / n);
            final var likelihood = samples.sum(x -> estimator.logP(x, distribution));
            if (likelihood > bestLikelihood) {
                best = n;
                bestLikelihood = likelihood;
            }
        }
        if (samples.variance() < samples.mean()) {
            assertEquals(best, estimate.orElseThrow().getN());
        } else {
            assertTrue(estimate.isEmpty());
        }
    }

    /**
     * A large number of trials is estimated without losing precision.
     *
     * @param deviation distance of the samples to their mean.
     */
    @ParameterizedTest
    @CsvSource({"1e4", "2e4"})
    void estimate_whenNumberOfTrialsIsLarge_returnsEstimate(final double deviation) {
        final var samples = EstimatorTestHelper.summarize(LARGE_MEAN - deviation, LARGE_MEAN + deviation);

        final var estimate = estimator.estimate(samples).orElseThrow();

        // to first order, the estimate is that of the method of moments
        final var expected = LARGE_MEAN * LARGE_MEAN / (LARGE_MEAN - deviation * deviation);
        assertEquals(expected, estimate.getN(), LARGE_TOLERANCE * expected);
        assertEquals(LARGE_MEAN / expected, estimate.getSuccessProbability(), LARGE_TOLERANCE);
    }

    /**
     * Every call returns a new instance.
     */
    @Test
    void estimate_whenCalledTwice_returnsDifferentInstances() {
        final var samples = EstimatorTestHelper.summarize(VALUES);

        assertNotSame(estimator.estimate(samples).orElseThrow(), estimator.estimate(samples).orElseThrow());
    }

    /**
     * Missing, negative, constant or overdispersed samples, and estimates exceeding the integer range, give no
     * result.
     */
    @Test
    void estimate_whenSamplesCannotBeFitted_returnsEmpty() throws MaxIterationsExceededException {
        EstimatorTestHelper.assertEmpty(estimator);
        EstimatorTestHelper.assertEmpty(estimator, -1.0, 2.0, 3.0);
        EstimatorTestHelper.assertEmpty(estimator, 0.0, 0.0);
        // all equal, the probability would be 1
        EstimatorTestHelper.assertEmpty(estimator, N, N, N);
        // variance equal to and larger than the mean
        EstimatorTestHelper.assertEmpty(estimator, 0.0, 2.0);
        EstimatorTestHelper.assertEmpty(estimator, 0.0, LARGE_N);
        // about 2.5e10 trials
        EstimatorTestHelper.assertEmpty(estimator, LARGE_MEAN - 3.1e4, LARGE_MEAN + 3.1e4);
        // samples beyond the integer range
        EstimatorTestHelper.assertEmpty(estimator, 3.0 * LARGE_MEAN, 3.0 * LARGE_MEAN + 1.0);
    }

    /**
     * The logarithm of the mass is computed inside the support, even between integers and where it underflows.
     */
    @Test
    void logP_whenInsideSupport_returnsLogarithmOfMass() {
        final var distribution = new BinomialDist(N, PROBABILITY);

        EstimatorTestHelper.assertLogP(estimator, distribution, 0.0, 1.0, N);
        EstimatorTestHelper.assertLogP(estimator, new BinomialDist(LARGE_N, PROBABILITY), 0.0, LARGE_N);
        assertTrue(Double.isFinite(estimator.logP(BETWEEN, distribution)));
    }

    /**
     * The logarithm of the mass is negative infinity outside the support.
     */
    @Test
    void logP_whenOutsideSupport_returnsNegativeInfinity() {
        EstimatorTestHelper.assertOutsideSupport(estimator, new BinomialDist(N, PROBABILITY), -1.0, N + 1.0,
                Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, Double.NaN);
    }

    /**
     * Points are rounded down to evaluate the cumulative distribution function.
     */
    @Test
    void cdf_whenPointIsNotInteger_roundsDown() throws MaxIterationsExceededException {
        final var distribution = new BinomialDist(N, PROBABILITY);

        assertEquals(distribution.cdf(2), estimator.cdf(BETWEEN, distribution));
        assertEquals(0.0, estimator.cdf(-0.5, distribution));
    }
}
