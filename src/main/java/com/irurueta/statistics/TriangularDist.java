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
 * Triangular distribution with minimum {@code a}, maximum {@code b} and mode {@code c}, where {@code a < b} and
 * {@code a <= c <= b}.
 * <p>
 * The support is {@code [a, b]}. The density is {@code 2 (x - a) / ((b - a) (c - a))} for {@code a <= x < c},
 * {@code 2 / (b - a)} at {@code x = c} and {@code 2 (b - x) / ((b - a) (b - c))} for {@code c < x <= b}. The degenerate
 * modes {@code c = a} and {@code c = b} are supported.
 * </p>
 */
public final class TriangularDist implements ContinuousDistribution, Copyable<TriangularDist> {

    /**
     * Version of the serialized form of this class.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Divisor of the mean.
     */
    private static final double MEAN_DIVISOR = 3.0;

    /**
     * Divisor of the variance expressed as the sum of the squared differences between parameters.
     */
    private static final double VARIANCE_DIVISOR = 36.0;

    /**
     * Minimum of the support.
     */
    private double a;

    /**
     * Maximum of the support.
     */
    private double b;

    /**
     * Mode.
     */
    private double c;

    /**
     * Constructor.
     *
     * @param a minimum of the support.
     * @param b maximum of the support.
     * @param c mode.
     * @throws IllegalArgumentException if a parameter is not finite, a is not lower than b, b - a overflows or c
     *                                  is not between a and b.
     */
    public TriangularDist(final double a, final double b, final double c) {
        setParameters(a, b, c);
    }

    /**
     * Copy constructor.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    public TriangularDist(final TriangularDist other) {
        copyFrom(other);
    }

    /**
     * Gets the minimum of the support.
     *
     * @return the minimum.
     */
    public double getA() {
        return a;
    }

    /**
     * Gets the maximum of the support.
     *
     * @return the maximum.
     */
    public double getB() {
        return b;
    }

    /**
     * Gets the mode.
     *
     * @return the mode.
     */
    public double getC() {
        return c;
    }

    /**
     * Sets all the parameters at once. If they are not valid, this instance is left unmodified.
     *
     * @param newA minimum of the support.
     * @param newB maximum of the support.
     * @param newC mode.
     * @throws IllegalArgumentException if a parameter is not finite, a is not lower than b, b - a overflows or c
     *                                  is not between a and b.
     */
    public void setParameters(final double newA, final double newB, final double newC) {
        validate(newA, newB, newC);
        a = newA;
        b = newB;
        c = newC;
    }

    /**
     * Evaluates the probability density function (p.d.f.) of a triangular distribution.
     *
     * @param x value where the p.d.f. is evaluated.
     * @param a minimum of the support.
     * @param b maximum of the support.
     * @param c mode.
     * @return density at {@code x}.
     * @throws IllegalArgumentException if a parameter is not finite, a is not lower than b, b - a overflows or c
     *                                  is not between a and b.
     */
    public static double p(final double x, final double a, final double b, final double c) {
        validate(a, b, c);
        if (Double.isNaN(x)) {
            return Double.NaN;
        }
        if (x < a || x > b) {
            return 0.0;
        }
        if (x < c) {
            return 2.0 * ((x - a) / (c - a)) / (b - a);
        }
        if (x > c) {
            return 2.0 * ((b - x) / (b - c)) / (b - a);
        }
        return 2.0 / (b - a);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double p(final double x) {
        return p(x, a, b, c);
    }

    /**
     * Evaluates the cumulative distribution function (c.d.f.) of a triangular distribution, which is
     * {@code (x - a)^2 / ((b - a) (c - a))} for {@code a < x <= c} and {@code 1 - (b - x)^2 / ((b - a) (b - c))} for
     * {@code c < x < b}.
     *
     * @param x value where the c.d.f. is evaluated.
     * @param a minimum of the support.
     * @param b maximum of the support.
     * @param c mode.
     * @return probability of being lower than or equal to {@code x}.
     * @throws IllegalArgumentException if a parameter is not finite, a is not lower than b, b - a overflows or c
     *                                  is not between a and b.
     */
    public static double cdf(final double x, final double a, final double b, final double c) {
        validate(a, b, c);
        if (Double.isNaN(x)) {
            return Double.NaN;
        }
        if (x <= a) {
            return 0.0;
        }
        if (x >= b) {
            return 1.0;
        }
        final var width = b - a;
        if (x <= c) {
            return (x - a) / width * ((x - a) / (c - a));
        }
        // Rearrangement of the upper branch as a sum of non-negative terms, so that it does not cancel.
        return (c - a + (x - c) * ((b - c + (b - x)) / (b - c))) / width;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double cdf(final double x) {
        return cdf(x, a, b, c);
    }

    /**
     * Evaluates the inverse cumulative distribution function of a triangular distribution.
     *
     * @param p probability, between 0 and 1 (both excluded).
     * @param a minimum of the support.
     * @param b maximum of the support.
     * @param c mode.
     * @return value {@code x} for which the c.d.f. is equal to {@code p}.
     * @throws IllegalArgumentException if p is outside its domain, a parameter is not finite, a is not lower than b,
     *                                  b - a overflows or c is not between a and b.
     */
    public static double invcdf(final double p, final double a, final double b, final double c) {
        validate(a, b, c);
        DistributionValidator.requireProbability(p);

        final var width = b - a;
        final var modeProbability = (c - a) / width;
        if (p <= modeProbability) {
            return a + Math.sqrt(p) * Math.sqrt(width) * Math.sqrt(c - a);
        }
        // Rationalized form of b - sqrt((1 - p) (b - a) (b - c)), which does not cancel close to the mode.
        return c + (p * width - (c - a)) / (1.0 + Math.sqrt((1.0 - p) * (width / (b - c))));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double invcdf(final double p) {
        return invcdf(p, a, b, c);
    }

    /**
     * Gets the mean, {@code (a + b + c) / 3}.
     *
     * @return the mean.
     */
    @Override
    public double getMean() {
        return (a + b + c) / MEAN_DIVISOR;
    }

    /**
     * Gets the variance, {@code (a^2 + b^2 + c^2 - a b - a c - b c) / 18}.
     *
     * @return the variance.
     */
    @Override
    public double getVariance() {
        // Equivalent expression based on differences, which does not cancel when parameters are far from zero.
        final var ab = b - a;
        final var ac = c - a;
        final var cb = b - c;
        return (ab * ab + ac * ac + cb * cb) / VARIANCE_DIVISOR;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public TriangularDist copy() {
        return new TriangularDist(this);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void copyFrom(final TriangularDist other) {
        a = other.a;
        b = other.b;
        c = other.c;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void copyTo(final TriangularDist result) {
        result.copyFrom(this);
    }

    /**
     * Validates the parameters of the distribution.
     *
     * @param a minimum of the support.
     * @param b maximum of the support.
     * @param c mode.
     * @throws IllegalArgumentException if a parameter is not finite, a is not lower than b, b - a overflows or c
     *                                  is not between a and b.
     */
    private static void validate(final double a, final double b, final double c) {
        DistributionValidator.requireFinite(a, "a");
        DistributionValidator.requireFinite(b, "b");
        DistributionValidator.requireFinite(c, "c");
        // the width must be positive (a < b) and must not overflow
        DistributionValidator.requirePositive(b - a, "b - a");
        if (c < a || c > b) {
            throw new IllegalArgumentException("c must be between a and b");
        }
    }
}
