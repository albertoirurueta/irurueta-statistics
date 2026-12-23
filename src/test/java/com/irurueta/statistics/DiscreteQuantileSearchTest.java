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
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link DiscreteQuantileSearch}.
 */
class DiscreteQuantileSearchTest {

    /**
     * Probability being searched.
     */
    private static final double P = 0.5;

    /**
     * Expected solution of the search.
     */
    private static final int SOLUTION = 1000;

    /**
     * Largest value of the support.
     */
    private static final int MAX = 5000;

    /**
     * Largest value of a support small enough to be searched exhaustively.
     */
    private static final int SMALL_MAX = 20;

    /**
     * Upper bound for the number of evaluations of a logarithmic search over the whole integer range.
     */
    private static final int MAX_EVALUATIONS = 70;

    /**
     * The solution is found for guesses below, at, above and outside the support.
     */
    @ParameterizedTest
    @ValueSource(ints = {Integer.MIN_VALUE, -5, 0, 1, 998, 999, 1000, 1001, 1002, 4999, 5000, Integer.MAX_VALUE})
    void search_whenAnyGuess_returnsSolution(final int guess) throws MaxIterationsExceededException {
        assertEquals(SOLUTION, DiscreteQuantileSearch.search(P, guess, MAX, k -> step(k, SOLUTION)));
    }

    /**
     * A probability reached exactly at a value returns that value.
     */
    @Test
    void search_whenCdfEqualsProbability_returnsThatValue() throws MaxIterationsExceededException {
        assertEquals(SOLUTION, DiscreteQuantileSearch.search(P, 0, MAX, k -> k >= SOLUTION ? P : 0.0));
    }

    /**
     * Every solution of a small support is found from every guess.
     */
    @Test
    void search_whenSmallSupport_findsEverySolutionFromEveryGuess() throws MaxIterationsExceededException {
        for (var solution = 0; solution <= SMALL_MAX; solution++) {
            final var expected = solution;
            for (var guess = 0; guess <= SMALL_MAX; guess++) {
                assertEquals(expected, DiscreteQuantileSearch.search(P, guess, SMALL_MAX, k -> step(k, expected)));
            }
        }
    }

    /**
     * A solution at the lower bound of the support is found.
     */
    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2500, 5000})
    void search_whenSolutionIsZero_returnsZero(final int guess) throws MaxIterationsExceededException {
        assertEquals(0, DiscreteQuantileSearch.search(P, guess, MAX, k -> step(k, 0)));
    }

    /**
     * A solution at the upper bound of the support is found.
     */
    @ParameterizedTest
    @ValueSource(ints = {0, 2500, 4999, 5000})
    void search_whenSolutionIsMax_returnsMax(final int guess) throws MaxIterationsExceededException {
        assertEquals(MAX, DiscreteQuantileSearch.search(P, guess, MAX, k -> step(k, MAX)));
    }

    /**
     * The upper bound is returned when no value reaches the probability.
     */
    @ParameterizedTest
    @ValueSource(ints = {0, 2500, 5000})
    void search_whenNoValueQualifies_returnsMax(final int guess) throws MaxIterationsExceededException {
        assertEquals(MAX, DiscreteQuantileSearch.search(P, guess, MAX, k -> 0.0));
    }

    /**
     * A support containing only zero returns zero.
     */
    @Test
    void search_whenMaxIsZero_returnsZero() throws MaxIterationsExceededException {
        assertEquals(0, DiscreteQuantileSearch.search(P, SOLUTION, 0, k -> 1.0));
    }

    /**
     * The whole integer range is searched without overflow, staying within the support and using few evaluations.
     */
    @ParameterizedTest
    @CsvSource({
            "0, 0", "0, 2147483646", "0, 2147483647", "1000, 2147483647", "2147483647, 0", "2147483647, 2147483646",
            "2147483647, 2147483647", "1073741824, 3"
    })
    void search_whenMaxIsLargestInteger_returnsSolutionWithoutOverflow(final int guess, final int solution)
            throws MaxIterationsExceededException {
        final var evaluations = new int[1];

        final var result = DiscreteQuantileSearch.search(P, guess, Integer.MAX_VALUE, k -> {
            assertTrue(k >= 0);
            evaluations[0]++;
            return step(k, solution);
        });

        assertEquals(solution, result);
        assertTrue(evaluations[0] <= MAX_EVALUATIONS);
    }

    /**
     * A failure evaluating the cumulative distribution function is propagated.
     */
    @Test
    void search_whenCdfDoesNotConverge_throwsMaxIterationsExceededException() {
        final var failure = new MaxIterationsExceededException();

        final var exception = assertThrows(MaxIterationsExceededException.class,
                () -> DiscreteQuantileSearch.search(P, 0, MAX, k -> {
                    throw failure;
                }));

        assertSame(failure, exception);
    }

    /**
     * Cumulative distribution function of a variable which always takes the same value.
     *
     * @param k     value where the function is evaluated.
     * @param value value taken by the variable.
     * @return 1.0 if k is greater than or equal to value, 0.0 otherwise.
     */
    private static double step(final int k, final int value) {
        return k >= value ? 1.0 : 0.0;
    }
}
