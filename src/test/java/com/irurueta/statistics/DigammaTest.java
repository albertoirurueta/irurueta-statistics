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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests of {@link Digamma}.
 */
class DigammaTest {

    /**
     * Tolerance of the comparisons.
     */
    private static final double TOLERANCE = 1e-12;

    /**
     * Value of the digamma function at one, which is minus the Euler-Mascheroni constant.
     */
    private static final double DIGAMMA_ONE = -0.5772156649015329;

    /**
     * Value of the digamma function at one half.
     */
    private static final double DIGAMMA_HALF = -1.9635100260214235;

    /**
     * Value of the digamma function at one hundred.
     */
    private static final double DIGAMMA_HUNDRED = 4.600161852738087;

    /**
     * The value at one is minus the Euler-Mascheroni constant.
     */
    @Test
    void digamma_whenOne_returnsMinusEulerConstant() {
        assertEquals(DIGAMMA_ONE, Digamma.digamma(1.0), TOLERANCE);
    }

    /**
     * The value at one half matches its known value.
     */
    @Test
    void digamma_whenHalf_returnsKnownValue() {
        assertEquals(DIGAMMA_HALF, Digamma.digamma(0.5), TOLERANCE);
    }

    /**
     * A large argument, evaluated directly with the asymptotic series, matches its known value.
     */
    @Test
    void digamma_whenLargeArgument_returnsKnownValue() {
        assertEquals(DIGAMMA_HUNDRED, Digamma.digamma(100.0), TOLERANCE);
    }

    /**
     * The recurrence relation is satisfied on both sides of the asymptotic threshold.
     *
     * @param x point where the recurrence is checked.
     */
    @ParameterizedTest
    @ValueSource(doubles = {1e-3, 0.25, 1.5, 7.0, 9.5, 10.0, 42.0, 1e6})
    void digamma_whenShiftedByOne_satisfiesRecurrence(final double x) {
        final var expected = Digamma.digamma(x) + 1.0 / x;

        assertEquals(expected, Digamma.digamma(x + 1.0), TOLERANCE * Math.max(1.0, Math.abs(expected)));
    }

    /**
     * Arguments that are not finite and positive are rejected.
     *
     * @param x invalid argument.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void digamma_whenNotPositive_throwsIllegalArgumentException(final double x) {
        assertThrows(IllegalArgumentException.class, () -> Digamma.digamma(x));
    }
}
