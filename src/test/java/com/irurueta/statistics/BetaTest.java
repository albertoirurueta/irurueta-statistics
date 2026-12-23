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
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link Beta}.
 */
class BetaTest {

    /**
     * Relative tolerance for values computed with the continued fraction.
     */
    private static final double TOLERANCE = 1e-10;

    /**
     * Relative tolerance for values computed with the quadrature.
     */
    private static final double QUADRATURE_TOLERANCE = 1e-9;

    /**
     * Parameters used by the round trip of the inverse function.
     */
    private static final double[] PARAMETERS = {0.5, 1.0, 2.0, 10.0, 100.0, 4000.0};

    /**
     * Probabilities used by the round trip of the inverse function.
     */
    private static final double[] PROBABILITIES = {1e-10, 0.001, 0.1, 0.25, 0.5, 0.75, 0.9, 0.999};

    /**
     * Points used to check continuity around the switch to the quadrature.
     */
    private static final double[] CONTINUITY_POINTS = {0.47, 0.49, 0.5, 0.51, 0.53};

    /**
     * Value of both parameters where the quadrature starts to be used right above it.
     */
    private static final double SWITCH = 3000.0;

    /**
     * Values computed with the continued fraction match exact arithmetic.
     */
    @ParameterizedTest
    @CsvSource({
        "2, 3, 0.25, 2.61718750000000000e-1",
        "5, 2, 0.9, 8.85735000000000000e-1",
        "10, 20, 0.25, 1.66304949597879448e-1",
        "50, 60, 0.4, 1.24706858343100262e-1",
        "2, 3, 1e-6, 5.99999200000300000e-12"
    })
    void betai_whenParametersAreSmall_returnsReferenceValue(
            final double a, final double b, final double x, final double expected)
            throws MaxIterationsExceededException {
        assertEquals(expected, Beta.betai(a, b, x), TOLERANCE * expected);
    }

    /**
     * Values computed with the quadrature match high precision arithmetic, including underflow.
     */
    @ParameterizedTest
    @CsvSource({
        "4000, 4000, 0.5, 0.5",
        "4000, 4000, 0.51, 9.63190772474718399e-1",
        "3500, 5000, 0.4, 1.35811580991779512e-2",
        "4000, 4000, 0.1, 0.0",
        "4000, 4000, 0.9, 1.0"
    })
    void betai_whenParametersAreLarge_returnsReferenceValue(
            final double a, final double b, final double x, final double expected)
            throws MaxIterationsExceededException {
        assertEquals(expected, Beta.betai(a, b, x), QUADRATURE_TOLERANCE * expected);
    }

    /**
     * The limits of the interval are returned unchanged.
     */
    @Test
    void betai_whenXIsAtTheLimits_returnsX() throws MaxIterationsExceededException {
        assertEquals(0.0, Beta.betai(2.0, 0.5, 0.0), 0.0);
        assertEquals(1.0, Beta.betai(2.0, 0.5, 1.0), 0.0);
    }

    /**
     * The function and its mirrored version add up to one.
     */
    @ParameterizedTest
    @CsvSource({
        "0.5, 0.5, 0.25",
        "2, 3, 0.25",
        "10, 20, 0.75",
        "100, 0.5, 0.875",
        "4000, 4000, 0.5078125",
        "3500, 5000, 0.40625"
    })
    void betai_whenArgumentsAreMirrored_addsUpToOne(final double a, final double b, final double x)
            throws MaxIterationsExceededException {
        assertEquals(1.0, Beta.betai(a, b, x) + Beta.betai(b, a, 1.0 - x), TOLERANCE);
    }

    /**
     * The continued fraction and the quadrature agree at both sides of the switch.
     */
    @Test
    void betai_whenParametersCrossTheSwitch_isContinuous() throws MaxIterationsExceededException {
        final var above = Math.nextUp(SWITCH);
        for (final var x : CONTINUITY_POINTS) {
            final var expected = Beta.betai(SWITCH, SWITCH, x);
            assertEquals(expected, Beta.betai(above, above, x), QUADRATURE_TOLERANCE * expected);
        }
    }

    /**
     * Non-positive parameters or points outside [0, 1] are rejected.
     */
    @ParameterizedTest
    @CsvSource({
        "0, 1, 0.5",
        "-1, 1, 0.5",
        "NaN, 1, 0.5",
        "1, 0, 0.5",
        "1, -1, 0.5",
        "1, NaN, 0.5",
        "1, 1, -0.1",
        "1, 1, 1.1",
        "1, 1, NaN"
    })
    void betai_whenArgumentsAreInvalid_throwsIllegalArgumentException(
            final double a, final double b, final double x) {
        assertThrows(IllegalArgumentException.class, () -> Beta.betai(a, b, x));
    }

    /**
     * A continued fraction which does not converge is reported.
     */
    @Test
    void betai_whenFractionDoesNotConverge_throwsMaxIterationsExceededException() {
        assertThrows(MaxIterationsExceededException.class,
                () -> Beta.betai(Double.POSITIVE_INFINITY, 1.0, 0.5));
    }

    /**
     * Evaluating the function at the inverse returns the original probability.
     */
    @Test
    void invbetai_whenProbabilityIsInside_roundTrips() throws MaxIterationsExceededException {
        for (final var a : PARAMETERS) {
            for (final var b : PARAMETERS) {
                for (final var p : PROBABILITIES) {
                    final var x = Beta.invbetai(p, a, b);
                    assertTrue(x >= 0.0 && x <= 1.0);
                    final var tolerance = a > SWITCH && b > SWITCH ? QUADRATURE_TOLERANCE : TOLERANCE;
                    assertEquals(p, Beta.betai(a, b, x), tolerance * p, "a=" + a + ", b=" + b + ", p=" + p);
                }
            }
        }
    }

    /**
     * Probabilities outside (0, 1) return the limits of the interval.
     */
    @ParameterizedTest
    @CsvSource({
        "0, 0",
        "-0.5, 0",
        "1, 1",
        "1.5, 1"
    })
    void invbetai_whenProbabilityIsAtOrBeyondTheLimits_returnsLimit(final double p, final double expected)
            throws MaxIterationsExceededException {
        assertEquals(expected, Beta.invbetai(p, 2.0, 0.5), 0.0);
    }

    /**
     * Non-positive parameters or a probability which is not a number are rejected.
     */
    @ParameterizedTest
    @CsvSource({
        "0.5, 0, 1",
        "0.5, 1, 0",
        "NaN, 1, 1"
    })
    void invbetai_whenArgumentsAreInvalid_throwsIllegalArgumentException(
            final double p, final double a, final double b) {
        assertThrows(IllegalArgumentException.class, () -> Beta.invbetai(p, a, b));
    }
}
