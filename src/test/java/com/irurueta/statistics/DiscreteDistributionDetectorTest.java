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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests for {@link DiscreteDistributionDetector}.
 */
class DiscreteDistributionDetectorTest {

    /**
     * Seed of the random generator of the samples.
     */
    private static final long SEED = 1234L;

    /**
     * Number of samples of the data sets.
     */
    private static final int SAMPLES = 2000;

    /**
     * Smallest capacity.
     */
    private static final int SMALL_CAPACITY = DistributionDetector.MIN_CAPACITY;

    /**
     * Mean of the Poisson samples.
     */
    private static final double LAMBDA = 4.0;

    /**
     * Mean of the Poisson samples having more distinct values than the small capacity.
     */
    private static final double LARGE_LAMBDA = 1e7;

    /**
     * Tolerance of exact computations.
     */
    private static final double TOLERANCE = 1e-12;

    /**
     * Tolerance of estimates, relative to the mean.
     */
    private static final double ESTIMATE_TOLERANCE = 0.05;

    /**
     * Sizes of the blocks of uneven size.
     */
    private static final int[] BLOCKS = {1, 7, 100, 0, 3, 512, 2};

    /**
     * Number of samples of the end-to-end detections.
     */
    private static final int MANY_SAMPLES = 20000;

    /**
     * Tolerance of the estimates from many samples, relative to the parameter or to one if the parameter is smaller.
     */
    private static final double PARAMETER_TOLERANCE = 0.05;

    /**
     * A new detector has no samples and tests all discrete distributions with BIC.
     */
    @Test
    void constructor_whenDefault_testsAllDiscreteDistributionsWithBic() {
        final var detector = new DiscreteDistributionDetector();

        assertEquals(0L, detector.getSampleCount());
        assertTrue(detector.isExact());
        assertEquals(SelectionCriterion.BIC, detector.getCriterion());
        assertEquals(EnumSet.of(DistributionType.POISSON, DistributionType.BINOMIAL, DistributionType.GEOMETRIC),
                detector.getCandidates());
    }

    /**
     * A capacity below the minimum is rejected.
     */
    @Test
    void constructor_whenCapacityTooSmall_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new DiscreteDistributionDetector(SMALL_CAPACITY - 1));
    }

    /**
     * Single values and ranges add only the requested samples.
     */
    @Test
    void add_whenSingleValueAndRange_countsOnlyAddedSamples() {
        final var detector = new DiscreteDistributionDetector();

        detector.add(1);
        detector.add(new int[]{-1, 2, 3, -1}, 1, 2);

        assertEquals(3L, detector.getSampleCount());
        assertTrue(detector.fit(DistributionType.POISSON).isPresent());
    }

    /**
     * A null array is rejected.
     */
    @Test
    void add_whenArrayIsNull_throwsNullPointerException() {
        final var detector = new DiscreteDistributionDetector();

        assertThrows(NullPointerException.class, () -> detector.add((int[]) null));
        assertThrows(NullPointerException.class, () -> detector.add(null, 0, 0));
    }

    /**
     * Invalid ranges are rejected.
     */
    @Test
    void add_whenRangeInvalid_throwsIndexOutOfBoundsException() {
        final var detector = new DiscreteDistributionDetector();
        final var values = new int[]{1, 2};

        assertThrows(IndexOutOfBoundsException.class, () -> detector.add(values, -1, 1));
        assertThrows(IndexOutOfBoundsException.class, () -> detector.add(values, 0, -1));
        assertThrows(IndexOutOfBoundsException.class, () -> detector.add(values, 1, 2));
        assertEquals(0L, detector.getSampleCount());
    }

    /**
     * An array, single values and blocks give identical results, both below and above the capacity.
     *
     * @param lambda mean of the samples, large enough in one case to exceed the small capacity.
     */
    @ParameterizedTest
    @ValueSource(doubles = {LAMBDA, LARGE_LAMBDA})
    void detect_whenSamplesAddedInDifferentWays_givesIdenticalFits(final double lambda) {
        final var samples = poissonSamples(lambda);
        final var whole = new DiscreteDistributionDetector(SMALL_CAPACITY);
        final var single = new DiscreteDistributionDetector(SMALL_CAPACITY);
        final var blocks = new DiscreteDistributionDetector(SMALL_CAPACITY);

        whole.add(samples);
        for (final var sample : samples) {
            single.add(sample);
        }
        var offset = 0;
        for (var i = 0; offset < samples.length; i++) {
            final var length = Math.min(BLOCKS[i % BLOCKS.length], samples.length - offset);
            blocks.add(samples, offset, length);
            offset += length;
            // reading in between must not change later results
            blocks.isExact();
        }

        assertEquals(lambda < SMALL_CAPACITY, whole.isExact());
        final var expected = whole.fit();
        assertFalse(expected.isEmpty());
        assertSameFits(expected, single.fit());
        assertSameFits(expected, blocks.fit());
    }

    /**
     * Poisson samples are detected as Poisson, also once merged.
     *
     * @param lambda mean of the samples.
     */
    @ParameterizedTest
    @ValueSource(doubles = {LAMBDA, LARGE_LAMBDA})
    void detect_whenPoissonSamples_returnsPoisson(final double lambda) {
        final var detector = new DiscreteDistributionDetector(SMALL_CAPACITY);
        detector.add(poissonSamples(lambda));

        final var fit = detector.detect().orElseThrow();

        assertEquals(DistributionType.POISSON, fit.getType());
        assertEquals(SAMPLES, fit.getSampleCount());
        final var distribution = assertInstanceOf(PoissonDist.class, fit.getDistribution());
        assertEquals(lambda, distribution.getLambda(), lambda * ESTIMATE_TOLERANCE);
    }

    /**
     * Samples added after a detection are taken into account.
     */
    @Test
    void detect_whenSamplesAddedAfterwards_usesAllOfThem() {
        final var detector = new DiscreteDistributionDetector();
        detector.add(new int[]{1, 2});
        final var first = detector.fit(DistributionType.POISSON).orElseThrow();

        detector.add(6);
        final var second = detector.fit(DistributionType.POISSON).orElseThrow();

        assertEquals(2L, first.getSampleCount());
        assertEquals(3L, second.getSampleCount());
        assertEquals(3.0, assertInstanceOf(PoissonDist.class, second.getDistribution()).getLambda(), TOLERANCE);
    }

    /**
     * Fits are sorted by the score of every criterion, and the best one is detected.
     *
     * @param criterion criterion.
     */
    @ParameterizedTest
    @EnumSource(SelectionCriterion.class)
    void fit_whenCriterionSet_sortsFitsByItsScore(final SelectionCriterion criterion) {
        final var detector = new DiscreteDistributionDetector();
        detector.add(poissonSamples(LAMBDA));

        detector.setCriterion(criterion);
        final var fits = detector.fit();

        assertEquals(criterion, detector.getCriterion());
        for (var i = 1; i < fits.size(); i++) {
            assertTrue(fits.get(i - 1).getScore(criterion) <= fits.get(i).getScore(criterion));
        }
        assertEquals(fits.getFirst().getType(), detector.detect().orElseThrow().getType());
    }

    /**
     * Only the candidates are tested.
     */
    @Test
    void setCandidates_whenSubset_testsOnlyThem() {
        final var detector = new DiscreteDistributionDetector();
        detector.add(poissonSamples(LAMBDA));

        detector.setCandidates(Set.of(DistributionType.GEOMETRIC));

        assertEquals(Set.of(DistributionType.GEOMETRIC), detector.getCandidates());
        assertEquals(List.of(DistributionType.GEOMETRIC), types(detector.fit()));
    }

    /**
     * Invalid candidates are rejected, keeping the previous ones.
     */
    @Test
    void setCandidates_whenInvalid_throwsAndKeepsPreviousOnes() {
        final var detector = new DiscreteDistributionDetector();
        final var previous = detector.getCandidates();
        final var empty = Set.<DistributionType>of();
        final var continuous = EnumSet.of(DistributionType.POISSON, DistributionType.NORMAL);
        final var withNull = new HashSet<>(Arrays.asList(DistributionType.POISSON, null));

        assertThrows(IllegalArgumentException.class, () -> detector.setCandidates(empty));
        assertThrows(IllegalArgumentException.class, () -> detector.setCandidates(continuous));
        assertThrows(NullPointerException.class, () -> detector.setCandidates(withNull));
        assertThrows(NullPointerException.class, () -> detector.setCandidates(null));
        assertEquals(previous, detector.getCandidates());
    }

    /**
     * Every fit of one distribution gives a new instance.
     */
    @Test
    void fit_whenCalledTwice_returnsNewInstances() {
        final var detector = new DiscreteDistributionDetector();
        detector.add(poissonSamples(LAMBDA));

        final var first = detector.fit(DistributionType.POISSON).orElseThrow();
        final var second = detector.fit(DistributionType.POISSON).orElseThrow();

        assertNotSame(first.getDistribution(), second.getDistribution());
    }

    /**
     * Continuous and null types are rejected.
     */
    @Test
    void fit_whenTypeIsInvalid_throws() {
        final var detector = new DiscreteDistributionDetector();

        assertThrows(IllegalArgumentException.class, () -> detector.fit(DistributionType.NORMAL));
        assertThrows(NullPointerException.class, () -> detector.fit((DistributionType) null));
    }

    /**
     * The selection of estimators rejects continuous types.
     */
    @Test
    void createEstimator_whenContinuousType_throwsIllegalArgumentException() {
        final var detector = new DiscreteDistributionDetector();

        assertThrows(IllegalArgumentException.class, () -> detector.createEstimator(DistributionType.NORMAL));
    }

    /**
     * Every discrete type has its own estimator.
     *
     * @param type type of distribution.
     */
    @ParameterizedTest
    @EnumSource(value = DistributionType.class, names = {"POISSON", "BINOMIAL", "GEOMETRIC"})
    void createEstimator_whenDiscreteType_returnsItsEstimator(final DistributionType type) {
        assertEquals(type, new DiscreteDistributionDetector().createEstimator(type).getType());
    }

    /**
     * Reset removes the samples, keeping criterion and candidates.
     */
    @Test
    void reset_whenSamplesAdded_removesThemAndKeepsSettings() {
        final var detector = new DiscreteDistributionDetector();
        detector.add(poissonSamples(LAMBDA));
        detector.setCriterion(SelectionCriterion.AICC);
        detector.setCandidates(Set.of(DistributionType.POISSON));

        detector.reset();

        assertEquals(0L, detector.getSampleCount());
        assertTrue(detector.detect().isEmpty());
        assertEquals(SelectionCriterion.AICC, detector.getCriterion());
        assertEquals(Set.of(DistributionType.POISSON), detector.getCandidates());
    }

    /**
     * Without samples nothing can be fitted.
     */
    @Test
    void detect_whenNoSamples_returnsEmpty() {
        final var detector = new DiscreteDistributionDetector();

        assertTrue(detector.fit().isEmpty());
        assertTrue(detector.detect().isEmpty());
    }

    /**
     * A distribution needs more samples than parameters.
     */
    @Test
    void fit_whenOneSample_returnsEmpty() {
        final var detector = new DiscreteDistributionDetector();
        detector.add(3);

        assertTrue(detector.detect().isEmpty());
    }

    /**
     * Constant samples are not binomial, but can be fitted by the other distributions.
     */
    @Test
    void fit_whenConstantSamples_leavesBinomialOut() {
        final var detector = new DiscreteDistributionDetector();
        detector.add(new int[]{3, 3, 3, 3});

        assertEquals(EnumSet.of(DistributionType.POISSON, DistributionType.GEOMETRIC),
                EnumSet.copyOf(types(detector.fit())));
    }

    /**
     * No distribution has negative samples in its support.
     */
    @Test
    void detect_whenNegativeSample_returnsEmpty() {
        final var detector = new DiscreteDistributionDetector();
        detector.add(new int[]{-1, 2, 3, 4});

        assertTrue(detector.fit().isEmpty());
        assertTrue(detector.detect().isEmpty());
    }

    /**
     * The Kolmogorov-Smirnov distance compares the cumulative distributions at integers only.
     */
    @Test
    void fit_whenPoisson_computesKolmogorovSmirnovDistanceAtIntegers() {
        final var detector = new DiscreteDistributionDetector();
        detector.add(new int[]{3, 3, 3});

        final var fit = detector.fit(DistributionType.POISSON).orElseThrow();

        // the largest difference is the cdf of a Poisson distribution of mean 3 just below the only sample value
        final var expected = Math.exp(-3.0) * (1.0 + 3.0 + 4.5);
        assertEquals(expected, fit.getKolmogorovSmirnovDistance(), TOLERANCE);
    }

    /**
     * A sample equal to zero is compared with the cumulative distribution before it, which is zero.
     */
    @Test
    void fit_whenSamplesIncludeZero_computesKolmogorovSmirnovDistance() {
        final var detector = new DiscreteDistributionDetector();
        detector.add(new int[]{0, 0, 0, 0, 1});

        final var fit = detector.fit(DistributionType.GEOMETRIC).orElseThrow();

        // the success probability is 1 / 1.2, the cdf at zero
        assertEquals(1.0 / 1.2 - 0.8, fit.getKolmogorovSmirnovDistance(), TOLERANCE);
    }

    /**
     * Every discrete distribution is detected from its own samples, with parameters close to the true ones.
     *
     * @param type type of distribution.
     */
    @ParameterizedTest
    @EnumSource(value = DistributionType.class, names = {"POISSON", "BINOMIAL", "GEOMETRIC"})
    void detect_whenSamplesOfDistribution_returnsItWithItsParameters(final DistributionType type) {
        final var random = new Random(SEED);
        final var randomizer = switch (type) {
            case POISSON -> new PoissonRandomizer(random, LAMBDA);
            case BINOMIAL -> new BinomialRandomizer(random, 10, 0.3);
            case GEOMETRIC -> new GeometricRandomizer(random, 0.3);
            default -> throw new IllegalArgumentException(type + " is not discrete");
        };
        final var expected = switch (type) {
            case POISSON -> new double[]{LAMBDA};
            case BINOMIAL -> new double[]{10, 0.3};
            case GEOMETRIC -> new double[]{0.3};
            default -> throw new IllegalArgumentException(type + " is not discrete");
        };
        final var samples = new int[MANY_SAMPLES];
        randomizer.fill(samples);
        final var detector = new DiscreteDistributionDetector();
        detector.add(samples);

        final var fit = detector.detect().orElseThrow();

        assertEquals(type, fit.getType());
        assertEquals(MANY_SAMPLES, fit.getSampleCount());
        final var actual = switch (fit.getDistribution()) {
            case PoissonDist d -> new double[]{d.getLambda()};
            case BinomialDist d -> new double[]{d.getN(), d.getSuccessProbability()};
            case GeometricDist d -> new double[]{d.getSuccessProbability()};
            default -> throw new IllegalArgumentException("unknown distribution");
        };
        assertEquals(expected.length, actual.length);
        for (var i = 0; i < actual.length; i++) {
            assertEquals(expected[i], actual[i], PARAMETER_TOLERANCE * Math.max(expected[i], 1.0));
        }
    }

    /**
     * Draws seeded Poisson samples.
     *
     * @param lambda mean of the samples.
     * @return the samples.
     */
    private static int[] poissonSamples(final double lambda) {
        final var randomizer = new PoissonRandomizer(new Random(SEED), lambda);
        final var samples = new int[SAMPLES];
        randomizer.fill(samples);
        return samples;
    }

    /**
     * Gets the types of some fits.
     *
     * @param fits fits.
     * @return types, in the same order.
     */
    private static List<DistributionType> types(final List<DistributionFit<DiscreteDistribution>> fits) {
        return fits.stream().map(DistributionFit::getType).toList();
    }

    /**
     * Asserts that two lists of fits are identical.
     *
     * @param expected expected fits.
     * @param actual   actual fits.
     */
    private static void assertSameFits(final List<DistributionFit<DiscreteDistribution>> expected,
            final List<DistributionFit<DiscreteDistribution>> actual) {
        assertEquals(types(expected), types(actual));
        for (var i = 0; i < expected.size(); i++) {
            final var first = expected.get(i);
            final var second = actual.get(i);
            assertEquals(first.getSampleCount(), second.getSampleCount());
            assertEquals(first.getLogLikelihood(), second.getLogLikelihood());
            assertEquals(first.getKolmogorovSmirnovDistance(), second.getKolmogorovSmirnovDistance());
        }
    }
}
