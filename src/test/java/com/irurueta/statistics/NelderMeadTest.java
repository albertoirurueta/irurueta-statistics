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

import java.util.function.ToDoubleFunction;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests of {@link NelderMead}.
 */
class NelderMeadTest {

    /**
     * Tolerance of the solutions.
     */
    private static final double TOLERANCE = 1e-6;

    /**
     * Factor of the valley of Rosenbrock's function.
     */
    private static final double ROSENBROCK_FACTOR = 100.0;

    /**
     * Minimum of the one-dimensional functions having a kink.
     */
    private static final double KINK = 0.3;

    /**
     * The minimum of a quadratic function of three variables is found.
     *
     * @throws MaxIterationsExceededException if the method does not converge.
     */
    @Test
    void minimize_whenQuadratic_returnsMinimum() throws MaxIterationsExceededException {
        final ToDoubleFunction<double[]> f = p -> Math.pow(p[0] - 1.0, 2.0) + Math.pow(p[1] + 2.0, 2.0)
                + Math.pow(p[2] - 3.0, 2.0) + 5.0;

        final var result = NelderMead.minimize(f, new double[]{0.0, 0.0, 0.0}, new double[]{1.0, 1.0, 1.0});

        assertArrayEquals(new double[]{1.0, -2.0, 3.0}, result, TOLERANCE);
    }

    /**
     * The minimum of Rosenbrock's function is found at the end of its curved valley.
     *
     * @throws MaxIterationsExceededException if the method does not converge.
     */
    @Test
    void minimize_whenRosenbrock_returnsMinimum() throws MaxIterationsExceededException {
        final ToDoubleFunction<double[]> f = p -> ROSENBROCK_FACTOR * Math.pow(p[1] - p[0] * p[0], 2.0)
                + Math.pow(1.0 - p[0], 2.0);

        final var result = NelderMead.minimize(f, new double[]{-1.2, 1.0}, new double[]{1.0, 1.0});

        assertArrayEquals(new double[]{1.0, 1.0}, result, TOLERANCE);
    }

    /**
     * Vertices having equal values around the minimum do not stop the search.
     *
     * @throws MaxIterationsExceededException if the method does not converge.
     */
    @Test
    void minimize_whenInitialValuesAreEqual_returnsMinimum() throws MaxIterationsExceededException {
        final ToDoubleFunction<double[]> f = p -> Math.pow(p[0] - 1.0, 2.0);

        final var result = NelderMead.minimize(f, new double[]{0.0}, new double[]{2.0});

        assertArrayEquals(new double[]{1.0}, result, TOLERANCE);
    }

    /**
     * Points evaluating to NaN or positive infinity are avoided.
     *
     * @param unfeasible value marking unfeasible points.
     * @throws MaxIterationsExceededException if the method does not converge.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.POSITIVE_INFINITY})
    void minimize_whenMinimumIsAtUnfeasibleBoundary_returnsBoundary(final double unfeasible)
            throws MaxIterationsExceededException {
        final ToDoubleFunction<double[]> f = p -> p[0] < 1.0 ? unfeasible : p[0] + p[1] * p[1];

        final var result = NelderMead.minimize(f, new double[]{3.0, 1.0}, new double[]{-4.0, 1.0});

        assertArrayEquals(new double[]{1.0, 0.0}, result, TOLERANCE);
    }

    /**
     * An unfeasible starting point is left when another vertex is feasible.
     *
     * @throws MaxIterationsExceededException if the method does not converge.
     */
    @Test
    void minimize_whenStartIsUnfeasible_returnsMinimum() throws MaxIterationsExceededException {
        final ToDoubleFunction<double[]> f = p -> p[0] <= 0.0 ? Double.NaN : p[0] - Math.log(p[0]);

        final var result = NelderMead.minimize(f, new double[]{-1.0}, new double[]{3.0});

        assertArrayEquals(new double[]{1.0}, result, TOLERANCE);
    }

    /**
     * A function whose values never get close to each other stops once the simplex cannot be reduced.
     *
     * @throws MaxIterationsExceededException if the method does not converge.
     */
    @Test
    void minimize_whenMinimumIsSharp_returnsMinimum() throws MaxIterationsExceededException {
        final ToDoubleFunction<double[]> f = p -> Math.pow(Math.abs(p[0] - KINK), 0.01);

        final var result = NelderMead.minimize(f, new double[]{0.0}, new double[]{1.0});

        assertArrayEquals(new double[]{KINK}, result, TOLERANCE);
    }

    /**
     * A function without any feasible point does not converge.
     */
    @Test
    void minimize_whenEverythingIsUnfeasible_throwsMaxIterationsExceededException() {
        final var start = new double[]{0.0, 0.0};
        final var step = new double[]{1.0, 1.0};

        assertThrows(MaxIterationsExceededException.class,
                () -> NelderMead.minimize(p -> Double.NaN, start, step));
    }

    /**
     * Inconsistent or invalid starting points and displacements are rejected.
     */
    @Test
    void minimize_whenArgumentsAreInvalid_throwsIllegalArgumentException() {
        final ToDoubleFunction<double[]> f = p -> 0.0;
        final var empty = new double[0];
        final var one = new double[]{1.0};
        final var two = new double[]{1.0, 1.0};
        final var zero = new double[]{0.0};
        final var nan = new double[]{Double.NaN};

        assertThrows(IllegalArgumentException.class, () -> NelderMead.minimize(f, empty, empty));
        assertThrows(IllegalArgumentException.class, () -> NelderMead.minimize(f, one, two));
        assertThrows(IllegalArgumentException.class, () -> NelderMead.minimize(f, one, zero));
        assertThrows(IllegalArgumentException.class, () -> NelderMead.minimize(f, nan, one));
        assertThrows(IllegalArgumentException.class, () -> NelderMead.minimize(f, one, nan));
    }
}
