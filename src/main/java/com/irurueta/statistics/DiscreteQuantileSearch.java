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

/**
 * Inverts the cumulative distribution function of a discrete distribution supported on {@code [0, max]}.
 * <p>
 * Starting at an initial guess, a bracket containing the solution is expanded with doubling steps and then bisected, so
 * the number of evaluations grows with the logarithm of the distance between the guess and the solution.
 * </p>
 */
final class DiscreteQuantileSearch {

    /**
     * Value right below the support, where the cumulative distribution function is zero by definition.
     */
    private static final long BELOW_SUPPORT = -1L;

    /**
     * Constructor. Prevents instantiation of this utility class.
     */
    private DiscreteQuantileSearch() {
    }

    /**
     * Finds the smallest {@code k} in {@code [0, max]} for which {@code cdf(k) >= p}.
     *
     * @param p     probability to be reached.
     * @param guess value where the search starts. Values outside {@code [0, max]} are moved to the closest bound.
     * @param max   largest value of the support, which must not be negative.
     * @param cdf   non-decreasing cumulative distribution function, only evaluated within {@code [0, max]}.
     * @return the smallest {@code k} for which {@code cdf(k) >= p}, or {@code max} if no smaller value qualifies.
     * @param <E>   type of the exception thrown by {@code cdf}.
     * @throws E if the evaluation of {@code cdf} fails.
     */
    static <E extends Exception> int search(final double p, final int guess, final int max, final IntCdf<E> cdf)
            throws E {
        final var start = Math.clamp(guess, 0, max);

        // low never qualifies, while high either qualifies or is equal to max
        long low;
        long high;
        var step = 1L;
        if (cdf.cdf(start) >= p) {
            high = start;
            low = high - step;
            while (low > BELOW_SUPPORT && cdf.cdf((int) low) >= p) {
                high = low;
                step *= 2;
                low = high - step;
            }
            low = Math.max(low, BELOW_SUPPORT);
        } else {
            low = start;
            high = low + step;
            while (high < max && cdf.cdf((int) high) < p) {
                low = high;
                step *= 2;
                high = low + step;
            }
            high = Math.min(high, max);
        }

        while (high - low > 1) {
            final var middle = low + (high - low) / 2;
            if (cdf.cdf((int) middle) >= p) {
                high = middle;
            } else {
                low = middle;
            }
        }
        return (int) high;
    }

    /**
     * Cumulative distribution function of a discrete random variable.
     *
     * @param <E> type of the exception thrown by the function.
     */
    @FunctionalInterface
    interface IntCdf<E extends Exception> {

        /**
         * Evaluates the cumulative distribution function.
         *
         * @param k value where the function is evaluated.
         * @return probability of the random variable being lower than or equal to {@code k}.
         * @throws E if the evaluation fails, for instance because a numerical computation does not converge.
         */
        double cdf(int k) throws E;
    }
}
