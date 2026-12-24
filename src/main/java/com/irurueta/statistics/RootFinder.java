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

import java.util.function.DoubleUnaryOperator;

/**
 * Finds a root of a one-dimensional function within a bracketing interval using Brent's method, which combines
 * bisection, the secant method and inverse quadratic interpolation.
 * <p>
 * See Numerical Recipes (3rd Edition), section 9.3.
 * </p>
 */
final class RootFinder {

    /**
     * Maximum number of iterations.
     */
    private static final int MAX_ITERATIONS = 200;

    /**
     * Relative precision of the root.
     */
    private static final double RELATIVE_TOLERANCE = 2.0 * Math.ulp(1.0);

    /**
     * Absolute precision of the root, only relevant for roots at or very close to zero.
     */
    private static final double ABSOLUTE_TOLERANCE = Double.MIN_NORMAL;

    /**
     * Factor used to compute half of a length.
     */
    private static final double HALF = 0.5;

    /**
     * Factor bounding the step obtained by interpolation with respect to the size of the bracket.
     */
    private static final double BRACKET_FACTOR = 3.0;

    /**
     * Constructor. Prevents instantiation of this utility class.
     */
    private RootFinder() {
    }

    /**
     * Finds a root of a function between two points where it has different signs.
     *
     * @param f     continuous function whose root is searched.
     * @param lower one end of the bracketing interval.
     * @param upper the other end of the bracketing interval.
     * @return a point of the interval where the function is zero, up to double precision.
     * @throws IllegalArgumentException       if an end is not finite, if the function has the same sign at both ends
     *                                        or if it evaluates to NaN.
     * @throws MaxIterationsExceededException if the method does not converge.
     */
    static double find(final DoubleUnaryOperator f, final double lower, final double upper)
            throws MaxIterationsExceededException {
        var a = DistributionValidator.requireFinite(lower, "lower");
        var b = DistributionValidator.requireFinite(upper, "upper");
        var fa = evaluate(f, a);
        var fb = evaluate(f, b);
        if (fa > 0.0 && fb > 0.0 || fa < 0.0 && fb < 0.0) {
            throw new IllegalArgumentException("function must change sign between lower and upper");
        }

        // b is the best estimate, a is the previous one and the root is always between b and c
        var c = b;
        var fc = fb;
        var d = 0.0;
        var e = 0.0;
        for (var i = 0; i < MAX_ITERATIONS; i++) {
            if (fb > 0.0 && fc > 0.0 || fb < 0.0 && fc < 0.0) {
                c = a;
                fc = fa;
                d = b - a;
                e = d;
            }
            if (Math.abs(fc) < Math.abs(fb)) {
                a = b;
                b = c;
                c = a;
                fa = fb;
                fb = fc;
                fc = fa;
            }

            final var tolerance = RELATIVE_TOLERANCE * Math.abs(b) + ABSOLUTE_TOLERANCE;
            final var middle = HALF * (c - b);
            if (Math.abs(middle) <= tolerance || Math.abs(fb) <= 0.0) {
                return b;
            }

            if (Math.abs(e) >= tolerance && Math.abs(fa) > Math.abs(fb)) {
                // attempt inverse quadratic interpolation, or the secant method if only two points are distinct
                final var s = fb / fa;
                double p;
                double q;
                if (Double.compare(a, c) == 0) {
                    p = 2.0 * middle * s;
                    q = 1.0 - s;
                } else {
                    final var t = fa / fc;
                    final var r = fb / fc;
                    p = s * (2.0 * middle * t * (t - r) - (b - a) * (r - 1.0));
                    q = (t - 1.0) * (r - 1.0) * (s - 1.0);
                }
                if (p > 0.0) {
                    q = -q;
                }
                p = Math.abs(p);
                final var bound = Math.min(BRACKET_FACTOR * middle * q - Math.abs(tolerance * q), Math.abs(e * q));
                if (2.0 * p < bound) {
                    e = d;
                    d = p / q;
                } else {
                    d = middle;
                    e = d;
                }
            } else {
                // bounds are decreasing too slowly, use bisection
                d = middle;
                e = d;
            }

            a = b;
            fa = fb;
            b += Math.abs(d) > tolerance ? d : Math.copySign(tolerance, middle);
            fb = evaluate(f, b);
        }
        throw new MaxIterationsExceededException("root finding did not converge");
    }

    /**
     * Evaluates the function, rejecting undefined values.
     *
     * @param f function to be evaluated.
     * @param x point where the function is evaluated.
     * @return value of the function.
     * @throws IllegalArgumentException if the function evaluates to NaN.
     */
    private static double evaluate(final DoubleUnaryOperator f, final double x) {
        final var value = f.applyAsDouble(x);
        if (Double.isNaN(value)) {
            throw new IllegalArgumentException("function must not evaluate to NaN");
        }
        return value;
    }
}
