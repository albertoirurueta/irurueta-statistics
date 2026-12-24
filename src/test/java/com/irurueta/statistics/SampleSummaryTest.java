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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Arrays;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link SampleSummary}.
 */
class SampleSummaryTest {

    /**
     * Seed of the random generators.
     */
    private static final long SEED = 1234L;

    /**
     * Small capacity used to force merging.
     */
    private static final int CAPACITY = 1000;

    /**
     * Number of samples of the large tests.
     */
    private static final int LARGE = 1_000_000;

    /**
     * Number of samples of the medium tests.
     */
    private static final int MEDIUM = 100_000;

    /**
     * Tolerance of exact results.
     */
    private static final double ERROR = 1e-12;

    /**
     * Relative tolerance of the mean of merged samples.
     */
    private static final double MEAN_ERROR = 1e-10;

    /**
     * Tolerance in probability of quantiles of merged samples.
     */
    private static final double PROBABILITY_ERROR = 0.01;

    /**
     * Probabilities at which quantiles are checked.
     */
    private static final double[] PROBABILITIES = {0.0005, 0.01, 0.1, 0.25, 0.5, 0.75, 0.9, 0.99, 0.9995};

    /**
     * Mean of normal samples.
     */
    private static final double MU = 10.0;

    /**
     * Standard deviation of normal samples.
     */
    private static final double SIGMA = 2.0;

    /**
     * The default constructor keeps as many distinct values as the default capacity.
     */
    @Test
    void constructor_whenDefault_isExactUpToDefaultCapacity() {
        final var summary = new SampleSummary();
        for (var i = 0; i < SampleSummary.DEFAULT_CAPACITY; i++) {
            summary.add(i);
        }

        assertTrue(summary.isExact());
        assertEquals(SampleSummary.DEFAULT_CAPACITY, summary.size());

        summary.add(-1.0);

        assertFalse(summary.isExact());
        assertTrue(summary.size() <= SampleSummary.DEFAULT_CAPACITY / 2);
    }

    /**
     * A capacity below the minimum is rejected.
     */
    @Test
    void constructor_whenCapacityTooSmall_throwsIllegalArgumentException() {
        final var capacity = SampleSummary.MIN_CAPACITY - 1;

        assertThrows(IllegalArgumentException.class, () -> new SampleSummary(capacity));
    }

    /**
     * An empty summary has no points and undefined statistics.
     */
    @Test
    void getCount_whenEmpty_returnsZeroAndUndefinedStatistics() {
        final var summary = new SampleSummary();

        assertEquals(0L, summary.getCount());
        assertEquals(0, summary.size());
        assertEquals(0L, summary.maxWeight());
        assertTrue(summary.isExact());
        assertTrue(Double.isNaN(summary.min()));
        assertTrue(Double.isNaN(summary.max()));
        assertTrue(Double.isNaN(summary.mean()));
        assertTrue(Double.isNaN(summary.variance()));
        assertTrue(Double.isNaN(summary.median()));
        assertEquals(0.0, summary.sum(x -> x));
    }

    /**
     * Below capacity, all statistics are exact.
     */
    @Test
    void add_whenBelowCapacity_keepsExactStatistics() {
        final var summary = new SampleSummary();
        for (final var value : new double[]{4.0, 1.0, 3.0, 1.0, 6.0, 3.0}) {
            summary.add(value);
        }

        assertEquals(6L, summary.getCount());
        assertEquals(4, summary.size());
        assertEquals(1.0, summary.value(0));
        assertEquals(2L, summary.weight(0));
        assertEquals(3.0, summary.value(1));
        assertEquals(2L, summary.weight(1));
        assertEquals(4.0, summary.value(2));
        assertEquals(6.0, summary.value(3));
        assertEquals(1.0, summary.min());
        assertEquals(6.0, summary.max());
        assertEquals(3.0, summary.mean(), ERROR);
        assertEquals(3.0, summary.variance(), ERROR);
        assertEquals(3.0, summary.median(), ERROR);
        assertEquals(1.0, summary.quantile(0.0));
        assertEquals(1.5, summary.quantile(0.25), ERROR);
        assertEquals(6.0, summary.quantile(1.0));
        assertEquals(3.2, summary.quantile(0.64), ERROR);
        assertEquals(2L, summary.maxWeight());
        assertTrue(summary.isExact());
        assertEquals(72.0, summary.sum(x -> x * x), ERROR);
    }

    /**
     * The median of an even number of samples is the average of the two central ones.
     */
    @Test
    void median_whenEvenCount_averagesCentralSamples() {
        final var summary = new SampleSummary();
        summary.add(1.0);
        summary.add(2.0);
        summary.add(5.0);
        summary.add(9.0);

        assertEquals(3.5, summary.median(), ERROR);
    }

    /**
     * Probabilities out of range are rejected.
     *
     * @param p invalid probability.
     */
    @ParameterizedTest
    @ValueSource(doubles = {-0.1, 1.1, Double.NaN})
    void quantile_whenProbabilityOutOfRange_throwsIllegalArgumentException(final double p) {
        final var summary = new SampleSummary();

        assertThrows(IllegalArgumentException.class, () -> summary.quantile(p));
    }

    /**
     * Negative and positive zeros are the same value.
     */
    @Test
    void add_whenNegativeZero_joinsItWithZero() {
        final var summary = new SampleSummary();
        summary.add(-0.0);
        summary.add(0.0);

        assertEquals(1, summary.size());
        assertEquals(2L, summary.weight(0));
        assertEquals(0.0, summary.min());
    }

    /**
     * Repeated values are never merged, whatever their number.
     */
    @Test
    void add_whenRepeatedValues_staysExact() {
        final var summary = new SampleSummary(SampleSummary.MIN_CAPACITY);
        for (var i = 0; i < MEDIUM; i++) {
            summary.add(i % SampleSummary.MIN_CAPACITY);
        }

        assertTrue(summary.isExact());
        assertEquals(MEDIUM, summary.getCount());
        assertEquals(SampleSummary.MIN_CAPACITY, summary.size());
        assertEquals(MEDIUM / SampleSummary.MIN_CAPACITY, summary.maxWeight());
        assertEquals((SampleSummary.MIN_CAPACITY - 1) / 2.0, summary.mean(), ERROR);
    }

    /**
     * Above capacity, the size is bounded while count, extremes, mean and quantiles of normal samples are kept.
     */
    @Test
    void add_whenNormalSamplesAboveCapacity_keepsApproximateStatistics() {
        final var random = new Random(SEED);
        final var values = new double[LARGE];
        for (var i = 0; i < LARGE; i++) {
            values[i] = MU + SIGMA * random.nextGaussian();
        }

        final var summary = summarize(new SampleSummary(), values);

        assertSummarizes(summary, values, SampleSummary.DEFAULT_CAPACITY);
        for (final var p : PROBABILITIES) {
            assertEquals(p, NormalDist.cdf(summary.quantile(p), MU, SIGMA), PROBABILITY_ERROR);
        }
        assertEquals(SIGMA * SIGMA, summary.variance(), SIGMA * SIGMA * PROBABILITY_ERROR);
    }

    /**
     * Quantiles of heavy tailed samples are kept above capacity.
     */
    @Test
    void quantile_whenCauchySamplesAboveCapacity_isApproximate() {
        final var random = new Random(SEED);
        final var summary = new SampleSummary();
        for (var i = 0; i < LARGE; i++) {
            summary.add(Math.tan(Math.PI * (random.nextDouble() - 0.5)));
        }

        assertFalse(summary.isExact());
        assertTrue(summary.size() <= SampleSummary.DEFAULT_CAPACITY);
        for (final var p : PROBABILITIES) {
            assertEquals(p, CauchyDist.cdf(summary.quantile(p), 0.0, 1.0), PROBABILITY_ERROR);
        }
    }

    /**
     * Sorted and reversed samples are summarized as accurately as shuffled ones.
     *
     * @param sign 1 for ascending samples, -1 for descending ones.
     */
    @ParameterizedTest
    @ValueSource(ints = {1, -1})
    void add_whenSortedSamples_keepsApproximateStatistics(final int sign) {
        final var values = new double[MEDIUM];
        for (var i = 0; i < MEDIUM; i++) {
            values[i] = sign * (MEDIUM + i);
        }

        final var summary = summarize(new SampleSummary(CAPACITY), values);

        assertSummarizes(summary, values, CAPACITY);
        final var min = summary.min();
        for (final var p : PROBABILITIES) {
            assertEquals(p, (summary.quantile(p) - min) / MEDIUM, PROBABILITY_ERROR);
        }
    }

    /**
     * Reading the summary while adding samples does not change the resulting points.
     */
    @Test
    void add_whenReadInBetween_producesSamePoints() {
        final var random = new Random(SEED);
        final var expected = new SampleSummary(SampleSummary.MIN_CAPACITY);
        final var summary = new SampleSummary(SampleSummary.MIN_CAPACITY);
        for (var i = 0; i < MEDIUM; i++) {
            final var value = random.nextGaussian();
            expected.add(value);
            summary.add(value);
            if (i % 37 == 0) {
                assertTrue(summary.size() <= SampleSummary.MIN_CAPACITY);
            }
        }

        assertEquals(expected.size(), summary.size());
        for (var i = 0; i < expected.size(); i++) {
            assertEquals(expected.value(i), summary.value(i));
            assertEquals(expected.weight(i), summary.weight(i));
        }
    }

    /**
     * Points remain sorted and weights add up to the count after merging.
     */
    @Test
    void size_whenMerged_keepsSortedPointsAddingUpToCount() {
        final var random = new Random(SEED);
        final var summary = new SampleSummary(SampleSummary.MIN_CAPACITY);
        for (var i = 0; i < MEDIUM; i++) {
            summary.add(random.nextDouble());
        }

        var total = summary.weight(0);
        for (var i = 1; i < summary.size(); i++) {
            assertTrue(summary.value(i - 1) < summary.value(i));
            total += summary.weight(i);
        }
        assertEquals(MEDIUM, total);
        assertEquals(1L, summary.weight(0));
    }

    /**
     * Values near the largest double do not overflow the mean.
     *
     * @param samples number of samples, below and above capacity.
     */
    @ParameterizedTest
    @ValueSource(ints = {10, 10_000})
    void mean_whenHugeValues_doesNotOverflow(final int samples) {
        final var summary = new SampleSummary(SampleSummary.MIN_CAPACITY);
        for (var i = 0; i < samples; i++) {
            summary.add(Double.MAX_VALUE * (1.0 - i * ERROR));
        }

        assertEquals(1.0, summary.mean() / Double.MAX_VALUE, samples * ERROR);
        assertTrue(Double.isFinite(summary.median()));
        for (var i = 0; i < summary.size(); i++) {
            assertTrue(Double.isFinite(summary.value(i)));
        }
    }

    /**
     * Opposite huge values have a null mean and an infinite variance.
     */
    @Test
    void variance_whenItOverflows_returnsInfinity() {
        final var summary = new SampleSummary();
        summary.add(-Double.MAX_VALUE);
        summary.add(Double.MAX_VALUE);

        assertEquals(0.0, summary.mean());
        assertEquals(Double.POSITIVE_INFINITY, summary.variance());
    }

    /**
     * Adds all values to a summary.
     *
     * @param summary summary to be filled.
     * @param values  values to be added.
     * @return the summary.
     */
    private static SampleSummary summarize(final SampleSummary summary, final double[] values) {
        Arrays.stream(values).forEach(summary::add);
        return summary;
    }

    /**
     * Checks that a merged summary keeps count, extremes and mean, with a bounded size.
     *
     * @param summary summary of the values.
     * @param values   summarized values.
     * @param capacity capacity of the summary.
     */
    private static void assertSummarizes(final SampleSummary summary, final double[] values, final int capacity) {
        final var statistics = Arrays.stream(values).summaryStatistics();

        assertFalse(summary.isExact());
        assertTrue(summary.size() <= capacity);
        assertEquals(values.length, summary.getCount());
        assertEquals(statistics.getMin(), summary.min());
        assertEquals(statistics.getMax(), summary.max());
        assertEquals(statistics.getAverage(), summary.mean(), Math.abs(statistics.getAverage()) * MEAN_ERROR);
    }


    /**
     * Once samples have been merged, sums of polynomials of second degree are still exact, because every merged point
     * keeps the mean and the variance of its samples.
     */
    @Test
    void sum_whenMergedAndFunctionIsQuadratic_isExact() {
        final var random = new Random(SEED);
        final var values = new double[MEDIUM];
        var expected = 0.0;
        for (var i = 0; i < MEDIUM; i++) {
            values[i] = -Math.log(1.0 - random.nextDouble());
            expected += values[i] * values[i] - 3.0 * values[i];
        }

        final var summary = summarize(new SampleSummary(SampleSummary.MIN_CAPACITY), values);

        assertFalse(summary.isExact());
        assertEquals(expected, summary.sum(x -> x * x - 3.0 * x), Math.abs(expected) * MEAN_ERROR);
    }

    /**
     * Once samples have been merged, functions are only evaluated inside the range of the samples, and sums of smooth
     * functions are much closer to the exact ones than when evaluating them at the means of the merged points.
     */
    @Test
    void sum_whenMerged_evaluatesInsideRangeAndCorrectsSpread() {
        final var random = new Random(SEED);
        final var values = new double[MEDIUM];
        var expected = 0.0;
        for (var i = 0; i < MEDIUM; i++) {
            values[i] = -Math.log(1.0 - random.nextDouble());
            expected += Math.log(values[i]);
        }

        final var summary = summarize(new SampleSummary(SampleSummary.MIN_CAPACITY), values);
        final var min = summary.min();
        final var max = summary.max();
        final var corrected = summary.sum(x -> {
            assertTrue(x >= min && x <= max);
            return Math.log(x);
        });
        var uncorrected = 0.0;
        for (var i = 0; i < summary.size(); i++) {
            uncorrected += summary.weight(i) * Math.log(summary.value(i));
        }

        assertTrue(Math.abs(corrected - expected) < 0.25 * Math.abs(uncorrected - expected));
    }
}
