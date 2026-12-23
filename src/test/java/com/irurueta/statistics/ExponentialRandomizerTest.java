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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests {@link ExponentialRandomizer}.
 */
class ExponentialRandomizerTest {

    /**
     * Seed used by the random instances.
     */
    private static final long SEED = 1L;

    /**
     * Rate different from the default one.
     */
    private static final double BETA = 2.5;

    /**
     * Number of values drawn by the tests.
     */
    private static final int LENGTH = 1000;

    /**
     * Uniform value returned by the sequence random.
     */
    private static final double UNIFORM = 0.25;

    /**
     * The default constructor uses the default rate.
     */
    @Test
    void constructor_whenNoArguments_usesDefaultBeta() {
        assertEquals(ExponentialRandomizer.DEFAULT_BETA, new ExponentialRandomizer().getBeta());
    }

    /**
     * The provided rate is kept.
     */
    @Test
    void constructor_whenBetaProvided_usesBeta() {
        assertEquals(BETA, new ExponentialRandomizer(BETA).getBeta());
    }

    /**
     * The default rate is used when only a random is provided.
     */
    @Test
    void constructor_whenRandomProvided_usesDefaultBeta() {
        final var random = new Random(SEED);

        final var randomizer = new ExponentialRandomizer(random);

        assertEquals(ExponentialRandomizer.DEFAULT_BETA, randomizer.getBeta());
    }

    /**
     * The provided random and rate are kept.
     */
    @Test
    void constructor_whenRandomAndBetaProvided_usesBoth() {
        final var random = new Random(SEED);

        final var randomizer = new ExponentialRandomizer(random, BETA);

        assertEquals(BETA, randomizer.getBeta());
        assertEquals(random, randomizer.getInternalRandom());
    }

    /**
     * Invalid rates are rejected.
     *
     * @param beta invalid rate.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenBetaIsInvalid_throwsIllegalArgumentException(final double beta) {
        final var random = new Random(SEED);

        assertThrows(IllegalArgumentException.class, () -> new ExponentialRandomizer(beta));
        assertThrows(IllegalArgumentException.class, () -> new ExponentialRandomizer(random, beta));
    }

    /**
     * A null random is rejected.
     */
    @Test
    void constructor_whenRandomIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new ExponentialRandomizer((Random) null));
        assertThrows(NullPointerException.class, () -> new ExponentialRandomizer(null, BETA));
    }

    /**
     * A valid rate is set.
     */
    @Test
    void setBeta_whenValueIsValid_setsBeta() {
        final var randomizer = new ExponentialRandomizer();

        randomizer.setBeta(BETA);

        assertEquals(BETA, randomizer.getBeta());
    }

    /**
     * An invalid rate is rejected and the previous one is kept.
     *
     * @param beta invalid rate.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void setBeta_whenValueIsInvalid_throwsIllegalArgumentException(final double beta) {
        final var randomizer = new ExponentialRandomizer(BETA);

        assertThrows(IllegalArgumentException.class, () -> randomizer.setBeta(beta));
        assertEquals(BETA, randomizer.getBeta());
    }

    /**
     * The type is the exponential one.
     */
    @Test
    void getType_whenCalled_returnsExponentialType() {
        assertEquals(RandomizerType.EXPONENTIAL_RANDOMIZER, new ExponentialRandomizer().getType());
    }

    /**
     * The same seed gives the same sequence.
     */
    @Test
    void nextDouble_whenSameSeed_returnsSameSequence() {
        final var first = new ExponentialRandomizer(new Random(SEED), BETA);
        final var second = new ExponentialRandomizer(new Random(SEED), BETA);

        for (var i = 0; i < LENGTH; i++) {
            assertEquals(first.nextDouble(), second.nextDouble());
        }
    }

    /**
     * Every value is finite and not negative.
     */
    @Test
    void nextDouble_whenCalled_returnsValuesInsideSupport() {
        final var randomizer = new ExponentialRandomizer(new Random(SEED), BETA);

        for (var i = 0; i < LENGTH; i++) {
            final var value = randomizer.nextDouble();
            assertTrue(value >= 0.0 && Double.isFinite(value));
        }
    }

    /**
     * A zero returned by the internal random is discarded.
     */
    @Test
    void nextDouble_whenInternalRandomReturnsZero_skipsIt() {
        final var randomizer = new ExponentialRandomizer(new SequenceRandom(0.0, UNIFORM), BETA);

        assertEquals(ExponentialDist.invcdf(UNIFORM, BETA), randomizer.nextDouble());
    }

    /**
     * Values follow the distribution with the default rate.
     *
     * @throws MaxIterationsExceededException if the cumulative distribution function cannot be computed.
     */
    @Test
    void nextDouble_whenDefaultBeta_followsDistribution() throws MaxIterationsExceededException {
        RandomizerTestHelper.assertFollows(new ExponentialRandomizer(new Random(SEED)),
                new ExponentialDist(ExponentialRandomizer.DEFAULT_BETA));
    }

    /**
     * Values follow the distribution with another rate.
     *
     * @throws MaxIterationsExceededException if the cumulative distribution function cannot be computed.
     */
    @Test
    void nextDouble_whenOtherBeta_followsDistribution() throws MaxIterationsExceededException {
        RandomizerTestHelper.assertFollows(new ExponentialRandomizer(new Random(SEED), BETA),
                new ExponentialDist(BETA));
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
