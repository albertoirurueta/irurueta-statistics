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

import java.util.Random;

/**
 * Parent class of the randomizers whose values follow a probability distribution. Subclasses only need to implement
 * {@link #nextDouble()} and {@link #getType()}; every other value is derived from them:
 * <ul>
 *     <li>{@link #nextInt()} and {@link #nextLong()} truncate a generated value towards zero and saturate it at the
 *     limits of the type.</li>
 *     <li>{@link #nextFloat()} casts a generated value to a float.</li>
 *     <li>{@link #nextBoolean()} is true with probability 1/2, whatever the distribution is.</li>
 *     <li>{@link #nextBoolean(double)} is true when a generated value is lower than the threshold.</li>
 * </ul>
 */
public abstract class DistributionRandomizer extends Randomizer {

    /**
     * Constructor.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @throws NullPointerException if {@code internalRandom} is {@code null}.
     */
    protected DistributionRandomizer(final Random internalRandom) {
        super(internalRandom);
    }

    /**
     * Returns next random boolean value, which is true with probability 1/2.
     *
     * @return next random boolean value.
     */
    @Override
    public boolean nextBoolean() {
        return getInternalRandom().nextBoolean();
    }

    /**
     * Returns next random boolean value, which is true when a value following the distribution of this randomizer
     * is lower than the provided threshold.
     *
     * @param threshold value that generated values are compared with.
     * @return next random boolean value.
     */
    public boolean nextBoolean(final double threshold) {
        return nextDouble() < threshold;
    }

    /**
     * Returns array of booleans, each of them being true when a value following the distribution of this
     * randomizer is lower than the provided threshold.
     *
     * @param length    length of the array to be created.
     * @param threshold value that generated values are compared with.
     * @return array of random booleans.
     * @throws IllegalArgumentException if {@code length} is zero or negative.
     */
    public boolean[] nextBooleans(final int length, final double threshold) {
        if (length <= 0) {
            throw new IllegalArgumentException();
        }

        final var array = new boolean[length];
        fill(array, threshold);
        return array;
    }

    /**
     * Fills provided array with booleans, each of them being true when a value following the distribution of this
     * randomizer is lower than the provided threshold.
     *
     * @param array     array to be filled.
     * @param threshold value that generated values are compared with.
     * @throws NullPointerException if {@code array} is {@code null}.
     */
    public void fill(final boolean[] array, final double threshold) {
        for (var i = 0; i < array.length; i++) {
            array[i] = nextBoolean(threshold);
        }
    }

    /**
     * Returns next random integer value, obtained by truncating a generated value towards zero.
     *
     * @return next random integer value, saturated at {@link Integer#MIN_VALUE} and {@link Integer#MAX_VALUE}.
     */
    @Override
    public int nextInt() {
        return (int) nextDouble();
    }

    /**
     * Returns next random long value, obtained by truncating a generated value towards zero.
     *
     * @return next random long value, saturated at {@link Long#MIN_VALUE} and {@link Long#MAX_VALUE}.
     */
    @Override
    public long nextLong() {
        return (long) nextDouble();
    }

    /**
     * Returns next random floating-point value.
     *
     * @return next random floating-point value, infinite if the generated value does not fit in a float.
     */
    @Override
    public float nextFloat() {
        return (float) nextDouble();
    }

    /**
     * Returns a uniform value of the internal random lying strictly between 0 and 1, which is safe to be used as
     * the argument of a logarithm or of an inverse cumulative distribution function.
     *
     * @return uniform value in (0, 1).
     */
    protected final double nextOpenUniform() {
        return openUniform(getInternalRandom());
    }

    /**
     * Returns a uniform value lying strictly between 0 and 1, discarding the zeros returned by the provided
     * instance.
     *
     * @param random instance generating uniform values in [0, 1).
     * @return uniform value in (0, 1).
     */
    static double openUniform(final Random random) {
        double value;
        do {
            value = random.nextDouble();
        } while (value == 0.0);
        return value;
    }
}
