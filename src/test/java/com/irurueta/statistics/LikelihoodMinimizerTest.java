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

import java.util.function.ToDoubleFunction;

import org.junit.jupiter.api.Test;

/**
 * Tests of {@link LikelihoodMinimizer}.
 */
class LikelihoodMinimizerTest {

    /**
     * Largest error of the solutions.
     */
    private static final double TOLERANCE = 1e-6;

    /**
     * Position of the lowest of the two minima.
     */
    private static final double MINIMUM = 2.0;

    /**
     * Function with a local minimum near -2 and the global one near 2.
     */
    private static final ToDoubleFunction<double[]> TWO_WELLS = v -> {
        final var d = v[0] * v[0] - MINIMUM * MINIMUM;
        return d * d - v[0] * TOLERANCE;
    };

    /**
     * Initial displacement.
     */
    private static final double[] STEP = {0.1};

    /**
     * The best of the solutions reached from several starting points is returned.
     */
    @Test
    void minimize_whenSeveralMinima_returnsLowest() throws MaxIterationsExceededException {
        final var result = LikelihoodMinimizer.minimize(TWO_WELLS, STEP, new double[]{-MINIMUM},
                new double[]{MINIMUM}, new double[]{-MINIMUM});

        assertEquals(MINIMUM, result[0], TOLERANCE);
    }

    /**
     * A search that does not converge does not discard the others.
     */
    @Test
    void minimize_whenOneStartFails_returnsOtherSolution() throws MaxIterationsExceededException {
        final ToDoubleFunction<double[]> f = v -> v[0] < 0.0 ? Double.POSITIVE_INFINITY : TWO_WELLS.applyAsDouble(v);

        final var result = LikelihoodMinimizer.minimize(f, STEP, new double[]{-MINIMUM}, new double[]{MINIMUM});

        assertEquals(MINIMUM, result[0], TOLERANCE);
    }

    /**
     * An exception is thrown when no search converges.
     */
    @Test
    void minimize_whenAllStartsFail_throwsMaxIterationsExceededException() {
        final var start = new double[]{MINIMUM};

        assertThrows(MaxIterationsExceededException.class,
                () -> LikelihoodMinimizer.minimize(v -> Double.POSITIVE_INFINITY, STEP, start));
    }
}
