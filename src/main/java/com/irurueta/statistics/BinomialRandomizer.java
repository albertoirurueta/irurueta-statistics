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
 * Generates pseudo-random values following a binomial distribution, that is, the number of successes obtained in
 * {@code n > 0} independent trials, each of them succeeding with probability {@code 0 < p < 1}, as defined by
 * {@link BinomialDist}. By default, {@code n} is equal to {@link #DEFAULT_N} and the success probability to
 * {@link #DEFAULT_SUCCESS_PROBABILITY}.
 * <p>
 * Generated values are integers in the range {@code [0, n]}, hence they are never {@code NaN} and they never exceed
 * {@link Integer#MAX_VALUE}, the upper limit of {@link DiscreteDistribution}.
 * </p>
 * <p>
 * Values are generated for {@code s = min(p, 1 - p)}, and {@code n - k} is returned instead of {@code k} when
 * {@code p > 0.5}:
 * </p>
 * <ul>
 *     <li>for {@code n s < 10}, by sequential inversion of the cumulative distribution function (<i>Numerical
 *     Recipes, 3rd Edition</i>, §7.3), starting from the probability of zero successes;</li>
 *     <li>for {@code n s >= 10}, by the transformed rejection method with squeeze BTRS of W. Hörmann, <i>The
 *     generation of binomial random variates</i>, Journal of Statistical Computation and Simulation 46 (1993).</li>
 * </ul>
 * <p>
 * For very large values of {@code n}, the accuracy of the rejection method is limited by that of the logarithms of
 * factorials.
 * </p>
 * <p>
 * Instances are not thread-safe.
 * </p>
 */
public final class BinomialRandomizer extends ParametricRandomizer<BinomialDist> {

    /**
     * Number of trials used if none is provided.
     */
    public static final int DEFAULT_N = 1;

    /**
     * Success probability used if none is provided.
     */
    public static final double DEFAULT_SUCCESS_PROBABILITY = 0.5;

    /**
     * Mean number of successes from which the rejection method is used instead of inversion.
     */
    private static final double REJECTION_THRESHOLD = 10.0;

    /**
     * Constant term of the BTRS parameter b.
     */
    private static final double B_OFFSET = 1.15;

    /**
     * Factor of the standard deviation in the BTRS parameter b.
     */
    private static final double B_FACTOR = 2.53;

    /**
     * Constant term of the BTRS parameter a.
     */
    private static final double A_OFFSET = -0.0873;

    /**
     * Factor of b in the BTRS parameter a.
     */
    private static final double A_B_FACTOR = 0.0248;

    /**
     * Factor of the success probability in the BTRS parameter a.
     */
    private static final double A_PROBABILITY_FACTOR = 0.01;

    /**
     * Constant term of the BTRS squeeze limit vr.
     */
    private static final double VR_OFFSET = 0.92;

    /**
     * Numerator of the term of the BTRS squeeze limit vr depending on b.
     */
    private static final double VR_NUMERATOR = 4.2;

    /**
     * Constant term of the BTRS parameter alpha.
     */
    private static final double ALPHA_OFFSET = 2.83;

    /**
     * Numerator of the term of the BTRS parameter alpha depending on b.
     */
    private static final double ALPHA_NUMERATOR = 5.1;

    /**
     * Smallest value of us for which the BTRS squeeze can be applied.
     */
    private static final double SQUEEZE_LIMIT = 0.07;

    /**
     * Distribution of the generated values, which holds and validates the parameters.
     */
    private final BinomialDist distribution;

    /**
     * Constructor using default parameters and a default {@link Random} instance.
     */
    public BinomialRandomizer() {
        this(new Random());
    }

    /**
     * Constructor using a default {@link Random} instance.
     *
     * @param n                  number of trials, greater than zero.
     * @param successProbability probability of success of each trial, between 0 and 1 (both excluded).
     * @throws IllegalArgumentException if any parameter is outside its domain.
     */
    public BinomialRandomizer(final int n, final double successProbability) {
        this(new Random(), n, successProbability);
    }

    /**
     * Constructor using default parameters.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @throws NullPointerException if {@code internalRandom} is {@code null}.
     */
    public BinomialRandomizer(final Random internalRandom) {
        this(internalRandom, DEFAULT_N, DEFAULT_SUCCESS_PROBABILITY);
    }

    /**
     * Constructor.
     *
     * @param internalRandom     instance in charge of generating pseudo-random values.
     * @param n                  number of trials, greater than zero.
     * @param successProbability probability of success of each trial, between 0 and 1 (both excluded).
     * @throws NullPointerException     if {@code internalRandom} is {@code null}.
     * @throws IllegalArgumentException if any parameter is outside its domain.
     */
    public BinomialRandomizer(final Random internalRandom, final int n, final double successProbability) {
        super(internalRandom);
        distribution = new BinomialDist(n, successProbability);
    }

    /**
     * Constructor using a default {@link Random} instance.
     *
     * @param distribution distribution whose parameters are copied.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     */
    public BinomialRandomizer(final BinomialDist distribution) {
        this(new Random(), distribution);
    }

    /**
     * Constructor.
     *
     * @param internalRandom instance in charge of generating pseudo-random values.
     * @param distribution   distribution whose parameters are copied.
     * @throws NullPointerException if {@code internalRandom} or {@code distribution} is {@code null}.
     */
    public BinomialRandomizer(final Random internalRandom, final BinomialDist distribution) {
        super(internalRandom);
        this.distribution = new BinomialDist(distribution);
    }

    /**
     * Gets the number of trials.
     *
     * @return number of trials.
     */
    public int getN() {
        return distribution.getN();
    }

    /**
     * Sets the number of trials.
     *
     * @param n number of trials, greater than zero.
     * @throws IllegalArgumentException if the value is not greater than zero.
     */
    public void setN(final int n) {
        distribution.setN(n);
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
     * @param successProbability probability of success, between 0 and 1 (both excluded).
     * @throws IllegalArgumentException if the value is outside its domain.
     */
    public void setSuccessProbability(final double successProbability) {
        distribution.setSuccessProbability(successProbability);
    }

    /**
     * Returns the distribution followed by the values generated by the requests that receive no distribution.
     *
     * @return a new instance on each call, holding the parameters of this randomizer.
     */
    @Override
    public BinomialDist getDistribution() {
        return new BinomialDist(distribution);
    }

    /**
     * Sets the parameters of this randomizer to those of the provided distribution, which are copied.
     *
     * @param distribution distribution whose parameters are copied.
     * @throws NullPointerException if {@code distribution} is {@code null}.
     */
    @Override
    public void setDistribution(final BinomialDist distribution) {
        this.distribution.copyFrom(distribution);
    }

    /**
     * Returns next random value following the binomial distribution of this instance.
     *
     * @return next random number of successes, an integer in the range {@code [0, n]}.
     */
    @Override
    public double nextDouble() {
        return generate(distribution);
    }

    /**
     * Gets the type of this randomizer.
     *
     * @return {@link RandomizerType#BINOMIAL_RANDOMIZER}.
     */
    @Override
    public RandomizerType getType() {
        return RandomizerType.BINOMIAL_RANDOMIZER;
    }

    /**
     * Generates a value following the provided distribution.
     *
     * @param sampled distribution followed by the generated value, already validated.
     * @return next random value, an integer number of successes in the range {@code [0, n]}.
     */
    @Override
    protected double generate(final BinomialDist sampled) {
        final var n = sampled.getN();
        final var p = sampled.getSuccessProbability();
        final var s = Math.min(p, 1.0 - p);

        final var k = n * s < REJECTION_THRESHOLD ? nextByInversion(n, s) : nextByRejection(n, s);

        return p > 0.5 ? n - k : k;
    }

    /**
     * Generates a number of successes by sequential inversion of the cumulative distribution function.
     *
     * @param n number of trials.
     * @param s success probability, not greater than 0.5, such that {@code n s} is small.
     * @return number of successes.
     */
    private int nextByInversion(final int n, final double s) {
        final var zeroProbability = Math.exp(n * Math.log1p(-s));
        final var odds = s / (1.0 - s);

        var u = nextOpenUniform();
        var probability = zeroProbability;
        var k = 0;
        while (u > probability) {
            u -= probability;
            // once the probability underflows, no larger k can be reached either
            if (k == n || probability == 0.0) {
                // rounding errors exhausted the support: start again
                u = nextOpenUniform();
                probability = zeroProbability;
                k = 0;
            } else {
                k++;
                probability *= odds * (n - k + 1) / k;
            }
        }

        return k;
    }

    /**
     * Generates a number of successes using the BTRS transformed rejection method.
     *
     * @param n number of trials.
     * @param s success probability, not greater than 0.5, such that {@code n s} is large.
     * @return number of successes.
     */
    private int nextByRejection(final int n, final double s) {
        final var sigma = Math.sqrt(n * s * (1.0 - s));
        final var b = B_OFFSET + B_FACTOR * sigma;
        final var a = A_OFFSET + A_B_FACTOR * b + A_PROBABILITY_FACTOR * s;
        final var c = n * s + 0.5;
        final var vr = VR_OFFSET - VR_NUMERATOR / b;
        final var alpha = (ALPHA_OFFSET + ALPHA_NUMERATOR / b) * sigma;
        // double arithmetic so that n + 1 does not overflow
        final var m = (int) Math.floor((n + 1.0) * s);
        final var h = Gamma.factln(m) + Gamma.factln(n - m);
        final var logOdds = Math.log(s / (1.0 - s));

        while (true) {
            final var u = nextOpenUniform() - 0.5;
            var v = nextOpenUniform();
            final var us = 0.5 - Math.abs(u);
            final var candidate = Math.floor((2.0 * a / us + b) * u + c);
            if (candidate < 0.0 || candidate > n) {
                continue;
            }

            final var k = (int) candidate;
            if (us >= SQUEEZE_LIMIT && v <= vr) {
                return k;
            }

            v = Math.log(v * alpha / (a / (us * us) + b));
            if (v <= h - Gamma.factln(k) - Gamma.factln(n - k) + (k - m) * logOdds) {
                return k;
            }
        }
    }
}
