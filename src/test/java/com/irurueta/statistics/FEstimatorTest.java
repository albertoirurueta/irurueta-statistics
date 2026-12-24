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
 * Tests of {@link FEstimator}.
 */
class FEstimatorTest {

    /**
     * Seed of the randomizers.
     */
    private static final int SEED = 1;

    /**
     * First degrees of freedom of the distribution.
     */
    private static final double NU1 = 5.0;

    /**
     * Second degrees of freedom of the distribution.
     */
    private static final double NU2 = 10.0;

    /**
     * Largest relative error of the estimated parameters.
     */
    private static final double RELATIVE_TOLERANCE = 0.1;

    /**
     * Point of the support.
     */
    private static final double POINT = 1.5;

    /**
     * Point where the density underflows.
     */
    private static final double FAR = 1e300;

    /**
     * Largest degrees of freedom that can be estimated.
     */
    private static final double MAX_NU = 1e6;

    /**
     * Smallest degrees of freedom expected for samples of a gamma distribution.
     */
    private static final double LARGE_NU = 100.0;

    /**
     * Distinct values of the weighted samples.
     */
    private static final double[] VALUES = {0.1, 0.4, 0.9, 1.5, 6.0};

    /**
     * Repetitions of the weighted samples.
     */
    private static final int[] WEIGHTS = {1, 3, 2, 2, 1};

    /**
     * Parameters of the distribution.
     */
    private static final EstimatorTestHelper.Parameters<FDist> PARAMETERS =
            new EstimatorTestHelper.Parameters<>(d -> new double[]{d.getNu1(), d.getNu2()},
                    v -> new FDist(v[0], v[1]));

    /**
     * Estimator being tested.
     */
    private final FEstimator estimator = new FEstimator();

    /**
     * The type is the F distribution.
     */
    @Test
    void getType_whenCalled_returnsF() {
        assertEquals(DistributionType.F, estimator.getType());
    }

    /**
     * Parameters of random samples are recovered, with errors up to 10% of them.
     */
    @ParameterizedTest
    @CsvSource({"5,10", "1,1", "20,3", "8,40", "0.5,2"})
    void estimate_whenRandomSamples_recoversParameters(final double nu1, final double nu2)
            throws MaxIterationsExceededException {
        final var expected = new FDist(nu1, nu2);
        final var values = new FRandomizer(new Random(SEED), expected).nextDoubles(EstimatorTestHelper.SAMPLES);

        EstimatorTestHelper.assertRecovers(estimator, PARAMETERS, values, expected, RELATIVE_TOLERANCE * nu1,
                RELATIVE_TOLERANCE * nu2);
    }

    /**
     * Samples of the limit of the distribution as the second degrees of freedom grow give very large ones.
     */
    @Test
    void estimate_whenChiSquaredLimit_returnsLargeSecondDegreesOfFreedom() throws MaxIterationsExceededException {
        final var values = new GammaRandomizer(new Random(SEED), new GammaDist(NU1, NU1))
                .nextDoubles(EstimatorTestHelper.SAMPLES);

        final var result = estimator.estimate(EstimatorTestHelper.summarize(values)).orElseThrow();

        assertEquals(2.0 * NU1, result.getNu1(), 1.0);
        assertEquals(MAX_NU, result.getNu2(), MAX_NU - LARGE_NU);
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
     * No samples, samples which are not positive and constant samples cannot be fitted.
     */
    @Test
    void estimate_whenSamplesCannotBeFitted_returnsEmpty() throws MaxIterationsExceededException {
        EstimatorTestHelper.assertEmpty(estimator);
        EstimatorTestHelper.assertEmpty(estimator, POINT);
        EstimatorTestHelper.assertEmpty(estimator, POINT, POINT);
        EstimatorTestHelper.assertEmpty(estimator, 0.0, POINT);
        EstimatorTestHelper.assertEmpty(estimator, -POINT, POINT);
    }

    /**
     * The logarithm of the density is finite even where the density underflows.
     */
    @Test
    void logP_whenInsideSupport_returnsLogarithmOfDensity() {
        EstimatorTestHelper.assertLogP(estimator, new FDist(NU1, NU2), 1.0 / FAR, POINT, NU2, FAR);
        EstimatorTestHelper.assertLogP(estimator, new FDist(LARGE_NU, LARGE_NU), 1.0 / FAR, POINT, FAR);
        EstimatorTestHelper.assertLogP(estimator, new FDist(2.0, NU2), 0.0, POINT);
        assertEquals(Double.POSITIVE_INFINITY, estimator.logP(0.0, new FDist(1.0, NU2)));
    }

    /**
     * The logarithm of the density is negative infinity where the density is zero.
     */
    @Test
    void logP_whenOutsideSupport_returnsNegativeInfinity() {
        EstimatorTestHelper.assertOutsideSupport(estimator, new FDist(NU1, NU2), -POINT, 0.0,
                Double.POSITIVE_INFINITY);
    }

    /**
     * The cumulative distribution is that of the distribution.
     */
    @Test
    void cdf_whenCalled_returnsDistributionCdf() throws MaxIterationsExceededException {
        final var distribution = new FDist(NU1, NU2);

        assertEquals(distribution.cdf(POINT), estimator.cdf(POINT, distribution));
    }
}
