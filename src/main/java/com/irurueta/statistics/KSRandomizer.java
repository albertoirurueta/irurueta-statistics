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
 * Randomizer whose values follow a Kolmogorov-Smirnov distribution, which has no parameters. Generated values are
 * positive and finite.
 * <p>
 * Values are obtained by inverse transform sampling: the inverse cumulative distribution function
 * {@link KSDist#invpks(double)} (Numerical Recipes 3rd ed. section 6.14.12) is evaluated at a uniform value in
 * (0, 1). Such inverse has no closed form and is computed iteratively, but the iteration always ends. The result is
 * bounded over the whole range of the uniform values, so that it cannot overflow.
 * </p>
 */
public final class KSRandomizer extends DistributionRandomizer {

    /**
     * Constructor using a new {@link Random} instance.
     */
    public KSRandomizer() {
        this(new Random());
    }

    /**
     * Constructor.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @throws NullPointerException if {@code internalRandom} is {@code null}.
     */
    public KSRandomizer(final Random internalRandom) {
        super(internalRandom);
    }

    /**
     * Returns next random value following the Kolmogorov-Smirnov distribution.
     *
     * @return next random value, positive and finite.
     */
    @Override
    public double nextDouble() {
        return KSDist.invpks(nextOpenUniform());
    }

    /**
     * Gets the type of this randomizer.
     *
     * @return {@link RandomizerType#KOLMOGOROV_SMIRNOV_RANDOMIZER}.
     */
    @Override
    public RandomizerType getType() {
        return RandomizerType.KOLMOGOROV_SMIRNOV_RANDOMIZER;
    }
}
