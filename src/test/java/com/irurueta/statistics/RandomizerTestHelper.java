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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;

/**
 * Utility methods used by tests to verify that the values of a randomizer follow a distribution, using the
 * Kolmogorov-Smirnov test.
 */
final class RandomizerTestHelper {

    /**
     * Number of values drawn from a randomizer.
     */
    private static final int SAMPLES = 100000;

    /**
     * Critical value of the Kolmogorov-Smirnov statistic for a significance of 0.1%, to be divided by the square
     * root of the number of samples.
     */
    private static final double CRITICAL_VALUE = 1.95;

    /**
     * Prevents instantiation of this utility class.
     */
    private RandomizerTestHelper() {
    }

    /**
     * Asserts that the values of a randomizer follow a continuous distribution. Distributions having atoms, such as
     * those caused by rounding, are supported.
     *
     * @param randomizer   randomizer generating the values; must be seeded so that the result is reproducible.
     * @param distribution expected distribution.
     * @throws MaxIterationsExceededException if the cumulative distribution function cannot be computed.
     */
    static void assertFollows(final Randomizer randomizer, final ContinuousDistribution distribution)
            throws MaxIterationsExceededException {
        final var values = sortedValues(randomizer);

        var distance = 0.0;
        for (var i = 0; i < values.length; i++) {
            final var below = distribution.cdf(Math.nextDown(values[i])) - (double) i / values.length;
            final var above = (double) (i + 1) / values.length - distribution.cdf(values[i]);
            distance = Math.max(distance, Math.max(below, above));
        }

        assertDistance(distance);
    }

    /**
     * Asserts that the values of a randomizer follow a discrete distribution.
     *
     * @param randomizer   randomizer generating the values; must be seeded so that the result is reproducible.
     * @param distribution expected distribution.
     * @throws MaxIterationsExceededException if the cumulative distribution function cannot be computed.
     */
    static void assertFollows(final Randomizer randomizer, final DiscreteDistribution distribution)
            throws MaxIterationsExceededException {
        final var values = sortedValues(randomizer);
        for (final var value : values) {
            assertEquals(Math.rint(value), value, "value is not an integer");
        }

        final var min = (int) values[0];
        final var max = (int) values[values.length - 1];

        // starting below the smallest value also detects probability that is never generated
        var distance = 0.0;
        var count = 0;
        for (var k = (long) min - 1; k <= max; k++) {
            while (count < values.length && values[count] <= k) {
                count++;
            }
            final var empirical = (double) count / values.length;
            distance = Math.max(distance, Math.abs(empirical - distribution.cdf((int) k)));
        }

        assertDistance(distance);
    }

    /**
     * Draws values from a randomizer.
     *
     * @param randomizer randomizer generating the values.
     * @return the values in ascending order.
     */
    private static double[] sortedValues(final Randomizer randomizer) {
        final var values = randomizer.nextDoubles(SAMPLES);
        Arrays.sort(values);
        return values;
    }

    /**
     * Asserts that a Kolmogorov-Smirnov statistic is below its critical value.
     *
     * @param distance largest distance between the empirical and the theoretical cumulative distribution functions.
     */
    private static void assertDistance(final double distance) {
        final var limit = CRITICAL_VALUE / Math.sqrt(SAMPLES);
        assertTrue(distance < limit, () -> "distance " + distance + " is not below " + limit);
    }
}
