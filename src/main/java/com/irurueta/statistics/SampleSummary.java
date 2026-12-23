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

import java.util.Arrays;
import java.util.function.DoubleUnaryOperator;

/**
 * Summary of a set of samples using bounded memory: distinct values in ascending order, each with the number of
 * samples having it.
 * <p>
 * The summary is exact while the number of distinct values does not exceed its capacity. Above that, neighbouring
 * values are merged into their weighted mean, following the idea of the t-digest algorithm (T. Dunning and O. Ertl,
 * "Computing extremely accurate quantiles using t-digests", 2019): the number of samples that a merged point may hold
 * is proportional to {@code q (1 - q)}, {@code q} being its cumulative fraction, so that points are finer towards both
 * tails. The minimum and the maximum are always kept exactly.
 * <p>
 * New values are gathered in a buffer of the size of the capacity, which is merged into the points only when it is
 * full. Reading the summary works on a merged copy, so it never changes later results: the same samples added in the
 * same order always produce the same points. Memory is {@code O(capacity)} and adding a value takes amortized
 * {@code O(log capacity)} time.
 * <p>
 * Instances are not thread safe.
 */
final class SampleSummary {

    /**
     * Default maximum number of points.
     */
    static final int DEFAULT_CAPACITY = 16384;

    /**
     * Minimum allowed capacity.
     */
    static final int MIN_CAPACITY = 100;

    /**
     * Factor relating the logarithm of the count with the initial size limit of merged points.
     */
    private static final double SCALE_FACTOR = 4.0;

    /**
     * Maximum number of points.
     */
    private final int capacity;

    /**
     * Values added since the last time the buffer was full.
     */
    private final double[] buffer;

    /**
     * Number of values held by the buffer.
     */
    private int bufferSize;

    /**
     * Total number of added samples.
     */
    private long count;

    /**
     * Points containing all samples except those in the buffer.
     */
    private Points points = new Points(new double[0], new long[0], true);

    /**
     * Cached points containing all samples, or {@code null} if it has to be computed again.
     */
    private Points view = points;

    /**
     * Creates a summary with {@link #DEFAULT_CAPACITY}.
     */
    SampleSummary() {
        this(DEFAULT_CAPACITY);
    }

    /**
     * Creates a summary.
     *
     * @param capacity maximum number of points.
     * @throws IllegalArgumentException if capacity is lower than {@link #MIN_CAPACITY}.
     */
    SampleSummary(final int capacity) {
        if (capacity < MIN_CAPACITY) {
            throw new IllegalArgumentException("capacity must be at least " + MIN_CAPACITY);
        }
        this.capacity = capacity;
        buffer = new double[capacity];
    }

    /**
     * Adds a sample. {@code -0.0} is considered equal to {@code 0.0}.
     *
     * @param value sample to be added. The caller must have checked that it is finite.
     */
    void add(final double value) {
        buffer[bufferSize] = value == 0.0 ? 0.0 : value;
        bufferSize++;
        count++;
        view = null;
        if (bufferSize == capacity) {
            points = view();
            bufferSize = 0;
        }
    }

    /**
     * Gets the number of added samples.
     *
     * @return number of samples.
     */
    long getCount() {
        return count;
    }

    /**
     * Gets the number of weighted points.
     *
     * @return number of points, never larger than the capacity.
     */
    int size() {
        return view().values().length;
    }

    /**
     * Gets the value of a point. Points are sorted in ascending order.
     *
     * @param i position of the point, from 0 to {@code size() - 1}.
     * @return value of the point.
     * @throws ArrayIndexOutOfBoundsException if the position is out of range.
     */
    double value(final int i) {
        return view().values()[i];
    }

    /**
     * Gets the number of samples of a point.
     *
     * @param i position of the point, from 0 to {@code size() - 1}.
     * @return weight of the point.
     * @throws ArrayIndexOutOfBoundsException if the position is out of range.
     */
    long weight(final int i) {
        return view().weights()[i];
    }

    /**
     * Gets the smallest sample.
     *
     * @return minimum, or NaN if there are no samples.
     */
    double min() {
        return count == 0 ? Double.NaN : value(0);
    }

    /**
     * Gets the largest sample.
     *
     * @return maximum, or NaN if there are no samples.
     */
    double max() {
        return count == 0 ? Double.NaN : value(size() - 1);
    }

    /**
     * Gets the mean of the samples. It does not overflow for large values.
     *
     * @return mean, or NaN if there are no samples.
     */
    double mean() {
        if (count == 0) {
            return Double.NaN;
        }
        final var current = view();
        final var total = (double) count;
        final var accumulator = new Accumulator();
        for (var i = 0; i < current.values().length; i++) {
            accumulator.add(current.values()[i] * (current.weights()[i] / total));
        }
        // rounding must not take the mean out of the range of the samples
        return Math.max(min(), Math.min(max(), accumulator.get()));
    }

    /**
     * Gets the variance of the samples, dividing by their number.
     *
     * @return variance, {@code +Infinity} if it overflows, or NaN if there are no samples.
     */
    double variance() {
        if (count == 0) {
            return Double.NaN;
        }
        final var current = view();
        final var mean = mean();
        final var total = (double) count;
        final var accumulator = new Accumulator();
        for (var i = 0; i < current.values().length; i++) {
            final var diff = current.values()[i] - mean;
            accumulator.add(diff * (current.weights()[i] / total) * diff);
        }
        return accumulator.get();
    }

    /**
     * Gets the median of the samples.
     *
     * @return median, or NaN if there are no samples.
     */
    double median() {
        return quantile(0.5);
    }

    /**
     * Gets a quantile of the samples, interpolating linearly between the two nearest ones.
     *
     * @param p probability, between 0 and 1, both included.
     * @return quantile, or NaN if there are no samples.
     * @throws IllegalArgumentException if p is NaN or out of range.
     */
    double quantile(final double p) {
        if (!(p >= 0.0 && p <= 1.0)) {
            throw new IllegalArgumentException("p must be between 0.0 and 1.0");
        }
        if (count == 0) {
            return Double.NaN;
        }
        final var position = p * (count - 1);
        final var lower = (long) position;
        final var fraction = position - lower;
        final var low = sample(lower);
        final var high = sample(Math.min(lower + 1, count - 1));
        return low == high ? low : low * (1.0 - fraction) + high * fraction;
    }

    /**
     * Gets the largest number of samples held by one point.
     *
     * @return largest weight, 0 if there are no samples.
     */
    long maxWeight() {
        return Arrays.stream(view().weights()).max().orElse(0L);
    }

    /**
     * Indicates whether the points are exactly the distinct samples.
     *
     * @return false once different values have been merged, true otherwise.
     */
    boolean isExact() {
        return view().exact();
    }

    /**
     * Computes the sum over all samples of a function, using compensated summation.
     *
     * @param f function, evaluated once for every point.
     * @return sum of the values of the function multiplied by the weights of the points.
     */
    double sum(final DoubleUnaryOperator f) {
        final var current = view();
        final var accumulator = new Accumulator();
        for (var i = 0; i < current.values().length; i++) {
            accumulator.add(current.weights()[i] * f.applyAsDouble(current.values()[i]));
        }
        return accumulator.get();
    }

    /**
     * Gets the points containing all samples, without modifying the state that determines later results.
     *
     * @return the points.
     */
    private Points view() {
        if (view == null) {
            final var merged = mergeBuffer();
            view = merged.values().length > capacity ? compress(merged) : merged;
        }
        return view;
    }

    /**
     * Merges the buffered values with the points, joining equal values.
     *
     * @return the merged points, which might exceed the capacity.
     */
    private Points mergeBuffer() {
        // the order of the buffer is irrelevant, so it can be sorted in place
        Arrays.sort(buffer, 0, bufferSize);
        final var oldValues = points.values();
        final var oldWeights = points.weights();
        final var values = new double[oldValues.length + bufferSize];
        final var weights = new long[values.length];
        var size = 0;
        var i = 0;
        var j = 0;
        while (i < oldValues.length || j < bufferSize) {
            final double value;
            final long weight;
            if (j >= bufferSize || i < oldValues.length && oldValues[i] <= buffer[j]) {
                value = oldValues[i];
                weight = oldWeights[i];
                i++;
            } else {
                value = buffer[j];
                weight = 1L;
                j++;
            }
            if (size > 0 && values[size - 1] == value) {
                weights[size - 1] += weight;
            } else {
                values[size] = value;
                weights[size] = weight;
                size++;
            }
        }
        return new Points(Arrays.copyOf(values, size), Arrays.copyOf(weights, size), points.exact());
    }

    /**
     * Merges neighbouring points until at most half of the capacity remains.
     *
     * @param source points to be merged, containing all samples.
     * @return the merged points.
     */
    private Points compress(final Points source) {
        final var target = capacity / 2;
        var scale = SCALE_FACTOR * Math.log(count) / target;
        var result = cluster(source, scale);
        while (result.values().length > target) {
            scale *= 2.0;
            result = cluster(source, scale);
        }
        return result;
    }

    /**
     * Makes one pass merging neighbouring points while the size limit allows it. The first and last points are kept.
     *
     * @param source points to be merged, containing all samples.
     * @param scale  factor multiplying {@code q (1 - q) count} to obtain the size limit of a merged point.
     * @return the merged points.
     */
    private Points cluster(final Points source, final double scale) {
        final var last = source.values().length - 1;
        final var values = new double[last + 1];
        final var weights = new long[last + 1];
        values[0] = source.values()[0];
        weights[0] = source.weights()[0];
        var size = 1;
        // number of samples before the point being built
        var before = weights[0];
        var value = source.values()[1];
        var weight = source.weights()[1];
        for (var i = 2; i < last; i++) {
            final var nextValue = source.values()[i];
            final var nextWeight = source.weights()[i];
            final var total = weight + nextWeight;
            final var q = (before + 0.5 * total) / count;
            if (total <= scale * q * (1.0 - q) * count) {
                final var fraction = (double) nextWeight / total;
                value = Math.min(nextValue, value * (1.0 - fraction) + nextValue * fraction);
                weight = total;
            } else {
                values[size] = value;
                weights[size] = weight;
                size++;
                before += weight;
                value = nextValue;
                weight = nextWeight;
            }
        }
        values[size] = value;
        weights[size] = weight;
        size++;
        values[size] = source.values()[last];
        weights[size] = source.weights()[last];
        size++;
        return new Points(Arrays.copyOf(values, size), Arrays.copyOf(weights, size), false);
    }

    /**
     * Gets a sample by its position in ascending order.
     *
     * @param index position of the sample, from 0 to {@code count - 1}.
     * @return value of the point containing the sample.
     */
    private double sample(final long index) {
        final var current = view();
        var i = 0;
        var cumulative = current.weights()[0];
        while (cumulative <= index) {
            i++;
            cumulative += current.weights()[i];
        }
        return current.values()[i];
    }

    /**
     * Weighted points in ascending order.
     *
     * @param values  distinct values of the points.
     * @param weights number of samples of each point.
     * @param exact   false if different values have been merged.
     */
    private record Points(double[] values, long[] weights, boolean exact) {
    }

    /**
     * Compensated (Neumaier) summation.
     */
    private static final class Accumulator {

        /**
         * Current sum.
         */
        private double total;

        /**
         * Accumulated rounding error.
         */
        private double error;

        /**
         * Adds a term.
         *
         * @param term term to be added.
         */
        private void add(final double term) {
            final var next = total + term;
            if (Math.abs(total) >= Math.abs(term)) {
                error += total - next + term;
            } else {
                error += term - next + total;
            }
            total = next;
        }

        /**
         * Gets the compensated sum.
         *
         * @return the sum, without compensation if it is not finite.
         */
        private double get() {
            return Double.isFinite(total) ? total + error : total;
        }
    }
}
