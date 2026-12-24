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
 * Computes the digamma function, which is the logarithmic derivative of the gamma function.
 * <p>
 * The recurrence {@code digamma(x) = digamma(x + 1) - 1 / x} is applied until the argument is large enough for the
 * asymptotic series to be accurate to double precision. See Numerical Recipes (3rd Edition), section 6.1, for the
 * gamma function, whose derivative is not covered there.
 * </p>
 */
final class Digamma {

    /**
     * Name of the argument used in error messages.
     */
    private static final String ARGUMENT_NAME = "x";

    /**
     * Smallest argument for which the asymptotic series is used.
     */
    private static final double ASYMPTOTIC_THRESHOLD = 10.0;

    /**
     * Factor of the reciprocal of the argument in the asymptotic series.
     */
    private static final double HALF = 0.5;

    /**
     * Coefficient of {@code x^-2} in the asymptotic series.
     */
    private static final double C2 = 1.0 / 12.0;

    /**
     * Coefficient of {@code x^-4} in the asymptotic series.
     */
    private static final double C4 = 1.0 / 120.0;

    /**
     * Coefficient of {@code x^-6} in the asymptotic series.
     */
    private static final double C6 = 1.0 / 252.0;

    /**
     * Coefficient of {@code x^-8} in the asymptotic series.
     */
    private static final double C8 = 1.0 / 240.0;

    /**
     * Coefficient of {@code x^-10} in the asymptotic series.
     */
    private static final double C10 = 1.0 / 132.0;

    /**
     * Constructor. Prevents instantiation of this utility class.
     */
    private Digamma() {
    }

    /**
     * Evaluates the digamma function.
     *
     * @param x point where the function is evaluated.
     * @return value of the digamma function, which is negative infinity if it overflows close to zero.
     * @throws IllegalArgumentException if x is NaN, infinite, zero or negative.
     */
    static double digamma(final double x) {
        DistributionValidator.requirePositive(x, ARGUMENT_NAME);
        final var shifts = (int) Math.ceil(Math.max(0.0, ASYMPTOTIC_THRESHOLD - x));
        var shift = 0.0;
        for (var i = 0; i < shifts; i++) {
            shift -= 1.0 / (x + i);
        }
        final var z = x + shifts;

        final var inverse = 1.0 / z;
        final var square = inverse * inverse;
        final var series = square * (C2 - square * (C4 - square * (C6 - square * (C8 - square * C10))));
        return shift + Math.log(z) - HALF * inverse - series;
    }
}
