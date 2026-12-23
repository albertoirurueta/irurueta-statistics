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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;

/**
 * Tests {@link DistributionRandomizer}.
 */
class DistributionRandomizerTest {

    /**
     * Seed used by the random instances.
     */
    private static final long SEED = 1L;

    /**
     * Threshold used by the boolean tests.
     */
    private static final double THRESHOLD = 2.0;

    /**
     * Number of values drawn by the tests.
     */
    private static final int LENGTH = 100;

    /**
     * A null internal random is rejected.
     */
    @Test
    void constructor_whenRandomIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new FixedRandomizer(null, 0.0));
    }

    /**
     * Booleans without threshold come from the internal random.
     */
    @Test
    void nextBoolean_whenNoThreshold_returnsBooleanOfInternalRandom() {
        final var randomizer = new FixedRandomizer(new Random(SEED), 0.0);
        final var random = new Random(SEED);

        for (var i = 0; i < LENGTH; i++) {
            assertEquals(random.nextBoolean(), randomizer.nextBoolean());
        }
    }

    /**
     * A value lower than the threshold gives true.
     */
    @Test
    void nextBoolean_whenValueIsLowerThanThreshold_returnsTrue() {
        assertTrue(fixed(1.0).nextBoolean(THRESHOLD));
    }

    /**
     * A value equal to the threshold gives false.
     */
    @Test
    void nextBoolean_whenValueIsEqualToThreshold_returnsFalse() {
        assertFalse(fixed(THRESHOLD).nextBoolean(THRESHOLD));
    }

    /**
     * Arrays are filled by comparing each value with the threshold.
     */
    @Test
    void fill_whenThresholdProvided_comparesEveryValue() {
        final var array = new boolean[2];

        new FixedRandomizer(new Random(SEED), 1.0, THRESHOLD).fill(array, THRESHOLD);

        assertArrayEquals(new boolean[]{true, false}, array);
    }

    /**
     * An array of the requested length is returned.
     */
    @Test
    void nextBooleans_whenLengthIsPositive_returnsComparedValues() {
        final var randomizer = new FixedRandomizer(new Random(SEED), THRESHOLD, 1.0);

        assertArrayEquals(new boolean[]{false, true}, randomizer.nextBooleans(2, THRESHOLD));
    }

    /**
     * A zero length is rejected.
     */
    @Test
    void nextBooleans_whenLengthIsZero_throwsIllegalArgumentException() {
        final var randomizer = fixed(1.0);

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextBooleans(0, THRESHOLD));
    }

    /**
     * A negative length is rejected.
     */
    @Test
    void nextBooleans_whenLengthIsNegative_throwsIllegalArgumentException() {
        final var randomizer = fixed(1.0);

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextBooleans(-1, THRESHOLD));
    }

    /**
     * Integers are truncated towards zero.
     */
    @Test
    void nextInt_whenValueHasDecimals_truncatesTowardsZero() {
        assertEquals(2, fixed(2.9).nextInt());
        assertEquals(-2, fixed(-2.9).nextInt());
    }

    /**
     * Integers saturate at the limits of the type.
     */
    @Test
    void nextInt_whenValueExceedsRange_saturates() {
        assertEquals(Integer.MAX_VALUE, fixed(1e30).nextInt());
        assertEquals(Integer.MIN_VALUE, fixed(-1e30).nextInt());
        assertEquals(Integer.MAX_VALUE, fixed(Double.POSITIVE_INFINITY).nextInt());
        assertEquals(Integer.MIN_VALUE, fixed(Double.NEGATIVE_INFINITY).nextInt());
    }

    /**
     * Longs are truncated towards zero.
     */
    @Test
    void nextLong_whenValueHasDecimals_truncatesTowardsZero() {
        assertEquals(2L, fixed(2.9).nextLong());
        assertEquals(-2L, fixed(-2.9).nextLong());
    }

    /**
     * Longs saturate at the limits of the type.
     */
    @Test
    void nextLong_whenValueExceedsRange_saturates() {
        assertEquals(Long.MAX_VALUE, fixed(1e30).nextLong());
        assertEquals(Long.MIN_VALUE, fixed(-1e30).nextLong());
        assertEquals(Long.MAX_VALUE, fixed(Double.POSITIVE_INFINITY).nextLong());
        assertEquals(Long.MIN_VALUE, fixed(Double.NEGATIVE_INFINITY).nextLong());
    }

    /**
     * Floats are the cast of the generated value.
     */
    @Test
    void nextFloat_whenValueGenerated_returnsCastValue() {
        assertEquals(2.5f, fixed(2.5).nextFloat());
        assertEquals(Float.POSITIVE_INFINITY, fixed(1e300).nextFloat());
    }

    /**
     * Zeros returned by the internal random are discarded.
     */
    @Test
    void nextOpenUniform_whenInternalRandomReturnsZero_skipsIt() {
        final var randomizer = new FixedRandomizer(new SequenceRandom(0.0, 0.0, 0.25), 0.0);

        assertEquals(0.25, randomizer.nextOpenUniform());
    }

    /**
     * Creates a randomizer always generating the same value.
     *
     * @param value generated value.
     * @return the randomizer.
     */
    private static FixedRandomizer fixed(final double value) {
        return new FixedRandomizer(new Random(SEED), value);
    }

    /**
     * Randomizer generating a fixed cycle of values.
     */
    private static final class FixedRandomizer extends DistributionRandomizer {

        /**
         * Values to be generated.
         */
        private final double[] values;

        /**
         * Position of the next value.
         */
        private int position;

        /**
         * Constructor.
         *
         * @param random internal random.
         * @param values values to be generated cyclically.
         */
        private FixedRandomizer(final Random random, final double... values) {
            super(random);
            this.values = values;
        }

        @Override
        public double nextDouble() {
            return values[position++ % values.length];
        }

        @Override
        public RandomizerType getType() {
            return RandomizerType.EXPONENTIAL_RANDOMIZER;
        }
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
