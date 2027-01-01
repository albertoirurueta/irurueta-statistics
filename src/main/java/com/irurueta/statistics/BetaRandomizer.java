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
 * Generates pseudo-random values following a beta distribution of shapes {@code alpha > 0} and {@code beta > 0},
 * whose support is {@code 0 <= x <= 1}. A value is {@code a / (a + b)}, being {@code a} and {@code b} standard gamma
 * values of shapes {@code alpha} and {@code beta}. It is computed from their logarithms, which does not underflow for
 * small shapes.
 * <p>
 * Gamma values are generated with the method of G. Marsaglia and W. W. Tsang, "A simple method for generating gamma
 * variables", ACM Transactions on Mathematical Software 26 (2000), as <i>Numerical Recipes, 3rd Edition</i> does in
 * section 7.3.
 * </p>
 * <p>
 * A value too close to 0 or 1 is rounded to it. When the shapes are so small that both logarithms do not fit in a
 * double, the limit of the distribution is used: 1 with probability {@code alpha / (alpha + beta)} and 0 otherwise.
 * </p>
 */
public final class BetaRandomizer extends ParametricRandomizer<BetaDist> {

    /**
     * Default first shape parameter.
     */
    public static final double DEFAULT_ALPHA = 1.0;

    /**
     * Default second shape parameter.
     */
    public static final double DEFAULT_BETA = 1.0;

    /**
     * Distribution followed by the generated values, which holds the parameters.
     */
    private final BetaDist distribution;

    /**
     * Constructor using default parameters.
     */
    public BetaRandomizer() {
        this(DEFAULT_ALPHA, DEFAULT_BETA);
    }

    /**
     * Constructor.
     *
     * @param alpha first shape parameter, finite and greater than zero.
     * @param beta  second shape parameter, finite and greater than zero.
     * @throws IllegalArgumentException if any parameter is invalid.
     */
    public BetaRandomizer(final double alpha, final double beta) {
        this(new Random(), alpha, beta);
    }

    /**
     * Constructor using the parameters of a distribution, which are copied.
     *
     * @param distribution distribution whose parameters are copied.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     */
    public BetaRandomizer(final BetaDist distribution) {
        this(new Random(), distribution);
    }

    /**
     * Constructor using default parameters.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @throws NullPointerException if {@code internalRandom} is {@code null}.
     */
    public BetaRandomizer(final Random internalRandom) {
        this(internalRandom, DEFAULT_ALPHA, DEFAULT_BETA);
    }

    /**
     * Constructor.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @param alpha          first shape parameter, finite and greater than zero.
     * @param beta           second shape parameter, finite and greater than zero.
     * @throws NullPointerException     if {@code internalRandom} is {@code null}.
     * @throws IllegalArgumentException if any parameter is invalid.
     */
    public BetaRandomizer(final Random internalRandom, final double alpha, final double beta) {
        super(internalRandom);
        distribution = new BetaDist(alpha, beta);
    }

    /**
     * Constructor using the parameters of a distribution, which are copied.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @param distribution   distribution whose parameters are copied.
     * @throws NullPointerException if {@code internalRandom} or {@code distribution} is {@code null}.
     */
    public BetaRandomizer(final Random internalRandom, final BetaDist distribution) {
        super(internalRandom);
        this.distribution = new BetaDist(distribution);
    }

    /**
     * Gets the first shape parameter.
     *
     * @return first shape parameter.
     */
    public double getAlpha() {
        return distribution.getAlpha();
    }

    /**
     * Sets the first shape parameter.
     *
     * @param alpha first shape parameter, finite and greater than zero.
     * @throws IllegalArgumentException if the value is invalid.
     */
    public void setAlpha(final double alpha) {
        distribution.setAlpha(alpha);
    }

    /**
     * Gets the second shape parameter.
     *
     * @return second shape parameter.
     */
    public double getBeta() {
        return distribution.getBeta();
    }

    /**
     * Sets the second shape parameter.
     *
     * @param beta second shape parameter, finite and greater than zero.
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
    public BetaDist getDistribution() {
        return new BetaDist(distribution);
    }

    /**
     * Sets the parameters of this randomizer to those of the provided distribution, which are copied.
     *
     * @param distribution distribution whose parameters are copied.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     */
    @Override
    public void setDistribution(final BetaDist distribution) {
        this.distribution.copyFrom(distribution);
    }

    /**
     * Returns next random value following the distribution.
     *
     * @return next random value, between 0 and 1, both included.
     */
    @Override
    public double nextDouble() {
        return generate(distribution);
    }

    /**
     * Gets the type of this randomizer.
     *
     * @return {@link RandomizerType#BETA_RANDOMIZER}.
     */
    @Override
    public RandomizerType getType() {
        return RandomizerType.BETA_RANDOMIZER;
    }

    /**
     * Generates a value following the provided distribution, using the internal random.
     *
     * @param sampled distribution followed by the generated value, already validated.
     * @return generated value, in the same range as the values of {@link #nextDouble()}.
     */
    @Override
    protected double generate(final BetaDist sampled) {
        final var random = getInternalRandom();
        final var alpha = sampled.getAlpha();
        final var beta = sampled.getBeta();
        final var logA = GammaSampler.nextLog(random, alpha);
        final var logB = GammaSampler.nextLog(random, beta);
        if (logA == Double.NEGATIVE_INFINITY && logB == Double.NEGATIVE_INFINITY) {
            return nextOpenUniform() < alpha / (alpha + beta) ? 1.0 : 0.0;
        }
        return 1.0 / (1.0 + Math.exp(logB - logA));
    }
}
