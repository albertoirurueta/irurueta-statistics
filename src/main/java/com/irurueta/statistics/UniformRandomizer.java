/*
 * Copyright (C) 2012 Alberto Irurueta Carro (alberto@irurueta.com)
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

import java.util.Objects;
import java.util.Random;

/**
 * Generates pseudo-random values following a uniform distribution.
 */
public class UniformRandomizer extends Randomizer {

    /**
     * Constructor.
     * Uses default {@link Random} implementation.
     */
    public UniformRandomizer() {
        super();
    }

    /**
     * Constructor.
     *
     * @param internalRandom Internal Random instance in charge of generating
     *                       pseudo-random values.
     * @throws NullPointerException thrown if provided internal random is null.
     */
    public UniformRandomizer(final Random internalRandom) {
        super(internalRandom);
    }

    /**
     * Returns next boolean value following a uniform distribution (e.g. the
     * probability of returning either true or false is 50%).
     *
     * @return Next boolean value following a uniform distribution.
     */
    @Override
    public boolean nextBoolean() {
        return getInternalRandom().nextBoolean();
    }

    /**
     * Returns next random boolean value, which is true when a value following the provided distribution is lower
     * than the provided threshold.
     *
     * @param threshold    value that the generated value is compared with.
     * @param distribution distribution followed by the generated value.
     * @return next random boolean value.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     */
    public boolean nextBoolean(final double threshold, final UniformDist distribution) {
        return nextDouble(distribution) < threshold;
    }

    /**
     * Returns array of random booleans, each of them being true when a value following the provided distribution is
     * lower than the provided threshold.
     *
     * @param length       length of the array to be created.
     * @param threshold    value that generated values are compared with.
     * @param distribution distribution followed by the generated values.
     * @return array of random booleans.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     * @throws IllegalArgumentException if {@code length} is zero or negative.
     */
    public boolean[] nextBooleans(final int length, final double threshold, final UniformDist distribution) {
        Objects.requireNonNull(distribution);
        if (length <= 0) {
            throw new IllegalArgumentException();
        }

        final var array = new boolean[length];
        fill(array, threshold, distribution);
        return array;
    }

    /**
     * Returns next random integer value within the range of integer values and
     * following a uniform distribution (e.g. each possible value has
     * approximately the same probability to be picked).
     *
     * @return Next integer value following a uniform distribution.
     */
    @Override
    public int nextInt() {
        return getInternalRandom().nextInt();
    }

    /**
     * Returns next random integer value within 0 and provided value following
     * a uniform distribution (e.g. each possible value has approximately the
     * same probability to be picked).
     *
     * @param maxValue Maximum value to be returned (exclusive).
     * @return Next integer value following a uniform distribution.
     * @throws IllegalArgumentException if provided values is negative.
     */
    public int nextInt(final int maxValue) {
        return getInternalRandom().nextInt(maxValue);
    }

    /**
     * Returns next random integer value between the range of provided values
     * following a uniform distribution (e.g. each possible value has
     * approximately the same probability to be picked).
     *
     * @param minValue Minimum value to be returned (inclusive).
     * @param maxValue Maximum value to be returned (exclusive).
     * @return Next integer value following a uniform distribution.
     * @throws IllegalArgumentException Exception thrown if maxValue is smaller
     *                                  or equal than minValue.
     */
    public int nextInt(final int minValue, final int maxValue) {
        if (maxValue <= minValue) {
            throw new IllegalArgumentException();
        }

        final var diff = maxValue - minValue;
        return getInternalRandom().nextInt(diff) + minValue;
    }

    /**
     * Returns next random integer value, obtained by casting a value following the provided distribution.
     * <p>
     * The value is truncated towards zero, so it differs from the one returned by {@link #nextInt(int, int)} for the
     * same limits.
     *
     * @param distribution distribution followed by the generated value.
     * @return next random integer value.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     */
    public int nextInt(final UniformDist distribution) {
        return (int) nextDouble(distribution);
    }

    /**
     * Returns array of random uniform integer values within 0 and provided
     * maxValue.
     *
     * @param length   Length of array to be returned.
     * @param maxValue Maximum value to be returned (exclusive).
     * @return Array of random uniform integers.
     * @throws IllegalArgumentException if provided values are zero or negative.
     */
    public int[] nextInts(final int length, final int maxValue) {
        if (length <= 0) {
            throw new IllegalArgumentException();
        }
        final var array = new int[length];
        fill(array, maxValue);
        return array;
    }

    /**
     * Returns array of random uniform integer values within provided minValue
     * and maxValue.
     *
     * @param length   Length of array to be returned.
     * @param minValue Minimum value to be returned (inclusive).
     * @param maxValue Maximum value to be returned (exclusive).
     * @return Array of random uniform integers.
     * @throws IllegalArgumentException if provided values are zero or negative.
     */
    public int[] nextInts(final int length, final int minValue, final int maxValue) {
        final var array = new int[length];
        fill(array, minValue, maxValue);
        return array;
    }

    /**
     * Returns array of random integer values following the provided distribution.
     * <p>
     * Values are truncated towards zero, so they differ from those returned by
     * {@link #nextInts(int, int, int)} for the same limits.
     *
     * @param length       length of the array to be created.
     * @param distribution distribution followed by the generated values.
     * @return array of random integer values.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     * @throws IllegalArgumentException if {@code length} is zero or negative.
     */
    public int[] nextInts(final int length, final UniformDist distribution) {
        Objects.requireNonNull(distribution);
        if (length <= 0) {
            throw new IllegalArgumentException();
        }

        final var array = new int[length];
        fill(array, distribution);
        return array;
    }

    /**
     * Returns next random long value within the range of long values and
     * following a uniform distribution (e.g. each possible value has
     * approximately the same probability to be picked).
     *
     * @return Next long value following a uniform distribution.
     */
    @Override
    public long nextLong() {
        return getInternalRandom().nextLong();
    }

    /**
     * Returns next random long value within 0 and provided value following
     * a uniform distribution (e.g. each possible value has approximately the
     * same probability to be picked).
     *
     * @param maxValue Maximum value to be returned (exclusive).
     * @return Next long value following a uniform distribution.
     * @throws IllegalArgumentException if provided value is negative.
     */
    public long nextLong(final long maxValue) {
        return nextLong(0, maxValue);
    }

    /**
     * Returns next random long value between the range of provided values
     * following a uniform distribution (e.g. each possible value has
     * approximately the same probability to be picked).
     *
     * @param minValue Minimum value to be returned (inclusive).
     * @param maxValue Maximum value to be returned (exclusive).
     * @return Next long value following a uniform distribution.
     * @throws IllegalArgumentException Exception thrown if maxValue is smaller
     *                                  or equal than minValue.
     */
    public long nextLong(final long minValue, final long maxValue) {
        if (maxValue <= minValue) {
            throw new IllegalArgumentException();
        }

        final var diff = maxValue - minValue;
        final var next = Math.max(getInternalRandom().nextLong(), Long.MIN_VALUE + 1);
        return (Math.abs(next) % diff) + minValue;
    }

    /**
     * Returns next random long value, obtained by casting a value following the provided distribution.
     * <p>
     * The value is truncated towards zero, so it differs from the one returned by {@link #nextLong(long, long)} for
     * the same limits. It also differs from the one returned by {@link #nextInt(int, int)}.
     *
     * @param distribution distribution followed by the generated value.
     * @return next random long value.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     */
    public long nextLong(final UniformDist distribution) {
        return (long) nextDouble(distribution);
    }

    /**
     * Returns array of random uniform long values within 0 and provided
     * maxValue.
     *
     * @param length   Length of array to be returned.
     * @param maxValue Maximum value to be returned (exclusive).
     * @return Array of random uniform long integers.
     * @throws IllegalArgumentException if provided values are zero or negative.
     */
    public long[] nextLongs(final int length, final long maxValue) {
        final var array = new long[length];
        fill(array, maxValue);
        return array;
    }

    /**
     * Returns array of random uniform long values within provided minValue
     * and maxValue.
     *
     * @param length   Length of array to be returned.
     * @param minValue Minimum value to be returned (inclusive).
     * @param maxValue Maximum value to be returned (exclusive).
     * @return Array of random uniform integers.
     * @throws IllegalArgumentException if provided values are zero or negative.
     */
    public long[] nextLongs(final int length, final long minValue, final long maxValue) {
        final var array = new long[length];
        fill(array, minValue, maxValue);
        return array;
    }

    /**
     * Returns array of random long values following the provided distribution.
     * <p>
     * Values are truncated towards zero, so they differ from those returned by
     * {@link #nextLongs(int, long, long)} for the same limits. They also differ from those of
     * {@link #nextInt(int, int)}.
     *
     * @param length       length of the array to be created.
     * @param distribution distribution followed by the generated values.
     * @return array of random long values.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     * @throws IllegalArgumentException if {@code length} is zero or negative.
     */
    public long[] nextLongs(final int length, final UniformDist distribution) {
        Objects.requireNonNull(distribution);
        if (length <= 0) {
            throw new IllegalArgumentException();
        }

        final var array = new long[length];
        fill(array, distribution);
        return array;
    }

    /**
     * Returns next random floating-point value within the range 0.0 and 1.0
     * following a uniform distribution (e.g. each possible value has
     * approximately the same probability to be picked).
     *
     * @return Next float value following a uniform distribution between 0.0 and
     * 1.0.
     */
    @Override
    public float nextFloat() {
        return getInternalRandom().nextFloat();
    }

    /**
     * Returns next random floating-point value between 0.0 and provided value
     * following a uniform distribution (e.g. each possible value has
     * approximately the same probability to be picked).
     *
     * @param maxValue Maximum value to be returned (exclusive).
     * @return Next floating-point value following a uniform distribution.
     * @throws IllegalArgumentException if provided value is negative.
     */
    public float nextFloat(final float maxValue) {
        return nextFloat(0.0f, maxValue);
    }

    /**
     * Returns next random floating-point value between the range of provided
     * values following a uniform distribution (e.g. each possible value has
     * approximately the same probability to be picked).
     *
     * @param minValue Minimum value to be returned (inclusive).
     * @param maxValue Maximum value to be returned (exclusive).
     * @return Next floating-point value following a uniform distribution.
     * @throws IllegalArgumentException Exception thrown if maxValue is smaller
     *                                  or equal than minValue.
     */
    public float nextFloat(final float minValue, final float maxValue) {
        if (maxValue <= minValue) {
            throw new IllegalArgumentException();
        }

        final var diff = maxValue - minValue;
        return getInternalRandom().nextFloat() * diff + minValue;
    }

    /**
     * Returns next random floating-point value, obtained by casting a value following the provided distribution.
     *
     * @param distribution distribution followed by the generated value.
     * @return next random floating-point value.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     */
    public float nextFloat(final UniformDist distribution) {
        return (float) nextDouble(distribution);
    }

    /**
     * Returns array of random uniform floating point values within 0.0 and
     * provided maxValue.
     *
     * @param length   Length of array to be returned.
     * @param maxValue Maximum value to be returned (exclusive).
     * @return Array of random uniform floating point.
     * @throws IllegalArgumentException if provided values are zero or negative.
     */
    public float[] nextFloats(final int length, final float maxValue) {
        final var array = new float[length];
        fill(array, maxValue);
        return array;
    }

    /**
     * Returns array of random uniform floating point values within provided
     * minValue and maxValue.
     *
     * @param length   Length of array to be returned.
     * @param minValue Minimum value to be returned (inclusive).
     * @param maxValue Maximum value to be returned (exclusive).
     * @return Array of random floating point values.
     * @throws IllegalArgumentException if provided values are zero or negative.
     */
    public float[] nextFloats(final int length, final float minValue, final float maxValue) {
        final var array = new float[length];
        fill(array, minValue, maxValue);
        return array;
    }

    /**
     * Returns array of random floating-point values following the provided distribution.
     *
     * @param length       length of the array to be created.
     * @param distribution distribution followed by the generated values.
     * @return array of random floating-point values.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     * @throws IllegalArgumentException if {@code length} is zero or negative.
     */
    public float[] nextFloats(final int length, final UniformDist distribution) {
        Objects.requireNonNull(distribution);
        if (length <= 0) {
            throw new IllegalArgumentException();
        }

        final var array = new float[length];
        fill(array, distribution);
        return array;
    }

    /**
     * Returns next random double precision floating-point value within the
     * range 0.0 and 1.0 following a uniform distribution (e.g. each possible
     * value has approximately the same probability to be picked).
     *
     * @return Next float value following a uniform distribution between 0.0 and
     * 1.0.
     */
    @Override
    public double nextDouble() {
        return getInternalRandom().nextDouble();
    }

    /**
     * Returns next random floating-point value between 0.0 and provided value
     * following a uniform distribution (e.g. each possible value has
     * approximately the same probability to be picked).
     *
     * @param maxValue Maximum value to be returned (exclusive).
     * @return Next floating-point value following a uniform distribution.
     * @throws IllegalArgumentException if provided value is negative.
     */
    public double nextDouble(final double maxValue) {
        return nextDouble(0.0, maxValue);
    }

    /**
     * Returns next random double precision floating-point value between the
     * range of provided values following a uniform distribution (e.g. each
     * possible value has approximately the same probability to be picked).
     *
     * @param minValue Minimum value to be returned (inclusive).
     * @param maxValue Maximum value to be returned (exclusive).
     * @return Next floating-point value following a uniform distribution.
     * @throws IllegalArgumentException Exception thrown if maxValue is smaller
     *                                  or equal than minValue.
     */
    public double nextDouble(final double minValue, final double maxValue) {
        if (maxValue <= minValue) {
            throw new IllegalArgumentException();
        }

        final var diff = maxValue - minValue;
        return getInternalRandom().nextDouble() * diff + minValue;
    }

    /**
     * Returns next random double precision floating-point value following the provided distribution.
     *
     * @param distribution distribution followed by the generated value.
     * @return next random double precision floating-point value.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     */
    public double nextDouble(final UniformDist distribution) {
        return nextDouble(distribution.getA(), distribution.getB());
    }

    /**
     * Returns array of random uniform double precision floating point values
     * within 0.0 and provided maxValue.
     *
     * @param length   Length of array to be returned.
     * @param maxValue Maximum value to be returned (exclusive).
     * @return Array of random uniform double precision floating point values.
     * @throws IllegalArgumentException if provided values are zero or negative.
     */
    public double[] nextDoubles(final int length, final double maxValue) {
        final var array = new double[length];
        fill(array, maxValue);
        return array;
    }

    /**
     * Returns array of random uniform floating point values within provided
     * minValue and maxValue.
     *
     * @param length   Length of array to be returned.
     * @param minValue Minimum value to be returned (inclusive).
     * @param maxValue Maximum value to be returned (exclusive).
     * @return Array of random floating point values.
     * @throws IllegalArgumentException if provided values are zero or negative.
     */
    public double[] nextDoubles(final int length, final double minValue, final double maxValue) {
        final var array = new double[length];
        fill(array, minValue, maxValue);
        return array;
    }

    /**
     * Returns array of random double precision floating-point values following the provided distribution.
     *
     * @param length       length of the array to be created.
     * @param distribution distribution followed by the generated values.
     * @return array of random double precision floating-point values.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     * @throws IllegalArgumentException if {@code length} is zero or negative.
     */
    public double[] nextDoubles(final int length, final UniformDist distribution) {
        Objects.requireNonNull(distribution);
        if (length <= 0) {
            throw new IllegalArgumentException();
        }

        final var array = new double[length];
        fill(array, distribution);
        return array;
    }

    /**
     * Fills provided array with uniform integer values within 0 and provided
     * maxValue following a uniform distribution.
     *
     * @param array    Array to be filled.
     * @param maxValue Maximum value to be returned (exclusive).
     * @throws IllegalArgumentException if provided value is negative.
     */
    public void fill(final int[] array, final int maxValue) {
        for (var i = 0; i < array.length; i++) {
            array[i] = nextInt(maxValue);
        }
    }

    /**
     * Fills provided array with uniform integer values within provided
     * minValue (inclusive) and maxValue (exclusive) following a uniform
     * distribution.
     *
     * @param array    Array to be filled.
     * @param minValue Minimum value to be returned (inclusive).
     * @param maxValue Maximum value to be returned (exclusive).
     * @throws IllegalArgumentException if maxValue is smaller or equal than
     *                                  minValue.
     */
    public void fill(final int[] array, final int minValue, final int maxValue) {
        if (maxValue <= minValue) {
            throw new IllegalArgumentException();
        }
        final var diff = maxValue - minValue;

        for (var i = 0; i < array.length; i++) {
            array[i] = getInternalRandom().nextInt(diff) + minValue;
        }
    }

    /**
     * Fills provided array with uniform long values within 0 and provided
     * maxValue following a uniform distribution.
     *
     * @param array    Array to be filled.
     * @param maxValue Maximum value to be returned (exclusive).
     * @throws IllegalArgumentException if provided value is negative.
     */
    public void fill(final long[] array, final long maxValue) {
        for (var i = 0; i < array.length; i++) {
            array[i] = nextLong(maxValue);
        }
    }

    /**
     * Fills provided array with uniform long values within provided
     * minValue (inclusive) and maxValue (exclusive) following a uniform
     * distribution.
     *
     * @param array    Array to be filled.
     * @param minValue Minimum value to be returned (inclusive).
     * @param maxValue Maximum value to be returned (exclusive).
     * @throws IllegalArgumentException if maxValue is smaller or equal than
     *                                  minValue.
     */
    public void fill(final long[] array, final long minValue, final long maxValue) {
        for (var i = 0; i < array.length; i++) {
            array[i] = nextLong(minValue, maxValue);
        }
    }

    /**
     * Fills provided array with floating point values within 0.0 and provided
     * maxValue following a uniform distribution.
     *
     * @param array    Array to be filled.
     * @param maxValue Maximum value to be returned (exclusive).
     * @throws IllegalArgumentException if provided value is negative.
     */
    public void fill(final float[] array, final float maxValue) {
        for (var i = 0; i < array.length; i++) {
            array[i] = nextFloat(maxValue);
        }
    }

    /**
     * Fills provided array with uniform floating point values within provided
     * minValue (inclusive) and maxValue (exclusive) following a uniform
     * distribution.
     *
     * @param array    Array to be filled.
     * @param minValue Minimum value to be returned (inclusive).
     * @param maxValue Maximum value to be returned (exclusive).
     * @throws IllegalArgumentException if maxValue is smaller or equal than
     *                                  minValue.
     */
    public void fill(final float[] array, final float minValue, final float maxValue) {
        for (var i = 0; i < array.length; i++) {
            array[i] = nextFloat(minValue, maxValue);
        }
    }

    /**
     * Fills provided array with double precision floating point values within
     * 0.0 and provided maxValue following a uniform distribution.
     *
     * @param array    Array to be filled.
     * @param maxValue Maximum value to be returned (exclusive).
     * @throws IllegalArgumentException if provided value is negative.
     */
    public void fill(final double[] array, final double maxValue) {
        for (var i = 0; i < array.length; i++) {
            array[i] = nextDouble(maxValue);
        }
    }

    /**
     * Fills provided array with uniform double precision floating point values
     * within provided minValue (inclusive) and maxValue (exclusive) following
     * a uniform distribution.
     *
     * @param array    Array to be filled.
     * @param minValue Minimum value to be returned (inclusive).
     * @param maxValue Maximum value to be returned (exclusive).
     * @throws IllegalArgumentException if maxValue is smaller or equal than
     *                                  minValue.
     */
    public void fill(final double[] array, final double minValue, final double maxValue) {
        for (var i = 0; i < array.length; i++) {
            array[i] = nextDouble(minValue, maxValue);
        }
    }

    /**
     * Fills provided array with booleans, each of them being true when a value following the provided distribution
     * is lower than the provided threshold.
     * The distribution is checked even if the array is empty.
     *
     * @param array        array to be filled.
     * @param threshold    value that generated values are compared with.
     * @param distribution distribution followed by the generated values.
     * @throws NullPointerException if {@code array} or {@code distribution} is {@code null}.
     */
    public void fill(final boolean[] array, final double threshold, final UniformDist distribution) {
        Objects.requireNonNull(distribution);
        for (var i = 0; i < array.length; i++) {
            array[i] = nextBoolean(threshold, distribution);
        }
    }

    /**
     * Fills provided array with random integer values following the provided distribution.
     * The distribution is checked even if the array is empty.
     * <p>
     * Values are truncated towards zero, so they differ from those of {@link #fill(int[], int, int)} for the same
     * limits.
     *
     * @param array        array to be filled.
     * @param distribution distribution followed by the generated values.
     * @throws NullPointerException if {@code array} or {@code distribution} is {@code null}.
     */
    public void fill(final int[] array, final UniformDist distribution) {
        Objects.requireNonNull(distribution);
        for (var i = 0; i < array.length; i++) {
            array[i] = nextInt(distribution);
        }
    }

    /**
     * Fills provided array with random long values following the provided distribution.
     * The distribution is checked even if the array is empty.
     * <p>
     * Values are truncated towards zero, so they differ from those of {@link #fill(long[], long, long)} for the same
     * limits. They also differ from those of {@link #nextInt(int, int)}.
     *
     * @param array        array to be filled.
     * @param distribution distribution followed by the generated values.
     * @throws NullPointerException if {@code array} or {@code distribution} is {@code null}.
     */
    public void fill(final long[] array, final UniformDist distribution) {
        Objects.requireNonNull(distribution);
        for (var i = 0; i < array.length; i++) {
            array[i] = nextLong(distribution);
        }
    }

    /**
     * Fills provided array with random floating-point values following the provided distribution.
     * The distribution is checked even if the array is empty.
     *
     * @param array        array to be filled.
     * @param distribution distribution followed by the generated values.
     * @throws NullPointerException if {@code array} or {@code distribution} is {@code null}.
     */
    public void fill(final float[] array, final UniformDist distribution) {
        Objects.requireNonNull(distribution);
        for (var i = 0; i < array.length; i++) {
            array[i] = nextFloat(distribution);
        }
    }

    /**
     * Fills provided array with random double precision floating-point values following the provided
     * distribution.
     * The distribution is checked even if the array is empty.
     *
     * @param array        array to be filled.
     * @param distribution distribution followed by the generated values.
     * @throws NullPointerException if {@code array} or {@code distribution} is {@code null}.
     */
    public void fill(final double[] array, final UniformDist distribution) {
        Objects.requireNonNull(distribution);
        for (var i = 0; i < array.length; i++) {
            array[i] = nextDouble(distribution);
        }
    }

    /**
     * Returns the randomizer type of this instance.
     *
     * @return Randomizer type.
     */
    @Override
    public RandomizerType getType() {
        return RandomizerType.UNIFORM_RANDOMIZER;
    }

}
