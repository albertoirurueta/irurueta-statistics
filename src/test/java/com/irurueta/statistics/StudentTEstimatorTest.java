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

/**
 * Tests of {@link StudentTEstimator}.
 */
class StudentTEstimatorTest {

    /**
     * Seed of the randomizers.
     */
    private static final int SEED = 1;

    /**
     * Degrees of freedom of the distribution.
     */
    private static final double NU = 5.0;

    /**
     * Location of the distribution.
     */
    private static final double MU = 1.0;

    /**
     * Scale of the distribution.
     */
    private static final double SIG = 2.0;

    /**
     * Largest error of the estimated degrees of freedom.
     */
    private static final double NU_TOLERANCE = 0.6;

    /**
     * Largest error of the estimated location and scale.
     */
    private static final double TOLERANCE = 0.08;

    /**
     * Degrees of freedom of a distribution with very heavy tails.
     */
    private static final double SMALL_NU = 0.5;

    /**
     * Smallest degrees of freedom expected for normal samples.
     */
    private static final double NORMAL_NU = 100.0;

    /**
     * Largest degrees of freedom that can be estimated.
     */
    private static final double MAX_NU = 1e6;

    /**
     * Number of samples holding a repeated value.
     */
    private static final int REPEATED = 300;

    /**
     * Number of samples with a repeated value.
     */
    private static final int TOTAL = 400;

    /**
     * Number of repetitions leaving no valid degrees of freedom when only one sample differs.
     */
    private static final int DOMINANT = 600000;

    /**
     * Point where the density underflows.
     */
    private static final double FAR = 1e200;

    /**
     * Distinct values of the weighted samples.
     */
    private static final double[] VALUES = {-30.0, -3.0, -1.0, 0.0, 0.5, 1.0, 2.0, 25.0};

    /**
     * Repetitions of the weighted samples.
     */
    private static final int[] WEIGHTS = {1, 1, 2, 2, 2, 2, 1, 1};

    /**
     * Parameters of the distribution.
     */
    private static final EstimatorTestHelper.Parameters<StudentTDist> PARAMETERS =
            new EstimatorTestHelper.Parameters<>(
                    d -> new double[]{d.getNu(), d.getMu(), d.getSig()},
                    v -> new StudentTDist(v[0], v[1], v[2]));

    /**
     * Estimator being tested.
     */
    private final StudentTEstimator estimator = new StudentTEstimator();

    /**
     * The type is the Student t distribution.
     */
    @Test
    void getType_whenCalled_returnsStudentT() {
        assertEquals(DistributionType.STUDENT_T, estimator.getType());
    }

    /**
     * Parameters of random samples are recovered.
     */
    @Test
    void estimate_whenRandomSamples_recoversParameters() throws MaxIterationsExceededException {
        final var expected = new StudentTDist(NU, MU, SIG);
        final var values = new StudentTRandomizer(new Random(SEED), expected)
                .nextDoubles(EstimatorTestHelper.SAMPLES);

        EstimatorTestHelper.assertRecovers(estimator, PARAMETERS, values, expected, NU_TOLERANCE, TOLERANCE,
                TOLERANCE);
    }

    /**
     * Degrees of freedom below one are recovered.
     */
    @Test
    void estimate_whenVeryHeavyTails_recoversParameters() throws MaxIterationsExceededException {
        final var expected = new StudentTDist(SMALL_NU, MU, SIG);
        final var values = new StudentTRandomizer(new Random(SEED), expected)
                .nextDoubles(EstimatorTestHelper.SAMPLES);

        EstimatorTestHelper.assertRecovers(estimator, PARAMETERS, values, expected, TOLERANCE, TOLERANCE,
                TOLERANCE);
    }

    /**
     * Normal samples give large degrees of freedom.
     */
    @Test
    void estimate_whenNormalSamples_returnsLargeDegreesOfFreedom() throws MaxIterationsExceededException {
        final var values = new GaussianRandomizer(new Random(SEED), new NormalDist(MU, SIG))
                .nextDoubles(EstimatorTestHelper.SAMPLES);

        final var result = estimator.estimate(EstimatorTestHelper.summarize(values)).orElseThrow();

        assertEquals(MU, result.getMu(), TOLERANCE);
        assertEquals(SIG, result.getSig(), TOLERANCE);
        assertEquals(MAX_NU, result.getNu(), MAX_NU - NORMAL_NU);
    }

    /**
     * Degrees of freedom do not go below the bound given by the most repeated value.
     */
    @Test
    void estimate_whenMostSamplesAreEqual_restrictsDegreesOfFreedom() throws MaxIterationsExceededException {
        final var values = new GaussianRandomizer(new Random(SEED), new NormalDist(MU, SIG)).nextDoubles(TOTAL);
        Arrays.fill(values, 0, REPEATED, MU);

        final var result = estimator.estimate(EstimatorTestHelper.summarize(values)).orElseThrow();

        assertEquals(2.0 * REPEATED / (TOTAL - REPEATED), result.getNu(), TOLERANCE);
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
     * No samples, constant samples and samples leaving no valid degrees of freedom cannot be fitted.
     */
    @Test
    void estimate_whenNoValidDegreesOfFreedom_returnsEmpty() throws MaxIterationsExceededException {
        EstimatorTestHelper.assertEmpty(estimator);
        EstimatorTestHelper.assertEmpty(estimator, MU);
        EstimatorTestHelper.assertEmpty(estimator, SIG, SIG, SIG);

        final var samples = new SampleSummary();
        for (var i = 0; i < DOMINANT; i++) {
            samples.add(MU);
        }
        samples.add(SIG);
        assertTrue(estimator.estimate(samples).isEmpty());
    }

    /**
     * The logarithm of the density is finite even where the density underflows.
     */
    @Test
    void logP_whenAnyPoint_returnsLogarithmOfDensity() {
        EstimatorTestHelper.assertLogP(estimator, new StudentTDist(NU, MU, SIG), -FAR, 0.0, MU, SIG, FAR);
        EstimatorTestHelper.assertLogP(estimator, new StudentTDist(NORMAL_NU * NU, MU, SIG), -FAR, 0.0, SIG, FAR);
        EstimatorTestHelper.assertOutsideSupport(estimator, new StudentTDist(NU, MU, SIG),
                Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY);
    }

    /**
     * The cumulative distribution is that of the distribution.
     */
    @Test
    void cdf_whenCalled_returnsDistributionCdf() throws MaxIterationsExceededException {
        final var distribution = new StudentTDist(NU, MU, SIG);

        assertEquals(distribution.cdf(SIG), estimator.cdf(SIG, distribution));
    }
}
