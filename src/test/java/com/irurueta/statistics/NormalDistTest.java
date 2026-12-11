/*
 * Copyright (C) 2015 Alberto Irurueta Carro (alberto@irurueta.com)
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

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link NormalDist}.
 */
class NormalDistTest {

    private static final double MIN_RANDOM_VALUE = -100.0;
    private static final double MAX_RANDOM_VALUE = 100.0;

    private static final double ABSOLUTE_ERROR = 1e-6;
    private static final double LARGE_ABSOLUTE_ERROR = 1e-3;

    private static final int N_SAMPLES = 1000000;

    private static final double RELATIVE_ERROR = 0.12;

    private static final int TIMES = 10;

    /**
     * Checks that the empty constructor sets a standard normal distribution.
     */
    @Test
    void constructor_whenNoArguments_setsStandardNormalDistribution() {
        final var dist = new NormalDist();

        assertEquals(0.0, dist.getMean(), 0.0);
        assertEquals(1.0, dist.getStandardDeviation(), 0.0);
    }

    /**
     * Checks that the constructor with mean and standard deviation stores both values.
     */
    @Test
    void constructor_whenMeanAndStandardDeviation_setsValues() {
        final var randomizer = new UniformRandomizer();
        final var mean = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
        final var std = randomizer.nextDouble(0.0, MAX_RANDOM_VALUE);

        final var dist = new NormalDist(mean, std);

        // check correctness
        assertEquals(mean, dist.getMean(), 0.0);
        assertEquals(std, dist.getStandardDeviation(), 0.0);
    }

    /**
     * Checks that the constructor rejects a zero standard deviation.
     */
    @Test
    void constructor_whenZeroStandardDeviation_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();
        final var mean = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);

        assertThrows(IllegalArgumentException.class, () -> new NormalDist(mean, 0.0));
    }

    /**
     * Checks that the default mean is zero.
     */
    @Test
    void getMean_whenDefaultConstructed_returnsZero() {
        final var dist = new NormalDist();

        assertEquals(0.0, dist.getMean(), 0.0);
    }

    /**
     * Checks that a new mean value can be set.
     */
    @Test
    void setMean_whenNewValue_updatesMean() {
        final var randomizer = new UniformRandomizer();
        final var mean = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);

        final var dist = new NormalDist();

        // set new value
        dist.setMean(mean);

        // check correctness
        assertEquals(mean, dist.getMean(), 0.0);
    }

    /**
     * Checks that the default standard deviation is one.
     */
    @Test
    void getStandardDeviation_whenDefaultConstructed_returnsOne() {
        final var dist = new NormalDist();

        assertEquals(1.0, dist.getStandardDeviation(), 0.0);
    }

    /**
     * Checks that a new standard deviation can be set.
     */
    @Test
    void setStandardDeviation_whenValidValue_updatesStandardDeviation() {
        final var randomizer = new UniformRandomizer();
        final var std = randomizer.nextDouble(0.0, MAX_RANDOM_VALUE);

        final var dist = new NormalDist();

        // set new value
        dist.setStandardDeviation(std);

        // check correctness
        assertEquals(std, dist.getStandardDeviation(), 0.0);
    }

    /**
     * Checks that a zero standard deviation is rejected.
     */
    @Test
    void setStandardDeviation_whenZero_throwsIllegalArgumentException() {
        final var dist = new NormalDist();

        assertThrows(IllegalArgumentException.class, () -> dist.setStandardDeviation(0.0));
    }

    /**
     * Checks that the default variance is one.
     */
    @Test
    void getVariance_whenDefaultConstructed_returnsOne() {
        final var dist = new NormalDist();

        assertEquals(1.0, dist.getVariance(), ABSOLUTE_ERROR);
    }

    /**
     * Checks that a new variance can be set and is consistent with the standard deviation.
     */
    @Test
    void setVariance_whenValidValue_updatesVarianceAndStandardDeviation() {
        final var randomizer = new UniformRandomizer();
        final var v = randomizer.nextDouble(0.0, MAX_RANDOM_VALUE);

        final var dist = new NormalDist();

        // set new value
        dist.setVariance(v);

        // check correctness
        assertEquals(v, dist.getVariance(), ABSOLUTE_ERROR);
        assertEquals(Math.sqrt(v), dist.getStandardDeviation(), ABSOLUTE_ERROR);
    }

    /**
     * Checks that a zero variance is rejected.
     */
    @Test
    void setVariance_whenZero_throwsIllegalArgumentException() {
        final var dist = new NormalDist();

        assertThrows(IllegalArgumentException.class, () -> dist.setVariance(0.0));
    }

    /**
     * Checks that the instance and static p.d.f. return the same value.
     */
    @Test
    void p_whenInstanceAndStatic_returnSameValue() {
        final var randomizer = new UniformRandomizer();
        final var mean = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
        final var std = randomizer.nextDouble(0.0, MAX_RANDOM_VALUE);

        final var x = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);

        final var dist = new NormalDist(mean, std);

        assertEquals(NormalDist.p(x, mean, std), dist.p(x), 0.0);
    }

    /**
     * Checks that the p.d.f. at the mean is the peak value of the distribution.
     */
    @Test
    void p_whenEvaluatedAtMean_returnsPeakValue() {
        final var randomizer = new UniformRandomizer();
        final var mean = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
        final var std = randomizer.nextDouble(0.0, MAX_RANDOM_VALUE);

        final var dist = new NormalDist(mean, std);

        assertEquals(0.398942280401432678 / std, dist.p(mean), ABSOLUTE_ERROR);
        assertEquals(0.398942280401432678 / std, NormalDist.p(mean, mean, std), ABSOLUTE_ERROR);
    }

    /**
     * Checks that the static p.d.f. rejects a zero standard deviation.
     */
    @Test
    void p_whenZeroStandardDeviation_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();
        final var mean = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
        final var x = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);

        assertThrows(IllegalArgumentException.class, () -> NormalDist.p(x, mean, 0.0));
    }

    /**
     * Checks that the instance and static c.d.f. return the same value.
     */
    @Test
    void cdf_whenInstanceAndStatic_returnSameValue() {
        final var randomizer = new UniformRandomizer();
        final var mean = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
        final var std = randomizer.nextDouble(0.0, MAX_RANDOM_VALUE);

        final var x = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);

        final var dist = new NormalDist(mean, std);

        assertEquals(NormalDist.cdf(x, mean, std), dist.cdf(x), 0.0);
    }

    /**
     * Checks the instance c.d.f. at well known multiples of the standard deviation.
     */
    @Test
    void cdf_whenInstanceAtKnownPoints_returnsExpectedValues() {
        final var randomizer = new UniformRandomizer();
        final var mean = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
        final var std = randomizer.nextDouble(0.0, MAX_RANDOM_VALUE);

        final var dist = new NormalDist(mean, std);

        assertEquals(0.00135, dist.cdf(mean - 3.0 * std), LARGE_ABSOLUTE_ERROR);
        assertEquals(0.02275, dist.cdf(mean - 2.0 * std), LARGE_ABSOLUTE_ERROR);
        assertEquals(0.15866, dist.cdf(mean - std), LARGE_ABSOLUTE_ERROR);
        assertEquals(0.5, dist.cdf(mean), LARGE_ABSOLUTE_ERROR);
        assertEquals(0.84134, dist.cdf(mean + std), LARGE_ABSOLUTE_ERROR);
        assertEquals(0.97725, dist.cdf(mean + 2.0 * std), LARGE_ABSOLUTE_ERROR);
        assertEquals(0.99865, dist.cdf(mean + 3.0 * std), LARGE_ABSOLUTE_ERROR);
    }

    /**
     * Checks the static c.d.f. at well known multiples of the standard deviation.
     */
    @Test
    void cdf_whenStaticAtKnownPoints_returnsExpectedValues() {
        final var randomizer = new UniformRandomizer();
        final var mean = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
        final var std = randomizer.nextDouble(0.0, MAX_RANDOM_VALUE);

        assertEquals(0.00135, NormalDist.cdf(mean - 3.0 * std, mean, std), LARGE_ABSOLUTE_ERROR);
        assertEquals(0.02275, NormalDist.cdf(mean - 2.0 * std, mean, std), LARGE_ABSOLUTE_ERROR);
        assertEquals(0.15866, NormalDist.cdf(mean - std, mean, std), LARGE_ABSOLUTE_ERROR);
        assertEquals(0.5, NormalDist.cdf(mean, mean, std), LARGE_ABSOLUTE_ERROR);
        assertEquals(0.84134, NormalDist.cdf(mean + std, mean, std), LARGE_ABSOLUTE_ERROR);
        assertEquals(0.97725, NormalDist.cdf(mean + 2.0 * std, mean, std), LARGE_ABSOLUTE_ERROR);
        assertEquals(0.99865, NormalDist.cdf(mean + 3.0 * std, mean, std), LARGE_ABSOLUTE_ERROR);
    }

    /**
     * Checks that the static c.d.f. rejects a zero standard deviation.
     */
    @Test
    void cdf_whenZeroStandardDeviation_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();
        final var mean = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
        final var x = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);

        assertThrows(IllegalArgumentException.class, () -> NormalDist.cdf(x, mean, 0.0));
    }

    /**
     * Checks that the inverse c.d.f. is the inverse of the c.d.f., both for instance and static methods.
     */
    @Test
    void invcdf_whenValidProbability_isInverseOfCdf() {
        var numValid = 0;
        for (var t = 0; t < TIMES; t++) {
            final var randomizer = new UniformRandomizer();
            final var mean = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
            final var std = randomizer.nextDouble(0.0, MAX_RANDOM_VALUE);

            final var x = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
            //value between 0.0 and 1.0
            final var min = Double.MIN_VALUE;
            final var max = 1.0 - ABSOLUTE_ERROR;
            final var p = Math.clamp(randomizer.nextDouble(), min, max);

            final var dist = new NormalDist(mean, std);

            if (Math.abs(dist.invcdf(dist.cdf(x)) - x) > ABSOLUTE_ERROR) {
                continue;
            }
            if (Math.abs(dist.cdf(dist.invcdf(p)) - p) > ABSOLUTE_ERROR) {
                continue;
            }
            assertEquals(dist.invcdf(dist.cdf(x)), x, ABSOLUTE_ERROR);
            assertEquals(dist.cdf(dist.invcdf(p)), p, ABSOLUTE_ERROR);

            assertEquals(x, NormalDist.invcdf(NormalDist.cdf(x, mean, std), mean, std), ABSOLUTE_ERROR);
            assertEquals(p, NormalDist.cdf(NormalDist.invcdf(p, mean, std), mean, std), ABSOLUTE_ERROR);

            numValid++;
            break;
        }

        assertTrue(numValid > 0);
    }

    /**
     * Checks that the inverse c.d.f. rejects invalid standard deviations and probabilities.
     */
    @Test
    void invcdf_whenInvalidArguments_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();
        final var mean = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
        final var std = randomizer.nextDouble(0.0, MAX_RANDOM_VALUE);

        final var min = Double.MIN_VALUE;
        final var max = 1.0 - ABSOLUTE_ERROR;
        final var p = Math.clamp(randomizer.nextDouble(), min, max);

        final var dist = new NormalDist(mean, std);

        assertThrows(IllegalArgumentException.class, () -> NormalDist.invcdf(p, mean, 0.0));
        assertThrows(IllegalArgumentException.class, () -> NormalDist.invcdf(0.0, mean, std));
        assertThrows(IllegalArgumentException.class, () -> NormalDist.invcdf(1.0, mean, std));
        assertThrows(IllegalArgumentException.class, () -> dist.invcdf(0.0));
        assertThrows(IllegalArgumentException.class, () -> dist.invcdf(1.0));
    }

    /**
     * Checks that the instance and static Mahalanobis distances return the same value.
     */
    @Test
    void mahalanobisDistance_whenInstanceAndStatic_returnSameValue() {
        final var randomizer = new UniformRandomizer();
        final var mean = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
        final var std = randomizer.nextDouble(0.0, MAX_RANDOM_VALUE);

        final var x = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);

        final var dist = new NormalDist(mean, std);

        assertEquals(dist.mahalanobisDistance(x), NormalDist.mahalanobisDistance(x, mean, std), 0.0);
    }

    /**
     * Checks that the Mahalanobis distance equals the absolute normalized deviation.
     */
    @Test
    void mahalanobisDistance_whenValidArguments_returnsNormalizedDeviation() {
        final var randomizer = new UniformRandomizer();
        final var mean = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
        final var std = randomizer.nextDouble(0.0, MAX_RANDOM_VALUE);

        final var x = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);

        final var dist = new NormalDist(mean, std);

        final var tmp = Math.abs(x - mean) / std;
        assertEquals(tmp, dist.mahalanobisDistance(x), ABSOLUTE_ERROR);
        assertEquals(tmp, NormalDist.mahalanobisDistance(x, mean, std), ABSOLUTE_ERROR);
    }

    /**
     * Checks that the static Mahalanobis distance rejects a zero standard deviation.
     */
    @Test
    void mahalanobisDistance_whenZeroStandardDeviation_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();
        final var mean = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
        final var x = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);

        assertThrows(IllegalArgumentException.class, () -> NormalDist.mahalanobisDistance(x, mean, 0.0));
    }

    /**
     * Checks static propagation of a mean and standard deviation through a sinusoidal function into a result parameter.
     */
    @Test
    void propagate_whenSinusoidalAndMeanStdWithResult_returnsPropagatedDistribution() {
        final var randomizer = new UniformRandomizer();
        final var mean = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
        final var standardDeviation = randomizer.nextDouble(1e-6, 1e-3);

        final var dist = new NormalDist(mean, standardDeviation);
        final var evaluator = new SinusoidalEvaluator();

        final var result = new NormalDist();
        NormalDist.propagate(evaluator, mean, standardDeviation, result);

        // check correctness
        assertPropagation(evaluator, mean, standardDeviation, result);
    }

    /**
     * Checks static propagation of a mean and standard deviation through a sinusoidal function.
     */
    @Test
    void propagate_whenSinusoidalAndMeanStd_returnsPropagatedDistribution() {
        final var randomizer = new UniformRandomizer();
        final var mean = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
        final var standardDeviation = randomizer.nextDouble(1e-6, 1e-3);

        final var dist = new NormalDist(mean, standardDeviation);
        final var evaluator = new SinusoidalEvaluator();

        final var result = NormalDist.propagate(evaluator, mean, standardDeviation);

        // check correctness
        assertPropagation(evaluator, mean, standardDeviation, result);
    }

    /**
     * Checks static propagation of a distribution through a sinusoidal function into a result parameter.
     */
    @Test
    void propagate_whenSinusoidalAndDistributionWithResult_returnsPropagatedDistribution() {
        final var randomizer = new UniformRandomizer();
        final var mean = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
        final var standardDeviation = randomizer.nextDouble(1e-6, 1e-3);

        final var dist = new NormalDist(mean, standardDeviation);
        final var evaluator = new SinusoidalEvaluator();

        final var result = new NormalDist();
        NormalDist.propagate(evaluator, dist, result);

        // check correctness
        assertPropagation(evaluator, mean, standardDeviation, result);
    }

    /**
     * Checks static propagation of a distribution through a sinusoidal function, and compares it with random samples.
     */
    @Test
    void propagate_whenSinusoidalAndDistribution_returnsPropagatedDistribution() {
        final var randomizer = new UniformRandomizer();
        final var mean = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
        final var standardDeviation = randomizer.nextDouble(1e-6, 1e-3);

        final var dist = new NormalDist(mean, standardDeviation);
        final var evaluator = new SinusoidalEvaluator();

        final var result = NormalDist.propagate(evaluator, dist);

        // check correctness
        assertPropagation(evaluator, mean, standardDeviation, result);

        // generate a large number of Gaussian random samples and propagate them
        // through the function
        assertGaussianSamplesPropagation(evaluator, mean, standardDeviation, result);
    }

    /**
     * Checks propagation of this distribution through a sinusoidal function into a result parameter.
     */
    @Test
    void propagateThisDistribution_whenSinusoidalAndResultParameter_returnsPropagatedDistribution() {
        final var randomizer = new UniformRandomizer();
        final var mean = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
        final var standardDeviation = randomizer.nextDouble(1e-6, 1e-3);

        final var dist = new NormalDist(mean, standardDeviation);
        final var evaluator = new SinusoidalEvaluator();

        final var result = new NormalDist();
        dist.propagateThisDistribution(evaluator, result);

        // check correctness
        assertPropagation(evaluator, mean, standardDeviation, result);
    }

    /**
     * Checks propagation of this distribution through a sinusoidal function, and compares it with random samples.
     */
    @Test
    void propagateThisDistribution_whenSinusoidal_returnsPropagatedDistribution() {
        final var randomizer = new UniformRandomizer();
        final var mean = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
        final var standardDeviation = randomizer.nextDouble(1e-6, 1e-3);

        final var dist = new NormalDist(mean, standardDeviation);
        final var evaluator = new SinusoidalEvaluator();

        final var result = dist.propagateThisDistribution(evaluator);

        // check correctness
        assertPropagation(evaluator, mean, standardDeviation, result);

        // generate a large number of Gaussian random samples and propagate them
        // through the function
        assertGaussianSamplesPropagation(evaluator, mean, standardDeviation, result);
    }

    /**
     * Checks static propagation of a mean and standard deviation through a polynomial function into a result parameter.
     */
    @Test
    void propagate_whenPolynomialAndMeanStdWithResult_returnsPropagatedDistribution() {
        final var randomizer = new UniformRandomizer();
        final var mean = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
        final var standardDeviation = randomizer.nextDouble(1e-6, 1e-3);

        final var dist = new NormalDist(mean, standardDeviation);
        final var evaluator = new PolynomialEvaluator();

        final var result = new NormalDist();
        NormalDist.propagate(evaluator, mean, standardDeviation, result);

        // check correctness
        assertPropagation(evaluator, mean, standardDeviation, result);
    }

    /**
     * Checks static propagation of a mean and standard deviation through a polynomial function.
     */
    @Test
    void propagate_whenPolynomialAndMeanStd_returnsPropagatedDistribution() {
        final var randomizer = new UniformRandomizer();
        final var mean = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
        final var standardDeviation = randomizer.nextDouble(1e-6, 1e-3);

        final var dist = new NormalDist(mean, standardDeviation);
        final var evaluator = new PolynomialEvaluator();

        final var result = NormalDist.propagate(evaluator, mean, standardDeviation);

        // check correctness
        assertPropagation(evaluator, mean, standardDeviation, result);
    }

    /**
     * Checks static propagation of a distribution through a polynomial function into a result parameter.
     */
    @Test
    void propagate_whenPolynomialAndDistributionWithResult_returnsPropagatedDistribution() {
        final var randomizer = new UniformRandomizer();
        final var mean = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
        final var standardDeviation = randomizer.nextDouble(1e-6, 1e-3);

        final var dist = new NormalDist(mean, standardDeviation);
        final var evaluator = new PolynomialEvaluator();

        final var result = new NormalDist();
        NormalDist.propagate(evaluator, dist, result);

        // check correctness
        assertPropagation(evaluator, mean, standardDeviation, result);
    }

    /**
     * Checks static propagation of a distribution through a polynomial function, and compares it with random samples.
     */
    @Test
    void propagate_whenPolynomialAndDistribution_returnsPropagatedDistribution() {
        final var randomizer = new UniformRandomizer();
        final var mean = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
        final var standardDeviation = randomizer.nextDouble(1e-6, 1e-3);

        final var dist = new NormalDist(mean, standardDeviation);
        final var evaluator = new PolynomialEvaluator();

        final var result = NormalDist.propagate(evaluator, dist);

        // check correctness
        assertPropagation(evaluator, mean, standardDeviation, result);

        // generate a large number of Gaussian random samples and propagate them
        // through the function
        assertGaussianSamplesPropagation(evaluator, mean, standardDeviation, result);
    }

    private static void assertPropagation(
            final NormalDist.DerivativeEvaluator evaluator, final double mean, final double standardDeviation,
            final NormalDist result) {
        assertEquals(evaluator.evaluate(mean), result.getMean(), ABSOLUTE_ERROR);
        assertEquals(Math.abs(evaluator.evaluateDerivative(mean) * standardDeviation), result.getStandardDeviation(),
                ABSOLUTE_ERROR);
    }

    private static void assertGaussianSamplesPropagation(
            final NormalDist.DerivativeEvaluator evaluator, final double mean, final double standardDeviation,
            final NormalDist result) {
        final var gaussRandomizer = new GaussianRandomizer(mean, standardDeviation);
        double x;
        double y;
        var resultMean = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < N_SAMPLES; i++) {
            x = gaussRandomizer.nextDouble();
            y = evaluator.evaluate(x);

            resultMean += y / (double) N_SAMPLES;
            sqrSum += y * y / (double) N_SAMPLES;
        }

        final var resultStandardDeviation = Math.sqrt(sqrSum - resultMean * resultMean);

        assertEquals(resultMean, result.getMean(), RELATIVE_ERROR * Math.abs(resultMean));
        assertEquals(resultStandardDeviation, result.getStandardDeviation(),
                RELATIVE_ERROR * resultStandardDeviation);
    }

    private static class SinusoidalEvaluator implements NormalDist.DerivativeEvaluator {
        @Override
        public double evaluate(final double x) {
            return Math.sin(x);
        }

        @Override
        public double evaluateDerivative(final double x) {
            return Math.cos(x);
        }
    }

    private static class PolynomialEvaluator implements NormalDist.DerivativeEvaluator {
        @Override
        public double evaluate(final double x) {
            return x * x;
        }

        @Override
        public double evaluateDerivative(final double x) {
            return 2.0 * x;
        }
    }
}
