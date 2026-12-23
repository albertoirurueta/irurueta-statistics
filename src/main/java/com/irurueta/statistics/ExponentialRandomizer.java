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
 * Generates pseudo-random values following an exponential distribution with rate {@code beta}, supported on
 * {@code x >= 0}. By default, the rate is {@link #DEFAULT_BETA}.
 * <p>
 * Values are generated with the inverse transform method (Numerical Recipes 3rd ed. section 7.3): a uniform value
 * {@code u} in (0, 1) is mapped through the inverse cumulative distribution function
 * {@code -log(1 - u) / beta} (see {@link ExponentialDist}).
 * </p>
 * <p>
 * Generated values are never {@code NaN}. For rates so small that a value does not fit in a double, the generated
 * value is infinite.
 * </p>
 */
public final class ExponentialRandomizer extends ParametricRandomizer<ExponentialDist> {

    /**
     * Rate used if none is provided.
     */
    public static final double DEFAULT_BETA = 1.0;

    /**
     * Distribution followed by generated values.
     */
    private final ExponentialDist distribution;

    /**
     * Constructor using a default {@link Random} instance and {@link #DEFAULT_BETA}.
     */
    public ExponentialRandomizer() {
        this(new Random());
    }

    /**
     * Constructor using a default {@link Random} instance.
     *
     * @param beta rate of the distribution.
     * @throws IllegalArgumentException if {@code beta} is not finite and greater than zero.
     */
    public ExponentialRandomizer(final double beta) {
        this(new Random(), beta);
    }

    /**
     * Constructor using {@link #DEFAULT_BETA}.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @throws NullPointerException if {@code internalRandom} is {@code null}.
     */
    public ExponentialRandomizer(final Random internalRandom) {
        this(internalRandom, DEFAULT_BETA);
    }

    /**
     * Constructor.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @param beta           rate of the distribution.
     * @throws NullPointerException     if {@code internalRandom} is {@code null}.
     * @throws IllegalArgumentException if {@code beta} is not finite and greater than zero.
     */
    public ExponentialRandomizer(final Random internalRandom, final double beta) {
        super(internalRandom);
        distribution = new ExponentialDist(beta);
    }

    /**
     * Constructor using a default {@link Random} instance and the parameters of the provided distribution.
     *
     * @param distribution distribution whose parameters are copied.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     */
    public ExponentialRandomizer(final ExponentialDist distribution) {
        this(new Random(), distribution);
    }

    /**
     * Constructor using the parameters of the provided distribution.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @param distribution   distribution whose parameters are copied.
     * @throws NullPointerException if {@code internalRandom} or {@code distribution} is {@code null}.
     */
    public ExponentialRandomizer(final Random internalRandom, final ExponentialDist distribution) {
        super(internalRandom);
        this.distribution = new ExponentialDist(distribution);
    }

    /**
     * Gets the rate of the distribution.
     *
     * @return rate of the distribution.
     */
    public double getBeta() {
        return distribution.getBeta();
    }

    /**
     * Sets the rate of the distribution.
     *
     * @param beta rate of the distribution.
     * @throws IllegalArgumentException if {@code beta} is not finite and greater than zero (this instance is left
     *                                  unmodified).
     */
    public void setBeta(final double beta) {
        distribution.setBeta(beta);
    }

    /**
     * Gets the distribution followed by the generated values.
     *
     * @return a new instance on each call, holding the parameters of this randomizer.
     */
    @Override
    public ExponentialDist getDistribution() {
        return new ExponentialDist(distribution);
    }

    /**
     * Sets the parameters of this randomizer to those of the provided distribution, which are copied.
     *
     * @param distribution distribution whose parameters are copied.
     * @throws NullPointerException if {@code distribution} is {@code null} (this instance is left unmodified).
     */
    @Override
    public void setDistribution(final ExponentialDist distribution) {
        this.distribution.copyFrom(distribution);
    }

    /**
     * Returns next random value following the exponential distribution.
     *
     * @return next random value, greater than or equal to zero.
     */
    @Override
    public double nextDouble() {
        return generate(distribution);
    }

    /**
     * Returns the type of this randomizer.
     *
     * @return {@link RandomizerType#EXPONENTIAL_RANDOMIZER}.
     */
    @Override
    public RandomizerType getType() {
        return RandomizerType.EXPONENTIAL_RANDOMIZER;
    }

    /**
     * Generates a value following the provided distribution, using the internal random.
     *
     * @param sampled distribution followed by the generated value, already validated.
     * @return generated value.
     */
    @Override
    protected double generate(final ExponentialDist sampled) {
        return sampled.invcdf(nextOpenUniform());
    }
}
