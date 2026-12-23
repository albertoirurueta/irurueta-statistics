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
 * Generates pseudo-random values following a Student t distribution of {@code nu} degrees of freedom, location
 * {@code mu} and scale {@code sig > 0}, whose support is the whole real line. A value is
 * {@code mu + sig z / sqrt(g / (nu / 2))}, being {@code z} a Gaussian value and {@code g} a standard gamma value of
 * shape {@code nu / 2}. The scale factor is computed from the logarithm of {@code g}, which does not underflow for
 * small degrees of freedom.
 * <p>
 * Gamma values are generated with the method of G. Marsaglia and W. W. Tsang, "A simple method for generating gamma
 * variables", ACM Transactions on Mathematical Software 26 (2000), as <i>Numerical Recipes, 3rd Edition</i> does in
 * section 7.3.
 * </p>
 * <p>
 * A value that does not fit in a double, which is frequent for very small degrees of freedom, is returned as
 * {@link Double#POSITIVE_INFINITY} or {@link Double#NEGATIVE_INFINITY}.
 * </p>
 */
public final class StudentTRandomizer extends DistributionRandomizer {

    /**
     * Default degrees of freedom.
     */
    public static final double DEFAULT_NU = 1.0;

    /**
     * Default location parameter.
     */
    public static final double DEFAULT_MU = 0.0;

    /**
     * Default scale parameter.
     */
    public static final double DEFAULT_SIGMA = 1.0;

    /**
     * Distribution followed by the generated values, which holds the parameters.
     */
    private final StudentTDist distribution;

    /**
     * Constructor using default parameters.
     */
    public StudentTRandomizer() {
        this(DEFAULT_NU, DEFAULT_MU, DEFAULT_SIGMA);
    }

    /**
     * Constructor.
     *
     * @param nu  degrees of freedom, at least {@link StudentTDist#MIN_NU}.
     * @param mu  location parameter, finite.
     * @param sig scale parameter, finite and greater than zero.
     * @throws IllegalArgumentException if any parameter is invalid.
     */
    public StudentTRandomizer(final double nu, final double mu, final double sig) {
        this(new Random(), nu, mu, sig);
    }

    /**
     * Constructor using default parameters.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @throws NullPointerException if {@code internalRandom} is {@code null}.
     */
    public StudentTRandomizer(final Random internalRandom) {
        this(internalRandom, DEFAULT_NU, DEFAULT_MU, DEFAULT_SIGMA);
    }

    /**
     * Constructor.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @param nu             degrees of freedom, at least {@link StudentTDist#MIN_NU}.
     * @param mu             location parameter, finite.
     * @param sig            scale parameter, finite and greater than zero.
     * @throws NullPointerException     if {@code internalRandom} is {@code null}.
     * @throws IllegalArgumentException if any parameter is invalid.
     */
    public StudentTRandomizer(final Random internalRandom, final double nu, final double mu, final double sig) {
        super(internalRandom);
        distribution = new StudentTDist(nu, mu, sig);
    }

    /**
     * Gets the degrees of freedom.
     *
     * @return degrees of freedom.
     */
    public double getNu() {
        return distribution.getNu();
    }

    /**
     * Sets the degrees of freedom.
     *
     * @param nu degrees of freedom, at least {@link StudentTDist#MIN_NU}.
     * @throws IllegalArgumentException if the value is invalid.
     */
    public void setNu(final double nu) {
        distribution.setNu(nu);
    }

    /**
     * Gets the location parameter.
     *
     * @return location parameter.
     */
    public double getMu() {
        return distribution.getMu();
    }

    /**
     * Sets the location parameter.
     *
     * @param mu location parameter, finite.
     * @throws IllegalArgumentException if the value is invalid.
     */
    public void setMu(final double mu) {
        distribution.setMu(mu);
    }

    /**
     * Gets the scale parameter.
     *
     * @return scale parameter.
     */
    public double getSig() {
        return distribution.getSig();
    }

    /**
     * Sets the scale parameter.
     *
     * @param sig scale parameter, finite and greater than zero.
     * @throws IllegalArgumentException if the value is invalid.
     */
    public void setSig(final double sig) {
        distribution.setSig(sig);
    }

    /**
     * Returns next random value following the distribution.
     *
     * @return next random value, possibly infinite.
     */
    @Override
    public double nextDouble() {
        final var random = getInternalRandom();
        final var halfNu = 0.5 * distribution.getNu();
        final var z = random.nextGaussian();
        final var logG = GammaSampler.nextLog(random, halfNu);
        final var mu = distribution.getMu();
        // avoids multiplying zero by an infinite factor
        if (z == 0.0) {
            return mu;
        }
        return mu + z * Math.exp(Math.log(distribution.getSig()) + 0.5 * (Math.log(halfNu) - logG));
    }

    /**
     * Gets the type of this randomizer.
     *
     * @return {@link RandomizerType#STUDENT_T_RANDOMIZER}.
     */
    @Override
    public RandomizerType getType() {
        return RandomizerType.STUDENT_T_RANDOMIZER;
    }
}
