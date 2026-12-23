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
}
