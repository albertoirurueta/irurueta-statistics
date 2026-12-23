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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests {@link GeometricRandomizer}.
 */
class GeometricRandomizerTest {

    /**
     * Seed used by the random instances.
     */
    private static final long SEED = 1L;

    /**
     * Non default success probability.
     */
    private static final double SUCCESS_PROBABILITY = 0.3;

    /**
     * Small success probability.
     */
    private static final double SMALL_PROBABILITY = 0.01;

    /**
     * Large success probability.
     */
    private static final double LARGE_PROBABILITY = 0.99;

    /**
     * Success probability so small that values exceed the range of an integer.
     */
    private static final double TINY_PROBABILITY = 1e-300;

    /**
     * Number of values drawn by the tests.
     */
    private static final int LENGTH = 1000;

    /**
     * Without arguments, default parameters are used.
     */
    @Test
    void constructor_whenNoArguments_usesDefaultParameters() {
        final var randomizer = new GeometricRandomizer();

        assertEquals(GeometricRandomizer.DEFAULT_SUCCESS_PROBABILITY, randomizer.getSuccessProbability());
        assertTrue(randomizer.nextDouble() >= 0.0);
    }

    /**
     * Provided parameters are kept.
     */
    @Test
    void constructor_whenParametersProvided_usesThem() {
        final var randomizer = new GeometricRandomizer(SUCCESS_PROBABILITY);

        assertEquals(SUCCESS_PROBABILITY, randomizer.getSuccessProbability());
    }

    /**
     * A provided random is used with default parameters.
     */
    @Test
    void constructor_whenRandomProvided_usesItAndDefaultParameters() {
        final var random = new Random(SEED);
        final var randomizer = new GeometricRandomizer(random);

        assertEquals(random, randomizer.getInternalRandom());
        assertEquals(GeometricRandomizer.DEFAULT_SUCCESS_PROBABILITY, randomizer.getSuccessProbability());
    }

    /**
     * A provided random and parameters are used.
     */
    @Test
    void constructor_whenRandomAndParametersProvided_usesThem() {
        final var random = new Random(SEED);
        final var randomizer = new GeometricRandomizer(random, SUCCESS_PROBABILITY);

        assertEquals(random, randomizer.getInternalRandom());
        assertEquals(SUCCESS_PROBABILITY, randomizer.getSuccessProbability());
    }

    /**
     * A null random is rejected.
     */
    @Test
    void constructor_whenRandomIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new GeometricRandomizer((Random) null));
        assertThrows(NullPointerException.class, () -> new GeometricRandomizer(null, SUCCESS_PROBABILITY));
    }

    /**
     * Invalid success probabilities are rejected.
     *
     * @param successProbability invalid success probability.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, 1.0, -1.0, 2.0, Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenSuccessProbabilityIsInvalid_throwsIllegalArgumentException(
            final double successProbability) {
        assertThrows(IllegalArgumentException.class, () -> new GeometricRandomizer(successProbability));
        assertThrows(IllegalArgumentException.class,
                () -> new GeometricRandomizer(new Random(SEED), successProbability));
    }

    /**
     * A valid success probability is set.
     */
    @Test
    void setSuccessProbability_whenValid_setsValue() {
        final var randomizer = new GeometricRandomizer(new Random(SEED));

        randomizer.setSuccessProbability(SUCCESS_PROBABILITY);

        assertEquals(SUCCESS_PROBABILITY, randomizer.getSuccessProbability());
    }

    /**
     * An invalid success probability is rejected and the previous one is kept.
     */
    @Test
    void setSuccessProbability_whenInvalid_throwsIllegalArgumentException() {
        final var randomizer = new GeometricRandomizer(new Random(SEED));

        assertThrows(IllegalArgumentException.class, () -> randomizer.setSuccessProbability(1.0));
        assertEquals(GeometricRandomizer.DEFAULT_SUCCESS_PROBABILITY, randomizer.getSuccessProbability());
    }

    /**
     * The type is the geometric one.
     */
    @Test
    void getType_whenCalled_returnsGeometricType() {
        assertEquals(RandomizerType.GEOMETRIC_RANDOMIZER, new GeometricRandomizer().getType());
    }

    /**
     * The same seed gives the same sequence.
     */
    @Test
    void nextDouble_whenSameSeed_returnsSameSequence() {
        final var first = new GeometricRandomizer(new Random(SEED));
        final var second = new GeometricRandomizer(new Random(SEED));

        for (var i = 0; i < LENGTH; i++) {
            assertEquals(first.nextDouble(), second.nextDouble());
        }
    }

    /**
     * Every value is a non negative integer.
     */
    @Test
    void nextDouble_whenCalled_returnsValuesInsideSupport() {
        final var randomizer = new GeometricRandomizer(new Random(SEED), SMALL_PROBABILITY);

        for (var i = 0; i < LENGTH; i++) {
            final var value = randomizer.nextDouble();
            assertTrue(value >= 0.0 && value <= Integer.MAX_VALUE && value == Math.rint(value));
        }
    }

    /**
     * Values larger than the range of an integer are saturated.
     *
     * @param successProbability tiny success probability.
     */
    @ParameterizedTest
    @ValueSource(doubles = {TINY_PROBABILITY, Double.MIN_VALUE})
    void nextDouble_whenValueExceedsRange_returnsMaxInteger(final double successProbability) {
        final var randomizer = new GeometricRandomizer(new Random(SEED), successProbability);

        for (var i = 0; i < LENGTH; i++) {
            assertEquals(Integer.MAX_VALUE, randomizer.nextDouble());
        }
    }

    /**
     * Values follow the distribution with default parameters.
     *
     * @throws MaxIterationsExceededException if the cumulative distribution function cannot be computed.
     */
    @Test
    void nextDouble_whenDefaultParameters_followsDistribution() throws MaxIterationsExceededException {
        RandomizerTestHelper.assertFollows(new GeometricRandomizer(new Random(SEED)),
                new GeometricDist(GeometricRandomizer.DEFAULT_SUCCESS_PROBABILITY));
    }

    /**
     * Values follow the distribution with non default parameters.
     *
     * @param successProbability probability of success of each trial.
     * @throws MaxIterationsExceededException if the cumulative distribution function cannot be computed.
     */
    @ParameterizedTest
    @ValueSource(doubles = {SMALL_PROBABILITY, LARGE_PROBABILITY})
    void nextDouble_whenCustomParameters_followsDistribution(final double successProbability)
            throws MaxIterationsExceededException {
        RandomizerTestHelper.assertFollows(new GeometricRandomizer(new Random(SEED), successProbability),
                new GeometricDist(successProbability));
    }

    /**
     * The constructor with a distribution copies its parameters.
     */
    @Test
    void constructor_whenDistribution_setsParameters() {
        final var randomizer = new GeometricRandomizer(new GeometricDist(SUCCESS_PROBABILITY));

        assertEquals(SUCCESS_PROBABILITY, randomizer.getSuccessProbability());
    }

    /**
     * The constructor with a random and a distribution keeps both.
     */
    @Test
    void constructor_whenRandomAndDistribution_keepsRandomAndParameters() {
        final var random = new Random(SEED);
        final var randomizer = new GeometricRandomizer(random, new GeometricDist(SUCCESS_PROBABILITY));

        assertSame(random, randomizer.getInternalRandom());
        assertEquals(SUCCESS_PROBABILITY, randomizer.getSuccessProbability());
    }

    /**
     * A null distribution is rejected by the constructors.
     */
    @Test
    void constructor_whenDistributionIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new GeometricRandomizer((GeometricDist) null));
        assertThrows(NullPointerException.class, () -> new GeometricRandomizer(new Random(SEED), (GeometricDist) null));
    }

    /**
     * A null random is rejected along with a valid distribution.
     */
    @Test
    void constructor_whenRandomIsNullAndDistributionIsValid_throwsNullPointerException() {
        final var distribution = new GeometricDist(SUCCESS_PROBABILITY);

        assertThrows(NullPointerException.class, () -> new GeometricRandomizer(null, distribution));
    }

    /**
     * Changing the distribution provided to the constructor does not change the randomizer, nor the reverse.
     */
    @Test
    void constructor_whenDistributionChanges_keepsParametersIndependent() {
        final var distribution = new GeometricDist(SUCCESS_PROBABILITY);
        final var randomizer = new GeometricRandomizer(distribution);

        distribution.setSuccessProbability(SMALL_PROBABILITY);
        assertEquals(SUCCESS_PROBABILITY, randomizer.getSuccessProbability());

        final var distribution2 = new GeometricDist(SUCCESS_PROBABILITY);
        final var randomizer2 = new GeometricRandomizer(distribution2);
        randomizer2.setSuccessProbability(SMALL_PROBABILITY);
        assertEquals(SUCCESS_PROBABILITY, distribution2.getSuccessProbability());
    }

    /**
     * Setting a distribution replaces the parameters, which the getter returns.
     */
    @Test
    void setDistribution_whenValid_setsParameters() {
        final var randomizer = new GeometricRandomizer();

        randomizer.setDistribution(new GeometricDist(SUCCESS_PROBABILITY));

        assertEquals(SUCCESS_PROBABILITY, randomizer.getSuccessProbability());
        final var result = randomizer.getDistribution();
        assertEquals(SUCCESS_PROBABILITY, result.getSuccessProbability());
    }

    /**
     * Changing the distribution provided to the setter does not change the randomizer, nor the reverse.
     */
    @Test
    void setDistribution_whenDistributionChanges_keepsParametersIndependent() {
        final var distribution = new GeometricDist(SUCCESS_PROBABILITY);
        final var randomizer = new GeometricRandomizer();
        randomizer.setDistribution(distribution);

        distribution.setSuccessProbability(SMALL_PROBABILITY);
        assertEquals(SUCCESS_PROBABILITY, randomizer.getSuccessProbability());

        final var distribution2 = new GeometricDist(SUCCESS_PROBABILITY);
        randomizer.setDistribution(distribution2);
        randomizer.setSuccessProbability(SMALL_PROBABILITY);
        assertEquals(SUCCESS_PROBABILITY, distribution2.getSuccessProbability());
    }

    /**
     * A null distribution is rejected by the setter, keeping the previous parameters.
     */
    @Test
    void setDistribution_whenNull_throwsNullPointerException() {
        final var randomizer = new GeometricRandomizer(new GeometricDist(SUCCESS_PROBABILITY));

        assertThrows(NullPointerException.class, () -> randomizer.setDistribution(null));
        assertEquals(SUCCESS_PROBABILITY, randomizer.getSuccessProbability());
    }

    /**
     * The getter returns a new independent instance on each call.
     */
    @Test
    void getDistribution_whenCalled_returnsIndependentCopy() {
        final var randomizer = new GeometricRandomizer(new GeometricDist(SUCCESS_PROBABILITY));

        final var first = randomizer.getDistribution();
        assertNotSame(first, randomizer.getDistribution());

        first.setSuccessProbability(SMALL_PROBABILITY);
        assertEquals(SUCCESS_PROBABILITY, randomizer.getSuccessProbability());

        final var second = randomizer.getDistribution();
        randomizer.setSuccessProbability(SMALL_PROBABILITY);
        assertEquals(SUCCESS_PROBABILITY, second.getSuccessProbability());
    }

    /**
     * Requests with a distribution generate the values of a randomizer configured with it.
     */
    @Test
    void nextDouble_whenDistributionProvided_returnsSameValuesAsConfiguredRandomizer() {
        final var distribution = new GeometricDist(SUCCESS_PROBABILITY);

        RandomizerTestHelper.assertSameValues(new GeometricRandomizer(new Random(SEED)), distribution,
                new GeometricRandomizer(new Random(SEED), SUCCESS_PROBABILITY), distribution.invcdf(0.5));
    }

    /**
     * Requesting values with a distribution leaves the stored parameters unchanged.
     */
    @Test
    void nextDouble_whenDistributionProvided_keepsStoredParameters() {
        final var randomizer = new GeometricRandomizer(new Random(SEED));
        final var distribution = new GeometricDist(SUCCESS_PROBABILITY);

        randomizer.nextDouble(distribution);

        assertEquals(GeometricRandomizer.DEFAULT_SUCCESS_PROBABILITY, randomizer.getSuccessProbability());
    }

    /**
     * Requesting values with a distribution leaves the stored parameters unchanged.
     */
    @Test
    void fill_whenDistributionProvided_keepsStoredParameters() {
        final var randomizer = new GeometricRandomizer(new Random(SEED));
        final var distribution = new GeometricDist(SUCCESS_PROBABILITY);

        randomizer.fill(new double[LENGTH], distribution);

        assertEquals(GeometricRandomizer.DEFAULT_SUCCESS_PROBABILITY, randomizer.getSuccessProbability());
    }

    /**
     * Every request rejects a null distribution.
     */
    @Test
    void nextDouble_whenDistributionIsNull_throwsNullPointerException() {
        RandomizerTestHelper.assertRejectsNullDistribution(new GeometricRandomizer(new Random(SEED)));
    }

    /**
     * Array requests with a distribution reject invalid lengths.
     */
    @Test
    void nextDoubles_whenLengthIsInvalid_throwsIllegalArgumentException() {
        RandomizerTestHelper.assertRejectsInvalidLength(new GeometricRandomizer(new Random(SEED)),
                new GeometricDist(SUCCESS_PROBABILITY));
    }
}
