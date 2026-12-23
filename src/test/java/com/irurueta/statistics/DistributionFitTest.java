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
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests for {@link DistributionFit}.
 */
class DistributionFitTest {

    /**
     * Tolerance of the comparisons with hand-computed values.
     */
    private static final double ABSOLUTE_ERROR = 1e-12;

    /**
     * Number of samples of the fit used by most tests.
     */
    private static final long SAMPLE_COUNT = 100L;

    /**
     * Log likelihood of the fit used by most tests.
     */
    private static final double LOG_LIKELIHOOD = -250.0;

    /**
     * Kolmogorov-Smirnov distance of the fit used by most tests.
     */
    private static final double DISTANCE = 0.125;

    /**
     * BIC of the fit used by most tests: {@code 2 ln 100 + 500}.
     */
    private static final double BIC = 509.21034037197618;

    /**
     * AIC of the fit used by most tests: {@code 4 + 500}.
     */
    private static final double AIC = 504.0;

    /**
     * AICc of the fit used by most tests: {@code 504 + 12 / 97}.
     */
    private static final double AICC = 504.12371134020619;

    /**
     * The constructor stores the provided values and distribution instance.
     */
    @Test
    void constructor_whenValuesAreProvided_returnsThemFromGetters() {
        final var distribution = new NormalDist();

        final var fit = new DistributionFit<>(DistributionType.NORMAL, distribution, SAMPLE_COUNT,
                LOG_LIKELIHOOD, DISTANCE);

        assertEquals(DistributionType.NORMAL, fit.getType());
        assertSame(distribution, fit.getDistribution());
        assertEquals(SAMPLE_COUNT, fit.getSampleCount());
        assertEquals(LOG_LIKELIHOOD, fit.getLogLikelihood());
        assertEquals(DISTANCE, fit.getKolmogorovSmirnovDistance());
    }

    /**
     * BIC equals the hand-computed value.
     */
    @Test
    void getBic_whenTwoParameters_returnsHandComputedValue() {
        assertEquals(BIC, createFit().getBic(), ABSOLUTE_ERROR);
    }

    /**
     * BIC of a distribution without parameters is twice the negated log likelihood.
     */
    @Test
    void getBic_whenNoParameters_returnsNegatedDoubleLogLikelihood() {
        final var fit = createFit(DistributionType.KOLMOGOROV_SMIRNOV, 1L, -3.5);

        assertEquals(7.0, fit.getBic(), ABSOLUTE_ERROR);
    }

    /**
     * BIC uses sample counts larger than the range of an int.
     */
    @Test
    void getBic_whenSampleCountExceedsIntRange_returnsHandComputedValue() {
        // 2 ln 1e10 = 46.051701859880914
        final var fit = createFit(DistributionType.NORMAL, 10_000_000_000L, 0.0);

        assertEquals(46.051701859880914, fit.getBic(), ABSOLUTE_ERROR);
    }

    /**
     * AIC equals the hand-computed value.
     */
    @Test
    void getAic_whenTwoParameters_returnsHandComputedValue() {
        assertEquals(AIC, createFit().getAic(), ABSOLUTE_ERROR);
    }

    /**
     * AICc equals the hand-computed value.
     */
    @Test
    void getAicc_whenEnoughSamples_returnsHandComputedValue() {
        assertEquals(AICC, createFit().getAicc(), ABSOLUTE_ERROR);
    }

    /**
     * AICc is finite for the smallest sample count where the correction is defined: {@code 26 + 24 / 1}.
     */
    @Test
    void getAicc_whenSampleCountIsParameterCountPlusTwo_returnsFiniteValue() {
        final var fit = createFit(DistributionType.TRIANGULAR, 5L, -10.0);

        assertEquals(50.0, fit.getAicc(), ABSOLUTE_ERROR);
    }

    /**
     * AICc is positive infinity when there are no more samples than parameters plus one.
     *
     * @param type        type of the fitted distribution.
     * @param sampleCount number of samples.
     */
    @ParameterizedTest
    @CsvSource({"TRIANGULAR, 4", "TRIANGULAR, 3", "TRIANGULAR, 1", "NORMAL, 3", "KOLMOGOROV_SMIRNOV, 1"})
    void getAicc_whenNotEnoughSamples_returnsPositiveInfinity(final DistributionType type, final long sampleCount) {
        final var fit = createFit(type, sampleCount, -10.0);

        assertEquals(Double.POSITIVE_INFINITY, fit.getAicc());
    }

    /**
     * The score of each criterion is the value of the matching getter.
     *
     * @param criterion criterion being scored.
     */
    @ParameterizedTest
    @EnumSource(SelectionCriterion.class)
    void getScore_whenCriterionIsProvided_returnsMatchingValue(final SelectionCriterion criterion) {
        final var expected = switch (criterion) {
            case BIC -> BIC;
            case AIC -> AIC;
            case AICC -> AICC;
            case KOLMOGOROV_SMIRNOV -> DISTANCE;
        };

        assertEquals(expected, createFit().getScore(criterion), ABSOLUTE_ERROR);
    }

    /**
     * A null criterion is rejected.
     */
    @Test
    void getScore_whenCriterionIsNull_throwsNullPointerException() {
        final var fit = createFit();

        assertThrows(NullPointerException.class, () -> fit.getScore(null));
    }

    /**
     * Creates the fit of a normal distribution used by most tests.
     *
     * @return a new fit.
     */
    private static DistributionFit<NormalDist> createFit() {
        return createFit(DistributionType.NORMAL, SAMPLE_COUNT, LOG_LIKELIHOOD);
    }

    /**
     * Creates a fit. Its distribution instance is irrelevant for the scores.
     *
     * @param type          type of the fitted distribution.
     * @param sampleCount   number of samples.
     * @param logLikelihood log likelihood.
     * @return a new fit.
     */
    private static DistributionFit<NormalDist> createFit(
            final DistributionType type, final long sampleCount, final double logLikelihood) {
        return new DistributionFit<>(type, new NormalDist(), sampleCount, logLikelihood, DISTANCE);
    }
}
