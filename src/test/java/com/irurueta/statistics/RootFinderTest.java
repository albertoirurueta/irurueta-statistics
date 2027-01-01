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

import java.util.function.DoubleUnaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests of {@link RootFinder}.
 */
class RootFinderTest {

    /**
     * Tolerance of the comparisons.
     */
    private static final double TOLERANCE = 1e-12;

    /**
     * Square of the root searched by several tests.
     */
    private static final double SQUARE = 2.0;

    /**
     * Upper end of the interval containing the square root.
     */
    private static final double UPPER = 2.0;

    /**
     * Root of the cosine function between zero and two.
     */
    private static final double HALF_PI = Math.PI / 2.0;

    /**
     * Huge end of an interval that cannot be bisected down to a tiny root within the allowed iterations.
     */
    private static final double HUGE = 1e300;

    /**
     * The root of a polynomial is found.
     *
     * @throws MaxIterationsExceededException if the method does not converge.
     */
    @Test
    void find_whenFunctionChangesSign_returnsRoot() throws MaxIterationsExceededException {
        assertEquals(Math.sqrt(SQUARE), RootFinder.find(x -> x * x - SQUARE, 0.0, UPPER), TOLERANCE);
    }

    /**
     * The order of the ends of the interval does not matter.
     *
     * @throws MaxIterationsExceededException if the method does not converge.
     */
    @Test
    void find_whenEndsAreReversed_returnsRoot() throws MaxIterationsExceededException {
        assertEquals(HALF_PI, RootFinder.find(Math::cos, UPPER, 0.0), TOLERANCE);
    }

    /**
     * A very flat function, which defeats interpolation, is solved by bisection.
     *
     * @throws MaxIterationsExceededException if the method does not converge.
     */
    @Test
    void find_whenFunctionIsFlat_returnsRoot() throws MaxIterationsExceededException {
        final DoubleUnaryOperator f = x -> Math.pow(x - 1.0, 9.0);

        assertEquals(1.0, RootFinder.find(f, 0.0, 1.5), TOLERANCE);
    }

    /**
     * A root at zero is found.
     *
     * @throws MaxIterationsExceededException if the method does not converge.
     */
    @Test
    void find_whenRootIsZero_returnsZero() throws MaxIterationsExceededException {
        assertEquals(0.0, RootFinder.find(Math::expm1, -1.0, UPPER), TOLERANCE);
    }

    /**
     * A root at an end of the interval is returned.
     *
     * @throws MaxIterationsExceededException if the method does not converge.
     */
    @Test
    void find_whenRootIsAnEnd_returnsEnd() throws MaxIterationsExceededException {
        assertEquals(1.0, RootFinder.find(x -> x - 1.0, 1.0, UPPER), TOLERANCE);
        assertEquals(UPPER, RootFinder.find(x -> x - UPPER, 1.0, UPPER), TOLERANCE);
    }

    /**
     * A function with the same sign at both ends is rejected.
     */
    @Test
    void find_whenNoSignChange_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> RootFinder.find(x -> x * x + 1.0, -1.0, 1.0));
        assertThrows(IllegalArgumentException.class, () -> RootFinder.find(x -> -x * x - 1.0, -1.0, 1.0));
    }

    /**
     * A function evaluating to NaN is rejected.
     */
    @Test
    void find_whenFunctionIsNaN_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> RootFinder.find(Math::log, -1.0, UPPER));
    }

    /**
     * Ends that are not finite are rejected.
     */
    @Test
    void find_whenEndIsNotFinite_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> RootFinder.find(x -> x, Double.NaN, 1.0));
        assertThrows(IllegalArgumentException.class,
                () -> RootFinder.find(x -> x, -1.0, Double.POSITIVE_INFINITY));
    }

    /**
     * A tiny discontinuity within a huge interval cannot be located within the allowed iterations.
     */
    @Test
    void find_whenTooManyIterationsNeeded_throwsMaxIterationsExceededException() {
        final DoubleUnaryOperator f = x -> x > 1.0 / HUGE ? 1.0 : -1.0;

        assertThrows(MaxIterationsExceededException.class, () -> RootFinder.find(f, -HUGE, HUGE));
    }
}
