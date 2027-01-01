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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

/**
 * Tests of {@link WeibullEstimator}.
 */
class WeibullEstimatorTest {

    /**
     * Seed of the randomizers.
     */
    private static final int SEED = 1;

    /**
     * Scale of the distribution.
     */
    private static final double LAMBDA = 2.0;

    /**
     * Shape of the distribution.
     */
    private static final double K = 1.5;

    /**
     * Shape below one.
     */
    private static final double SMALL_K = 0.5;

    /**
     * Largest error of the estimated parameters.
     */
    private static final double TOLERANCE = 0.1;

    /**
     * Large sample value whose powers overflow.
     */
    private static final double HUGE = 1e300;

    /**
     * Point where the density underflows.
     */
    private static final double FAR = 1000.0;

    /**
     * Distinct values of the weighted samples.
     */
    private static final double[] VALUES = {0.5, 1.0, 2.0, 5.0, 9.0};

    /**
     * Repetitions of the weighted samples.
     */
    private static final int[] WEIGHTS = {4, 3, 2, 2, 1};

    /**
     * Access to the parameters of the distribution.
     */
    private static final EstimatorTestHelper.Parameters<WeibullDist> PARAMETERS = new EstimatorTestHelper.Parameters<>(
            d -> new double[]{d.getLambda(), d.getK()}, v -> new WeibullDist(v[0], v[1]));

    /**
     * Estimator being tested.
     */
    private final WeibullEstimator estimator = new WeibullEstimator();

    /**
     * The type is that of the estimated distribution.
     */
    @Test
    void getType_whenCalled_returnsType() {
        assertEquals(DistributionType.WEIBULL, estimator.getType());
    }

    /**
     * The true parameters are recovered from random samples.
     */
    @Test
    void estimate_whenSamplesAreDrawnFromDistribution_recoversParameters() throws MaxIterationsExceededException {
        final var expected = new WeibullDist(LAMBDA, K);
        final var values = new WeibullRandomizer(new Random(SEED), expected)
                .nextDoubles(EstimatorTestHelper.SAMPLES);

        EstimatorTestHelper.assertRecovers(estimator, PARAMETERS, values, expected, TOLERANCE, TOLERANCE);
    }

    /**
     * Parameters of a shape below one are recovered.
     */
    @Test
    void estimate_whenShapeIsBelowOne_recoversParameters() throws MaxIterationsExceededException {
        final var expected = new WeibullDist(LAMBDA, SMALL_K);
        final var values = new WeibullRandomizer(new Random(SEED), expected)
                .nextDoubles(EstimatorTestHelper.SAMPLES);

        EstimatorTestHelper.assertRecovers(estimator, PARAMETERS, values, expected, TOLERANCE, TOLERANCE);
    }

    /**
     * Weighted points give the same estimate as repeated samples.
     */
    @Test
    void estimate_whenSamplesAreRepeated_honoursWeights() throws MaxIterationsExceededException {
        EstimatorTestHelper.assertWeightsAsRepetitions(estimator, PARAMETERS, VALUES, WEIGHTS);
    }

    /**
     * Extreme samples are fitted without overflow.
     */
    @Test
    void estimate_whenSamplesAreExtreme_returnsEstimate() throws MaxIterationsExceededException {
        final var huge = EstimatorTestHelper.summarize(HUGE, 2.0 * HUGE, 3.0 * HUGE);
        final var spread = EstimatorTestHelper.summarize(Double.MIN_VALUE, 1.0, Double.MAX_VALUE);
        final var close = EstimatorTestHelper.summarize(1.0, Math.nextUp(1.0));

        final var hugeResult = estimator.estimate(huge).orElseThrow();

        assertTrue(hugeResult.getLambda() > HUGE);
        assertTrue(estimator.estimate(spread).isPresent());
        assertTrue(estimator.estimate(close).isPresent());
    }

    /**
     * No estimate is found for samples that cannot be fitted.
     */
    @Test
    void estimate_whenSamplesCannotBeFitted_returnsEmpty() throws MaxIterationsExceededException {
        EstimatorTestHelper.assertEmpty(estimator);
        EstimatorTestHelper.assertEmpty(estimator, LAMBDA);
        EstimatorTestHelper.assertEmpty(estimator, LAMBDA, LAMBDA);
        EstimatorTestHelper.assertEmpty(estimator, 0.0, LAMBDA);
        EstimatorTestHelper.assertEmpty(estimator, -LAMBDA, LAMBDA);
    }

    /**
     * The logarithm of the density matches the density.
     */
    @Test
    void logP_whenPointIsInSupport_returnsLogarithmOfDensity() {
        EstimatorTestHelper.assertLogP(estimator, new WeibullDist(LAMBDA, K), Double.MIN_VALUE, 1.0, LAMBDA, FAR);
        EstimatorTestHelper.assertLogP(estimator, new WeibullDist(LAMBDA, SMALL_K), 1.0, FAR);
        EstimatorTestHelper.assertLogP(estimator, new WeibullDist(LAMBDA, 1.0), 0.0);
    }

    /**
     * Points without density give negative infinity.
     */
    @Test
    void logP_whenPointIsOutsideSupport_returnsNegativeInfinity() {
        EstimatorTestHelper.assertOutsideSupport(estimator, new WeibullDist(LAMBDA, K), -1.0, 0.0, HUGE,
                Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY);
    }

    /**
     * The cumulative distribution function is that of the distribution.
     */
    @Test
    void cdf_whenCalled_returnsCdfOfDistribution() {
        final var distribution = new WeibullDist(LAMBDA, K);

        assertEquals(distribution.cdf(1.0), estimator.cdf(1.0, distribution));
    }
}
