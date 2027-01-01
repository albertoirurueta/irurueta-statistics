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

import java.util.Random;

import org.junit.jupiter.api.Test;

/**
 * Tests of {@link GeometricEstimator}.
 */
class GeometricEstimatorTest {

    /**
     * Seed of the randomizer.
     */
    private static final int SEED = 1;

    /**
     * Success probability of the distribution.
     */
    private static final double SUCCESS_PROBABILITY = 0.3;

    /**
     * Largest error of the estimated probability.
     */
    private static final double TOLERANCE = 0.01;

    /**
     * Point where the mass underflows.
     */
    private static final double FAR = 5000.0;

    /**
     * Point near the mean.
     */
    private static final double MEAN_POINT = 2.0;

    /**
     * Point between two integers.
     */
    private static final double BETWEEN = 2.5;

    /**
     * Distinct values of the weighted samples.
     */
    private static final double[] VALUES = {0.0, 1.0, 2.0, 5.0, 9.0};

    /**
     * Repetitions of the weighted samples.
     */
    private static final int[] WEIGHTS = {4, 3, 2, 2, 1};

    /**
     * Parameters of the distribution.
     */
    private static final EstimatorTestHelper.Parameters<GeometricDist> PARAMETERS =
            new EstimatorTestHelper.Parameters<>(d -> new double[]{d.getSuccessProbability()},
                    v -> new GeometricDist(v[0]));

    /**
     * Estimator being tested.
     */
    private final GeometricEstimator estimator = new GeometricEstimator();

    /**
     * The type is Geometric.
     */
    @Test
    void getType_whenCalled_returnsGeometric() {
        assertEquals(DistributionType.GEOMETRIC, estimator.getType());
    }

    /**
     * The true success probability is recovered from random samples.
     */
    @Test
    void estimate_whenSamplesAreRandom_recoversParameters() throws MaxIterationsExceededException {
        final var expected = new GeometricDist(SUCCESS_PROBABILITY);
        final var values = new GeometricRandomizer(new Random(SEED), expected)
                .nextDoubles(EstimatorTestHelper.SAMPLES);

        EstimatorTestHelper.assertRecovers(estimator, PARAMETERS, values, expected, TOLERANCE);
    }

    /**
     * Weighted points count as repeated samples.
     */
    @Test
    void estimate_whenSamplesAreRepeated_usesWeights() throws MaxIterationsExceededException {
        EstimatorTestHelper.assertWeightsAsRepetitions(estimator, PARAMETERS, VALUES, WEIGHTS);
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
     * Missing, negative or all zero samples cannot be fitted.
     */
    @Test
    void estimate_whenSamplesCannotBeFitted_returnsEmpty() throws MaxIterationsExceededException {
        EstimatorTestHelper.assertEmpty(estimator);
        EstimatorTestHelper.assertEmpty(estimator, -1.0, 2.0, 3.0);
        EstimatorTestHelper.assertEmpty(estimator, 0.0, 0.0);
    }

    /**
     * The logarithm of the mass is computed inside the support, even between integers and where it underflows.
     */
    @Test
    void logP_whenInsideSupport_returnsLogarithmOfMass() {
        final var distribution = new GeometricDist(SUCCESS_PROBABILITY);

        EstimatorTestHelper.assertLogP(estimator, distribution, 0.0, 1.0, MEAN_POINT, FAR);
        assertTrue(Double.isFinite(estimator.logP(BETWEEN, distribution)));
    }

    /**
     * The logarithm of the mass is negative infinity outside the support.
     */
    @Test
    void logP_whenOutsideSupport_returnsNegativeInfinity() {
        EstimatorTestHelper.assertOutsideSupport(estimator, new GeometricDist(SUCCESS_PROBABILITY), -1.0,
                Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, Double.NaN);
    }

    /**
     * Points are rounded down to evaluate the cumulative distribution function.
     */
    @Test
    void cdf_whenPointIsNotInteger_roundsDown() throws MaxIterationsExceededException {
        final var distribution = new GeometricDist(SUCCESS_PROBABILITY);

        assertEquals(distribution.cdf(2), estimator.cdf(BETWEEN, distribution));
        assertEquals(0.0, estimator.cdf(-0.5, distribution));
    }
}
