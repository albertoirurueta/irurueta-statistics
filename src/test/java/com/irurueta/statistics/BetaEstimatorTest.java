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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Tests of {@link BetaEstimator}.
 */
class BetaEstimatorTest {

    /**
     * Seed of the randomizer.
     */
    private static final int SEED = 1;

    /**
     * First parameter of the distribution.
     */
    private static final double ALPHA = 2.0;

    /**
     * Second parameter of the distribution.
     */
    private static final double BETA = 5.0;

    /**
     * Largest relative error of the estimated parameters.
     */
    private static final double RELATIVE_TOLERANCE = 0.05;

    /**
     * Point where the density underflows for large parameters.
     */
    private static final double TINY = 1e-20;

    /**
     * Large parameter of a distribution.
     */
    private static final double LARGE = 50.0;

    /**
     * Point inside the support.
     */
    private static final double POINT = 0.3;

    /**
     * Distinct values of the weighted samples.
     */
    private static final double[] VALUES = {0.05, 0.2, 0.4, 0.6, 0.9};

    /**
     * Repetitions of the weighted samples.
     */
    private static final int[] WEIGHTS = {1, 3, 2, 2, 1};

    /**
     * Parameters of the distribution.
     */
    private static final EstimatorTestHelper.Parameters<BetaDist> PARAMETERS =
            new EstimatorTestHelper.Parameters<>(d -> new double[]{d.getAlpha(), d.getBeta()},
                    v -> new BetaDist(v[0], v[1]));

    /**
     * Estimator being tested.
     */
    private final BetaEstimator estimator = new BetaEstimator();

    /**
     * The type is the beta distribution.
     */
    @Test
    void getType_whenCalled_returnsBeta() {
        assertEquals(DistributionType.BETA, estimator.getType());
    }

    /**
     * Parameters of random samples are recovered, with errors up to 5% of them.
     */
    @ParameterizedTest
    @CsvSource({"2,5", "0.5,0.5", "1,3", "40,20"})
    void estimate_whenRandomSamples_recoversParameters(final double alpha, final double beta)
            throws MaxIterationsExceededException {
        final var expected = new BetaDist(alpha, beta);
        final var values = new BetaRandomizer(new Random(SEED), expected)
                .nextDoubles(EstimatorTestHelper.SAMPLES);

        EstimatorTestHelper.assertRecovers(estimator, PARAMETERS, values, expected, RELATIVE_TOLERANCE * alpha,
                RELATIVE_TOLERANCE * beta);
    }

    /**
     * Weights count as repeated samples.
     */
    @Test
    void estimate_whenRepeatedSamples_honoursWeights() throws MaxIterationsExceededException {
        EstimatorTestHelper.assertWeightsAsRepetitions(estimator, PARAMETERS, VALUES, WEIGHTS);
    }

    /**
     * A new instance is returned on every call.
     */
    @Test
    void estimate_whenCalledTwice_returnsDifferentInstances() throws MaxIterationsExceededException {
        final var samples = EstimatorTestHelper.summarize(VALUES);

        assertNotSame(estimator.estimate(samples).orElseThrow(), estimator.estimate(samples).orElseThrow());
    }

    /**
     * Samples outside the open unit interval, constant samples and almost constant ones cannot be fitted.
     */
    @Test
    void estimate_whenSamplesCannotBeFitted_returnsEmpty() throws MaxIterationsExceededException {
        EstimatorTestHelper.assertEmpty(estimator);
        EstimatorTestHelper.assertEmpty(estimator, POINT);
        EstimatorTestHelper.assertEmpty(estimator, POINT, POINT);
        EstimatorTestHelper.assertEmpty(estimator, 0.0, POINT);
        EstimatorTestHelper.assertEmpty(estimator, POINT, 1.0);
        EstimatorTestHelper.assertEmpty(estimator, -POINT, POINT);
        EstimatorTestHelper.assertEmpty(estimator, POINT, Math.nextUp(POINT));
    }

    /**
     * The logarithm of the density is finite even where the density underflows.
     */
    @Test
    void logP_whenInsideSupport_returnsLogarithmOfDensity() {
        EstimatorTestHelper.assertLogP(estimator, new BetaDist(ALPHA, BETA), TINY, POINT, 1.0 - POINT);
        EstimatorTestHelper.assertLogP(estimator, new BetaDist(LARGE, LARGE), TINY, POINT);
        EstimatorTestHelper.assertLogP(estimator, new BetaDist(1.0, BETA), 0.0, POINT);
        EstimatorTestHelper.assertLogP(estimator, new BetaDist(ALPHA, 1.0), POINT, 1.0);
    }

    /**
     * The logarithm of the density is negative infinity where the density is zero.
     */
    @Test
    void logP_whenOutsideSupport_returnsNegativeInfinity() {
        EstimatorTestHelper.assertOutsideSupport(estimator, new BetaDist(ALPHA, BETA), -POINT, 0.0, 1.0,
                1.0 + POINT, Double.POSITIVE_INFINITY);
    }

    /**
     * The cumulative distribution is that of the distribution.
     */
    @Test
    void cdf_whenCalled_returnsDistributionCdf() throws MaxIterationsExceededException {
        final var distribution = new BetaDist(ALPHA, BETA);

        assertEquals(distribution.cdf(POINT), estimator.cdf(POINT, distribution));
    }
}
