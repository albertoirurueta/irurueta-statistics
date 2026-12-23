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
 * Tests {@link FRandomizer}.
 */
class FRandomizerTest {

    /**
     * Seed making generated sequences reproducible.
     */
    private static final long SEED = 1234L;

    /**
     * Number of values drawn when checking sequences and supports.
     */
    private static final int LENGTH = 1000;

    /**
     * Numerator degrees of freedom used by tests.
     */
    private static final double NU1 = 4.0;

    /**
     * Denominator degrees of freedom used by tests.
     */
    private static final double NU2 = 6.0;

    /**
     * Number of values drawn when checking proportions.
     */
    private static final int SAMPLES = 100000;

    /**
     * Numerator degrees of freedom used to modify objects.
     */
    private static final double OTHER_NU1 = 8.0;

    /**
     * Denominator degrees of freedom used to modify objects.
     */
    private static final double OTHER_NU2 = 12.0;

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
        final var randomizer = new FRandomizer();

        assertEquals(FRandomizer.DEFAULT_NU1, randomizer.getNu1());
        assertEquals(FRandomizer.DEFAULT_NU2, randomizer.getNu2());
    }

    /**
     * The constructor with parameters keeps them.
     */
    @Test
    void constructor_whenParameters_setsParameters() {
        final var randomizer = new FRandomizer(NU1, NU2);

        assertEquals(NU1, randomizer.getNu1());
        assertEquals(NU2, randomizer.getNu2());
    }

    /**
     * The constructor with a random uses the default parameters.
     */
    @Test
    void constructor_whenRandom_setsDefaultParameters() {
        final var randomizer = new FRandomizer(new Random(SEED));

        assertEquals(FRandomizer.DEFAULT_NU1, randomizer.getNu1());
        assertEquals(FRandomizer.DEFAULT_NU2, randomizer.getNu2());
    }

    /**
     * The constructor with a random and parameters keeps the parameters.
     */
    @Test
    void constructor_whenRandomAndParameters_setsParameters() {
        final var randomizer = new FRandomizer(new Random(SEED), NU1, NU2);

        assertEquals(NU1, randomizer.getNu1());
        assertEquals(NU2, randomizer.getNu2());
    }

    /**
     * A null random is rejected.
     */
    @Test
    void constructor_whenRandomIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new FRandomizer((Random) null));
        assertThrows(NullPointerException.class, () -> new FRandomizer(null, NU1, NU2));
    }

    /**
     * Invalid parameters are rejected by the constructors.
     *
     * @param invalid invalid parameter value.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenParameterIsInvalid_throwsIllegalArgumentException(final double invalid) {
        assertThrows(IllegalArgumentException.class, () -> new FRandomizer(invalid, NU2));
        assertThrows(IllegalArgumentException.class, () -> new FRandomizer(NU1, invalid));
    }

    /**
     * A valid numerator degrees of freedom is stored.
     */
    @Test
    void setNu1_whenValid_setsValue() {
        final var randomizer = new FRandomizer();

        randomizer.setNu1(NU1);

        assertEquals(NU1, randomizer.getNu1());
    }

    /**
     * An invalid numerator degrees of freedom is rejected and the previous one is kept.
     *
     * @param invalid invalid parameter value.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void setNu1_whenInvalid_throwsIllegalArgumentException(final double invalid) {
        final var randomizer = new FRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.setNu1(invalid));
        assertEquals(FRandomizer.DEFAULT_NU1, randomizer.getNu1());
    }

    /**
     * A valid denominator degrees of freedom is stored.
     */
    @Test
    void setNu2_whenValid_setsValue() {
        final var randomizer = new FRandomizer();

        randomizer.setNu2(NU2);

        assertEquals(NU2, randomizer.getNu2());
    }

    /**
     * An invalid denominator degrees of freedom is rejected and the previous one is kept.
     *
     * @param invalid invalid parameter value.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void setNu2_whenInvalid_throwsIllegalArgumentException(final double invalid) {
        final var randomizer = new FRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.setNu2(invalid));
        assertEquals(FRandomizer.DEFAULT_NU2, randomizer.getNu2());
    }

    /**
     * The type is the expected one.
     */
    @Test
    void getType_whenCalled_returnsFType() {
        assertEquals(RandomizerType.F_RANDOMIZER, new FRandomizer().getType());
    }

    /**
     * Two randomizers with the same seed generate the same sequence.
     */
    @Test
    void nextDouble_whenSameSeed_returnsSameSequence() {
        final var randomizer1 = new FRandomizer(new Random(SEED), NU1, NU2);
        final var randomizer2 = new FRandomizer(new Random(SEED), NU1, NU2);

        assertArrayEquals(randomizer1.nextDoubles(LENGTH), randomizer2.nextDoubles(LENGTH));
    }

    /**
     * Values are inside the support and never NaN, even for extreme parameters.
     *
     * @param nu1 numerator degrees of freedom.
     * @param nu2 denominator degrees of freedom.
     */
    @ParameterizedTest
    @CsvSource({"1, 1", "4.9E-324, 4.9E-324", "4.9E-324, 1", "1, 4.9E-324",
            "1.7976931348623157E308, 1.7976931348623157E308", "1.7976931348623157E308, 4.9E-324"})
    void nextDouble_whenAnyParameters_returnsValuesInSupport(final double nu1, final double nu2) {
        final var randomizer = new FRandomizer(new Random(SEED), nu1, nu2);

        for (final var value : randomizer.nextDoubles(LENGTH)) {
            assertTrue(value >= 0.0);
        }
    }

    /**
     * For the smallest degrees of freedom values are 0 or infinite, the latter with probability nu1 / (nu1 + nu2).
     */
    @Test
    void nextDouble_whenDegreesOfFreedomAreSmallest_returnsLimitDistribution() {
        final var randomizer = new FRandomizer(new Random(SEED), Double.MIN_VALUE, Double.MIN_VALUE);

        var infinities = 0;
        for (final var value : randomizer.nextDoubles(SAMPLES)) {
            assertTrue(value == 0.0 || value == Double.POSITIVE_INFINITY);
            if (value == Double.POSITIVE_INFINITY) {
                infinities++;
            }
        }

        // five standard errors of a proportion of 1/2
        assertEquals(0.5, (double) infinities / SAMPLES, 2.5 / Math.sqrt(SAMPLES));
    }

    /**
     * Values follow the distribution with the provided parameters.
     *
     * @param nu1 numerator degrees of freedom.
     * @param nu2 denominator degrees of freedom.
     * @throws MaxIterationsExceededException if the cumulative distribution function cannot be computed.
     */
    @ParameterizedTest
    @CsvSource({"1, 1", "4, 6", "10, 20"})
    void nextDouble_whenSeeded_followsDistribution(final double nu1, final double nu2)
            throws MaxIterationsExceededException {
        final var randomizer = new FRandomizer(new Random(SEED), nu1, nu2);

        RandomizerTestHelper.assertFollows(randomizer, new FDist(nu1, nu2));
    }

    /**
     * The constructor with a distribution copies its parameters.
     */
    @Test
    void constructor_whenDistribution_setsParameters() {
        final var randomizer = new FRandomizer(new FDist(NU1, NU2));

        assertEquals(NU1, randomizer.getNu1());
        assertEquals(NU2, randomizer.getNu2());
    }

    /**
     * The constructor with a random and a distribution copies the parameters and keeps the random.
     */
    @Test
    void constructor_whenRandomAndDistribution_setsParametersAndRandom() {
        final var random = new Random(SEED);

        final var randomizer = new FRandomizer(random, new FDist(NU1, NU2));

        assertSame(random, randomizer.getInternalRandom());
        assertEquals(NU1, randomizer.getNu1());
        assertEquals(NU2, randomizer.getNu2());
    }

    /**
     * A null distribution is rejected by the constructors.
     */
    @Test
    void constructor_whenDistributionIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new FRandomizer((FDist) null));
        assertThrows(NullPointerException.class, () -> new FRandomizer(new Random(SEED), (FDist) null));
    }

    /**
     * A null random is rejected when a valid distribution is provided.
     */
    @Test
    void constructor_whenRandomIsNullAndDistributionIsValid_throwsNullPointerException() {
        final var distribution = new FDist(NU1, NU2);

        assertThrows(NullPointerException.class, () -> new FRandomizer(null, distribution));
    }

    /**
     * The distribution and the randomizer are independent after the constructor.
     */
    @Test
    void constructor_whenDistributionOrRandomizerChange_doNotAffectEachOther() {
        final var distribution1 = new FDist(NU1, NU2);
        final var distribution2 = new FDist(NU1, NU2);
        final var randomizer1 = new FRandomizer(distribution1);
        final var randomizer2 = new FRandomizer(distribution2);

        distribution1.setNu1(OTHER_NU1);
        distribution1.setNu2(OTHER_NU2);
        randomizer2.setNu1(OTHER_NU1);
        randomizer2.setNu2(OTHER_NU2);

        assertEquals(NU1, randomizer1.getNu1());
        assertEquals(NU2, randomizer1.getNu2());
        assertEquals(NU1, distribution2.getNu1());
        assertEquals(NU2, distribution2.getNu2());
    }

    /**
     * Setting a distribution replaces every parameter.
     */
    @Test
    void setDistribution_whenValid_setsParameters() {
        final var randomizer = new FRandomizer();

        randomizer.setDistribution(new FDist(NU1, NU2));

        assertEquals(NU1, randomizer.getNu1());
        assertEquals(NU2, randomizer.getNu2());
    }

    /**
     * The distribution and the randomizer are independent after the setter.
     */
    @Test
    void setDistribution_whenDistributionOrRandomizerChange_doNotAffectEachOther() {
        final var distribution1 = new FDist(NU1, NU2);
        final var distribution2 = new FDist(NU1, NU2);
        final var randomizer1 = new FRandomizer();
        final var randomizer2 = new FRandomizer();
        randomizer1.setDistribution(distribution1);
        randomizer2.setDistribution(distribution2);

        distribution1.setNu1(OTHER_NU1);
        distribution1.setNu2(OTHER_NU2);
        randomizer2.setNu1(OTHER_NU1);
        randomizer2.setNu2(OTHER_NU2);

        assertEquals(NU1, randomizer1.getNu1());
        assertEquals(NU2, randomizer1.getNu2());
        assertEquals(NU1, distribution2.getNu1());
        assertEquals(NU2, distribution2.getNu2());
    }

    /**
     * A null distribution is rejected by the setter and the previous parameters are kept.
     */
    @Test
    void setDistribution_whenNull_throwsNullPointerException() {
        final var randomizer = new FRandomizer(new FDist(NU1, NU2));

        assertThrows(NullPointerException.class, () -> randomizer.setDistribution(null));
        assertEquals(NU1, randomizer.getNu1());
        assertEquals(NU2, randomizer.getNu2());
    }

    /**
     * The returned distribution holds the parameters of the randomizer.
     */
    @Test
    void getDistribution_whenCalled_returnsParameters() {
        final var randomizer = new FRandomizer(NU1, NU2);

        final var distribution = randomizer.getDistribution();

        assertEquals(NU1, distribution.getNu1());
        assertEquals(NU2, distribution.getNu2());
    }

    /**
     * A new distribution is returned on each call.
     */
    @Test
    void getDistribution_whenCalledTwice_returnsDifferentInstances() {
        final var randomizer = new FRandomizer();

        assertNotSame(randomizer.getDistribution(), randomizer.getDistribution());
    }

    /**
     * The returned distribution and the randomizer are independent.
     */
    @Test
    void getDistribution_whenResultOrRandomizerChange_doNotAffectEachOther() {
        final var randomizer1 = new FRandomizer(new FDist(NU1, NU2));
        final var randomizer2 = new FRandomizer(new FDist(NU1, NU2));
        final var distribution1 = randomizer1.getDistribution();
        final var distribution2 = randomizer2.getDistribution();

        distribution1.setNu1(OTHER_NU1);
        distribution1.setNu2(OTHER_NU2);
        randomizer2.setNu1(OTHER_NU1);
        randomizer2.setNu2(OTHER_NU2);

        assertEquals(NU1, randomizer1.getNu1());
        assertEquals(NU2, randomizer1.getNu2());
        assertEquals(NU1, distribution2.getNu1());
        assertEquals(NU2, distribution2.getNu2());
    }

    /**
     * Requests receiving a distribution generate the values of a randomizer configured with it.
     *
     * @throws MaxIterationsExceededException if the median cannot be computed.
     */
    @Test
    void nextDouble_whenDistributionProvided_returnsValuesOfConfiguredRandomizer()
            throws MaxIterationsExceededException {
        final var distribution = new FDist(NU1, NU2);
        final var randomizer = new FRandomizer(new Random(REQUEST_SEED));
        final var configured = new FRandomizer(new Random(REQUEST_SEED), NU1, NU2);

        RandomizerTestHelper.assertSameValues(randomizer, distribution, configured, distribution.invcdf(MEDIAN));
    }

    /**
     * Requesting a value with a distribution keeps the stored parameters.
     */
    @Test
    void nextDouble_whenDistributionProvided_keepsParameters() {
        final var randomizer = new FRandomizer();

        randomizer.nextDouble(new FDist(NU1, NU2));

        assertEquals(FRandomizer.DEFAULT_NU1, randomizer.getNu1());
        assertEquals(FRandomizer.DEFAULT_NU2, randomizer.getNu2());
    }

    /**
     * Filling an array with a distribution keeps the stored parameters.
     */
    @Test
    void fill_whenDistributionProvided_keepsParameters() {
        final var randomizer = new FRandomizer();

        randomizer.fill(new double[LENGTH], new FDist(NU1, NU2));

        assertEquals(FRandomizer.DEFAULT_NU1, randomizer.getNu1());
        assertEquals(FRandomizer.DEFAULT_NU2, randomizer.getNu2());
    }

    /**
     * Every request rejects a null distribution.
     */
    @Test
    void nextDouble_whenDistributionIsNull_throwsNullPointerException() {
        final var randomizer = new FRandomizer(new Random(SEED));

        RandomizerTestHelper.assertRejectsNullDistribution(randomizer);
    }

    /**
     * Array requests receiving a distribution reject invalid lengths.
     */
    @Test
    void nextDoubles_whenDistributionProvidedAndLengthIsInvalid_throwsIllegalArgumentException() {
        final var distribution = new FDist(NU1, NU2);

        RandomizerTestHelper.assertRejectsInvalidLength(new FRandomizer(new Random(SEED)), distribution);
    }
}
