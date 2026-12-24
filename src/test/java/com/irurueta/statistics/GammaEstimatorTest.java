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
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.Random;

import org.junit.jupiter.api.Test;

/**
 * Tests of {@link GammaEstimator}.
 */
class GammaEstimatorTest {

    /**
     * Seed of the randomizers.
     */
    private static final int SEED = 1;

    /**
     * Shape of the distribution.
     */
    private static final double ALPHA = 3.0;

    /**
     * Rate of the distribution.
     */
    private static final double BETA = 1.5;

    /**
     * Shape below one.
     */
    private static final double SMALL_ALPHA = 0.4;

    /**
     * Shape using Stirling's series.
     */
    private static final double LARGE_ALPHA = 50.0;

    /**
     * Largest error of the estimated parameters.
     */
    private static final double TOLERANCE = 0.1;

    /**
     * Largest error of the estimated parameters of a large shape.
     */
    private static final double LARGE_TOLERANCE = 2.0;

    /**
     * Value around which nearly equal samples are placed.
     */
    private static final double OFFSET = 1e9;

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
    private static final EstimatorTestHelper.Parameters<GammaDist> PARAMETERS = new EstimatorTestHelper.Parameters<>(
            d -> new double[]{d.getAlpha(), d.getBeta()}, v -> new GammaDist(v[0], v[1]));

    /**
     * Estimator being tested.
     */
    private final GammaEstimator estimator = new GammaEstimator();

    /**
     * The type is that of the estimated distribution.
     */
    @Test
    void getType_whenCalled_returnsType() {
        assertEquals(DistributionType.GAMMA, estimator.getType());
    }

    /**
     * The true parameters are recovered from random samples.
     */
    @Test
    void estimate_whenSamplesAreDrawnFromDistribution_recoversParameters() throws MaxIterationsExceededException {
        final var expected = new GammaDist(ALPHA, BETA);
        final var values = new GammaRandomizer(new Random(SEED), expected)
                .nextDoubles(EstimatorTestHelper.SAMPLES);

        EstimatorTestHelper.assertRecovers(estimator, PARAMETERS, values, expected, TOLERANCE, TOLERANCE);
    }

    /**
     * Parameters of a shape below one are recovered.
     */
    @Test
    void estimate_whenShapeIsBelowOne_recoversParameters() throws MaxIterationsExceededException {
        final var expected = new GammaDist(SMALL_ALPHA, BETA);
        final var values = new GammaRandomizer(new Random(SEED), expected)
                .nextDoubles(EstimatorTestHelper.SAMPLES);

        EstimatorTestHelper.assertRecovers(estimator, PARAMETERS, values, expected, TOLERANCE, TOLERANCE);
    }

    /**
     * Parameters of a large shape are recovered.
     */
    @Test
    void estimate_whenShapeIsLarge_recoversParameters() throws MaxIterationsExceededException {
        final var expected = new GammaDist(LARGE_ALPHA, BETA);
        final var values = new GammaRandomizer(new Random(SEED), expected)
                .nextDoubles(EstimatorTestHelper.SAMPLES);

        EstimatorTestHelper.assertRecovers(estimator, PARAMETERS, values, expected, LARGE_TOLERANCE, TOLERANCE);
    }

    /**
     * Weighted points give the same estimate as repeated samples.
     */
    @Test
    void estimate_whenSamplesAreRepeated_honoursWeights() throws MaxIterationsExceededException {
        EstimatorTestHelper.assertWeightsAsRepetitions(estimator, PARAMETERS, VALUES, WEIGHTS);
    }

    /**
     * Nearly equal samples give a large shape with the right mean.
     */
    @Test
    void estimate_whenSamplesAreNearlyEqual_returnsLargeShape() throws MaxIterationsExceededException {
        final var samples = EstimatorTestHelper.summarize(OFFSET - 1.0, OFFSET, OFFSET + 1.0);

        final var result = estimator.estimate(samples).orElseThrow();

        final var variance = 2.0 / 3.0;
        assertEquals(OFFSET * OFFSET / variance, result.getAlpha(), TOLERANCE * OFFSET * OFFSET);
        assertEquals(OFFSET, result.getMean(), TOLERANCE);
        assertEquals(-Math.log(2.0 * Math.PI * variance) / 2.0, estimator.logP(OFFSET, result), TOLERANCE);
    }

    /**
     * No estimate is found for samples that cannot be fitted.
     */
    @Test
    void estimate_whenSamplesCannotBeFitted_returnsEmpty() throws MaxIterationsExceededException {
        EstimatorTestHelper.assertEmpty(estimator);
        EstimatorTestHelper.assertEmpty(estimator, ALPHA);
        EstimatorTestHelper.assertEmpty(estimator, ALPHA, ALPHA);
        EstimatorTestHelper.assertEmpty(estimator, 0.0, ALPHA);
        EstimatorTestHelper.assertEmpty(estimator, -ALPHA, ALPHA);
        EstimatorTestHelper.assertEmpty(estimator, Double.MIN_VALUE, 2.0 * Double.MIN_VALUE);
    }

    /**
     * The logarithm of the density matches the density.
     */
    @Test
    void logP_whenPointIsInSupport_returnsLogarithmOfDensity() {
        EstimatorTestHelper.assertLogP(estimator, new GammaDist(ALPHA, BETA), Double.MIN_VALUE, BETA, ALPHA, FAR);
        EstimatorTestHelper.assertLogP(estimator, new GammaDist(SMALL_ALPHA, BETA), BETA, FAR);
        EstimatorTestHelper.assertLogP(estimator, new GammaDist(LARGE_ALPHA, BETA), 1.0, BETA,
                LARGE_ALPHA / BETA, LARGE_ALPHA, FAR);
        EstimatorTestHelper.assertLogP(estimator, new GammaDist(1.0, BETA), 0.0);
    }

    /**
     * Points without density give negative infinity.
     */
    @Test
    void logP_whenPointIsOutsideSupport_returnsNegativeInfinity() {
        final var distribution = new GammaDist(ALPHA, BETA);

        EstimatorTestHelper.assertOutsideSupport(estimator, distribution, -1.0, 0.0, Double.NEGATIVE_INFINITY,
                Double.POSITIVE_INFINITY);
    }

    /**
     * The cumulative distribution function is that of the distribution.
     */
    @Test
    void cdf_whenCalled_returnsCdfOfDistribution() throws MaxIterationsExceededException {
        final var distribution = new GammaDist(ALPHA, BETA);

        assertEquals(distribution.cdf(BETA), estimator.cdf(BETA, distribution));
    }


    /**
     * For a huge shape the cumulative distribution function is a probability, about a half at the mean, where the
     * incomplete gamma function is no longer accurate.
     */
    @Test
    void cdf_whenHugeShape_returnsProbabilities() throws MaxIterationsExceededException {
        final var alpha = 5e15;
        final var distribution = new GammaDist(alpha, 1.0);
        final var deviation = Math.sqrt(alpha);

        assertEquals(0.5, estimator.cdf(alpha, distribution), 1e-6);
        assertEquals(NormalDist.cdf(1.0, 0.0, 1.0), estimator.cdf(alpha + deviation, distribution), 1e-6);
        assertEquals(NormalDist.cdf(-2.0, 0.0, 1.0), estimator.cdf(alpha - 2.0 * deviation, distribution), 1e-6);
        assertEquals(0.0, estimator.cdf(0.0, distribution));
        assertEquals(0.0, estimator.cdf(0.5 * alpha, distribution));
        assertEquals(1.0, estimator.cdf(2.0 * alpha, distribution));
        assertEquals(1.0, estimator.cdf(Double.POSITIVE_INFINITY, distribution));
    }

    /**
     * The approximation used for huge shapes agrees with the incomplete gamma function where both are accurate.
     */
    @Test
    void largeShapeCdf_whenIncompleteGammaIsAccurate_agreesWithIt() throws MaxIterationsExceededException {
        final var alpha = 1e7;
        final var deviation = Math.sqrt(alpha);

        for (final var z : new double[]{-3.0, -1.0, 0.0, 0.5, 2.0, 4.0}) {
            final var x = (alpha + z * deviation) / BETA;
            assertEquals(GammaDist.cdf(x, alpha, BETA), GammaEstimator.largeShapeCdf(x, alpha, BETA), 1e-6);
        }
        assertFalse(GammaEstimator.isLargeShape(alpha));
        assertTrue(GammaEstimator.isLargeShape(1e8));
    }
}
