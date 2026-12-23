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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests {@link WeibullRandomizer}.
 */
class WeibullRandomizerTest {

    /**
     * Seed making generated sequences reproducible.
     */
    private static final long SEED = 1234L;

    /**
     * Number of values drawn when checking sequences and supports.
     */
    private static final int LENGTH = 1000;

    /**
     * Scale parameter used by tests.
     */
    private static final double LAMBDA = 2.0;

    /**
     * Shape parameter used by tests.
     */
    private static final double K = 3.0;

    /**
     * Uniform value u for which {@code -log(1 - u)} is exactly 1.
     */
    private static final double UNIT_EXPONENT_UNIFORM = -Math.expm1(-1.0);

    /**
     * The default constructor uses the default parameters.
     */
    @Test
    void constructor_whenNoArguments_setsDefaultParameters() {
        final var randomizer = new WeibullRandomizer();

        assertEquals(WeibullRandomizer.DEFAULT_LAMBDA, randomizer.getLambda());
        assertEquals(WeibullRandomizer.DEFAULT_K, randomizer.getK());
    }

    /**
     * The constructor with parameters keeps them.
     */
    @Test
    void constructor_whenParameters_setsParameters() {
        final var randomizer = new WeibullRandomizer(LAMBDA, K);

        assertEquals(LAMBDA, randomizer.getLambda());
        assertEquals(K, randomizer.getK());
    }

    /**
     * The constructor with a random uses the default parameters.
     */
    @Test
    void constructor_whenRandom_setsDefaultParameters() {
        final var randomizer = new WeibullRandomizer(new Random(SEED));

        assertEquals(WeibullRandomizer.DEFAULT_LAMBDA, randomizer.getLambda());
        assertEquals(WeibullRandomizer.DEFAULT_K, randomizer.getK());
    }

    /**
     * The constructor with a random and parameters keeps the parameters.
     */
    @Test
    void constructor_whenRandomAndParameters_setsParameters() {
        final var randomizer = new WeibullRandomizer(new Random(SEED), LAMBDA, K);

        assertEquals(LAMBDA, randomizer.getLambda());
        assertEquals(K, randomizer.getK());
    }

    /**
     * A null random is rejected.
     */
    @Test
    void constructor_whenRandomIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new WeibullRandomizer((Random) null));
        assertThrows(NullPointerException.class, () -> new WeibullRandomizer(null, LAMBDA, K));
    }

    /**
     * Invalid parameters are rejected by the constructors.
     *
     * @param invalid invalid parameter value.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenParameterIsInvalid_throwsIllegalArgumentException(final double invalid) {
        assertThrows(IllegalArgumentException.class, () -> new WeibullRandomizer(invalid, K));
        assertThrows(IllegalArgumentException.class, () -> new WeibullRandomizer(LAMBDA, invalid));
    }

    /**
     * A valid scale is stored.
     */
    @Test
    void setLambda_whenValid_setsValue() {
        final var randomizer = new WeibullRandomizer();

        randomizer.setLambda(LAMBDA);

        assertEquals(LAMBDA, randomizer.getLambda());
    }

    /**
     * An invalid scale is rejected and the previous one is kept.
     *
     * @param invalid invalid parameter value.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void setLambda_whenInvalid_throwsIllegalArgumentException(final double invalid) {
        final var randomizer = new WeibullRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.setLambda(invalid));
        assertEquals(WeibullRandomizer.DEFAULT_LAMBDA, randomizer.getLambda());
    }

    /**
     * A valid shape is stored.
     */
    @Test
    void setK_whenValid_setsValue() {
        final var randomizer = new WeibullRandomizer();

        randomizer.setK(K);

        assertEquals(K, randomizer.getK());
    }

    /**
     * An invalid shape is rejected and the previous one is kept.
     *
     * @param invalid invalid parameter value.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void setK_whenInvalid_throwsIllegalArgumentException(final double invalid) {
        final var randomizer = new WeibullRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.setK(invalid));
        assertEquals(WeibullRandomizer.DEFAULT_K, randomizer.getK());
    }

    /**
     * The type is the Weibull one.
     */
    @Test
    void getType_whenCalled_returnsWeibullType() {
        assertEquals(RandomizerType.WEIBULL_RANDOMIZER, new WeibullRandomizer().getType());
    }

    /**
     * Two randomizers with the same seed generate the same sequence.
     */
    @Test
    void nextDouble_whenSameSeed_returnsSameSequence() {
        final var randomizer1 = new WeibullRandomizer(new Random(SEED), LAMBDA, K);
        final var randomizer2 = new WeibullRandomizer(new Random(SEED), LAMBDA, K);

        assertArrayEquals(randomizer1.nextDoubles(LENGTH), randomizer2.nextDoubles(LENGTH));
    }

    /**
     * Values are never negative nor NaN, even for extreme parameters.
     *
     * @param lambda scale parameter.
     * @param k      shape parameter.
     */
    @ParameterizedTest
    @CsvSource({"1, 1", "2, 0.5", "3, 4", "1.7976931348623157E308, 0.001", "4.9E-324, 1000", "1, 4.9E-324"})
    void nextDouble_whenAnyParameters_returnsValuesInSupport(final double lambda, final double k) {
        final var randomizer = new WeibullRandomizer(new Random(SEED), lambda, k);

        for (final var value : randomizer.nextDoubles(LENGTH)) {
            assertTrue(value >= 0.0);
        }
    }

    /**
     * When the inverse of the shape overflows and the exponential value is exactly 1, the scale is returned.
     */
    @Test
    void nextDouble_whenShapeInverseOverflowsAtUnitExponent_returnsLambda() {
        final var randomizer = new WeibullRandomizer(new FixedRandom(UNIT_EXPONENT_UNIFORM), LAMBDA,
                Double.MIN_VALUE);

        assertEquals(LAMBDA, randomizer.nextDouble());
    }

    /**
     * Values follow the Weibull distribution with the provided parameters.
     *
     * @param lambda scale parameter.
     * @param k      shape parameter.
     * @throws MaxIterationsExceededException if the cumulative distribution function cannot be computed.
     */
    @ParameterizedTest
    @CsvSource({"1, 1", "2, 0.5", "3, 4"})
    void nextDouble_whenSeeded_followsDistribution(final double lambda, final double k)
            throws MaxIterationsExceededException {
        final var randomizer = new WeibullRandomizer(new Random(SEED), lambda, k);

        RandomizerTestHelper.assertFollows(randomizer, new WeibullDist(lambda, k));
    }

    /**
     * Random always returning the same uniform value.
     */
    private static final class FixedRandom extends Random {

        /**
         * Version of the serialized form of this class.
         */
        private static final long serialVersionUID = 1L;

        /**
         * Value returned by {@link #nextDouble()}.
         */
        private final double value;

        /**
         * Constructor.
         *
         * @param value value to be returned.
         */
        private FixedRandom(final double value) {
            this.value = value;
        }

        /**
         * Returns the fixed value.
         *
         * @return the fixed value.
         */
        @Override
        public double nextDouble() {
            return value;
        }
    }
}
