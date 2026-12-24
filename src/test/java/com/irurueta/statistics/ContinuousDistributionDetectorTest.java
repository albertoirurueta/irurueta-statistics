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
import java.util.function.Consumer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests for {@link ContinuousDistributionDetector}.
 */
class ContinuousDistributionDetectorTest {

    /**
     * Seed of the random generator of the samples.
     */
    private static final long SEED = 1234L;

    /**
     * Number of samples of the data sets.
     */
    private static final int SAMPLES = 2000;

    /**
     * Smallest capacity, so that samples are merged.
     */
    private static final int SMALL_CAPACITY = DistributionDetector.MIN_CAPACITY;

    /**
     * Mean of the normal samples.
     */
    private static final double MEAN = 5.0;

    /**
     * Standard deviation of the normal samples.
     */
    private static final double STANDARD_DEVIATION = 2.0;

    /**
     * Tolerance of exact computations.
     */
    private static final double TOLERANCE = 1e-12;

    /**
     * Tolerance of estimates.
     */
    private static final double ESTIMATE_TOLERANCE = 0.2;

    /**
     * Sizes of the blocks of uneven size.
     */
    private static final int[] BLOCKS = {1, 7, 100, 0, 3, 512, 2};

    /**
     * Number of samples of the end-to-end detections.
     */
    private static final int MANY_SAMPLES = 20000;

    /**
     * Number of blocks of the data sets that do not fit in the summary.
     */
    private static final int LARGE_BLOCKS = 100;

    /**
     * Number of samples of each of those blocks.
     */
    private static final int LARGE_BLOCK_SIZE = 10000;

    /**
     * Tolerance of the estimates from many samples, relative to the parameter or to one if the parameter is smaller.
     */
    private static final double PARAMETER_TOLERANCE = 0.05;

    /**
     * Tolerance of the estimates of degrees of freedom, whose standard error is much larger.
     */
    private static final double DEGREES_OF_FREEDOM_TOLERANCE = 0.15;

    /**
     * A new detector has no samples and tests all continuous distributions with BIC.
     */
    @Test
    void constructor_whenDefault_testsAllContinuousDistributionsWithBic() {
        final var detector = new ContinuousDistributionDetector();

        assertEquals(0L, detector.getSampleCount());
        assertTrue(detector.isExact());
        assertEquals(SelectionCriterion.BIC, detector.getCriterion());
        final var expected = EnumSet.allOf(DistributionType.class);
        expected.removeIf(DistributionType::isDiscrete);
        assertEquals(expected, detector.getCandidates());
    }

    /**
     * A capacity below the minimum is rejected.
     */
    @Test
    void constructor_whenCapacityTooSmall_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new ContinuousDistributionDetector(SMALL_CAPACITY - 1));
    }

    /**
     * Adding samples increases the count.
     */
    @Test
    void add_whenSingleValueAndRange_countsOnlyAddedSamples() {
        final var detector = new ContinuousDistributionDetector();

        detector.add(1.0);
        detector.add(new double[]{Double.NaN, 2.0, 3.0, Double.NaN}, 1, 2);

        assertEquals(3L, detector.getSampleCount());
    }

    /**
     * Non finite values are rejected.
     *
     * @param value rejected value.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void add_whenValueNotFinite_throwsIllegalArgumentException(final double value) {
        final var detector = new ContinuousDistributionDetector();

        assertThrows(IllegalArgumentException.class, () -> detector.add(value));
        assertEquals(0L, detector.getSampleCount());
    }

    /**
     * A block with a non finite value adds nothing.
     *
     * @param value rejected value.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void add_whenBlockHasNonFiniteValue_addsNothing(final double value) {
        final var detector = new ContinuousDistributionDetector();
        final var block = new double[]{1.0, 2.0, value};

        assertThrows(IllegalArgumentException.class, () -> detector.add(block));
        assertEquals(0L, detector.getSampleCount());
    }

    /**
     * A null array is rejected.
     */
    @Test
    void add_whenArrayIsNull_throwsNullPointerException() {
        final var detector = new ContinuousDistributionDetector();

        assertThrows(NullPointerException.class, () -> detector.add((double[]) null));
        assertThrows(NullPointerException.class, () -> detector.add(null, 0, 0));
    }

    /**
     * Invalid ranges are rejected.
     */
    @Test
    void add_whenRangeInvalid_throwsIndexOutOfBoundsException() {
        final var detector = new ContinuousDistributionDetector();
        final var values = new double[]{1.0, 2.0};

        assertThrows(IndexOutOfBoundsException.class, () -> detector.add(values, -1, 1));
        assertThrows(IndexOutOfBoundsException.class, () -> detector.add(values, 0, -1));
        assertThrows(IndexOutOfBoundsException.class, () -> detector.add(values, 1, 2));
        assertEquals(0L, detector.getSampleCount());
    }

    /**
     * An array, single values and blocks give identical results, both below and above the capacity.
     *
     * @param capacity capacity of the summary.
     */
    @ParameterizedTest
    @ValueSource(ints = {SampleSummary.DEFAULT_CAPACITY, SMALL_CAPACITY})
    void detect_whenSamplesAddedInDifferentWays_givesIdenticalFits(final int capacity) {
        final var samples = normalSamples();
        final var whole = new ContinuousDistributionDetector(capacity);
        final var single = new ContinuousDistributionDetector(capacity);
        final var blocks = new ContinuousDistributionDetector(capacity);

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

        assertEquals(capacity > SAMPLES, whole.isExact());
        final var expected = whole.fit();
        assertFalse(expected.isEmpty());
        assertSameFits(expected, single.fit());
        assertSameFits(expected, blocks.fit());
    }

    /**
     * Normal samples are detected as normal, with parameters close to the true ones, also once merged.
     *
     * @param capacity capacity of the summary.
     */
    @ParameterizedTest
    @ValueSource(ints = {SampleSummary.DEFAULT_CAPACITY, SMALL_CAPACITY})
    void detect_whenNormalSamples_returnsNormal(final int capacity) {
        final var detector = new ContinuousDistributionDetector(capacity);
        detector.add(normalSamples());

        final var fit = detector.detect().orElseThrow();

        assertEquals(DistributionType.NORMAL, fit.getType());
        assertEquals(SAMPLES, fit.getSampleCount());
        final var distribution = assertInstanceOf(NormalDist.class, fit.getDistribution());
        assertEquals(MEAN, distribution.getMean(), ESTIMATE_TOLERANCE);
        assertEquals(STANDARD_DEVIATION, distribution.getStandardDeviation(), ESTIMATE_TOLERANCE);
    }

    /**
     * Samples added after a detection are taken into account.
     */
    @Test
    void detect_whenSamplesAddedAfterwards_usesAllOfThem() {
        final var detector = new ContinuousDistributionDetector();
        detector.add(new double[]{0.0, 1.0, 2.0});
        final var first = detector.fit(DistributionType.UNIFORM).orElseThrow();

        detector.add(4.0);
        final var second = detector.fit(DistributionType.UNIFORM).orElseThrow();

        assertEquals(3L, first.getSampleCount());
        assertEquals(4L, second.getSampleCount());
        assertEquals(-4.0 * Math.log(4.0), second.getLogLikelihood(), TOLERANCE);
    }

    /**
     * Fits are sorted by the score of every criterion, and the best one is detected.
     *
     * @param criterion criterion.
     */
    @ParameterizedTest
    @EnumSource(SelectionCriterion.class)
    void fit_whenCriterionSet_sortsFitsByItsScore(final SelectionCriterion criterion) {
        final var detector = new ContinuousDistributionDetector();
        detector.add(normalSamples());

        detector.setCriterion(criterion);
        final var fits = detector.fit();

        assertEquals(criterion, detector.getCriterion());
        for (var i = 1; i < fits.size(); i++) {
            assertTrue(fits.get(i - 1).getScore(criterion) <= fits.get(i).getScore(criterion));
        }
        assertEquals(fits.getFirst().getType(), detector.detect().orElseThrow().getType());
    }

    /**
     * A null criterion is rejected.
     */
    @Test
    void setCriterion_whenNull_throwsNullPointerException() {
        final var detector = new ContinuousDistributionDetector();

        assertThrows(NullPointerException.class, () -> detector.setCriterion(null));
        assertEquals(SelectionCriterion.BIC, detector.getCriterion());
    }

    /**
     * The list of fits cannot be modified.
     */
    @Test
    void fit_whenListModified_throwsUnsupportedOperationException() {
        final var detector = new ContinuousDistributionDetector();
        detector.add(normalSamples());

        final var fits = detector.fit();

        assertThrows(UnsupportedOperationException.class, fits::clear);
    }

    /**
     * Only the candidates are tested, and the set given is copied.
     */
    @Test
    void setCandidates_whenSubset_testsOnlyThem() {
        final var detector = new ContinuousDistributionDetector();
        detector.add(normalSamples());
        final var candidates = EnumSet.of(DistributionType.LAPLACE, DistributionType.UNIFORM);

        detector.setCandidates(candidates);
        candidates.add(DistributionType.NORMAL);

        assertEquals(Set.of(DistributionType.LAPLACE, DistributionType.UNIFORM), detector.getCandidates());
        final var fits = detector.fit();
        assertEquals(2, fits.size());
        assertEquals(DistributionType.LAPLACE, fits.getFirst().getType());
    }

    /**
     * The returned candidates cannot be modified.
     */
    @Test
    void getCandidates_whenModified_throwsUnsupportedOperationException() {
        final var candidates = new ContinuousDistributionDetector().getCandidates();

        assertThrows(UnsupportedOperationException.class, candidates::clear);
    }

    /**
     * Invalid candidates are rejected, keeping the previous ones.
     */
    @Test
    void setCandidates_whenInvalid_throwsAndKeepsPreviousOnes() {
        final var detector = new ContinuousDistributionDetector();
        final var previous = detector.getCandidates();
        final var empty = Set.<DistributionType>of();
        final var discrete = EnumSet.of(DistributionType.NORMAL, DistributionType.POISSON);
        final var withNull = new HashSet<>(Arrays.asList(DistributionType.NORMAL, null));

        assertThrows(IllegalArgumentException.class, () -> detector.setCandidates(empty));
        assertThrows(IllegalArgumentException.class, () -> detector.setCandidates(discrete));
        assertThrows(NullPointerException.class, () -> detector.setCandidates(withNull));
        assertThrows(NullPointerException.class, () -> detector.setCandidates(null));
        assertEquals(previous, detector.getCandidates());
    }

    /**
     * One distribution can be fitted even if it is not a candidate, giving a new instance every time.
     */
    @Test
    void fit_whenTypeIsNotCandidate_estimatesIt() {
        final var detector = new ContinuousDistributionDetector();
        detector.add(normalSamples());
        detector.setCandidates(Set.of(DistributionType.UNIFORM));

        final var first = detector.fit(DistributionType.NORMAL).orElseThrow();
        final var second = detector.fit(DistributionType.NORMAL).orElseThrow();

        assertEquals(DistributionType.NORMAL, first.getType());
        assertNotSame(first.getDistribution(), second.getDistribution());
    }

    /**
     * Discrete and null types are rejected.
     */
    @Test
    void fit_whenTypeIsInvalid_throws() {
        final var detector = new ContinuousDistributionDetector();

        assertThrows(IllegalArgumentException.class, () -> detector.fit(DistributionType.BINOMIAL));
        assertThrows(NullPointerException.class, () -> detector.fit((DistributionType) null));
    }

    /**
     * The selection of estimators rejects discrete types.
     */
    @Test
    void createEstimator_whenDiscreteType_throwsIllegalArgumentException() {
        final var detector = new ContinuousDistributionDetector();

        assertThrows(IllegalArgumentException.class, () -> detector.createEstimator(DistributionType.POISSON));
    }

    /**
     * Every continuous type has its own estimator.
     *
     * @param type type of distribution.
     */
    @ParameterizedTest
    @EnumSource(value = DistributionType.class, mode = EnumSource.Mode.EXCLUDE,
            names = {"POISSON", "BINOMIAL", "GEOMETRIC"})
    void createEstimator_whenContinuousType_returnsItsEstimator(final DistributionType type) {
        assertEquals(type, new ContinuousDistributionDetector().createEstimator(type).getType());
    }

    /**
     * Reset removes the samples, keeping criterion and candidates.
     */
    @Test
    void reset_whenSamplesAdded_removesThemAndKeepsSettings() {
        final var detector = new ContinuousDistributionDetector(SMALL_CAPACITY);
        detector.add(normalSamples());
        detector.setCriterion(SelectionCriterion.AIC);
        detector.setCandidates(Set.of(DistributionType.NORMAL));

        detector.reset();

        assertEquals(0L, detector.getSampleCount());
        assertTrue(detector.isExact());
        assertTrue(detector.detect().isEmpty());
        assertEquals(SelectionCriterion.AIC, detector.getCriterion());
        assertEquals(Set.of(DistributionType.NORMAL), detector.getCandidates());
    }

    /**
     * Without samples nothing can be fitted.
     */
    @Test
    void detect_whenNoSamples_returnsEmpty() {
        final var detector = new ContinuousDistributionDetector();

        assertTrue(detector.fit().isEmpty());
        assertTrue(detector.detect().isEmpty());
    }

    /**
     * With one positive sample only the distribution without parameters can be fitted.
     */
    @Test
    void fit_whenOneSample_fitsOnlyDistributionWithoutParameters() {
        final var detector = new ContinuousDistributionDetector();
        detector.add(1.0);

        assertEquals(List.of(DistributionType.KOLMOGOROV_SMIRNOV), types(detector.fit()));
    }

    /**
     * A distribution needs more samples than parameters.
     */
    @Test
    void fit_whenNotMoreSamplesThanParameters_returnsEmpty() {
        final var detector = new ContinuousDistributionDetector();
        detector.add(new double[]{1.0, 2.0});

        assertTrue(detector.fit(DistributionType.NORMAL).isEmpty());
        assertTrue(detector.fit(DistributionType.EXPONENTIAL).isPresent());
    }

    /**
     * Constant samples are only fitted by distributions that do not become degenerate.
     */
    @Test
    void fit_whenConstantSamples_fitsOnlyNonDegenerateDistributions() {
        final var detector = new ContinuousDistributionDetector();
        final var samples = new double[10];
        Arrays.fill(samples, 2.0);
        detector.add(samples);

        final var fitted = EnumSet.copyOf(types(detector.fit()));

        assertEquals(EnumSet.of(DistributionType.EXPONENTIAL, DistributionType.RAYLEIGH,
                DistributionType.CHI_SQUARED, DistributionType.KOLMOGOROV_SMIRNOV), fitted);
    }

    /**
     * A distribution whose likelihood is not finite is left out.
     */
    @Test
    void fit_whenLikelihoodNotFinite_leavesDistributionOut() {
        final var detector = new ContinuousDistributionDetector();
        detector.add(new double[]{1.0, 2.0, 1e200});

        assertTrue(detector.fit(DistributionType.KOLMOGOROV_SMIRNOV).isEmpty());
        assertTrue(detector.fit(DistributionType.EXPONENTIAL).isPresent());
    }

    /**
     * The Kolmogorov-Smirnov distance compares both sides of every step of the empirical distribution.
     */
    @Test
    void fit_whenUniform_computesKolmogorovSmirnovDistance() {
        final var detector = new ContinuousDistributionDetector();
        detector.add(new double[]{1.0, 0.0, 0.5});

        final var fit = detector.fit(DistributionType.UNIFORM).orElseThrow();

        assertEquals(1.0 / 3.0, fit.getKolmogorovSmirnovDistance(), TOLERANCE);
        assertEquals(0.0, fit.getLogLikelihood(), TOLERANCE);
    }

    /**
     * Fits with equal scores and number of parameters are sorted by the order of their types.
     */
    @Test
    void fit_whenEqualScoresAndParameterCounts_sortsByTypeOrder() {
        final var detector = new ContinuousDistributionDetector();
        detector.add(new double[]{1.0, 1.0, 1.0, 1.0, 2.0});
        detector.setCandidates(Set.of(DistributionType.PARETO, DistributionType.UNIFORM));
        detector.setCriterion(SelectionCriterion.KOLMOGOROV_SMIRNOV);

        final var fits = detector.fit();

        assertEquals(fits.getFirst().getKolmogorovSmirnovDistance(), fits.getLast().getKolmogorovSmirnovDistance());
        assertEquals(List.of(DistributionType.UNIFORM, DistributionType.PARETO), types(fits));
    }

    /**
     * Fits with equal scores are sorted by their number of parameters before the order of their types.
     */
    @Test
    void fit_whenEqualScores_sortsFewerParametersFirst() {
        final var detector = new ContinuousDistributionDetector();
        detector.add(new double[]{0.0, 0.0, 0.0, 0.0, 1.0});
        detector.setCandidates(Set.of(DistributionType.UNIFORM, DistributionType.EXPONENTIAL));
        detector.setCriterion(SelectionCriterion.KOLMOGOROV_SMIRNOV);

        final var fits = detector.fit();

        assertEquals(fits.getFirst().getKolmogorovSmirnovDistance(), fits.getLast().getKolmogorovSmirnovDistance());
        assertEquals(List.of(DistributionType.EXPONENTIAL, DistributionType.UNIFORM), types(fits));
    }

    /**
     * Every continuous distribution is detected from its own samples, with parameters close to the true ones. None of
     * the parameters chosen turns a distribution into a special case of another one with fewer parameters, nor into a
     * distribution of another family with as many parameters (an exponential distribution of rate 0.5 is also a chi
     * squared one with 2 degrees of freedom).
     *
     * @param type type of distribution.
     */
    @ParameterizedTest
    @EnumSource(value = DistributionType.class, mode = EnumSource.Mode.EXCLUDE,
            names = {"POISSON", "BINOMIAL", "GEOMETRIC"})
    void detect_whenSamplesOfDistribution_returnsItWithItsParameters(final DistributionType type) {
        final var source = source(type);
        final var samples = new double[MANY_SAMPLES];
        source.filler().accept(samples);
        final var detector = new ContinuousDistributionDetector();
        detector.add(samples);

        final var fit = detector.detect().orElseThrow();

        assertEquals(type, fit.getType());
        assertEquals(MANY_SAMPLES, fit.getSampleCount());
        final var actual = parameters(fit.getDistribution());
        assertEquals(source.parameters().length, actual.length);
        for (var i = 0; i < actual.length; i++) {
            final var expected = source.parameters()[i];
            assertEquals(expected, actual[i], source.tolerance() * Math.max(Math.abs(expected), 1.0));
        }
    }

    /**
     * Samples of a special case are explained by the distribution with fewer parameters rather than by the general one.
     *
     * @param simple  type of the special case.
     * @param general type of the general distribution.
     */
    @ParameterizedTest
    @CsvSource({"EXPONENTIAL, GAMMA", "EXPONENTIAL, WEIBULL", "RAYLEIGH, WEIBULL", "CHI_SQUARED, GAMMA",
            "NORMAL, STUDENT_T", "CAUCHY, STUDENT_T"})
    void fit_whenSamplesOfSpecialCase_ranksSimplerDistributionFirst(final DistributionType simple,
            final DistributionType general) {
        final var samples = new double[MANY_SAMPLES];
        source(simple).filler().accept(samples);
        final var detector = new ContinuousDistributionDetector();
        detector.add(samples);
        detector.setCandidates(Set.of(simple, general));

        assertEquals(List.of(simple, general), types(detector.fit()));
    }

    /**
     * Distributions are still detected from a million samples added in blocks, once they have been merged to keep
     * memory bounded. The bound of the size of the summary is checked by {@code SampleSummaryTest}.
     *
     * @param type type of distribution.
     */
    @ParameterizedTest
    @EnumSource(value = DistributionType.class,
            names = {"NORMAL", "EXPONENTIAL", "CAUCHY", "UNIFORM", "WEIBULL"})
    void detect_whenMillionSamplesInBlocks_returnsTheirDistribution(final DistributionType type) {
        final var filler = source(type).filler();
        final var detector = new ContinuousDistributionDetector();
        final var block = new double[LARGE_BLOCK_SIZE];
        for (var i = 0; i < LARGE_BLOCKS; i++) {
            filler.accept(block);
            detector.add(block);
        }

        final var fit = detector.detect().orElseThrow();

        assertFalse(detector.isExact());
        assertEquals((long) LARGE_BLOCKS * LARGE_BLOCK_SIZE, fit.getSampleCount());
        assertEquals(type, fit.getType());
    }

    /**
     * Draws seeded normal samples.
     *
     * @return the samples.
     */
    private static double[] normalSamples() {
        final var randomizer = new GaussianRandomizer(new Random(SEED), MEAN, STANDARD_DEVIATION);
        final var samples = new double[SAMPLES];
        randomizer.fill(samples);
        return samples;
    }

    /**
     * Creates a seeded source of samples of a distribution, along with its parameters.
     *
     * @param type type of a continuous distribution.
     * @return the source.
     */
    private static Source source(final DistributionType type) {
        final var random = new Random(SEED);
        return switch (type) {
            case UNIFORM -> source(values -> new UniformRandomizer(random).fill(values, 2.0, 7.0), 2.0, 7.0);
            case NORMAL -> source(new GaussianRandomizer(random, MEAN, STANDARD_DEVIATION)::fill, MEAN, STANDARD_DEVIATION);
            case EXPONENTIAL -> source(new ExponentialRandomizer(random, 1.5)::fill, 1.5);
            case CAUCHY -> source(new CauchyRandomizer(random, 1.0, 2.0)::fill, 1.0, 2.0);
            case LOGISTIC -> source(new LogisticRandomizer(random, 5.0, 2.0)::fill, 5.0, 2.0);
            case LOGNORMAL -> source(new LognormalRandomizer(random, 1.0, 0.5)::fill, 1.0, 0.5);
            case RAYLEIGH -> source(new RayleighRandomizer(random, 2.0)::fill, 2.0);
            case WEIBULL -> source(new WeibullRandomizer(random, 2.0, 1.5)::fill, 2.0, 1.5);
            case LAPLACE -> source(new LaplaceRandomizer(random, 3.0, 2.0)::fill, 3.0, 2.0);
            case TRIANGULAR -> source(new TriangularRandomizer(random, 2.0, 10.0, 4.0)::fill, 2.0, 10.0, 4.0);
            case PARETO -> source(new ParetoRandomizer(random, 2.0, 3.0)::fill, 2.0, 3.0);
            case GUMBEL -> source(new GumbelRandomizer(random, 3.0, 2.0)::fill, 3.0, 2.0);
            case GAMMA -> source(new GammaRandomizer(random, 3.0, 1.5)::fill, 3.0, 1.5);
            case CHI_SQUARED -> source(new ChiSqRandomizer(random, 5.0)::fill, 5.0);
            case BETA -> source(new BetaRandomizer(random, 2.0, 5.0)::fill, 2.0, 5.0);
            case STUDENT_T -> new Source(new StudentTRandomizer(random, 5.0, 1.0, 2.0)::fill,
                    DEGREES_OF_FREEDOM_TOLERANCE, new double[]{5.0, 1.0, 2.0});
            case F -> new Source(new FRandomizer(random, 10.0, 20.0)::fill, DEGREES_OF_FREEDOM_TOLERANCE,
                    new double[]{10.0, 20.0});
            case KOLMOGOROV_SMIRNOV -> source(new KSRandomizer(random)::fill);
            case POISSON, BINOMIAL, GEOMETRIC -> throw new IllegalArgumentException(type + " is not continuous");
        };
    }

    /**
     * Creates a source of samples with the usual tolerance.
     *
     * @param filler     fills an array with samples.
     * @param parameters parameters of their distribution, in the order of its constructor.
     * @return the source.
     */
    private static Source source(final Consumer<double[]> filler, final double... parameters) {
        return new Source(filler, PARAMETER_TOLERANCE, parameters);
    }

    /**
     * Gets the parameters of a distribution.
     *
     * @param distribution continuous distribution.
     * @return its parameters, in the order of its constructor.
     */
    private static double[] parameters(final ContinuousDistribution distribution) {
        return switch (distribution) {
            case UniformDist d -> new double[]{d.getA(), d.getB()};
            case NormalDist d -> new double[]{d.getMean(), d.getStandardDeviation()};
            case ExponentialDist d -> new double[]{d.getBeta()};
            case CauchyDist d -> new double[]{d.getMu(), d.getSig()};
            case LogisticDist d -> new double[]{d.getMu(), d.getSig()};
            case LognormalDist d -> new double[]{d.getMu(), d.getSig()};
            case RayleighDist d -> new double[]{d.getSig()};
            case WeibullDist d -> new double[]{d.getLambda(), d.getK()};
            case LaplaceDist d -> new double[]{d.getMu(), d.getB()};
            case TriangularDist d -> new double[]{d.getA(), d.getB(), d.getC()};
            case ParetoDist d -> new double[]{d.getXm(), d.getAlpha()};
            case GumbelDist d -> new double[]{d.getMu(), d.getBeta()};
            case GammaDist d -> new double[]{d.getAlpha(), d.getBeta()};
            case ChiSqDist d -> new double[]{d.getNu()};
            case BetaDist d -> new double[]{d.getAlpha(), d.getBeta()};
            case StudentTDist d -> new double[]{d.getNu(), d.getMu(), d.getSig()};
            case FDist d -> new double[]{d.getNu1(), d.getNu2()};
            case KSDist d -> new double[0];
            default -> throw new IllegalArgumentException("unknown distribution");
        };
    }

    /**
     * Gets the types of some fits.
     *
     * @param fits fits.
     * @return types, in the same order.
     */
    private static List<DistributionType> types(final List<DistributionFit<ContinuousDistribution>> fits) {
        return fits.stream().map(DistributionFit::getType).toList();
    }

    /**
     * Asserts that two lists of fits are identical.
     *
     * @param expected expected fits.
     * @param actual   actual fits.
     */
    private static void assertSameFits(final List<DistributionFit<ContinuousDistribution>> expected,
            final List<DistributionFit<ContinuousDistribution>> actual) {
        assertEquals(types(expected), types(actual));
        for (var i = 0; i < expected.size(); i++) {
            final var first = expected.get(i);
            final var second = actual.get(i);
            assertEquals(first.getSampleCount(), second.getSampleCount());
            assertEquals(first.getLogLikelihood(), second.getLogLikelihood());
            assertEquals(first.getKolmogorovSmirnovDistance(), second.getKolmogorovSmirnovDistance());
        }
    }

    /**
     * Source of the samples of an end-to-end detection.
     *
     * @param filler     fills an array with samples.
     * @param tolerance  relative tolerance of the estimates.
     * @param parameters parameters of the distribution of the generator.
     */
    private record Source(Consumer<double[]> filler, double tolerance, double[] parameters) {
    }


    /**
     * Samples far from zero with a small relative spread give huge shapes of the gamma and chi squared
     * distributions, whose Kolmogorov-Smirnov distances are still correct.
     */
    @Test
    void fit_whenHugeShapes_computesKolmogorovSmirnovDistance() {
        final var center = 1e16;
        final var randomizer = new GaussianRandomizer(new Random(SEED), center, Math.sqrt(2.0 * center));
        final var samples = new double[SAMPLES];
        randomizer.fill(samples);
        final var detector = new ContinuousDistributionDetector();
        detector.add(samples);

        final var normal = detector.fit(DistributionType.NORMAL).orElseThrow().getKolmogorovSmirnovDistance();
        final var gamma = detector.fit(DistributionType.GAMMA).orElseThrow().getKolmogorovSmirnovDistance();
        final var chiSquared = detector.fit(DistributionType.CHI_SQUARED).orElseThrow()
                .getKolmogorovSmirnovDistance();

        assertEquals(normal, gamma, 1e-4);
        assertEquals(normal, chiSquared, 0.02);
    }

    /**
     * With the smallest capacity and many samples, which are heavily merged, samples of a special case are still
     * explained by the distribution with fewer parameters.
     *
     * @param simple  type of the special case.
     * @param general type of the general distribution.
     */
    @ParameterizedTest
    @CsvSource({"EXPONENTIAL, GAMMA", "EXPONENTIAL, WEIBULL", "RAYLEIGH, WEIBULL", "CHI_SQUARED, GAMMA",
            "NORMAL, STUDENT_T", "CAUCHY, STUDENT_T"})
    void fit_whenSmallestCapacityAndManySamples_ranksSimplerDistributionFirst(final DistributionType simple,
            final DistributionType general) {
        final var filler = source(simple).filler();
        final var detector = new ContinuousDistributionDetector(SMALL_CAPACITY);
        final var block = new double[LARGE_BLOCK_SIZE];
        for (var i = 0; i < LARGE_BLOCKS; i++) {
            filler.accept(block);
            detector.add(block);
        }
        detector.setCandidates(Set.of(simple, general));

        assertFalse(detector.isExact());
        assertEquals(List.of(simple, general), types(detector.fit()));
    }
}
