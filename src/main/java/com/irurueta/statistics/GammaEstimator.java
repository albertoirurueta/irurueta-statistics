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

import java.util.Optional;

/**
 * Maximum likelihood estimator of gamma distributions.
 * <p>
 * The shape {@code alpha} is the root of {@code ln(alpha) - digamma(alpha) = ln(mean) - mean(ln x)}, and the rate is
 * {@code beta = alpha / mean}. Samples must be positive and not all equal.
 * </p>
 */
final class GammaEstimator implements DistributionEstimator<GammaDist> {

    /**
     * Smallest shape for which Stirling's series is used instead of the logarithms and gamma functions, whose
     * differences cancel for large shapes.
     */
    private static final double LARGE_SHAPE = 10.0;

    /**
     * Largest relative distance to a reference for which logarithms of ratios are computed with {@code log1p}.
     */
    private static final double CLOSE_RATIO = 0.5;

    /**
     * Numerator of the lower end of the bracket of the shape, divided by the right-hand side of the equation.
     */
    private static final double LOWER_BRACKET = 0.25;

    /**
     * Numerator of the upper end of the bracket of the shape, divided by the right-hand side of the equation.
     */
    private static final double UPPER_BRACKET = 2.0;

    /**
     * Factor of the reciprocal terms of the asymptotic series.
     */
    private static final double HALF = 0.5;

    /**
     * Smallest shape for which the cumulative distribution function is computed with the approximation of Wilson
     * and Hilferty, since the incomplete gamma function loses accuracy for huge shapes. Its error is of the order of
     * the reciprocal of the shape.
     */
    private static final double NORMAL_SHAPE = 1e8;

    /**
     * Exponent of the cube root transformation of Wilson and Hilferty.
     */
    private static final double THIRD = 1.0 / 3.0;

    /**
     * Denominator of the correction of the mean in the approximation of Wilson and Hilferty.
     */
    private static final double NINE = 9.0;

    /**
     * Factor of the square root of the shape in the approximation of Wilson and Hilferty.
     */
    private static final double THREE = 3.0;

    /**
     * Logarithm of the square root of two pi.
     */
    private static final double LOG_SQRT_2PI = HALF * Math.log(2.0 * Math.PI);

    /**
     * Coefficients, for increasing powers of {@code x^-2}, of the series of {@code ln x - digamma(x) - 1 / (2 x)}
     * once multiplied by {@code x^-2}.
     */
    private static final double[] DIGAMMA_SERIES = {
        1.0 / 12.0, -1.0 / 120.0, 1.0 / 252.0, -1.0 / 240.0, 1.0 / 132.0
    };

    /**
     * Coefficients, for increasing powers of {@code x^-2}, of Stirling's series of the logarithm of the gamma
     * function once multiplied by {@code 1 / x}.
     */
    private static final double[] STIRLING_SERIES = {1.0 / 12.0, -1.0 / 360.0, 1.0 / 1260.0, -1.0 / 1680.0};

    /**
     * {@inheritDoc}
     */
    @Override
    public DistributionType getType() {
        return DistributionType.GAMMA;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<GammaDist> estimate(final SampleSummary samples) throws MaxIterationsExceededException {
        final var min = samples.min();
        if (!(min > 0.0 && samples.max() > min)) {
            return Optional.empty();
        }

        final var mean = samples.mean();
        // the linear term sums zero, and subtracting it cancels the rounding error of the mean
        final var s = -samples.sum(x -> logRatio(x, mean) - (x - mean) / mean) / samples.getCount();
        final var upper = UPPER_BRACKET / s;
        if (!(s > 0.0 && Double.isFinite(upper))) {
            return Optional.empty();
        }

        // 1 / (2 a) < ln(a) - digamma(a) < 1 / a, so the root is always bracketed
        final var alpha = RootFinder.find(a -> logMinusDigamma(a) - s, LOWER_BRACKET / s, upper);
        final var beta = alpha / mean;
        if (!(beta > 0.0 && Double.isFinite(beta))) {
            return Optional.empty();
        }
        return Optional.of(new GammaDist(alpha, beta));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double logP(final double x, final GammaDist distribution) {
        final var alpha = distribution.getAlpha();
        final var beta = distribution.getBeta();
        if (x > 0.0) {
            return logDensity(x, alpha, beta);
        }
        return x < 0.0 ? Double.NEGATIVE_INFINITY : Math.log(distribution.p(x));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double cdf(final double x, final GammaDist distribution) throws MaxIterationsExceededException {
        final var alpha = distribution.getAlpha();
        return isLargeShape(alpha) ? largeShapeCdf(x, alpha, distribution.getBeta()) : distribution.cdf(x);
    }

    /**
     * Indicates whether the cumulative distribution function of a gamma distribution must be computed with
     * {@link #largeShapeCdf(double, double, double)}.
     *
     * @param alpha shape.
     * @return true if the shape is too large for the incomplete gamma function to be accurate.
     */
    static boolean isLargeShape(final double alpha) {
        return alpha >= NORMAL_SHAPE;
    }

    /**
     * Evaluates the cumulative distribution function of a gamma distribution with a huge shape, using the
     * approximation of Wilson and Hilferty: the cube root of the variable divided by its mean is nearly normal, with
     * mean {@code 1 - 1 / (9 alpha)} and variance {@code 1 / (9 alpha)}. It is also used for chi squared
     * distributions.
     *
     * @param x     point to be evaluated.
     * @param alpha shape.
     * @param beta  rate.
     * @return probability of a value lower than or equal to x.
     */
    static double largeShapeCdf(final double x, final double alpha, final double beta) {
        if (!(x > 0.0)) {
            return 0.0;
        }
        if (x == Double.POSITIVE_INFINITY) {
            return 1.0;
        }
        final var u = (beta * x - alpha) / alpha;
        // the cube root minus one is computed without cancellation close to the mean
        final var logRatio = Math.abs(u) < CLOSE_RATIO
                ? Math.log1p(u)
                : Math.log(beta) + Math.log(x) - Math.log(alpha);
        final var deviation = Math.expm1(THIRD * logRatio) + 1.0 / (NINE * alpha);
        return NormalDist.cdf(THREE * Math.sqrt(alpha) * deviation, 0.0, 1.0);
    }

    /**
     * Computes the logarithm of the density of a gamma distribution at a positive point. It is also used for chi
     * squared distributions, which are gamma distributions.
     *
     * @param x     positive point to be evaluated.
     * @param alpha shape.
     * @param beta  rate.
     * @return logarithm of the density, negative infinity only if it overflows.
     */
    static double logDensity(final double x, final double alpha, final double beta) {
        final var z = beta * x;
        if (Double.isInfinite(z)) {
            return Double.NEGATIVE_INFINITY;
        }

        // the logarithm of z is split so that it remains finite when the product underflows
        if (alpha < LARGE_SHAPE) {
            return Math.log(beta) + (alpha - 1.0) * (Math.log(beta) + Math.log(x)) - z - Gamma.gammln(alpha);
        }

        final var u = (z - alpha) / alpha;
        final var deviation = Math.abs(u) < CLOSE_RATIO
                ? Math.log1p(u) - u
                : Math.log(beta) + Math.log(x) - Math.log(alpha) - u;
        final var inverse = 1.0 / alpha;
        return alpha * deviation + HALF * Math.log(alpha) - LOG_SQRT_2PI - Math.log(x)
                - inverse * polynomial(STIRLING_SERIES, inverse * inverse);
    }

    /**
     * Computes the logarithm of the ratio of two positive numbers, keeping precision when they are close and without
     * overflow or underflow when they are not.
     *
     * @param x         positive numerator.
     * @param reference positive denominator.
     * @return {@code ln(x / reference)}.
     */
    static double logRatio(final double x, final double reference) {
        final var u = (x - reference) / reference;
        return Math.abs(u) < CLOSE_RATIO ? Math.log1p(u) : Math.log(x) - Math.log(reference);
    }

    /**
     * Computes {@code ln(a) - digamma(a)}, using the asymptotic series for large arguments to avoid cancellation.
     *
     * @param a positive argument.
     * @return the difference, which is positive and decreasing.
     */
    private static double logMinusDigamma(final double a) {
        if (a < LARGE_SHAPE) {
            return Math.log(a) - Digamma.digamma(a);
        }
        final var inverse = 1.0 / a;
        final var square = inverse * inverse;
        return HALF * inverse + square * polynomial(DIGAMMA_SERIES, square);
    }

    /**
     * Evaluates a polynomial.
     *
     * @param coefficients coefficients for increasing powers.
     * @param x            point to be evaluated.
     * @return value of the polynomial.
     */
    private static double polynomial(final double[] coefficients, final double x) {
        var result = 0.0;
        for (var i = coefficients.length - 1; i >= 0; i--) {
            result = result * x + coefficients[i];
        }
        return result;
    }
}
