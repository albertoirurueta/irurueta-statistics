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
 * Natural logarithm of the beta function, accurate for large parameters, where the difference of logarithms of the
 * gamma function cancels and its rounding errors prevent minimizations from converging.
 */
final class LogBeta {

    /**
     * Parameters from this value on are evaluated with Stirling's series.
     */
    private static final double LARGE = 30.0;

    /**
     * Logarithm of the square root of 2 pi.
     */
    private static final double LOG_SQRT_TWO_PI = 0.5 * Math.log(2.0 * Math.PI);

    /**
     * First coefficient of Stirling's series.
     */
    private static final double C1 = 1.0 / 12.0;

    /**
     * Second coefficient of Stirling's series.
     */
    private static final double C3 = -1.0 / 360.0;

    /**
     * Third coefficient of Stirling's series.
     */
    private static final double C5 = 1.0 / 1260.0;

    /**
     * Offset of the exponents of Stirling's formula.
     */
    private static final double HALF = 0.5;

    /**
     * Prevents instantiation of this utility class.
     */
    private LogBeta() {
    }

    /**
     * Evaluates the logarithm of the beta function.
     *
     * @param a first parameter, greater than zero.
     * @param b second parameter, greater than zero.
     * @return logarithm of B(a, b).
     */
    static double logBeta(final double a, final double b) {
        final var small = Math.min(a, b);
        final var large = Math.max(a, b);
        final var sum = a + b;
        if (large < LARGE) {
            return Gamma.gammln(small) + Gamma.gammln(large) - Gamma.gammln(sum);
        }

        final var logRatio = Math.log1p(small / large);
        if (small < LARGE) {
            final var difference = small * Math.log(large) + (sum - HALF) * logRatio - small
                    + correction(sum) - correction(large);
            return Gamma.gammln(small) - difference;
        }
        return LOG_SQRT_TWO_PI + (small - HALF) * Math.log(small / sum) - (large - HALF) * logRatio
                - HALF * Math.log(sum) + correction(small) + correction(large) - correction(sum);
    }

    /**
     * Evaluates the series correcting Stirling's formula.
     *
     * @param x argument of the gamma function.
     * @return correction of the logarithm of the gamma function.
     */
    private static double correction(final double x) {
        final var inverse = 1.0 / x;
        final var square = inverse * inverse;
        return inverse * (C1 + square * (C3 + square * C5));
    }
}
