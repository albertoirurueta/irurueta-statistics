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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link DistributionValidator}.
 */
class DistributionValidatorTest {

    /**
     * Parameter name passed to the validator.
     */
    private static final String NAME = "sigma";

    /**
     * Start of the error message for probabilities.
     */
    private static final String PROBABILITY_NAME = "p ";

    /**
     * A valid positive value.
     */
    private static final double VALUE = 3.5;

    /**
     * A negative value.
     */
    private static final double NEGATIVE_VALUE = -3.5;

    /**
     * A valid probability.
     */
    private static final double PROBABILITY = 0.25;

    /**
     * A value greater than one.
     */
    private static final double ABOVE_ONE = 1.5;

    /**
     * A positive value is returned.
     */
    @Test
    void requireFinite_whenValueIsPositive_returnsValue() {
        assertEquals(VALUE, DistributionValidator.requireFinite(VALUE, NAME));
    }

    /**
     * Zero is returned.
     */
    @Test
    void requireFinite_whenValueIsZero_returnsValue() {
        assertEquals(0.0, DistributionValidator.requireFinite(0.0, NAME));
    }

    /**
     * A negative value is returned.
     */
    @Test
    void requireFinite_whenValueIsNegative_returnsValue() {
        assertEquals(NEGATIVE_VALUE, DistributionValidator.requireFinite(NEGATIVE_VALUE, NAME));
    }

    /**
     * NaN is rejected.
     */
    @Test
    void requireFinite_whenValueIsNaN_throwsIllegalArgumentException() {
        final var e = assertThrows(IllegalArgumentException.class,
                () -> DistributionValidator.requireFinite(Double.NaN, NAME));

        assertTrue(e.getMessage().startsWith(NAME));
    }

    /**
     * Positive infinity is rejected.
     */
    @Test
    void requireFinite_whenValueIsPositiveInfinity_throwsIllegalArgumentException() {
        final var e = assertThrows(IllegalArgumentException.class,
                () -> DistributionValidator.requireFinite(Double.POSITIVE_INFINITY, NAME));

        assertTrue(e.getMessage().startsWith(NAME));
    }

    /**
     * Negative infinity is rejected.
     */
    @Test
    void requireFinite_whenValueIsNegativeInfinity_throwsIllegalArgumentException() {
        final var e = assertThrows(IllegalArgumentException.class,
                () -> DistributionValidator.requireFinite(Double.NEGATIVE_INFINITY, NAME));

        assertTrue(e.getMessage().startsWith(NAME));
    }

    /**
     * A positive value is returned.
     */
    @Test
    void requirePositive_whenValueIsPositive_returnsValue() {
        assertEquals(VALUE, DistributionValidator.requirePositive(VALUE, NAME));
    }

    /**
     * The smallest positive value is returned.
     */
    @Test
    void requirePositive_whenValueIsSmallestPositive_returnsValue() {
        assertEquals(Double.MIN_VALUE, DistributionValidator.requirePositive(Double.MIN_VALUE, NAME));
    }

    /**
     * Zero is rejected.
     */
    @Test
    void requirePositive_whenValueIsZero_throwsIllegalArgumentException() {
        final var e = assertThrows(IllegalArgumentException.class,
                () -> DistributionValidator.requirePositive(0.0, NAME));

        assertTrue(e.getMessage().startsWith(NAME));
    }

    /**
     * A negative value is rejected.
     */
    @Test
    void requirePositive_whenValueIsNegative_throwsIllegalArgumentException() {
        final var e = assertThrows(IllegalArgumentException.class,
                () -> DistributionValidator.requirePositive(NEGATIVE_VALUE, NAME));

        assertTrue(e.getMessage().startsWith(NAME));
    }

    /**
     * NaN is rejected.
     */
    @Test
    void requirePositive_whenValueIsNaN_throwsIllegalArgumentException() {
        final var e = assertThrows(IllegalArgumentException.class,
                () -> DistributionValidator.requirePositive(Double.NaN, NAME));

        assertTrue(e.getMessage().startsWith(NAME));
    }

    /**
     * Positive infinity is rejected.
     */
    @Test
    void requirePositive_whenValueIsPositiveInfinity_throwsIllegalArgumentException() {
        final var e = assertThrows(IllegalArgumentException.class,
                () -> DistributionValidator.requirePositive(Double.POSITIVE_INFINITY, NAME));

        assertTrue(e.getMessage().startsWith(NAME));
    }

    /**
     * Negative infinity is rejected.
     */
    @Test
    void requirePositive_whenValueIsNegativeInfinity_throwsIllegalArgumentException() {
        final var e = assertThrows(IllegalArgumentException.class,
                () -> DistributionValidator.requirePositive(Double.NEGATIVE_INFINITY, NAME));

        assertTrue(e.getMessage().startsWith(NAME));
    }

    /**
     * A probability inside the range is returned.
     */
    @Test
    void requireProbability_whenValueIsInsideRange_returnsValue() {
        assertEquals(PROBABILITY, DistributionValidator.requireProbability(PROBABILITY));
    }

    /**
     * Zero is rejected.
     */
    @Test
    void requireProbability_whenValueIsZero_throwsIllegalArgumentException() {
        final var e = assertThrows(IllegalArgumentException.class,
                () -> DistributionValidator.requireProbability(0.0));

        assertTrue(e.getMessage().startsWith(PROBABILITY_NAME));
    }

    /**
     * One is rejected.
     */
    @Test
    void requireProbability_whenValueIsOne_throwsIllegalArgumentException() {
        final var e = assertThrows(IllegalArgumentException.class,
                () -> DistributionValidator.requireProbability(1.0));

        assertTrue(e.getMessage().startsWith(PROBABILITY_NAME));
    }

    /**
     * A negative value is rejected.
     */
    @Test
    void requireProbability_whenValueIsNegative_throwsIllegalArgumentException() {
        final var e = assertThrows(IllegalArgumentException.class,
                () -> DistributionValidator.requireProbability(NEGATIVE_VALUE));

        assertTrue(e.getMessage().startsWith(PROBABILITY_NAME));
    }

    /**
     * A value greater than one is rejected.
     */
    @Test
    void requireProbability_whenValueIsAboveOne_throwsIllegalArgumentException() {
        final var e = assertThrows(IllegalArgumentException.class,
                () -> DistributionValidator.requireProbability(ABOVE_ONE));

        assertTrue(e.getMessage().startsWith(PROBABILITY_NAME));
    }

    /**
     * NaN is rejected.
     */
    @Test
    void requireProbability_whenValueIsNaN_throwsIllegalArgumentException() {
        final var e = assertThrows(IllegalArgumentException.class,
                () -> DistributionValidator.requireProbability(Double.NaN));

        assertTrue(e.getMessage().startsWith(PROBABILITY_NAME));
    }

    /**
     * Positive infinity is rejected.
     */
    @Test
    void requireProbability_whenValueIsPositiveInfinity_throwsIllegalArgumentException() {
        final var e = assertThrows(IllegalArgumentException.class,
                () -> DistributionValidator.requireProbability(Double.POSITIVE_INFINITY));

        assertTrue(e.getMessage().startsWith(PROBABILITY_NAME));
    }

    /**
     * Negative infinity is rejected.
     */
    @Test
    void requireProbability_whenValueIsNegativeInfinity_throwsIllegalArgumentException() {
        final var e = assertThrows(IllegalArgumentException.class,
                () -> DistributionValidator.requireProbability(Double.NEGATIVE_INFINITY));

        assertTrue(e.getMessage().startsWith(PROBABILITY_NAME));
    }
}
