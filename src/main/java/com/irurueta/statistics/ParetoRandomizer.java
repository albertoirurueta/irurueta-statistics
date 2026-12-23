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
 * Generates pseudo-random values following a Pareto (type I) distribution with scale {@code xm > 0} (the minimum
 * value) and shape {@code alpha > 0}, as defined by {@link ParetoDist}. By default, {@code xm} is equal to
 * {@link #DEFAULT_XM} and {@code alpha} to {@link #DEFAULT_ALPHA}.
 * <p>
 * Generated values are never lower than {@code xm}. They are obtained by the inverse transform method (<i>Numerical
 * Recipes, 3rd Edition</i>, §7.3), that is, by evaluating the inverse cumulative distribution function
 * {@code xm * (1 - u)^(-1 / alpha)} at a uniform value {@code u} in (0, 1).
 * </p>
 * <p>
 * The distribution is heavy-tailed: for small values of {@code alpha}, or very large values of {@code xm}, a value
 * that does not fit in a double is returned as {@link Double#POSITIVE_INFINITY}. {@code NaN} is never returned.
 * </p>
 * <p>
 * Instances are not thread-safe.
 * </p>
 */
public final class ParetoRandomizer extends ParametricRandomizer<ParetoDist> {

    /**
     * Scale parameter used if none is provided.
     */
    public static final double DEFAULT_XM = 1.0;

    /**
     * Shape parameter used if none is provided.
     */
    public static final double DEFAULT_ALPHA = 1.0;

    /**
     * Distribution of the generated values, which holds and validates the parameters.
     */
    private final ParetoDist distribution;

    /**
     * Constructor using default parameters and a default {@link Random} instance.
     */
    public ParetoRandomizer() {
        this(new Random());
    }

    /**
     * Constructor using a default {@link Random} instance.
     *
     * @param xm    scale parameter, that is, the minimum value of the generated values.
     * @param alpha shape parameter.
     * @throws IllegalArgumentException if {@code xm} or {@code alpha} are not finite or not greater than zero.
     */
    public ParetoRandomizer(final double xm, final double alpha) {
        this(new Random(), xm, alpha);
    }

    /**
     * Constructor using default parameters.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @throws NullPointerException if {@code internalRandom} is {@code null}.
     */
    public ParetoRandomizer(final Random internalRandom) {
        this(internalRandom, DEFAULT_XM, DEFAULT_ALPHA);
    }

    /**
     * Constructor.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @param xm             scale parameter, that is, the minimum value of the generated values.
     * @param alpha          shape parameter.
     * @throws NullPointerException     if {@code internalRandom} is {@code null}.
     * @throws IllegalArgumentException if {@code xm} or {@code alpha} are not finite or not greater than zero.
     */
    public ParetoRandomizer(final Random internalRandom, final double xm, final double alpha) {
        super(internalRandom);
        distribution = new ParetoDist(xm, alpha);
    }

    /**
     * Constructor using a default {@link Random} instance and the parameters of the provided distribution.
     *
     * @param distribution distribution whose parameters are copied.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     */
    public ParetoRandomizer(final ParetoDist distribution) {
        this(new Random(), distribution);
    }

    /**
     * Constructor using the parameters of the provided distribution.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @param distribution   distribution whose parameters are copied.
     * @throws NullPointerException if {@code internalRandom} or {@code distribution} is {@code null}.
     */
    public ParetoRandomizer(final Random internalRandom, final ParetoDist distribution) {
        super(internalRandom);
        this.distribution = new ParetoDist(distribution);
    }

    /**
     * Gets the scale parameter.
     *
     * @return the minimum value of the generated values.
     */
    public double getXm() {
        return distribution.getXm();
    }

    /**
     * Sets the scale parameter.
     *
     * @param xm minimum value of the generated values.
     * @throws IllegalArgumentException if {@code xm} is not finite or not greater than zero.
     */
    public void setXm(final double xm) {
        distribution.setXm(xm);
    }

    /**
     * Gets the shape parameter.
     *
     * @return the shape parameter.
     */
    public double getAlpha() {
        return distribution.getAlpha();
    }

    /**
     * Sets the shape parameter.
     *
     * @param alpha shape parameter.
     * @throws IllegalArgumentException if {@code alpha} is not finite or not greater than zero.
     */
    public void setAlpha(final double alpha) {
        distribution.setAlpha(alpha);
    }

    /**
     * Gets the distribution followed by the generated values.
     *
     * @return a new instance on each call, holding the parameters of this randomizer.
     */
    @Override
    public ParetoDist getDistribution() {
        return new ParetoDist(distribution);
    }

    /**
     * Sets the parameters of this randomizer to those of the provided distribution, which are copied.
     *
     * @param distribution distribution whose parameters are copied.
     * @throws NullPointerException if {@code distribution} is {@code null} (this instance is left unmodified).
     */
    @Override
    public void setDistribution(final ParetoDist distribution) {
        this.distribution.copyFrom(distribution);
    }

    /**
     * Returns next random value following the Pareto distribution of this instance.
     *
     * @return next random value, not lower than {@code xm}, or {@link Double#POSITIVE_INFINITY} if it does not fit
     * in a double.
     */
    @Override
    public double nextDouble() {
        return generate(distribution);
    }

    /**
     * Gets the type of this randomizer.
     *
     * @return {@link RandomizerType#PARETO_RANDOMIZER}.
     */
    @Override
    public RandomizerType getType() {
        return RandomizerType.PARETO_RANDOMIZER;
    }

    /**
     * Generates a value following the provided distribution, using the internal random.
     *
     * @param sampled distribution followed by the generated value, already validated.
     * @return generated value.
     */
    @Override
    protected double generate(final ParetoDist sampled) {
        return sampled.invcdf(nextOpenUniform());
    }
}
