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
 * Generates pseudo-random values following an F distribution of {@code nu1 > 0} and {@code nu2 > 0} degrees of
 * freedom, whose support is {@code x >= 0}. A value is {@code (a / nu1) / (b / nu2)}, being {@code a} and {@code b}
 * standard gamma values of shapes {@code nu1 / 2} and {@code nu2 / 2}. It is computed from their logarithms, which
 * does not underflow for small degrees of freedom.
 * <p>
 * Gamma values are generated with the method of G. Marsaglia and W. W. Tsang, "A simple method for generating gamma
 * variables", ACM Transactions on Mathematical Software 26 (2000), as <i>Numerical Recipes, 3rd Edition</i> does in
 * section 7.3.
 * </p>
 * <p>
 * A value that does not fit in a double is returned as {@link Double#POSITIVE_INFINITY}, and a value too close to zero
 * is returned as 0. When the degrees of freedom are so small that both logarithms do not fit in a double, the limit of
 * the distribution is used: infinity with probability {@code nu1 / (nu1 + nu2)} and 0 otherwise.
 * </p>
 */
public final class FRandomizer extends ParametricRandomizer<FDist> {

    /**
     * Default numerator degrees of freedom.
     */
    public static final double DEFAULT_NU1 = 1.0;

    /**
     * Default denominator degrees of freedom.
     */
    public static final double DEFAULT_NU2 = 1.0;

    /**
     * Distribution followed by the generated values, which holds the parameters.
     */
    private final FDist distribution;

    /**
     * Constructor using default parameters.
     */
    public FRandomizer() {
        this(DEFAULT_NU1, DEFAULT_NU2);
    }

    /**
     * Constructor.
     *
     * @param nu1 numerator degrees of freedom, finite and greater than zero.
     * @param nu2 denominator degrees of freedom, finite and greater than zero.
     * @throws IllegalArgumentException if any parameter is invalid.
     */
    public FRandomizer(final double nu1, final double nu2) {
        this(new Random(), nu1, nu2);
    }

    /**
     * Constructor using the parameters of a distribution, which are copied.
     *
     * @param distribution distribution whose parameters are copied.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     */
    public FRandomizer(final FDist distribution) {
        this(new Random(), distribution);
    }

    /**
     * Constructor using default parameters.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @throws NullPointerException if {@code internalRandom} is {@code null}.
     */
    public FRandomizer(final Random internalRandom) {
        this(internalRandom, DEFAULT_NU1, DEFAULT_NU2);
    }

    /**
     * Constructor.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @param nu1            numerator degrees of freedom, finite and greater than zero.
     * @param nu2            denominator degrees of freedom, finite and greater than zero.
     * @throws NullPointerException     if {@code internalRandom} is {@code null}.
     * @throws IllegalArgumentException if any parameter is invalid.
     */
    public FRandomizer(final Random internalRandom, final double nu1, final double nu2) {
        super(internalRandom);
        distribution = new FDist(nu1, nu2);
    }

    /**
     * Constructor using the parameters of a distribution, which are copied.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @param distribution   distribution whose parameters are copied.
     * @throws NullPointerException if {@code internalRandom} or {@code distribution} is {@code null}.
     */
    public FRandomizer(final Random internalRandom, final FDist distribution) {
        super(internalRandom);
        this.distribution = new FDist(distribution);
    }

    /**
     * Gets the numerator degrees of freedom.
     *
     * @return numerator degrees of freedom.
     */
    public double getNu1() {
        return distribution.getNu1();
    }

    /**
     * Sets the numerator degrees of freedom.
     *
     * @param nu1 numerator degrees of freedom, finite and greater than zero.
     * @throws IllegalArgumentException if the value is invalid.
     */
    public void setNu1(final double nu1) {
        distribution.setNu1(nu1);
    }

    /**
     * Gets the denominator degrees of freedom.
     *
     * @return denominator degrees of freedom.
     */
    public double getNu2() {
        return distribution.getNu2();
    }

    /**
     * Sets the denominator degrees of freedom.
     *
     * @param nu2 denominator degrees of freedom, finite and greater than zero.
     * @throws IllegalArgumentException if the value is invalid.
     */
    public void setNu2(final double nu2) {
        distribution.setNu2(nu2);
    }

    /**
     * Returns the distribution followed by the generated values.
     *
     * @return a new instance on each call, holding the parameters of this randomizer.
     */
    @Override
    public FDist getDistribution() {
        return new FDist(distribution);
    }

    /**
     * Sets the parameters of this randomizer to those of the provided distribution, which are copied.
     *
     * @param distribution distribution whose parameters are copied.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     */
    @Override
    public void setDistribution(final FDist distribution) {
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
     * @return {@link RandomizerType#F_RANDOMIZER}.
     */
    @Override
    public RandomizerType getType() {
        return RandomizerType.F_RANDOMIZER;
    }

    /**
     * Generates a value following the provided distribution, using the internal random.
     *
     * @param sampled distribution followed by the generated value, already validated.
     * @return generated value, in the same range as the values of {@link #nextDouble()}.
     */
    @Override
    protected double generate(final FDist sampled) {
        final var random = getInternalRandom();
        final var nu1 = sampled.getNu1();
        final var nu2 = sampled.getNu2();
        final var logA = GammaSampler.nextLog(random, halfShape(nu1));
        final var logB = GammaSampler.nextLog(random, halfShape(nu2));
        if (logA == Double.NEGATIVE_INFINITY && logB == Double.NEGATIVE_INFINITY) {
            return nextOpenUniform() < nu1 / (nu1 + nu2) ? Double.POSITIVE_INFINITY : 0.0;
        }
        return Math.exp(logA - logB + Math.log(nu2) - Math.log(nu1));
    }

    /**
     * Gets the shape of the gamma value associated to some degrees of freedom.
     *
     * @param nu degrees of freedom.
     * @return half of the degrees of freedom, or {@link Double#MIN_VALUE} if it underflows to 0.
     */
    private static double halfShape(final double nu) {
        return Math.max(0.5 * nu, Double.MIN_VALUE);
    }
}
