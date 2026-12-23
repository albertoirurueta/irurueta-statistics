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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests {@link PoissonRandomizer}.
 */
class PoissonRandomizerTest {

    /**
     * Seed making generated sequences reproducible.
     */
    private static final long SEED = 1234L;

    /**
     * Number of values drawn when checking sequences and supports.
     */
    private static final int LENGTH = 1000;

    /**
     * Mean number of events used by tests.
     */
    private static final double LAMBDA = 5.0;

    /**
     * The default constructor uses the default parameters.
     */
    @Test
    void constructor_whenNoArguments_setsDefaultParameters() {
        final var randomizer = new PoissonRandomizer();

        assertEquals(PoissonRandomizer.DEFAULT_LAMBDA, randomizer.getLambda());
    }

    /**
     * The constructor with parameters keeps them.
     */
    @Test
    void constructor_whenParameters_setsParameters() {
        final var randomizer = new PoissonRandomizer(LAMBDA);

        assertEquals(LAMBDA, randomizer.getLambda());
    }

    /**
     * The constructor with a random uses the default parameters.
     */
    @Test
    void constructor_whenRandom_setsDefaultParameters() {
        final var randomizer = new PoissonRandomizer(new Random(SEED));

        assertEquals(PoissonRandomizer.DEFAULT_LAMBDA, randomizer.getLambda());
    }

    /**
     * The constructor with a random and parameters keeps the parameters.
     */
    @Test
    void constructor_whenRandomAndParameters_setsParameters() {
        final var randomizer = new PoissonRandomizer(new Random(SEED), LAMBDA);

        assertEquals(LAMBDA, randomizer.getLambda());
    }

    /**
     * A null random is rejected.
     */
    @Test
    void constructor_whenRandomIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new PoissonRandomizer((Random) null));
        assertThrows(NullPointerException.class, () -> new PoissonRandomizer(null, LAMBDA));
    }

    /**
     * Invalid parameters are rejected by the constructors.
     *
     * @param invalid invalid parameter value.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenParameterIsInvalid_throwsIllegalArgumentException(final double invalid) {
        assertThrows(IllegalArgumentException.class, () -> new PoissonRandomizer(invalid));
        assertThrows(IllegalArgumentException.class, () -> new PoissonRandomizer(new Random(SEED), invalid));
    }

    /**
     * A valid mean is stored.
     */
    @Test
    void setLambda_whenValid_setsValue() {
        final var randomizer = new PoissonRandomizer();

        randomizer.setLambda(LAMBDA);

        assertEquals(LAMBDA, randomizer.getLambda());
    }

    /**
     * An invalid mean is rejected and the previous one is kept.
     *
     * @param invalid invalid parameter value.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void setLambda_whenInvalid_throwsIllegalArgumentException(final double invalid) {
        final var randomizer = new PoissonRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.setLambda(invalid));
        assertEquals(PoissonRandomizer.DEFAULT_LAMBDA, randomizer.getLambda());
    }

    /**
     * The type is the expected one.
     */
    @Test
    void getType_whenCalled_returnsPoissonType() {
        assertEquals(RandomizerType.POISSON_RANDOMIZER, new PoissonRandomizer().getType());
    }

    /**
     * Two randomizers with the same seed generate the same sequence, with both algorithms.
     *
     * @param lambda mean number of events.
     */
    @ParameterizedTest
    @ValueSource(doubles = {5.0, 100.0})
    void nextDouble_whenSameSeed_returnsSameSequence(final double lambda) {
        final var randomizer1 = new PoissonRandomizer(new Random(SEED), lambda);
        final var randomizer2 = new PoissonRandomizer(new Random(SEED), lambda);

        assertArrayEquals(randomizer1.nextDoubles(LENGTH), randomizer2.nextDoubles(LENGTH));
    }

    /**
     * Values are integers inside the support, even for extreme parameters.
     *
     * @param lambda mean number of events.
     */
    @ParameterizedTest
    @ValueSource(doubles = {4.9E-324, 1.0, 10.0, 2.147483647E9, 4.294967295E9, Double.MAX_VALUE})
    void nextDouble_whenAnyParameters_returnsValuesInSupport(final double lambda) {
        final var randomizer = new PoissonRandomizer(new Random(SEED), lambda);

        for (final var value : randomizer.nextDoubles(LENGTH)) {
            assertTrue(value >= 0.0 && value <= Integer.MAX_VALUE);
            assertEquals(Math.rint(value), value);
        }
    }

    /**
     * Means whose values do not fit in an integer return the largest one.
     *
     * @param lambda mean number of events.
     */
    @ParameterizedTest
    @ValueSource(doubles = {3.0E9, 4.294967296E9, 1.0E10, Double.MAX_VALUE})
    void nextDouble_whenMeanExceedsRange_returnsMaxValue(final double lambda) {
        final var randomizer = new PoissonRandomizer(new Random(SEED), lambda);

        for (final var value : randomizer.nextDoubles(LENGTH)) {
            assertEquals(Integer.MAX_VALUE, value);
        }
    }

    /**
     * Values follow the distribution with the provided parameters.
     *
     * @param lambda mean number of events.
     * @throws MaxIterationsExceededException if the cumulative distribution function cannot be computed.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.1, 1.0, 9.99, 10.0, 100.0, 1.0E6})
    void nextDouble_whenSeeded_followsDistribution(final double lambda) throws MaxIterationsExceededException {
        final var randomizer = new PoissonRandomizer(new Random(SEED), lambda);

        RandomizerTestHelper.assertFollows(randomizer, new PoissonDist(lambda));
    }
}
