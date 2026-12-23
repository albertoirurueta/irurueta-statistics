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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests {@link LaplaceRandomizer}.
 */
class LaplaceRandomizerTest {

    /**
     * Seed used by the random instances.
     */
    private static final long SEED = 1L;

    /**
     * Number of values drawn by the tests.
     */
    private static final int LENGTH = 1000;

    /**
     * Location parameter different from the default one.
     */
    private static final double MU = -1.0;

    /**
     * Scale parameter different from the default one.
     */
    private static final double B = 2.0;

    /**
     * Tolerance of the floating point comparisons.
     */
    private static final double ERROR = 1e-12;

    /**
     * Uniform value used to verify the inversion.
     */
    private static final double UNIFORM = 0.25;

    /**
     * The default constructor uses the default parameters.
     */
    @Test
    void constructor_whenNoArguments_usesDefaults() {
        final var randomizer = new LaplaceRandomizer();

        assertEquals(LaplaceRandomizer.DEFAULT_MU, randomizer.getMu());
        assertEquals(LaplaceRandomizer.DEFAULT_B, randomizer.getB());
        assertTrue(Double.isFinite(randomizer.nextDouble()));
    }

    /**
     * Parameters provided to the constructor are kept.
     */
    @Test
    void constructor_whenParametersProvided_usesThem() {
        final var randomizer = new LaplaceRandomizer(MU, B);

        assertEquals(MU, randomizer.getMu());
        assertEquals(B, randomizer.getB());
    }

    /**
     * The provided random instance is used along with the default parameters.
     */
    @Test
    void constructor_whenRandomProvided_usesItAndDefaults() {
        final var random = new Random(SEED);
        final var randomizer = new LaplaceRandomizer(random);

        assertSame(random, randomizer.getInternalRandom());
        assertEquals(LaplaceRandomizer.DEFAULT_MU, randomizer.getMu());
        assertEquals(LaplaceRandomizer.DEFAULT_B, randomizer.getB());
    }

    /**
     * The provided random instance and parameters are used.
     */
    @Test
    void constructor_whenRandomAndParametersProvided_usesThem() {
        final var random = new Random(SEED);
        final var randomizer = new LaplaceRandomizer(random, MU, B);

        assertSame(random, randomizer.getInternalRandom());
        assertEquals(MU, randomizer.getMu());
        assertEquals(B, randomizer.getB());
    }

    /**
     * A null random instance is rejected.
     */
    @Test
    void constructor_whenRandomIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new LaplaceRandomizer((Random) null));
        assertThrows(NullPointerException.class, () -> new LaplaceRandomizer(null, MU, B));
    }

    /**
     * A location parameter that is not finite is rejected.
     *
     * @param mu invalid location parameter.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY})
    void constructor_whenMuIsInvalid_throwsIllegalArgumentException(final double mu) {
        assertThrows(IllegalArgumentException.class, () -> new LaplaceRandomizer(mu, B));
    }

    /**
     * A scale parameter that is not finite and positive is rejected.
     *
     * @param b invalid scale parameter.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenBIsInvalid_throwsIllegalArgumentException(final double b) {
        assertThrows(IllegalArgumentException.class, () -> new LaplaceRandomizer(MU, b));
    }

    /**
     * A valid location parameter is stored.
     */
    @Test
    void setMu_whenValueIsValid_updatesMu() {
        final var randomizer = new LaplaceRandomizer();

        randomizer.setMu(MU);

        assertEquals(MU, randomizer.getMu());
    }

    /**
     * An invalid location parameter is rejected and the previous one is kept.
     */
    @Test
    void setMu_whenValueIsInvalid_throwsIllegalArgumentException() {
        final var randomizer = new LaplaceRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.setMu(Double.NaN));
        assertEquals(LaplaceRandomizer.DEFAULT_MU, randomizer.getMu());
    }

    /**
     * A valid scale parameter is stored.
     */
    @Test
    void setB_whenValueIsValid_updatesB() {
        final var randomizer = new LaplaceRandomizer();

        randomizer.setB(B);

        assertEquals(B, randomizer.getB());
    }

    /**
     * An invalid scale parameter is rejected and the previous one is kept.
     */
    @Test
    void setB_whenValueIsInvalid_throwsIllegalArgumentException() {
        final var randomizer = new LaplaceRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.setB(0.0));
        assertEquals(LaplaceRandomizer.DEFAULT_B, randomizer.getB());
    }

    /**
     * The type is the Laplace one.
     */
    @Test
    void getType_whenCalled_returnsLaplaceRandomizer() {
        assertEquals(RandomizerType.LAPLACE_RANDOMIZER, new LaplaceRandomizer().getType());
    }

    /**
     * Zeros of the internal random are skipped and the uniform value is inverted.
     */
    @Test
    void nextDouble_whenInternalRandomReturnsZero_invertsNextUniform() {
        final var randomizer = new LaplaceRandomizer(new SequenceRandom(0.0, UNIFORM), MU, B);

        assertEquals(LaplaceDist.invcdf(UNIFORM, MU, B), randomizer.nextDouble(), ERROR);
    }

    /**
     * Values too large for a double are returned as infinities.
     */
    @Test
    void nextDouble_whenValueOverflows_returnsInfinity() {
        final var low = new LaplaceRandomizer(new SequenceRandom(Double.MIN_VALUE), 0.0, Double.MAX_VALUE);
        final var high = new LaplaceRandomizer(new SequenceRandom(Math.nextDown(1.0)), 0.0, Double.MAX_VALUE);

        assertEquals(Double.NEGATIVE_INFINITY, low.nextDouble());
        assertEquals(Double.POSITIVE_INFINITY, high.nextDouble());
    }

    /**
     * The same seed gives the same sequence.
     */
    @Test
    void nextDouble_whenSameSeed_returnsSameSequence() {
        final var first = new LaplaceRandomizer(new Random(SEED), MU, B);
        final var second = new LaplaceRandomizer(new Random(SEED), MU, B);

        assertArrayEquals(first.nextDoubles(LENGTH), second.nextDoubles(LENGTH));
    }

    /**
     * Every value belongs to the support, which is the whole real line.
     */
    @Test
    void nextDouble_whenCalled_returnsFiniteValues() {
        final var randomizer = new LaplaceRandomizer(new Random(SEED), MU, B);

        for (final var value : randomizer.nextDoubles(LENGTH)) {
            assertTrue(Double.isFinite(value));
        }
    }

    /**
     * Values follow the distribution with the default parameters.
     *
     * @throws MaxIterationsExceededException never.
     */
    @Test
    void nextDouble_whenDefaultParameters_followsDistribution() throws MaxIterationsExceededException {
        RandomizerTestHelper.assertFollows(new LaplaceRandomizer(new Random(SEED)),
                new LaplaceDist(LaplaceRandomizer.DEFAULT_MU, LaplaceRandomizer.DEFAULT_B));
    }

    /**
     * Values follow the distribution with parameters different from the default ones.
     *
     * @throws MaxIterationsExceededException never.
     */
    @Test
    void nextDouble_whenCustomParameters_followsDistribution() throws MaxIterationsExceededException {
        RandomizerTestHelper.assertFollows(new LaplaceRandomizer(new Random(SEED), MU, B), new LaplaceDist(MU, B));
    }

    /**
     * Random instance returning a fixed sequence of uniform values.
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
         * Index of the next value to be returned.
         */
        private int index;

        /**
         * Constructor.
         *
         * @param values values to be returned, in order.
         */
        private SequenceRandom(final double... values) {
            this.values = values;
        }

        /**
         * Returns the next value of the sequence.
         *
         * @return next value.
         */
        @Override
        public double nextDouble() {
            return values[index++];
        }
    }
}
