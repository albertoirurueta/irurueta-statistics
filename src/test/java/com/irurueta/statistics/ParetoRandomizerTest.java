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
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests {@link ParetoRandomizer}.
 */
class ParetoRandomizerTest {

    /**
     * Seed used by the random instances.
     */
    private static final long SEED = 1L;

    /**
     * Non default scale parameter.
     */
    private static final double XM = 2.0;

    /**
     * Non default shape parameter.
     */
    private static final double ALPHA = 3.0;

    /**
     * Shape parameter so small that values overflow.
     */
    private static final double TINY_ALPHA = 1e-10;

    /**
     * Number of values drawn by the tests.
     */
    private static final int LENGTH = 1000;

    /**
     * Seed used to compare requests receiving a distribution.
     */
    private static final long DISTRIBUTION_SEED = 42L;

    /**
     * Probability of the median.
     */
    private static final double MEDIAN = 0.5;

    /**
     * Without arguments, default parameters are used.
     */
    @Test
    void constructor_whenNoArguments_usesDefaultParameters() {
        final var randomizer = new ParetoRandomizer();

        assertEquals(ParetoRandomizer.DEFAULT_XM, randomizer.getXm());
        assertEquals(ParetoRandomizer.DEFAULT_ALPHA, randomizer.getAlpha());
        assertTrue(randomizer.nextDouble() >= ParetoRandomizer.DEFAULT_XM);
    }

    /**
     * Provided parameters are kept.
     */
    @Test
    void constructor_whenParametersProvided_usesThem() {
        final var randomizer = new ParetoRandomizer(XM, ALPHA);

        assertEquals(XM, randomizer.getXm());
        assertEquals(ALPHA, randomizer.getAlpha());
    }

    /**
     * A provided random is used with default parameters.
     */
    @Test
    void constructor_whenRandomProvided_usesItAndDefaultParameters() {
        final var random = new Random(SEED);
        final var randomizer = new ParetoRandomizer(random);

        assertEquals(random, randomizer.getInternalRandom());
        assertEquals(ParetoRandomizer.DEFAULT_XM, randomizer.getXm());
        assertEquals(ParetoRandomizer.DEFAULT_ALPHA, randomizer.getAlpha());
    }

    /**
     * A provided random and parameters are used.
     */
    @Test
    void constructor_whenRandomAndParametersProvided_usesThem() {
        final var random = new Random(SEED);
        final var randomizer = new ParetoRandomizer(random, XM, ALPHA);

        assertEquals(random, randomizer.getInternalRandom());
        assertEquals(XM, randomizer.getXm());
        assertEquals(ALPHA, randomizer.getAlpha());
    }

    /**
     * A null random is rejected.
     */
    @Test
    void constructor_whenRandomIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new ParetoRandomizer((Random) null));
        assertThrows(NullPointerException.class, () -> new ParetoRandomizer(null, XM, ALPHA));
    }

    /**
     * Invalid scale parameters are rejected.
     *
     * @param xm invalid scale parameter.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenXmIsInvalid_throwsIllegalArgumentException(final double xm) {
        assertThrows(IllegalArgumentException.class, () -> new ParetoRandomizer(xm, ALPHA));
        assertThrows(IllegalArgumentException.class, () -> new ParetoRandomizer(new Random(SEED), xm, ALPHA));
    }

    /**
     * Invalid shape parameters are rejected.
     *
     * @param alpha invalid shape parameter.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenAlphaIsInvalid_throwsIllegalArgumentException(final double alpha) {
        assertThrows(IllegalArgumentException.class, () -> new ParetoRandomizer(XM, alpha));
        assertThrows(IllegalArgumentException.class, () -> new ParetoRandomizer(new Random(SEED), XM, alpha));
    }

    /**
     * A valid scale parameter is set.
     */
    @Test
    void setXm_whenValid_setsValue() {
        final var randomizer = new ParetoRandomizer(new Random(SEED));

        randomizer.setXm(XM);

        assertEquals(XM, randomizer.getXm());
    }

    /**
     * An invalid scale parameter is rejected and the previous one is kept.
     */
    @Test
    void setXm_whenInvalid_throwsIllegalArgumentException() {
        final var randomizer = new ParetoRandomizer(new Random(SEED));

        assertThrows(IllegalArgumentException.class, () -> randomizer.setXm(0.0));
        assertEquals(ParetoRandomizer.DEFAULT_XM, randomizer.getXm());
    }

    /**
     * A valid shape parameter is set.
     */
    @Test
    void setAlpha_whenValid_setsValue() {
        final var randomizer = new ParetoRandomizer(new Random(SEED));

        randomizer.setAlpha(ALPHA);

        assertEquals(ALPHA, randomizer.getAlpha());
    }

    /**
     * An invalid shape parameter is rejected and the previous one is kept.
     */
    @Test
    void setAlpha_whenInvalid_throwsIllegalArgumentException() {
        final var randomizer = new ParetoRandomizer(new Random(SEED));

        assertThrows(IllegalArgumentException.class, () -> randomizer.setAlpha(0.0));
        assertEquals(ParetoRandomizer.DEFAULT_ALPHA, randomizer.getAlpha());
    }

    /**
     * The type is the Pareto one.
     */
    @Test
    void getType_whenCalled_returnsParetoType() {
        assertEquals(RandomizerType.PARETO_RANDOMIZER, new ParetoRandomizer().getType());
    }

    /**
     * The same seed gives the same sequence.
     */
    @Test
    void nextDouble_whenSameSeed_returnsSameSequence() {
        final var first = new ParetoRandomizer(new Random(SEED));
        final var second = new ParetoRandomizer(new Random(SEED));

        for (var i = 0; i < LENGTH; i++) {
            assertEquals(first.nextDouble(), second.nextDouble());
        }
    }

    /**
     * Every value is at least the scale parameter.
     */
    @Test
    void nextDouble_whenCalled_returnsValuesInsideSupport() {
        final var randomizer = new ParetoRandomizer(new Random(SEED), XM, ALPHA);

        for (var i = 0; i < LENGTH; i++) {
            final var value = randomizer.nextDouble();
            assertTrue(value >= XM && Double.isFinite(value));
        }
    }

    /**
     * Values too large for a double are infinite.
     */
    @Test
    void nextDouble_whenValueOverflows_returnsPositiveInfinity() {
        final var randomizer = new ParetoRandomizer(new Random(SEED), XM, TINY_ALPHA);

        assertEquals(Double.POSITIVE_INFINITY, randomizer.nextDouble());
    }

    /**
     * Values follow the distribution with default parameters.
     *
     * @throws MaxIterationsExceededException if the cumulative distribution function cannot be computed.
     */
    @Test
    void nextDouble_whenDefaultParameters_followsDistribution() throws MaxIterationsExceededException {
        RandomizerTestHelper.assertFollows(new ParetoRandomizer(new Random(SEED)),
                new ParetoDist(ParetoRandomizer.DEFAULT_XM, ParetoRandomizer.DEFAULT_ALPHA));
    }

    /**
     * Values follow the distribution with non default parameters.
     *
     * @throws MaxIterationsExceededException if the cumulative distribution function cannot be computed.
     */
    @Test
    void nextDouble_whenCustomParameters_followsDistribution() throws MaxIterationsExceededException {
        RandomizerTestHelper.assertFollows(new ParetoRandomizer(new Random(SEED), XM, ALPHA),
                new ParetoDist(XM, ALPHA));
    }

    /**
     * The parameters of the provided distribution are used.
     */
    @Test
    void constructor_whenDistributionProvided_usesItsParameters() {
        final var randomizer = new ParetoRandomizer(new ParetoDist(XM, ALPHA));

        assertDistributionParameters(randomizer.getDistribution());
    }

    /**
     * The provided random and the parameters of the distribution are used.
     */
    @Test
    void constructor_whenRandomAndDistributionProvided_usesBoth() {
        final var random = new Random(DISTRIBUTION_SEED);

        final var randomizer = new ParetoRandomizer(random, new ParetoDist(XM, ALPHA));

        assertSame(random, randomizer.getInternalRandom());
        assertDistributionParameters(randomizer.getDistribution());
    }

    /**
     * Changing the distribution after the constructor does not change the randomizer.
     */
    @Test
    void constructor_whenDistributionModifiedAfterwards_keepsParameters() {
        final var distribution = new ParetoDist(XM, ALPHA);
        final var randomizer = new ParetoRandomizer(distribution);

        distribution.setXm(ParetoRandomizer.DEFAULT_XM);
        distribution.setAlpha(ParetoRandomizer.DEFAULT_ALPHA);

        assertDistributionParameters(randomizer.getDistribution());
    }

    /**
     * Changing the randomizer after the constructor does not change the distribution.
     */
    @Test
    void constructor_whenRandomizerModifiedAfterwards_keepsDistribution() {
        final var distribution = new ParetoDist(XM, ALPHA);
        final var randomizer = new ParetoRandomizer(distribution);

        randomizer.setXm(ParetoRandomizer.DEFAULT_XM);
        randomizer.setAlpha(ParetoRandomizer.DEFAULT_ALPHA);

        assertDistributionParameters(distribution);
    }

    /**
     * Every parameter is replaced by those of the distribution, and returned by the getter.
     */
    @Test
    void setDistribution_whenValid_setsEveryParameter() {
        final var randomizer = new ParetoRandomizer();

        randomizer.setDistribution(new ParetoDist(XM, ALPHA));

        assertDistributionParameters(randomizer.getDistribution());
    }

    /**
     * Changing the distribution after the setter does not change the randomizer.
     */
    @Test
    void setDistribution_whenDistributionModifiedAfterwards_keepsParameters() {
        final var distribution = new ParetoDist(XM, ALPHA);
        final var randomizer = new ParetoRandomizer();
        randomizer.setDistribution(distribution);

        distribution.setXm(ParetoRandomizer.DEFAULT_XM);
        distribution.setAlpha(ParetoRandomizer.DEFAULT_ALPHA);

        assertDistributionParameters(randomizer.getDistribution());
    }

    /**
     * Changing the randomizer after the setter does not change the distribution.
     */
    @Test
    void setDistribution_whenRandomizerModifiedAfterwards_keepsDistribution() {
        final var distribution = new ParetoDist(XM, ALPHA);
        final var randomizer = new ParetoRandomizer();
        randomizer.setDistribution(distribution);

        randomizer.setXm(ParetoRandomizer.DEFAULT_XM);
        randomizer.setAlpha(ParetoRandomizer.DEFAULT_ALPHA);

        assertDistributionParameters(distribution);
    }

    /**
     * A null distribution is rejected by the setter and the previous parameters are kept.
     */
    @Test
    void setDistribution_whenNull_throwsNullPointerExceptionAndKeepsParameters() {
        final var randomizer = new ParetoRandomizer(new ParetoDist(XM, ALPHA));

        assertThrows(NullPointerException.class, () -> randomizer.setDistribution(null));
        assertDistributionParameters(randomizer.getDistribution());
    }

    /**
     * Each call returns a new instance.
     */
    @Test
    void getDistribution_whenCalledTwice_returnsNewInstances() {
        final var randomizer = new ParetoRandomizer(new ParetoDist(XM, ALPHA));

        assertNotSame(randomizer.getDistribution(), randomizer.getDistribution());
    }

    /**
     * Changing the returned distribution does not change the randomizer.
     */
    @Test
    void getDistribution_whenResultModified_keepsParameters() {
        final var randomizer = new ParetoRandomizer(new ParetoDist(XM, ALPHA));
        final var distribution = randomizer.getDistribution();

        distribution.setXm(ParetoRandomizer.DEFAULT_XM);
        distribution.setAlpha(ParetoRandomizer.DEFAULT_ALPHA);

        assertDistributionParameters(randomizer.getDistribution());
    }

    /**
     * Changing the randomizer does not change a previously returned distribution.
     */
    @Test
    void getDistribution_whenRandomizerModifiedAfterwards_keepsResult() {
        final var randomizer = new ParetoRandomizer(new ParetoDist(XM, ALPHA));
        final var distribution = randomizer.getDistribution();

        randomizer.setXm(ParetoRandomizer.DEFAULT_XM);
        randomizer.setAlpha(ParetoRandomizer.DEFAULT_ALPHA);

        assertDistributionParameters(distribution);
    }

    /**
     * Requests with a distribution give the values of a randomizer configured with it.
     */
    @Test
    void nextDouble_whenDistributionProvided_matchesConfiguredRandomizer() {
        final var distribution = new ParetoDist(XM, ALPHA);
        final var randomizer = new ParetoRandomizer(new Random(DISTRIBUTION_SEED));
        final var configured = new ParetoRandomizer(new Random(DISTRIBUTION_SEED), XM, ALPHA);

        RandomizerTestHelper.assertSameValues(randomizer, distribution, configured, distribution.invcdf(MEDIAN));
    }

    /**
     * A single request with a distribution does not change the stored parameters.
     */
    @Test
    void nextDouble_whenDistributionProvided_keepsStoredParameters() {
        final var randomizer = new ParetoRandomizer();

        randomizer.nextDouble(new ParetoDist(XM, ALPHA));

        assertEquals(ParetoRandomizer.DEFAULT_XM, randomizer.getXm());
        assertEquals(ParetoRandomizer.DEFAULT_ALPHA, randomizer.getAlpha());
    }

    /**
     * Filling an array with a distribution does not change the stored parameters.
     */
    @Test
    void fill_whenDistributionProvided_keepsStoredParameters() {
        final var randomizer = new ParetoRandomizer();

        randomizer.fill(new double[LENGTH], new ParetoDist(XM, ALPHA));

        assertEquals(ParetoRandomizer.DEFAULT_XM, randomizer.getXm());
        assertEquals(ParetoRandomizer.DEFAULT_ALPHA, randomizer.getAlpha());
    }

    /**
     * A null distribution is rejected by both constructors.
     */
    @Test
    void constructor_whenDistributionIsNull_throwsNullPointerException() {
        final var random = new Random(DISTRIBUTION_SEED);

        assertThrows(NullPointerException.class, () -> new ParetoRandomizer((ParetoDist) null));
        assertThrows(NullPointerException.class, () -> new ParetoRandomizer(random, (ParetoDist) null));
    }

    /**
     * A null random is rejected even if the distribution is valid.
     */
    @Test
    void constructor_whenRandomIsNullAndDistributionValid_throwsNullPointerException() {
        final var distribution = new ParetoDist(XM, ALPHA);

        assertThrows(NullPointerException.class, () -> new ParetoRandomizer(null, distribution));
    }

    /**
     * Every request rejects a null distribution.
     */
    @Test
    void nextDouble_whenDistributionIsNull_throwsNullPointerException() {
        RandomizerTestHelper.assertRejectsNullDistribution(new ParetoRandomizer());
    }

    /**
     * Array requests with a distribution reject invalid lengths.
     */
    @Test
    void nextDoubles_whenLengthIsInvalid_throwsIllegalArgumentException() {
        RandomizerTestHelper.assertRejectsInvalidLength(new ParetoRandomizer(), new ParetoDist(XM, ALPHA));
    }

    /**
     * Asserts that a distribution holds the parameters used by the tests.
     *
     * @param distribution distribution to be checked.
     */
    private static void assertDistributionParameters(final ParetoDist distribution) {
        assertEquals(XM, distribution.getXm());
        assertEquals(ALPHA, distribution.getAlpha());
    }
}
