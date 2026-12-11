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

/**
 * Unit tests for {@link GaussianRandomizer}.
 */
class GaussianRandomizerTest {

    private static final int NUM_SAMPLES = 1000000;
    private static final double RELATIVE_ERROR = 0.07;
    private static final double ABSOLUTE_ERROR = 0.01;

    private static final double MEAN = 5;
    private static final double STANDARD_DEVIATION = 100.0;

    private static final int LENGTH = 100;

    /**
     * Probability of generating true when the threshold is one standard deviation above the mean.
     */
    private static final double PROB_TRUE = 0.8413;

    /**
     * Checks that the default constructor uses default mean and standard deviation.
     */
    @Test
    void constructor_whenNoArguments_usesDefaultParameters() {
        final var randomizer = new GaussianRandomizer();
        assertNotNull(randomizer);
        assertEquals(GaussianRandomizer.DEFAULT_MEAN, randomizer.getMean(), 0.0);
        assertEquals(GaussianRandomizer.DEFAULT_STANDARD_DEVIATION, randomizer.getStandardDeviation(), 0.0);
    }

    /**
     * Checks that the constructor with mean and standard deviation stores both values.
     */
    @Test
    void constructor_whenMeanAndStandardDeviation_setsParameters() {
        final var randomizer = new GaussianRandomizer(MEAN, STANDARD_DEVIATION);
        assertNotNull(randomizer);
        assertEquals(MEAN, randomizer.getMean(), 0.0);
        assertEquals(STANDARD_DEVIATION, randomizer.getStandardDeviation(), 0.0);
    }

    /**
     * Checks that the constructor with a {@link Random} uses default mean and standard deviation.
     */
    @Test
    void constructor_whenRandom_usesDefaultParameters() {
        final var randomizer = new GaussianRandomizer(new Random());
        assertNotNull(randomizer);
        assertEquals(GaussianRandomizer.DEFAULT_MEAN, randomizer.getMean(), 0.0);
        assertEquals(GaussianRandomizer.DEFAULT_STANDARD_DEVIATION, randomizer.getStandardDeviation(), 0.0);
    }

    /**
     * Checks that the constructor with a {@link SecureRandom} uses default mean and standard deviation.
     */
    @Test
    void constructor_whenSecureRandom_usesDefaultParameters() {
        final var randomizer = new GaussianRandomizer(new SecureRandom());
        assertNotNull(randomizer);
        assertEquals(GaussianRandomizer.DEFAULT_MEAN, randomizer.getMean(), 0.0);
        assertEquals(GaussianRandomizer.DEFAULT_STANDARD_DEVIATION, randomizer.getStandardDeviation(), 0.0);
    }

    /**
     * Checks that the constructor with a null random throws {@link NullPointerException}.
     */
    @Test
    void constructor_whenNullRandom_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new GaussianRandomizer(null));
    }

    /**
     * Checks that the constructor with random, mean and standard deviation stores both values.
     */
    @Test
    void constructor_whenRandomMeanAndStandardDeviation_setsParameters() {
        final var randomizer = new GaussianRandomizer(new Random(), MEAN, STANDARD_DEVIATION);
        assertNotNull(randomizer);
        assertEquals(MEAN, randomizer.getMean(), 0.0);
        assertEquals(STANDARD_DEVIATION, randomizer.getStandardDeviation(), 0.0);
    }

    /**
     * Checks that a negative standard deviation throws {@link IllegalArgumentException}.
     */
    @Test
    void constructor_whenNegativeStandardDeviation_throwsIllegalArgumentException() {
        final var random = new Random();
        assertThrows(IllegalArgumentException.class, () -> new GaussianRandomizer(random, MEAN,
                -STANDARD_DEVIATION));
        assertThrows(IllegalArgumentException.class, () -> new GaussianRandomizer(random, MEAN,
                -STANDARD_DEVIATION));
    }

    /**
     * Checks that the default mean is returned for a new randomizer.
     */
    @Test
    void getMean_whenDefault_returnsDefaultMean() {
        final var randomizer = new GaussianRandomizer();

        assertEquals(GaussianRandomizer.DEFAULT_MEAN, randomizer.getMean(), 0.0);
    }

    /**
     * Checks that a new mean is stored.
     */
    @Test
    void setMean_whenValid_updatesMean() {
        final var randomizer = new GaussianRandomizer();

        randomizer.setMean(MEAN);

        assertEquals(MEAN, randomizer.getMean(), 0.0);
    }

    /**
     * Checks that the default standard deviation is returned for a new randomizer.
     */
    @Test
    void getStandardDeviation_whenDefault_returnsDefaultStandardDeviation() {
        final var randomizer = new GaussianRandomizer();

        assertEquals(GaussianRandomizer.DEFAULT_STANDARD_DEVIATION, randomizer.getStandardDeviation(), 0.0);
    }

    /**
     * Checks that a new standard deviation is stored.
     */
    @Test
    void setStandardDeviation_whenValid_updatesStandardDeviation() {
        final var randomizer = new GaussianRandomizer();

        randomizer.setStandardDeviation(STANDARD_DEVIATION);

        assertEquals(STANDARD_DEVIATION, randomizer.getStandardDeviation(), 0.0);
    }

    /**
     * Checks that a negative standard deviation throws {@link IllegalArgumentException}.
     */
    @Test
    void setStandardDeviation_whenNegative_throwsIllegalArgumentException() {
        final var randomizer = new GaussianRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.setStandardDeviation(-STANDARD_DEVIATION));
    }

    /**
     * Checks that true and false are equally probable without a threshold.
     */
    @Test
    void nextBoolean_whenNoThreshold_generatesEquallyProbableValues() {
        final var randomizer = new GaussianRandomizer(MEAN, STANDARD_DEVIATION);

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
     * Checks that true and false frequencies match the gaussian distribution for a given threshold.
     */
    @Test
    void nextBoolean_whenThreshold_generatesExpectedProbabilities() {
        final var randomizer = new GaussianRandomizer(MEAN, STANDARD_DEVIATION);

        final var threshold = MEAN + STANDARD_DEVIATION;
        // by setting a threshold at 2 standard deviation distance from MEAN,
        // then by using the erfc function we can determine that true will be
        // generated 84% of the time and false 16%
        final var probFalse = 1.0 - PROB_TRUE;

        var falseCounter = 0;
        var trueCounter = 0;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            if (randomizer.nextBoolean(threshold)) {
                trueCounter++;
            } else {
                falseCounter++;
            }
        }

        assertEquals((double) trueCounter / (double) NUM_SAMPLES, PROB_TRUE, ABSOLUTE_ERROR);
        assertEquals((double) falseCounter / (double) NUM_SAMPLES, probFalse, ABSOLUTE_ERROR);
    }

    /**
     * Checks that filling a boolean array with a threshold generates the expected probabilities.
     */
    @Test
    void fill_whenBooleansAndThreshold_generatesExpectedProbabilities() {
        final var randomizer = new GaussianRandomizer(MEAN, STANDARD_DEVIATION);

        final var array = new boolean[LENGTH];

        final var threshold = MEAN + STANDARD_DEVIATION;
        // by setting a threshold at 2 standard deviation distance from MEAN,
        // then by using the erfc function we can determine that true will be
        // generates 84% of the time and false 16%
        final var probFalse = 1.0 - PROB_TRUE;

        var falseCounter = 0;
        var trueCounter = 0;
        for (var i = 0; i < NUM_SAMPLES; i++) {

            randomizer.fill(array, threshold);

            for (var j = 0; j < LENGTH; j++) {
                if (array[j]) {
                    trueCounter++;
                } else {
                    falseCounter++;
                }
            }
        }

        assertEquals((double) trueCounter / (double) (NUM_SAMPLES * LENGTH), PROB_TRUE, ABSOLUTE_ERROR);
        assertEquals((double) falseCounter / (double) (NUM_SAMPLES * LENGTH), probFalse, ABSOLUTE_ERROR);
    }

    /**
     * Checks that generating boolean arrays with a threshold produces the expected probabilities.
     */
    @Test
    void nextBooleans_whenThreshold_generatesExpectedProbabilities() {
        final var randomizer = new GaussianRandomizer(MEAN, STANDARD_DEVIATION);

        boolean[] array;

        final var threshold = MEAN + STANDARD_DEVIATION;
        // by setting a threshold at 2 standard deviation distance from MEAN,
        // then by using the erfc function we can determine that true will be
        // generates 84% of the time and false 16%
        final var probFalse = 1.0 - PROB_TRUE;

        var falseCounter = 0;
        var trueCounter = 0;
        for (var i = 0; i < NUM_SAMPLES; i++) {

            array = randomizer.nextBooleans(LENGTH, threshold);

            for (var j = 0; j < LENGTH; j++) {
                if (array[j]) {
                    trueCounter++;
                } else {
                    falseCounter++;
                }
            }
        }

        assertEquals((double) trueCounter / (double) (NUM_SAMPLES * LENGTH), PROB_TRUE, ABSOLUTE_ERROR);
        assertEquals((double) falseCounter / (double) (NUM_SAMPLES * LENGTH), probFalse, ABSOLUTE_ERROR);
    }

    /**
     * Checks that generated integers match the expected mean and standard deviation.
     */
    @Test
    void nextInt_whenDefaultRange_matchesMeanAndStandardDeviation() {
        final var randomizer = new GaussianRandomizer(MEAN, STANDARD_DEVIATION);

        var mean = 0.0;
        var sqrSum = 0.0;
        final var num = 2 * NUM_SAMPLES;
        int value;
        for (var i = 0; i < num; i++) {
            value = randomizer.nextInt();
            mean += (double) value / (double) num;
            sqrSum += (double) value * (double) value / (double) num;
        }

        final var standardDeviation = Math.sqrt(sqrSum - mean);

        assertEquals(MEAN, mean, RELATIVE_ERROR * MEAN);
        assertEquals(STANDARD_DEVIATION, standardDeviation, RELATIVE_ERROR * STANDARD_DEVIATION);
    }

    /**
     * Checks that generated longs match the expected mean and standard deviation.
     */
    @Test
    void nextLong_whenDefaultRange_matchesMeanAndStandardDeviation() {
        final var randomizer = new GaussianRandomizer(MEAN, STANDARD_DEVIATION);

        var mean = 0.0;
        var sqrSum = 0.0;
        long value;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            value = randomizer.nextLong();
            mean += (double) value / (double) NUM_SAMPLES;
            sqrSum += (double) value * (double) value / (double) NUM_SAMPLES;
        }

        final var standardDeviation = Math.sqrt(sqrSum - mean);

        assertEquals(MEAN, mean, RELATIVE_ERROR * MEAN);
        assertEquals(STANDARD_DEVIATION, standardDeviation, RELATIVE_ERROR * STANDARD_DEVIATION);
    }

    /**
     * Checks that generated floats match the expected mean and standard deviation.
     */
    @Test
    void nextFloat_whenDefaultRange_matchesMeanAndStandardDeviation() {
        final var randomizer = new GaussianRandomizer(MEAN, STANDARD_DEVIATION);

        var mean = 0.0;
        var sqrSum = 0.0;
        float value;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            value = randomizer.nextFloat();
            mean += (double) value / (double) NUM_SAMPLES;
            sqrSum += (double) value * (double) value / (double) NUM_SAMPLES;
        }

        final var standardDeviation = Math.sqrt(sqrSum - mean);

        assertEquals(MEAN, mean, RELATIVE_ERROR * MEAN);
        assertEquals(STANDARD_DEVIATION, standardDeviation, RELATIVE_ERROR * STANDARD_DEVIATION);
    }

    /**
     * Checks that generated doubles match the expected mean and standard deviation.
     */
    @Test
    void nextDouble_whenDefaultRange_matchesMeanAndStandardDeviation() {
        final var randomizer = new GaussianRandomizer(MEAN, STANDARD_DEVIATION);

        var mean = 0.0;
        var sqrSum = 0.0;
        double value;
        for (var i = 0; i < NUM_SAMPLES; i++) {
            value = randomizer.nextDouble();
            mean += value / (double) NUM_SAMPLES;
            sqrSum += value * value / (double) NUM_SAMPLES;
        }

        final var standardDeviation = Math.sqrt(sqrSum - mean);

        assertEquals(MEAN, mean, 2.0 * RELATIVE_ERROR * MEAN);
        assertEquals(STANDARD_DEVIATION, standardDeviation, RELATIVE_ERROR * STANDARD_DEVIATION);
    }

    /**
     * Checks that the randomizer type is gaussian.
     */
    @Test
    void getType_whenGaussianRandomizer_returnsGaussianType() {
        final var randomizer = new GaussianRandomizer();
        assertEquals(RandomizerType.GAUSSIAN_RANDOMIZER, randomizer.getType());
    }

    /**
     * Checks that the internal random provided at construction is returned.
     */
    @Test
    void getInternalRandom_whenConstructedWithRandom_returnsSameInstance() {
        final var random = new Random();
        final var randomizer = new GaussianRandomizer(random);

        assertSame(random, randomizer.getInternalRandom());
    }

    /**
     * Checks that a new internal random is stored.
     */
    @Test
    void setInternalRandom_whenValid_updatesInternalRandom() {
        final var randomizer = new GaussianRandomizer(new Random());

        final Random random = new SecureRandom();
        randomizer.setInternalRandom(random);

        assertSame(random, randomizer.getInternalRandom());
    }

    /**
     * Checks that a null internal random throws {@link NullPointerException}.
     */
    @Test
    void setInternalRandom_whenNull_throwsNullPointerException() {
        final var randomizer = new GaussianRandomizer(new Random());

        assertThrows(NullPointerException.class, () -> randomizer.setInternalRandom(null));
    }

    /**
     * Checks that a seed can be set without error.
     */
    @Test
    void setSeed_whenValidSeed_doesNotThrow() {
        final var randomizer = new GaussianRandomizer();

        assertNotNull(randomizer);

        final var seed = 0L;
        randomizer.setSeed(seed);
    }
}
