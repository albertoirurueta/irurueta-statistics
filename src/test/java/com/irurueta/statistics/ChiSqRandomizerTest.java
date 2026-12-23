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
 * Tests {@link ChiSqRandomizer}.
 */
class ChiSqRandomizerTest {

    /**
     * Seed making generated sequences reproducible.
     */
    private static final long SEED = 1234L;

    /**
     * Number of values drawn when checking sequences and supports.
     */
    private static final int LENGTH = 1000;

    /**
     * Degrees of freedom used by tests.
     */
    private static final double NU = 5.0;

    /**
     * Degrees of freedom different from the default ones and from {@link #NU}.
     */
    private static final double OTHER_NU = 8.0;

    /**
     * Seed used when comparing the requests receiving a distribution.
     */
    private static final long DISTRIBUTION_SEED = 42L;

    /**
     * Probability of the median, used to obtain a threshold.
     */
    private static final double MEDIAN_PROBABILITY = 0.5;

    /**
     * The default constructor uses the default parameters.
     */
    @Test
    void constructor_whenNoArguments_setsDefaultParameters() {
        final var randomizer = new ChiSqRandomizer();

        assertEquals(ChiSqRandomizer.DEFAULT_NU, randomizer.getNu());
    }

    /**
     * The constructor with parameters keeps them.
     */
    @Test
    void constructor_whenParameters_setsParameters() {
        final var randomizer = new ChiSqRandomizer(NU);

        assertEquals(NU, randomizer.getNu());
    }

    /**
     * The constructor with a random uses the default parameters.
     */
    @Test
    void constructor_whenRandom_setsDefaultParameters() {
        final var randomizer = new ChiSqRandomizer(new Random(SEED));

        assertEquals(ChiSqRandomizer.DEFAULT_NU, randomizer.getNu());
    }

    /**
     * The constructor with a random and parameters keeps the parameters.
     */
    @Test
    void constructor_whenRandomAndParameters_setsParameters() {
        final var randomizer = new ChiSqRandomizer(new Random(SEED), NU);

        assertEquals(NU, randomizer.getNu());
    }

    /**
     * A null random is rejected.
     */
    @Test
    void constructor_whenRandomIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new ChiSqRandomizer((Random) null));
        assertThrows(NullPointerException.class, () -> new ChiSqRandomizer(null, NU));
    }

    /**
     * Invalid parameters are rejected by the constructors.
     *
     * @param invalid invalid parameter value.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenParameterIsInvalid_throwsIllegalArgumentException(final double invalid) {
        assertThrows(IllegalArgumentException.class, () -> new ChiSqRandomizer(invalid));
    }

    /**
     * A valid degrees of freedom is stored.
     */
    @Test
    void setNu_whenValid_setsValue() {
        final var randomizer = new ChiSqRandomizer();

        randomizer.setNu(NU);

        assertEquals(NU, randomizer.getNu());
    }

    /**
     * An invalid degrees of freedom is rejected and the previous one is kept.
     *
     * @param invalid invalid parameter value.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void setNu_whenInvalid_throwsIllegalArgumentException(final double invalid) {
        final var randomizer = new ChiSqRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.setNu(invalid));
        assertEquals(ChiSqRandomizer.DEFAULT_NU, randomizer.getNu());
    }

    /**
     * The type is the expected one.
     */
    @Test
    void getType_whenCalled_returnsChiSqType() {
        assertEquals(RandomizerType.CHI_SQUARED_RANDOMIZER, new ChiSqRandomizer().getType());
    }

    /**
     * Two randomizers with the same seed generate the same sequence.
     */
    @Test
    void nextDouble_whenSameSeed_returnsSameSequence() {
        final var randomizer1 = new ChiSqRandomizer(new Random(SEED), NU);
        final var randomizer2 = new ChiSqRandomizer(new Random(SEED), NU);

        assertArrayEquals(randomizer1.nextDoubles(LENGTH), randomizer2.nextDoubles(LENGTH));
    }

    /**
     * Values are inside the support and never NaN, even for extreme parameters.
     *
     * @param nu degrees of freedom.
     */
    @ParameterizedTest
    @CsvSource({"1", "5", "9.9E-324", "1.7976931348623157E308"})
    void nextDouble_whenAnyParameters_returnsValuesInSupport(final double nu) {
        final var randomizer = new ChiSqRandomizer(new Random(SEED), nu);

        for (final var value : randomizer.nextDoubles(LENGTH)) {
            assertTrue(value >= 0.0);
        }
    }

    /**
     * Degrees of freedom whose half is 0 are rejected and the previous ones are kept.
     */
    @Test
    void setNu_whenHalfUnderflows_throwsIllegalArgumentException() {
        final var randomizer = new ChiSqRandomizer(new Random(SEED));

        assertThrows(IllegalArgumentException.class, () -> new ChiSqRandomizer(Double.MIN_VALUE));
        assertThrows(IllegalArgumentException.class, () -> randomizer.setNu(Double.MIN_VALUE));
        assertEquals(ChiSqRandomizer.DEFAULT_NU, randomizer.getNu());
    }

    /**
     * Values follow the distribution with the provided parameters.
     *
     * @param nu degrees of freedom.
     * @throws MaxIterationsExceededException if the cumulative distribution function cannot be computed.
     */
    @ParameterizedTest
    @CsvSource({"1", "5", "300"})
    void nextDouble_whenSeeded_followsDistribution(final double nu)
            throws MaxIterationsExceededException {
        final var randomizer = new ChiSqRandomizer(new Random(SEED), nu);

        RandomizerTestHelper.assertFollows(randomizer, new ChiSqDist(nu));
    }

    /**
     * The constructor with a distribution copies its degrees of freedom.
     */
    @Test
    void constructor_whenDistribution_setsParameters() {
        final var randomizer = new ChiSqRandomizer(new ChiSqDist(NU));

        assertEquals(NU, randomizer.getNu());
    }

    /**
     * The constructor with a random and a distribution copies its degrees of freedom and keeps the random.
     */
    @Test
    void constructor_whenRandomAndDistribution_setsParametersAndRandom() {
        final var random = new Random(SEED);

        final var randomizer = new ChiSqRandomizer(random, new ChiSqDist(NU));

        assertEquals(NU, randomizer.getNu());
        assertSame(random, randomizer.getInternalRandom());
    }

    /**
     * A null distribution is rejected by both constructors.
     */
    @Test
    void constructor_whenDistributionIsNull_throwsNullPointerException() {
        final var random = new Random(SEED);

        assertThrows(NullPointerException.class, () -> new ChiSqRandomizer((ChiSqDist) null));
        assertThrows(NullPointerException.class, () -> new ChiSqRandomizer(random, (ChiSqDist) null));
    }

    /**
     * A null random is rejected when the distribution is valid.
     */
    @Test
    void constructor_whenRandomIsNullAndDistribution_throwsNullPointerException() {
        final var distribution = new ChiSqDist(NU);

        assertThrows(NullPointerException.class, () -> new ChiSqRandomizer(null, distribution));
    }

    /**
     * Changes of the distribution or the randomizer after construction are independent.
     */
    @Test
    void constructor_whenDistributionOrRandomizerChange_areIndependent() {
        final var distribution = new ChiSqDist(NU);
        final var randomizer = new ChiSqRandomizer(distribution);

        distribution.setNu(OTHER_NU);
        assertEquals(NU, randomizer.getNu());

        randomizer.setNu(ChiSqRandomizer.DEFAULT_NU);
        assertEquals(OTHER_NU, distribution.getNu());
    }

    /**
     * A subclass of the distribution is accepted by the constructor.
     */
    @Test
    void constructor_whenDistributionSubclass_setsParameters() {
        final var randomizer = new ChiSqRandomizer(subclassDistribution());

        assertEquals(NU, randomizer.getNu());
        assertEquals(ChiSqDist.class, randomizer.getDistribution().getClass());
    }

    /**
     * Degrees of freedom of a distribution that the randomizer does not accept are rejected by the constructors.
     *
     * @param invalid invalid degrees of freedom.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenDistributionIsInvalid_throwsIllegalArgumentException(final double invalid) {
        final var distribution = new ChiSqDist(invalid);
        final var random = new Random(SEED);

        assertThrows(IllegalArgumentException.class, () -> new ChiSqRandomizer(distribution));
        assertThrows(IllegalArgumentException.class, () -> new ChiSqRandomizer(random, distribution));
    }

    /**
     * The getter returns the degrees of freedom of the randomizer in a new instance on each call.
     */
    @Test
    void getDistribution_whenCalled_returnsNewInstanceWithParameters() {
        final var randomizer = new ChiSqRandomizer(NU);

        final var distribution1 = randomizer.getDistribution();
        final var distribution2 = randomizer.getDistribution();

        assertEquals(NU, distribution1.getNu());
        assertNotSame(distribution1, distribution2);
    }

    /**
     * Changes of the returned distribution or the randomizer are independent.
     */
    @Test
    void getDistribution_whenDistributionOrRandomizerChange_areIndependent() {
        final var randomizer = new ChiSqRandomizer(NU);
        final var distribution = randomizer.getDistribution();

        distribution.setNu(OTHER_NU);
        assertEquals(NU, randomizer.getNu());

        randomizer.setNu(ChiSqRandomizer.DEFAULT_NU);
        assertEquals(OTHER_NU, distribution.getNu());
    }

    /**
     * The setter replaces the degrees of freedom, which the getter returns.
     */
    @Test
    void setDistribution_whenValid_setsParameters() {
        final var randomizer = new ChiSqRandomizer();

        randomizer.setDistribution(new ChiSqDist(NU));

        assertEquals(NU, randomizer.getNu());
        assertEquals(NU, randomizer.getDistribution().getNu());
    }

    /**
     * Changes of the provided distribution or the randomizer after the setter are independent.
     */
    @Test
    void setDistribution_whenDistributionOrRandomizerChange_areIndependent() {
        final var distribution = new ChiSqDist(NU);
        final var randomizer = new ChiSqRandomizer();
        randomizer.setDistribution(distribution);

        distribution.setNu(OTHER_NU);
        assertEquals(NU, randomizer.getNu());

        randomizer.setNu(ChiSqRandomizer.DEFAULT_NU);
        assertEquals(OTHER_NU, distribution.getNu());
    }

    /**
     * A subclass of the distribution is accepted by the setter.
     */
    @Test
    void setDistribution_whenDistributionSubclass_setsParameters() {
        final var randomizer = new ChiSqRandomizer();

        randomizer.setDistribution(subclassDistribution());

        assertEquals(NU, randomizer.getNu());
        assertEquals(ChiSqDist.class, randomizer.getDistribution().getClass());
    }

    /**
     * A null distribution is rejected by the setter and the previous parameters are kept.
     */
    @Test
    void setDistribution_whenNull_throwsNullPointerException() {
        final var randomizer = new ChiSqRandomizer(NU);

        assertThrows(NullPointerException.class, () -> randomizer.setDistribution(null));
        assertEquals(NU, randomizer.getNu());
    }

    /**
     * An invalid distribution is rejected by the setter and the previous parameters are kept.
     *
     * @param invalid invalid degrees of freedom.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.POSITIVE_INFINITY})
    void setDistribution_whenInvalid_throwsIllegalArgumentException(final double invalid) {
        final var randomizer = new ChiSqRandomizer(NU);
        final var distribution = new ChiSqDist(invalid);

        assertThrows(IllegalArgumentException.class, () -> randomizer.setDistribution(distribution));
        assertEquals(NU, randomizer.getNu());
    }

    /**
     * Values requested with a distribution equal those of a randomizer configured with it.
     *
     * @throws MaxIterationsExceededException if the median cannot be computed.
     */
    @Test
    void nextDouble_whenDistribution_returnsSameValuesAsConfiguredRandomizer()
            throws MaxIterationsExceededException {
        final var distribution = new ChiSqDist(NU);
        final var randomizer = new ChiSqRandomizer(new Random(DISTRIBUTION_SEED));
        final var configured = new ChiSqRandomizer(new Random(DISTRIBUTION_SEED), NU);

        RandomizerTestHelper.assertSameValues(randomizer, distribution, configured,
                distribution.invcdf(MEDIAN_PROBABILITY));
    }

    /**
     * Requesting values with a distribution leaves the stored parameters unchanged.
     */
    @Test
    void nextDouble_whenDistribution_keepsParameters() {
        final var randomizer = new ChiSqRandomizer(new Random(SEED), OTHER_NU);
        final var distribution = new ChiSqDist(NU);

        randomizer.nextDouble(distribution);
        randomizer.fill(new double[LENGTH], distribution);

        assertEquals(OTHER_NU, randomizer.getNu());
    }

    /**
     * A subclass of the distribution is accepted by the requests.
     */
    @Test
    void nextDouble_whenDistributionSubclass_returnsSameValue() {
        final var randomizer = new ChiSqRandomizer(new Random(DISTRIBUTION_SEED));
        final var configured = new ChiSqRandomizer(new Random(DISTRIBUTION_SEED), NU);

        assertEquals(configured.nextDouble(), randomizer.nextDouble(subclassDistribution()));
    }

    /**
     * A null distribution is rejected by every request.
     */
    @Test
    void nextDouble_whenDistributionIsNull_throwsNullPointerException() {
        RandomizerTestHelper.assertRejectsNullDistribution(new ChiSqRandomizer(new Random(SEED)));
    }

    /**
     * An invalid distribution is rejected by the requests, also with an empty array, and the parameters are kept.
     *
     * @param invalid invalid degrees of freedom.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.POSITIVE_INFINITY})
    void nextDouble_whenDistributionIsInvalid_throwsIllegalArgumentException(final double invalid) {
        final var randomizer = new ChiSqRandomizer(new Random(SEED), NU);
        final var distribution = new ChiSqDist(invalid);

        assertThrows(IllegalArgumentException.class, () -> randomizer.nextDouble(distribution));
        assertThrows(IllegalArgumentException.class, () -> randomizer.nextDoubles(LENGTH, distribution));
        assertThrows(IllegalArgumentException.class, () -> randomizer.fill(new double[0], distribution));
        assertThrows(IllegalArgumentException.class, () -> randomizer.fill(new boolean[0], 0.0, distribution));
        assertEquals(NU, randomizer.getNu());
    }

    /**
     * Array requests with a distribution reject zero and negative lengths.
     */
    @Test
    void nextDoubles_whenLengthIsInvalid_throwsIllegalArgumentException() {
        RandomizerTestHelper.assertRejectsInvalidLength(new ChiSqRandomizer(new Random(SEED)), new ChiSqDist(NU));
    }

    /**
     * Creates an instance of a subclass of the distribution.
     *
     * @return distribution with {@link #NU} degrees of freedom.
     */
    private static ChiSqDist subclassDistribution() {
        return new ChiSqDist(NU) {
        };
    }
}
