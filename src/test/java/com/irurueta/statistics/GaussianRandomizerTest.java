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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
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
     * Mean of the distribution provided to the randomizer, which differs from the default one.
     */
    private static final double DIST_MEAN = -3.0;

    /**
     * Standard deviation of the distribution provided to the randomizer, which differs from the default one.
     */
    private static final double DIST_STANDARD_DEVIATION = 2.5;

    /**
     * Mean of the instance of a subclass of {@link NormalDist}.
     */
    private static final double SUBCLASS_MEAN = 5.0;

    /**
     * Standard deviation of the instance of a subclass of {@link NormalDist}.
     */
    private static final double SUBCLASS_STANDARD_DEVIATION = 2.0;

    /**
     * Seed making two random instances generate the same values.
     */
    private static final long SEED = 42L;

    /**
     * Length of the arrays requested with a distribution.
     */
    private static final int ARRAY_LENGTH = 10;

    /**
     * Negative array length, which must be rejected.
     */
    private static final int NEGATIVE_LENGTH = -1;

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
        assertThrows(NullPointerException.class, () -> new GaussianRandomizer((Random) null));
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
        for (var i = 0; i < num; i++) {
            final var value = randomizer.nextInt();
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
        for (var i = 0; i < NUM_SAMPLES; i++) {
            final var value = randomizer.nextLong();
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
        for (var i = 0; i < NUM_SAMPLES; i++) {
            final var value = randomizer.nextFloat();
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
        for (var i = 0; i < NUM_SAMPLES; i++) {
            final var value = randomizer.nextDouble();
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

        final var random = new SecureRandom();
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

    /**
     * Checks that the constructor with a distribution copies its parameters.
     */
    @Test
    void constructor_whenDistribution_setsParameters() {
        final var randomizer = new GaussianRandomizer(createDistribution());

        assertEquals(DIST_MEAN, randomizer.getMean());
        assertEquals(DIST_STANDARD_DEVIATION, randomizer.getStandardDeviation());
    }

    /**
     * Checks that the constructor with a random and a distribution keeps the random and copies the parameters.
     */
    @Test
    void constructor_whenRandomAndDistribution_setsRandomAndParameters() {
        final var random = new Random();
        final var randomizer = new GaussianRandomizer(random, createDistribution());

        assertSame(random, randomizer.getInternalRandom());
        assertEquals(DIST_MEAN, randomizer.getMean());
        assertEquals(DIST_STANDARD_DEVIATION, randomizer.getStandardDeviation());
    }

    /**
     * Checks that a null distribution is rejected by the constructor.
     */
    @Test
    void constructor_whenNullDistribution_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new GaussianRandomizer((NormalDist) null));
    }

    /**
     * Checks that a null distribution is rejected by the constructor receiving a random.
     */
    @Test
    void constructor_whenRandomAndNullDistribution_throwsNullPointerException() {
        final var random = new Random();

        assertThrows(NullPointerException.class, () -> new GaussianRandomizer(random, (NormalDist) null));
    }

    /**
     * Checks that a null random is rejected when the distribution is valid.
     */
    @Test
    void constructor_whenNullRandomAndDistribution_throwsNullPointerException() {
        final var distribution = createDistribution();

        assertThrows(NullPointerException.class, () -> new GaussianRandomizer(null, distribution));
    }

    /**
     * Checks that changing the distribution provided to the constructor does not change the randomizer.
     */
    @Test
    void constructor_whenDistributionModifiedAfterwards_keepsParameters() {
        final var distribution = createDistribution();
        final var randomizer = new GaussianRandomizer(distribution);

        distribution.setMean(MEAN);
        distribution.setStandardDeviation(STANDARD_DEVIATION);

        assertEquals(DIST_MEAN, randomizer.getMean());
        assertEquals(DIST_STANDARD_DEVIATION, randomizer.getStandardDeviation());
    }

    /**
     * Checks that changing the randomizer does not change the distribution provided to the constructor.
     */
    @Test
    void constructor_whenRandomizerModifiedAfterwards_keepsDistribution() {
        final var distribution = createDistribution();
        final var randomizer = new GaussianRandomizer(distribution);

        randomizer.setMean(MEAN);
        randomizer.setStandardDeviation(STANDARD_DEVIATION);

        assertEquals(DIST_MEAN, distribution.getMean());
        assertEquals(DIST_STANDARD_DEVIATION, distribution.getStandardDeviation());
    }

    /**
     * Checks that the returned distribution holds the parameters of the randomizer.
     */
    @Test
    void getDistribution_whenParametersSet_returnsDistributionWithParameters() {
        final var randomizer = new GaussianRandomizer(DIST_MEAN, DIST_STANDARD_DEVIATION);

        final var distribution = randomizer.getDistribution();

        assertEquals(DIST_MEAN, distribution.getMean());
        assertEquals(DIST_STANDARD_DEVIATION, distribution.getStandardDeviation());
    }

    /**
     * Checks that each call returns a new distribution instance.
     */
    @Test
    void getDistribution_whenCalledTwice_returnsNewInstances() {
        final var randomizer = new GaussianRandomizer();

        assertNotSame(randomizer.getDistribution(), randomizer.getDistribution());
    }

    /**
     * Checks that changing the returned distribution does not change the randomizer.
     */
    @Test
    void getDistribution_whenResultModified_keepsParameters() {
        final var randomizer = new GaussianRandomizer(createDistribution());

        final var distribution = randomizer.getDistribution();
        distribution.setMean(MEAN);
        distribution.setStandardDeviation(STANDARD_DEVIATION);

        assertEquals(DIST_MEAN, randomizer.getMean());
        assertEquals(DIST_STANDARD_DEVIATION, randomizer.getStandardDeviation());
    }

    /**
     * Checks that changing the randomizer does not change a previously returned distribution.
     */
    @Test
    void getDistribution_whenRandomizerModifiedAfterwards_keepsResult() {
        final var randomizer = new GaussianRandomizer(createDistribution());

        final var distribution = randomizer.getDistribution();
        randomizer.setMean(MEAN);
        randomizer.setStandardDeviation(STANDARD_DEVIATION);

        assertEquals(DIST_MEAN, distribution.getMean());
        assertEquals(DIST_STANDARD_DEVIATION, distribution.getStandardDeviation());
    }

    /**
     * Checks that setting a distribution replaces both parameters, which are returned by the getter.
     */
    @Test
    void setDistribution_whenValid_replacesParameters() {
        final var randomizer = new GaussianRandomizer();

        randomizer.setDistribution(createDistribution());

        assertEquals(DIST_MEAN, randomizer.getMean());
        assertEquals(DIST_STANDARD_DEVIATION, randomizer.getStandardDeviation());
        assertEquals(DIST_MEAN, randomizer.getDistribution().getMean());
        assertEquals(DIST_STANDARD_DEVIATION, randomizer.getDistribution().getStandardDeviation());
    }

    /**
     * Checks that changing the distribution after setting it does not change the randomizer.
     */
    @Test
    void setDistribution_whenDistributionModifiedAfterwards_keepsParameters() {
        final var distribution = createDistribution();
        final var randomizer = new GaussianRandomizer();
        randomizer.setDistribution(distribution);

        distribution.setMean(MEAN);
        distribution.setStandardDeviation(STANDARD_DEVIATION);

        assertEquals(DIST_MEAN, randomizer.getMean());
        assertEquals(DIST_STANDARD_DEVIATION, randomizer.getStandardDeviation());
    }

    /**
     * Checks that changing the randomizer does not change the distribution that was set.
     */
    @Test
    void setDistribution_whenRandomizerModifiedAfterwards_keepsDistribution() {
        final var distribution = createDistribution();
        final var randomizer = new GaussianRandomizer();
        randomizer.setDistribution(distribution);

        randomizer.setMean(MEAN);
        randomizer.setStandardDeviation(STANDARD_DEVIATION);

        assertEquals(DIST_MEAN, distribution.getMean());
        assertEquals(DIST_STANDARD_DEVIATION, distribution.getStandardDeviation());
    }

    /**
     * Checks that a null distribution is rejected by the setter, which keeps the previous parameters.
     */
    @Test
    void setDistribution_whenNull_throwsNullPointerExceptionAndKeepsParameters() {
        final var randomizer = new GaussianRandomizer(MEAN, STANDARD_DEVIATION);

        assertThrows(NullPointerException.class, () -> randomizer.setDistribution(null));
        assertEquals(MEAN, randomizer.getMean());
        assertEquals(STANDARD_DEVIATION, randomizer.getStandardDeviation());
    }

    /**
     * Checks that the requests receiving a distribution generate the same values as a randomizer configured with it.
     */
    @Test
    void nextDouble_whenDistributionProvided_allRequestsMatchConfiguredRandomizer() {
        final var distribution = createDistribution();
        final var randomizer = new GaussianRandomizer(new Random(SEED));
        final var configured = new GaussianRandomizer(new Random(SEED), DIST_MEAN, DIST_STANDARD_DEVIATION);

        assertEquals(configured.nextBoolean(DIST_MEAN), randomizer.nextBoolean(DIST_MEAN, distribution));
        assertEquals(configured.nextInt(), randomizer.nextInt(distribution));
        assertEquals(configured.nextLong(), randomizer.nextLong(distribution));
        assertEquals(configured.nextFloat(), randomizer.nextFloat(distribution));
        assertEquals(configured.nextDouble(), randomizer.nextDouble(distribution));

        assertArrayEquals(configured.nextBooleans(ARRAY_LENGTH, DIST_MEAN),
                randomizer.nextBooleans(ARRAY_LENGTH, DIST_MEAN, distribution));
        assertArrayEquals(configured.nextInts(ARRAY_LENGTH), randomizer.nextInts(ARRAY_LENGTH, distribution));
        assertArrayEquals(configured.nextLongs(ARRAY_LENGTH), randomizer.nextLongs(ARRAY_LENGTH, distribution));
        assertArrayEquals(configured.nextFloats(ARRAY_LENGTH), randomizer.nextFloats(ARRAY_LENGTH, distribution));
        assertArrayEquals(configured.nextDoubles(ARRAY_LENGTH),
                randomizer.nextDoubles(ARRAY_LENGTH, distribution));

        final var expectedBooleans = new boolean[ARRAY_LENGTH];
        final var booleans = new boolean[ARRAY_LENGTH];
        configured.fill(expectedBooleans, DIST_MEAN);
        randomizer.fill(booleans, DIST_MEAN, distribution);
        assertArrayEquals(expectedBooleans, booleans);

        final var expectedInts = new int[ARRAY_LENGTH];
        final var ints = new int[ARRAY_LENGTH];
        configured.fill(expectedInts);
        randomizer.fill(ints, distribution);
        assertArrayEquals(expectedInts, ints);

        final var expectedLongs = new long[ARRAY_LENGTH];
        final var longs = new long[ARRAY_LENGTH];
        configured.fill(expectedLongs);
        randomizer.fill(longs, distribution);
        assertArrayEquals(expectedLongs, longs);

        final var expectedFloats = new float[ARRAY_LENGTH];
        final var floats = new float[ARRAY_LENGTH];
        configured.fill(expectedFloats);
        randomizer.fill(floats, distribution);
        assertArrayEquals(expectedFloats, floats);

        final var expectedDoubles = new double[ARRAY_LENGTH];
        final var doubles = new double[ARRAY_LENGTH];
        configured.fill(expectedDoubles);
        randomizer.fill(doubles, distribution);
        assertArrayEquals(expectedDoubles, doubles);
    }

    /**
     * Checks that requesting a value with a distribution leaves the stored parameters unchanged.
     */
    @Test
    void nextDouble_whenDistributionProvided_keepsStoredParameters() {
        final var randomizer = new GaussianRandomizer(MEAN, STANDARD_DEVIATION);

        randomizer.nextDouble(createDistribution());

        assertEquals(MEAN, randomizer.getMean());
        assertEquals(STANDARD_DEVIATION, randomizer.getStandardDeviation());
    }

    /**
     * Checks that filling an array with a distribution leaves the stored parameters unchanged.
     */
    @Test
    void fill_whenDistributionProvided_keepsStoredParameters() {
        final var randomizer = new GaussianRandomizer(MEAN, STANDARD_DEVIATION);

        randomizer.fill(new double[ARRAY_LENGTH], createDistribution());

        assertEquals(MEAN, randomizer.getMean());
        assertEquals(STANDARD_DEVIATION, randomizer.getStandardDeviation());
    }

    /**
     * Checks that every request rejects a null distribution, also with empty arrays.
     */
    @Test
    void nextDouble_whenNullDistribution_allRequestsThrowNullPointerException() {
        final var randomizer = new GaussianRandomizer();

        assertThrows(NullPointerException.class, () -> randomizer.nextBoolean(0.0, null));
        assertThrows(NullPointerException.class, () -> randomizer.nextInt(null));
        assertThrows(NullPointerException.class, () -> randomizer.nextLong(null));
        assertThrows(NullPointerException.class, () -> randomizer.nextFloat(null));
        assertThrows(NullPointerException.class, () -> randomizer.nextDouble(null));

        assertThrows(NullPointerException.class, () -> randomizer.nextBooleans(0, 0.0, null));
        assertThrows(NullPointerException.class, () -> randomizer.nextInts(0, null));
        assertThrows(NullPointerException.class, () -> randomizer.nextLongs(0, null));
        assertThrows(NullPointerException.class, () -> randomizer.nextFloats(0, null));
        assertThrows(NullPointerException.class, () -> randomizer.nextDoubles(0, null));

        assertThrows(NullPointerException.class, () -> randomizer.fill(new boolean[0], 0.0, null));
        assertThrows(NullPointerException.class, () -> randomizer.fill(new int[0], null));
        assertThrows(NullPointerException.class, () -> randomizer.fill(new long[0], null));
        assertThrows(NullPointerException.class, () -> randomizer.fill(new float[0], null));
        assertThrows(NullPointerException.class, () -> randomizer.fill(new double[0], null));
    }

    /**
     * Checks that array requests reject zero and negative lengths.
     */
    @Test
    void nextDoubles_whenInvalidLength_allArrayRequestsThrowIllegalArgumentException() {
        final var randomizer = new GaussianRandomizer();
        final var distribution = createDistribution();

        for (final var length : new int[]{0, NEGATIVE_LENGTH}) {
            assertThrows(IllegalArgumentException.class,
                    () -> randomizer.nextBooleans(length, 0.0, distribution));
            assertThrows(IllegalArgumentException.class, () -> randomizer.nextInts(length, distribution));
            assertThrows(IllegalArgumentException.class, () -> randomizer.nextLongs(length, distribution));
            assertThrows(IllegalArgumentException.class, () -> randomizer.nextFloats(length, distribution));
            assertThrows(IllegalArgumentException.class, () -> randomizer.nextDoubles(length, distribution));
        }
    }

    /**
     * Checks that the constructor accepts an instance of a subclass of {@link NormalDist}.
     */
    @Test
    void constructor_whenDistributionSubclass_setsParameters() {
        final var randomizer = new GaussianRandomizer(createSubclassDistribution());

        assertEquals(SUBCLASS_MEAN, randomizer.getMean());
        assertEquals(SUBCLASS_STANDARD_DEVIATION, randomizer.getStandardDeviation());
    }

    /**
     * Checks that the setter accepts an instance of a subclass of {@link NormalDist}.
     */
    @Test
    void setDistribution_whenDistributionSubclass_replacesParameters() {
        final var randomizer = new GaussianRandomizer();

        randomizer.setDistribution(createSubclassDistribution());

        assertEquals(SUBCLASS_MEAN, randomizer.getMean());
        assertEquals(SUBCLASS_STANDARD_DEVIATION, randomizer.getStandardDeviation());
    }

    /**
     * Checks that the returned distribution is a {@link NormalDist} even if a subclass instance was provided.
     */
    @Test
    void getDistribution_whenConstructedWithSubclass_returnsNormalDist() {
        final var randomizer = new GaussianRandomizer(createSubclassDistribution());

        assertEquals(NormalDist.class, randomizer.getDistribution().getClass());
    }

    /**
     * Checks that a request accepts an instance of a subclass of {@link NormalDist}.
     */
    @Test
    void nextDouble_whenDistributionSubclass_matchesConfiguredRandomizer() {
        final var randomizer = new GaussianRandomizer(new Random(SEED));
        final var configured = new GaussianRandomizer(new Random(SEED), SUBCLASS_MEAN, SUBCLASS_STANDARD_DEVIATION);

        assertEquals(configured.nextDouble(), randomizer.nextDouble(createSubclassDistribution()));
    }

    /**
     * A distribution whose standard deviation is not positive is rejected by every request, before the length.
     */
    @Test
    void nextDouble_whenDistributionHasInvalidStandardDeviation_allRequestsThrowIllegalArgumentException() {
        final var randomizer = new GaussianRandomizer(MEAN, STANDARD_DEVIATION);
        final var distribution = new NormalDist() {
            @Override
            public double getStandardDeviation() {
                return -SUBCLASS_STANDARD_DEVIATION;
            }
        };

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextBoolean(0.0, distribution));
        assertThrows(IllegalArgumentException.class, () -> randomizer.nextInt(distribution));
        assertThrows(IllegalArgumentException.class, () -> randomizer.nextLong(distribution));
        assertThrows(IllegalArgumentException.class, () -> randomizer.nextFloat(distribution));
        assertThrows(IllegalArgumentException.class, () -> randomizer.nextDouble(distribution));
        assertThrows(IllegalArgumentException.class, () -> randomizer.nextBooleans(ARRAY_LENGTH, 0.0, distribution));
        assertThrows(IllegalArgumentException.class, () -> randomizer.nextInts(ARRAY_LENGTH, distribution));
        assertThrows(IllegalArgumentException.class, () -> randomizer.nextLongs(ARRAY_LENGTH, distribution));
        assertThrows(IllegalArgumentException.class, () -> randomizer.nextFloats(ARRAY_LENGTH, distribution));
        assertThrows(IllegalArgumentException.class, () -> randomizer.nextDoubles(ARRAY_LENGTH, distribution));
        assertThrows(IllegalArgumentException.class, () -> randomizer.fill(new boolean[0], 0.0, distribution));
        assertThrows(IllegalArgumentException.class, () -> randomizer.fill(new int[0], distribution));
        assertThrows(IllegalArgumentException.class, () -> randomizer.fill(new long[0], distribution));
        assertThrows(IllegalArgumentException.class, () -> randomizer.fill(new float[0], distribution));
        assertThrows(IllegalArgumentException.class, () -> randomizer.fill(new double[0], distribution));
        assertEquals(MEAN, randomizer.getMean());
        assertEquals(STANDARD_DEVIATION, randomizer.getStandardDeviation());
    }

    /**
     * Creates a distribution whose parameters differ from the default ones.
     *
     * @return a new distribution.
     */
    private static NormalDist createDistribution() {
        return new NormalDist(DIST_MEAN, DIST_STANDARD_DEVIATION);
    }

    /**
     * Creates an instance of an anonymous subclass of {@link NormalDist}.
     *
     * @return a new distribution.
     */
    private static NormalDist createSubclassDistribution() {
        return new NormalDist(SUBCLASS_MEAN, SUBCLASS_STANDARD_DEVIATION) {
        };
    }
}
