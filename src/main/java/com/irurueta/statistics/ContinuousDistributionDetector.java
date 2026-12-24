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
 * Detects which continuous distribution fits a set of {@code double} samples best, among the 18 continuous values of
 * {@link DistributionType}.
 * <p>
 * The distribution of a fit is an instance of the class named by its type, for instance a {@link NormalDist} when the
 * type is {@link DistributionType#NORMAL}.
 * <pre>{@code
 * final var detector = new ContinuousDistributionDetector();
 * detector.add(block);      // as many times as needed
 * final var best = detector.detect();
 * }</pre>
 * <p>
 * The Kolmogorov-Smirnov distance is measured just before and at every point of the summary of the samples. Once
 * samples have been merged (see {@link #isExact()}), it can differ from the distance to the exact samples by at most
 * the fraction of samples held by the largest merged point.
 * <p>
 * See {@link DistributionDetector} for how samples are summarized, which candidates are left out, how fits are ranked
 * and for thread safety.
 */
public final class ContinuousDistributionDetector extends DistributionDetector<ContinuousDistribution> {

    /**
     * Creates a detector keeping at most 16384 distinct values.
     */
    public ContinuousDistributionDetector() {
        this(SampleSummary.DEFAULT_CAPACITY);
    }

    /**
     * Creates a detector. A larger capacity gives more accurate results for data sets with many distinct values, at
     * the expense of memory, which is proportional to it, and of time.
     *
     * @param capacity maximum number of distinct values kept before merging them.
     * @throws IllegalArgumentException if capacity is lower than {@link #MIN_CAPACITY}.
     */
    public ContinuousDistributionDetector(final int capacity) {
        super(false, requireCapacity(capacity));
    }

    /**
     * Adds a sample.
     *
     * @param value sample.
     * @throws IllegalArgumentException if the value is NaN or infinite.
     */
    public void add(final double value) {
        requireFinite(value);
        addValue(value);
    }

    /**
     * Adds a block of samples.
     *
     * @param values samples. The array is not kept.
     * @throws NullPointerException     if {@code values} is {@code null}.
     * @throws IllegalArgumentException if any value is NaN or infinite, in which case no sample of the block is added.
     */
    public void add(final double[] values) {
        add(values, 0, values.length);
    }

    /**
     * Adds a part of an array as a block of samples.
     *
     * @param values array containing the samples. It is not kept.
     * @param offset position of the first sample to be added.
     * @param length number of samples to be added.
     * @throws NullPointerException      if {@code values} is {@code null}.
     * @throws IndexOutOfBoundsException if {@code offset} and {@code length} do not define a range of the array.
     * @throws IllegalArgumentException  if any value of the range is NaN or infinite, in which case no sample of the
     *                                   block is added.
     */
    public void add(final double[] values, final int offset, final int length) {
        Objects.checkFromIndexSize(offset, length, values.length);
        final var end = offset + length;
        // the whole block is checked before adding anything
        for (var i = offset; i < end; i++) {
            requireFinite(values[i]);
        }
        for (var i = offset; i < end; i++) {
            addValue(values[i]);
        }
    }

    @Override
    DistributionEstimator<? extends ContinuousDistribution> createEstimator(final DistributionType type) {
        return switch (type) {
            case UNIFORM -> new UniformEstimator();
            case NORMAL -> new NormalEstimator();
            case EXPONENTIAL -> new ExponentialEstimator();
            case CAUCHY -> new CauchyEstimator();
            case LOGISTIC -> new LogisticEstimator();
            case LOGNORMAL -> new LognormalEstimator();
            case RAYLEIGH -> new RayleighEstimator();
            case WEIBULL -> new WeibullEstimator();
            case LAPLACE -> new LaplaceEstimator();
            case TRIANGULAR -> new TriangularEstimator();
            case PARETO -> new ParetoEstimator();
            case GUMBEL -> new GumbelEstimator();
            case GAMMA -> new GammaEstimator();
            case CHI_SQUARED -> new ChiSquaredEstimator();
            case BETA -> new BetaEstimator();
            case STUDENT_T -> new StudentTEstimator();
            case F -> new FEstimator();
            case KOLMOGOROV_SMIRNOV -> new KolmogorovSmirnovEstimator();
            case POISSON, BINOMIAL, GEOMETRIC -> throw new IllegalArgumentException(type + " is not continuous");
        };
    }

    @Override
    <T> double distance(final SampleSummary samples, final DistributionEstimator<T> estimator, final T distribution)
            throws MaxIterationsExceededException {
        final var count = (double) samples.getCount();
        final var size = samples.size();
        var cumulative = 0L;
        var result = 0.0;
        for (var i = 0; i < size; i++) {
            final var cdf = estimator.cdf(samples.value(i), distribution);
            // the empirical distribution just before the point and at the point
            final var before = cumulative / count;
            cumulative += samples.weight(i);
            result = Math.max(result, Math.max(Math.abs(cdf - before), Math.abs(cdf - cumulative / count)));
        }
        return result;
    }

    /**
     * Checks that a sample is finite.
     *
     * @param value sample.
     * @throws IllegalArgumentException if the value is NaN or infinite.
     */
    private static void requireFinite(final double value) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("samples must be finite");
        }
    }
}
