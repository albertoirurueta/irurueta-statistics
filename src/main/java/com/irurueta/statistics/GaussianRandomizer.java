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

import java.util.Random;

/**
 * Generates pseudo-random values following a Gaussian distribution having
 * the specified mMean and standard deviation. By default, mMean is equal to
 * DEFAULT_MEAN and the standard deviation is equal to
 * DEFAULT_STANDARD_DEVIATION.
 */
public class GaussianRandomizer extends Randomizer {

    /**
     * Specifies mMean value to be used for random value generation if no mMean
     * is provided.
     */
    public static final double DEFAULT_MEAN = 0.0;

    /**
     * Specifies standard deviation to be used for random value generation if
     * none is provided.
     */
    public static final double DEFAULT_STANDARD_DEVIATION = 1.0;

    /**
     * Contains mMean value to be used for random value generation.
     */
    private double mean;

    /**
     * Standard deviation value to be used for random value generation.
     */
    private double standardDeviation;

    /**
     * Constructor.
     * Uses default {@link Random} implementation.
     */
    public GaussianRandomizer() {
        this(new Random());
    }

    /**
     * Constructor.
     * Uses default {@link Random} implementation.
     *
     * @param mean              Mean value of generated Gaussian values.
     * @param standardDeviation Standard deviation of generated Gaussian values.
     * @throws IllegalArgumentException thrown if provided standard deviation
     *                                  is negative or zero.
     * @throws NullPointerException     if provided internal Random instance is null.
     */
    public GaussianRandomizer(final double mean, final double standardDeviation) {
        this(requirePositive(standardDeviation), mean, new Random());
    }

    /**
     * Constructor.
     * Because neither mMean nor standard deviation are provided, values
     * DEFAULT_MEAN and DEFAULT_STANDARD_DEVIATION will be used instead.
     *
     * @param internalRandom Internal Random instance in charge of generating
     *                       pseudo-random values.
     * @throws NullPointerException thrown if provided internal random is null.
     */
    public GaussianRandomizer(final Random internalRandom) {
        super(internalRandom);
        mean = DEFAULT_MEAN;
        standardDeviation = DEFAULT_STANDARD_DEVIATION;
    }

    /**
     * Constructor.
     *
     * @param internalRandom    Internal Random instance if charge of generating
     *                          pseudo-random values.
     * @param mean              Mean value of generated Gaussian values.
     * @param standardDeviation Standard deviation of generated Gaussian values.
     * @throws IllegalArgumentException thrown if provided standard deviation
     *                                  is negative or zero.
     * @throws NullPointerException     if provided internal Random instance is null.
     */
    public GaussianRandomizer(final Random internalRandom, final double mean, final double standardDeviation) {
        this(requirePositive(standardDeviation), mean, internalRandom);
    }

    /**
     * Constructor.
     * Uses default {@link Random} implementation.
     *
     * @param distribution distribution whose mean and standard deviation are copied.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     * @throws IllegalArgumentException if the standard deviation of the distribution is negative or zero.
     */
    public GaussianRandomizer(final NormalDist distribution) {
        this(requirePositive(distribution.getStandardDeviation()), distribution.getMean(), new Random());
    }

    /**
     * Constructor.
     *
     * @param internalRandom internal Random instance in charge of generating pseudo-random values.
     * @param distribution   distribution whose mean and standard deviation are copied.
     * @throws NullPointerException if {@code internalRandom} or {@code distribution} is {@code null}.
     * @throws IllegalArgumentException if the standard deviation of the distribution is negative or zero.
     */
    public GaussianRandomizer(final Random internalRandom, final NormalDist distribution) {
        this(requirePositive(distribution.getStandardDeviation()), distribution.getMean(), internalRandom);
    }

    /**
     * Internal constructor that only assigns fields.
     *
     * @param standardDeviation Standard deviation of generated Gaussian values. Must be already validated.
     * @param mean              Mean value of generated Gaussian values.
     * @param internalRandom    Internal Random instance in charge of generating pseudo-random values.
     * @throws NullPointerException if provided internal Random instance is null.
     */
    private GaussianRandomizer(final double standardDeviation, final double mean, final Random internalRandom) {
        super(internalRandom);
        this.mean = mean;
        this.standardDeviation = standardDeviation;
    }

    /**
     * Returns mMean value to be used for Gaussian random value generation.
     *
     * @return Mean value.
     */
    public double getMean() {
        return mean;
    }

    /**
     * Sets mMean value to be used for Gaussian random value generation.
     *
     * @param mean Mean value.
     */
    public void setMean(final double mean) {
        this.mean = mean;
    }

    /**
     * Returns standard deviation to be used for Gaussian random value
     * generation.
     *
     * @return Standard deviation.
     */
    public double getStandardDeviation() {
        return standardDeviation;
    }

    /**
     * Sets standard deviation to be used for Gaussian random value generation.
     *
     * @param standardDeviation Standard deviation.
     * @throws IllegalArgumentException exception thrown if provided standard
     *                                  deviation is negative or zero.
     */
    public void setStandardDeviation(final double standardDeviation) {
        this.standardDeviation = requirePositive(standardDeviation);
    }

    /**
     * Returns the distribution followed by the values generated by the requests that receive no distribution.
     *
     * @return a new instance on each call, holding the mean and standard deviation of this randomizer.
     */
    public NormalDist getDistribution() {
        return new NormalDist(mean, standardDeviation);
    }

    /**
     * Sets the mean and standard deviation of this randomizer to those of the provided distribution, which are
     * copied. Neither of them is modified if the distribution is rejected.
     *
     * @param distribution distribution whose mean and standard deviation are copied.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     * @throws IllegalArgumentException if the standard deviation of the distribution is negative or zero.
     */
    public void setDistribution(final NormalDist distribution) {
        final var newMean = distribution.getMean();
        final var newStandardDeviation = requirePositive(distribution.getStandardDeviation());
        mean = newMean;
        standardDeviation = newStandardDeviation;
    }

    /**
     * Returns next random boolean value. The probability of returning true
     * is equal to obtaining a Gaussian value below the mMean, which is 50%.
     *
     * @return Next boolean value.
     */
    @Override
    public boolean nextBoolean() {
        return nextBoolean(mean);
    }

    /**
     * Returns next random boolean value. The probability of returning true
     * is equal to obtaining a Gaussian value below the provided threshold,
     * which is equal to erfc function.
     *
     * @param threshold Threshold to determine whether returned values will be
     *                  true or false.
     * @return Next random boolean value.
     */
    public boolean nextBoolean(final double threshold) {
        return (standardDeviation * getInternalRandom().nextGaussian() + mean) < threshold;
    }

    /**
     * Returns next random boolean value, which is true when a value following the provided distribution is lower
     * than the provided threshold.
     *
     * @param threshold    value that the generated value is compared with.
     * @param distribution distribution followed by the generated value.
     * @return next random boolean value.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     * @throws IllegalArgumentException if the standard deviation of the distribution is negative or zero.
     */
    public boolean nextBoolean(final double threshold, final NormalDist distribution) {
        requireValid(distribution);
        return generate(distribution) < threshold;
    }

    /**
     * Fills provided array with random booleans where the probability
     * of returning true is equal to obtaining a Gaussian value below the
     * provided threshold, which is equal to erfc function.
     *
     * @param array     array to be filled.
     * @param threshold Threshold to determine whether generated values will be
     *                  true or false.
     */
    public void fill(final boolean[] array, final double threshold) {
        for (var i = 0; i < array.length; i++) {
            array[i] = nextBoolean(threshold);
        }
    }

    /**
     * Fills provided array with booleans, each of them being true when a value following the provided
     * distribution is lower than the provided threshold.
     * The distribution is validated even if the array is empty.
     *
     * @param array        array to be filled.
     * @param threshold    value that generated values are compared with.
     * @param distribution distribution followed by the generated values.
     * @throws NullPointerException if {@code array} or {@code distribution} is {@code null}.
     */
    public void fill(final boolean[] array, final double threshold, final NormalDist distribution) {
        requireValid(distribution);
        for (var i = 0; i < array.length; i++) {
            array[i] = generate(distribution) < threshold;
        }
    }

    /**
     * Fills provided array with random integer values following the provided distribution.
     * The distribution is validated even if the array is empty.
     *
     * @param array        array to be filled.
     * @param distribution distribution followed by the generated values.
     * @throws NullPointerException if {@code array} or {@code distribution} is {@code null}.
     */
    public void fill(final int[] array, final NormalDist distribution) {
        requireValid(distribution);
        for (var i = 0; i < array.length; i++) {
            array[i] = (int) generate(distribution);
        }
    }

    /**
     * Fills provided array with random long values following the provided distribution.
     * The distribution is validated even if the array is empty.
     *
     * @param array        array to be filled.
     * @param distribution distribution followed by the generated values.
     * @throws NullPointerException if {@code array} or {@code distribution} is {@code null}.
     */
    public void fill(final long[] array, final NormalDist distribution) {
        requireValid(distribution);
        for (var i = 0; i < array.length; i++) {
            array[i] = (long) generate(distribution);
        }
    }

    /**
     * Fills provided array with random floating-point values following the provided distribution.
     * The distribution is validated even if the array is empty.
     *
     * @param array        array to be filled.
     * @param distribution distribution followed by the generated values.
     * @throws NullPointerException if {@code array} or {@code distribution} is {@code null}.
     */
    public void fill(final float[] array, final NormalDist distribution) {
        requireValid(distribution);
        for (var i = 0; i < array.length; i++) {
            array[i] = (float) generate(distribution);
        }
    }

    /**
     * Fills provided array with random double precision floating-point values following the provided distribution.
     * The distribution is validated even if the array is empty.
     *
     * @param array        array to be filled.
     * @param distribution distribution followed by the generated values.
     * @throws NullPointerException if {@code array} or {@code distribution} is {@code null}.
     */
    public void fill(final double[] array, final NormalDist distribution) {
        requireValid(distribution);
        for (var i = 0; i < array.length; i++) {
            array[i] = generate(distribution);
        }
    }

    /**
     * Returns array of booleans having provided length and containing random
     * boolean values. The probability of returning true is equal to
     * obtaining a Gaussian value below the provided threshold, which is equal
     * to erfc function.
     *
     * @param length    Length of array to be created.
     * @param threshold Threshold to determine whether returned values will be
     *                  true or false.
     * @return Array of random booleans.
     * @throws IllegalArgumentException if provided length is zero or negative.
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
     * Returns array of random booleans, each of them being true when a value following the provided distribution is
     * lower than the provided threshold.
     *
     * @param length       length of the array to be created.
     * @param threshold    value that generated values are compared with.
     * @param distribution distribution followed by the generated values.
     * @return array of random booleans.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     * @throws IllegalArgumentException if the standard deviation of the distribution is negative or zero.
     * @throws IllegalArgumentException if {@code length} is zero or negative.
     */
    public boolean[] nextBooleans(final int length, final double threshold, final NormalDist distribution) {
        requireValid(distribution);
        if (length <= 0) {
            throw new IllegalArgumentException();
        }

        final var array = new boolean[length];
        fill(array, threshold, distribution);
        return array;
    }

    /**
     * Returns next random Gaussian integer value having provided mMean and
     * standard deviation.
     *
     * @return Next random Gaussian integer value.
     */
    @Override
    public int nextInt() {
        return (int) (standardDeviation * getInternalRandom().nextGaussian() + mean);
    }

    /**
     * Returns next random integer value, obtained by casting a value following the provided distribution.
     *
     * @param distribution distribution followed by the generated value.
     * @return next random integer value.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     * @throws IllegalArgumentException if the standard deviation of the distribution is negative or zero.
     */
    public int nextInt(final NormalDist distribution) {
        requireValid(distribution);
        return (int) generate(distribution);
    }

    /**
     * Returns array of random integer values following the provided distribution.
     *
     * @param length       length of the array to be created.
     * @param distribution distribution followed by the generated values.
     * @return array of random integer values following the provided distribution.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     * @throws IllegalArgumentException if the standard deviation of the distribution is negative or zero.
     * @throws IllegalArgumentException if {@code length} is zero or negative.
     */
    public int[] nextInts(final int length, final NormalDist distribution) {
        requireValid(distribution);
        if (length <= 0) {
            throw new IllegalArgumentException();
        }

        final var array = new int[length];
        fill(array, distribution);
        return array;
    }

    /**
     * Returns next random Gaussian long value having provided mMean and
     * standard deviation.
     *
     * @return Next random Gaussian long value.
     */
    @Override
    public long nextLong() {
        return (long) (standardDeviation * getInternalRandom().nextGaussian() + mean);
    }

    /**
     * Returns next random long value, obtained by casting a value following the provided distribution.
     *
     * @param distribution distribution followed by the generated value.
     * @return next random long value.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     * @throws IllegalArgumentException if the standard deviation of the distribution is negative or zero.
     */
    public long nextLong(final NormalDist distribution) {
        requireValid(distribution);
        return (long) generate(distribution);
    }

    /**
     * Returns array of random long values following the provided distribution.
     *
     * @param length       length of the array to be created.
     * @param distribution distribution followed by the generated values.
     * @return array of random long values following the provided distribution.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     * @throws IllegalArgumentException if the standard deviation of the distribution is negative or zero.
     * @throws IllegalArgumentException if {@code length} is zero or negative.
     */
    public long[] nextLongs(final int length, final NormalDist distribution) {
        requireValid(distribution);
        if (length <= 0) {
            throw new IllegalArgumentException();
        }

        final var array = new long[length];
        fill(array, distribution);
        return array;
    }

    /**
     * Returns next random Gaussian floating-point value having provided mMean
     * and standard deviation.
     *
     * @return Next random Gaussian floating-point value.
     */
    @Override
    public float nextFloat() {
        return (float) (standardDeviation * getInternalRandom().nextGaussian() + mean);
    }

    /**
     * Returns next random floating-point value, obtained by casting a value following the provided distribution.
     *
     * @param distribution distribution followed by the generated value.
     * @return next random floating-point value.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     * @throws IllegalArgumentException if the standard deviation of the distribution is negative or zero.
     */
    public float nextFloat(final NormalDist distribution) {
        requireValid(distribution);
        return (float) generate(distribution);
    }

    /**
     * Returns array of random floating-point values following the provided distribution.
     *
     * @param length       length of the array to be created.
     * @param distribution distribution followed by the generated values.
     * @return array of random floating-point values following the provided distribution.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     * @throws IllegalArgumentException if the standard deviation of the distribution is negative or zero.
     * @throws IllegalArgumentException if {@code length} is zero or negative.
     */
    public float[] nextFloats(final int length, final NormalDist distribution) {
        requireValid(distribution);
        if (length <= 0) {
            throw new IllegalArgumentException();
        }

        final var array = new float[length];
        fill(array, distribution);
        return array;
    }

    /**
     * Returns next random Gaussian double precision floating-point value having
     * provided mMean and standard deviation.
     *
     * @return Next random Gaussian double precision floating-point value.
     */
    @Override
    public double nextDouble() {
        return standardDeviation * getInternalRandom().nextGaussian() + mean;
    }

    /**
     * Returns next random double precision floating-point value following the provided distribution.
     *
     * @param distribution distribution followed by the generated value.
     * @return next random double precision floating-point value.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     * @throws IllegalArgumentException if the standard deviation of the distribution is negative or zero.
     */
    public double nextDouble(final NormalDist distribution) {
        requireValid(distribution);
        return generate(distribution);
    }

    /**
     * Returns array of random double precision floating-point values following the provided distribution.
     *
     * @param length       length of the array to be created.
     * @param distribution distribution followed by the generated values.
     * @return array of random double precision floating-point values following the provided distribution.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     * @throws IllegalArgumentException if the standard deviation of the distribution is negative or zero.
     * @throws IllegalArgumentException if {@code length} is zero or negative.
     */
    public double[] nextDoubles(final int length, final NormalDist distribution) {
        requireValid(distribution);
        if (length <= 0) {
            throw new IllegalArgumentException();
        }

        final var array = new double[length];
        fill(array, distribution);
        return array;
    }

    /**
     * Returns the randomizer type of this instance.
     *
     * @return Randomizer type.
     */
    @Override
    public RandomizerType getType() {
        return RandomizerType.GAUSSIAN_RANDOMIZER;
    }

    /**
     * Validates that provided standard deviation is greater than zero.
     *
     * @param standardDeviation Standard deviation to be checked.
     * @return provided standard deviation.
     * @throws IllegalArgumentException if standard deviation is negative or zero.
     */
    private static double requirePositive(final double standardDeviation) {
        if (standardDeviation <= 0.0) {
            throw new IllegalArgumentException();
        }
        return standardDeviation;
    }

    /**
     * Checks a distribution received by a sample request. A subclass of {@link NormalDist} may return a standard
     * deviation that this randomizer does not accept.
     *
     * @param distribution distribution to be checked.
     * @throws NullPointerException     if {@code distribution} is {@code null}.
     * @throws IllegalArgumentException if the standard deviation of the distribution is negative or zero.
     */
    private static void requireValid(final NormalDist distribution) {
        requirePositive(distribution.getStandardDeviation());
    }

    /**
     * Generates a value following the provided distribution, using the internal random.
     *
     * @param distribution distribution followed by the generated value, not {@code null}.
     * @return generated value.
     */
    private double generate(final NormalDist distribution) {
        return distribution.getStandardDeviation() * getInternalRandom().nextGaussian() + distribution.getMean();
    }

}
