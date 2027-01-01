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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;

/**
 * Tests {@link KSRandomizer}.
 */
class KSRandomizerTest {

    /**
     * Seed used by the random instances.
     */
    private static final long SEED = 1L;

    /**
     * Number of values drawn by the tests.
     */
    private static final int LENGTH = 1000;

    /**
     * Smallest non-zero value returned by {@link Random#nextDouble()}.
     */
    private static final double SMALLEST_UNIFORM = 0x1.0p-53;

    /**
     * Median used to check a single generated value.
     */
    private static final double HALF = 0.5;

    /**
     * The default constructor creates its own internal random.
     */
    @Test
    void constructor_whenNoArguments_createsInternalRandom() {
        final var randomizer = new KSRandomizer();

        assertNotNull(randomizer.getInternalRandom());
        assertPositiveAndFinite(randomizer.nextDouble());
    }

    /**
     * The provided internal random is used.
     */
    @Test
    void constructor_whenRandomProvided_usesIt() {
        final var random = new Random(SEED);

        assertSame(random, new KSRandomizer(random).getInternalRandom());
    }

    /**
     * A null internal random is rejected.
     */
    @Test
    void constructor_whenRandomIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new KSRandomizer(null));
    }

    /**
     * The type is the Kolmogorov-Smirnov one.
     */
    @Test
    void getType_whenCalled_returnsKolmogorovSmirnovType() {
        assertEquals(RandomizerType.KOLMOGOROV_SMIRNOV_RANDOMIZER, new KSRandomizer().getType());
    }

    /**
     * The same seed gives the same sequence.
     */
    @Test
    void nextDouble_whenSameSeed_returnsSameSequence() {
        final var first = new KSRandomizer(new Random(SEED));
        final var second = new KSRandomizer(new Random(SEED));

        for (var i = 0; i < LENGTH; i++) {
            assertEquals(first.nextDouble(), second.nextDouble());
        }
    }

    /**
     * Every value is inside the support.
     */
    @Test
    void nextDouble_whenManyValuesDrawn_returnsPositiveFiniteValues() {
        final var randomizer = new KSRandomizer(new Random(SEED));

        for (var i = 0; i < LENGTH; i++) {
            assertPositiveAndFinite(randomizer.nextDouble());
        }
    }

    /**
     * The smallest and largest uniform values give values inside the support.
     */
    @Test
    void nextDouble_whenUniformIsExtreme_returnsPositiveFiniteValues() {
        final var randomizer = new KSRandomizer(new SequenceRandom(SMALLEST_UNIFORM, 1.0 - SMALLEST_UNIFORM));

        assertPositiveAndFinite(randomizer.nextDouble());
        assertPositiveAndFinite(randomizer.nextDouble());
    }

    /**
     * A zero returned by the internal random is discarded.
     */
    @Test
    void nextDouble_whenInternalRandomReturnsZero_skipsIt() {
        final var randomizer = new KSRandomizer(new SequenceRandom(0.0, HALF));

        assertEquals(KSDist.invpks(HALF), randomizer.nextDouble());
    }

    /**
     * Generated values follow the Kolmogorov-Smirnov distribution.
     *
     * @throws MaxIterationsExceededException if the cumulative distribution function cannot be computed.
     */
    @Test
    void nextDouble_whenManyValuesDrawn_followsDistribution() throws MaxIterationsExceededException {
        RandomizerTestHelper.assertFollows(new KSRandomizer(new Random(SEED)), new KSDist());
    }

    /**
     * Asserts that a value belongs to the support of the distribution.
     *
     * @param value value to be checked.
     */
    private static void assertPositiveAndFinite(final double value) {
        assertTrue(value > 0.0 && Double.isFinite(value), () -> "value outside the support: " + value);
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
