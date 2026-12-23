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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.security.SecureRandom;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link Randomizer}.
 */
class RandomizerTest {

    private static final long SEED = 12345L;

    private static final int NUM_SAMPLES = 1000000;
    private static final double RELATIVE_ERROR = 0.05;
    private static final double ABSOLUTE_ERROR = 0.01;

    private static final int LENGTH = 100;

    private static final double MIN_VALUE = 0.0;
    private static final double MAX_VALUE = 1.0;

    private static final double MEAN_VALUE = 0.5;
    private static final double VARIANCE = 1.0 / 12.0;

    /**
     * Checks that a randomizer is created with default parameters.
     */
    @Test
    void create_whenNoParameters_returnsDefaultRandomizer() {
        final var randomizer = Randomizer.create();

        assertDefaultInternalRandom(randomizer);
        assertEquals(Randomizer.DEFAULT_RANDOMIZER_TYPE, randomizer.getType());
    }

    /**
     * Checks that a randomizer is created when secure parameter is false.
     */
    @Test
    void create_whenNotSecure_returnsDefaultTypeRandomizer() {
        final var randomizer = Randomizer.create(false);

        assertNotNull(randomizer.getInternalRandom());
        assertEquals(Randomizer.DEFAULT_RANDOMIZER_TYPE, randomizer.getType());
    }

    /**
     * Checks that a randomizer is created when secure parameter is true.
     */
    @Test
    void create_whenSecure_returnsSecureRandomizer() {
        final var randomizer = Randomizer.create(true);

        assertInstanceOf(SecureRandom.class, randomizer.getInternalRandom());
        assertEquals(Randomizer.DEFAULT_RANDOMIZER_TYPE, randomizer.getType());
    }

    /**
     * Checks that a randomizer is created using a provided internal random.
     */
    @Test
    void create_whenRandomProvided_usesProvidedRandom() {
        final var random = new SecureRandom();
        final var randomizer = Randomizer.create(random);

        assertSame(randomizer.getInternalRandom(), random);
        assertEquals(Randomizer.DEFAULT_RANDOMIZER_TYPE, randomizer.getType());
    }

    /**
     * Checks that creating a randomizer with a null random throws.
     */
    @Test
    void create_whenNullRandom_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> Randomizer.create((Random) null));
    }

    /**
     * Checks that a Gaussian randomizer is created from its type.
     */
    @Test
    void create_whenGaussianType_returnsGaussianRandomizer() {
        final var randomizer = Randomizer.create(RandomizerType.GAUSSIAN_RANDOMIZER);

        assertDefaultInternalRandom(randomizer);
        assertEquals(RandomizerType.GAUSSIAN_RANDOMIZER, randomizer.getType());
    }

    /**
     * Checks that a uniform randomizer is created from its type.
     */
    @Test
    void create_whenUniformType_returnsUniformRandomizer() {
        final var randomizer = Randomizer.create(RandomizerType.UNIFORM_RANDOMIZER);

        assertDefaultInternalRandom(randomizer);
        assertEquals(RandomizerType.UNIFORM_RANDOMIZER, randomizer.getType());
    }

    /**
     * Checks that a Gaussian randomizer is created when secure parameter is false.
     */
    @Test
    void create_whenGaussianTypeAndNotSecure_returnsGaussianRandomizer() {
        final var randomizer = Randomizer.create(RandomizerType.GAUSSIAN_RANDOMIZER, false);

        assertNotNull(randomizer.getInternalRandom());
        assertEquals(RandomizerType.GAUSSIAN_RANDOMIZER, randomizer.getType());
    }

    /**
     * Checks that a Gaussian randomizer is created when secure parameter is true.
     */
    @Test
    void create_whenGaussianTypeAndSecure_returnsSecureGaussianRandomizer() {
        final var randomizer = Randomizer.create(RandomizerType.GAUSSIAN_RANDOMIZER, true);

        assertInstanceOf(SecureRandom.class, randomizer.getInternalRandom());
        assertEquals(RandomizerType.GAUSSIAN_RANDOMIZER, randomizer.getType());
    }

    /**
     * Checks that a uniform randomizer is created when secure parameter is false.
     */
    @Test
    void create_whenUniformTypeAndNotSecure_returnsUniformRandomizer() {
        final var randomizer = Randomizer.create(RandomizerType.UNIFORM_RANDOMIZER, false);

        assertNotNull(randomizer.getInternalRandom());
        assertEquals(RandomizerType.UNIFORM_RANDOMIZER, randomizer.getType());
    }

    /**
     * Checks that a uniform randomizer is created when secure parameter is true.
     */
    @Test
    void create_whenUniformTypeAndSecure_returnsSecureUniformRandomizer() {
        final var randomizer = Randomizer.create(RandomizerType.UNIFORM_RANDOMIZER, true);

        assertInstanceOf(SecureRandom.class, randomizer.getInternalRandom());
        assertEquals(RandomizerType.UNIFORM_RANDOMIZER, randomizer.getType());
    }

    /**
     * Checks that a Gaussian randomizer is created using a provided internal random.
     */
    @Test
    void create_whenGaussianTypeAndRandomProvided_usesProvidedRandom() {
        final var random = new SecureRandom();
        final var randomizer = Randomizer.create(RandomizerType.GAUSSIAN_RANDOMIZER, random);

        assertSame(randomizer.getInternalRandom(), random);
        assertEquals(RandomizerType.GAUSSIAN_RANDOMIZER, randomizer.getType());
    }

    /**
     * Checks that a uniform randomizer is created using a provided internal random.
     */
    @Test
    void create_whenUniformTypeAndRandomProvided_usesProvidedRandom() {
        final var random = new SecureRandom();
        final var randomizer = Randomizer.create(RandomizerType.UNIFORM_RANDOMIZER, random);

        assertSame(randomizer.getInternalRandom(), random);
        assertEquals(RandomizerType.UNIFORM_RANDOMIZER, randomizer.getType());
    }

    /**
     * Checks that creating a Gaussian randomizer with a null random throws.
     */
    @Test
    void create_whenGaussianTypeAndNullRandom_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> Randomizer.create(RandomizerType.GAUSSIAN_RANDOMIZER,
                null));
    }

    /**
     * Checks that creating a uniform randomizer with a null random throws.
     */
    @Test
    void create_whenUniformTypeAndNullRandom_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> Randomizer.create(RandomizerType.UNIFORM_RANDOMIZER,
                null));
    }

    /**
     * Checks that the internal random can be retrieved and replaced.
     */
    @Test
    void setInternalRandom_whenNewRandom_replacesInternalRandom() {
        final var random = new Random();
        final var randomizer = Randomizer.create(random);

        assertSame(random, randomizer.getInternalRandom());

        // set new random
        final var newRandom = new SecureRandom();
        randomizer.setInternalRandom(newRandom);

        // check correctness
        assertSame(newRandom, randomizer.getInternalRandom());
    }

    /**
     * Checks that setting a null internal random throws.
     */
    @Test
    void setInternalRandom_whenNull_throwsNullPointerException() {
        final var randomizer = Randomizer.create(new Random());

        assertThrows(NullPointerException.class, () -> randomizer.setInternalRandom(null));
    }

    /**
     * Checks that a seed can be set.
     */
    @Test
    void setSeed_whenSeedProvided_setsSeed() {
        final var randomizer = Randomizer.create();

        assertNotNull(randomizer);

        final var seed = 0;
        randomizer.setSeed(seed);
    }

    /**
     * Checks that true and false booleans are equally probable.
     */
    @Test
    void nextBoolean_whenManySamples_returnsEquallyProbableValues() {
        final var randomizer = Randomizer.create();

        var falseCounter = 0;
        var trueCounter = 0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            if (randomizer.nextBoolean()) {
                trueCounter++;
            } else {
                falseCounter++;
            }
        }

        // check that both true and false are equally probable
        assertEquals(0.5, (double) trueCounter / (double) NUM_SAMPLES, ABSOLUTE_ERROR);
        assertEquals(0.5, (double) falseCounter / (double) NUM_SAMPLES, ABSOLUTE_ERROR);
    }

    /**
     * Checks that filling arrays with booleans yields equally probable values.
     */
    @Test
    void fill_whenBooleanArray_fillsEquallyProbableValues() {
        final var randomizer = Randomizer.create();

        final var array = new boolean[LENGTH];
        var falseCounter = 0;
        var trueCounter = 0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            randomizer.fill(array);

            for (var j = 0; j < LENGTH; j++) {
                if (array[j]) {
                    trueCounter++;
                } else {
                    falseCounter++;
                }
            }
        }

        // check that both true and false are equally probable
        assertEquals(0.5, (double) trueCounter / (double) (NUM_SAMPLES * LENGTH), ABSOLUTE_ERROR);
        assertEquals(0.5, (double) falseCounter / (double) (NUM_SAMPLES * LENGTH), ABSOLUTE_ERROR);
    }

    /**
     * Checks that generated boolean arrays contain equally probable values.
     */
    @Test
    void nextBooleans_whenValidLength_returnsEquallyProbableValues() {
        final var randomizer = Randomizer.create();

        var falseCounter = 0;
        var trueCounter = 0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            final var array = randomizer.nextBooleans(LENGTH);

            for (var j = 0; j < LENGTH; j++) {
                if (array[j]) {
                    trueCounter++;
                } else {
                    falseCounter++;
                }
            }
        }

        // check that both true and false are equally probable
        assertEquals(0.5, (double) trueCounter / (double) (NUM_SAMPLES * LENGTH), ABSOLUTE_ERROR);
        assertEquals(0.5, (double) falseCounter / (double) (NUM_SAMPLES * LENGTH), ABSOLUTE_ERROR);
    }

    /**
     * Checks that generating boolean arrays with negative length throws.
     */
    @Test
    void nextBooleans_whenNegativeLength_throwsIllegalArgumentException() {
        final var randomizer = Randomizer.create();

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextBooleans(-1));
    }

    /**
     * Checks that nextInt returns the values produced by the seeded internal random.
     */
    @Test
    void nextInt_whenManySamples_matchesInternalRandomSequence() {
        final var randomizer = Randomizer.create(new Random(SEED));
        final var expected = new Random(SEED);

        for (var i = 0; i < NUM_SAMPLES; i++) {
            final var randomValue = randomizer.nextInt();
            assertEquals(expected.nextInt(), randomValue);
        }
    }

    /**
     * Checks that fill stores the values produced by the seeded internal random.
     */
    @Test
    void fill_whenIntArray_matchesInternalRandomSequence() {
        final var randomizer = Randomizer.create(new Random(SEED));
        final var expected = new Random(SEED);

        final var array = new int[LENGTH];
        randomizer.fill(array);

        for (var i = 0; i < LENGTH; i++) {
            assertEquals(expected.nextInt(), array[i]);
        }
    }

    /**
     * Checks that nextInts returns the values produced by the seeded internal random.
     */
    @Test
    void nextInts_whenValidLength_matchesInternalRandomSequence() {
        final var randomizer = Randomizer.create(new Random(SEED));
        final var expected = new Random(SEED);

        final var array = randomizer.nextInts(LENGTH);

        for (var i = 0; i < LENGTH; i++) {
            assertEquals(expected.nextInt(), array[i]);
        }
    }

    /**
     * Checks that generating integer arrays with negative length throws.
     */
    @Test
    void nextInts_whenNegativeLength_throwsIllegalArgumentException() {
        final var randomizer = Randomizer.create();

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextInts(-1));
    }

    /**
     * Checks that nextLong returns the values produced by the seeded internal random.
     */
    @Test
    void nextLong_whenManySamples_matchesInternalRandomSequence() {
        final var randomizer = Randomizer.create(new Random(SEED));
        final var expected = new Random(SEED);

        for (var i = 0; i < NUM_SAMPLES; i++) {
            final var randomValue = randomizer.nextLong();
            assertEquals(expected.nextLong(), randomValue);
        }
    }

    /**
     * Checks that fill stores the values produced by the seeded internal random.
     */
    @Test
    void fill_whenLongArray_matchesInternalRandomSequence() {
        final var randomizer = Randomizer.create(new Random(SEED));
        final var expected = new Random(SEED);

        final var array = new long[LENGTH];
        randomizer.fill(array);

        for (var i = 0; i < LENGTH; i++) {
            assertEquals(expected.nextLong(), array[i]);
        }
    }

    /**
     * Checks that nextLongs returns the values produced by the seeded internal random.
     */
    @Test
    void nextLongs_whenValidLength_matchesInternalRandomSequence() {
        final var randomizer = Randomizer.create(new Random(SEED));
        final var expected = new Random(SEED);

        final var array = randomizer.nextLongs(LENGTH);

        for (var i = 0; i < LENGTH; i++) {
            assertEquals(expected.nextLong(), array[i]);
        }
    }

    /**
     * Checks that generating long arrays with negative length throws.
     */
    @Test
    void nextLongs_whenNegativeLength_throwsIllegalArgumentException() {
        final var randomizer = Randomizer.create();

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextLongs(-1));
    }

    /**
     * Checks that generated floats follow a uniform distribution.
     */
    @Test
    void nextFloat_whenManySamples_returnsUniformDistribution() {
        final var randomizer = Randomizer.create();

        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            final var randomValue = randomizer.nextFloat();
            assertTrue(randomValue >= MIN_VALUE);
            assertTrue(randomValue < MAX_VALUE);

            sum += randomValue;
            sqrSum += (double) randomValue * (double) randomValue;
        }

        final var estimatedMeanValue = sum / (double) NUM_SAMPLES;
        final var estimatedVariance = (sqrSum - (double) NUM_SAMPLES * estimatedMeanValue * estimatedMeanValue) /
                ((double) NUM_SAMPLES - 1.0);

        // check correctness of results by checking against the expected mean
        // and variance of a uniform distribution
        assertEquals(MEAN_VALUE, estimatedMeanValue, estimatedMeanValue * RELATIVE_ERROR);
        assertEquals(VARIANCE, estimatedVariance, estimatedVariance * RELATIVE_ERROR);
    }

    /**
     * Checks that filling float arrays yields a uniform distribution.
     */
    @Test
    void fill_whenFloatArray_fillsUniformDistribution() {
        final var randomizer = Randomizer.create();

        final var array = new float[LENGTH];

        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            randomizer.fill(array);

            for (var j = 0; j < LENGTH; j++) {
                assertTrue(array[j] >= MIN_VALUE);
                assertTrue(array[j] < MAX_VALUE);

                sum += array[j];
                sqrSum += (double) array[j] * (double) array[j];
            }
        }

        assertUniformDistribution(sum, sqrSum);
    }

    /**
     * Checks that generated float arrays follow a uniform distribution.
     */
    @Test
    void nextFloats_whenValidLength_returnsUniformDistribution() {
        final var randomizer = Randomizer.create();

        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            final var array = randomizer.nextFloats(LENGTH);

            for (var j = 0; j < LENGTH; j++) {
                assertTrue(array[j] >= MIN_VALUE);
                assertTrue(array[j] < MAX_VALUE);

                sum += array[j];
                sqrSum += (double) array[j] * (double) array[j];
            }
        }

        assertUniformDistribution(sum, sqrSum);
    }

    /**
     * Checks that generating float arrays with negative length throws.
     */
    @Test
    void nextFloats_whenNegativeLength_throwsIllegalArgumentException() {
        final var randomizer = Randomizer.create();

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextFloats(-1));
    }

    /**
     * Checks that generated doubles follow a uniform distribution.
     */
    @Test
    void nextDouble_whenManySamples_returnsUniformDistribution() {
        final var randomizer = Randomizer.create();

        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            final var randomValue = randomizer.nextDouble();
            assertTrue(randomValue >= MIN_VALUE);
            assertTrue(randomValue < MAX_VALUE);

            sum += randomValue;
            sqrSum += randomValue * randomValue;
        }

        final var estimatedMeanValue = sum / (double) NUM_SAMPLES;
        final var estimatedVariance = (sqrSum - (double) NUM_SAMPLES * estimatedMeanValue * estimatedMeanValue) /
                ((double) NUM_SAMPLES - 1.0);

        // check correctness of results by checking against the expected mean
        // and variance of a uniform distribution
        assertEquals(MEAN_VALUE, estimatedMeanValue, estimatedMeanValue * RELATIVE_ERROR);
        assertEquals(VARIANCE, estimatedVariance, estimatedVariance * RELATIVE_ERROR);
    }

    /**
     * Checks that filling double arrays yields a uniform distribution.
     */
    @Test
    void fill_whenDoubleArray_fillsUniformDistribution() {
        final var randomizer = Randomizer.create();

        final var array = new double[LENGTH];

        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            randomizer.fill(array);

            for (var j = 0; j < LENGTH; j++) {
                assertTrue(array[j] >= MIN_VALUE);
                assertTrue(array[j] < MAX_VALUE);

                sum += array[j];
                sqrSum += array[j] * array[j];
            }
        }

        assertUniformDistribution(sum, sqrSum);
    }

    /**
     * Checks that generated double arrays follow a uniform distribution.
     */
    @Test
    void nextDoubles_whenValidLength_returnsUniformDistribution() {
        final var randomizer = Randomizer.create();

        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            final var array = randomizer.nextDoubles(LENGTH);

            for (var j = 0; j < LENGTH; j++) {
                assertTrue(array[j] >= MIN_VALUE);
                assertTrue(array[j] < MAX_VALUE);

                sum += array[j];
                sqrSum += array[j] * array[j];
            }
        }

        assertUniformDistribution(sum, sqrSum);
    }

    /**
     * Checks that generating double arrays with negative length throws.
     */
    @Test
    void nextDoubles_whenNegativeLength_throwsIllegalArgumentException() {
        final var randomizer = Randomizer.create();

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextDoubles(-1));
    }

    /**
     * Checks that every type creates a randomizer of that type with a default internal random.
     */
    @ParameterizedTest
    @EnumSource(RandomizerType.class)
    void create_whenAnyType_returnsRandomizerOfThatType(final RandomizerType type) {
        final var randomizer = Randomizer.create(type);

        assertDefaultInternalRandom(randomizer);
        assertEquals(type, randomizer.getType());
    }

    /**
     * Checks that every type creates a randomizer of that type with a secure internal random.
     */
    @ParameterizedTest
    @EnumSource(RandomizerType.class)
    void create_whenAnyTypeAndSecure_returnsSecureRandomizerOfThatType(final RandomizerType type) {
        final var randomizer = Randomizer.create(type, true);

        assertInstanceOf(SecureRandom.class, randomizer.getInternalRandom());
        assertEquals(type, randomizer.getType());
    }

    /**
     * Checks that every type creates a randomizer of that type using the provided internal random.
     */
    @ParameterizedTest
    @EnumSource(RandomizerType.class)
    void create_whenAnyTypeAndRandomProvided_usesProvidedRandom(final RandomizerType type) {
        final var random = new Random(SEED);

        final var randomizer = Randomizer.create(type, random);

        assertSame(random, randomizer.getInternalRandom());
        assertEquals(type, randomizer.getType());
    }

    /**
     * Checks that creating a randomizer of any type with a null random throws.
     */
    @ParameterizedTest
    @EnumSource(RandomizerType.class)
    void create_whenAnyTypeAndNullRandom_throwsNullPointerException(final RandomizerType type) {
        assertThrows(NullPointerException.class, () -> Randomizer.create(type, null));
    }

    /**
     * Checks that a null type creates a uniform randomizer with a default internal random.
     */
    @Test
    void create_whenNullType_returnsUniformRandomizer() {
        final var randomizer = Randomizer.create((RandomizerType) null);

        assertDefaultInternalRandom(randomizer);
        assertInstanceOf(UniformRandomizer.class, randomizer);
    }

    /**
     * Checks that a null type creates a uniform randomizer with a secure internal random.
     */
    @Test
    void create_whenNullTypeAndSecure_returnsSecureUniformRandomizer() {
        final var randomizer = Randomizer.create(null, true);

        assertInstanceOf(SecureRandom.class, randomizer.getInternalRandom());
        assertInstanceOf(UniformRandomizer.class, randomizer);
    }

    /**
     * Checks that a null type creates a uniform randomizer using the provided internal random.
     */
    @Test
    void create_whenNullTypeAndRandomProvided_returnsUniformRandomizer() {
        final var random = new Random(SEED);

        final var randomizer = Randomizer.create((RandomizerType) null, random);

        assertSame(random, randomizer.getInternalRandom());
        assertInstanceOf(UniformRandomizer.class, randomizer);
    }

    /**
     * Checks that creating a randomizer with a null type and a null random throws.
     */
    @Test
    void create_whenNullTypeAndNullRandom_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> Randomizer.create((RandomizerType) null, (Random) null));
    }

    private static void assertDefaultInternalRandom(final Randomizer randomizer) {
        if (Randomizer.USE_SECURE_RANDOM_BY_DEFAULT) {
            assertInstanceOf(SecureRandom.class, randomizer.getInternalRandom());
        } else {
            assertNotNull(randomizer.getInternalRandom());
        }
    }

    private static void assertUniformDistribution(final double sum, final double sqrSum) {
        final var estimatedMeanValue = sum / (double) (NUM_SAMPLES * LENGTH);
        final var estimatedVariance = (sqrSum - (double) (NUM_SAMPLES * LENGTH) *
                estimatedMeanValue * estimatedMeanValue) / ((double) (NUM_SAMPLES * LENGTH) - 1.0);

        // check correctness of results by checking against the expected mean and
        // variance of a uniform distribution
        assertEquals(estimatedMeanValue, MEAN_VALUE, estimatedMeanValue * RELATIVE_ERROR);
        assertEquals(estimatedVariance, VARIANCE, estimatedVariance * RELATIVE_ERROR);
    }
}
