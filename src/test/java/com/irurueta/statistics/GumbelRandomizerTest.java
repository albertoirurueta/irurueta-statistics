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
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
 * Tests {@link GumbelRandomizer}.
 */
class GumbelRandomizerTest {

    /**
     * Seed used by the random instances of the tests comparing requests receiving a distribution.
     */
    private static final long DISTRIBUTION_SEED = 42L;

    /**
     * First parameter of the distribution provided to the randomizer.
     */
    private static final double DIST_MU = 2.5;

    /**
     * Second parameter of the distribution provided to the randomizer.
     */
    private static final double DIST_BETA = 0.75;

    /**
     * Value replacing the first parameter after a distribution has been used.
     */
    private static final double OTHER_MU = -4.0;

    /**
     * Value replacing the second parameter after a distribution has been used.
     */
    private static final double OTHER_BETA = 4.0;

    /**
     * Probability of the median, used to obtain the threshold of the boolean requests.
     */
    private static final double MEDIAN_PROBABILITY = 0.5;

    /**
     * Length of the arrays filled by the tests using a distribution.
     */
    private static final int FILL_LENGTH = 10;

    /**
     * Seed used by the random instances.
     */
    private static final long SEED = 1L;

    /**
     * Number of values drawn when checking sequences and ranges.
     */
    private static final int DRAWS = 10000;

    /**
     * Location parameter different from the default one.
     */
    private static final double MU = 1.0;

    /**
     * Scale parameter different from the default one.
     */
    private static final double BETA = 2.0;

    /**
     * Uniform value returned by the fixed random instance.
     */
    private static final double UNIFORM = 0.25;

    /**
     * The empty constructor uses default parameters.
     */
    @Test
    void constructor_whenNoArguments_usesDefaultParameters() {
        final var randomizer = new GumbelRandomizer();

        assertEquals(GumbelRandomizer.DEFAULT_MU, randomizer.getMu());
        assertEquals(GumbelRandomizer.DEFAULT_BETA, randomizer.getBeta());
    }

    /**
     * The constructor receiving parameters keeps them.
     */
    @Test
    void constructor_whenParametersProvided_keepsThem() {
        final var randomizer = new GumbelRandomizer(MU, BETA);

        assertEquals(MU, randomizer.getMu());
        assertEquals(BETA, randomizer.getBeta());
    }

    /**
     * The constructor receiving a random instance uses it with default parameters.
     */
    @Test
    void constructor_whenRandomProvided_usesItWithDefaultParameters() {
        final var random = new Random(SEED);

        final var randomizer = new GumbelRandomizer(random);

        assertEquals(GumbelRandomizer.DEFAULT_MU, randomizer.getMu());
        assertEquals(GumbelRandomizer.DEFAULT_BETA, randomizer.getBeta());
        assertEquals(random, randomizer.getInternalRandom());
    }

    /**
     * The constructor receiving a random instance and parameters keeps all of them.
     */
    @Test
    void constructor_whenRandomAndParametersProvided_keepsThem() {
        final var random = new Random(SEED);

        final var randomizer = new GumbelRandomizer(random, MU, BETA);

        assertEquals(MU, randomizer.getMu());
        assertEquals(BETA, randomizer.getBeta());
        assertEquals(random, randomizer.getInternalRandom());
    }

    /**
     * A null random instance is rejected.
     */
    @Test
    void constructor_whenRandomIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new GumbelRandomizer((Random) null));
        assertThrows(NullPointerException.class, () -> new GumbelRandomizer(null, MU, BETA));
    }

    /**
     * Invalid parameters are rejected by constructors.
     *
     * @param mu   location parameter.
     * @param beta scale parameter.
     */
    @ParameterizedTest
    @CsvSource({"NaN,1", "Infinity,1", "0,0", "0,-1", "0,NaN", "0,Infinity"})
    void constructor_whenParametersAreInvalid_throwsIllegalArgumentException(final double mu, final double beta) {
        final var random = new Random(SEED);

        assertThrows(IllegalArgumentException.class, () -> new GumbelRandomizer(mu, beta));
        assertThrows(IllegalArgumentException.class, () -> new GumbelRandomizer(random, mu, beta));
    }

    /**
     * A valid location parameter is stored.
     */
    @Test
    void setMu_whenValueIsValid_updatesIt() {
        final var randomizer = new GumbelRandomizer();

        randomizer.setMu(MU);

        assertEquals(MU, randomizer.getMu());
    }

    /**
     * An invalid location parameter is rejected and the previous one is kept.
     *
     * @param mu location parameter.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void setMu_whenValueIsInvalid_throwsIllegalArgumentException(final double mu) {
        final var randomizer = new GumbelRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.setMu(mu));
        assertEquals(GumbelRandomizer.DEFAULT_MU, randomizer.getMu());
    }

    /**
     * A valid scale parameter is stored.
     */
    @Test
    void setBeta_whenValueIsValid_updatesIt() {
        final var randomizer = new GumbelRandomizer();

        randomizer.setBeta(BETA);

        assertEquals(BETA, randomizer.getBeta());
    }

    /**
     * An invalid scale parameter is rejected and the previous one is kept.
     *
     * @param beta scale parameter.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void setBeta_whenValueIsInvalid_throwsIllegalArgumentException(final double beta) {
        final var randomizer = new GumbelRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.setBeta(beta));
        assertEquals(GumbelRandomizer.DEFAULT_BETA, randomizer.getBeta());
    }

    /**
     * The type is the Gumbel one.
     */
    @Test
    void getType_whenCalled_returnsGumbelType() {
        assertEquals(RandomizerType.GUMBEL_RANDOMIZER, new GumbelRandomizer().getType());
    }

    /**
     * A generated value is the inverse cumulative distribution function of a uniform value, skipping zeros.
     */
    @Test
    void nextDouble_whenRandomReturnsZero_transformsNextUniformValue() {
        final var randomizer = new GumbelRandomizer(new ZeroFirstRandom(), MU, BETA);

        assertEquals(GumbelDist.invcdf(UNIFORM, MU, BETA), randomizer.nextDouble());
    }

    /**
     * Instances having the same seed generate the same sequence.
     */
    @Test
    void nextDouble_whenSeedIsTheSame_returnsSameSequence() {
        final var first = new GumbelRandomizer(new Random(SEED), MU, BETA);
        final var second = new GumbelRandomizer(new Random(SEED), MU, BETA);

        assertArrayEquals(first.nextDoubles(DRAWS), second.nextDoubles(DRAWS));
    }

    /**
     * Generated values are finite, hence inside the support.
     */
    @Test
    void nextDouble_whenDefaultParameters_returnsValuesInsideSupport() {
        final var randomizer = new GumbelRandomizer(new Random(SEED));

        for (final var value : randomizer.nextDoubles(DRAWS)) {
            assertTrue(Double.isFinite(value));
        }
    }

    /**
     * Generated values follow the Gumbel distribution.
     *
     * @param mu   location parameter.
     * @param beta scale parameter.
     * @throws MaxIterationsExceededException if the cumulative distribution function cannot be computed.
     */
    @ParameterizedTest
    @CsvSource({"0,1", "1,2"})
    void nextDouble_whenParametersProvided_followsGumbelDistribution(final double mu, final double beta)
            throws MaxIterationsExceededException {
        final var randomizer = new GumbelRandomizer(new Random(SEED), mu, beta);

        RandomizerTestHelper.assertFollows(randomizer, new GumbelDist(mu, beta));
    }

    /**
     * The constructor receiving a distribution uses its parameters.
     */
    @Test
    void constructor_whenDistributionProvided_usesItsParameters() {
        final var randomizer = new GumbelRandomizer(createDistribution());

        assertEquals(DIST_MU, randomizer.getMu());
        assertEquals(DIST_BETA, randomizer.getBeta());
        assertNotNull(randomizer.getInternalRandom());
    }

    /**
     * The provided random is kept along with the parameters of the provided distribution.
     */
    @Test
    void constructor_whenRandomAndDistributionProvided_usesThem() {
        final var random = new Random(SEED);

        final var randomizer = new GumbelRandomizer(random, createDistribution());

        assertSame(random, randomizer.getInternalRandom());
        assertEquals(DIST_MU, randomizer.getMu());
        assertEquals(DIST_BETA, randomizer.getBeta());
    }

    /**
     * Modifying the distribution provided to the constructor does not change the randomizer.
     */
    @Test
    void constructor_whenDistributionModifiedAfterwards_keepsParameters() {
        final var distribution = createDistribution();
        final var randomizer = new GumbelRandomizer(distribution);

        distribution.setMu(OTHER_MU);
        distribution.setBeta(OTHER_BETA);

        assertEquals(DIST_MU, randomizer.getMu());
        assertEquals(DIST_BETA, randomizer.getBeta());
    }

    /**
     * Modifying the randomizer does not change the distribution provided to the constructor.
     */
    @Test
    void constructor_whenRandomizerModifiedAfterwards_keepsDistribution() {
        final var distribution = createDistribution();
        final var randomizer = new GumbelRandomizer(distribution);

        randomizer.setMu(OTHER_MU);
        randomizer.setBeta(OTHER_BETA);

        assertEquals(DIST_MU, distribution.getMu());
        assertEquals(DIST_BETA, distribution.getBeta());
    }

    /**
     * A null distribution is rejected by both constructors.
     */
    @Test
    void constructor_whenDistributionIsNull_throwsNullPointerException() {
        final var random = new Random(SEED);

        assertThrows(NullPointerException.class, () -> new GumbelRandomizer((GumbelDist) null));
        assertThrows(NullPointerException.class, () -> new GumbelRandomizer(random, (GumbelDist) null));
    }

    /**
     * A null random is rejected even if the distribution is valid.
     */
    @Test
    void constructor_whenRandomIsNullAndDistributionProvided_throwsNullPointerException() {
        final var distribution = createDistribution();

        assertThrows(NullPointerException.class, () -> new GumbelRandomizer(null, distribution));
    }

    /**
     * Setting a distribution replaces every parameter.
     */
    @Test
    void setDistribution_whenValid_replacesParameters() {
        final var randomizer = new GumbelRandomizer();

        randomizer.setDistribution(createDistribution());

        assertEquals(DIST_MU, randomizer.getMu());
        assertEquals(DIST_BETA, randomizer.getBeta());
    }

    /**
     * Modifying the distribution after setting it does not change the randomizer.
     */
    @Test
    void setDistribution_whenDistributionModifiedAfterwards_keepsParameters() {
        final var randomizer = new GumbelRandomizer();
        final var distribution = createDistribution();
        randomizer.setDistribution(distribution);

        distribution.setMu(OTHER_MU);
        distribution.setBeta(OTHER_BETA);

        assertEquals(DIST_MU, randomizer.getMu());
        assertEquals(DIST_BETA, randomizer.getBeta());
    }

    /**
     * Modifying the randomizer does not change the distribution that was set.
     */
    @Test
    void setDistribution_whenRandomizerModifiedAfterwards_keepsDistribution() {
        final var randomizer = new GumbelRandomizer();
        final var distribution = createDistribution();
        randomizer.setDistribution(distribution);

        randomizer.setMu(OTHER_MU);
        randomizer.setBeta(OTHER_BETA);

        assertEquals(DIST_MU, distribution.getMu());
        assertEquals(DIST_BETA, distribution.getBeta());
    }

    /**
     * A null distribution is rejected by the setter and the previous parameters are kept.
     */
    @Test
    void setDistribution_whenNull_throwsNullPointerException() {
        final var randomizer = new GumbelRandomizer(DIST_MU, DIST_BETA);

        assertThrows(NullPointerException.class, () -> randomizer.setDistribution(null));
        assertEquals(DIST_MU, randomizer.getMu());
        assertEquals(DIST_BETA, randomizer.getBeta());
    }

    /**
     * The returned distribution holds the parameters of the randomizer.
     */
    @Test
    void getDistribution_whenCalled_returnsParameters() {
        final var randomizer = new GumbelRandomizer(DIST_MU, DIST_BETA);

        final var distribution = randomizer.getDistribution();

        assertEquals(DIST_MU, distribution.getMu());
        assertEquals(DIST_BETA, distribution.getBeta());
    }

    /**
     * Modifying the returned distribution does not change the randomizer.
     */
    @Test
    void getDistribution_whenReturnedInstanceModified_keepsParameters() {
        final var randomizer = new GumbelRandomizer(DIST_MU, DIST_BETA);
        final var distribution = randomizer.getDistribution();

        distribution.setMu(OTHER_MU);
        distribution.setBeta(OTHER_BETA);

        assertEquals(DIST_MU, randomizer.getMu());
        assertEquals(DIST_BETA, randomizer.getBeta());
    }

    /**
     * Modifying the randomizer does not change a previously returned distribution.
     */
    @Test
    void getDistribution_whenRandomizerModifiedAfterwards_keepsReturnedInstance() {
        final var randomizer = new GumbelRandomizer(DIST_MU, DIST_BETA);
        final var distribution = randomizer.getDistribution();

        randomizer.setMu(OTHER_MU);
        randomizer.setBeta(OTHER_BETA);

        assertEquals(DIST_MU, distribution.getMu());
        assertEquals(DIST_BETA, distribution.getBeta());
    }

    /**
     * A new distribution instance is returned on each call.
     */
    @Test
    void getDistribution_whenCalledTwice_returnsNewInstances() {
        final var randomizer = new GumbelRandomizer();

        assertNotSame(randomizer.getDistribution(), randomizer.getDistribution());
    }

    /**
     * Requests receiving a distribution give the values of a randomizer configured with it.
     */
    @Test
    void nextDouble_whenDistributionProvided_returnsValuesOfConfiguredRandomizer() {
        final var distribution = createDistribution();
        final var randomizer = new GumbelRandomizer(new Random(DISTRIBUTION_SEED));
        final var configured = new GumbelRandomizer(new Random(DISTRIBUTION_SEED), DIST_MU, DIST_BETA);

        RandomizerTestHelper.assertSameValues(randomizer, distribution, configured,
                distribution.invcdf(MEDIAN_PROBABILITY));
    }

    /**
     * A request receiving a distribution does not change the parameters.
     */
    @Test
    void nextDouble_whenDistributionProvided_keepsParameters() {
        final var randomizer = new GumbelRandomizer(new Random(SEED));

        randomizer.nextDouble(createDistribution());

        assertEquals(GumbelRandomizer.DEFAULT_MU, randomizer.getMu());
        assertEquals(GumbelRandomizer.DEFAULT_BETA, randomizer.getBeta());
    }

    /**
     * Filling an array from a distribution does not change the parameters.
     */
    @Test
    void fill_whenDistributionProvided_keepsParameters() {
        final var randomizer = new GumbelRandomizer(new Random(SEED));

        randomizer.fill(new double[FILL_LENGTH], createDistribution());

        assertEquals(GumbelRandomizer.DEFAULT_MU, randomizer.getMu());
        assertEquals(GumbelRandomizer.DEFAULT_BETA, randomizer.getBeta());
    }

    /**
     * Every request rejects a null distribution.
     */
    @Test
    void nextDouble_whenDistributionIsNull_throwsNullPointerException() {
        RandomizerTestHelper.assertRejectsNullDistribution(new GumbelRandomizer(new Random(SEED)));
    }

    /**
     * Array requests receiving a distribution reject invalid lengths.
     */
    @Test
    void nextDoubles_whenDistributionProvidedAndLengthIsInvalid_throwsIllegalArgumentException() {
        RandomizerTestHelper.assertRejectsInvalidLength(new GumbelRandomizer(new Random(SEED)),
                createDistribution());
    }

    /**
     * Creates a distribution whose parameters differ from the default ones.
     *
     * @return a new distribution.
     */
    private GumbelDist createDistribution() {
        return new GumbelDist(DIST_MU, DIST_BETA);
    }

    /**
     * Random instance returning a zero followed by a fixed uniform value.
     */
    private static final class ZeroFirstRandom extends Random {

        /**
         * Version of the serialized form of this class.
         */
        private static final long serialVersionUID = 1L;

        /**
         * Indicates whether zero has already been returned.
         */
        private boolean zeroReturned;

        /**
         * Returns zero the first time and {@code UNIFORM} afterwards.
         *
         * @return the fixed value.
         */
        @Override
        public double nextDouble() {
            if (zeroReturned) {
                return UNIFORM;
            }
            zeroReturned = true;
            return 0.0;
        }
    }
}
