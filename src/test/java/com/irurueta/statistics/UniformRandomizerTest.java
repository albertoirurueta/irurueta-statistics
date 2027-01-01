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

import java.security.SecureRandom;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link UniformRandomizer}.
 */
class UniformRandomizerTest {

    private static final long SEED = 12345L;

    private static final int NUM_SAMPLES = 1000000;
    private static final double RELATIVE_ERROR = 0.05;
    private static final double BIG_RELATIVE_ERROR = 0.7;
    private static final double ABSOLUTE_ERROR = 0.01;

    private static final int MIN_VALUE = 1;
    private static final int MAX_VALUE = 100;

    private static final int LENGTH = 100;

    /**
     * Seed of the randomizers used to test requests receiving a distribution.
     */
    private static final long DISTRIBUTION_SEED = 42L;

    /**
     * Lower limit of the distribution used in requests.
     */
    private static final double LOWER_LIMIT = -1.5;

    /**
     * Upper limit of the distribution used in requests.
     */
    private static final double UPPER_LIMIT = 3.5;

    /**
     * Median of the distribution used in requests, used as threshold of boolean values.
     */
    private static final double THRESHOLD = 1.0;

    /**
     * Number of single values requested with a distribution.
     */
    private static final int DISTRIBUTION_SAMPLES = 1000;

    /**
     * An invalid negative array length.
     */
    private static final int NEGATIVE_LENGTH = -1;

    /**
     * A missing distribution.
     */
    private static final UniformDist NO_DISTRIBUTION = null;

    /**
     * Checks that the default constructor creates an instance.
     */
    @Test
    void constructor_whenDefault_createsInstance() {
        final var randomizer = new UniformRandomizer();
        assertNotNull(randomizer);
    }

    /**
     * Checks that the constructor accepts a {@link Random} instance.
     */
    @Test
    void constructor_whenRandom_createsInstance() {
        final var randomizer = new UniformRandomizer(new Random());
        assertNotNull(randomizer);
    }

    /**
     * Checks that the constructor accepts a {@link SecureRandom} instance.
     */
    @Test
    void constructor_whenSecureRandom_createsInstance() {
        final var randomizer = new UniformRandomizer(new SecureRandom());
        assertNotNull(randomizer);
    }

    /**
     * Checks that the constructor rejects a null random instance.
     */
    @Test
    void constructor_whenNullRandom_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new UniformRandomizer(null));
    }

    /**
     * Checks that generated booleans follow the expected mean and variance.
     */
    @Test
    void nextBoolean_whenManySamples_returnsExpectedMeanAndVariance() {
        final var randomizer = new UniformRandomizer();

        final var meanValue = 0.5;
        final var variance = 1.0 / 12.0;

        // we assign false = 0.0 and true = 1.0
        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            final var randomValue = randomizer.nextBoolean() ? 1.0 : 0.0;

            sum += randomValue;
            sqrSum += randomValue * randomValue;
        }

        final var estimatedMeanValue = sum / (double) NUM_SAMPLES;
        final var estimatedVariance = (sqrSum - (double) NUM_SAMPLES * estimatedMeanValue * estimatedMeanValue) /
                ((double) NUM_SAMPLES - 1.0);

        // Check correctness of results.
        assertEquals(estimatedMeanValue, meanValue, estimatedMeanValue * RELATIVE_ERROR);
        assertEquals(estimatedVariance, variance, estimatedVariance * BIG_RELATIVE_ERROR);
    }

    /**
     * Checks that filling a boolean array produces equally probable true and false values.
     */
    @Test
    void fill_whenBooleanArray_returnsEquallyProbableValues() {
        final var randomizer = new UniformRandomizer();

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
     * Checks that generating boolean arrays produces equally probable true and false values.
     */
    @Test
    void nextBooleans_whenLength_returnsEquallyProbableValues() {
        final var randomizer = new UniformRandomizer();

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
     * Checks that nextInt returns the values produced by the seeded internal random.
     */
    @Test
    void nextInt_whenNoArguments_matchesInternalRandomSequence() {
        final var randomizer = new UniformRandomizer(new Random(SEED));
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
        final var randomizer = new UniformRandomizer(new Random(SEED));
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
    void nextInts_whenLength_matchesInternalRandomSequence() {
        final var randomizer = new UniformRandomizer(new Random(SEED));
        final var expected = new Random(SEED);

        final var array = randomizer.nextInts(LENGTH);

        for (var i = 0; i < LENGTH; i++) {
            assertEquals(expected.nextInt(), array[i]);
        }
    }

    /**
     * Checks that int values generated with a maximum value follow the expected mean and variance.
     */
    @Test
    void nextInt_whenMaxValue_returnsExpectedMeanAndVariance() {
        final var randomizer = new UniformRandomizer();

        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            final var randomValue = randomizer.nextInt(MAX_VALUE);
            assertTrue(randomValue >= 0);
            assertTrue(randomValue < MAX_VALUE);

            sum += randomValue;
            sqrSum += (double) randomValue * (double) randomValue;
        }

        // Check correctness of results by checking against the expected mean
        // and variance of a uniform distribution
        assertUniformStatistics(sum, sqrSum, NUM_SAMPLES, 0.0, MAX_VALUE);
    }

    /**
     * Checks that a negative maximum value is rejected when generating a int.
     */
    @Test
    void nextInt_whenNegativeMaxValue_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextInt(-MAX_VALUE));
    }

    /**
     * Checks that filling a int array with a maximum value follows the expected mean and variance.
     */
    @Test
    void fill_whenIntArrayAndMaxValue_returnsExpectedMeanAndVariance() {
        final var randomizer = new UniformRandomizer();

        final var array = new int[LENGTH];

        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            randomizer.fill(array, MAX_VALUE);

            for (var j = 0; j < LENGTH; j++) {
                assertTrue(array[j] >= 0);
                assertTrue(array[j] < MAX_VALUE);

                sum += array[j];
                sqrSum += (double) array[j] * (double) array[j];
            }
        }

        // Check correctness of results by checking against the expected mean
        // and variance of a uniform distribution
        assertUniformStatistics(sum, sqrSum, NUM_SAMPLES * LENGTH, 0.0, MAX_VALUE);
    }

    /**
     * Checks that a negative maximum value is rejected when filling a int array.
     */
    @Test
    void fill_whenIntArrayAndNegativeMaxValue_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        final var array = new int[LENGTH];

        assertThrows(IllegalArgumentException.class, () -> randomizer.fill(array, -MAX_VALUE));
    }

    /**
     * Checks that int arrays generated with a maximum value follow the expected mean and variance.
     */
    @Test
    void nextInts_whenMaxValue_returnsExpectedMeanAndVariance() {
        final var randomizer = new UniformRandomizer();

        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            final var array = randomizer.nextInts(LENGTH, MAX_VALUE);

            for (var j = 0; j < LENGTH; j++) {
                assertTrue(array[j] >= 0);
                assertTrue(array[j] < MAX_VALUE);

                sum += array[j];
                sqrSum += (double) array[j] * (double) array[j];
            }
        }

        // Check correctness of results by checking against the expected mean
        // and variance of a uniform distribution
        assertUniformStatistics(sum, sqrSum, NUM_SAMPLES * LENGTH, 0.0, MAX_VALUE);
    }

    /**
     * Checks that a negative maximum value is rejected when generating a int array.
     */
    @Test
    void nextInts_whenNegativeMaxValue_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextInts(LENGTH, -MAX_VALUE));
    }

    /**
     * Checks that a negative length is rejected when generating an int array with a maximum value.
     */
    @Test
    void nextInts_whenNegativeLength_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextInts(-LENGTH, MAX_VALUE));
    }

    /**
     * Checks that int values generated within a range follow the expected mean and variance.
     */
    @Test
    void nextInt_whenRange_returnsExpectedMeanAndVariance() {
        final var randomizer = new UniformRandomizer();

        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            final var randomValue = randomizer.nextInt(MIN_VALUE, MAX_VALUE);
            assertTrue(randomValue >= MIN_VALUE);
            assertTrue(randomValue < MAX_VALUE);

            sum += randomValue;
            sqrSum += (double) randomValue * (double) randomValue;
        }

        // Check correctness of results by checking against the expected mean
        // and variance of a uniform distribution
        assertUniformStatistics(sum, sqrSum, NUM_SAMPLES, MIN_VALUE, MAX_VALUE);
    }

    /**
     * Checks that an inverted range is rejected when generating a int.
     */
    @Test
    void nextInt_whenInvertedRange_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextInt(MAX_VALUE, MIN_VALUE));
    }

    /**
     * Checks that filling a int array within a range follows the expected mean and variance.
     */
    @Test
    void fill_whenIntArrayAndRange_returnsExpectedMeanAndVariance() {
        final var randomizer = new UniformRandomizer();

        final var array = new int[LENGTH];

        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            randomizer.fill(array, MIN_VALUE, MAX_VALUE);

            for (var j = 0; j < LENGTH; j++) {
                assertTrue(array[j] >= 0);
                assertTrue(array[j] < MAX_VALUE);

                sum += array[j];
                sqrSum += (double) array[j] * (double) array[j];
            }
        }

        // Check correctness of results by checking against the expected mean
        // and variance of a uniform distribution
        assertUniformStatistics(sum, sqrSum, NUM_SAMPLES * LENGTH, MIN_VALUE, MAX_VALUE);
    }

    /**
     * Checks that an inverted range is rejected when filling a int array.
     */
    @Test
    void fill_whenIntArrayAndInvertedRange_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        final var array = new int[LENGTH];

        assertThrows(IllegalArgumentException.class, () -> randomizer.fill(array, MAX_VALUE, MIN_VALUE));
    }

    /**
     * Checks that int arrays generated within a range follow the expected mean and variance.
     */
    @Test
    void nextInts_whenRange_returnsExpectedMeanAndVariance() {
        final var randomizer = new UniformRandomizer();

        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            final var array = randomizer.nextInts(LENGTH, MIN_VALUE, MAX_VALUE);

            for (var j = 0; j < LENGTH; j++) {
                assertTrue(array[j] >= 0);
                assertTrue(array[j] < MAX_VALUE);

                sum += array[j];
                sqrSum += (double) array[j] * (double) array[j];
            }
        }

        // Check correctness of results by checking against the expected mean
        // and variance of a uniform distribution
        assertUniformStatistics(sum, sqrSum, NUM_SAMPLES * LENGTH, MIN_VALUE, MAX_VALUE);
    }

    /**
     * Checks that an inverted range is rejected when generating a int array.
     */
    @Test
    void nextInts_whenInvertedRange_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextInts(LENGTH, MAX_VALUE, MIN_VALUE));
    }

    /**
     * Checks that nextLong returns the values produced by the seeded internal random.
     */
    @Test
    void nextLong_whenNoArguments_matchesInternalRandomSequence() {
        final var randomizer = new UniformRandomizer(new Random(SEED));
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
        final var randomizer = new UniformRandomizer(new Random(SEED));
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
    void nextLongs_whenLength_matchesInternalRandomSequence() {
        final var randomizer = new UniformRandomizer(new Random(SEED));
        final var expected = new Random(SEED);

        final var array = randomizer.nextLongs(LENGTH);

        for (var i = 0; i < LENGTH; i++) {
            assertEquals(expected.nextLong(), array[i]);
        }
    }

    /**
     * Checks that long values generated with a maximum value follow the expected mean and variance.
     */
    @Test
    void nextLong_whenMaxValue_returnsExpectedMeanAndVariance() {
        final var randomizer = new UniformRandomizer();

        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            final var randomValue = randomizer.nextLong(MAX_VALUE);
            assertTrue(randomValue >= 0);
            assertTrue(randomValue < MAX_VALUE);

            sum += (double) randomValue;
            sqrSum += (double) randomValue * (double) randomValue;
        }

        // Check correctness of results by checking against the expected mean
        // and variance of a uniform distribution
        assertUniformStatistics(sum, sqrSum, NUM_SAMPLES, 0.0, MAX_VALUE);
    }

    /**
     * Checks that a negative maximum value is rejected when generating a long.
     */
    @Test
    void nextLong_whenNegativeMaxValue_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextLong(-MAX_VALUE));
    }

    /**
     * Checks that filling a long array with a maximum value follows the expected mean and variance.
     */
    @Test
    void fill_whenLongArrayAndMaxValue_returnsExpectedMeanAndVariance() {
        final var randomizer = new UniformRandomizer();

        final var array = new long[LENGTH];

        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            randomizer.fill(array, MAX_VALUE);

            for (var j = 0; j < LENGTH; j++) {
                assertTrue(array[j] >= 0);
                assertTrue(array[j] < MAX_VALUE);

                sum += (double) array[j];
                sqrSum += (double) array[j] * (double) array[j];
            }
        }

        // Check correctness of results by checking against the expected mean
        // and variance of a uniform distribution
        assertUniformStatistics(sum, sqrSum, NUM_SAMPLES * LENGTH, 0.0, MAX_VALUE);
    }

    /**
     * Checks that a negative maximum value is rejected when filling a long array.
     */
    @Test
    void fill_whenLongArrayAndNegativeMaxValue_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        final var array = new long[LENGTH];

        assertThrows(IllegalArgumentException.class, () -> randomizer.fill(array, -MAX_VALUE));
    }

    /**
     * Checks that long arrays generated with a maximum value follow the expected mean and variance.
     */
    @Test
    void nextLongs_whenMaxValue_returnsExpectedMeanAndVariance() {
        final var randomizer = new UniformRandomizer();

        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            final var array = randomizer.nextLongs(LENGTH, MAX_VALUE);

            for (var j = 0; j < LENGTH; j++) {
                assertTrue(array[j] >= 0);
                assertTrue(array[j] < MAX_VALUE);

                sum += (double) array[j];
                sqrSum += (double) array[j] * (double) array[j];
            }
        }

        // Check correctness of results by checking against the expected mean
        // and variance of a uniform distribution
        assertUniformStatistics(sum, sqrSum, NUM_SAMPLES * LENGTH, 0.0, MAX_VALUE);
    }

    /**
     * Checks that a negative maximum value is rejected when generating a long array.
     */
    @Test
    void nextLongs_whenNegativeMaxValue_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextLongs(LENGTH, -MAX_VALUE));
    }

    /**
     * Checks that long values generated within a range follow the expected mean and variance.
     */
    @Test
    void nextLong_whenRange_returnsExpectedMeanAndVariance() {
        final var randomizer = new UniformRandomizer();

        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            final var randomValue = randomizer.nextLong(MIN_VALUE, MAX_VALUE);
            assertTrue(randomValue >= MIN_VALUE);
            assertTrue(randomValue < MAX_VALUE);

            sum += (double) randomValue;
            sqrSum += (double) randomValue * (double) randomValue;
        }

        // Check correctness of results by checking against the expected mean
        // and variance of a uniform distribution
        assertUniformStatistics(sum, sqrSum, NUM_SAMPLES, MIN_VALUE, MAX_VALUE);
    }

    /**
     * Checks that an inverted range is rejected when generating a long.
     */
    @Test
    void nextLong_whenInvertedRange_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextLong(MAX_VALUE, MIN_VALUE));
    }

    /**
     * Checks that filling a long array within a range follows the expected mean and variance.
     */
    @Test
    void fill_whenLongArrayAndRange_returnsExpectedMeanAndVariance() {
        final var randomizer = new UniformRandomizer();

        final var array = new long[LENGTH];

        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            randomizer.fill(array, MIN_VALUE, MAX_VALUE);

            for (var j = 0; j < LENGTH; j++) {
                assertTrue(array[j] >= 0);
                assertTrue(array[j] < MAX_VALUE);

                sum += (double) array[j];
                sqrSum += (double) array[j] * (double) array[j];
            }
        }

        // Check correctness of results by checking against the expected mean
        // and variance of a uniform distribution
        assertUniformStatistics(sum, sqrSum, NUM_SAMPLES * LENGTH, MIN_VALUE, MAX_VALUE);
    }

    /**
     * Checks that an inverted range is rejected when filling a long array.
     */
    @Test
    void fill_whenLongArrayAndInvertedRange_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        final var array = new long[LENGTH];

        assertThrows(IllegalArgumentException.class, () -> randomizer.fill(array, MAX_VALUE, MIN_VALUE));
    }

    /**
     * Checks that long arrays generated within a range follow the expected mean and variance.
     */
    @Test
    void nextLongs_whenRange_returnsExpectedMeanAndVariance() {
        final var randomizer = new UniformRandomizer();

        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            final var array = randomizer.nextLongs(LENGTH, MIN_VALUE, MAX_VALUE);

            for (var j = 0; j < LENGTH; j++) {
                assertTrue(array[j] >= 0);
                assertTrue(array[j] < MAX_VALUE);

                sum += (double) array[j];
                sqrSum += (double) array[j] * (double) array[j];
            }
        }

        // Check correctness of results by checking against the expected mean
        // and variance of a uniform distribution
        assertUniformStatistics(sum, sqrSum, NUM_SAMPLES * LENGTH, MIN_VALUE, MAX_VALUE);
    }

    /**
     * Checks that an inverted range is rejected when generating a long array.
     */
    @Test
    void nextLongs_whenInvertedRange_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextLongs(LENGTH, MAX_VALUE, MIN_VALUE));
    }

    /**
     * Checks that generated float values follow the expected mean and variance.
     */
    @Test
    void nextFloat_whenNoArguments_returnsExpectedMeanAndVariance() {
        final var randomizer = new UniformRandomizer();

        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            final var randomValue = randomizer.nextFloat();
            assertTrue(randomValue >= 0.0);
            assertTrue(randomValue < 1.0);

            sum += randomValue;
            sqrSum += (double) randomValue * (double) randomValue;
        }

        // Check correctness of results by checking against the expected mean
        // and variance of a uniform distribution
        assertUniformStatistics(sum, sqrSum, NUM_SAMPLES, 0.0, 1.0);
    }

    /**
     * Checks that filling a float array produces values within bounds.
     */
    @Test
    void fill_whenFloatArray_returnsValuesWithinBounds() {
        final var randomizer = new UniformRandomizer();

        final var array = new float[LENGTH];
        randomizer.fill(array);

        // check correctness
        for (var i = 0; i < LENGTH; i++) {
            assertTrue(array[i] < Float.MAX_VALUE && array[i] > -Float.MAX_VALUE);
        }
    }

    /**
     * Checks that generating a float array produces values within bounds.
     */
    @Test
    void nextFloats_whenLength_returnsValuesWithinBounds() {
        final var randomizer = new UniformRandomizer();

        final var array = randomizer.nextFloats(LENGTH);

        // check correctness
        for (var i = 0; i < LENGTH; i++) {
            assertTrue(array[i] < Float.MAX_VALUE && array[i] > -Float.MAX_VALUE);
        }
    }

    /**
     * Checks that float values generated with a maximum value follow the expected mean and variance.
     */
    @Test
    void nextFloat_whenMaxValue_returnsExpectedMeanAndVariance() {
        final var randomizer = new UniformRandomizer();

        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            final var randomValue = randomizer.nextFloat(MAX_VALUE);
            assertTrue(randomValue >= 0.0);
            assertTrue(randomValue < MAX_VALUE);

            sum += randomValue;
            sqrSum += (double) randomValue * (double) randomValue;
        }

        // Check correctness of results by checking against the expected mean
        // and variance of a uniform distribution
        assertUniformStatistics(sum, sqrSum, NUM_SAMPLES, 0.0, MAX_VALUE);
    }

    /**
     * Checks that a negative maximum value is rejected when generating a float.
     */
    @Test
    void nextFloat_whenNegativeMaxValue_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextFloat(-MAX_VALUE));
    }

    /**
     * Checks that filling a float array with a maximum value follows the expected mean and variance.
     */
    @Test
    void fill_whenFloatArrayAndMaxValue_returnsExpectedMeanAndVariance() {
        final var randomizer = new UniformRandomizer();

        final var array = new float[LENGTH];

        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            randomizer.fill(array, MAX_VALUE);

            for (var j = 0; j < LENGTH; j++) {
                assertTrue(array[j] >= 0);
                assertTrue(array[j] < MAX_VALUE);

                sum += array[j];
                sqrSum += (double) array[j] * (double) array[j];
            }
        }

        // Check correctness of results by checking against the expected mean
        // and variance of a uniform distribution
        assertUniformStatistics(sum, sqrSum, NUM_SAMPLES * LENGTH, 0.0, MAX_VALUE);
    }

    /**
     * Checks that a negative maximum value is rejected when filling a float array.
     */
    @Test
    void fill_whenFloatArrayAndNegativeMaxValue_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        final var array = new float[LENGTH];

        assertThrows(IllegalArgumentException.class, () -> randomizer.fill(array, -MAX_VALUE));
    }

    /**
     * Checks that float arrays generated with a maximum value follow the expected mean and variance.
     */
    @Test
    void nextFloats_whenMaxValue_returnsExpectedMeanAndVariance() {
        final var randomizer = new UniformRandomizer();

        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            final var array = randomizer.nextFloats(LENGTH, MAX_VALUE);

            for (var j = 0; j < LENGTH; j++) {
                assertTrue(array[j] >= 0);
                assertTrue(array[j] < MAX_VALUE);

                sum += array[j];
                sqrSum += (double) array[j] * (double) array[j];
            }
        }

        // Check correctness of results by checking against the expected mean
        // and variance of a uniform distribution
        assertUniformStatistics(sum, sqrSum, NUM_SAMPLES * LENGTH, 0.0, MAX_VALUE);
    }

    /**
     * Checks that a negative maximum value is rejected when generating a float array.
     */
    @Test
    void nextFloats_whenNegativeMaxValue_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextFloats(LENGTH, -MAX_VALUE));
    }

    /**
     * Checks that float values generated within a range follow the expected mean and variance.
     */
    @Test
    void nextFloat_whenRange_returnsExpectedMeanAndVariance() {
        final var randomizer = new UniformRandomizer();

        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            final var randomValue = randomizer.nextFloat(MIN_VALUE, MAX_VALUE);
            assertTrue(randomValue >= MIN_VALUE);
            assertTrue(randomValue < MAX_VALUE);

            sum += randomValue;
            sqrSum += (double) randomValue * (double) randomValue;
        }

        // Check correctness of results by checking against the expected mean
        // and variance of a uniform distribution
        assertUniformStatistics(sum, sqrSum, NUM_SAMPLES, MIN_VALUE, MAX_VALUE);
    }

    /**
     * Checks that an inverted range is rejected when generating a float.
     */
    @Test
    void nextFloat_whenInvertedRange_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextFloat(MAX_VALUE, MIN_VALUE));
    }

    /**
     * Checks that filling a float array within a range follows the expected mean and variance.
     */
    @Test
    void fill_whenFloatArrayAndRange_returnsExpectedMeanAndVariance() {
        final var randomizer = new UniformRandomizer();

        final var array = new float[LENGTH];

        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            randomizer.fill(array, MIN_VALUE, MAX_VALUE);

            for (var j = 0; j < LENGTH; j++) {
                assertTrue(array[j] >= 0);
                assertTrue(array[j] < MAX_VALUE);

                sum += array[j];
                sqrSum += (double) array[j] * (double) array[j];
            }
        }

        // Check correctness of results by checking against the expected mean
        // and variance of a uniform distribution
        assertUniformStatistics(sum, sqrSum, NUM_SAMPLES * LENGTH, MIN_VALUE, MAX_VALUE);
    }

    /**
     * Checks that an inverted range is rejected when filling a float array.
     */
    @Test
    void fill_whenFloatArrayAndInvertedRange_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        final var array = new float[LENGTH];

        assertThrows(IllegalArgumentException.class, () -> randomizer.fill(array, MAX_VALUE, MIN_VALUE));
    }

    /**
     * Checks that float arrays generated within a range follow the expected mean and variance.
     */
    @Test
    void nextFloats_whenRange_returnsExpectedMeanAndVariance() {
        final var randomizer = new UniformRandomizer();

        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            final var array = randomizer.nextFloats(LENGTH, MIN_VALUE, MAX_VALUE);

            for (var j = 0; j < LENGTH; j++) {
                assertTrue(array[j] >= 0);
                assertTrue(array[j] < MAX_VALUE);

                sum += array[j];
                sqrSum += (double) array[j] * (double) array[j];
            }
        }

        // Check correctness of results by checking against the expected mean
        // and variance of a uniform distribution
        assertUniformStatistics(sum, sqrSum, NUM_SAMPLES * LENGTH, MIN_VALUE, MAX_VALUE);
    }

    /**
     * Checks that an inverted range is rejected when generating a float array.
     */
    @Test
    void nextFloats_whenInvertedRange_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextFloats(LENGTH, MAX_VALUE, MIN_VALUE));
    }

    /**
     * Checks that generated double values follow the expected mean and variance.
     */
    @Test
    void nextDouble_whenNoArguments_returnsExpectedMeanAndVariance() {
        final var randomizer = new UniformRandomizer();

        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            final var randomValue = randomizer.nextDouble();
            assertTrue(randomValue >= 0.0);
            assertTrue(randomValue < 1.0);

            sum += randomValue;
            sqrSum += randomValue * randomValue;
        }

        // Check correctness of results by checking against the expected mean
        // and variance of a uniform distribution
        assertUniformStatistics(sum, sqrSum, NUM_SAMPLES, 0.0, 1.0);
    }

    /**
     * Checks that filling a double array produces values within bounds.
     */
    @Test
    void fill_whenDoubleArray_returnsValuesWithinBounds() {
        final var randomizer = new UniformRandomizer();

        final var array = new double[LENGTH];
        randomizer.fill(array);

        // check correctness
        for (var i = 0; i < LENGTH; i++) {
            assertTrue(array[i] < Double.MAX_VALUE && array[i] > -Double.MAX_VALUE);
        }
    }

    /**
     * Checks that generating a double array produces values within bounds.
     */
    @Test
    void nextDoubles_whenLength_returnsValuesWithinBounds() {
        final var randomizer = new UniformRandomizer();

        final var array = randomizer.nextDoubles(LENGTH);

        // check correctness
        for (var i = 0; i < LENGTH; i++) {
            assertTrue(array[i] < Float.MAX_VALUE && array[i] > -Float.MAX_VALUE);
        }
    }

    /**
     * Checks that double values generated with a maximum value follow the expected mean and variance.
     */
    @Test
    void nextDouble_whenMaxValue_returnsExpectedMeanAndVariance() {
        final var randomizer = new UniformRandomizer();

        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            final var randomValue = randomizer.nextDouble(MAX_VALUE);
            assertTrue(randomValue >= 0.0);
            assertTrue(randomValue < MAX_VALUE);

            sum += randomValue;
            sqrSum += randomValue * randomValue;
        }

        // Check correctness of results by checking against the expected mean
        // and variance of a uniform distribution
        assertUniformStatistics(sum, sqrSum, NUM_SAMPLES, 0.0, MAX_VALUE);
    }

    /**
     * Checks that a negative maximum value is rejected when generating a double.
     */
    @Test
    void nextDouble_whenNegativeMaxValue_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextDouble(-MAX_VALUE));
    }

    /**
     * Checks that filling a double array with a maximum value follows the expected mean and variance.
     */
    @Test
    void fill_whenDoubleArrayAndMaxValue_returnsExpectedMeanAndVariance() {
        final var randomizer = new UniformRandomizer();

        final var array = new double[LENGTH];

        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            randomizer.fill(array, MAX_VALUE);

            for (var j = 0; j < LENGTH; j++) {
                assertTrue(array[j] >= 0);
                assertTrue(array[j] < MAX_VALUE);

                sum += array[j];
                sqrSum += array[j] * array[j];
            }
        }

        // Check correctness of results by checking against the expected mean
        // and variance of a uniform distribution
        assertUniformStatistics(sum, sqrSum, NUM_SAMPLES * LENGTH, 0.0, MAX_VALUE);
    }

    /**
     * Checks that a negative maximum value is rejected when filling a double array.
     */
    @Test
    void fill_whenDoubleArrayAndNegativeMaxValue_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        final var array = new double[LENGTH];

        assertThrows(IllegalArgumentException.class, () -> randomizer.fill(array, -MAX_VALUE));
    }

    /**
     * Checks that double arrays generated with a maximum value follow the expected mean and variance.
     */
    @Test
    void nextDoubles_whenMaxValue_returnsExpectedMeanAndVariance() {
        final var randomizer = new UniformRandomizer();

        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            final var array = randomizer.nextDoubles(LENGTH, MAX_VALUE);

            for (var j = 0; j < LENGTH; j++) {
                assertTrue(array[j] >= 0);
                assertTrue(array[j] < MAX_VALUE);

                sum += array[j];
                sqrSum += array[j] * array[j];
            }
        }

        // Check correctness of results by checking against the expected mean
        // and variance of a uniform distribution
        assertUniformStatistics(sum, sqrSum, NUM_SAMPLES * LENGTH, 0.0, MAX_VALUE);
    }

    /**
     * Checks that a negative maximum value is rejected when generating a double array.
     */
    @Test
    void nextDoubles_whenNegativeMaxValue_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextDoubles(LENGTH, -MAX_VALUE));
    }

    /**
     * Checks that double values generated within a range follow the expected mean and variance.
     */
    @Test
    void nextDouble_whenRange_returnsExpectedMeanAndVariance() {
        final var randomizer = new UniformRandomizer();

        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            final var randomValue = randomizer.nextDouble(MIN_VALUE, MAX_VALUE);
            assertTrue(randomValue >= MIN_VALUE);
            assertTrue(randomValue < MAX_VALUE);

            sum += randomValue;
            sqrSum += randomValue * randomValue;
        }

        // Check correctness of results by checking against the expected mean
        // and variance of a uniform distribution
        assertUniformStatistics(sum, sqrSum, NUM_SAMPLES, MIN_VALUE, MAX_VALUE);
    }

    /**
     * Checks that an inverted range is rejected when generating a double.
     */
    @Test
    void nextDouble_whenInvertedRange_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextDouble(MAX_VALUE, MIN_VALUE));
    }

    /**
     * Checks that filling a double array within a range follows the expected mean and variance.
     */
    @Test
    void fill_whenDoubleArrayAndRange_returnsExpectedMeanAndVariance() {
        final var randomizer = new UniformRandomizer();

        final var array = new double[LENGTH];

        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            randomizer.fill(array, MIN_VALUE, MAX_VALUE);

            for (var j = 0; j < LENGTH; j++) {
                assertTrue(array[j] >= 0);
                assertTrue(array[j] < MAX_VALUE);

                sum += array[j];
                sqrSum += array[j] * array[j];
            }
        }

        // Check correctness of results by checking against the expected mean
        // and variance of a uniform distribution
        assertUniformStatistics(sum, sqrSum, NUM_SAMPLES * LENGTH, MIN_VALUE, MAX_VALUE);
    }

    /**
     * Checks that an inverted range is rejected when filling a double array.
     */
    @Test
    void fill_whenDoubleArrayAndInvertedRange_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        final var array = new double[LENGTH];

        assertThrows(IllegalArgumentException.class, () -> randomizer.fill(array, MAX_VALUE, MIN_VALUE));
    }

    /**
     * Checks that double arrays generated within a range follow the expected mean and variance.
     */
    @Test
    void nextDoubles_whenRange_returnsExpectedMeanAndVariance() {
        final var randomizer = new UniformRandomizer();

        var sum = 0.0;
        var sqrSum = 0.0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            final var array = randomizer.nextDoubles(LENGTH, MIN_VALUE, MAX_VALUE);

            for (var j = 0; j < LENGTH; j++) {
                assertTrue(array[j] >= 0);
                assertTrue(array[j] < MAX_VALUE);

                sum += array[j];
                sqrSum += array[j] * array[j];
            }
        }

        // Check correctness of results by checking against the expected mean
        // and variance of a uniform distribution
        assertUniformStatistics(sum, sqrSum, NUM_SAMPLES * LENGTH, MIN_VALUE, MAX_VALUE);
    }

    /**
     * Checks that an inverted range is rejected when generating a double array.
     */
    @Test
    void nextDoubles_whenInvertedRange_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextDoubles(LENGTH, MAX_VALUE, MIN_VALUE));
    }

    /**
     * Checks that the randomizer reports the uniform type.
     */
    @Test
    void getType_whenUniformRandomizer_returnsUniformType() {
        final var randomizer = new UniformRandomizer();
        assertEquals(RandomizerType.UNIFORM_RANDOMIZER, randomizer.getType());
    }

    /**
     * Checks that the internal random provided at construction is returned.
     */
    @Test
    void getInternalRandom_whenConstructedWithRandom_returnsSameInstance() {
        final var random = new Random();
        final var randomizer = new UniformRandomizer(random);

        assertSame(random, randomizer.getInternalRandom());
    }

    /**
     * Checks that the internal random can be replaced.
     */
    @Test
    void setInternalRandom_whenSecureRandom_replacesInstance() {
        final var randomizer = new UniformRandomizer(new Random());

        // set new random
        final var random = new SecureRandom();
        randomizer.setInternalRandom(random);

        // check correctness
        assertSame(random, randomizer.getInternalRandom());
    }

    /**
     * Checks that a null internal random is rejected.
     */
    @Test
    void setInternalRandom_whenNull_throwsNullPointerException() {
        final var randomizer = new UniformRandomizer(new Random());

        assertThrows(NullPointerException.class, () -> randomizer.setInternalRandom(null));
    }

    /**
     * Checks that a seed can be set.
     */
    @Test
    void setSeed_whenSeed_setsSeed() {
        final var randomizer = new UniformRandomizer(new Random());

        assertNotNull(randomizer);

        final var seed = 0;
        randomizer.setSeed(seed);
    }

    /**
     * Checks that nextDouble with a distribution returns the value for its limits.
     */
    @Test
    void nextDouble_whenDistribution_returnsValueForLimits() {
        final var randomizer = new UniformRandomizer(new Random(DISTRIBUTION_SEED));
        final var expected = new UniformRandomizer(new Random(DISTRIBUTION_SEED));
        final var distribution = new UniformDist(LOWER_LIMIT, UPPER_LIMIT);

        for (var i = 0; i < DISTRIBUTION_SAMPLES; i++) {
            assertEquals(expected.nextDouble(LOWER_LIMIT, UPPER_LIMIT),
                    randomizer.nextDouble(distribution), 0.0);
        }
    }

    /**
     * Checks that nextInt with a distribution returns the truncated value for its limits.
     */
    @Test
    void nextInt_whenDistribution_returnsTruncatedValue() {
        final var randomizer = new UniformRandomizer(new Random(DISTRIBUTION_SEED));
        final var expected = new UniformRandomizer(new Random(DISTRIBUTION_SEED));
        final var distribution = new UniformDist(LOWER_LIMIT, UPPER_LIMIT);

        for (var i = 0; i < DISTRIBUTION_SAMPLES; i++) {
            assertEquals((int) expected.nextDouble(LOWER_LIMIT, UPPER_LIMIT),
                    randomizer.nextInt(distribution));
        }
    }

    /**
     * Checks that nextLong with a distribution returns the truncated value for its limits.
     */
    @Test
    void nextLong_whenDistribution_returnsTruncatedValue() {
        final var randomizer = new UniformRandomizer(new Random(DISTRIBUTION_SEED));
        final var expected = new UniformRandomizer(new Random(DISTRIBUTION_SEED));
        final var distribution = new UniformDist(LOWER_LIMIT, UPPER_LIMIT);

        for (var i = 0; i < DISTRIBUTION_SAMPLES; i++) {
            assertEquals((long) expected.nextDouble(LOWER_LIMIT, UPPER_LIMIT),
                    randomizer.nextLong(distribution));
        }
    }

    /**
     * Checks that nextFloat with a distribution returns the value for its limits cast to float.
     */
    @Test
    void nextFloat_whenDistribution_returnsCastValue() {
        final var randomizer = new UniformRandomizer(new Random(DISTRIBUTION_SEED));
        final var expected = new UniformRandomizer(new Random(DISTRIBUTION_SEED));
        final var distribution = new UniformDist(LOWER_LIMIT, UPPER_LIMIT);

        for (var i = 0; i < DISTRIBUTION_SAMPLES; i++) {
            assertEquals((float) expected.nextDouble(LOWER_LIMIT, UPPER_LIMIT),
                    randomizer.nextFloat(distribution), 0.0f);
        }
    }

    /**
     * Checks that nextBoolean with a distribution returns whether the value for its limits is below the threshold.
     */
    @Test
    void nextBoolean_whenDistribution_comparesValueWithThreshold() {
        final var randomizer = new UniformRandomizer(new Random(DISTRIBUTION_SEED));
        final var expected = new UniformRandomizer(new Random(DISTRIBUTION_SEED));
        final var distribution = new UniformDist(LOWER_LIMIT, UPPER_LIMIT);

        for (var i = 0; i < DISTRIBUTION_SAMPLES; i++) {
            assertEquals(expected.nextDouble(LOWER_LIMIT, UPPER_LIMIT) < THRESHOLD,
                    randomizer.nextBoolean(THRESHOLD, distribution));
        }
    }

    /**
     * Checks that filling a double array with a distribution gives the values derived from those for its limits.
     */
    @Test
    void fill_whenDoubleArrayAndDistribution_returnsDerivedValues() {
        final var randomizer = new UniformRandomizer(new Random(DISTRIBUTION_SEED));
        final var expected = new UniformRandomizer(new Random(DISTRIBUTION_SEED));
        final var distribution = new UniformDist(LOWER_LIMIT, UPPER_LIMIT);

        final var array = new double[LENGTH];
        randomizer.fill(array, distribution);

        for (final var value : array) {
            assertEquals(expected.nextDouble(LOWER_LIMIT, UPPER_LIMIT), value, 0.0);
        }
    }

    /**
     * Checks that nextDoubles with a distribution returns the values derived from those for its limits.
     */
    @Test
    void nextDoubles_whenDistribution_returnsDerivedValues() {
        final var randomizer = new UniformRandomizer(new Random(DISTRIBUTION_SEED));
        final var expected = new UniformRandomizer(new Random(DISTRIBUTION_SEED));
        final var distribution = new UniformDist(LOWER_LIMIT, UPPER_LIMIT);

        final var array = randomizer.nextDoubles(LENGTH, distribution);

        assertEquals(LENGTH, array.length);
        for (final var value : array) {
            assertEquals(expected.nextDouble(LOWER_LIMIT, UPPER_LIMIT), value, 0.0);
        }
    }

    /**
     * Checks that filling a int array with a distribution gives the values derived from those for its limits.
     */
    @Test
    void fill_whenIntArrayAndDistribution_returnsDerivedValues() {
        final var randomizer = new UniformRandomizer(new Random(DISTRIBUTION_SEED));
        final var expected = new UniformRandomizer(new Random(DISTRIBUTION_SEED));
        final var distribution = new UniformDist(LOWER_LIMIT, UPPER_LIMIT);

        final var array = new int[LENGTH];
        randomizer.fill(array, distribution);

        for (final var value : array) {
            assertEquals((int) expected.nextDouble(LOWER_LIMIT, UPPER_LIMIT), value);
        }
    }

    /**
     * Checks that nextInts with a distribution returns the values derived from those for its limits.
     */
    @Test
    void nextInts_whenDistribution_returnsDerivedValues() {
        final var randomizer = new UniformRandomizer(new Random(DISTRIBUTION_SEED));
        final var expected = new UniformRandomizer(new Random(DISTRIBUTION_SEED));
        final var distribution = new UniformDist(LOWER_LIMIT, UPPER_LIMIT);

        final var array = randomizer.nextInts(LENGTH, distribution);

        assertEquals(LENGTH, array.length);
        for (final var value : array) {
            assertEquals((int) expected.nextDouble(LOWER_LIMIT, UPPER_LIMIT), value);
        }
    }

    /**
     * Checks that filling a long array with a distribution gives the values derived from those for its limits.
     */
    @Test
    void fill_whenLongArrayAndDistribution_returnsDerivedValues() {
        final var randomizer = new UniformRandomizer(new Random(DISTRIBUTION_SEED));
        final var expected = new UniformRandomizer(new Random(DISTRIBUTION_SEED));
        final var distribution = new UniformDist(LOWER_LIMIT, UPPER_LIMIT);

        final var array = new long[LENGTH];
        randomizer.fill(array, distribution);

        for (final var value : array) {
            assertEquals((long) expected.nextDouble(LOWER_LIMIT, UPPER_LIMIT), value);
        }
    }

    /**
     * Checks that nextLongs with a distribution returns the values derived from those for its limits.
     */
    @Test
    void nextLongs_whenDistribution_returnsDerivedValues() {
        final var randomizer = new UniformRandomizer(new Random(DISTRIBUTION_SEED));
        final var expected = new UniformRandomizer(new Random(DISTRIBUTION_SEED));
        final var distribution = new UniformDist(LOWER_LIMIT, UPPER_LIMIT);

        final var array = randomizer.nextLongs(LENGTH, distribution);

        assertEquals(LENGTH, array.length);
        for (final var value : array) {
            assertEquals((long) expected.nextDouble(LOWER_LIMIT, UPPER_LIMIT), value);
        }
    }

    /**
     * Checks that filling a float array with a distribution gives the values derived from those for its limits.
     */
    @Test
    void fill_whenFloatArrayAndDistribution_returnsDerivedValues() {
        final var randomizer = new UniformRandomizer(new Random(DISTRIBUTION_SEED));
        final var expected = new UniformRandomizer(new Random(DISTRIBUTION_SEED));
        final var distribution = new UniformDist(LOWER_LIMIT, UPPER_LIMIT);

        final var array = new float[LENGTH];
        randomizer.fill(array, distribution);

        for (final var value : array) {
            assertEquals((float) expected.nextDouble(LOWER_LIMIT, UPPER_LIMIT), value, 0.0f);
        }
    }

    /**
     * Checks that nextFloats with a distribution returns the values derived from those for its limits.
     */
    @Test
    void nextFloats_whenDistribution_returnsDerivedValues() {
        final var randomizer = new UniformRandomizer(new Random(DISTRIBUTION_SEED));
        final var expected = new UniformRandomizer(new Random(DISTRIBUTION_SEED));
        final var distribution = new UniformDist(LOWER_LIMIT, UPPER_LIMIT);

        final var array = randomizer.nextFloats(LENGTH, distribution);

        assertEquals(LENGTH, array.length);
        for (final var value : array) {
            assertEquals((float) expected.nextDouble(LOWER_LIMIT, UPPER_LIMIT), value, 0.0f);
        }
    }

    /**
     * Checks that filling a boolean array with a distribution gives the values derived from those for its limits.
     */
    @Test
    void fill_whenBooleanArrayAndDistribution_returnsDerivedValues() {
        final var randomizer = new UniformRandomizer(new Random(DISTRIBUTION_SEED));
        final var expected = new UniformRandomizer(new Random(DISTRIBUTION_SEED));
        final var distribution = new UniformDist(LOWER_LIMIT, UPPER_LIMIT);

        final var array = new boolean[LENGTH];
        randomizer.fill(array, THRESHOLD, distribution);

        for (final var value : array) {
            assertEquals(expected.nextDouble(LOWER_LIMIT, UPPER_LIMIT) < THRESHOLD, value);
        }
    }

    /**
     * Checks that nextBooleans with a distribution returns the values derived from those for its limits.
     */
    @Test
    void nextBooleans_whenDistribution_returnsDerivedValues() {
        final var randomizer = new UniformRandomizer(new Random(DISTRIBUTION_SEED));
        final var expected = new UniformRandomizer(new Random(DISTRIBUTION_SEED));
        final var distribution = new UniformDist(LOWER_LIMIT, UPPER_LIMIT);

        final var array = randomizer.nextBooleans(LENGTH, THRESHOLD, distribution);

        assertEquals(LENGTH, array.length);
        for (final var value : array) {
            assertEquals(expected.nextDouble(LOWER_LIMIT, UPPER_LIMIT) < THRESHOLD, value);
        }
    }

    /**
     * Checks that values generated with a distribution belong to its range.
     */
    @Test
    void nextDouble_whenManySamplesOfDistribution_returnsValuesInRange() {
        final var randomizer = new UniformRandomizer(new Random(DISTRIBUTION_SEED));
        final var distribution = new UniformDist(LOWER_LIMIT, UPPER_LIMIT);

        for (var i = 0; i < DISTRIBUTION_SAMPLES; i++) {
            final var value = randomizer.nextDouble(distribution);

            assertTrue(value >= LOWER_LIMIT);
            assertTrue(value < UPPER_LIMIT);
        }
    }

    /**
     * Checks that nextDouble rejects a null distribution.
     */
    @Test
    void nextDouble_whenNullDistribution_throwsNullPointerException() {
        final var randomizer = new UniformRandomizer();

        assertThrows(NullPointerException.class, () -> randomizer.nextDouble(NO_DISTRIBUTION));
    }

    /**
     * Checks that nextInt rejects a null distribution.
     */
    @Test
    void nextInt_whenNullDistribution_throwsNullPointerException() {
        final var randomizer = new UniformRandomizer();

        assertThrows(NullPointerException.class, () -> randomizer.nextInt(NO_DISTRIBUTION));
    }

    /**
     * Checks that nextLong rejects a null distribution.
     */
    @Test
    void nextLong_whenNullDistribution_throwsNullPointerException() {
        final var randomizer = new UniformRandomizer();

        assertThrows(NullPointerException.class, () -> randomizer.nextLong(NO_DISTRIBUTION));
    }

    /**
     * Checks that nextFloat rejects a null distribution.
     */
    @Test
    void nextFloat_whenNullDistribution_throwsNullPointerException() {
        final var randomizer = new UniformRandomizer();

        assertThrows(NullPointerException.class, () -> randomizer.nextFloat(NO_DISTRIBUTION));
    }

    /**
     * Checks that nextBoolean rejects a null distribution.
     */
    @Test
    void nextBoolean_whenNullDistribution_throwsNullPointerException() {
        final var randomizer = new UniformRandomizer();

        assertThrows(NullPointerException.class, () -> randomizer.nextBoolean(THRESHOLD, NO_DISTRIBUTION));
    }

    /**
     * Checks that nextDoubles rejects a null distribution.
     */
    @Test
    void nextDoubles_whenNullDistribution_throwsNullPointerException() {
        final var randomizer = new UniformRandomizer();

        assertThrows(NullPointerException.class, () -> randomizer.nextDoubles(LENGTH, NO_DISTRIBUTION));
    }

    /**
     * Checks that nextInts rejects a null distribution.
     */
    @Test
    void nextInts_whenNullDistribution_throwsNullPointerException() {
        final var randomizer = new UniformRandomizer();

        assertThrows(NullPointerException.class, () -> randomizer.nextInts(LENGTH, NO_DISTRIBUTION));
    }

    /**
     * Checks that nextLongs rejects a null distribution.
     */
    @Test
    void nextLongs_whenNullDistribution_throwsNullPointerException() {
        final var randomizer = new UniformRandomizer();

        assertThrows(NullPointerException.class, () -> randomizer.nextLongs(LENGTH, NO_DISTRIBUTION));
    }

    /**
     * Checks that nextFloats rejects a null distribution.
     */
    @Test
    void nextFloats_whenNullDistribution_throwsNullPointerException() {
        final var randomizer = new UniformRandomizer();

        assertThrows(NullPointerException.class, () -> randomizer.nextFloats(LENGTH, NO_DISTRIBUTION));
    }

    /**
     * Checks that nextBooleans rejects a null distribution.
     */
    @Test
    void nextBooleans_whenNullDistribution_throwsNullPointerException() {
        final var randomizer = new UniformRandomizer();

        assertThrows(NullPointerException.class, () -> randomizer.nextBooleans(LENGTH, THRESHOLD, NO_DISTRIBUTION));
    }

    /**
     * Checks that filling an empty double array rejects a null distribution.
     */
    @Test
    void fill_whenEmptyDoubleArrayAndNullDistribution_throwsNullPointerException() {
        final var randomizer = new UniformRandomizer();

        final var array = new double[0];

        assertThrows(NullPointerException.class, () -> randomizer.fill(array, NO_DISTRIBUTION));
    }

    /**
     * Checks that filling an empty int array rejects a null distribution.
     */
    @Test
    void fill_whenEmptyIntArrayAndNullDistribution_throwsNullPointerException() {
        final var randomizer = new UniformRandomizer();

        final var array = new int[0];

        assertThrows(NullPointerException.class, () -> randomizer.fill(array, NO_DISTRIBUTION));
    }

    /**
     * Checks that filling an empty long array rejects a null distribution.
     */
    @Test
    void fill_whenEmptyLongArrayAndNullDistribution_throwsNullPointerException() {
        final var randomizer = new UniformRandomizer();

        final var array = new long[0];

        assertThrows(NullPointerException.class, () -> randomizer.fill(array, NO_DISTRIBUTION));
    }

    /**
     * Checks that filling an empty float array rejects a null distribution.
     */
    @Test
    void fill_whenEmptyFloatArrayAndNullDistribution_throwsNullPointerException() {
        final var randomizer = new UniformRandomizer();

        final var array = new float[0];

        assertThrows(NullPointerException.class, () -> randomizer.fill(array, NO_DISTRIBUTION));
    }

    /**
     * Checks that filling an empty boolean array rejects a null distribution.
     */
    @Test
    void fill_whenEmptyBooleanArrayAndNullDistribution_throwsNullPointerException() {
        final var randomizer = new UniformRandomizer();

        final var array = new boolean[0];

        assertThrows(NullPointerException.class, () -> randomizer.fill(array, THRESHOLD, NO_DISTRIBUTION));
    }

    /**
     * Checks that nextDoubles checks the distribution before the length.
     */
    @Test
    void nextDoubles_whenNullDistributionAndZeroLength_throwsNullPointerException() {
        final var randomizer = new UniformRandomizer();

        assertThrows(NullPointerException.class, () -> randomizer.nextDoubles(0, NO_DISTRIBUTION));
    }

    /**
     * Checks that nextDoubles with a distribution rejects a zero length.
     */
    @Test
    void nextDoubles_whenZeroLengthAndDistribution_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        final var distribution = new UniformDist(LOWER_LIMIT, UPPER_LIMIT);

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextDoubles(0, distribution));
    }

    /**
     * Checks that nextDoubles with a distribution rejects a negative length.
     */
    @Test
    void nextDoubles_whenNegativeLengthAndDistribution_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        final var distribution = new UniformDist(LOWER_LIMIT, UPPER_LIMIT);

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextDoubles(NEGATIVE_LENGTH, distribution));
    }

    /**
     * Checks that nextInts checks the distribution before the length.
     */
    @Test
    void nextInts_whenNullDistributionAndZeroLength_throwsNullPointerException() {
        final var randomizer = new UniformRandomizer();

        assertThrows(NullPointerException.class, () -> randomizer.nextInts(0, NO_DISTRIBUTION));
    }

    /**
     * Checks that nextInts with a distribution rejects a zero length.
     */
    @Test
    void nextInts_whenZeroLengthAndDistribution_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        final var distribution = new UniformDist(LOWER_LIMIT, UPPER_LIMIT);

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextInts(0, distribution));
    }

    /**
     * Checks that nextInts with a distribution rejects a negative length.
     */
    @Test
    void nextInts_whenNegativeLengthAndDistribution_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        final var distribution = new UniformDist(LOWER_LIMIT, UPPER_LIMIT);

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextInts(NEGATIVE_LENGTH, distribution));
    }

    /**
     * Checks that nextLongs checks the distribution before the length.
     */
    @Test
    void nextLongs_whenNullDistributionAndZeroLength_throwsNullPointerException() {
        final var randomizer = new UniformRandomizer();

        assertThrows(NullPointerException.class, () -> randomizer.nextLongs(0, NO_DISTRIBUTION));
    }

    /**
     * Checks that nextLongs with a distribution rejects a zero length.
     */
    @Test
    void nextLongs_whenZeroLengthAndDistribution_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        final var distribution = new UniformDist(LOWER_LIMIT, UPPER_LIMIT);

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextLongs(0, distribution));
    }

    /**
     * Checks that nextLongs with a distribution rejects a negative length.
     */
    @Test
    void nextLongs_whenNegativeLengthAndDistribution_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        final var distribution = new UniformDist(LOWER_LIMIT, UPPER_LIMIT);

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextLongs(NEGATIVE_LENGTH, distribution));
    }

    /**
     * Checks that nextFloats checks the distribution before the length.
     */
    @Test
    void nextFloats_whenNullDistributionAndZeroLength_throwsNullPointerException() {
        final var randomizer = new UniformRandomizer();

        assertThrows(NullPointerException.class, () -> randomizer.nextFloats(0, NO_DISTRIBUTION));
    }

    /**
     * Checks that nextFloats with a distribution rejects a zero length.
     */
    @Test
    void nextFloats_whenZeroLengthAndDistribution_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        final var distribution = new UniformDist(LOWER_LIMIT, UPPER_LIMIT);

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextFloats(0, distribution));
    }

    /**
     * Checks that nextFloats with a distribution rejects a negative length.
     */
    @Test
    void nextFloats_whenNegativeLengthAndDistribution_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        final var distribution = new UniformDist(LOWER_LIMIT, UPPER_LIMIT);

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextFloats(NEGATIVE_LENGTH, distribution));
    }

    /**
     * Checks that nextBooleans checks the distribution before the length.
     */
    @Test
    void nextBooleans_whenNullDistributionAndZeroLength_throwsNullPointerException() {
        final var randomizer = new UniformRandomizer();

        assertThrows(NullPointerException.class, () -> randomizer.nextBooleans(0, THRESHOLD, NO_DISTRIBUTION));
    }

    /**
     * Checks that nextBooleans with a distribution rejects a zero length.
     */
    @Test
    void nextBooleans_whenZeroLengthAndDistribution_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        final var distribution = new UniformDist(LOWER_LIMIT, UPPER_LIMIT);

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextBooleans(0, THRESHOLD, distribution));
    }

    /**
     * Checks that nextBooleans with a distribution rejects a negative length.
     */
    @Test
    void nextBooleans_whenNegativeLengthAndDistribution_throwsIllegalArgumentException() {
        final var randomizer = new UniformRandomizer();

        final var distribution = new UniformDist(LOWER_LIMIT, UPPER_LIMIT);

        assertThrows(IllegalArgumentException.class,
                () -> randomizer.nextBooleans(NEGATIVE_LENGTH, THRESHOLD, distribution));
    }

    private static void assertUniformStatistics(final double sum, final double sqrSum, final int count,
                                                final double minValue, final double maxValue) {
        final var meanValue = 0.5 * (minValue + maxValue);
        final var variance = (maxValue - minValue) * (maxValue - minValue) / 12.0;

        final var estimatedMeanValue = sum / (double) count;
        final var estimatedVariance = (sqrSum - (double) count * estimatedMeanValue * estimatedMeanValue) /
                ((double) count - 1.0);

        assertEquals(estimatedMeanValue, meanValue, estimatedMeanValue * RELATIVE_ERROR);
        assertEquals(estimatedVariance, variance, estimatedVariance * RELATIVE_ERROR);
    }
}
