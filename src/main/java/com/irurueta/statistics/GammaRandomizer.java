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
 * Generates pseudo-random values following a gamma distribution of shape {@code alpha > 0} and rate
 * {@code beta > 0}, whose support is {@code x >= 0}. A value is a standard gamma value of shape {@code alpha}
 * divided by {@code beta}.
 * <p>
 * Gamma values are generated with the method of G. Marsaglia and W. W. Tsang, "A simple method for generating gamma
 * variables", ACM Transactions on Mathematical Software 26 (2000), as <i>Numerical Recipes, 3rd Edition</i> does in
 * section 7.3.
 * </p>
 * <p>
 * A value that does not fit in a double, which may happen for a very small rate, is returned as
 * {@link Double#POSITIVE_INFINITY}, and a value too close to zero, which is frequent for a very small shape, is
 * returned as 0.
 * </p>
 */
public final class GammaRandomizer extends ParametricRandomizer<GammaDist> {

    /**
     * Default shape parameter.
     */
    public static final double DEFAULT_ALPHA = 1.0;

    /**
     * Default rate parameter.
     */
    public static final double DEFAULT_BETA = 1.0;

    /**
     * Distribution followed by the generated values, which holds the parameters.
     */
    private final GammaDist distribution;

    /**
     * Constructor using default parameters.
     */
    public GammaRandomizer() {
        this(DEFAULT_ALPHA, DEFAULT_BETA);
    }

    /**
     * Constructor.
     *
     * @param alpha shape parameter, finite and greater than zero.
     * @param beta  rate parameter, finite and greater than zero.
     * @throws IllegalArgumentException if any parameter is invalid.
     */
    public GammaRandomizer(final double alpha, final double beta) {
        this(new Random(), alpha, beta);
    }

    /**
     * Constructor using the parameters of a distribution, which are copied.
     *
     * @param distribution distribution whose parameters are copied.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     */
    public GammaRandomizer(final GammaDist distribution) {
        this(new Random(), distribution);
    }

    /**
     * Constructor using default parameters.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @throws NullPointerException if {@code internalRandom} is {@code null}.
     */
    public GammaRandomizer(final Random internalRandom) {
        this(internalRandom, DEFAULT_ALPHA, DEFAULT_BETA);
    }

    /**
     * Constructor.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @param alpha          shape parameter, finite and greater than zero.
     * @param beta           rate parameter, finite and greater than zero.
     * @throws NullPointerException     if {@code internalRandom} is {@code null}.
     * @throws IllegalArgumentException if any parameter is invalid.
     */
    public GammaRandomizer(final Random internalRandom, final double alpha, final double beta) {
        super(internalRandom);
        distribution = new GammaDist(alpha, beta);
    }

    /**
     * Constructor using the parameters of a distribution, which are copied.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @param distribution   distribution whose parameters are copied.
     * @throws NullPointerException if {@code internalRandom} or {@code distribution} is {@code null}.
     */
    public GammaRandomizer(final Random internalRandom, final GammaDist distribution) {
        super(internalRandom);
        this.distribution = new GammaDist(distribution);
    }

    /**
     * Gets the shape parameter.
     *
     * @return shape parameter.
     */
    public double getAlpha() {
        return distribution.getAlpha();
    }

    /**
     * Sets the shape parameter.
     *
     * @param alpha shape parameter, finite and greater than zero.
     * @throws IllegalArgumentException if the value is invalid.
     */
    public void setAlpha(final double alpha) {
        distribution.setAlpha(alpha);
    }

    /**
     * Gets the rate parameter.
     *
     * @return rate parameter.
     */
    public double getBeta() {
        return distribution.getBeta();
    }

    /**
     * Sets the rate parameter.
     *
     * @param beta rate parameter, finite and greater than zero.
     * @throws IllegalArgumentException if the value is invalid.
     */
    public void setBeta(final double beta) {
        distribution.setBeta(beta);
    }

    /**
     * Returns the distribution followed by the generated values.
     *
     * @return a new instance on each call, holding the parameters of this randomizer.
     */
    @Override
    public GammaDist getDistribution() {
        return new GammaDist(distribution);
    }

    /**
     * Sets the parameters of this randomizer to those of the provided distribution, which are copied.
     *
     * @param distribution distribution whose parameters are copied.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     */
    @Override
    public void setDistribution(final GammaDist distribution) {
        this.distribution.copyFrom(distribution);
    }

    /**
     * Returns next random value following the distribution.
     *
     * @return next random value, greater than or equal to zero, possibly {@link Double#POSITIVE_INFINITY}.
     */
    @Override
    public double nextDouble() {
        return generate(distribution);
    }

    /**
     * Gets the type of this randomizer.
     *
     * @return {@link RandomizerType#GAMMA_RANDOMIZER}.
     */
    @Override
    public RandomizerType getType() {
        return RandomizerType.GAMMA_RANDOMIZER;
    }

    /**
     * Generates a value following the provided distribution, using the internal random.
     *
     * @param sampled distribution followed by the generated value, already validated.
     * @return generated value, in the same range as the values of {@link #nextDouble()}.
     */
    @Override
    protected double generate(final GammaDist sampled) {
        return GammaSampler.next(getInternalRandom(), sampled.getAlpha()) / sampled.getBeta();
    }
}
