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

import java.util.Arrays;
import java.util.Random;
import org.junit.jupiter.api.Test;

/**
 * Tests {@link CauchyRandomizer}.
 */
class CauchyRandomizerTest {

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
     * Location used by the tests having non default parameters.
     */
    private static final double MU = -3.0;

    /**
     * Scale used by the tests having non default parameters.
     */
    private static final double SIG = 2.0;

    /**
     * Number of values drawn by the sequence and support tests.
     */
    private static final int LENGTH = 1000;

    /**
     * Smallest non zero uniform value that {@link Random#nextDouble()} can return.
     */
    private static final double SMALLEST_UNIFORM = 0x1.0p-53;

    /**
     * The default constructor uses the default parameters.
     */
    @Test
    void constructor_whenNoArguments_usesDefaultParameters() {
        final var randomizer = new CauchyRandomizer();

        assertEquals(CauchyRandomizer.DEFAULT_MU, randomizer.getMu());
        assertEquals(CauchyRandomizer.DEFAULT_SIG, randomizer.getSig());
    }

    /**
     * The provided parameters are kept.
     */
    @Test
    void constructor_whenParametersProvided_usesThem() {
        final var randomizer = new CauchyRandomizer(MU, SIG);

        assertEquals(MU, randomizer.getMu());
        assertEquals(SIG, randomizer.getSig());
    }

    /**
     * A constructor receiving only a random uses the default parameters.
     */
    @Test
    void constructor_whenRandomProvided_usesDefaultParameters() {
        final var randomizer = new CauchyRandomizer(new Random(SEED));

        assertEquals(CauchyRandomizer.DEFAULT_MU, randomizer.getMu());
        assertEquals(CauchyRandomizer.DEFAULT_SIG, randomizer.getSig());
    }

    /**
     * A constructor receiving a random and parameters keeps the latter.
     */
    @Test
    void constructor_whenRandomAndParametersProvided_usesThem() {
        final var randomizer = new CauchyRandomizer(new Random(SEED), MU, SIG);

        assertEquals(MU, randomizer.getMu());
        assertEquals(SIG, randomizer.getSig());
    }

    /**
     * A null internal random is rejected.
     */
    @Test
    void constructor_whenRandomIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new CauchyRandomizer((Random) null));
        assertThrows(NullPointerException.class, () -> new CauchyRandomizer(null, MU, SIG));
    }

    /**
     * Invalid parameters are rejected.
     */
    @Test
    void constructor_whenParametersAreInvalid_throwsIllegalArgumentException() {
        final var random = new Random(SEED);

        assertThrows(IllegalArgumentException.class, () -> new CauchyRandomizer(Double.NaN, SIG));
        assertThrows(IllegalArgumentException.class, () -> new CauchyRandomizer(MU, 0.0));
        assertThrows(IllegalArgumentException.class,
                () -> new CauchyRandomizer(random, Double.POSITIVE_INFINITY, SIG));
        assertThrows(IllegalArgumentException.class, () -> new CauchyRandomizer(random, MU, -SIG));
    }

    /**
     * A finite location is kept.
     */
    @Test
    void setMu_whenValueIsValid_setsValue() {
        final var randomizer = new CauchyRandomizer();

        randomizer.setMu(MU);

        assertEquals(MU, randomizer.getMu());
    }

    /**
     * A non finite location is rejected and the previous value is kept.
     */
    @Test
    void setMu_whenValueIsNotFinite_throwsIllegalArgumentException() {
        final var randomizer = new CauchyRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.setMu(Double.NaN));

        assertEquals(CauchyRandomizer.DEFAULT_MU, randomizer.getMu());
    }

    /**
     * A positive scale is kept.
     */
    @Test
    void setSig_whenValueIsValid_setsValue() {
        final var randomizer = new CauchyRandomizer();

        randomizer.setSig(SIG);

        assertEquals(SIG, randomizer.getSig());
    }

    /**
     * A scale that is not positive is rejected and the previous value is kept.
     */
    @Test
    void setSig_whenValueIsNotPositive_throwsIllegalArgumentException() {
        final var randomizer = new CauchyRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.setSig(0.0));

        assertEquals(CauchyRandomizer.DEFAULT_SIG, randomizer.getSig());
    }

    /**
     * The type is the Cauchy one.
     */
    @Test
    void getType_whenCalled_returnsCauchyType() {
        assertEquals(RandomizerType.CAUCHY_RANDOMIZER, new CauchyRandomizer().getType());
    }

    /**
     * Randomizers with equally seeded randoms generate the same values.
     */
    @Test
    void nextDouble_whenSameSeed_returnsSameSequence() {
        final var first = new CauchyRandomizer(new Random(SEED));
        final var second = new CauchyRandomizer(new Random(SEED));

        assertArrayEquals(first.nextDoubles(LENGTH), second.nextDoubles(LENGTH));
    }

    /**
     * Values are finite real numbers.
     */
    @Test
    void nextDouble_whenDefaultParameters_returnsFiniteValues() {
        final var values = new CauchyRandomizer(new Random(SEED)).nextDoubles(LENGTH);

        assertFalse(Arrays.stream(values).anyMatch(value -> !Double.isFinite(value)));
    }

    /**
     * A zero returned by the internal random is discarded, so that the next value is used.
     */
    @Test
    void nextDouble_whenInternalRandomReturnsZero_skipsIt() {
        final var randomizer = new CauchyRandomizer(new SequenceRandom(0.0, 0.5), MU, SIG);

        assertEquals(MU, randomizer.nextDouble());
    }

    /**
     * A value that does not fit in a double is infinite.
     */
    @Test
    void nextDouble_whenValueOverflows_returnsInfinity() {
        final var randomizer = new CauchyRandomizer(new SequenceRandom(SMALLEST_UNIFORM), 0.0, Double.MAX_VALUE);

        assertEquals(Double.NEGATIVE_INFINITY, randomizer.nextDouble());
    }

    /**
     * Values with the default parameters follow the Cauchy distribution.
     *
     * @throws MaxIterationsExceededException if the cumulative distribution function cannot be computed.
     */
    @Test
    void nextDouble_whenDefaultParameters_followsDistribution() throws MaxIterationsExceededException {
        RandomizerTestHelper.assertFollows(new CauchyRandomizer(new Random(SEED)),
                new CauchyDist(CauchyRandomizer.DEFAULT_MU, CauchyRandomizer.DEFAULT_SIG));
    }

    /**
     * Values with other parameters follow the Cauchy distribution.
     *
     * @throws MaxIterationsExceededException if the cumulative distribution function cannot be computed.
     */
    @Test
    void nextDouble_whenOtherParameters_followsDistribution() throws MaxIterationsExceededException {
        RandomizerTestHelper.assertFollows(new CauchyRandomizer(new Random(SEED), MU, SIG),
                new CauchyDist(MU, SIG));
    }

    /**
     * The constructor receiving a distribution uses its parameters.
     */
    @Test
    void constructor_whenDistributionProvided_usesItsParameters() {
        final var randomizer = new CauchyRandomizer(createDistribution());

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

        final var randomizer = new CauchyRandomizer(random, createDistribution());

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
        final var randomizer = new CauchyRandomizer(distribution);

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
        final var randomizer = new CauchyRandomizer(distribution);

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

        assertThrows(NullPointerException.class, () -> new CauchyRandomizer((CauchyDist) null));
        assertThrows(NullPointerException.class, () -> new CauchyRandomizer(random, (CauchyDist) null));
    }

    /**
     * A null random is rejected even if the distribution is valid.
     */
    @Test
    void constructor_whenRandomIsNullAndDistributionProvided_throwsNullPointerException() {
        final var distribution = createDistribution();

        assertThrows(NullPointerException.class, () -> new CauchyRandomizer(null, distribution));
    }

    /**
     * Setting a distribution replaces every parameter.
     */
    @Test
    void setDistribution_whenValid_replacesParameters() {
        final var randomizer = new CauchyRandomizer();

        randomizer.setDistribution(createDistribution());

        assertEquals(DIST_MU, randomizer.getMu());
        assertEquals(DIST_SIG, randomizer.getSig());
    }

    /**
     * Modifying the distribution after setting it does not change the randomizer.
     */
    @Test
    void setDistribution_whenDistributionModifiedAfterwards_keepsParameters() {
        final var randomizer = new CauchyRandomizer();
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
        final var randomizer = new CauchyRandomizer();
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
        final var randomizer = new CauchyRandomizer(DIST_MU, DIST_SIG);

        assertThrows(NullPointerException.class, () -> randomizer.setDistribution(null));
        assertEquals(DIST_MU, randomizer.getMu());
        assertEquals(DIST_SIG, randomizer.getSig());
    }

    /**
     * The returned distribution holds the parameters of the randomizer.
     */
    @Test
    void getDistribution_whenCalled_returnsParameters() {
        final var randomizer = new CauchyRandomizer(DIST_MU, DIST_SIG);

        final var distribution = randomizer.getDistribution();

        assertEquals(DIST_MU, distribution.getMu());
        assertEquals(DIST_SIG, distribution.getSig());
    }

    /**
     * Modifying the returned distribution does not change the randomizer.
     */
    @Test
    void getDistribution_whenReturnedInstanceModified_keepsParameters() {
        final var randomizer = new CauchyRandomizer(DIST_MU, DIST_SIG);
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
        final var randomizer = new CauchyRandomizer(DIST_MU, DIST_SIG);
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
        final var randomizer = new CauchyRandomizer();

        assertNotSame(randomizer.getDistribution(), randomizer.getDistribution());
    }

    /**
     * Requests receiving a distribution give the values of a randomizer configured with it.
     */
    @Test
    void nextDouble_whenDistributionProvided_returnsValuesOfConfiguredRandomizer() {
        final var distribution = createDistribution();
        final var randomizer = new CauchyRandomizer(new Random(DISTRIBUTION_SEED));
        final var configured = new CauchyRandomizer(new Random(DISTRIBUTION_SEED), DIST_MU, DIST_SIG);

        RandomizerTestHelper.assertSameValues(randomizer, distribution, configured,
                distribution.invcdf(MEDIAN_PROBABILITY));
    }

    /**
     * A request receiving a distribution does not change the parameters.
     */
    @Test
    void nextDouble_whenDistributionProvided_keepsParameters() {
        final var randomizer = new CauchyRandomizer(new Random(SEED));

        randomizer.nextDouble(createDistribution());

        assertEquals(CauchyRandomizer.DEFAULT_MU, randomizer.getMu());
        assertEquals(CauchyRandomizer.DEFAULT_SIG, randomizer.getSig());
    }

    /**
     * Filling an array from a distribution does not change the parameters.
     */
    @Test
    void fill_whenDistributionProvided_keepsParameters() {
        final var randomizer = new CauchyRandomizer(new Random(SEED));

        randomizer.fill(new double[FILL_LENGTH], createDistribution());

        assertEquals(CauchyRandomizer.DEFAULT_MU, randomizer.getMu());
        assertEquals(CauchyRandomizer.DEFAULT_SIG, randomizer.getSig());
    }

    /**
     * Every request rejects a null distribution.
     */
    @Test
    void nextDouble_whenDistributionIsNull_throwsNullPointerException() {
        RandomizerTestHelper.assertRejectsNullDistribution(new CauchyRandomizer(new Random(SEED)));
    }

    /**
     * Array requests receiving a distribution reject invalid lengths.
     */
    @Test
    void nextDoubles_whenDistributionProvidedAndLengthIsInvalid_throwsIllegalArgumentException() {
        RandomizerTestHelper.assertRejectsInvalidLength(new CauchyRandomizer(new Random(SEED)),
                createDistribution());
    }

    /**
     * Creates a distribution whose parameters differ from the default ones.
     *
     * @return a new distribution.
     */
    private CauchyDist createDistribution() {
        return new CauchyDist(DIST_MU, DIST_SIG);
    }

    /**
     * Random returning a fixed sequence of double values.
     */
    private static final class SequenceRandom extends Random {

        /**
         * Version of the serialized form of this class.
         */
        private static final long serialVersionUID = 1L;

        /**
         * Values to be returned.
         */
        private final double[] values;

        /**
         * Position of the next value.
         */
        private int position;

        /**
         * Constructor.
         *
         * @param values values to be returned in order.
         */
        private SequenceRandom(final double... values) {
            this.values = values;
        }

        @Override
        public double nextDouble() {
            return values[position++];
        }
    }
}
