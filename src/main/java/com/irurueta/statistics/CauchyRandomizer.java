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
 * Generates pseudo-random values following a Cauchy (i.e. Lorentzian) distribution with location {@code mu} and
 * scale {@code sig}, as defined by {@link CauchyDist}. By default, the location is {@link #DEFAULT_MU} and the scale
 * is {@link #DEFAULT_SIG}.
 * <p>
 * Values are supported on all real numbers. They are obtained with the inverse transform method, evaluating the
 * closed form inverse cumulative distribution function {@code mu + sig * tan(pi * (u - 0.5))} at a uniform value
 * {@code u} in (0, 1), as in Numerical Recipes 3rd ed. section 6.14.2. A value that does not fit in a double, which
 * can only happen for huge locations or scales, is returned as positive or negative infinity; {@code NaN} is never
 * returned.
 * </p>
 */
public final class CauchyRandomizer extends ParametricRandomizer<CauchyDist> {

    /**
     * Location of the distribution used if none is provided.
     */
    public static final double DEFAULT_MU = 0.0;

    /**
     * Scale of the distribution used if none is provided.
     */
    public static final double DEFAULT_SIG = 1.0;

    /**
     * Distribution followed by the generated values, which holds and validates its parameters.
     */
    private final CauchyDist distribution;

    /**
     * Constructor using the default parameters and a new {@link Random} instance.
     */
    public CauchyRandomizer() {
        this(new Random());
    }

    /**
     * Constructor using a new {@link Random} instance.
     *
     * @param mu  location of the distribution, must be finite.
     * @param sig scale of the distribution, must be finite and greater than zero.
     * @throws IllegalArgumentException if {@code mu} is not finite, or {@code sig} is not finite and greater than
     *                                  zero.
     */
    public CauchyRandomizer(final double mu, final double sig) {
        this(new Random(), mu, sig);
    }

    /**
     * Constructor using the default parameters.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @throws NullPointerException if {@code internalRandom} is {@code null}.
     */
    public CauchyRandomizer(final Random internalRandom) {
        this(internalRandom, DEFAULT_MU, DEFAULT_SIG);
    }

    /**
     * Constructor.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @param mu             location of the distribution, must be finite.
     * @param sig            scale of the distribution, must be finite and greater than zero.
     * @throws NullPointerException     if {@code internalRandom} is {@code null}.
     * @throws IllegalArgumentException if {@code mu} is not finite, or {@code sig} is not finite and greater than
     *                                  zero.
     */
    public CauchyRandomizer(final Random internalRandom, final double mu, final double sig) {
        super(internalRandom);
        distribution = new CauchyDist(mu, sig);
    }

    /**
     * Constructor using a new {@link Random} instance and the parameters of the provided distribution.
     *
     * @param distribution distribution whose parameters are copied.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     */
    public CauchyRandomizer(final CauchyDist distribution) {
        this(new Random(), distribution);
    }

    /**
     * Constructor using the parameters of the provided distribution.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @param distribution   distribution whose parameters are copied.
     * @throws NullPointerException if {@code internalRandom} or {@code distribution} is {@code null}.
     */
    public CauchyRandomizer(final Random internalRandom, final CauchyDist distribution) {
        super(internalRandom);
        this.distribution = new CauchyDist(distribution);
    }

    /**
     * Gets the location of the distribution.
     *
     * @return location of the distribution.
     */
    public double getMu() {
        return distribution.getMu();
    }

    /**
     * Sets the location of the distribution.
     *
     * @param mu location of the distribution, must be finite.
     * @throws IllegalArgumentException if {@code mu} is not finite (this instance is left unmodified).
     */
    public void setMu(final double mu) {
        distribution.setMu(mu);
    }

    /**
     * Gets the scale of the distribution.
     *
     * @return scale of the distribution.
     */
    public double getSig() {
        return distribution.getSig();
    }

    /**
     * Sets the scale of the distribution.
     *
     * @param sig scale of the distribution, must be finite and greater than zero.
     * @throws IllegalArgumentException if {@code sig} is not finite and greater than zero (this instance is left
     *                                  unmodified).
     */
    public void setSig(final double sig) {
        distribution.setSig(sig);
    }

    /**
     * Returns the distribution followed by the values generated by the requests that receive no distribution.
     *
     * @return a new instance on each call, holding the parameters of this randomizer.
     */
    @Override
    public CauchyDist getDistribution() {
        return new CauchyDist(distribution);
    }

    /**
     * Sets the parameters of this randomizer to those of the provided distribution, which are copied.
     *
     * @param distribution distribution whose parameters are copied.
     * @throws NullPointerException if {@code distribution} is {@code null} (this instance is left unmodified).
     */
    @Override
    public void setDistribution(final CauchyDist distribution) {
        this.distribution.copyFrom(distribution);
    }

    /**
     * Returns next random value following the Cauchy distribution.
     *
     * @return next random value, infinite if it does not fit in a double.
     */
    @Override
    public double nextDouble() {
        return generate(distribution);
    }

    /**
     * Returns type of this randomizer.
     *
     * @return {@link RandomizerType#CAUCHY_RANDOMIZER}.
     */
    @Override
    public RandomizerType getType() {
        return RandomizerType.CAUCHY_RANDOMIZER;
    }

    /**
     * Generates a value following the provided distribution, using the internal random.
     *
     * @param sampled distribution followed by the generated value.
     * @return generated value.
     */
    @Override
    protected double generate(final CauchyDist sampled) {
        return sampled.invcdf(nextOpenUniform());
    }
}
