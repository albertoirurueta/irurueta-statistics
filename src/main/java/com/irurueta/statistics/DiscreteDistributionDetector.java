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

import java.util.Objects;

/**
 * Detects which discrete distribution fits a set of {@code int} samples best, among the 3 discrete values of
 * {@link DistributionType}: Poisson, binomial and geometric. Negative samples are outside the support of all of them,
 * so no distribution can be fitted once a negative sample has been added.
 * <p>
 * The distribution of a fit is an instance of the class named by its type, for instance a {@link PoissonDist} when the
 * type is {@link DistributionType#POISSON}.
 * <pre>{@code
 * final var detector = new DiscreteDistributionDetector();
 * detector.add(block);      // as many times as needed
 * final var best = detector.detect();
 * }</pre>
 * <p>
 * The Kolmogorov-Smirnov distance is measured only at integers, the points where the cumulative distributions of
 * discrete variables change: at every point of the summary of the samples and at the integer before it. Once samples
 * have been merged (see {@link #isExact()}), merged points might not be integers, and the distance can differ from the
 * one to the exact samples by at most the fraction of samples held by the largest merged point.
 * <p>
 * See {@link DistributionDetector} for how samples are summarized, which candidates are left out, how fits are ranked
 * and for thread safety.
 */
public final class DiscreteDistributionDetector extends DistributionDetector<DiscreteDistribution> {

    /**
     * Creates a detector keeping at most 16384 distinct values.
     */
    public DiscreteDistributionDetector() {
        this(SampleSummary.DEFAULT_CAPACITY);
    }

    /**
     * Creates a detector. A larger capacity gives more accurate results for data sets with many distinct values, at
     * the expense of memory, which is proportional to it, and of time.
     *
     * @param capacity maximum number of distinct values kept before merging them.
     * @throws IllegalArgumentException if capacity is lower than {@link #MIN_CAPACITY}.
     */
    public DiscreteDistributionDetector(final int capacity) {
        super(true, requireCapacity(capacity));
    }

    /**
     * Adds a sample.
     *
     * @param value sample.
     */
    public void add(final int value) {
        addValue(value);
    }

    /**
     * Adds a block of samples.
     *
     * @param values samples. The array is not kept.
     * @throws NullPointerException if {@code values} is {@code null}.
     */
    public void add(final int[] values) {
        add(values, 0, values.length);
    }

    /**
     * Adds a part of an array as a block of samples.
     *
     * @param values array containing the samples. It is not kept.
     * @param offset position of the first sample to be added.
     * @param length number of samples to be added.
     * @throws NullPointerException      if {@code values} is {@code null}.
     * @throws IndexOutOfBoundsException if {@code offset} and {@code length} do not define a range of the array, in
     *                                   which case no sample is added.
     */
    public void add(final int[] values, final int offset, final int length) {
        Objects.checkFromIndexSize(offset, length, values.length);
        final var end = offset + length;
        for (var i = offset; i < end; i++) {
            addValue(values[i]);
        }
    }

    @Override
    DistributionEstimator<? extends DiscreteDistribution> createEstimator(final DistributionType type) {
        return switch (type) {
            case POISSON -> new PoissonEstimator();
            case BINOMIAL -> new BinomialEstimator();
            case GEOMETRIC -> new GeometricEstimator();
            case UNIFORM, NORMAL, EXPONENTIAL, CAUCHY, LOGISTIC, LOGNORMAL, RAYLEIGH, WEIBULL, LAPLACE, TRIANGULAR,
                    PARETO, GUMBEL, GAMMA, CHI_SQUARED, BETA, STUDENT_T, F, KOLMOGOROV_SMIRNOV ->
                    throw new IllegalArgumentException(type + " is not discrete");
        };
    }

    @Override
    <T> double distance(final SampleSummary samples, final DistributionEstimator<T> estimator, final T distribution)
            throws MaxIterationsExceededException {
        final var count = (double) samples.getCount();
        final var size = samples.size();
        var cumulative = 0L;
        var result = 0.0;
        var i = 0;
        while (i < size) {
            // merged points need not be integers: all those counted for the first time at one integer are joined
            final var integer = Math.ceil(samples.value(i));
            final var before = cumulative / count;
            while (i < size && Math.ceil(samples.value(i)) == integer) {
                cumulative += samples.weight(i);
                i++;
            }
            final var previous = Math.abs(estimator.cdf(integer - 1.0, distribution) - before);
            final var current = Math.abs(estimator.cdf(integer, distribution) - cumulative / count);
            result = Math.max(result, Math.max(previous, current));
        }
        return result;
    }
}
