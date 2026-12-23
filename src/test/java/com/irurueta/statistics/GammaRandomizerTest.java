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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests {@link GammaRandomizer}.
 */
class GammaRandomizerTest {

    /**
     * Seed making generated sequences reproducible.
     */
    private static final long SEED = 1234L;

    /**
     * Number of values drawn when checking sequences and supports.
     */
    private static final int LENGTH = 1000;

    /**
     * Shape parameter used by tests.
     */
    private static final double ALPHA = 0.3;

    /**
     * Rate parameter used by tests.
     */
    private static final double BETA = 2.0;

    /**
     * Shape parameter of the distribution used by tests.
     */
    private static final double DISTRIBUTION_ALPHA = 3.0;

    /**
     * Rate parameter of the distribution used by tests.
     */
    private static final double DISTRIBUTION_BETA = 1.5;

    /**
     * Shape parameter used to modify objects.
     */
    private static final double OTHER_ALPHA = 5.0;

    /**
     * Rate parameter used to modify objects.
     */
    private static final double OTHER_BETA = 0.5;

    /**
     * Seed of the randomizers compared when requests receive a distribution.
     */
    private static final long REQUEST_SEED = 42L;

    /**
     * Probability of the median.
     */
    private static final double MEDIAN = 0.5;

    /**
     * The default constructor uses the default parameters.
     */
    @Test
    void constructor_whenNoArguments_setsDefaultParameters() {
        final var randomizer = new GammaRandomizer();

        assertEquals(GammaRandomizer.DEFAULT_ALPHA, randomizer.getAlpha());
        assertEquals(GammaRandomizer.DEFAULT_BETA, randomizer.getBeta());
    }

    /**
     * The constructor with parameters keeps them.
     */
    @Test
    void constructor_whenParameters_setsParameters() {
        final var randomizer = new GammaRandomizer(ALPHA, BETA);

        assertEquals(ALPHA, randomizer.getAlpha());
        assertEquals(BETA, randomizer.getBeta());
    }

    /**
     * The constructor with a random uses the default parameters.
     */
    @Test
    void constructor_whenRandom_setsDefaultParameters() {
        final var randomizer = new GammaRandomizer(new Random(SEED));

        assertEquals(GammaRandomizer.DEFAULT_ALPHA, randomizer.getAlpha());
        assertEquals(GammaRandomizer.DEFAULT_BETA, randomizer.getBeta());
    }

    /**
     * The constructor with a random and parameters keeps the parameters.
     */
    @Test
    void constructor_whenRandomAndParameters_setsParameters() {
        final var randomizer = new GammaRandomizer(new Random(SEED), ALPHA, BETA);

        assertEquals(ALPHA, randomizer.getAlpha());
        assertEquals(BETA, randomizer.getBeta());
    }

    /**
     * A null random is rejected.
     */
    @Test
    void constructor_whenRandomIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new GammaRandomizer((Random) null));
        assertThrows(NullPointerException.class, () -> new GammaRandomizer(null, ALPHA, BETA));
    }

    /**
     * Invalid parameters are rejected by the constructors.
     *
     * @param invalid invalid parameter value.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenParameterIsInvalid_throwsIllegalArgumentException(final double invalid) {
        assertThrows(IllegalArgumentException.class, () -> new GammaRandomizer(invalid, BETA));
        assertThrows(IllegalArgumentException.class, () -> new GammaRandomizer(ALPHA, invalid));
    }

    /**
     * A valid shape parameter is stored.
     */
    @Test
    void setAlpha_whenValid_setsValue() {
        final var randomizer = new GammaRandomizer();

        randomizer.setAlpha(ALPHA);

        assertEquals(ALPHA, randomizer.getAlpha());
    }

    /**
     * An invalid shape parameter is rejected and the previous one is kept.
     *
     * @param invalid invalid parameter value.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void setAlpha_whenInvalid_throwsIllegalArgumentException(final double invalid) {
        final var randomizer = new GammaRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.setAlpha(invalid));
        assertEquals(GammaRandomizer.DEFAULT_ALPHA, randomizer.getAlpha());
    }

    /**
     * A valid rate parameter is stored.
     */
    @Test
    void setBeta_whenValid_setsValue() {
        final var randomizer = new GammaRandomizer();

        randomizer.setBeta(BETA);

        assertEquals(BETA, randomizer.getBeta());
    }

    /**
     * An invalid rate parameter is rejected and the previous one is kept.
     *
     * @param invalid invalid parameter value.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void setBeta_whenInvalid_throwsIllegalArgumentException(final double invalid) {
        final var randomizer = new GammaRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.setBeta(invalid));
        assertEquals(GammaRandomizer.DEFAULT_BETA, randomizer.getBeta());
    }

    /**
     * The type is the expected one.
     */
    @Test
    void getType_whenCalled_returnsGammaType() {
        assertEquals(RandomizerType.GAMMA_RANDOMIZER, new GammaRandomizer().getType());
    }

    /**
     * Two randomizers with the same seed generate the same sequence.
     */
    @Test
    void nextDouble_whenSameSeed_returnsSameSequence() {
        final var randomizer1 = new GammaRandomizer(new Random(SEED), ALPHA, BETA);
        final var randomizer2 = new GammaRandomizer(new Random(SEED), ALPHA, BETA);

        assertArrayEquals(randomizer1.nextDoubles(LENGTH), randomizer2.nextDoubles(LENGTH));
    }

    /**
     * Values are inside the support and never NaN, even for extreme parameters.
     *
     * @param alpha shape parameter.
     * @param beta rate parameter.
     */
    @ParameterizedTest
    @CsvSource({"1, 1", "0.3, 2", "4.9E-324, 1", "1.7976931348623157E308, 4.9E-324", "1, 1.7976931348623157E308"})
    void nextDouble_whenAnyParameters_returnsValuesInSupport(final double alpha, final double beta) {
        final var randomizer = new GammaRandomizer(new Random(SEED), alpha, beta);

        for (final var value : randomizer.nextDoubles(LENGTH)) {
            assertTrue(value >= 0.0);
        }
    }

    /**
     * Values follow the distribution with the provided parameters.
     *
     * @param alpha shape parameter.
     * @param beta rate parameter.
     * @throws MaxIterationsExceededException if the cumulative distribution function cannot be computed.
     */
    @ParameterizedTest
    @CsvSource({"1, 1", "0.3, 2", "20, 0.5"})
    void nextDouble_whenSeeded_followsDistribution(final double alpha, final double beta)
            throws MaxIterationsExceededException {
        final var randomizer = new GammaRandomizer(new Random(SEED), alpha, beta);

        RandomizerTestHelper.assertFollows(randomizer, new GammaDist(alpha, beta));
    }

    /**
     * The constructor with a distribution copies its parameters.
     */
    @Test
    void constructor_whenDistribution_setsParameters() {
        final var randomizer = new GammaRandomizer(new GammaDist(DISTRIBUTION_ALPHA, DISTRIBUTION_BETA));

        assertEquals(DISTRIBUTION_ALPHA, randomizer.getAlpha());
        assertEquals(DISTRIBUTION_BETA, randomizer.getBeta());
    }

    /**
     * The constructor with a random and a distribution copies the parameters and keeps the random.
     */
    @Test
    void constructor_whenRandomAndDistribution_setsParametersAndRandom() {
        final var random = new Random(SEED);

        final var randomizer = new GammaRandomizer(random, new GammaDist(DISTRIBUTION_ALPHA, DISTRIBUTION_BETA));

        assertSame(random, randomizer.getInternalRandom());
        assertEquals(DISTRIBUTION_ALPHA, randomizer.getAlpha());
        assertEquals(DISTRIBUTION_BETA, randomizer.getBeta());
    }

    /**
     * A null distribution is rejected by the constructors.
     */
    @Test
    void constructor_whenDistributionIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new GammaRandomizer((GammaDist) null));
        assertThrows(NullPointerException.class, () -> new GammaRandomizer(new Random(SEED), (GammaDist) null));
    }

    /**
     * A null random is rejected when a valid distribution is provided.
     */
    @Test
    void constructor_whenRandomIsNullAndDistributionIsValid_throwsNullPointerException() {
        final var distribution = new GammaDist(DISTRIBUTION_ALPHA, DISTRIBUTION_BETA);

        assertThrows(NullPointerException.class, () -> new GammaRandomizer(null, distribution));
    }

    /**
     * The distribution and the randomizer are independent after the constructor.
     */
    @Test
    void constructor_whenDistributionOrRandomizerChange_doNotAffectEachOther() {
        final var distribution1 = new GammaDist(DISTRIBUTION_ALPHA, DISTRIBUTION_BETA);
        final var distribution2 = new GammaDist(DISTRIBUTION_ALPHA, DISTRIBUTION_BETA);
        final var randomizer1 = new GammaRandomizer(distribution1);
        final var randomizer2 = new GammaRandomizer(distribution2);

        distribution1.setAlpha(OTHER_ALPHA);
        distribution1.setBeta(OTHER_BETA);
        randomizer2.setAlpha(OTHER_ALPHA);
        randomizer2.setBeta(OTHER_BETA);

        assertEquals(DISTRIBUTION_ALPHA, randomizer1.getAlpha());
        assertEquals(DISTRIBUTION_BETA, randomizer1.getBeta());
        assertEquals(DISTRIBUTION_ALPHA, distribution2.getAlpha());
        assertEquals(DISTRIBUTION_BETA, distribution2.getBeta());
    }

    /**
     * Setting a distribution replaces every parameter.
     */
    @Test
    void setDistribution_whenValid_setsParameters() {
        final var randomizer = new GammaRandomizer();

        randomizer.setDistribution(new GammaDist(DISTRIBUTION_ALPHA, DISTRIBUTION_BETA));

        assertEquals(DISTRIBUTION_ALPHA, randomizer.getAlpha());
        assertEquals(DISTRIBUTION_BETA, randomizer.getBeta());
    }

    /**
     * The distribution and the randomizer are independent after the setter.
     */
    @Test
    void setDistribution_whenDistributionOrRandomizerChange_doNotAffectEachOther() {
        final var distribution1 = new GammaDist(DISTRIBUTION_ALPHA, DISTRIBUTION_BETA);
        final var distribution2 = new GammaDist(DISTRIBUTION_ALPHA, DISTRIBUTION_BETA);
        final var randomizer1 = new GammaRandomizer();
        final var randomizer2 = new GammaRandomizer();
        randomizer1.setDistribution(distribution1);
        randomizer2.setDistribution(distribution2);

        distribution1.setAlpha(OTHER_ALPHA);
        distribution1.setBeta(OTHER_BETA);
        randomizer2.setAlpha(OTHER_ALPHA);
        randomizer2.setBeta(OTHER_BETA);

        assertEquals(DISTRIBUTION_ALPHA, randomizer1.getAlpha());
        assertEquals(DISTRIBUTION_BETA, randomizer1.getBeta());
        assertEquals(DISTRIBUTION_ALPHA, distribution2.getAlpha());
        assertEquals(DISTRIBUTION_BETA, distribution2.getBeta());
    }

    /**
     * A null distribution is rejected by the setter and the previous parameters are kept.
     */
    @Test
    void setDistribution_whenNull_throwsNullPointerException() {
        final var randomizer = new GammaRandomizer(new GammaDist(DISTRIBUTION_ALPHA, DISTRIBUTION_BETA));

        assertThrows(NullPointerException.class, () -> randomizer.setDistribution(null));
        assertEquals(DISTRIBUTION_ALPHA, randomizer.getAlpha());
        assertEquals(DISTRIBUTION_BETA, randomizer.getBeta());
    }

    /**
     * The returned distribution holds the parameters of the randomizer.
     */
    @Test
    void getDistribution_whenCalled_returnsParameters() {
        final var randomizer = new GammaRandomizer(DISTRIBUTION_ALPHA, DISTRIBUTION_BETA);

        final var distribution = randomizer.getDistribution();

        assertEquals(DISTRIBUTION_ALPHA, distribution.getAlpha());
        assertEquals(DISTRIBUTION_BETA, distribution.getBeta());
    }

    /**
     * A new distribution is returned on each call.
     */
    @Test
    void getDistribution_whenCalledTwice_returnsDifferentInstances() {
        final var randomizer = new GammaRandomizer();

        assertNotSame(randomizer.getDistribution(), randomizer.getDistribution());
    }

    /**
     * The returned distribution and the randomizer are independent.
     */
    @Test
    void getDistribution_whenResultOrRandomizerChange_doNotAffectEachOther() {
        final var randomizer1 = new GammaRandomizer(new GammaDist(DISTRIBUTION_ALPHA, DISTRIBUTION_BETA));
        final var randomizer2 = new GammaRandomizer(new GammaDist(DISTRIBUTION_ALPHA, DISTRIBUTION_BETA));
        final var distribution1 = randomizer1.getDistribution();
        final var distribution2 = randomizer2.getDistribution();

        distribution1.setAlpha(OTHER_ALPHA);
        distribution1.setBeta(OTHER_BETA);
        randomizer2.setAlpha(OTHER_ALPHA);
        randomizer2.setBeta(OTHER_BETA);

        assertEquals(DISTRIBUTION_ALPHA, randomizer1.getAlpha());
        assertEquals(DISTRIBUTION_BETA, randomizer1.getBeta());
        assertEquals(DISTRIBUTION_ALPHA, distribution2.getAlpha());
        assertEquals(DISTRIBUTION_BETA, distribution2.getBeta());
    }

    /**
     * Requests receiving a distribution generate the values of a randomizer configured with it.
     *
     * @throws MaxIterationsExceededException if the median cannot be computed.
     */
    @Test
    void nextDouble_whenDistributionProvided_returnsValuesOfConfiguredRandomizer()
            throws MaxIterationsExceededException {
        final var distribution = new GammaDist(DISTRIBUTION_ALPHA, DISTRIBUTION_BETA);
        final var randomizer = new GammaRandomizer(new Random(REQUEST_SEED));
        final var configured = new GammaRandomizer(new Random(REQUEST_SEED), DISTRIBUTION_ALPHA, DISTRIBUTION_BETA);

        RandomizerTestHelper.assertSameValues(randomizer, distribution, configured, distribution.invcdf(MEDIAN));
    }

    /**
     * Requesting a value with a distribution keeps the stored parameters.
     */
    @Test
    void nextDouble_whenDistributionProvided_keepsParameters() {
        final var randomizer = new GammaRandomizer();

        randomizer.nextDouble(new GammaDist(DISTRIBUTION_ALPHA, DISTRIBUTION_BETA));

        assertEquals(GammaRandomizer.DEFAULT_ALPHA, randomizer.getAlpha());
        assertEquals(GammaRandomizer.DEFAULT_BETA, randomizer.getBeta());
    }

    /**
     * Filling an array with a distribution keeps the stored parameters.
     */
    @Test
    void fill_whenDistributionProvided_keepsParameters() {
        final var randomizer = new GammaRandomizer();

        randomizer.fill(new double[LENGTH], new GammaDist(DISTRIBUTION_ALPHA, DISTRIBUTION_BETA));

        assertEquals(GammaRandomizer.DEFAULT_ALPHA, randomizer.getAlpha());
        assertEquals(GammaRandomizer.DEFAULT_BETA, randomizer.getBeta());
    }

    /**
     * Every request rejects a null distribution.
     */
    @Test
    void nextDouble_whenDistributionIsNull_throwsNullPointerException() {
        final var randomizer = new GammaRandomizer(new Random(SEED));

        RandomizerTestHelper.assertRejectsNullDistribution(randomizer);
    }

    /**
     * Array requests receiving a distribution reject invalid lengths.
     */
    @Test
    void nextDoubles_whenDistributionProvidedAndLengthIsInvalid_throwsIllegalArgumentException() {
        final var distribution = new GammaDist(DISTRIBUTION_ALPHA, DISTRIBUTION_BETA);

        RandomizerTestHelper.assertRejectsInvalidLength(new GammaRandomizer(new Random(SEED)), distribution);
    }
}
