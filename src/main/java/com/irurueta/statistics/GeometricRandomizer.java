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
 * Generates pseudo-random values following a geometric distribution with success probability {@code s}, where
 * {@code 0 < s < 1}, as defined by {@link GeometricDist}. By default, {@code s} is equal to
 * {@link #DEFAULT_SUCCESS_PROBABILITY}.
 * <p>
 * Generated values are the number of failures before the first success in a sequence of independent trials, that is,
 * integers between 0 and {@link Integer#MAX_VALUE}. They are obtained by the inverse transform method (<i>Numerical
 * Recipes, 3rd Edition</i>, §7.3), that is, by evaluating {@code floor(ln(u) / ln(1 - s))} at a uniform value
 * {@code u} in (0, 1).
 * </p>
 * <p>
 * For very small values of {@code s}, values larger than {@link Integer#MAX_VALUE} are returned as that value.
 * {@code NaN} is never returned.
 * </p>
 * <p>
 * Instances are not thread-safe.
 * </p>
 */
public final class GeometricRandomizer extends DistributionRandomizer {

    /**
     * Success probability used if none is provided.
     */
    public static final double DEFAULT_SUCCESS_PROBABILITY = 0.5;

    /**
     * Distribution of the generated values, which holds and validates the parameters.
     */
    private final GeometricDist distribution;

    /**
     * Constructor using default parameters and a default {@link Random} instance.
     */
    public GeometricRandomizer() {
        this(new Random());
    }

    /**
     * Constructor using a default {@link Random} instance.
     *
     * @param successProbability probability of success of each trial.
     * @throws IllegalArgumentException if {@code successProbability} is not between 0 and 1 (both excluded).
     */
    public GeometricRandomizer(final double successProbability) {
        this(new Random(), successProbability);
    }

    /**
     * Constructor using default parameters.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @throws NullPointerException if {@code internalRandom} is {@code null}.
     */
    public GeometricRandomizer(final Random internalRandom) {
        this(internalRandom, DEFAULT_SUCCESS_PROBABILITY);
    }

    /**
     * Constructor.
     *
     * @param internalRandom     instance in charge of generating pseudo-random values.
     * @param successProbability probability of success of each trial.
     * @throws NullPointerException     if {@code internalRandom} is {@code null}.
     * @throws IllegalArgumentException if {@code successProbability} is not between 0 and 1 (both excluded).
     */
    public GeometricRandomizer(final Random internalRandom, final double successProbability) {
        super(internalRandom);
        distribution = new GeometricDist(successProbability);
    }

    /**
     * Gets the probability of success of each trial.
     *
     * @return probability of success.
     */
    public double getSuccessProbability() {
        return distribution.getSuccessProbability();
    }

    /**
     * Sets the probability of success of each trial.
     *
     * @param successProbability probability of success of each trial.
     * @throws IllegalArgumentException if {@code successProbability} is not between 0 and 1 (both excluded).
     */
    public void setSuccessProbability(final double successProbability) {
        distribution.setSuccessProbability(successProbability);
    }

    /**
     * Returns next random value following the geometric distribution of this instance.
     *
     * @return next random number of failures before the first success, an integer between 0 and
     * {@link Integer#MAX_VALUE}.
     */
    @Override
    public double nextDouble() {
        final var failures = Math.floor(Math.log(nextOpenUniform()) / Math.log1p(-getSuccessProbability()));
        return Math.min(failures, Integer.MAX_VALUE);
    }

    /**
     * Gets the type of this randomizer.
     *
     * @return {@link RandomizerType#GEOMETRIC_RANDOMIZER}.
     */
    @Override
    public RandomizerType getType() {
        return RandomizerType.GEOMETRIC_RANDOMIZER;
    }
}
