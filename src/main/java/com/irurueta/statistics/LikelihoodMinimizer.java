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

import java.util.function.ToDoubleFunction;

/**
 * Minimizes negative log likelihoods with {@link NelderMead} from one or several starting points.
 */
final class LikelihoodMinimizer {

    /**
     * Prevents instantiation of this utility class.
     */
    private LikelihoodMinimizer() {
    }

    /**
     * Searches the minimum of a function from every starting point, keeping the best solution. Searches that do not
     * converge are ignored while any other one does.
     *
     * @param f      function to be minimized.
     * @param step   initial displacement along each dimension.
     * @param starts starting points, at least one.
     * @return point where the lowest value has been found.
     * @throws MaxIterationsExceededException if no search converges.
     */
    static double[] minimize(final ToDoubleFunction<double[]> f, final double[] step, final double[]... starts)
            throws MaxIterationsExceededException {
        double[] best = null;
        var bestValue = Double.POSITIVE_INFINITY;
        MaxIterationsExceededException failure = null;
        for (final var start : starts) {
            try {
                final var solution = NelderMead.minimize(f, start, step);
                final var value = f.applyAsDouble(solution);
                if (best == null || value < bestValue) {
                    best = solution;
                    bestValue = value;
                }
            } catch (final MaxIterationsExceededException e) {
                failure = e;
            }
        }
        if (best == null) {
            throw failure;
        }
        return best;
    }
}
