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

import java.util.Random;

/**
 * Generates pseudo-random values following a triangular distribution with minimum {@code a}, maximum {@code b} and
 * mode {@code c}, where {@code a < b} and {@code a <= c <= b}. The degenerate modes {@code c = a} and {@code c = b}
 * are supported.
 * <p>
 * Values lie in the support {@code [a, b]}, up to floating point rounding. They are obtained by inversion
 * (<i>Numerical Recipes, 3rd Edition</i>, §7.3): the closed-form inverse cumulative distribution function of
 * {@link TriangularDist} is evaluated at a uniform value in {@code (0, 1)}. Since the support is bounded by finite values, generated values never overflow a double. As in any
 * {@link DistributionRandomizer}, integer values are truncated towards zero and saturated at the limits of their type,
 * and float values are infinite if they do not fit in a float.
 * </p>
 * <p>
 * By default, {@code a} is {@link #DEFAULT_A}, {@code b} is {@link #DEFAULT_B} and {@code c} is {@link #DEFAULT_C}.
 * </p>
 */
public final class TriangularRandomizer extends ParametricRandomizer<TriangularDist> {

    /**
     * Minimum of the support used if none is provided.
     */
    public static final double DEFAULT_A = 0.0;

    /**
     * Maximum of the support used if none is provided.
     */
    public static final double DEFAULT_B = 1.0;

    /**
     * Mode used if none is provided.
     */
    public static final double DEFAULT_C = 0.5;

    /**
     * Distribution followed by the generated values, which holds the parameters.
     */
    private final TriangularDist distribution;

    /**
     * Constructor using default parameters and a default {@link Random} instance.
     */
    public TriangularRandomizer() {
        this(new Random());
    }

    /**
     * Constructor using a default {@link Random} instance.
     *
     * @param a minimum of the support.
     * @param b maximum of the support.
     * @param c mode.
     * @throws IllegalArgumentException if a parameter is not finite, a is not lower than b, b - a overflows or c
     *                                  is not between a and b.
     */
    public TriangularRandomizer(final double a, final double b, final double c) {
        this(new Random(), a, b, c);
    }

    /**
     * Constructor using default parameters.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @throws NullPointerException if {@code internalRandom} is {@code null}.
     */
    public TriangularRandomizer(final Random internalRandom) {
        this(internalRandom, DEFAULT_A, DEFAULT_B, DEFAULT_C);
    }

    /**
     * Constructor.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @param a              minimum of the support.
     * @param b              maximum of the support.
     * @param c              mode.
     * @throws NullPointerException     if {@code internalRandom} is {@code null}.
     * @throws IllegalArgumentException if a parameter is not finite, a is not lower than b, b - a overflows or c
     *                                  is not between a and b.
     */
    public TriangularRandomizer(final Random internalRandom, final double a, final double b, final double c) {
        super(internalRandom);
        distribution = new TriangularDist(a, b, c);
    }

    /**
     * Constructor using a default {@link Random} instance and the parameters of the provided distribution.
     *
     * @param distribution distribution whose parameters are copied.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     */
    public TriangularRandomizer(final TriangularDist distribution) {
        this(new Random(), distribution);
    }

    /**
     * Constructor using the parameters of the provided distribution.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @param distribution   distribution whose parameters are copied.
     * @throws NullPointerException if {@code internalRandom} or {@code distribution} is {@code null}.
     */
    public TriangularRandomizer(final Random internalRandom, final TriangularDist distribution) {
        super(internalRandom);
        this.distribution = new TriangularDist(distribution);
    }

    /**
     * Gets the minimum of the support.
     *
     * @return the minimum.
     */
    public double getA() {
        return distribution.getA();
    }

    /**
     * Gets the maximum of the support.
     *
     * @return the maximum.
     */
    public double getB() {
        return distribution.getB();
    }

    /**
     * Gets the mode.
     *
     * @return the mode.
     */
    public double getC() {
        return distribution.getC();
    }

    /**
     * Sets all the parameters at once. If they are not valid, this instance is left unmodified.
     *
     * @param a minimum of the support.
     * @param b maximum of the support.
     * @param c mode.
     * @throws IllegalArgumentException if a parameter is not finite, a is not lower than b, b - a overflows or c
     *                                  is not between a and b.
     */
    public void setParameters(final double a, final double b, final double c) {
        distribution.setParameters(a, b, c);
    }

    /**
     * Gets the distribution followed by the generated values.
     *
     * @return a new instance on each call, holding the parameters of this randomizer.
     */
    @Override
    public TriangularDist getDistribution() {
        return new TriangularDist(distribution);
    }

    /**
     * Sets the parameters of this randomizer to those of the provided distribution, which are copied.
     *
     * @param distribution distribution whose parameters are copied.
     * @throws NullPointerException if {@code distribution} is {@code null} (this instance is left unmodified).
     */
    @Override
    public void setDistribution(final TriangularDist distribution) {
        this.distribution.copyFrom(distribution);
    }

    /**
     * Returns next random value following the triangular distribution.
     *
     * @return next random value.
     */
    @Override
    public double nextDouble() {
        return generate(distribution);
    }

    /**
     * Returns the type of this randomizer.
     *
     * @return {@link RandomizerType#TRIANGULAR_RANDOMIZER}.
     */
    @Override
    public RandomizerType getType() {
        return RandomizerType.TRIANGULAR_RANDOMIZER;
    }

    /**
     * Generates a value following the provided distribution, using the internal random.
     *
     * @param sampled distribution followed by the generated value, already validated.
     * @return generated value.
     */
    @Override
    protected double generate(final TriangularDist sampled) {
        return sampled.invcdf(nextOpenUniform());
    }
}
