/*
 * Copyright (C) 2015 Alberto Irurueta Carro (alberto@irurueta.com)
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

import java.io.Serial;
import java.io.Serializable;

/**
 * Defines the gamma function, which is a function that extends the concept of
 * factorials from natural to real and complex numbers (except zero and negative
 * integer values).
 * If argument of gamma function is natural and positive, then it relates to
 * factorials as: Gamma(n) = (n - 1)!
 */
public class Gamma extends GaussLegendreQuadrature implements Serializable {

    /**
     * Maximum number of logarithm of factorials cached.
     */
    protected static final int MAX_CACHED_LOG_FACTORIALS = 2000;

    /**
     * Serialization version identifier.
     */
    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * Defines when to switch to quadrature method.
     */
    private static final int ASWITCH = 100;

    /**
     * Epsilon for double. It is related to machine precision.
     */
    private static final double EPS = Math.ulp(1.0);

    /**
     * Constant related to machine precision.
     */
    private static final double FPMIN = Double.MIN_VALUE / EPS;

    /**
     * Maximum value supported to estimate factorials for.
     */
    private static final int MAX_FACTORIALS = 170;

    /**
     * Default number of maximum iterations to compute incomplete gamma functions.
     */
    private static final int DEFAULT_MAX_ITERATIONS = 100;

    /**
     * Number of Lanczos coefficients used to compute the logarithm of the gamma function.
     */
    private static final int N_COF = 14;

    /**
     * Lanczos shift constant (g + 0.5) used to compute the logarithm of the gamma function.
     */
    private static final double LANCZOS_SHIFT = 5.24218750000000000;

    /**
     * Lanczos constant term added to the series sum.
     */
    private static final double LANCZOS_SERIES_START = 0.999999999999997092;

    /**
     * Square root of 2 * pi, used by the Lanczos approximation.
     */
    private static final double SQRT_TWO_PI = 2.5066282746310005;

    /**
     * Number of entries of the factorials table (factorials from 0! to 170!).
     */
    private static final int FACTORIALS_TABLE_SIZE = MAX_FACTORIALS + 1;

    /**
     * Multiplier of the square root of a - 1 to obtain the upper integration limit when x &gt; a - 1.
     */
    private static final double UPPER_LIMIT_A_FACTOR = 11.5;

    /**
     * Multiplier of the square root of a - 1 applied to x to obtain the upper integration limit when x &gt; a - 1.
     */
    private static final double UPPER_LIMIT_X_FACTOR = 6.0;

    /**
     * Multiplier of the square root of a - 1 to obtain the lower integration limit when x &lt;= a - 1.
     */
    private static final double LOWER_LIMIT_A_FACTOR = 7.5;

    /**
     * Multiplier of the square root of a - 1 applied to x to obtain the lower integration limit when x &lt;= a - 1.
     */
    private static final double LOWER_LIMIT_X_FACTOR = 5.0;

    /**
     * Minimum value returned by the inverse incomplete gamma function when p is 1 or greater, and
     * multiplier of the square root of a added to it.
     */
    private static final double INVERSE_LARGE_VALUE = 100.0;

    /**
     * First numerator coefficient of the initial guess approximation of the inverse incomplete gamma function.
     */
    private static final double INITIAL_GUESS_A0 = 2.30753;

    /**
     * Second numerator coefficient of the initial guess approximation of the inverse incomplete gamma function.
     */
    private static final double INITIAL_GUESS_A1 = 0.27061;

    /**
     * First denominator coefficient of the initial guess approximation of the inverse incomplete gamma function.
     */
    private static final double INITIAL_GUESS_B1 = 0.99229;

    /**
     * Second denominator coefficient of the initial guess approximation of the inverse incomplete gamma function.
     */
    private static final double INITIAL_GUESS_B2 = 0.04481;

    /**
     * Constant 9 of the Wilson-Hilferty approximation used for the initial guess when a &gt; 1.
     */
    private static final double WILSON_HILFERTY_NINE = 9.0;

    /**
     * Constant 3 of the Wilson-Hilferty approximation used for the initial guess when a &gt; 1.
     */
    private static final double WILSON_HILFERTY_THREE = 3.0;

    /**
     * Exponent of the cube in the Wilson-Hilferty initial guess of the inverse
     * incomplete gamma function.
     */
    private static final double CUBE_EXPONENT = 3.0;

    /**
     * Minimum initial guess value for the inverse incomplete gamma function.
     */
    private static final double MIN_INITIAL_GUESS = 1.0e-3;

    /**
     * First coefficient of the initial guess approximation of the inverse incomplete gamma function when a &lt;= 1.
     */
    private static final double SMALL_A_COEFFICIENT_1 = 0.253;

    /**
     * Second coefficient of the initial guess approximation of the inverse incomplete gamma function when a &lt;= 1.
     */
    private static final double SMALL_A_COEFFICIENT_2 = 0.12;

    /**
     * Maximum number of iterations to refine the inverse incomplete gamma function.
     */
    private static final int INVERSE_MAX_ITERATIONS = 500;

    /**
     * Factor used to move away from a bound of the inverse incomplete gamma function when the other bound is
     * not known yet.
     */
    private static final double BRACKET_FACTOR = 16.0;

    /**
     * Coefficients for computation of logarithm of gamma function.
     */
    private static final double[] COF = {
        57.1562356658629235, -59.5979603554754912,
        14.1360979747417471, -0.491913816097620199, .339946499848118887e-4,
        .465236289270485756e-4, -.983744753048795646e-4, .158088703224912494e-3,
        -.210264441724104883e-3, .217439618115212643e-3, -.164318106536763890e-3,
        .844182239838527433e-4, -.261908384015814087e-4, .368991826595316234e-5
    };

    /**
     * Logarithm of gamma function.
     */
    private double gln;

    /**
     * Returns logarithm of gamma function.
     *
     * @return logarithm of gamma function.
     */
    public double getGln() {
        return gln;
    }

    /**
     * Returns the value ln(gamma(xx)) for xx &gt; 0.
     *
     * @param xx a value.
     * @return the logarithm of gamma function.
     * @throws IllegalArgumentException if value is negative.
     */
    public static double gammln(final double xx) {
        if (xx <= 0.0) {
            throw new IllegalArgumentException("bad arg in gammln");
        }

        int j;
        double x;
        double tmp;
        double y;
        double ser;

        y = x = xx;
        tmp = x + LANCZOS_SHIFT;
        tmp = (x + 0.5) * Math.log(tmp) - tmp;
        ser = LANCZOS_SERIES_START;
        for (j = 0; j < N_COF; j++) {
            ser += COF[j] / ++y;
        }
        return tmp + Math.log(SQRT_TWO_PI * ser / x);
    }

    /**
     * Returns the factorial of n (n!) as a floating-point number.
     * Factorials up to 22! have exact double precision representations.
     * Factorials from 23! to 170! are approximate due to IEEE double
     * representation.
     * Factorials equal or greater than 170! are out of range.
     *
     * @param n value to compute factorial for.
     * @return factorial of n, (i.e. n!).
     * @throws IllegalArgumentException if provided value generates a factorial
     *                                  that cannot be represented using double precision.
     */
    public static double factrl(final int n) {
        if (n < 0 || n > MAX_FACTORIALS) {
            throw new IllegalArgumentException("factrl out of range");
        }

        return FactorialsHolder.TABLE[n];
    }

    /**
     * Returns logarithm of n!
     *
     * @param n value to compute logarithm of factorial for.
     * @return logarithm of factorial.
     * @throws IllegalArgumentException if provided value is negative.
     */
    public static double factln(final int n) {
        if (n < 0) {
            throw new IllegalArgumentException("negative arg in factln");
        }

        if (n < MAX_CACHED_LOG_FACTORIALS) {
            return LogarithmOfFactorialsHolder.TABLE[n];
        }
        return gammln(n + 1.);
    }

    /**
     * Returns the binomial coefficient (n k) as a floating-point number, which
     * indicates the discrete probability distribution of getting exactly k
     * successes in n trials.
     *
     * @param n number of trials.
     * @param k number of successes.
     * @return binomial value.
     * @throws IllegalArgumentException if either n or k are negative or if k is greater than n.
     */
    public static double bico(final int n, final int k) {
        if (k < 0 || k > n) {
            throw new IllegalArgumentException("bad args in bico");
        }

        if (n < MAX_FACTORIALS + 1) {
            return Math.floor(0.5 + factrl(n) / (factrl(k) * factrl(n - k)));
        }

        // The floor function cleans up round-off error for smaller values of n
        // and k.
        return Math.floor(0.5 + Math.exp(factln(n) - factln(k) - factln(n - k)));
    }

    /**
     * Returns the value of the beta function B(z, w) (aka Euler integral).
     *
     * @param z a parameter.
     * @param w a parameter.
     * @return value of beta function.
     * @throws IllegalArgumentException if either z or w are negative.
     */
    public static double beta(final double z, final double w) {
        return Math.exp(gammln(z) + gammln(w) - gammln(z + w));
    }

    /**
     * Returns the incomplete gamma function P(a,x).
     *
     * @param a a parameter.
     * @param x x parameter.
     * @return value of incomplete gamma function.
     * @throws IllegalArgumentException       if provided values are invalid.
     * @throws MaxIterationsExceededException if convergence cannot be reached.
     */
    public double gammp(final double a, final double x) throws MaxIterationsExceededException {
        if (x < 0.0 || a <= 0.0) {
            throw new IllegalArgumentException("bad args in gammp");
        }

        if (x == 0.0) {
            return 0.0;
        } else if ((int) a >= ASWITCH) {
            return gammpapprox(a, x, 1);
        } else if (x < a + 1.0) {
            return gser(a, x);
        } else {
            return 1.0 - gcf(a, x);
        }
    }

    /**
     * Returns the incomplete gamma function Q(a, x) = 1 - P(a, x).
     *
     * @param a a parameter.
     * @param x x parameter.
     * @return value of incomplete gamma function.
     * @throws IllegalArgumentException       if provided values are invalid.
     * @throws MaxIterationsExceededException if convergence cannot be reached.
     */
    public double gammq(final double a, final double x) throws MaxIterationsExceededException {
        if (x < 0.0 || a <= 0.0) {
            throw new IllegalArgumentException("bad args in gammq");
        }

        if (x == 0.0) {
            return 1.0;
        } else if ((int) a >= ASWITCH) {
            return gammpapprox(a, x, 0);
        } else if (x < a + 1.0) {
            return 1.0 - gser(a, x);
        } else {
            return gcf(a, x);
        }
    }

    /**
     * Inverse function on x of P(a, x).
     * Returns x such that P(a,x) = p for an argument p between 0 and 1.
     *
     * @param p argument p.
     * @param a a parameter.
     * @return inverse value.
     * @throws IllegalArgumentException       if arguments are invalid.
     * @throws MaxIterationsExceededException if maximum number of iterations is
     *                                        exceeded.
     */
    public double invgammp(final double p, final double a) throws MaxIterationsExceededException {
        int j;
        double x;
        double err;
        double t;
        double u;
        final double pp;
        var lna1 = 0.0;
        var afac = 0.0;
        final var a1 = a - 1.0;
        gln = gammln(a);
        if (a <= 0.) {
            throw new IllegalArgumentException("a must be pos in invgammap");
        }
        if (p >= 1.) {
            return Math.max(INVERSE_LARGE_VALUE, a + INVERSE_LARGE_VALUE * Math.sqrt(a));
        }
        if (p <= 0.) {
            return 0.0;
        }
        if (a > 1.) {
            lna1 = Math.log(a1);
            afac = Math.exp(a1 * (lna1 - 1.) - gln);
            pp = p < 0.5 ? p : 1. - p;
            t = Math.sqrt(-2.0 * Math.log(pp));
            x = (INITIAL_GUESS_A0 + t * INITIAL_GUESS_A1)
                    / (1. + t * (INITIAL_GUESS_B1 + t * INITIAL_GUESS_B2)) - t;
            if (p < 0.5) {
                x = -x;
            }
            x = Math.max(MIN_INITIAL_GUESS, a * Math.pow(1. - 1. / (WILSON_HILFERTY_NINE * a)
                    - x / (WILSON_HILFERTY_THREE * Math.sqrt(a)), CUBE_EXPONENT));
        } else {
            t = 1.0 - a * (SMALL_A_COEFFICIENT_1 + a * SMALL_A_COEFFICIENT_2);
            if (p < t) {
                x = Math.pow(p / t, 1. / a);
            } else {
                x = 1. - Math.log(1. - (p - t) / (1. - t));
            }
        }
        if (!(x > MIN_INITIAL_GUESS)) {
            // far lower tail: leading term of the series, P(a, x) = x^a / gamma(a + 1)
            x = Math.exp((Math.log(p) + gammln(a + 1.)) / a);
        }
        // the solution is kept between lo and hi, so that a wrong Halley step can be replaced by a bisection
        var lo = 0.0;
        var hi = Double.POSITIVE_INFINITY;
        for (j = 0; j < INVERSE_MAX_ITERATIONS; j++) {
            if (x <= 0.0) {
                return 0.0;
            }
            err = gammp(a, x) - p;
            if (err < 0.0) {
                lo = x;
            } else {
                hi = x;
            }
            if (a > 1.) {
                t = afac * Math.exp(-(x - a1) + a1 * (Math.log(x) - lna1));
            } else {
                t = Math.exp(-x + a1 * Math.log(x) - gln);
            }
            u = err / t;
            t = u / (1. - 0.5 * Math.min(1., u * ((a - 1.) / x - 1)));
            final var previous = x;
            x -= t;
            if (x <= 0.) {
                x = 0.5 * (x + t);
            }
            if (Math.abs(t) < EPS * x) {
                break;
            }
            if (!(x > lo && x < hi)) {
                x = insideBracket(lo, hi);
                if (!(x > lo && x < hi)) {
                    // there is no representable value left between the bounds
                    return previous;
                }
            }
        }
        return x;
    }

    /**
     * Returns a value between provided bounds of the inverse incomplete gamma function. The geometric mean is
     * used when both bounds are known, because the solution may be many orders of magnitude below the upper one.
     *
     * @param lo lower bound, zero when it is not known yet.
     * @param hi upper bound, infinity when it is not known yet.
     * @return a value between both bounds.
     */
    private static double insideBracket(final double lo, final double hi) {
        if (Double.isInfinite(hi)) {
            return lo * BRACKET_FACTOR;
        }
        if (lo <= 0.0) {
            return hi / BRACKET_FACTOR;
        }
        return Math.sqrt(lo) * Math.sqrt(hi);
    }

    /**
     * Returns the incomplete gamma function P(a, x) evaluated by its series
     * representation.
     *
     * @param a a parameter to obtain its gamma logarithm.
     * @param x x parameter.
     * @return incomplete gamma function.
     * @throws MaxIterationsExceededException if maximum number of iterations is
     *                                        exceeded.
     */
    private double gser(final double a, final double x) throws MaxIterationsExceededException {
        return gser(a, x, DEFAULT_MAX_ITERATIONS);
    }

    /**
     * Returns the incomplete gamma function P(a, x) evaluated by its series
     * representation.
     *
     * @param a             a parameter to obtain its gamma logarithm.
     * @param x             x parameter.
     * @param maxIterations maximum number of iterations.
     * @return incomplete gamma function.
     * @throws MaxIterationsExceededException if maximum number of iterations is
     *                                        exceeded.
     */
    @SuppressWarnings("SameParameterValue")
    private double gser(final double a, final double x, final int maxIterations) throws MaxIterationsExceededException {
        double sum;
        double del;
        double ap;

        gln = gammln(a);
        ap = a;
        del = sum = 1.0 / a;
        for (var i = 1; ; i++) {
            ++ap;
            del *= x / ap;
            sum += del;
            if (Math.abs(del) < Math.abs(sum) * EPS) {
                return sum * Math.exp(-x + a * Math.log(x) - gln);
            }

            if (i >= maxIterations) {
                throw new MaxIterationsExceededException();
            }
        }
    }

    /**
     * Returns the incomplete gamma function Q(a, x) evaluated by its continued
     * fraction representation.
     *
     * @param a a parameter to obtain its gamma logarithm.
     * @param x x parameter.
     * @return incomplete gamma function.
     * @throws MaxIterationsExceededException if maximum number of iterations is
     *                                        exceeded.
     */
    private double gcf(final double a, final double x) throws MaxIterationsExceededException {
        return gcf(a, x, DEFAULT_MAX_ITERATIONS);
    }

    /**
     * Returns the incomplete gamma function Q(a, x) evaluated by its continued
     * fraction representation.
     *
     * @param a             a parameter to obtain its gamma logarithm.
     * @param x             x parameter.
     * @param maxIterations maximum number of iterations.
     * @return incomplete gamma function.
     * @throws MaxIterationsExceededException if maximum number of iterations is
     *                                        exceeded.
     */
    @SuppressWarnings("SameParameterValue")
    private double gcf(final double a, final double x, final int maxIterations) throws MaxIterationsExceededException {
        int i;
        double an;
        double b;
        double c;
        double d;
        double del;
        double h;
        gln = gammln(a);
        b = x + 1.0 - a;
        c = 1.0 / FPMIN;
        d = 1.0 / b;
        h = d;
        for (i = 1; ; i++) {
            an = -i * (i - a);
            b += 2.0;
            d = an * d + b;
            if (Math.abs(d) < FPMIN) {
                d = FPMIN;
            }
            c = b + an / c;
            if (Math.abs(c) < FPMIN) {
                c = FPMIN;
            }
            d = 1.0 / d;
            del = d * c;
            h *= del;
            if (Math.abs(del - 1.0) <= EPS) {
                break;
            }
            if (i >= maxIterations) {
                throw new MaxIterationsExceededException();
            }
        }
        return Math.exp(-x + a * Math.log(x) - gln) * h;
    }

    /**
     * Incomplete gamma by quadrature. Returns P(a, x) or Q(a, x), when psig is
     * 1 or 0 respectively.
     *
     * @param a    a parameter.
     * @param x    x parameter.
     * @param psig a flag.
     * @return incomplete gamma by quadrature.
     */
    private double gammpapprox(final double a, final double x, final int psig) {
        int j;
        final double xu;
        double t;
        double sum;
        final double ans;
        final var a1 = a - 1.0;
        final var lna1 = Math.log(a1);
        final var sqrta1 = Math.sqrt(a1);
        gln = gammln(a);
        final var upperTail = x > a1;
        if (upperTail) {
            xu = Math.max(a1 + UPPER_LIMIT_A_FACTOR * sqrta1, x + UPPER_LIMIT_X_FACTOR * sqrta1);
        } else {
            xu = Math.max(0., Math.min(a1 - LOWER_LIMIT_A_FACTOR * sqrta1, x - LOWER_LIMIT_X_FACTOR * sqrta1));
        }
        sum = 0;
        for (j = 0; j < N_GAU; j++) {
            t = x + (xu - x) * Y[j];
            sum += W[j] * Math.exp(-(t - a1) + a1 * (Math.log(t) - lna1));
        }
        ans = sum * (xu - x) * Math.exp(a1 * (lna1 - 1.) - gln);

        // the tail is given by the integration direction: the sign of ans cannot be used because ans may
        // underflow to zero
        if (psig != 0) {
            return upperTail ? 1.0 - ans : -ans;
        } else {
            return upperTail ? ans : 1.0 + ans;
        }
    }


    /**
     * Holds the table of factorials. The table is built when this class is first used, which the class loader
     * guarantees to happen only once and to be visible to every thread.
     */
    private static final class FactorialsHolder {

        /**
         * Table where factorials are cached for faster access.
         */
        private static final double[] TABLE = build();

        /**
         * Constructor.
         */
        private FactorialsHolder() {
        }

        /**
         * Builds the table of factorials from 0! to 170!.
         *
         * @return table of factorials.
         */
        private static double[] build() {
            final var table = new double[FACTORIALS_TABLE_SIZE];
            table[0] = 1.;
            for (var i = 1; i < FACTORIALS_TABLE_SIZE; i++) {
                table[i] = i * table[i - 1];
            }
            return table;
        }
    }

    /**
     * Holds the table of logarithms of factorials. The table is built when this class is first used, which the
     * class loader guarantees to happen only once and to be visible to every thread.
     */
    private static final class LogarithmOfFactorialsHolder {

        /**
         * Table where logarithms of factorials are cached for faster access.
         */
        private static final double[] TABLE = build();

        /**
         * Constructor.
         */
        private LogarithmOfFactorialsHolder() {
        }

        /**
         * Builds the table of logarithms of factorials.
         *
         * @return table of logarithms of factorials.
         */
        private static double[] build() {
            final var table = new double[MAX_CACHED_LOG_FACTORIALS];
            for (var i = 0; i < MAX_CACHED_LOG_FACTORIALS; i++) {
                table[i] = gammln(i + 1.);
            }
            return table;
        }
    }
}
