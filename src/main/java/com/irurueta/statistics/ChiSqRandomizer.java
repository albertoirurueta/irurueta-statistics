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
 * Generates pseudo-random values following a chi squared distribution of {@code nu > 0} degrees of freedom, whose
 * support is {@code x >= 0}. A value is twice a standard gamma value of shape {@code nu / 2}.
 * <p>
 * Gamma values are generated with the method of G. Marsaglia and W. W. Tsang, "A simple method for generating gamma
 * variables", ACM Transactions on Mathematical Software 26 (2000), as <i>Numerical Recipes, 3rd Edition</i> does in
 * section 7.3.
 * </p>
 * <p>
 * A value that does not fit in a double, which may happen only for huge degrees of freedom, is returned as
 * {@link Double#POSITIVE_INFINITY}, and a value too close to zero, which is frequent for very small degrees of
 * freedom, is returned as 0.
 * </p>
 * <p>
 * Unlike {@link ChiSqDist}, degrees of freedom must be finite. {@link Double#MIN_VALUE}, whose half is 0, is
 * rejected too.
 * </p>
 */
public final class ChiSqRandomizer extends DistributionRandomizer {

    /**
     * Default degrees of freedom.
     */
    public static final double DEFAULT_NU = 1.0;

    /**
     * Name of the parameter, used in error messages.
     */
    private static final String NU_NAME = "nu";

    /**
     * Distribution followed by the generated values, which holds the parameters.
     */
    private final ChiSqDist distribution;

    /**
     * Constructor using default parameters.
     */
    public ChiSqRandomizer() {
        this(DEFAULT_NU);
    }

    /**
     * Constructor.
     *
     * @param nu degrees of freedom, finite and greater than zero.
     * @throws IllegalArgumentException if any parameter is invalid.
     */
    public ChiSqRandomizer(final double nu) {
        this(new Random(), nu);
    }

    /**
     * Constructor using default parameters.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @throws NullPointerException if {@code internalRandom} is {@code null}.
     */
    public ChiSqRandomizer(final Random internalRandom) {
        this(internalRandom, DEFAULT_NU);
    }

    /**
     * Constructor.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @param nu             degrees of freedom, finite and greater than zero.
     * @throws NullPointerException     if {@code internalRandom} is {@code null}.
     * @throws IllegalArgumentException if any parameter is invalid.
     */
    public ChiSqRandomizer(final Random internalRandom, final double nu) {
        super(internalRandom);
        distribution = new ChiSqDist(requireNu(nu));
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
     * @param nu degrees of freedom, finite and greater than zero.
     * @throws IllegalArgumentException if the value is invalid.
     */
    public void setNu(final double nu) {
        distribution.setNu(requireNu(nu));
    }

    /**
     * Returns next random value following the distribution.
     *
     * @return next random value, greater than or equal to zero, possibly {@link Double#POSITIVE_INFINITY}.
     */
    @Override
    public double nextDouble() {
        return 2.0 * GammaSampler.next(getInternalRandom(), 0.5 * distribution.getNu());
    }

    /**
     * Gets the type of this randomizer.
     *
     * @return {@link RandomizerType#CHI_SQUARED_RANDOMIZER}.
     */
    @Override
    public RandomizerType getType() {
        return RandomizerType.CHI_SQUARED_RANDOMIZER;
    }

    /**
     * Checks the degrees of freedom before they reach {@link ChiSqDist}, which accepts values that are not finite and
     * cannot handle those whose half underflows to 0.
     *
     * @param nu degrees of freedom.
     * @return the validated value.
     * @throws IllegalArgumentException if the value is not finite, not greater than zero or its half is 0.
     */
    private static double requireNu(final double nu) {
        DistributionValidator.requirePositive(nu, NU_NAME);
        if (0.5 * nu == 0.0) {
            throw new IllegalArgumentException(NU_NAME + " is too small");
        }
        return nu;
    }
}
