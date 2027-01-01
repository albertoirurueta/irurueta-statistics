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

import java.util.Random;

import org.junit.jupiter.api.Test;

/**
 * Tests of {@link LognormalEstimator}.
 */
class LognormalEstimatorTest {

    /**
     * Seed of the randomizer.
     */
    private static final int SEED = 1;

    /**
     * Distinct values of the weighted samples.
     */
    private static final double[] VALUES = {0.25, 0.5, 1.0, 4.0, 7.0};

    /**
     * Repetitions of the weighted samples.
     */
    private static final int[] WEIGHTS = {4, 3, 2, 2, 1};

    /**
     * Point where the cumulative distribution function is evaluated.
     */
    private static final double POINT = 1.25;

    /**
     * Access to the parameters of the distribution.
     */
    private static final EstimatorTestHelper.Parameters<LognormalDist> PARAMETERS = new EstimatorTestHelper.Parameters<>(
            d -> new double[]{d.getMu(), d.getSig()}, v -> new LognormalDist(v[0], v[1]));

    /**
     * Estimator being tested.
     */
    private final LognormalEstimator estimator = new LognormalEstimator();

    /**
     * The type is the one of the estimated distribution.
     */
    @Test
    void getType_whenCalled_returnsLognormal() {
        assertEquals(DistributionType.LOGNORMAL, estimator.getType());
    }

    /**
     * The parameters of the distribution of the samples are recovered and maximize the likelihood.
     */
    @Test
    void estimate_whenSamplesFollowDistribution_recoversParameters() throws MaxIterationsExceededException {
        final var expected = new LognormalDist(0.5, 0.75);
        final var values = new LognormalRandomizer(new Random(SEED), expected).nextDoubles(EstimatorTestHelper.SAMPLES);

        EstimatorTestHelper.assertRecovers(estimator, PARAMETERS, values, expected, 0.03, 0.03);
    }

    /**
     * Weighted samples give the same estimate as repeated ones.
     */
    @Test
    void estimate_whenSamplesAreRepeated_honoursWeights() throws MaxIterationsExceededException {
        EstimatorTestHelper.assertWeightsAsRepetitions(estimator, PARAMETERS, VALUES, WEIGHTS);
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
     * No samples cannot be fitted.
     */
    @Test
    void estimate_whenNoSamples_returnsEmpty() throws MaxIterationsExceededException {
        EstimatorTestHelper.assertEmpty(estimator);
    }

    /**
     * Constant samples cannot be fitted.
     */
    @Test
    void estimate_whenSamplesAreConstant_returnsEmpty() throws MaxIterationsExceededException {
        EstimatorTestHelper.assertEmpty(estimator, 2.0, 2.0, 2.0);
    }

    /**
     * Zero samples are not allowed.
     */
    @Test
    void estimate_whenSampleIsZero_returnsEmpty() throws MaxIterationsExceededException {
        EstimatorTestHelper.assertEmpty(estimator, 0.0, 1.0, 2.0);
    }

    /**
     * Negative samples are not allowed.
     */
    @Test
    void estimate_whenSampleIsNegative_returnsEmpty() throws MaxIterationsExceededException {
        EstimatorTestHelper.assertEmpty(estimator, -1.0, 1.0, 2.0);
    }

    /**
     * Samples with equal logarithms cannot be fitted.
     */
    @Test
    void estimate_whenLogarithmsAreEqual_returnsEmpty() throws MaxIterationsExceededException {
        EstimatorTestHelper.assertEmpty(estimator, 1e300, Math.nextUp(1e300));
    }

    /**
     * The logarithm of the density is finite on the support, even where the density underflows.
     */
    @Test
    void logP_whenInsideSupport_returnsLogarithmOfDensity() {
        EstimatorTestHelper.assertLogP(estimator, new LognormalDist(0.5, 0.75),
                1e-200, 0.5, 3.0, 1e200);
    }

    /**
     * The logarithm of the density is negative infinity outside the support.
     */
    @Test
    void logP_whenOutsideSupport_returnsNegativeInfinity() {
        EstimatorTestHelper.assertOutsideSupport(estimator, new LognormalDist(0.5, 0.75),
                -1.0, 0.0, Double.NaN, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY);
    }

    /**
     * The cumulative distribution function is the one of the distribution.
     */
    @Test
    void cdf_whenEvaluated_returnsDistributionValue() throws MaxIterationsExceededException {
        final var distribution = new LognormalDist(0.5, 0.75);

        assertEquals(distribution.cdf(POINT), estimator.cdf(POINT, distribution), 0.0);
    }
}
