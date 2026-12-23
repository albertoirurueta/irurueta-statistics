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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests {@link RayleighRandomizer}.
 */
class RayleighRandomizerTest {

    /**
     * Seed used by the random instances.
     */
    private static final long SEED = 1L;

    /**
     * Scale parameter different from the default one.
     */
    private static final double SIG = 4.0;

    /**
     * Number of values drawn by the tests.
     */
    private static final int LENGTH = 1000;

    /**
     * The default constructor uses the default scale parameter.
     */
    @Test
    void constructor_whenNoArguments_usesDefaultParameters() {
        final var randomizer = new RayleighRandomizer();

        assertEquals(RayleighRandomizer.DEFAULT_SIG, randomizer.getSig());
        assertNotNull(randomizer.getInternalRandom());
    }

    /**
     * The provided scale parameter is kept.
     */
    @Test
    void constructor_whenSigProvided_setsSig() {
        final var randomizer = new RayleighRandomizer(SIG);

        assertEquals(SIG, randomizer.getSig());
        assertNotNull(randomizer.getInternalRandom());
    }

    /**
     * The provided random is used with the default scale parameter.
     */
    @Test
    void constructor_whenRandomProvided_usesDefaultParameters() {
        final var random = new Random(SEED);

        final var randomizer = new RayleighRandomizer(random);

        assertEquals(RayleighRandomizer.DEFAULT_SIG, randomizer.getSig());
        assertEquals(random, randomizer.getInternalRandom());
    }

    /**
     * The provided random and scale parameter are kept.
     */
    @Test
    void constructor_whenRandomAndSigProvided_setsBoth() {
        final var random = new Random(SEED);

        final var randomizer = new RayleighRandomizer(random, SIG);

        assertEquals(SIG, randomizer.getSig());
        assertEquals(random, randomizer.getInternalRandom());
    }

    /**
     * A null random is rejected.
     */
    @Test
    void constructor_whenRandomIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new RayleighRandomizer((Random) null));
        assertThrows(NullPointerException.class, () -> new RayleighRandomizer(null, SIG));
    }

    /**
     * A scale parameter that is not finite and positive is rejected.
     *
     * @param sig invalid scale parameter.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenSigIsInvalid_throwsIllegalArgumentException(final double sig) {
        final var random = new Random(SEED);

        assertThrows(IllegalArgumentException.class, () -> new RayleighRandomizer(sig));
        assertThrows(IllegalArgumentException.class, () -> new RayleighRandomizer(random, sig));
    }

    /**
     * A valid scale parameter is stored.
     */
    @Test
    void setSig_whenValueIsValid_setsSig() {
        final var randomizer = new RayleighRandomizer();

        randomizer.setSig(SIG);

        assertEquals(SIG, randomizer.getSig());
    }

    /**
     * An invalid scale parameter is rejected and the previous one is kept.
     *
     * @param sig invalid scale parameter.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void setSig_whenValueIsInvalid_throwsIllegalArgumentException(final double sig) {
        final var randomizer = new RayleighRandomizer(SIG);

        assertThrows(IllegalArgumentException.class, () -> randomizer.setSig(sig));
        assertEquals(SIG, randomizer.getSig());
    }

    /**
     * The type is the Rayleigh one.
     */
    @Test
    void getType_whenCalled_returnsRayleighType() {
        assertEquals(RandomizerType.RAYLEIGH_RANDOMIZER, new RayleighRandomizer().getType());
    }

    /**
     * Randomizers with equally seeded randoms generate the same values.
     */
    @Test
    void nextDouble_whenSameSeed_returnsSameSequence() {
        final var first = new RayleighRandomizer(new Random(SEED), SIG);
        final var second = new RayleighRandomizer(new Random(SEED), SIG);

        assertArrayEquals(first.nextDoubles(LENGTH), second.nextDoubles(LENGTH));
    }

    /**
     * Generated values are finite and inside the support.
     */
    @Test
    void nextDouble_whenCalled_returnsValuesInsideSupport() {
        final var randomizer = new RayleighRandomizer(new Random(SEED), SIG);

        for (final var value : randomizer.nextDoubles(LENGTH)) {
            assertTrue(value >= 0.0 && Double.isFinite(value));
        }
    }

    /**
     * Zeros of the internal random are discarded and the next value is inverted.
     */
    @Test
    void nextDouble_whenInternalRandomReturnsZero_usesNextUniformValue() {
        final var randomizer = new RayleighRandomizer(new SequenceRandom(0.0, 0.5), SIG);

        assertEquals(RayleighDist.invcdf(0.5, SIG), randomizer.nextDouble());
    }

    /**
     * Generated values follow the Rayleigh distribution.
     *
     * @param sig scale parameter.
     * @throws MaxIterationsExceededException if the cumulative distribution function cannot be computed.
     */
    @ParameterizedTest
    @ValueSource(doubles = {RayleighRandomizer.DEFAULT_SIG, SIG})
    void nextDouble_whenManyValuesGenerated_followsDistribution(final double sig)
            throws MaxIterationsExceededException {
        final var randomizer = new RayleighRandomizer(new Random(SEED), sig);

        RandomizerTestHelper.assertFollows(randomizer, new RayleighDist(sig));
    }

    /**
     * Random returning a fixed sequence of double values.
     */
    private static final class SequenceRandom extends Random {

        /**
         * Version of the serialized form of this class.
         */
        private static final long serialVersionUID = 1L;

        /**
         * Values to be returned.
         */
        private final double[] values;

        /**
         * Position of the next value.
         */
        private int position;

        /**
         * Constructor.
         *
         * @param values values to be returned in order.
         */
        private SequenceRandom(final double... values) {
            this.values = values;
        }

        @Override
        public double nextDouble() {
            return values[position++];
        }
    }
}
