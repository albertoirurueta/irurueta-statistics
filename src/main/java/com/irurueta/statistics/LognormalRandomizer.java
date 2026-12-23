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
 * Generates pseudo-random values following a log-normal distribution, that is positive values whose natural logarithm
 * follows a normal distribution with mean {@code mu} and standard deviation {@code sig}. Both parameters refer to
 * {@code ln x}, not to {@code x}, as in {@link LognormalDist}.
 * <p>
 * The support of the distribution is {@code x > 0}. Each value is computed as {@code exp(mu + sig z)}, where
 * {@code z} is a standard Gaussian value obtained with {@link Random#nextGaussian()} of the internal random, which
 * follows the definition of the distribution (Numerical Recipes 3rd ed. section 6.14.7).
 * </p>
 * <p>
 * Values too large to fit in a double are {@link Double#POSITIVE_INFINITY}, and values too small are 0. Generated
 * values are never {@code NaN}.
 * </p>
 */
public final class LognormalRandomizer extends DistributionRandomizer {

    /**
     * Default mean of the natural logarithm of the generated values.
     */
    public static final double DEFAULT_MU = 0.0;

    /**
     * Default standard deviation of the natural logarithm of the generated values.
     */
    public static final double DEFAULT_SIG = 1.0;

    /**
     * Distribution of the generated values, which holds and validates the parameters.
     */
    private final LognormalDist distribution;

    /**
     * Constructor using the default parameters and a new {@link Random} instance.
     */
    public LognormalRandomizer() {
        this(new Random());
    }

    /**
     * Constructor using a new {@link Random} instance.
     *
     * @param mu  mean of {@code ln x}.
     * @param sig standard deviation of {@code ln x}.
     * @throws IllegalArgumentException if {@code mu} is not finite, or {@code sig} is not finite and greater than zero.
     */
    public LognormalRandomizer(final double mu, final double sig) {
        this(new Random(), mu, sig);
    }

    /**
     * Constructor using the default parameters.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @throws NullPointerException if {@code internalRandom} is {@code null}.
     */
    public LognormalRandomizer(final Random internalRandom) {
        this(internalRandom, DEFAULT_MU, DEFAULT_SIG);
    }

    /**
     * Constructor.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @param mu             mean of {@code ln x}.
     * @param sig            standard deviation of {@code ln x}.
     * @throws NullPointerException     if {@code internalRandom} is {@code null}.
     * @throws IllegalArgumentException if {@code mu} is not finite, or {@code sig} is not finite and greater than zero.
     */
    public LognormalRandomizer(final Random internalRandom, final double mu, final double sig) {
        super(internalRandom);
        distribution = new LognormalDist(mu, sig);
    }

    /**
     * Gets the mean of {@code ln x}.
     *
     * @return mean of {@code ln x}.
     */
    public double getMu() {
        return distribution.getMu();
    }

    /**
     * Sets the mean of {@code ln x}.
     *
     * @param mu mean of {@code ln x}.
     * @throws IllegalArgumentException if {@code mu} is not finite (this instance is left unmodified).
     */
    public void setMu(final double mu) {
        distribution.setMu(mu);
    }

    /**
     * Gets the standard deviation of {@code ln x}.
     *
     * @return standard deviation of {@code ln x}.
     */
    public double getSig() {
        return distribution.getSig();
    }

    /**
     * Sets the standard deviation of {@code ln x}.
     *
     * @param sig standard deviation of {@code ln x}.
     * @throws IllegalArgumentException if {@code sig} is not finite and greater than zero (this instance is left
     *                                  unmodified).
     */
    public void setSig(final double sig) {
        distribution.setSig(sig);
    }

    /**
     * Returns next random value following the log-normal distribution of this randomizer.
     *
     * @return next random value, which is {@link Double#POSITIVE_INFINITY} if it overflows and 0 if it underflows.
     */
    @Override
    public double nextDouble() {
        return Math.exp(distribution.getMu() + distribution.getSig() * getInternalRandom().nextGaussian());
    }

    /**
     * Returns the type of this randomizer.
     *
     * @return {@link RandomizerType#LOGNORMAL_RANDOMIZER}.
     */
    @Override
    public RandomizerType getType() {
        return RandomizerType.LOGNORMAL_RANDOMIZER;
    }
}
