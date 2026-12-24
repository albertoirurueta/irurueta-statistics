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

import java.util.Optional;

/**
 * Maximum likelihood estimator of a {@link TriangularDist}.
 * <p>
 * For given ends {@code a} and {@code b}, the logarithm of the likelihood is a convex function of the mode between two
 * consecutive samples, so the best mode is one of the samples, and all of them are evaluated in linear time using
 * cumulative sums. The ends are searched with {@link NelderMead} as {@code ln(min - a)} and {@code ln(b - max)}, with
 * the mode at a sample other than the smallest and the largest ones. The cases {@code a = c = min} and
 * {@code b = c = max}, which that parametrization cannot reach, are solved separately, and the most likely of all
 * solutions is returned.
 * </p>
 * <p>
 * The search of the ends finds a local maximum, starting from several points. Samples are standardized to the range
 * {@code [0, 1]}. At least two distinct values are needed.
 * </p>
 */
final class TriangularEstimator implements DistributionEstimator<TriangularDist> {

    /**
     * Initial distances between the ends of the distribution and the extreme samples, as logarithms of fractions of
     * the range of the samples.
     */
    private static final double[] STARTS = {Math.log(0.01), Math.log(0.2), Math.log(1.0)};

    /**
     * Initial displacements of the search of the ends.
     */
    private static final double[] STEP = {1.0, 1.0};

    /**
     * Upper limit of the width of a distribution having the mode at one of its ends, as a multiple of the range of the
     * samples.
     */
    private static final double MAX_END_WIDTH = 2.0;

    /**
     * Logarithm of the numerator of the density.
     */
    private static final double LOG_TWO = Math.log(2.0);

    /**
     * {@inheritDoc}
     */
    @Override
    public DistributionType getType() {
        return DistributionType.TRIANGULAR;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<TriangularDist> estimate(final SampleSummary samples) throws MaxIterationsExceededException {
        if (samples.getCount() == 0) {
            return Optional.empty();
        }
        final var min = samples.min();
        final var max = samples.max();
        final var range = max - min;
        if (!(range > 0.0 && Double.isFinite(range))) {
            return Optional.empty();
        }

        final var points = new Standardized(samples, min, max, range);

        final var lower = points.fitModeAtMin();
        final var upper = points.fitModeAtMax();
        var best = lower.likelihood() >= upper.likelihood() ? lower : upper;

        if (points.hasInnerPoints()) {
            final var inner = points.fitInnerMode();
            if (inner.likelihood() > best.likelihood()) {
                best = inner;
            }
        }

        final var a = best.a();
        final var b = best.b();
        if (!Double.isFinite(b - a)) {
            return Optional.empty();
        }
        return Optional.of(new TriangularDist(a, b, best.c()));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double logP(final double x, final TriangularDist distribution) {
        final var a = distribution.getA();
        final var b = distribution.getB();
        final var c = distribution.getC();
        if (!(x >= a && x <= b)) {
            return Double.NEGATIVE_INFINITY;
        }
        final var peak = LOG_TWO - Math.log(b - a);
        if (x < c) {
            return peak + Math.log(x - a) - Math.log(c - a);
        }
        if (x > c) {
            return peak + Math.log(b - x) - Math.log(b - c);
        }
        return peak;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double cdf(final double x, final TriangularDist distribution) {
        return distribution.cdf(x);
    }

    /**
     * A candidate solution.
     *
     * @param a          minimum of the support.
     * @param b          maximum of the support.
     * @param c          mode.
     * @param likelihood logarithm of the likelihood of the standardized samples.
     */
    private record Candidate(double a, double b, double c, double likelihood) {
    }

    /**
     * The mode maximizing the likelihood for some given ends.
     *
     * @param index      position of the point that is the mode.
     * @param likelihood logarithm of the likelihood of the standardized samples.
     */
    private record Mode(int index, double likelihood) {
    }

    /**
     * Weighted points of the summary, standardized to the range of the samples.
     */
    private static final class Standardized {

        /**
         * Smallest sample.
         */
        private final double min;

        /**
         * Largest sample.
         */
        private final double max;

        /**
         * Difference between the largest and the smallest samples.
         */
        private final double range;

        /**
         * Total number of samples.
         */
        private final double count;

        /**
         * Values of the points, in ascending order.
         */
        private final double[] values;

        /**
         * Number of samples of each point.
         */
        private final double[] weights;

        /**
         * Distance of each point to the minimum, as a fraction of the range.
         */
        private final double[] fromMin;

        /**
         * Distance of each point to the maximum, as a fraction of the range.
         */
        private final double[] toMax;

        /**
         * Sum over the samples above each point of the logarithm of their distance to the maximum of the support, for
         * the ends being evaluated.
         */
        private final double[] upperSums;

        /**
         * Copies the points of a summary.
         *
         * @param samples summary having at least two points.
         * @param min     smallest sample.
         * @param max     largest sample.
         * @param range   difference between them.
         */
        private Standardized(final SampleSummary samples, final double min, final double max, final double range) {
            this.min = min;
            this.max = max;
            this.range = range;
            count = samples.getCount();
            final var size = samples.size();
            values = new double[size];
            weights = new double[size];
            fromMin = new double[size];
            toMax = new double[size];
            upperSums = new double[size];
            for (var i = 0; i < size; i++) {
                values[i] = samples.value(i);
                weights[i] = samples.weight(i);
                fromMin[i] = (values[i] - min) / range;
                toMax[i] = (max - values[i]) / range;
            }
        }

        /**
         * Indicates whether there are points other than the extreme ones.
         *
         * @return true if there are at least three points.
         */
        private boolean hasInnerPoints() {
            return values.length > 2;
        }

        /**
         * Fits the distribution whose minimum and mode are the smallest sample.
         *
         * @return the solution.
         * @throws MaxIterationsExceededException if the maximum of the support cannot be found.
         */
        private Candidate fitModeAtMin() throws MaxIterationsExceededException {
            final var width = endWidth(fromMin, weights[weights.length - 1]);
            final var b = Math.max(Math.nextUp(max), min + range * width);
            return new Candidate(min, b, min, endLikelihood(fromMin, width));
        }

        /**
         * Fits the distribution whose maximum and mode are the largest sample.
         *
         * @return the solution.
         * @throws MaxIterationsExceededException if the minimum of the support cannot be found.
         */
        private Candidate fitModeAtMax() throws MaxIterationsExceededException {
            final var width = endWidth(toMax, weights[0]);
            final var a = Math.min(Math.nextDown(min), max - range * width);
            return new Candidate(a, max, max, endLikelihood(toMax, width));
        }

        /**
         * Finds the width of a distribution whose mode is at one end. The derivative of the likelihood is proportional
         * to {@code sum(d / (width - d)) - n}, which decreases from infinity at width 1 to a negative value at 2.
         *
         * @param distances  distances of the points to the end holding the mode.
         * @param farWeight  number of samples farthest from the mode, whose distance is 1.
         * @return the most likely width, as a multiple of the range of the samples.
         * @throws MaxIterationsExceededException if the root cannot be found.
         */
        private double endWidth(final double[] distances, final double farWeight)
                throws MaxIterationsExceededException {
            // half of the bound given by the farthest samples alone, so that rounding cannot change the sign
            final var lowest = 1.0 + farWeight / (2.0 * count);
            return RootFinder.find(width -> {
                var sum = -count;
                for (var i = 0; i < distances.length; i++) {
                    sum += weights[i] * (distances[i] / (width - distances[i]));
                }
                return sum;
            }, lowest, MAX_END_WIDTH);
        }

        /**
         * Computes the likelihood of a distribution whose mode is at one end.
         *
         * @param distances distances of the points to the end holding the mode.
         * @param width     width of the distribution, larger than 1.
         * @return logarithm of the likelihood of the standardized samples.
         */
        private double endLikelihood(final double[] distances, final double width) {
            var sum = count * (LOG_TWO - 2.0 * Math.log(width));
            for (var i = 0; i < distances.length; i++) {
                sum += weights[i] * Math.log(width - distances[i]);
            }
            return sum;
        }

        /**
         * Fits the distribution whose mode is neither the smallest nor the largest sample.
         *
         * @return the best solution found.
         * @throws MaxIterationsExceededException if the search of the ends does not converge.
         */
        private Candidate fitInnerMode() throws MaxIterationsExceededException {
            double[] solution = null;
            Mode best = null;
            for (final var start : STARTS) {
                final var ends = NelderMead.minimize(p -> -bestMode(p).likelihood(), new double[]{start, start},
                        STEP);
                final var mode = bestMode(ends);
                if (best == null || mode.likelihood() > best.likelihood()) {
                    solution = ends;
                    best = mode;
                }
            }

            final var a = Math.min(Math.nextDown(min), min - range * Math.exp(solution[0]));
            final var b = Math.max(Math.nextUp(max), max + range * Math.exp(solution[1]));
            return new Candidate(a, b, values[best.index()], best.likelihood());
        }

        /**
         * Finds the best mode, other than the extreme points, for some ends.
         *
         * @param ends logarithms of the distances of the ends to the extreme samples, as fractions of their range.
         * @return the best mode. Its likelihood is NaN or infinitely negative if the ends are not feasible.
         */
        private Mode bestMode(final double[] ends) {
            final var left = Math.exp(ends[0]);
            final var right = Math.exp(ends[1]);
            final var last = values.length - 1;

            var upperSum = 0.0;
            var upperCount = 0.0;
            for (var i = last; i >= 0; i--) {
                upperSums[i] = upperSum;
                upperSum += weights[i] * Math.log(toMax[i] + right);
                upperCount += weights[i];
            }

            final var constant = upperCount * (LOG_TWO - Math.log(1.0 + left + right));
            var lowerSum = weights[0] * Math.log(left);
            var lowerCount = weights[0];
            var index = 1;
            var likelihood = Double.NEGATIVE_INFINITY;
            for (var i = 1; i < last; i++) {
                final var above = count - lowerCount - weights[i];
                final var value = constant + lowerSum - lowerCount * Math.log(fromMin[i] + left)
                        + upperSums[i] - above * Math.log(toMax[i] + right);
                if (value > likelihood) {
                    likelihood = value;
                    index = i;
                }
                lowerSum += weights[i] * Math.log(fromMin[i] + left);
                lowerCount += weights[i];
            }
            return new Mode(index, likelihood);
        }
    }
}
