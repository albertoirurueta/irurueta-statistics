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
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests {@link BinomialRandomizer}.
 */
class BinomialRandomizerTest {

    /**
     * Seed used by the random instances.
     */
    private static final long SEED = 1L;

    /**
     * Non default number of trials.
     */
    private static final int N = 10;

    /**
     * Non default success probability.
     */
    private static final double P = 0.3;

    /**
     * Number of trials large enough to use the rejection method.
     */
    private static final int LARGE_N = 100;

    /**
     * Number of trials used to modify parameters.
     */
    private static final int OTHER_N = 7;

    /**
     * Success probability used to modify parameters.
     */
    private static final double OTHER_P = 0.8;

    /**
     * Number of values drawn by the tests.
     */
    private static final int LENGTH = 1000;

    /**
     * Number of values used to estimate the mean for the largest number of trials.
     */
    private static final int MEAN_SAMPLES = 100000;

    /**
     * Largest accepted deviation of the sample mean, in standard errors.
     */
    private static final double STANDARD_ERRORS = 5.0;

    /**
     * Largest value returned by {@link Random#nextDouble()}.
     */
    private static final double LARGEST_UNIFORM = Math.nextDown(1.0);

    /**
     * Number of trials for which the accumulated probabilities of the whole support round to less than
     * {@link #LARGEST_UNIFORM}.
     */
    private static final int ROUNDING_N = 4;

    /**
     * Success probability used along with {@link #ROUNDING_N}.
     */
    private static final double ROUNDING_P = 0.45;

    /**
     * Without arguments, default parameters are used.
     */
    @Test
    void constructor_whenNoArguments_usesDefaultParameters() {
        final var randomizer = new BinomialRandomizer();

        assertEquals(BinomialRandomizer.DEFAULT_N, randomizer.getN());
        assertEquals(BinomialRandomizer.DEFAULT_SUCCESS_PROBABILITY, randomizer.getSuccessProbability());
    }

    /**
     * Provided parameters are kept.
     */
    @Test
    void constructor_whenParametersProvided_usesThem() {
        final var randomizer = new BinomialRandomizer(N, P);

        assertEquals(N, randomizer.getN());
        assertEquals(P, randomizer.getSuccessProbability());
    }

    /**
     * A provided random is used with default parameters.
     */
    @Test
    void constructor_whenRandomProvided_usesItAndDefaultParameters() {
        final var random = new Random(SEED);
        final var randomizer = new BinomialRandomizer(random);

        assertEquals(random, randomizer.getInternalRandom());
        assertEquals(BinomialRandomizer.DEFAULT_N, randomizer.getN());
        assertEquals(BinomialRandomizer.DEFAULT_SUCCESS_PROBABILITY, randomizer.getSuccessProbability());
    }

    /**
     * A provided random and parameters are used.
     */
    @Test
    void constructor_whenRandomAndParametersProvided_usesThem() {
        final var random = new Random(SEED);
        final var randomizer = new BinomialRandomizer(random, N, P);

        assertEquals(random, randomizer.getInternalRandom());
        assertEquals(N, randomizer.getN());
        assertEquals(P, randomizer.getSuccessProbability());
    }

    /**
     * A null random is rejected.
     */
    @Test
    void constructor_whenRandomIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new BinomialRandomizer((Random) null));
        assertThrows(NullPointerException.class, () -> new BinomialRandomizer(null, N, P));
    }

    /**
     * Invalid numbers of trials are rejected.
     *
     * @param n invalid number of trials.
     */
    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void constructor_whenNIsInvalid_throwsIllegalArgumentException(final int n) {
        assertThrows(IllegalArgumentException.class, () -> new BinomialRandomizer(n, P));
        assertThrows(IllegalArgumentException.class, () -> new BinomialRandomizer(new Random(SEED), n, P));
    }

    /**
     * Invalid success probabilities are rejected.
     *
     * @param p invalid success probability.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, 1.0, -0.5, Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenSuccessProbabilityIsInvalid_throwsIllegalArgumentException(final double p) {
        assertThrows(IllegalArgumentException.class, () -> new BinomialRandomizer(N, p));
        assertThrows(IllegalArgumentException.class, () -> new BinomialRandomizer(new Random(SEED), N, p));
    }

    /**
     * A valid number of trials is set.
     */
    @Test
    void setN_whenValid_setsValue() {
        final var randomizer = new BinomialRandomizer(new Random(SEED));

        randomizer.setN(N);

        assertEquals(N, randomizer.getN());
    }

    /**
     * An invalid number of trials is rejected and the previous one is kept.
     */
    @Test
    void setN_whenInvalid_throwsIllegalArgumentException() {
        final var randomizer = new BinomialRandomizer(new Random(SEED));

        assertThrows(IllegalArgumentException.class, () -> randomizer.setN(0));
        assertEquals(BinomialRandomizer.DEFAULT_N, randomizer.getN());
    }

    /**
     * A valid success probability is set.
     */
    @Test
    void setSuccessProbability_whenValid_setsValue() {
        final var randomizer = new BinomialRandomizer(new Random(SEED));

        randomizer.setSuccessProbability(P);

        assertEquals(P, randomizer.getSuccessProbability());
    }

    /**
     * An invalid success probability is rejected and the previous one is kept.
     */
    @Test
    void setSuccessProbability_whenInvalid_throwsIllegalArgumentException() {
        final var randomizer = new BinomialRandomizer(new Random(SEED));

        assertThrows(IllegalArgumentException.class, () -> randomizer.setSuccessProbability(1.0));
        assertEquals(BinomialRandomizer.DEFAULT_SUCCESS_PROBABILITY, randomizer.getSuccessProbability());
    }

    /**
     * The type is the binomial one.
     */
    @Test
    void getType_whenCalled_returnsBinomialType() {
        assertEquals(RandomizerType.BINOMIAL_RANDOMIZER, new BinomialRandomizer().getType());
    }

    /**
     * The same seed gives the same sequence.
     *
     * @param n number of trials.
     * @param p success probability.
     */
    @ParameterizedTest
    @CsvSource({"10, 0.3", "1000, 0.5"})
    void nextDouble_whenSameSeed_returnsSameSequence(final int n, final double p) {
        final var first = new BinomialRandomizer(new Random(SEED), n, p);
        final var second = new BinomialRandomizer(new Random(SEED), n, p);

        for (var i = 0; i < LENGTH; i++) {
            assertEquals(first.nextDouble(), second.nextDouble());
        }
    }

    /**
     * Every value is an integer between zero and the number of trials.
     *
     * @param n number of trials.
     * @param p success probability.
     */
    @ParameterizedTest
    @CsvSource({"1, 0.5", "10, 0.9", "20, 0.5", "1000, 0.97", "2147483647, 0.5", "2147483647, 1e-9",
            "2147483647, 0.999999999"})
    void nextDouble_whenCalled_returnsValuesInsideSupport(final int n, final double p) {
        final var randomizer = new BinomialRandomizer(new Random(SEED), n, p);

        for (var i = 0; i < LENGTH; i++) {
            final var value = randomizer.nextDouble();
            assertTrue(value >= 0.0 && value <= n);
            assertEquals(Math.rint(value), value);
        }
    }

    /**
     * Values follow the distribution, both with inversion and with rejection.
     *
     * @param n number of trials.
     * @param p success probability.
     * @throws MaxIterationsExceededException if the cumulative distribution function cannot be computed.
     */
    @ParameterizedTest
    @CsvSource({"1, 0.5", "10, 0.3", "10, 0.9", "100, 0.1", "1000, 0.5", "1000, 0.97"})
    void nextDouble_whenParametersProvided_followsDistribution(final int n, final double p)
            throws MaxIterationsExceededException {
        RandomizerTestHelper.assertFollows(new BinomialRandomizer(new Random(SEED), n, p), new BinomialDist(n, p));
    }

    /**
     * With the largest number of trials, the sample mean matches the mean of the distribution.
     *
     * @param p success probability.
     */
    @ParameterizedTest
    @ValueSource(doubles = {1e-9, 0.3, 0.5, 0.9})
    void nextDouble_whenNIsLargest_matchesMean(final double p) {
        final var randomizer = new BinomialRandomizer(new Random(SEED), Integer.MAX_VALUE, p);
        final var distribution = new BinomialDist(Integer.MAX_VALUE, p);

        var sum = 0.0;
        for (var i = 0; i < MEAN_SAMPLES; i++) {
            final var value = randomizer.nextDouble();
            assertTrue(value >= 0.0 && value <= Integer.MAX_VALUE);
            sum += value - distribution.getMean();
        }

        final var standardError = Math.sqrt(distribution.getVariance() / MEAN_SAMPLES);
        assertEquals(0.0, sum / MEAN_SAMPLES, STANDARD_ERRORS * standardError);
    }

    /**
     * When rounding errors make the accumulated probability of the whole support lower than the uniform value,
     * inversion starts again with a new one.
     */
    @Test
    void nextDouble_whenRoundingExhaustsSupport_startsAgain() {
        final var randomizer = new BinomialRandomizer(new SequenceRandom(LARGEST_UNIFORM, Double.MIN_VALUE),
                ROUNDING_N, ROUNDING_P);

        assertEquals(0.0, randomizer.nextDouble());
    }

    /**
     * The constructor with a distribution copies its parameters.
     */
    @Test
    void constructor_whenDistribution_setsParameters() {
        final var randomizer = new BinomialRandomizer(new BinomialDist(N, P));

        assertEquals(N, randomizer.getN());
        assertEquals(P, randomizer.getSuccessProbability());
    }

    /**
     * The constructor with a random and a distribution keeps both.
     */
    @Test
    void constructor_whenRandomAndDistribution_keepsRandomAndParameters() {
        final var random = new Random(SEED);
        final var randomizer = new BinomialRandomizer(random, new BinomialDist(N, P));

        assertSame(random, randomizer.getInternalRandom());
        assertEquals(N, randomizer.getN());
        assertEquals(P, randomizer.getSuccessProbability());
    }

    /**
     * A null distribution is rejected by the constructors.
     */
    @Test
    void constructor_whenDistributionIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new BinomialRandomizer((BinomialDist) null));
        assertThrows(NullPointerException.class, () -> new BinomialRandomizer(new Random(SEED), (BinomialDist) null));
    }

    /**
     * A null random is rejected along with a valid distribution.
     */
    @Test
    void constructor_whenRandomIsNullAndDistributionIsValid_throwsNullPointerException() {
        final var distribution = new BinomialDist(N, P);

        assertThrows(NullPointerException.class, () -> new BinomialRandomizer(null, distribution));
    }

    /**
     * Changing the distribution provided to the constructor does not change the randomizer, nor the reverse.
     */
    @Test
    void constructor_whenDistributionChanges_keepsParametersIndependent() {
        final var distribution = new BinomialDist(N, P);
        final var randomizer = new BinomialRandomizer(distribution);

        distribution.setN(OTHER_N);
        distribution.setSuccessProbability(OTHER_P);
        assertEquals(N, randomizer.getN());
        assertEquals(P, randomizer.getSuccessProbability());

        final var distribution2 = new BinomialDist(N, P);
        final var randomizer2 = new BinomialRandomizer(distribution2);
        randomizer2.setN(OTHER_N);
        randomizer2.setSuccessProbability(OTHER_P);
        assertEquals(N, distribution2.getN());
        assertEquals(P, distribution2.getSuccessProbability());
    }

    /**
     * Setting a distribution replaces the parameters, which the getter returns.
     */
    @Test
    void setDistribution_whenValid_setsParameters() {
        final var randomizer = new BinomialRandomizer();

        randomizer.setDistribution(new BinomialDist(N, P));

        assertEquals(N, randomizer.getN());
        assertEquals(P, randomizer.getSuccessProbability());
        final var result = randomizer.getDistribution();
        assertEquals(N, result.getN());
        assertEquals(P, result.getSuccessProbability());
    }

    /**
     * Changing the distribution provided to the setter does not change the randomizer, nor the reverse.
     */
    @Test
    void setDistribution_whenDistributionChanges_keepsParametersIndependent() {
        final var distribution = new BinomialDist(N, P);
        final var randomizer = new BinomialRandomizer();
        randomizer.setDistribution(distribution);

        distribution.setN(OTHER_N);
        distribution.setSuccessProbability(OTHER_P);
        assertEquals(N, randomizer.getN());
        assertEquals(P, randomizer.getSuccessProbability());

        final var distribution2 = new BinomialDist(N, P);
        randomizer.setDistribution(distribution2);
        randomizer.setN(OTHER_N);
        randomizer.setSuccessProbability(OTHER_P);
        assertEquals(N, distribution2.getN());
        assertEquals(P, distribution2.getSuccessProbability());
    }

    /**
     * A null distribution is rejected by the setter, keeping the previous parameters.
     */
    @Test
    void setDistribution_whenNull_throwsNullPointerException() {
        final var randomizer = new BinomialRandomizer(new BinomialDist(N, P));

        assertThrows(NullPointerException.class, () -> randomizer.setDistribution(null));
        assertEquals(N, randomizer.getN());
        assertEquals(P, randomizer.getSuccessProbability());
    }

    /**
     * The getter returns a new independent instance on each call.
     */
    @Test
    void getDistribution_whenCalled_returnsIndependentCopy() {
        final var randomizer = new BinomialRandomizer(new BinomialDist(N, P));

        final var first = randomizer.getDistribution();
        assertNotSame(first, randomizer.getDistribution());

        first.setN(OTHER_N);
        first.setSuccessProbability(OTHER_P);
        assertEquals(N, randomizer.getN());
        assertEquals(P, randomizer.getSuccessProbability());

        final var second = randomizer.getDistribution();
        randomizer.setN(OTHER_N);
        randomizer.setSuccessProbability(OTHER_P);
        assertEquals(N, second.getN());
        assertEquals(P, second.getSuccessProbability());
    }

    /**
     * Requests with a distribution generated by inversion generate the values of a randomizer configured with it.
     *
     * @throws MaxIterationsExceededException if the median cannot be computed.
     */
    @Test
    void nextDouble_whenDistributionProvidedUsingInversion_returnsSameValuesAsConfiguredRandomizer()
            throws MaxIterationsExceededException {
        final var distribution = new BinomialDist(N, P);

        RandomizerTestHelper.assertSameValues(new BinomialRandomizer(new Random(SEED)), distribution,
                new BinomialRandomizer(new Random(SEED), N, P), distribution.invcdf(0.5));
    }

    /**
     * Requests with a distribution generated by rejection generate the values of a randomizer configured with it.
     *
     * @throws MaxIterationsExceededException if the median cannot be computed.
     */
    @Test
    void nextDouble_whenDistributionProvidedUsingRejection_returnsSameValuesAsConfiguredRandomizer()
            throws MaxIterationsExceededException {
        final var distribution = new BinomialDist(LARGE_N, P);

        RandomizerTestHelper.assertSameValues(new BinomialRandomizer(new Random(SEED)), distribution,
                new BinomialRandomizer(new Random(SEED), LARGE_N, P), distribution.invcdf(0.5));
    }

    /**
     * Requesting values with a distribution leaves the stored parameters unchanged.
     */
    @Test
    void nextDouble_whenDistributionProvided_keepsStoredParameters() {
        final var randomizer = new BinomialRandomizer(new Random(SEED));
        final var distribution = new BinomialDist(N, P);

        randomizer.nextDouble(distribution);

        assertEquals(BinomialRandomizer.DEFAULT_N, randomizer.getN());
        assertEquals(BinomialRandomizer.DEFAULT_SUCCESS_PROBABILITY, randomizer.getSuccessProbability());
    }

    /**
     * Requesting values with a distribution leaves the stored parameters unchanged.
     */
    @Test
    void fill_whenDistributionProvided_keepsStoredParameters() {
        final var randomizer = new BinomialRandomizer(new Random(SEED));
        final var distribution = new BinomialDist(N, P);

        randomizer.fill(new double[LENGTH], distribution);

        assertEquals(BinomialRandomizer.DEFAULT_N, randomizer.getN());
        assertEquals(BinomialRandomizer.DEFAULT_SUCCESS_PROBABILITY, randomizer.getSuccessProbability());
    }

    /**
     * Every request rejects a null distribution.
     */
    @Test
    void nextDouble_whenDistributionIsNull_throwsNullPointerException() {
        RandomizerTestHelper.assertRejectsNullDistribution(new BinomialRandomizer(new Random(SEED)));
    }

    /**
     * Array requests with a distribution reject invalid lengths.
     */
    @Test
    void nextDoubles_whenLengthIsInvalid_throwsIllegalArgumentException() {
        RandomizerTestHelper.assertRejectsInvalidLength(new BinomialRandomizer(new Random(SEED)),
                new BinomialDist(N, P));
    }

    /**
     * Random returning a fixed sequence of uniform values.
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
         * @param values values to be returned.
         */
        private SequenceRandom(final double... values) {
            this.values = values;
        }

        /**
         * Returns the next value of the sequence.
         *
         * @return the next value.
         */
        @Override
        public double nextDouble() {
            return values[position++];
        }
    }
}
