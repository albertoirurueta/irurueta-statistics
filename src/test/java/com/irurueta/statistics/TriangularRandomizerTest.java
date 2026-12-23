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
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Tests {@link TriangularRandomizer}.
 */
class TriangularRandomizerTest {

    /**
     * Seed used by the random instances.
     */
    private static final long SEED = 1L;

    /**
     * Minimum used by the tests.
     */
    private static final double A = -2.0;

    /**
     * Maximum used by the tests.
     */
    private static final double B = 5.0;

    /**
     * Mode used by the tests.
     */
    private static final double C = 1.0;

    /**
     * Number of values drawn by the tests.
     */
    private static final int LENGTH = 1000;

    /**
     * The default constructor uses the default parameters.
     */
    @Test
    void constructor_whenNoArguments_usesDefaultParameters() {
        final var randomizer = new TriangularRandomizer();

        assertParameters(randomizer, 0.0, 1.0, 0.5);
    }

    /**
     * The provided parameters are kept.
     */
    @Test
    void constructor_whenParametersProvided_keepsThem() {
        assertParameters(new TriangularRandomizer(A, B, C), A, B, C);
    }

    /**
     * A provided random is used with the default parameters.
     */
    @Test
    void constructor_whenRandomProvided_usesItWithDefaultParameters() {
        final var random = new Random(SEED);

        final var randomizer = new TriangularRandomizer(random);

        assertEquals(random, randomizer.getInternalRandom());
        assertParameters(randomizer, 0.0, 1.0, 0.5);
    }

    /**
     * A provided random and parameters are kept.
     */
    @Test
    void constructor_whenRandomAndParametersProvided_keepsThem() {
        final var random = new Random(SEED);

        final var randomizer = new TriangularRandomizer(random, A, B, C);

        assertEquals(random, randomizer.getInternalRandom());
        assertParameters(randomizer, A, B, C);
    }

    /**
     * A null random is rejected.
     */
    @Test
    void constructor_whenRandomIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new TriangularRandomizer((Random) null));
        assertThrows(NullPointerException.class, () -> new TriangularRandomizer(null, A, B, C));
    }

    /**
     * Invalid parameters are rejected.
     *
     * @param a minimum.
     * @param b maximum.
     * @param c mode.
     */
    @ParameterizedTest
    @CsvSource({"1, 1, 1", "2, 1, 1.5", "0, 1, -1", "0, 1, 2", "NaN, 1, 0.5", "0, Infinity, 0.5", "0, 1, NaN",
            "-1.7E308, 1.7E308, 0"})
    void constructor_whenParametersAreInvalid_throwsIllegalArgumentException(
            final double a, final double b, final double c) {
        final var random = new Random(SEED);

        assertThrows(IllegalArgumentException.class, () -> new TriangularRandomizer(a, b, c));
        assertThrows(IllegalArgumentException.class, () -> new TriangularRandomizer(random, a, b, c));
    }

    /**
     * Valid parameters are set.
     */
    @Test
    void setParameters_whenValid_setsThem() {
        final var randomizer = new TriangularRandomizer();

        randomizer.setParameters(A, B, C);

        assertParameters(randomizer, A, B, C);
    }

    /**
     * Invalid parameters are rejected and the previous ones are kept.
     */
    @Test
    void setParameters_whenInvalid_throwsIllegalArgumentExceptionAndKeepsParameters() {
        final var randomizer = new TriangularRandomizer(A, B, C);

        assertThrows(IllegalArgumentException.class, () -> randomizer.setParameters(B, A, C));

        assertParameters(randomizer, A, B, C);
    }

    /**
     * The type is the triangular one.
     */
    @Test
    void getType_whenCalled_returnsTriangularType() {
        assertEquals(RandomizerType.TRIANGULAR_RANDOMIZER, new TriangularRandomizer().getType());
    }

    /**
     * Instances with the same seed generate the same sequence.
     */
    @Test
    void nextDouble_whenSameSeed_returnsSameSequence() {
        final var first = new TriangularRandomizer(new Random(SEED), A, B, C);
        final var second = new TriangularRandomizer(new Random(SEED), A, B, C);

        for (var i = 0; i < LENGTH; i++) {
            assertEquals(first.nextDouble(), second.nextDouble());
        }
    }

    /**
     * Every value lies inside the support, including the degenerate modes.
     *
     * @param a minimum.
     * @param b maximum.
     * @param c mode.
     */
    @ParameterizedTest
    @CsvSource({"0, 1, 0.5", "-2, 5, 1", "-2, 5, -2", "-2, 5, 5"})
    void nextDouble_whenValuesGenerated_liesInsideSupport(final double a, final double b, final double c) {
        final var randomizer = new TriangularRandomizer(new Random(SEED), a, b, c);

        for (var i = 0; i < LENGTH; i++) {
            final var value = randomizer.nextDouble();
            assertTrue(value >= a && value <= b, () -> "value " + value + " is outside the support");
        }
    }

    /**
     * Values follow the distribution, including the degenerate modes.
     *
     * @param a minimum.
     * @param b maximum.
     * @param c mode.
     * @throws MaxIterationsExceededException if the cumulative distribution function cannot be computed.
     */
    @ParameterizedTest
    @CsvSource({"0, 1, 0.5", "-2, 5, 1", "-2, 5, -2", "-2, 5, 5"})
    void nextDouble_whenManyValuesGenerated_followsDistribution(final double a, final double b, final double c)
            throws MaxIterationsExceededException {
        final var randomizer = new TriangularRandomizer(new Random(SEED), a, b, c);

        RandomizerTestHelper.assertFollows(randomizer, new TriangularDist(a, b, c));
    }

    /**
     * Asserts the parameters of a randomizer.
     *
     * @param randomizer randomizer to be checked.
     * @param a          expected minimum.
     * @param b          expected maximum.
     * @param c          expected mode.
     */
    private static void assertParameters(
            final TriangularRandomizer randomizer, final double a, final double b, final double c) {
        assertEquals(a, randomizer.getA());
        assertEquals(b, randomizer.getB());
        assertEquals(c, randomizer.getC());
    }
}
