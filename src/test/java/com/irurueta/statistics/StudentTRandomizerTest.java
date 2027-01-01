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
 * Tests {@link StudentTRandomizer}.
 */
class StudentTRandomizerTest {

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
    private static final double NU = 3.0;

    /**
     * Location parameter used by tests.
     */
    private static final double MU = 1.0;

    /**
     * Scale parameter used by tests.
     */
    private static final double SIGMA = 2.0;

    /**
     * Degrees of freedom used to modify objects.
     */
    private static final double OTHER_NU = 7.0;

    /**
     * Location parameter used to modify objects.
     */
    private static final double OTHER_MU = -4.0;

    /**
     * Scale parameter used to modify objects.
     */
    private static final double OTHER_SIGMA = 0.5;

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
        final var randomizer = new StudentTRandomizer();

        assertEquals(StudentTRandomizer.DEFAULT_NU, randomizer.getNu());
        assertEquals(StudentTRandomizer.DEFAULT_MU, randomizer.getMu());
        assertEquals(StudentTRandomizer.DEFAULT_SIGMA, randomizer.getSig());
    }

    /**
     * The constructor with parameters keeps them.
     */
    @Test
    void constructor_whenParameters_setsParameters() {
        final var randomizer = new StudentTRandomizer(NU, MU, SIGMA);

        assertEquals(NU, randomizer.getNu());
        assertEquals(MU, randomizer.getMu());
        assertEquals(SIGMA, randomizer.getSig());
    }

    /**
     * The constructor with a random uses the default parameters.
     */
    @Test
    void constructor_whenRandom_setsDefaultParameters() {
        final var randomizer = new StudentTRandomizer(new Random(SEED));

        assertEquals(StudentTRandomizer.DEFAULT_NU, randomizer.getNu());
        assertEquals(StudentTRandomizer.DEFAULT_MU, randomizer.getMu());
        assertEquals(StudentTRandomizer.DEFAULT_SIGMA, randomizer.getSig());
    }

    /**
     * The constructor with a random and parameters keeps the parameters.
     */
    @Test
    void constructor_whenRandomAndParameters_setsParameters() {
        final var randomizer = new StudentTRandomizer(new Random(SEED), NU, MU, SIGMA);

        assertEquals(NU, randomizer.getNu());
        assertEquals(MU, randomizer.getMu());
        assertEquals(SIGMA, randomizer.getSig());
    }

    /**
     * A null random is rejected.
     */
    @Test
    void constructor_whenRandomIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new StudentTRandomizer((Random) null));
        assertThrows(NullPointerException.class, () -> new StudentTRandomizer(null, NU, MU, SIGMA));
    }

    /**
     * Invalid parameters are rejected by the constructors.
     *
     * @param invalid invalid parameter value.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenParameterIsInvalid_throwsIllegalArgumentException(final double invalid) {
        assertThrows(IllegalArgumentException.class, () -> new StudentTRandomizer(invalid, MU, SIGMA));
        assertThrows(IllegalArgumentException.class, () -> new StudentTRandomizer(NU, MU, invalid));
    }

    /**
     * A valid degrees of freedom is stored.
     */
    @Test
    void setNu_whenValid_setsValue() {
        final var randomizer = new StudentTRandomizer();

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
        final var randomizer = new StudentTRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.setNu(invalid));
        assertEquals(StudentTRandomizer.DEFAULT_NU, randomizer.getNu());
    }

    /**
     * A valid location parameter is stored.
     */
    @Test
    void setMu_whenValid_setsValue() {
        final var randomizer = new StudentTRandomizer();

        randomizer.setMu(MU);

        assertEquals(MU, randomizer.getMu());
    }

    /**
     * An invalid location parameter is rejected and the previous one is kept.
     *
     * @param invalid invalid parameter value.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY})
    void setMu_whenInvalid_throwsIllegalArgumentException(final double invalid) {
        final var randomizer = new StudentTRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.setMu(invalid));
        assertEquals(StudentTRandomizer.DEFAULT_MU, randomizer.getMu());
    }

    /**
     * A valid scale parameter is stored.
     */
    @Test
    void setSig_whenValid_setsValue() {
        final var randomizer = new StudentTRandomizer();

        randomizer.setSig(SIGMA);

        assertEquals(SIGMA, randomizer.getSig());
    }

    /**
     * An invalid scale parameter is rejected and the previous one is kept.
     *
     * @param invalid invalid parameter value.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void setSig_whenInvalid_throwsIllegalArgumentException(final double invalid) {
        final var randomizer = new StudentTRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.setSig(invalid));
        assertEquals(StudentTRandomizer.DEFAULT_SIGMA, randomizer.getSig());
    }

    /**
     * The type is the expected one.
     */
    @Test
    void getType_whenCalled_returnsStudentTType() {
        assertEquals(RandomizerType.STUDENT_T_RANDOMIZER, new StudentTRandomizer().getType());
    }

    /**
     * Two randomizers with the same seed generate the same sequence.
     */
    @Test
    void nextDouble_whenSameSeed_returnsSameSequence() {
        final var randomizer1 = new StudentTRandomizer(new Random(SEED), NU, MU, SIGMA);
        final var randomizer2 = new StudentTRandomizer(new Random(SEED), NU, MU, SIGMA);

        assertArrayEquals(randomizer1.nextDoubles(LENGTH), randomizer2.nextDoubles(LENGTH));
    }

    /**
     * Values are inside the support and never NaN, even for extreme parameters.
     *
     * @param nu degrees of freedom.
     * @param mu location parameter.
     * @param sig scale parameter.
     */
    @ParameterizedTest
    @CsvSource({"1, 0, 1", "1.0E-300, 0, 1", "1.0E-300, 1.7976931348623157E308, 1.7976931348623157E308",
            "1.7976931348623157E308, 1, 2", "1, -1.7976931348623157E308, 4.9E-324"})
    void nextDouble_whenAnyParameters_returnsValuesInSupport(final double nu, final double mu, final double sig) {
        final var randomizer = new StudentTRandomizer(new Random(SEED), nu, mu, sig);

        for (final var value : randomizer.nextDoubles(LENGTH)) {
            assertTrue(!Double.isNaN(value));
        }
    }

    /**
     * Degrees of freedom below the minimum of the distribution are rejected.
     */
    @Test
    void constructor_whenNuIsBelowMinimum_throwsIllegalArgumentException() {
        final var invalid = Math.nextDown(StudentTDist.MIN_NU);

        assertThrows(IllegalArgumentException.class, () -> new StudentTRandomizer(invalid, MU, SIGMA));
    }

    /**
     * A location that is not finite is rejected by the constructors.
     *
     * @param invalid invalid parameter value.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY})
    void constructor_whenMuIsInvalid_throwsIllegalArgumentException(final double invalid) {
        assertThrows(IllegalArgumentException.class, () -> new StudentTRandomizer(NU, invalid, SIGMA));
    }

    /**
     * The location is returned when the Gaussian value is zero, even if the scale factor is infinite.
     */
    @Test
    void nextDouble_whenGaussianIsZero_returnsMu() {
        final var randomizer = new StudentTRandomizer(new ZeroGaussianRandom(), StudentTDist.MIN_NU, MU, SIGMA);

        assertEquals(MU, randomizer.nextDouble());
    }

    /**
     * Values follow the distribution with the provided parameters.
     *
     * @param nu degrees of freedom.
     * @param mu location parameter.
     * @param sig scale parameter.
     * @throws MaxIterationsExceededException if the cumulative distribution function cannot be computed.
     */
    @ParameterizedTest
    @CsvSource({"1, 0, 1", "3, 1, 2", "50, 0, 1"})
    void nextDouble_whenSeeded_followsDistribution(final double nu, final double mu, final double sig)
            throws MaxIterationsExceededException {
        final var randomizer = new StudentTRandomizer(new Random(SEED), nu, mu, sig);

        RandomizerTestHelper.assertFollows(randomizer, new StudentTDist(nu, mu, sig));
    }

    /**
     * The constructor with a distribution copies its parameters.
     */
    @Test
    void constructor_whenDistribution_setsParameters() {
        final var randomizer = new StudentTRandomizer(new StudentTDist(NU, MU, SIGMA));

        assertEquals(NU, randomizer.getNu());
        assertEquals(MU, randomizer.getMu());
        assertEquals(SIGMA, randomizer.getSig());
    }

    /**
     * The constructor with a random and a distribution copies the parameters and keeps the random.
     */
    @Test
    void constructor_whenRandomAndDistribution_setsParametersAndRandom() {
        final var random = new Random(SEED);

        final var randomizer = new StudentTRandomizer(random, new StudentTDist(NU, MU, SIGMA));

        assertSame(random, randomizer.getInternalRandom());
        assertEquals(NU, randomizer.getNu());
        assertEquals(MU, randomizer.getMu());
        assertEquals(SIGMA, randomizer.getSig());
    }

    /**
     * A null distribution is rejected by the constructors.
     */
    @Test
    void constructor_whenDistributionIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new StudentTRandomizer((StudentTDist) null));
        assertThrows(NullPointerException.class, () -> new StudentTRandomizer(new Random(SEED), (StudentTDist) null));
    }

    /**
     * A null random is rejected when a valid distribution is provided.
     */
    @Test
    void constructor_whenRandomIsNullAndDistributionIsValid_throwsNullPointerException() {
        final var distribution = new StudentTDist(NU, MU, SIGMA);

        assertThrows(NullPointerException.class, () -> new StudentTRandomizer(null, distribution));
    }

    /**
     * The distribution and the randomizer are independent after the constructor.
     */
    @Test
    void constructor_whenDistributionOrRandomizerChange_doNotAffectEachOther() {
        final var distribution1 = new StudentTDist(NU, MU, SIGMA);
        final var distribution2 = new StudentTDist(NU, MU, SIGMA);
        final var randomizer1 = new StudentTRandomizer(distribution1);
        final var randomizer2 = new StudentTRandomizer(distribution2);

        distribution1.setNu(OTHER_NU);
        distribution1.setMu(OTHER_MU);
        distribution1.setSig(OTHER_SIGMA);
        randomizer2.setNu(OTHER_NU);
        randomizer2.setMu(OTHER_MU);
        randomizer2.setSig(OTHER_SIGMA);

        assertEquals(NU, randomizer1.getNu());
        assertEquals(MU, randomizer1.getMu());
        assertEquals(SIGMA, randomizer1.getSig());
        assertEquals(NU, distribution2.getNu());
        assertEquals(MU, distribution2.getMu());
        assertEquals(SIGMA, distribution2.getSig());
    }

    /**
     * Setting a distribution replaces every parameter.
     */
    @Test
    void setDistribution_whenValid_setsParameters() {
        final var randomizer = new StudentTRandomizer();

        randomizer.setDistribution(new StudentTDist(NU, MU, SIGMA));

        assertEquals(NU, randomizer.getNu());
        assertEquals(MU, randomizer.getMu());
        assertEquals(SIGMA, randomizer.getSig());
    }

    /**
     * The distribution and the randomizer are independent after the setter.
     */
    @Test
    void setDistribution_whenDistributionOrRandomizerChange_doNotAffectEachOther() {
        final var distribution1 = new StudentTDist(NU, MU, SIGMA);
        final var distribution2 = new StudentTDist(NU, MU, SIGMA);
        final var randomizer1 = new StudentTRandomizer();
        final var randomizer2 = new StudentTRandomizer();
        randomizer1.setDistribution(distribution1);
        randomizer2.setDistribution(distribution2);

        distribution1.setNu(OTHER_NU);
        distribution1.setMu(OTHER_MU);
        distribution1.setSig(OTHER_SIGMA);
        randomizer2.setNu(OTHER_NU);
        randomizer2.setMu(OTHER_MU);
        randomizer2.setSig(OTHER_SIGMA);

        assertEquals(NU, randomizer1.getNu());
        assertEquals(MU, randomizer1.getMu());
        assertEquals(SIGMA, randomizer1.getSig());
        assertEquals(NU, distribution2.getNu());
        assertEquals(MU, distribution2.getMu());
        assertEquals(SIGMA, distribution2.getSig());
    }

    /**
     * A null distribution is rejected by the setter and the previous parameters are kept.
     */
    @Test
    void setDistribution_whenNull_throwsNullPointerException() {
        final var randomizer = new StudentTRandomizer(new StudentTDist(NU, MU, SIGMA));

        assertThrows(NullPointerException.class, () -> randomizer.setDistribution(null));
        assertEquals(NU, randomizer.getNu());
        assertEquals(MU, randomizer.getMu());
        assertEquals(SIGMA, randomizer.getSig());
    }

    /**
     * The returned distribution holds the parameters of the randomizer.
     */
    @Test
    void getDistribution_whenCalled_returnsParameters() {
        final var randomizer = new StudentTRandomizer(NU, MU, SIGMA);

        final var distribution = randomizer.getDistribution();

        assertEquals(NU, distribution.getNu());
        assertEquals(MU, distribution.getMu());
        assertEquals(SIGMA, distribution.getSig());
    }

    /**
     * A new distribution is returned on each call.
     */
    @Test
    void getDistribution_whenCalledTwice_returnsDifferentInstances() {
        final var randomizer = new StudentTRandomizer();

        assertNotSame(randomizer.getDistribution(), randomizer.getDistribution());
    }

    /**
     * The returned distribution and the randomizer are independent.
     */
    @Test
    void getDistribution_whenResultOrRandomizerChange_doNotAffectEachOther() {
        final var randomizer1 = new StudentTRandomizer(new StudentTDist(NU, MU, SIGMA));
        final var randomizer2 = new StudentTRandomizer(new StudentTDist(NU, MU, SIGMA));
        final var distribution1 = randomizer1.getDistribution();
        final var distribution2 = randomizer2.getDistribution();

        distribution1.setNu(OTHER_NU);
        distribution1.setMu(OTHER_MU);
        distribution1.setSig(OTHER_SIGMA);
        randomizer2.setNu(OTHER_NU);
        randomizer2.setMu(OTHER_MU);
        randomizer2.setSig(OTHER_SIGMA);

        assertEquals(NU, randomizer1.getNu());
        assertEquals(MU, randomizer1.getMu());
        assertEquals(SIGMA, randomizer1.getSig());
        assertEquals(NU, distribution2.getNu());
        assertEquals(MU, distribution2.getMu());
        assertEquals(SIGMA, distribution2.getSig());
    }

    /**
     * Requests receiving a distribution generate the values of a randomizer configured with it.
     *
     * @throws MaxIterationsExceededException if the median cannot be computed.
     */
    @Test
    void nextDouble_whenDistributionProvided_returnsValuesOfConfiguredRandomizer()
            throws MaxIterationsExceededException {
        final var distribution = new StudentTDist(NU, MU, SIGMA);
        final var randomizer = new StudentTRandomizer(new Random(REQUEST_SEED));
        final var configured = new StudentTRandomizer(new Random(REQUEST_SEED), NU, MU, SIGMA);

        RandomizerTestHelper.assertSameValues(randomizer, distribution, configured, distribution.invcdf(MEDIAN));
    }

    /**
     * Requesting a value with a distribution keeps the stored parameters.
     */
    @Test
    void nextDouble_whenDistributionProvided_keepsParameters() {
        final var randomizer = new StudentTRandomizer();

        randomizer.nextDouble(new StudentTDist(NU, MU, SIGMA));

        assertEquals(StudentTRandomizer.DEFAULT_NU, randomizer.getNu());
        assertEquals(StudentTRandomizer.DEFAULT_MU, randomizer.getMu());
        assertEquals(StudentTRandomizer.DEFAULT_SIGMA, randomizer.getSig());
    }

    /**
     * Filling an array with a distribution keeps the stored parameters.
     */
    @Test
    void fill_whenDistributionProvided_keepsParameters() {
        final var randomizer = new StudentTRandomizer();

        randomizer.fill(new double[LENGTH], new StudentTDist(NU, MU, SIGMA));

        assertEquals(StudentTRandomizer.DEFAULT_NU, randomizer.getNu());
        assertEquals(StudentTRandomizer.DEFAULT_MU, randomizer.getMu());
        assertEquals(StudentTRandomizer.DEFAULT_SIGMA, randomizer.getSig());
    }

    /**
     * Every request rejects a null distribution.
     */
    @Test
    void nextDouble_whenDistributionIsNull_throwsNullPointerException() {
        final var randomizer = new StudentTRandomizer(new Random(SEED));

        RandomizerTestHelper.assertRejectsNullDistribution(randomizer);
    }

    /**
     * Array requests receiving a distribution reject invalid lengths.
     */
    @Test
    void nextDoubles_whenDistributionProvidedAndLengthIsInvalid_throwsIllegalArgumentException() {
        final var distribution = new StudentTDist(NU, MU, SIGMA);

        RandomizerTestHelper.assertRejectsInvalidLength(new StudentTRandomizer(new Random(SEED)), distribution);
    }

    /**
     * Random whose first Gaussian value is zero. Later ones are needed by the gamma sampler.
     */
    private static final class ZeroGaussianRandom extends Random {

        /**
         * Version of the serialized form of this class.
         */
        private static final long serialVersionUID = 1L;

        /**
         * Whether the first Gaussian value has already been returned.
         */
        private boolean used;

        /**
         * Constructor.
         */
        private ZeroGaussianRandom() {
            super(SEED);
        }

        /**
         * Returns zero the first time and a regular Gaussian value afterwards.
         *
         * @return zero or a Gaussian value.
         */
        @Override
        public synchronized double nextGaussian() {
            if (used) {
                return super.nextGaussian();
            }
            used = true;
            return 0.0;
        }
    }
}
