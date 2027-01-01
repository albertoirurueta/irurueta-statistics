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
 * Tests {@link ParametricRandomizer}.
 */
class ParametricRandomizerTest {

    /**
     * Negative non-integer value held by the distributions.
     */
    private static final double NEGATIVE = -2.75;

    /**
     * {@link #NEGATIVE} truncated towards zero.
     */
    private static final int TRUNCATED = -2;

    /**
     * Threshold used by the boolean tests.
     */
    private static final double THRESHOLD = 1.0;

    /**
     * Length of the arrays.
     */
    private static final int LENGTH = 2;

    /**
     * A null internal random is rejected.
     */
    @Test
    void constructor_whenRandomIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new ValueRandomizer(null));
    }

    /**
     * A boolean is true when the value is lower than the threshold, and false otherwise.
     */
    @Test
    void nextBoolean_whenDistributionProvided_comparesValueWithThreshold() {
        final var randomizer = create();

        assertTrue(randomizer.nextBoolean(THRESHOLD, new Value(NEGATIVE)));
        assertFalse(randomizer.nextBoolean(THRESHOLD, new Value(THRESHOLD)));
    }

    /**
     * A int value is obtained from the value of the provided distribution.
     */
    @Test
    void nextInt_whenDistributionProvided_returnsValueOfDistribution() {
        assertEquals(TRUNCATED, create().nextInt(new Value(NEGATIVE)));
    }

    /**
     * A long value is obtained from the value of the provided distribution.
     */
    @Test
    void nextLong_whenDistributionProvided_returnsValueOfDistribution() {
        assertEquals(TRUNCATED, create().nextLong(new Value(NEGATIVE)));
    }

    /**
     * A float value is obtained from the value of the provided distribution.
     */
    @Test
    void nextFloat_whenDistributionProvided_returnsValueOfDistribution() {
        assertEquals((float) NEGATIVE, create().nextFloat(new Value(NEGATIVE)));
    }

    /**
     * A double value is obtained from the value of the provided distribution.
     */
    @Test
    void nextDouble_whenDistributionProvided_returnsValueOfDistribution() {
        assertEquals(NEGATIVE, create().nextDouble(new Value(NEGATIVE)));
    }

    /**
     * Every boolean of a new array is compared with the threshold.
     */
    @Test
    void nextBooleans_whenDistributionProvided_returnsComparedValues() {
        final var randomizer = create();

        assertArrayEquals(new boolean[]{true, true}, randomizer.nextBooleans(LENGTH, THRESHOLD, new Value(NEGATIVE)));
        assertArrayEquals(new boolean[]{false, false},
                randomizer.nextBooleans(LENGTH, THRESHOLD, new Value(THRESHOLD)));
    }

    /**
     * A new int array holds values of the provided distribution.
     */
    @Test
    void nextInts_whenDistributionProvided_returnsValuesOfDistribution() {
        assertArrayEquals(new int[]{TRUNCATED, TRUNCATED}, create().nextInts(LENGTH, new Value(NEGATIVE)));
    }

    /**
     * A new long array holds values of the provided distribution.
     */
    @Test
    void nextLongs_whenDistributionProvided_returnsValuesOfDistribution() {
        assertArrayEquals(new long[]{TRUNCATED, TRUNCATED}, create().nextLongs(LENGTH, new Value(NEGATIVE)));
    }

    /**
     * A new float array holds values of the provided distribution.
     */
    @Test
    void nextFloats_whenDistributionProvided_returnsValuesOfDistribution() {
        assertArrayEquals(new float[]{(float) NEGATIVE, (float) NEGATIVE},
                create().nextFloats(LENGTH, new Value(NEGATIVE)));
    }

    /**
     * A new double array holds values of the provided distribution.
     */
    @Test
    void nextDoubles_whenDistributionProvided_returnsValuesOfDistribution() {
        assertArrayEquals(new double[]{NEGATIVE, NEGATIVE}, create().nextDoubles(LENGTH, new Value(NEGATIVE)));
    }

    /**
     * A boolean array is filled by comparing each value with the threshold.
     */
    @Test
    void fill_whenBooleanArray_comparesValuesWithThreshold() {
        final var array = new boolean[LENGTH];

        create().fill(array, THRESHOLD, new Value(NEGATIVE));

        assertArrayEquals(new boolean[]{true, true}, array);
    }

    /**
     * A int array is filled with values of the provided distribution.
     */
    @Test
    void fill_whenIntArray_setsValuesOfDistribution() {
        final var array = new int[LENGTH];

        create().fill(array, new Value(NEGATIVE));

        assertArrayEquals(new int[]{TRUNCATED, TRUNCATED}, array);
    }

    /**
     * A long array is filled with values of the provided distribution.
     */
    @Test
    void fill_whenLongArray_setsValuesOfDistribution() {
        final var array = new long[LENGTH];

        create().fill(array, new Value(NEGATIVE));

        assertArrayEquals(new long[]{TRUNCATED, TRUNCATED}, array);
    }

    /**
     * A float array is filled with values of the provided distribution.
     */
    @Test
    void fill_whenFloatArray_setsValuesOfDistribution() {
        final var array = new float[LENGTH];

        create().fill(array, new Value(NEGATIVE));

        assertArrayEquals(new float[]{(float) NEGATIVE, (float) NEGATIVE}, array);
    }

    /**
     * A double array is filled with values of the provided distribution.
     */
    @Test
    void fill_whenDoubleArray_setsValuesOfDistribution() {
        final var array = new double[LENGTH];

        create().fill(array, new Value(NEGATIVE));

        assertArrayEquals(new double[]{NEGATIVE, NEGATIVE}, array);
    }

    /**
     * A null distribution is rejected by every single value request.
     */
    @Test
    void nextDouble_whenDistributionIsNull_everySingleRequestThrowsNullPointerException() {
        final var randomizer = create();

        assertThrows(NullPointerException.class, () -> randomizer.nextBoolean(THRESHOLD, null));
        assertThrows(NullPointerException.class, () -> randomizer.nextInt(null));
        assertThrows(NullPointerException.class, () -> randomizer.nextLong(null));
        assertThrows(NullPointerException.class, () -> randomizer.nextFloat(null));
        assertThrows(NullPointerException.class, () -> randomizer.nextDouble(null));
    }

    /**
     * A null distribution is rejected even if the array is empty.
     */
    @Test
    void fill_whenDistributionIsNullAndArrayIsEmpty_throwsNullPointerException() {
        final var randomizer = create();

        assertThrows(NullPointerException.class, () -> randomizer.fill(new boolean[0], THRESHOLD, null));
        assertThrows(NullPointerException.class, () -> randomizer.fill(new int[0], null));
        assertThrows(NullPointerException.class, () -> randomizer.fill(new long[0], null));
        assertThrows(NullPointerException.class, () -> randomizer.fill(new float[0], null));
        assertThrows(NullPointerException.class, () -> randomizer.fill(new double[0], null));
    }

    /**
     * A null distribution is rejected before a wrong length.
     */
    @Test
    void nextDoubles_whenDistributionIsNullAndLengthIsWrong_throwsNullPointerException() {
        final var randomizer = create();

        assertThrows(NullPointerException.class, () -> randomizer.nextBooleans(0, THRESHOLD, null));
        assertThrows(NullPointerException.class, () -> randomizer.nextInts(0, null));
        assertThrows(NullPointerException.class, () -> randomizer.nextLongs(0, null));
        assertThrows(NullPointerException.class, () -> randomizer.nextFloats(0, null));
        assertThrows(NullPointerException.class, () -> randomizer.nextDoubles(0, null));
    }

    /**
     * A zero length is rejected.
     */
    @Test
    void nextDoubles_whenLengthIsZero_throwsIllegalArgumentException() {
        final var randomizer = create();

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextBooleans(0, THRESHOLD, new Value(NEGATIVE)));
        assertThrows(IllegalArgumentException.class, () -> randomizer.nextInts(0, new Value(NEGATIVE)));
        assertThrows(IllegalArgumentException.class, () -> randomizer.nextLongs(0, new Value(NEGATIVE)));
        assertThrows(IllegalArgumentException.class, () -> randomizer.nextFloats(0, new Value(NEGATIVE)));
        assertThrows(IllegalArgumentException.class, () -> randomizer.nextDoubles(0, new Value(NEGATIVE)));
    }

    /**
     * A negative length is rejected.
     */
    @Test
    void nextDoubles_whenLengthIsNegative_throwsIllegalArgumentException() {
        final var randomizer = create();

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextBooleans(-1, THRESHOLD, new Value(NEGATIVE)));
        assertThrows(IllegalArgumentException.class, () -> randomizer.nextInts(-1, new Value(NEGATIVE)));
        assertThrows(IllegalArgumentException.class, () -> randomizer.nextLongs(-1, new Value(NEGATIVE)));
        assertThrows(IllegalArgumentException.class, () -> randomizer.nextFloats(-1, new Value(NEGATIVE)));
        assertThrows(IllegalArgumentException.class, () -> randomizer.nextDoubles(-1, new Value(NEGATIVE)));
    }

    /**
     * An overridden validation is applied to every single value request.
     */
    @Test
    void nextDouble_whenValidationRejectsDistribution_everySingleRequestThrows() {
        final var randomizer = create();

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextBoolean(THRESHOLD, new Value(Double.NaN)));
        assertThrows(IllegalArgumentException.class, () -> randomizer.nextInt(new Value(Double.NaN)));
        assertThrows(IllegalArgumentException.class, () -> randomizer.nextLong(new Value(Double.NaN)));
        assertThrows(IllegalArgumentException.class, () -> randomizer.nextFloat(new Value(Double.NaN)));
        assertThrows(IllegalArgumentException.class, () -> randomizer.nextDouble(new Value(Double.NaN)));
    }

    /**
     * An overridden validation is applied to every fill request, even with an empty array.
     */
    @Test
    void fill_whenValidationRejectsDistribution_throwsIllegalArgumentException() {
        final var randomizer = create();

        assertThrows(IllegalArgumentException.class,
                () -> randomizer.fill(new boolean[0], THRESHOLD, new Value(Double.NaN)));
        assertThrows(IllegalArgumentException.class, () -> randomizer.fill(new int[0], new Value(Double.NaN)));
        assertThrows(IllegalArgumentException.class, () -> randomizer.fill(new long[0], new Value(Double.NaN)));
        assertThrows(IllegalArgumentException.class, () -> randomizer.fill(new float[0], new Value(Double.NaN)));
        assertThrows(IllegalArgumentException.class, () -> randomizer.fill(new double[0], new Value(Double.NaN)));
    }

    /**
     * An overridden validation is applied to every array request.
     */
    @Test
    void nextDoubles_whenValidationRejectsDistribution_throwsIllegalArgumentException() {
        final var randomizer = create();

        assertThrows(IllegalArgumentException.class,
                () -> randomizer.nextBooleans(LENGTH, THRESHOLD, new Value(Double.NaN)));
        assertThrows(IllegalArgumentException.class, () -> randomizer.nextInts(LENGTH, new Value(Double.NaN)));
        assertThrows(IllegalArgumentException.class, () -> randomizer.nextLongs(LENGTH, new Value(Double.NaN)));
        assertThrows(IllegalArgumentException.class, () -> randomizer.nextFloats(LENGTH, new Value(Double.NaN)));
        assertThrows(IllegalArgumentException.class, () -> randomizer.nextDoubles(LENGTH, new Value(Double.NaN)));
    }

    /**
     * Creates the randomizer under test.
     *
     * @return a new randomizer.
     */
    private static ValueRandomizer create() {
        return new ValueRandomizer(new Random());
    }

    /**
     * Distribution holding the only value that it can take.
     *
     * @param value value of the distribution.
     */
    private record Value(double value) {
    }

    /**
     * Randomizer generating the value of its distribution, which rejects distributions holding {@code NaN}.
     */
    private static final class ValueRandomizer extends ParametricRandomizer<Value> {

        /**
         * Distribution of this randomizer.
         */
        private Value distribution = new Value(0.0);

        /**
         * Constructor.
         *
         * @param internalRandom internal random instance.
         */
        private ValueRandomizer(final Random internalRandom) {
            super(internalRandom);
        }

        @Override
        public Value getDistribution() {
            return new Value(distribution.value());
        }

        @Override
        public void setDistribution(final Value distribution) {
            requireValid(distribution);
            this.distribution = distribution;
        }

        @Override
        public double nextDouble() {
            return generate(distribution);
        }

        @Override
        public RandomizerType getType() {
            return RandomizerType.UNIFORM_RANDOMIZER;
        }

        @Override
        protected double generate(final Value distribution) {
            return distribution.value();
        }

        @Override
        protected void requireValid(final Value distribution) {
            super.requireValid(distribution);
            if (Double.isNaN(distribution.value())) {
                throw new IllegalArgumentException();
            }
        }
    }
}
