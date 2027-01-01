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
 * Generates pseudo-random values following a Poisson distribution of mean {@code lambda > 0}, whose support is
 * {@code k = 0, 1, 2, ...}. Values are integers.
 * <p>
 * For {@code lambda < 10}, uniform values are multiplied until their product is below {@code exp(-lambda)}, and the
 * generated value is the number of factors minus one (D. E. Knuth, <i>The Art of Computer Programming</i>, volume 2,
 * section 3.4.1).
 * </p>
 * <p>
 * For {@code lambda >= 10}, the transformed rejection method with squeeze (PTRS) of W. Hörmann, "The transformed
 * rejection method for generating Poisson random variables", Insurance: Mathematics and Economics 12 (1993), is
 * used.
 * </p>
 * <p>
 * Values are limited to the range of {@link DiscreteDistribution}: those exceeding {@link Integer#MAX_VALUE} are
 * returned as {@link Integer#MAX_VALUE}. From {@code lambda = 2^32} every value exceeds that limit, so it is returned
 * directly, without using the internal random.
 * </p>
 */
public final class PoissonRandomizer extends ParametricRandomizer<PoissonDist> {

    /**
     * Default mean number of events.
     */
    public static final double DEFAULT_LAMBDA = 1.0;

    /**
     * Mean from which the transformed rejection method is used.
     */
    private static final double PTRS_THRESHOLD = 10.0;

    /**
     * Mean from which every value exceeds {@link Integer#MAX_VALUE}, equal to 2^32.
     */
    private static final double SATURATION_LAMBDA = 0x1p32;

    /**
     * Constant term of the coefficient b of the transformation.
     */
    private static final double B_OFFSET = 0.931;

    /**
     * Factor of the square root of the mean in the coefficient b of the transformation.
     */
    private static final double B_FACTOR = 2.53;

    /**
     * Constant term of the coefficient a of the transformation.
     */
    private static final double A_OFFSET = -0.059;

    /**
     * Factor of the coefficient b in the coefficient a of the transformation.
     */
    private static final double A_FACTOR = 0.02483;

    /**
     * Constant term of the inverse of alpha.
     */
    private static final double INV_ALPHA_OFFSET = 1.1239;

    /**
     * Numerator of the variable term of the inverse of alpha.
     */
    private static final double INV_ALPHA_NUMERATOR = 1.1328;

    /**
     * Value subtracted from the coefficient b in the inverse of alpha.
     */
    private static final double INV_ALPHA_SHIFT = 3.4;

    /**
     * Constant term of the squeeze limit vr.
     */
    private static final double VR_OFFSET = 0.9277;

    /**
     * Numerator of the variable term of the squeeze limit vr.
     */
    private static final double VR_NUMERATOR = 3.6224;

    /**
     * Shift applied to the transformed value before rounding it down.
     */
    private static final double K_SHIFT = 0.43;

    /**
     * Smallest distance to the border of the interval for which a value can be accepted by the squeeze.
     */
    private static final double SQUEEZE_US = 0.07;

    /**
     * Distance to the border of the interval below which values can be rejected early.
     */
    private static final double REJECTION_US = 0.013;

    /**
     * Distribution followed by the generated values, which holds the parameters.
     */
    private final PoissonDist distribution;

    /**
     * Constructor using default parameters.
     */
    public PoissonRandomizer() {
        this(DEFAULT_LAMBDA);
    }

    /**
     * Constructor.
     *
     * @param lambda mean number of events, finite and greater than zero.
     * @throws IllegalArgumentException if any parameter is invalid.
     */
    public PoissonRandomizer(final double lambda) {
        this(new Random(), lambda);
    }

    /**
     * Constructor using default parameters.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @throws NullPointerException if {@code internalRandom} is {@code null}.
     */
    public PoissonRandomizer(final Random internalRandom) {
        this(internalRandom, DEFAULT_LAMBDA);
    }

    /**
     * Constructor.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @param lambda         mean number of events, finite and greater than zero.
     * @throws NullPointerException     if {@code internalRandom} is {@code null}.
     * @throws IllegalArgumentException if any parameter is invalid.
     */
    public PoissonRandomizer(final Random internalRandom, final double lambda) {
        super(internalRandom);
        distribution = new PoissonDist(lambda);
    }

    /**
     * Constructor using a default {@link Random} instance.
     *
     * @param distribution distribution whose parameters are copied.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     */
    public PoissonRandomizer(final PoissonDist distribution) {
        this(new Random(), distribution);
    }

    /**
     * Constructor.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @param distribution   distribution whose parameters are copied.
     * @throws NullPointerException if {@code internalRandom} or {@code distribution} is {@code null}.
     */
    public PoissonRandomizer(final Random internalRandom, final PoissonDist distribution) {
        super(internalRandom);
        this.distribution = new PoissonDist(distribution);
    }

    /**
     * Gets the mean number of events.
     *
     * @return mean number of events.
     */
    public double getLambda() {
        return distribution.getLambda();
    }

    /**
     * Sets the mean number of events.
     *
     * @param lambda mean number of events, finite and greater than zero.
     * @throws IllegalArgumentException if the value is invalid.
     */
    public void setLambda(final double lambda) {
        distribution.setLambda(lambda);
    }

    /**
     * Returns the distribution followed by the values generated by the requests that receive no distribution.
     *
     * @return a new instance on each call, holding the parameters of this randomizer.
     */
    @Override
    public PoissonDist getDistribution() {
        return new PoissonDist(distribution);
    }

    /**
     * Sets the parameters of this randomizer to those of the provided distribution, which are copied.
     *
     * @param distribution distribution whose parameters are copied.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     */
    @Override
    public void setDistribution(final PoissonDist distribution) {
        this.distribution.copyFrom(distribution);
    }

    /**
     * Returns next random value following the distribution.
     *
     * @return next random value, an integer between 0 and {@link Integer#MAX_VALUE}.
     */
    @Override
    public double nextDouble() {
        return generate(distribution);
    }

    /**
     * Gets the type of this randomizer.
     *
     * @return {@link RandomizerType#POISSON_RANDOMIZER}.
     */
    @Override
    public RandomizerType getType() {
        return RandomizerType.POISSON_RANDOMIZER;
    }

    /**
     * Generates a value following the provided distribution.
     *
     * @param sampled distribution followed by the generated value, already validated.
     * @return next random value, an integer between 0 and {@link Integer#MAX_VALUE}.
     */
    @Override
    protected double generate(final PoissonDist sampled) {
        final var lambda = sampled.getLambda();
        if (lambda < PTRS_THRESHOLD) {
            return nextByMultiplication(lambda);
        }
        if (lambda >= SATURATION_LAMBDA) {
            return Integer.MAX_VALUE;
        }
        return Math.min(nextByTransformedRejection(lambda), Integer.MAX_VALUE);
    }

    /**
     * Generates a value by multiplying uniform values, which is suitable for small means.
     *
     * @param lambda mean number of events.
     * @return a value following the distribution.
     */
    private int nextByMultiplication(final double lambda) {
        final var limit = Math.exp(-lambda);
        var product = nextOpenUniform();
        var k = 0;
        while (product >= limit) {
            product *= nextOpenUniform();
            k++;
        }
        return k;
    }

    /**
     * Generates a value with the PTRS method of Hörmann, which is valid for means of 10 or greater.
     *
     * @param lambda mean number of events.
     * @return a value following the distribution, which may exceed {@link Integer#MAX_VALUE}.
     */
    private double nextByTransformedRejection(final double lambda) {
        final var b = B_OFFSET + B_FACTOR * Math.sqrt(lambda);
        final var a = A_OFFSET + A_FACTOR * b;
        final var invAlpha = INV_ALPHA_OFFSET + INV_ALPHA_NUMERATOR / (b - INV_ALPHA_SHIFT);
        final var vr = VR_OFFSET - VR_NUMERATOR / (b - 2);
        final var logLambda = Math.log(lambda);

        while (true) {
            final var u = nextOpenUniform() - 0.5;
            final var v = nextOpenUniform();
            final var us = 0.5 - Math.abs(u);
            final var k = Math.floor((2 * a / us + b) * u + lambda + K_SHIFT);

            if (us >= SQUEEZE_US && v <= vr) {
                return k;
            }
            if (k < 0 || (us < REJECTION_US && v > us)) {
                continue;
            }
            if (Math.log(v * invAlpha / (a / (us * us) + b)) <= k * logLambda - lambda - Gamma.gammln(k + 1)) {
                return k;
            }
        }
    }
}
