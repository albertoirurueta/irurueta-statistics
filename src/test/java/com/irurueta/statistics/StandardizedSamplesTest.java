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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Tests of {@link StandardizedSamples}.
 */
class StandardizedSamplesTest {

    /**
     * Tolerance of the computations.
     */
    private static final double TOLERANCE = 1e-12;

    /**
     * Median of the samples.
     */
    private static final double MEDIAN = 3.0;

    /**
     * Interquartile range of the samples.
     */
    private static final double RANGE = 2.0;

    /**
     * Value repeated in samples whose interquartile range is zero.
     */
    private static final double REPEATED = 1.0;

    /**
     * Samples are standardized with their median and interquartile range.
     */
    @Test
    void of_whenDistinctSamples_usesMedianAndInterquartileRange() {
        final var result = StandardizedSamples.of(EstimatorTestHelper.summarize(1.0, 2.0, MEDIAN, 4.0, 5.0))
                .orElseThrow();

        assertEquals(MEDIAN, result.location(0.0), TOLERANCE);
        assertEquals(RANGE, result.scale(1.0), TOLERANCE);
        assertEquals(0.0, result.mean(z -> z), TOLERANCE);
    }

    /**
     * The standard deviation is used when the interquartile range is zero.
     */
    @Test
    void of_whenInterquartileRangeIsZero_usesStandardDeviation() {
        final var samples = EstimatorTestHelper.summarize(0.0, REPEATED, REPEATED, REPEATED, REPEATED, RANGE);

        final var result = StandardizedSamples.of(samples).orElseThrow();

        assertEquals(Math.sqrt(samples.variance()), result.scale(1.0), TOLERANCE);
    }

    /**
     * No samples, constant samples and samples whose spread overflows cannot be standardized.
     */
    @Test
    void of_whenSpreadIsNotPositiveAndFinite_returnsEmpty() {
        final var huge = Double.MAX_VALUE;

        assertTrue(StandardizedSamples.of(EstimatorTestHelper.summarize()).isEmpty());
        assertTrue(StandardizedSamples.of(EstimatorTestHelper.summarize(REPEATED, REPEATED)).isEmpty());
        assertTrue(StandardizedSamples.of(EstimatorTestHelper.summarize(-huge, -huge, huge, huge)).isEmpty());
        assertTrue(StandardizedSamples.of(EstimatorTestHelper.summarize(0.0, 0.0, 0.0, 0.0, Double.MIN_VALUE, huge))
                .isEmpty());
    }
}
