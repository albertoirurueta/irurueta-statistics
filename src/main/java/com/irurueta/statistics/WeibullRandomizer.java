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
 * Generates pseudo-random values following a Weibull distribution of scale {@code lambda > 0} and shape
 * {@code k > 0}, whose support is {@code x >= 0}.
 * <p>
 * Values are obtained by inverse transform sampling: the closed form inverse cumulative distribution function
 * {@code lambda (-log(1 - u))^(1 / k)} of {@link WeibullDist} is evaluated at a uniform value {@code u} in (0, 1),
 * as described in Numerical Recipes 3rd ed. section 6.14.6.
 * </p>
 * <p>
 * A value that does not fit in a double, which may happen for a very small shape or a very large scale, is returned
 * as {@link Double#POSITIVE_INFINITY}, and a value too close to zero is returned as 0.
 * </p>
 */
public final class WeibullRandomizer extends ParametricRandomizer<WeibullDist> {

    /**
     * Default scale parameter.
     */
    public static final double DEFAULT_LAMBDA = 1.0;

    /**
     * Default shape parameter.
     */
    public static final double DEFAULT_K = 1.0;

    /**
     * Distribution followed by the generated values, which holds and validates the parameters.
     */
    private final WeibullDist distribution;

    /**
     * Constructor using default parameters.
     */
    public WeibullRandomizer() {
        this(DEFAULT_LAMBDA, DEFAULT_K);
    }

    /**
     * Constructor.
     *
     * @param lambda scale parameter, finite and greater than zero.
     * @param k      shape parameter, finite and greater than zero.
     * @throws IllegalArgumentException if any parameter is not finite or not greater than zero.
     */
    public WeibullRandomizer(final double lambda, final double k) {
        this(new Random(), lambda, k);
    }

    /**
     * Constructor using default parameters.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @throws NullPointerException if {@code internalRandom} is {@code null}.
     */
    public WeibullRandomizer(final Random internalRandom) {
        this(internalRandom, DEFAULT_LAMBDA, DEFAULT_K);
    }

    /**
     * Constructor.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @param lambda         scale parameter, finite and greater than zero.
     * @param k              shape parameter, finite and greater than zero.
     * @throws NullPointerException     if {@code internalRandom} is {@code null}.
     * @throws IllegalArgumentException if any parameter is not finite or not greater than zero.
     */
    public WeibullRandomizer(final Random internalRandom, final double lambda, final double k) {
        super(internalRandom);
        distribution = new WeibullDist(lambda, k);
    }

    /**
     * Constructor using a default {@link Random} instance and the parameters of the provided distribution.
     *
     * @param distribution distribution whose parameters are copied.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     */
    public WeibullRandomizer(final WeibullDist distribution) {
        this(new Random(), distribution);
    }

    /**
     * Constructor using the parameters of the provided distribution.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @param distribution   distribution whose parameters are copied.
     * @throws NullPointerException if {@code internalRandom} or {@code distribution} is {@code null}.
     */
    public WeibullRandomizer(final Random internalRandom, final WeibullDist distribution) {
        super(internalRandom);
        this.distribution = new WeibullDist(distribution);
    }

    /**
     * Gets the scale parameter.
     *
     * @return scale parameter.
     */
    public double getLambda() {
        return distribution.getLambda();
    }

    /**
     * Sets the scale parameter.
     *
     * @param lambda scale parameter, finite and greater than zero.
     * @throws IllegalArgumentException if the value is not finite or not greater than zero.
     */
    public void setLambda(final double lambda) {
        distribution.setLambda(lambda);
    }

    /**
     * Gets the shape parameter.
     *
     * @return shape parameter.
     */
    public double getK() {
        return distribution.getK();
    }

    /**
     * Sets the shape parameter.
     *
     * @param k shape parameter, finite and greater than zero.
     * @throws IllegalArgumentException if the value is not finite or not greater than zero.
     */
    public void setK(final double k) {
        distribution.setK(k);
    }

    /**
     * Gets the distribution followed by the generated values.
     *
     * @return a new instance on each call, holding the parameters of this randomizer.
     */
    @Override
    public WeibullDist getDistribution() {
        return new WeibullDist(distribution);
    }

    /**
     * Sets the parameters of this randomizer to those of the provided distribution, which are copied.
     *
     * @param distribution distribution whose parameters are copied.
     * @throws NullPointerException if {@code distribution} is {@code null} (this instance is left unmodified).
     */
    @Override
    public void setDistribution(final WeibullDist distribution) {
        this.distribution.copyFrom(distribution);
    }

    /**
     * Returns next random value following the Weibull distribution.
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
     * @return {@link RandomizerType#WEIBULL_RANDOMIZER}.
     */
    @Override
    public RandomizerType getType() {
        return RandomizerType.WEIBULL_RANDOMIZER;
    }

    /**
     * Generates a value following the provided distribution, using the internal random.
     *
     * @param sampled distribution followed by the generated value, already validated.
     * @return generated value.
     */
    @Override
    protected double generate(final WeibullDist sampled) {
        final var value = sampled.invcdf(nextOpenUniform());
        // when 1 / k overflows, raising exactly 1 to it gives NaN instead of 1
        return Double.isNaN(value) ? sampled.getLambda() : value;
    }
}
