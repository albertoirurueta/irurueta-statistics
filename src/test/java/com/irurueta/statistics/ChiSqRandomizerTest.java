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
 * Tests {@link ChiSqRandomizer}.
 */
class ChiSqRandomizerTest {

    /**
     * Seed making generated sequences reproducible.
     */
    private static final long SEED = 1234L;

    /**
     * Number of values drawn when checking sequences and supports.
     */
    private static final int LENGTH = 1000;

    /**
     * Degrees of freedom used by tests.
     */
    private static final double NU = 5.0;

    /**
     * The default constructor uses the default parameters.
     */
    @Test
    void constructor_whenNoArguments_setsDefaultParameters() {
        final var randomizer = new ChiSqRandomizer();

        assertEquals(ChiSqRandomizer.DEFAULT_NU, randomizer.getNu());
    }

    /**
     * The constructor with parameters keeps them.
     */
    @Test
    void constructor_whenParameters_setsParameters() {
        final var randomizer = new ChiSqRandomizer(NU);

        assertEquals(NU, randomizer.getNu());
    }

    /**
     * The constructor with a random uses the default parameters.
     */
    @Test
    void constructor_whenRandom_setsDefaultParameters() {
        final var randomizer = new ChiSqRandomizer(new Random(SEED));

        assertEquals(ChiSqRandomizer.DEFAULT_NU, randomizer.getNu());
    }

    /**
     * The constructor with a random and parameters keeps the parameters.
     */
    @Test
    void constructor_whenRandomAndParameters_setsParameters() {
        final var randomizer = new ChiSqRandomizer(new Random(SEED), NU);

        assertEquals(NU, randomizer.getNu());
    }

    /**
     * A null random is rejected.
     */
    @Test
    void constructor_whenRandomIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new ChiSqRandomizer((Random) null));
        assertThrows(NullPointerException.class, () -> new ChiSqRandomizer(null, NU));
    }

    /**
     * Invalid parameters are rejected by the constructors.
     *
     * @param invalid invalid parameter value.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenParameterIsInvalid_throwsIllegalArgumentException(final double invalid) {
        assertThrows(IllegalArgumentException.class, () -> new ChiSqRandomizer(invalid));
    }

    /**
     * A valid degrees of freedom is stored.
     */
    @Test
    void setNu_whenValid_setsValue() {
        final var randomizer = new ChiSqRandomizer();

        randomizer.setNu(NU);

        assertEquals(NU, randomizer.getNu());
    }

    /**
     * An invalid degrees of freedom is rejected and the previous one is kept.
     *
     * @param invalid invalid parameter value.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void setNu_whenInvalid_throwsIllegalArgumentException(final double invalid) {
        final var randomizer = new ChiSqRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.setNu(invalid));
        assertEquals(ChiSqRandomizer.DEFAULT_NU, randomizer.getNu());
    }

    /**
     * The type is the expected one.
     */
    @Test
    void getType_whenCalled_returnsChiSqType() {
        assertEquals(RandomizerType.CHI_SQUARED_RANDOMIZER, new ChiSqRandomizer().getType());
    }

    /**
     * Two randomizers with the same seed generate the same sequence.
     */
    @Test
    void nextDouble_whenSameSeed_returnsSameSequence() {
        final var randomizer1 = new ChiSqRandomizer(new Random(SEED), NU);
        final var randomizer2 = new ChiSqRandomizer(new Random(SEED), NU);

        assertArrayEquals(randomizer1.nextDoubles(LENGTH), randomizer2.nextDoubles(LENGTH));
    }

    /**
     * Values are inside the support and never NaN, even for extreme parameters.
     *
     * @param nu degrees of freedom.
     */
    @ParameterizedTest
    @CsvSource({"1", "5", "9.9E-324", "1.7976931348623157E308"})
    void nextDouble_whenAnyParameters_returnsValuesInSupport(final double nu) {
        final var randomizer = new ChiSqRandomizer(new Random(SEED), nu);

        for (final var value : randomizer.nextDoubles(LENGTH)) {
            assertTrue(value >= 0.0);
        }
    }

    /**
     * Degrees of freedom whose half is 0 are rejected and the previous ones are kept.
     */
    @Test
    void setNu_whenHalfUnderflows_throwsIllegalArgumentException() {
        final var randomizer = new ChiSqRandomizer(new Random(SEED));

        assertThrows(IllegalArgumentException.class, () -> new ChiSqRandomizer(Double.MIN_VALUE));
        assertThrows(IllegalArgumentException.class, () -> randomizer.setNu(Double.MIN_VALUE));
        assertEquals(ChiSqRandomizer.DEFAULT_NU, randomizer.getNu());
    }

    /**
     * Values follow the distribution with the provided parameters.
     *
     * @param nu degrees of freedom.
     * @throws MaxIterationsExceededException if the cumulative distribution function cannot be computed.
     */
    @ParameterizedTest
    @CsvSource({"1", "5", "300"})
    void nextDouble_whenSeeded_followsDistribution(final double nu)
            throws MaxIterationsExceededException {
        final var randomizer = new ChiSqRandomizer(new Random(SEED), nu);

        RandomizerTestHelper.assertFollows(randomizer, new ChiSqDist(nu));
    }
}
