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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests {@link LogisticRandomizer}.
 */
class LogisticRandomizerTest {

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
    private static final double DIST_SIG = 0.75;

    /**
     * Value replacing the first parameter after a distribution has been used.
     */
    private static final double OTHER_MU = -4.0;

    /**
     * Value replacing the second parameter after a distribution has been used.
     */
    private static final double OTHER_SIG = 4.0;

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
     * Non default mean.
     */
    private static final double MU = 5.0;

    /**
     * Non default standard deviation.
     */
    private static final double SIG = 3.0;

    /**
     * Number of values drawn by the tests.
     */
    private static final int LENGTH = 10000;

    /**
     * Default parameters are used when none are provided.
     */
    @Test
    void constructor_whenNoArguments_usesDefaultParameters() {
        final var randomizer = new LogisticRandomizer();

        assertEquals(LogisticRandomizer.DEFAULT_MU, randomizer.getMu());
        assertEquals(LogisticRandomizer.DEFAULT_SIG, randomizer.getSig());
        assertNotNull(randomizer.getInternalRandom());
    }

    /**
     * Provided parameters are kept.
     */
    @Test
    void constructor_whenParametersProvided_keepsThem() {
        final var randomizer = new LogisticRandomizer(MU, SIG);

        assertEquals(MU, randomizer.getMu());
        assertEquals(SIG, randomizer.getSig());
        assertNotNull(randomizer.getInternalRandom());
    }

    /**
     * The provided random is used with default parameters.
     */
    @Test
    void constructor_whenRandomProvided_usesItWithDefaultParameters() {
        final var random = new Random(SEED);

        final var randomizer = new LogisticRandomizer(random);

        assertSame(random, randomizer.getInternalRandom());
        assertEquals(LogisticRandomizer.DEFAULT_MU, randomizer.getMu());
        assertEquals(LogisticRandomizer.DEFAULT_SIG, randomizer.getSig());
    }

    /**
     * The provided random and parameters are kept.
     */
    @Test
    void constructor_whenRandomAndParametersProvided_keepsThem() {
        final var random = new Random(SEED);

        final var randomizer = new LogisticRandomizer(random, MU, SIG);

        assertSame(random, randomizer.getInternalRandom());
        assertEquals(MU, randomizer.getMu());
        assertEquals(SIG, randomizer.getSig());
    }

    /**
     * A null internal random is rejected.
     */
    @Test
    void constructor_whenRandomIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new LogisticRandomizer((Random) null));
        assertThrows(NullPointerException.class, () -> new LogisticRandomizer(null, MU, SIG));
    }

    /**
     * A mean that is not finite is rejected.
     *
     * @param mu invalid mean.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void constructor_whenMuIsNotFinite_throwsIllegalArgumentException(final double mu) {
        assertThrows(IllegalArgumentException.class, () -> new LogisticRandomizer(mu, SIG));
        assertThrows(IllegalArgumentException.class, () -> new LogisticRandomizer(new Random(SEED), mu, SIG));
    }

    /**
     * A standard deviation that is not finite and positive is rejected.
     *
     * @param sig invalid standard deviation.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenSigIsInvalid_throwsIllegalArgumentException(final double sig) {
        assertThrows(IllegalArgumentException.class, () -> new LogisticRandomizer(MU, sig));
        assertThrows(IllegalArgumentException.class, () -> new LogisticRandomizer(new Random(SEED), MU, sig));
    }

    /**
     * A valid mean is set.
     */
    @Test
    void setMu_whenValid_setsValue() {
        final var randomizer = new LogisticRandomizer();

        randomizer.setMu(MU);

        assertEquals(MU, randomizer.getMu());
    }

    /**
     * An invalid mean is rejected and the previous one is kept.
     */
    @Test
    void setMu_whenNotFinite_throwsIllegalArgumentException() {
        final var randomizer = new LogisticRandomizer(MU, SIG);

        assertThrows(IllegalArgumentException.class, () -> randomizer.setMu(Double.NaN));
        assertEquals(MU, randomizer.getMu());
    }

    /**
     * A valid standard deviation is set.
     */
    @Test
    void setSig_whenValid_setsValue() {
        final var randomizer = new LogisticRandomizer();

        randomizer.setSig(SIG);

        assertEquals(SIG, randomizer.getSig());
    }

    /**
     * An invalid standard deviation is rejected and the previous one is kept.
     */
    @Test
    void setSig_whenNotPositive_throwsIllegalArgumentException() {
        final var randomizer = new LogisticRandomizer(MU, SIG);

        assertThrows(IllegalArgumentException.class, () -> randomizer.setSig(0.0));
        assertEquals(SIG, randomizer.getSig());
    }

    /**
     * The type is the logistic one.
     */
    @Test
    void getType_whenCalled_returnsLogisticType() {
        assertEquals(RandomizerType.LOGISTIC_RANDOMIZER, new LogisticRandomizer().getType());
    }

    /**
     * The same seed gives the same sequence.
     */
    @Test
    void nextDouble_whenSameSeed_returnsSameSequence() {
        final var first = new LogisticRandomizer(new Random(SEED), MU, SIG);
        final var second = new LogisticRandomizer(new Random(SEED), MU, SIG);

        assertArrayEquals(first.nextDoubles(LENGTH), second.nextDoubles(LENGTH));
    }

    /**
     * Every value belongs to the real line.
     */
    @Test
    void nextDouble_whenDefaultParameters_returnsFiniteValues() {
        final var randomizer = new LogisticRandomizer(new Random(SEED));

        for (final var value : randomizer.nextDoubles(LENGTH)) {
            assertTrue(Double.isFinite(value));
        }
    }

    /**
     * Extremely large parameters never give NaN.
     */
    @Test
    void nextDouble_whenParametersAreHuge_neverReturnsNaN() {
        final var randomizer = new LogisticRandomizer(new Random(SEED), Double.MAX_VALUE, Double.MAX_VALUE);

        for (final var value : randomizer.nextDoubles(LENGTH)) {
            assertFalse(Double.isNaN(value));
        }
    }

    /**
     * A zero returned by the internal random is skipped, so that the median is generated from the next value.
     */
    @Test
    void nextDouble_whenInternalRandomReturnsZero_skipsIt() {
        final var randomizer = new LogisticRandomizer(new ZeroThenHalfRandom(), MU, SIG);

        assertEquals(MU, randomizer.nextDouble());
    }

    /**
     * Values follow the standard logistic distribution by default.
     *
     * @throws MaxIterationsExceededException if the cumulative distribution function cannot be computed.
     */
    @Test
    void nextDouble_whenDefaultParameters_followsDistribution() throws MaxIterationsExceededException {
        RandomizerTestHelper.assertFollows(new LogisticRandomizer(new Random(SEED)),
                new LogisticDist(LogisticRandomizer.DEFAULT_MU, LogisticRandomizer.DEFAULT_SIG));
    }

    /**
     * Values follow the logistic distribution having the provided parameters.
     *
     * @throws MaxIterationsExceededException if the cumulative distribution function cannot be computed.
     */
    @Test
    void nextDouble_whenParametersProvided_followsDistribution() throws MaxIterationsExceededException {
        RandomizerTestHelper.assertFollows(new LogisticRandomizer(new Random(SEED), MU, SIG),
                new LogisticDist(MU, SIG));
    }

    /**
     * The constructor receiving a distribution uses its parameters.
     */
    @Test
    void constructor_whenDistributionProvided_usesItsParameters() {
        final var randomizer = new LogisticRandomizer(createDistribution());

        assertEquals(DIST_MU, randomizer.getMu());
        assertEquals(DIST_SIG, randomizer.getSig());
        assertNotNull(randomizer.getInternalRandom());
    }

    /**
     * The provided random is kept along with the parameters of the provided distribution.
     */
    @Test
    void constructor_whenRandomAndDistributionProvided_usesThem() {
        final var random = new Random(SEED);

        final var randomizer = new LogisticRandomizer(random, createDistribution());

        assertSame(random, randomizer.getInternalRandom());
        assertEquals(DIST_MU, randomizer.getMu());
        assertEquals(DIST_SIG, randomizer.getSig());
    }

    /**
     * Modifying the distribution provided to the constructor does not change the randomizer.
     */
    @Test
    void constructor_whenDistributionModifiedAfterwards_keepsParameters() {
        final var distribution = createDistribution();
        final var randomizer = new LogisticRandomizer(distribution);

        distribution.setMu(OTHER_MU);
        distribution.setSig(OTHER_SIG);

        assertEquals(DIST_MU, randomizer.getMu());
        assertEquals(DIST_SIG, randomizer.getSig());
    }

    /**
     * Modifying the randomizer does not change the distribution provided to the constructor.
     */
    @Test
    void constructor_whenRandomizerModifiedAfterwards_keepsDistribution() {
        final var distribution = createDistribution();
        final var randomizer = new LogisticRandomizer(distribution);

        randomizer.setMu(OTHER_MU);
        randomizer.setSig(OTHER_SIG);

        assertEquals(DIST_MU, distribution.getMu());
        assertEquals(DIST_SIG, distribution.getSig());
    }

    /**
     * A null distribution is rejected by both constructors.
     */
    @Test
    void constructor_whenDistributionIsNull_throwsNullPointerException() {
        final var random = new Random(SEED);

        assertThrows(NullPointerException.class, () -> new LogisticRandomizer((LogisticDist) null));
        assertThrows(NullPointerException.class, () -> new LogisticRandomizer(random, (LogisticDist) null));
    }

    /**
     * A null random is rejected even if the distribution is valid.
     */
    @Test
    void constructor_whenRandomIsNullAndDistributionProvided_throwsNullPointerException() {
        final var distribution = createDistribution();

        assertThrows(NullPointerException.class, () -> new LogisticRandomizer(null, distribution));
    }

    /**
     * Setting a distribution replaces every parameter.
     */
    @Test
    void setDistribution_whenValid_replacesParameters() {
        final var randomizer = new LogisticRandomizer();

        randomizer.setDistribution(createDistribution());

        assertEquals(DIST_MU, randomizer.getMu());
        assertEquals(DIST_SIG, randomizer.getSig());
    }

    /**
     * Modifying the distribution after setting it does not change the randomizer.
     */
    @Test
    void setDistribution_whenDistributionModifiedAfterwards_keepsParameters() {
        final var randomizer = new LogisticRandomizer();
        final var distribution = createDistribution();
        randomizer.setDistribution(distribution);

        distribution.setMu(OTHER_MU);
        distribution.setSig(OTHER_SIG);

        assertEquals(DIST_MU, randomizer.getMu());
        assertEquals(DIST_SIG, randomizer.getSig());
    }

    /**
     * Modifying the randomizer does not change the distribution that was set.
     */
    @Test
    void setDistribution_whenRandomizerModifiedAfterwards_keepsDistribution() {
        final var randomizer = new LogisticRandomizer();
        final var distribution = createDistribution();
        randomizer.setDistribution(distribution);

        randomizer.setMu(OTHER_MU);
        randomizer.setSig(OTHER_SIG);

        assertEquals(DIST_MU, distribution.getMu());
        assertEquals(DIST_SIG, distribution.getSig());
    }

    /**
     * A null distribution is rejected by the setter and the previous parameters are kept.
     */
    @Test
    void setDistribution_whenNull_throwsNullPointerException() {
        final var randomizer = new LogisticRandomizer(DIST_MU, DIST_SIG);

        assertThrows(NullPointerException.class, () -> randomizer.setDistribution(null));
        assertEquals(DIST_MU, randomizer.getMu());
        assertEquals(DIST_SIG, randomizer.getSig());
    }

    /**
     * The returned distribution holds the parameters of the randomizer.
     */
    @Test
    void getDistribution_whenCalled_returnsParameters() {
        final var randomizer = new LogisticRandomizer(DIST_MU, DIST_SIG);

        final var distribution = randomizer.getDistribution();

        assertEquals(DIST_MU, distribution.getMu());
        assertEquals(DIST_SIG, distribution.getSig());
    }

    /**
     * Modifying the returned distribution does not change the randomizer.
     */
    @Test
    void getDistribution_whenReturnedInstanceModified_keepsParameters() {
        final var randomizer = new LogisticRandomizer(DIST_MU, DIST_SIG);
        final var distribution = randomizer.getDistribution();

        distribution.setMu(OTHER_MU);
        distribution.setSig(OTHER_SIG);

        assertEquals(DIST_MU, randomizer.getMu());
        assertEquals(DIST_SIG, randomizer.getSig());
    }

    /**
     * Modifying the randomizer does not change a previously returned distribution.
     */
    @Test
    void getDistribution_whenRandomizerModifiedAfterwards_keepsReturnedInstance() {
        final var randomizer = new LogisticRandomizer(DIST_MU, DIST_SIG);
        final var distribution = randomizer.getDistribution();

        randomizer.setMu(OTHER_MU);
        randomizer.setSig(OTHER_SIG);

        assertEquals(DIST_MU, distribution.getMu());
        assertEquals(DIST_SIG, distribution.getSig());
    }

    /**
     * A new distribution instance is returned on each call.
     */
    @Test
    void getDistribution_whenCalledTwice_returnsNewInstances() {
        final var randomizer = new LogisticRandomizer();

        assertNotSame(randomizer.getDistribution(), randomizer.getDistribution());
    }

    /**
     * Requests receiving a distribution give the values of a randomizer configured with it.
     */
    @Test
    void nextDouble_whenDistributionProvided_returnsValuesOfConfiguredRandomizer() {
        final var distribution = createDistribution();
        final var randomizer = new LogisticRandomizer(new Random(DISTRIBUTION_SEED));
        final var configured = new LogisticRandomizer(new Random(DISTRIBUTION_SEED), DIST_MU, DIST_SIG);

        RandomizerTestHelper.assertSameValues(randomizer, distribution, configured,
                distribution.invcdf(MEDIAN_PROBABILITY));
    }

    /**
     * A request receiving a distribution does not change the parameters.
     */
    @Test
    void nextDouble_whenDistributionProvided_keepsParameters() {
        final var randomizer = new LogisticRandomizer(new Random(SEED));

        randomizer.nextDouble(createDistribution());

        assertEquals(LogisticRandomizer.DEFAULT_MU, randomizer.getMu());
        assertEquals(LogisticRandomizer.DEFAULT_SIG, randomizer.getSig());
    }

    /**
     * Filling an array from a distribution does not change the parameters.
     */
    @Test
    void fill_whenDistributionProvided_keepsParameters() {
        final var randomizer = new LogisticRandomizer(new Random(SEED));

        randomizer.fill(new double[FILL_LENGTH], createDistribution());

        assertEquals(LogisticRandomizer.DEFAULT_MU, randomizer.getMu());
        assertEquals(LogisticRandomizer.DEFAULT_SIG, randomizer.getSig());
    }

    /**
     * Every request rejects a null distribution.
     */
    @Test
    void nextDouble_whenDistributionIsNull_throwsNullPointerException() {
        RandomizerTestHelper.assertRejectsNullDistribution(new LogisticRandomizer(new Random(SEED)));
    }

    /**
     * Array requests receiving a distribution reject invalid lengths.
     */
    @Test
    void nextDoubles_whenDistributionProvidedAndLengthIsInvalid_throwsIllegalArgumentException() {
        RandomizerTestHelper.assertRejectsInvalidLength(new LogisticRandomizer(new Random(SEED)),
                createDistribution());
    }

    /**
     * Creates a distribution whose parameters differ from the default ones.
     *
     * @return a new distribution.
     */
    private LogisticDist createDistribution() {
        return new LogisticDist(DIST_MU, DIST_SIG);
    }

    /**
     * Random whose first double value is zero and the following ones are one half.
     */
    private static final class ZeroThenHalfRandom extends Random {

        /**
         * Version of the serialized form of this class.
         */
        private static final long serialVersionUID = 1L;

        /**
         * Whether the zero has already been returned.
         */
        private boolean zeroReturned;

        @Override
        public double nextDouble() {
            final var value = zeroReturned ? 0.5 : 0.0;
            zeroReturned = true;
            return value;
        }
    }
}
