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
 * Regularized incomplete beta function I_x(a, b) and its inverse, following
 * Numerical Recipes, 3rd Edition, section 6.4.
 * This class is stateless and thread safe.
 */
public final class Beta {

    /**
     * Quadrature is used instead of the continued fraction when both parameters exceed this value.
     */
    private static final double SWITCH = 3000.0;

    /**
     * Maximum number of iterations of the continued fraction.
     */
    private static final int MAX_FRACTION_ITERATIONS = 10000;

    /**
     * Maximum number of iterations to invert the function. It is large enough to bisect the whole [0, 1]
     * interval down to the smallest double.
     */
    private static final int MAX_INVERSE_ITERATIONS = 2000;

    /**
     * Relative size of a Halley step below which the inverse is considered converged.
     */
    private static final double INVERSE_TOLERANCE = 1e-10;

    /**
     * Epsilon for double. It is related to machine precision.
     */
    private static final double EPS = Math.ulp(1.0);

    /**
     * Smallest magnitude allowed for the terms of the continued fraction.
     */
    private static final double FPMIN = Double.MIN_VALUE / EPS;

    /**
     * Number of standard deviations from the mean to the far integration limit of the quadrature.
     */
    private static final double LIMIT_MEAN_FACTOR = 10.0;

    /**
     * Number of standard deviations from x to the far integration limit of the quadrature.
     */
    private static final double LIMIT_X_FACTOR = 5.0;

    /**
     * First numerator coefficient of the normal quantile approximation used by the initial guess.
     */
    private static final double GUESS_A0 = 2.30753;

    /**
     * Second numerator coefficient of the normal quantile approximation used by the initial guess.
     */
    private static final double GUESS_A1 = 0.27061;

    /**
     * First denominator coefficient of the normal quantile approximation used by the initial guess.
     */
    private static final double GUESS_B1 = 0.99229;

    /**
     * Second denominator coefficient of the normal quantile approximation used by the initial guess.
     */
    private static final double GUESS_B2 = 0.04481;

    /**
     * Constant 3 of the initial guess.
     */
    private static final double THREE = 3.0;

    /**
     * Constant 5 of the initial guess.
     */
    private static final double FIVE = 5.0;

    /**
     * Constant 6 of the initial guess.
     */
    private static final double SIX = 6.0;

    /**
     * Constructor.
     * Prevents instantiation.
     */
    private Beta() {
    }

    /**
     * Returns the regularized incomplete beta function I_x(a, b).
     *
     * @param a first parameter, must be greater than zero.
     * @param b second parameter, must be greater than zero.
     * @param x point where the function is evaluated, between 0 and 1.
     * @return value of the incomplete beta function, between 0 and 1.
     * @throws IllegalArgumentException       if either a or b are not positive or x is outside [0, 1].
     * @throws MaxIterationsExceededException if convergence cannot be reached.
     */
    public static double betai(final double a, final double b, final double x)
            throws MaxIterationsExceededException {
        checkParameters(a, b);
        if (!(x >= 0.0 && x <= 1.0)) {
            throw new IllegalArgumentException("x must be between 0 and 1");
        }

        if (x == 0.0 || x == 1.0) {
            return x;
        }
        if (a > SWITCH && b > SWITCH) {
            return betaiapprox(a, b, x);
        }

        final var bt = Math.exp(Gamma.gammln(a + b) - Gamma.gammln(a) - Gamma.gammln(b)
                + a * Math.log(x) + b * Math.log1p(-x));
        if (x < (a + 1.0) / (a + b + 2.0)) {
            return bt * betacf(a, b, x) / a;
        } else {
            return 1.0 - bt * betacf(b, a, 1.0 - x) / b;
        }
    }

    /**
     * Inverse function on x of I_x(a, b).
     * Returns x such that I_x(a, b) = p.
     *
     * @param p probability. Values of 0 or less return 0, and values of 1 or greater return 1.
     * @param a first parameter, must be greater than zero.
     * @param b second parameter, must be greater than zero.
     * @return inverse value, between 0 and 1.
     * @throws IllegalArgumentException       if either a or b are not positive or p is not a number.
     * @throws MaxIterationsExceededException if convergence cannot be reached.
     */
    public static double invbetai(final double p, final double a, final double b)
            throws MaxIterationsExceededException {
        checkParameters(a, b);
        if (Double.isNaN(p)) {
            throw new IllegalArgumentException("p must be a number");
        }

        if (p <= 0.0) {
            return 0.0;
        }
        if (p >= 1.0) {
            return 1.0;
        }

        final var a1 = a - 1.0;
        final var b1 = b - 1.0;
        final var afac = Gamma.gammln(a + b) - Gamma.gammln(a) - Gamma.gammln(b);
        var lo = 0.0;
        var hi = 1.0;
        var x = initialGuess(p, a, b);
        if (!(x > lo && x < hi)) {
            x = 0.5;
        }

        for (var i = 0; i < MAX_INVERSE_ITERATIONS; i++) {
            final var err = betai(a, b, x) - p;
            if (err == 0.0) {
                return x;
            }
            if (err < 0.0) {
                lo = x;
            } else {
                hi = x;
            }

            // Halley step
            final var pdf = Math.exp(a1 * Math.log(x) + b1 * Math.log1p(-x) + afac);
            final var u = err / pdf;
            // u is divided before the subtraction because a1 / x overflows for tiny values of x
            final var t = u / (1.0 - 0.5 * Math.min(1.0, a1 * (u / x) - b1 * (u / (1.0 - x))));
            var next = x - t;
            // x may be very close to 1, so the step is compared to the distance to the closest end
            if (Double.isFinite(pdf)
                    && (Math.abs(t) <= INVERSE_TOLERANCE * Math.min(x, 1.0 - x) || Double.compare(next, x) == 0)) {
                return Math.min(Math.max(next, lo), hi);
            }
            if (!(next > lo && next < hi)) {
                next = 0.5 * (lo + hi);
                if (next <= lo || next >= hi) {
                    // there is no representable value left inside the bracket
                    return x;
                }
            }
            x = next;
        }

        throw new MaxIterationsExceededException();
    }

    /**
     * Checks that the parameters of the beta function are positive.
     *
     * @param a first parameter.
     * @param b second parameter.
     * @throws IllegalArgumentException if either a or b are not positive.
     */
    private static void checkParameters(final double a, final double b) {
        if (!(a > 0.0 && b > 0.0)) {
            throw new IllegalArgumentException("a and b must be positive");
        }
    }

    /**
     * Evaluates the continued fraction of the incomplete beta function by the modified Lentz's method.
     *
     * @param a first parameter.
     * @param b second parameter.
     * @param x point where the fraction is evaluated.
     * @return value of the continued fraction.
     * @throws MaxIterationsExceededException if maximum number of iterations is exceeded.
     */
    private static double betacf(final double a, final double b, final double x)
            throws MaxIterationsExceededException {
        final var qab = a + b;
        final var qap = a + 1.0;
        final var qam = a - 1.0;
        var c = 1.0;
        var d = 1.0 / awayFromZero(1.0 - qab * x / qap);
        var h = d;
        for (var m = 1; m < MAX_FRACTION_ITERATIONS; m++) {
            final var m2 = 2.0 * m;
            // even step of the recurrence
            var aa = m * (b - m) * x / ((qam + m2) * (a + m2));
            d = 1.0 / awayFromZero(1.0 + aa * d);
            c = awayFromZero(1.0 + aa / c);
            h *= d * c;
            // odd step of the recurrence
            aa = -(a + m) * (qab + m) * x / ((a + m2) * (qap + m2));
            d = 1.0 / awayFromZero(1.0 + aa * d);
            c = awayFromZero(1.0 + aa / c);
            final var del = d * c;
            h *= del;
            if (Math.abs(del - 1.0) <= EPS) {
                return h;
            }
        }
        throw new MaxIterationsExceededException();
    }

    /**
     * Replaces values too close to zero, which would break the continued fraction.
     *
     * @param value a term of the continued fraction.
     * @return the value, or a tiny positive number if its magnitude is too small.
     */
    private static double awayFromZero(final double value) {
        return Math.abs(value) < FPMIN ? FPMIN : value;
    }

    /**
     * Incomplete beta by quadrature, for large values of both parameters.
     *
     * @param a first parameter.
     * @param b second parameter.
     * @param x point where the function is evaluated, strictly between 0 and 1.
     * @return incomplete beta by quadrature.
     */
    private static double betaiapprox(final double a, final double b, final double x) {
        final var a1 = a - 1.0;
        final var b1 = b - 1.0;
        final var mu = a / (a + b);
        final var lnmu = Math.log(mu);
        final var lnmuc = Math.log1p(-mu);
        final var t = Math.sqrt(a * b / ((a + b) * (a + b) * (a + b + 1.0)));
        final var upperTail = x > mu;
        final double xu;
        if (upperTail) {
            xu = Math.min(1.0, Math.max(mu + LIMIT_MEAN_FACTOR * t, x + LIMIT_X_FACTOR * t));
        } else {
            xu = Math.max(0.0, Math.min(mu - LIMIT_MEAN_FACTOR * t, x - LIMIT_X_FACTOR * t));
        }

        var sum = 0.0;
        for (var j = 0; j < GaussLegendreQuadrature.N_GAU; j++) {
            final var node = x + (xu - x) * GaussLegendreQuadrature.Y[j];
            sum += GaussLegendreQuadrature.W[j]
                    * Math.exp(a1 * (Math.log(node) - lnmu) + b1 * (Math.log1p(-node) - lnmuc));
        }
        final var ans = sum * (xu - x) * Math.exp(a1 * lnmu - Gamma.gammln(a) + b1 * lnmuc - Gamma.gammln(b)
                + Gamma.gammln(a + b));

        // the tail is given by the integration direction: the sign of ans cannot be used because ans may
        // underflow to zero
        return upperTail ? 1.0 - ans : -ans;
    }

    /**
     * Returns an approximation of the inverse incomplete beta function used to start the iterations.
     *
     * @param p probability, strictly between 0 and 1.
     * @param a first parameter.
     * @param b second parameter.
     * @return approximate inverse value.
     */
    private static double initialGuess(final double p, final double a, final double b) {
        if (a >= 1.0 && b >= 1.0) {
            final var pp = p < 0.5 ? p : 1.0 - p;
            final var t = Math.sqrt(-2.0 * Math.log(pp));
            var z = (GUESS_A0 + t * GUESS_A1) / (1.0 + t * (GUESS_B1 + t * GUESS_B2)) - t;
            if (p < 0.5) {
                z = -z;
            }
            final var al = (z * z - THREE) / SIX;
            final var h = 2.0 / (1.0 / (2.0 * a - 1.0) + 1.0 / (2.0 * b - 1.0));
            final var w = z * Math.sqrt(al + h) / h
                    - (1.0 / (2.0 * b - 1.0) - 1.0 / (2.0 * a - 1.0)) * (al + FIVE / SIX - 2.0 / (THREE * h));
            return a / (a + b * Math.exp(2.0 * w));
        }

        final var t = Math.exp(a * Math.log(a / (a + b))) / a;
        final var u = Math.exp(b * Math.log(b / (a + b))) / b;
        final var w = t + u;
        if (p < t / w) {
            return Math.pow(a * w * p, 1.0 / a);
        }
        return 1.0 - Math.pow(b * w * (1.0 - p), 1.0 / b);
    }
}
