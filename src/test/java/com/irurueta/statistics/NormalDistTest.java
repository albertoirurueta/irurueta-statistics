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

import java.io.IOException;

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
     * Smallest standard deviation used to propagate distributions.
     */
    private static final double MIN_STANDARD_DEVIATION = 1e-6;

    /**
     * Largest standard deviation used to propagate distributions.
     */
    private static final double MAX_STANDARD_DEVIATION = 1e-3;

    /**
     * Minimum ratio between the absolute derivative at the mean and the standard deviation for the first-order
     * approximation to be compared with random samples.
     */
    private static final double MIN_DERIVATIVE_FACTOR = 10.0;

    /**
     * Mean of the distribution used in copy, serialization and interface tests.
     */
    private static final double MEAN = 2.5;

    /**
     * Standard deviation of the distribution used in copy, serialization and interface tests.
     */
    private static final double STANDARD_DEVIATION = 1.5;

    /**
     * Mean of the distribution overwritten in copy tests.
     */
    private static final double OTHER_MEAN = -7.0;

    /**
     * Standard deviation of the distribution overwritten in copy tests.
     */
    private static final double OTHER_STANDARD_DEVIATION = 4.0;

    /**
     * Point where the distribution is evaluated through its interface.
     */
    private static final double EVALUATION_POINT = 3.25;

    /**
     * Probability where the inverse c.d.f. is evaluated through the interface.
     */
    private static final double PROBABILITY = 0.3;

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
        final var standardDeviation = randomizer.nextDouble(MIN_STANDARD_DEVIATION, MAX_STANDARD_DEVIATION);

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
        final var standardDeviation = randomizer.nextDouble(MIN_STANDARD_DEVIATION, MAX_STANDARD_DEVIATION);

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
        final var standardDeviation = randomizer.nextDouble(MIN_STANDARD_DEVIATION, MAX_STANDARD_DEVIATION);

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
        final var standardDeviation = randomizer.nextDouble(MIN_STANDARD_DEVIATION, MAX_STANDARD_DEVIATION);
        final var evaluator = new SinusoidalEvaluator();
        final var mean = nextMeanAwayFromExtrema(randomizer, evaluator, standardDeviation);

        final var dist = new NormalDist(mean, standardDeviation);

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
        final var standardDeviation = randomizer.nextDouble(MIN_STANDARD_DEVIATION, MAX_STANDARD_DEVIATION);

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
        final var standardDeviation = randomizer.nextDouble(MIN_STANDARD_DEVIATION, MAX_STANDARD_DEVIATION);
        final var evaluator = new SinusoidalEvaluator();
        final var mean = nextMeanAwayFromExtrema(randomizer, evaluator, standardDeviation);

        final var dist = new NormalDist(mean, standardDeviation);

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
        final var standardDeviation = randomizer.nextDouble(MIN_STANDARD_DEVIATION, MAX_STANDARD_DEVIATION);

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
        final var standardDeviation = randomizer.nextDouble(MIN_STANDARD_DEVIATION, MAX_STANDARD_DEVIATION);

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
        final var standardDeviation = randomizer.nextDouble(MIN_STANDARD_DEVIATION, MAX_STANDARD_DEVIATION);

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
        final var standardDeviation = randomizer.nextDouble(MIN_STANDARD_DEVIATION, MAX_STANDARD_DEVIATION);
        final var evaluator = new PolynomialEvaluator();
        final var mean = nextMeanAwayFromExtrema(randomizer, evaluator, standardDeviation);

        final var dist = new NormalDist(mean, standardDeviation);

        final var result = NormalDist.propagate(evaluator, dist);

        // check correctness
        assertPropagation(evaluator, mean, standardDeviation, result);

        // generate a large number of Gaussian random samples and propagate them
        // through the function
        assertGaussianSamplesPropagation(evaluator, mean, standardDeviation, result);
    }

    /**
     * Checks that propagation matches random samples for the means and standard deviations at the ends of the ranges,
     * where the sample variance is hardest to estimate.
     */
    @Test
    void propagate_whenExtremeMeanAndStandardDeviation_matchesRandomSamples() {
        final var evaluator = new PolynomialEvaluator();

        for (final var mean : new double[]{MIN_RANDOM_VALUE, MAX_RANDOM_VALUE}) {
            for (final var standardDeviation : new double[]{MIN_STANDARD_DEVIATION, MAX_STANDARD_DEVIATION}) {
                final var result = NormalDist.propagate(evaluator, mean, standardDeviation);

                assertPropagation(evaluator, mean, standardDeviation, result);
                assertGaussianSamplesPropagation(evaluator, mean, standardDeviation, result);
            }
        }
    }

    /**
     * Checks that the copy constructor creates an independent instance with the same state.
     */
    @Test
    void constructor_whenOtherInstance_copiesState() {
        final var dist = new NormalDist(MEAN, STANDARD_DEVIATION);

        final var result = new NormalDist(dist);
        dist.setMean(OTHER_MEAN);
        dist.setStandardDeviation(OTHER_STANDARD_DEVIATION);

        assertState(MEAN, STANDARD_DEVIATION, result);
    }

    /**
     * Checks that the copy constructor rejects a null instance.
     */
    @Test
    void constructor_whenOtherInstanceIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new NormalDist(null));
    }

    /**
     * Checks that copy returns an independent instance of the same class with the same state.
     */
    @Test
    void copy_whenCalled_returnsIndependentInstanceWithSameState() {
        final var dist = new NormalDist(MEAN, STANDARD_DEVIATION);

        final var result = dist.copy();

        assertNotSame(dist, result);
        assertSame(NormalDist.class, result.getClass());
        assertState(MEAN, STANDARD_DEVIATION, result);

        result.setMean(OTHER_MEAN);
        result.setStandardDeviation(OTHER_STANDARD_DEVIATION);
        assertState(MEAN, STANDARD_DEVIATION, dist);
    }

    /**
     * Checks that copyFrom replaces the state with the one of the source, which remains independent.
     */
    @Test
    void copyFrom_whenSameClass_copiesState() {
        final var dist = new NormalDist(MEAN, STANDARD_DEVIATION);
        final var other = new NormalDist(OTHER_MEAN, OTHER_STANDARD_DEVIATION);

        other.copyFrom(dist);

        assertState(MEAN, STANDARD_DEVIATION, other);

        dist.setMean(OTHER_MEAN);
        assertState(MEAN, STANDARD_DEVIATION, other);
    }

    /**
     * Checks that copying an instance into itself keeps its state.
     */
    @Test
    void copyFrom_whenSameInstance_keepsState() {
        final var dist = new NormalDist(MEAN, STANDARD_DEVIATION);

        dist.copyFrom(dist);

        assertState(MEAN, STANDARD_DEVIATION, dist);
    }

    /**
     * Checks that copyFrom rejects a null source and leaves the instance unmodified.
     */
    @Test
    void copyFrom_whenNull_throwsNullPointerException() {
        final var dist = new NormalDist(MEAN, STANDARD_DEVIATION);

        assertThrows(NullPointerException.class, () -> dist.copyFrom(null));
        assertState(MEAN, STANDARD_DEVIATION, dist);
    }

    /**
     * Checks that copyFrom rejects a source of a different class and leaves the instance unmodified.
     */
    @Test
    void copyFrom_whenDifferentClass_throwsIllegalArgumentException() {
        final var dist = new NormalDist(MEAN, STANDARD_DEVIATION);
        final var other = new OtherNormalDist(OTHER_MEAN, OTHER_STANDARD_DEVIATION);

        assertThrows(IllegalArgumentException.class, () -> dist.copyFrom(other));
        assertState(MEAN, STANDARD_DEVIATION, dist);

        assertThrows(IllegalArgumentException.class, () -> other.copyFrom(dist));
        assertState(OTHER_MEAN, OTHER_STANDARD_DEVIATION, other);
    }

    /**
     * Checks that copyTo stores the state of the instance into the result.
     */
    @Test
    void copyTo_whenSameClass_copiesState() {
        final var dist = new NormalDist(MEAN, STANDARD_DEVIATION);
        final var other = new NormalDist(OTHER_MEAN, OTHER_STANDARD_DEVIATION);

        dist.copyTo(other);

        assertState(MEAN, STANDARD_DEVIATION, other);
        assertState(MEAN, STANDARD_DEVIATION, dist);
    }

    /**
     * Checks that copyTo rejects a null result.
     */
    @Test
    void copyTo_whenNull_throwsNullPointerException() {
        final var dist = new NormalDist(MEAN, STANDARD_DEVIATION);

        assertThrows(NullPointerException.class, () -> dist.copyTo(null));
    }

    /**
     * Checks that copyTo rejects a result of a different class and leaves it unmodified.
     */
    @Test
    void copyTo_whenDifferentClass_throwsIllegalArgumentException() {
        final var dist = new NormalDist(MEAN, STANDARD_DEVIATION);
        final var result = new OtherNormalDist(OTHER_MEAN, OTHER_STANDARD_DEVIATION);

        assertThrows(IllegalArgumentException.class, () -> dist.copyTo(result));
        assertState(OTHER_MEAN, OTHER_STANDARD_DEVIATION, result);
    }

    /**
     * Checks that a serialized and deserialized distribution keeps its state.
     */
    @Test
    void serialization_whenRoundTrip_keepsState() throws IOException, ClassNotFoundException {
        final var dist = new NormalDist(MEAN, STANDARD_DEVIATION);

        final var bytes = SerializationHelper.serialize(dist);
        final var result = SerializationHelper.<NormalDist>deserialize(bytes);

        assertNotSame(dist, result);
        assertState(MEAN, STANDARD_DEVIATION, result);
    }

    /**
     * Checks that using the distribution through its interface gives the same values as the static methods.
     */
    @Test
    void cdf_whenUsedThroughContinuousDistribution_matchesStaticMethods() throws MaxIterationsExceededException {
        final ContinuousDistribution dist = new NormalDist(MEAN, STANDARD_DEVIATION);

        assertEquals(NormalDist.p(EVALUATION_POINT, MEAN, STANDARD_DEVIATION), dist.p(EVALUATION_POINT), 0.0);
        assertEquals(NormalDist.cdf(EVALUATION_POINT, MEAN, STANDARD_DEVIATION), dist.cdf(EVALUATION_POINT), 0.0);
        assertEquals(NormalDist.invcdf(PROBABILITY, MEAN, STANDARD_DEVIATION), dist.invcdf(PROBABILITY), 0.0);
        assertEquals(MEAN, dist.getMean(), 0.0);
        assertEquals(STANDARD_DEVIATION * STANDARD_DEVIATION, dist.getVariance(), 0.0);
    }

    /**
     * Checks that infinities and NaN follow the conventions of the interface.
     */
    @Test
    void cdf_whenNonFinitePointThroughContinuousDistribution_followsConventions() throws MaxIterationsExceededException {
        final ContinuousDistribution dist = new NormalDist(MEAN, STANDARD_DEVIATION);

        assertEquals(0.0, dist.cdf(Double.NEGATIVE_INFINITY), 0.0);
        assertEquals(1.0, dist.cdf(Double.POSITIVE_INFINITY), 0.0);
        assertEquals(0.0, dist.p(Double.NEGATIVE_INFINITY), 0.0);
        assertEquals(0.0, dist.p(Double.POSITIVE_INFINITY), 0.0);
        assertTrue(Double.isNaN(dist.cdf(Double.NaN)));
        assertTrue(Double.isNaN(dist.p(Double.NaN)));
    }

    private static void assertPropagation(
            final NormalDist.DerivativeEvaluator evaluator, final double mean, final double standardDeviation,
            final NormalDist result) {
        assertEquals(evaluator.evaluate(mean), result.getMean(), ABSOLUTE_ERROR);
        assertEquals(Math.abs(evaluator.evaluateDerivative(mean) * standardDeviation), result.getStandardDeviation(),
                ABSOLUTE_ERROR);
    }

    /**
     * Propagates random Gaussian samples through a function and checks that their mean and standard deviation match
     * the propagated distribution within {@code RELATIVE_ERROR}.
     *
     * @param evaluator         function the samples are propagated through.
     * @param mean              mean of the sampled distribution.
     * @param standardDeviation standard deviation of the sampled distribution.
     * @param result            propagated distribution to be checked.
     */
    private static void assertGaussianSamplesPropagation(
            final NormalDist.DerivativeEvaluator evaluator, final double mean, final double standardDeviation,
            final NormalDist result) {
        final var gaussRandomizer = new GaussianRandomizer(mean, standardDeviation);
        // Welford's algorithm: computing the variance as E[y^2] - E[y]^2 cancels almost all significant digits when
        // the mean is large compared with the standard deviation
        var resultMean = 0.0;
        var sqrDeviationSum = 0.0;
        for (var i = 1; i <= N_SAMPLES; i++) {
            final var y = evaluator.evaluate(gaussRandomizer.nextDouble());

            final var deviation = y - resultMean;
            resultMean += deviation / i;
            sqrDeviationSum += deviation * (y - resultMean);
        }

        final var resultStandardDeviation = Math.sqrt(sqrDeviationSum / N_SAMPLES);

        assertEquals(resultMean, result.getMean(), RELATIVE_ERROR * Math.abs(resultMean));
        assertEquals(resultStandardDeviation, result.getStandardDeviation(),
                RELATIVE_ERROR * resultStandardDeviation);
    }

    /**
     * Draws a random mean where the first-order approximation of the propagation can be compared with random samples.
     * That approximation is not accurate next to an extremum of the function, where the derivative is close to zero
     * compared with the standard deviation and higher order terms dominate, so such means are drawn again.
     *
     * @param randomizer        randomizer used to draw means.
     * @param evaluator         function the distribution is propagated through.
     * @param standardDeviation standard deviation of the distribution being propagated.
     * @return a mean between {@code MIN_RANDOM_VALUE} and {@code MAX_RANDOM_VALUE} away from the extrema.
     */
    private static double nextMeanAwayFromExtrema(
            final UniformRandomizer randomizer, final NormalDist.DerivativeEvaluator evaluator,
            final double standardDeviation) {
        var mean = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
        while (Math.abs(evaluator.evaluateDerivative(mean)) < MIN_DERIVATIVE_FACTOR * standardDeviation) {
            mean = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
        }
        return mean;
    }

    /**
     * Checks the state of a distribution.
     *
     * @param mean              expected mean.
     * @param standardDeviation expected standard deviation.
     * @param dist              distribution to be checked.
     */
    private static void assertState(final double mean, final double standardDeviation, final NormalDist dist) {
        assertEquals(mean, dist.getMean(), 0.0);
        assertEquals(standardDeviation, dist.getStandardDeviation(), 0.0);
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

    /**
     * Subclass used to check that copies between different concrete classes are rejected.
     */
    private static final class OtherNormalDist extends NormalDist {
        /**
         * Version of the serialized form of this class.
         */
        private static final long serialVersionUID = 1L;

        /**
         * Constructor with mean and standard deviation.
         *
         * @param mean              mean of the distribution.
         * @param standardDeviation standard deviation of the distribution.
         */
        private OtherNormalDist(final double mean, final double standardDeviation) {
            super(mean, standardDeviation);
        }
    }
}
