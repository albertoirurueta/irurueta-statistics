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
 * Tests of {@link LogisticEstimator}.
 */
class LogisticEstimatorTest {

    /**
     * Seed of the randomizer.
     */
    private static final int SEED = 1;

    /**
     * Location of the distribution.
     */
    private static final double MU = 1.0;

    /**
     * Standard deviation of the distribution.
     */
    private static final double SIG = 2.0;

    /**
     * Largest error of the estimated parameters.
     */
    private static final double TOLERANCE = 0.07;

    /**
     * Point where the density underflows.
     */
    private static final double FAR = 1e5;

    /**
     * Distinct values of the weighted samples.
     */
    private static final double[] VALUES = {-3.0, -1.0, 0.0, 2.0, 7.0};

    /**
     * Repetitions of the weighted samples.
     */
    private static final int[] WEIGHTS = {1, 2, 3, 2, 2};

    /**
     * Parameters of the distribution.
     */
    private static final EstimatorTestHelper.Parameters<LogisticDist> PARAMETERS =
            new EstimatorTestHelper.Parameters<>(d -> new double[]{d.getMu(), d.getSig()},
                    v -> new LogisticDist(v[0], v[1]));

    /**
     * Estimator being tested.
     */
    private final LogisticEstimator estimator = new LogisticEstimator();

    /**
     * The type is the logistic distribution.
     */
    @Test
    void getType_whenCalled_returnsLogistic() {
        assertEquals(DistributionType.LOGISTIC, estimator.getType());
    }

    /**
     * Parameters of random samples are recovered.
     */
    @Test
    void estimate_whenRandomSamples_recoversParameters() throws MaxIterationsExceededException {
        final var expected = new LogisticDist(MU, SIG);
        final var values = new LogisticRandomizer(new Random(SEED), expected)
                .nextDoubles(EstimatorTestHelper.SAMPLES);

        EstimatorTestHelper.assertRecovers(estimator, PARAMETERS, values, expected, TOLERANCE, TOLERANCE);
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
     * No samples and constant samples cannot be fitted.
     */
    @Test
    void estimate_whenNoSpread_returnsEmpty() throws MaxIterationsExceededException {
        EstimatorTestHelper.assertEmpty(estimator);
        EstimatorTestHelper.assertEmpty(estimator, MU);
        EstimatorTestHelper.assertEmpty(estimator, SIG, SIG, SIG);
    }

    /**
     * The logarithm of the density is finite even where the density underflows.
     */
    @Test
    void logP_whenAnyPoint_returnsLogarithmOfDensity() {
        EstimatorTestHelper.assertLogP(estimator, new LogisticDist(MU, SIG), -FAR, 0.0, MU, SIG, FAR);
        EstimatorTestHelper.assertOutsideSupport(estimator, new LogisticDist(MU, SIG), Double.NEGATIVE_INFINITY,
                Double.POSITIVE_INFINITY);
    }

    /**
     * The cumulative distribution is that of the distribution.
     */
    @Test
    void cdf_whenCalled_returnsDistributionCdf() {
        final var distribution = new LogisticDist(MU, SIG);

        assertEquals(distribution.cdf(SIG), estimator.cdf(SIG, distribution));
    }
}
