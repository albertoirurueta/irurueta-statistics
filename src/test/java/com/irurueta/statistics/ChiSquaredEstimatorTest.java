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
 * Tests of {@link ChiSquaredEstimator}.
 */
class ChiSquaredEstimatorTest {

    /**
     * Seed of the randomizers.
     */
    private static final int SEED = 1;

    /**
     * Degrees of freedom of the distribution.
     */
    private static final double NU = 5.0;

    /**
     * Degrees of freedom below two.
     */
    private static final double SMALL_NU = 0.5;

    /**
     * Largest error of the estimated parameter.
     */
    private static final double TOLERANCE = 0.1;

    /**
     * Large sample value, solved with the asymptotic expression.
     */
    private static final double HUGE = 1e12;

    /**
     * Point where the density underflows.
     */
    private static final double FAR = 5000.0;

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
    private static final EstimatorTestHelper.Parameters<ChiSqDist> PARAMETERS = new EstimatorTestHelper.Parameters<>(
            d -> new double[]{d.getNu()}, v -> new ChiSqDist(v[0]));

    /**
     * Estimator being tested.
     */
    private final ChiSquaredEstimator estimator = new ChiSquaredEstimator();

    /**
     * The type is that of the estimated distribution.
     */
    @Test
    void getType_whenCalled_returnsType() {
        assertEquals(DistributionType.CHI_SQUARED, estimator.getType());
    }

    /**
     * The true parameters are recovered from random samples.
     */
    @Test
    void estimate_whenSamplesAreDrawnFromDistribution_recoversParameters() throws MaxIterationsExceededException {
        final var expected = new ChiSqDist(NU);
        final var values = new ChiSqRandomizer(new Random(SEED), expected)
                .nextDoubles(EstimatorTestHelper.SAMPLES);

        EstimatorTestHelper.assertRecovers(estimator, PARAMETERS, values, expected, TOLERANCE);
    }

    /**
     * The parameter below two degrees of freedom is recovered.
     */
    @Test
    void estimate_whenDegreesOfFreedomAreFew_recoversParameter() throws MaxIterationsExceededException {
        final var expected = new ChiSqDist(SMALL_NU);
        final var values = new ChiSqRandomizer(new Random(SEED), expected)
                .nextDoubles(EstimatorTestHelper.SAMPLES);

        EstimatorTestHelper.assertRecovers(estimator, PARAMETERS, values, expected, TOLERANCE);
    }

    /**
     * Weighted points give the same estimate as repeated samples.
     */
    @Test
    void estimate_whenSamplesAreRepeated_honoursWeights() throws MaxIterationsExceededException {
        EstimatorTestHelper.assertWeightsAsRepetitions(estimator, PARAMETERS, VALUES, WEIGHTS);
    }

    /**
     * Extreme positive samples have an estimate, even if equal.
     */
    @Test
    void estimate_whenSamplesAreExtreme_returnsEstimate() throws MaxIterationsExceededException {
        final var huge = estimator.estimate(EstimatorTestHelper.summarize(HUGE, HUGE)).orElseThrow();
        final var tiny = estimator.estimate(EstimatorTestHelper.summarize(Double.MIN_VALUE)).orElseThrow();
        final var largest = estimator.estimate(EstimatorTestHelper.summarize(Double.MAX_VALUE));

        assertEquals(HUGE, huge.getNu(), 2.0);
        assertEquals(-2.0 / Math.log(Double.MIN_VALUE), tiny.getNu(), TOLERANCE * tiny.getNu());
        assertTrue(largest.map(d -> Double.isFinite(d.getNu())).orElse(true));
    }

    /**
     * No estimate is found for samples that cannot be fitted.
     */
    @Test
    void estimate_whenSamplesCannotBeFitted_returnsEmpty() throws MaxIterationsExceededException {
        EstimatorTestHelper.assertEmpty(estimator);
        EstimatorTestHelper.assertEmpty(estimator, 0.0, NU);
        EstimatorTestHelper.assertEmpty(estimator, -NU, NU);
    }

    /**
     * The logarithm of the density matches the density.
     */
    @Test
    void logP_whenPointIsInSupport_returnsLogarithmOfDensity() {
        EstimatorTestHelper.assertLogP(estimator, new ChiSqDist(NU), Double.MIN_VALUE, 1.0, NU, FAR);
        EstimatorTestHelper.assertLogP(estimator, new ChiSqDist(SMALL_NU), 1.0, NU, FAR);
        EstimatorTestHelper.assertLogP(estimator, new ChiSqDist(FAR / NU), 1.0, NU, FAR / NU, FAR);
    }

    /**
     * Points without density give negative infinity.
     */
    @Test
    void logP_whenPointIsOutsideSupport_returnsNegativeInfinity() {
        EstimatorTestHelper.assertOutsideSupport(estimator, new ChiSqDist(NU), -1.0, 0.0,
                Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY);
    }

    /**
     * The cumulative distribution function is zero below the support.
     */
    @Test
    void cdf_whenCalled_returnsCdfOfDistribution() throws MaxIterationsExceededException {
        final var distribution = new ChiSqDist(NU);

        assertEquals(distribution.cdf(NU), estimator.cdf(NU, distribution));
        assertEquals(0.0, estimator.cdf(0.0, distribution));
        assertEquals(0.0, estimator.cdf(-1.0, distribution));
    }


    /**
     * For huge degrees of freedom the cumulative distribution function is a probability, about a half at the mean,
     * where the incomplete gamma function is no longer accurate.
     */
    @Test
    void cdf_whenHugeDegreesOfFreedom_returnsProbabilities() throws MaxIterationsExceededException {
        final var nu = 1e16;
        final var distribution = new ChiSqDist(nu);
        final var deviation = Math.sqrt(2.0 * nu);

        assertEquals(0.5, estimator.cdf(nu, distribution), 1e-6);
        assertEquals(NormalDist.cdf(1.0, 0.0, 1.0), estimator.cdf(nu + deviation, distribution), 1e-6);
        assertEquals(0.0, estimator.cdf(0.0, distribution));
        assertEquals(1.0, estimator.cdf(2.0 * nu, distribution));
    }
}
