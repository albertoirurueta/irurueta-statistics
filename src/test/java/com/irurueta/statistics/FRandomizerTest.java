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
 * Tests {@link FRandomizer}.
 */
class FRandomizerTest {

    /**
     * Seed making generated sequences reproducible.
     */
    private static final long SEED = 1234L;

    /**
     * Number of values drawn when checking sequences and supports.
     */
    private static final int LENGTH = 1000;

    /**
     * Numerator degrees of freedom used by tests.
     */
    private static final double NU1 = 4.0;

    /**
     * Denominator degrees of freedom used by tests.
     */
    private static final double NU2 = 6.0;

    /**
     * Number of values drawn when checking proportions.
     */
    private static final int SAMPLES = 100000;

    /**
     * The default constructor uses the default parameters.
     */
    @Test
    void constructor_whenNoArguments_setsDefaultParameters() {
        final var randomizer = new FRandomizer();

        assertEquals(FRandomizer.DEFAULT_NU1, randomizer.getNu1());
        assertEquals(FRandomizer.DEFAULT_NU2, randomizer.getNu2());
    }

    /**
     * The constructor with parameters keeps them.
     */
    @Test
    void constructor_whenParameters_setsParameters() {
        final var randomizer = new FRandomizer(NU1, NU2);

        assertEquals(NU1, randomizer.getNu1());
        assertEquals(NU2, randomizer.getNu2());
    }

    /**
     * The constructor with a random uses the default parameters.
     */
    @Test
    void constructor_whenRandom_setsDefaultParameters() {
        final var randomizer = new FRandomizer(new Random(SEED));

        assertEquals(FRandomizer.DEFAULT_NU1, randomizer.getNu1());
        assertEquals(FRandomizer.DEFAULT_NU2, randomizer.getNu2());
    }

    /**
     * The constructor with a random and parameters keeps the parameters.
     */
    @Test
    void constructor_whenRandomAndParameters_setsParameters() {
        final var randomizer = new FRandomizer(new Random(SEED), NU1, NU2);

        assertEquals(NU1, randomizer.getNu1());
        assertEquals(NU2, randomizer.getNu2());
    }

    /**
     * A null random is rejected.
     */
    @Test
    void constructor_whenRandomIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new FRandomizer((Random) null));
        assertThrows(NullPointerException.class, () -> new FRandomizer(null, NU1, NU2));
    }

    /**
     * Invalid parameters are rejected by the constructors.
     *
     * @param invalid invalid parameter value.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenParameterIsInvalid_throwsIllegalArgumentException(final double invalid) {
        assertThrows(IllegalArgumentException.class, () -> new FRandomizer(invalid, NU2));
        assertThrows(IllegalArgumentException.class, () -> new FRandomizer(NU1, invalid));
    }

    /**
     * A valid numerator degrees of freedom is stored.
     */
    @Test
    void setNu1_whenValid_setsValue() {
        final var randomizer = new FRandomizer();

        randomizer.setNu1(NU1);

        assertEquals(NU1, randomizer.getNu1());
    }

    /**
     * An invalid numerator degrees of freedom is rejected and the previous one is kept.
     *
     * @param invalid invalid parameter value.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void setNu1_whenInvalid_throwsIllegalArgumentException(final double invalid) {
        final var randomizer = new FRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.setNu1(invalid));
        assertEquals(FRandomizer.DEFAULT_NU1, randomizer.getNu1());
    }

    /**
     * A valid denominator degrees of freedom is stored.
     */
    @Test
    void setNu2_whenValid_setsValue() {
        final var randomizer = new FRandomizer();

        randomizer.setNu2(NU2);

        assertEquals(NU2, randomizer.getNu2());
    }

    /**
     * An invalid denominator degrees of freedom is rejected and the previous one is kept.
     *
     * @param invalid invalid parameter value.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void setNu2_whenInvalid_throwsIllegalArgumentException(final double invalid) {
        final var randomizer = new FRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.setNu2(invalid));
        assertEquals(FRandomizer.DEFAULT_NU2, randomizer.getNu2());
    }

    /**
     * The type is the expected one.
     */
    @Test
    void getType_whenCalled_returnsFType() {
        assertEquals(RandomizerType.F_RANDOMIZER, new FRandomizer().getType());
    }

    /**
     * Two randomizers with the same seed generate the same sequence.
     */
    @Test
    void nextDouble_whenSameSeed_returnsSameSequence() {
        final var randomizer1 = new FRandomizer(new Random(SEED), NU1, NU2);
        final var randomizer2 = new FRandomizer(new Random(SEED), NU1, NU2);

        assertArrayEquals(randomizer1.nextDoubles(LENGTH), randomizer2.nextDoubles(LENGTH));
    }

    /**
     * Values are inside the support and never NaN, even for extreme parameters.
     *
     * @param nu1 numerator degrees of freedom.
     * @param nu2 denominator degrees of freedom.
     */
    @ParameterizedTest
    @CsvSource({"1, 1", "4.9E-324, 4.9E-324", "4.9E-324, 1", "1, 4.9E-324",
            "1.7976931348623157E308, 1.7976931348623157E308", "1.7976931348623157E308, 4.9E-324"})
    void nextDouble_whenAnyParameters_returnsValuesInSupport(final double nu1, final double nu2) {
        final var randomizer = new FRandomizer(new Random(SEED), nu1, nu2);

        for (final var value : randomizer.nextDoubles(LENGTH)) {
            assertTrue(value >= 0.0);
        }
    }

    /**
     * For the smallest degrees of freedom values are 0 or infinite, the latter with probability nu1 / (nu1 + nu2).
     */
    @Test
    void nextDouble_whenDegreesOfFreedomAreSmallest_returnsLimitDistribution() {
        final var randomizer = new FRandomizer(new Random(SEED), Double.MIN_VALUE, Double.MIN_VALUE);

        var infinities = 0;
        for (final var value : randomizer.nextDoubles(SAMPLES)) {
            assertTrue(value == 0.0 || value == Double.POSITIVE_INFINITY);
            if (value == Double.POSITIVE_INFINITY) {
                infinities++;
            }
        }

        // five standard errors of a proportion of 1/2
        assertEquals(0.5, (double) infinities / SAMPLES, 2.5 / Math.sqrt(SAMPLES));
    }

    /**
     * Values follow the distribution with the provided parameters.
     *
     * @param nu1 numerator degrees of freedom.
     * @param nu2 denominator degrees of freedom.
     * @throws MaxIterationsExceededException if the cumulative distribution function cannot be computed.
     */
    @ParameterizedTest
    @CsvSource({"1, 1", "4, 6", "10, 20"})
    void nextDouble_whenSeeded_followsDistribution(final double nu1, final double nu2)
            throws MaxIterationsExceededException {
        final var randomizer = new FRandomizer(new Random(SEED), nu1, nu2);

        RandomizerTestHelper.assertFollows(randomizer, new FDist(nu1, nu2));
    }
}
