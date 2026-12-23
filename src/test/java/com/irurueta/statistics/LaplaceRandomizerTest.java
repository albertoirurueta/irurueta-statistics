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
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests {@link LaplaceRandomizer}.
 */
class LaplaceRandomizerTest {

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
    private static final double DIST_B = 0.75;

    /**
     * Value replacing the first parameter after a distribution has been used.
     */
    private static final double OTHER_MU = -4.0;

    /**
     * Value replacing the second parameter after a distribution has been used.
     */
    private static final double OTHER_B = 4.0;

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
     * Number of values drawn by the tests.
     */
    private static final int LENGTH = 1000;

    /**
     * Location parameter different from the default one.
     */
    private static final double MU = -1.0;

    /**
     * Scale parameter different from the default one.
     */
    private static final double B = 2.0;

    /**
     * Tolerance of the floating point comparisons.
     */
    private static final double ERROR = 1e-12;

    /**
     * Uniform value used to verify the inversion.
     */
    private static final double UNIFORM = 0.25;

    /**
     * The default constructor uses the default parameters.
     */
    @Test
    void constructor_whenNoArguments_usesDefaults() {
        final var randomizer = new LaplaceRandomizer();

        assertEquals(LaplaceRandomizer.DEFAULT_MU, randomizer.getMu());
        assertEquals(LaplaceRandomizer.DEFAULT_B, randomizer.getB());
        assertTrue(Double.isFinite(randomizer.nextDouble()));
    }

    /**
     * Parameters provided to the constructor are kept.
     */
    @Test
    void constructor_whenParametersProvided_usesThem() {
        final var randomizer = new LaplaceRandomizer(MU, B);

        assertEquals(MU, randomizer.getMu());
        assertEquals(B, randomizer.getB());
    }

    /**
     * The provided random instance is used along with the default parameters.
     */
    @Test
    void constructor_whenRandomProvided_usesItAndDefaults() {
        final var random = new Random(SEED);
        final var randomizer = new LaplaceRandomizer(random);

        assertSame(random, randomizer.getInternalRandom());
        assertEquals(LaplaceRandomizer.DEFAULT_MU, randomizer.getMu());
        assertEquals(LaplaceRandomizer.DEFAULT_B, randomizer.getB());
    }

    /**
     * The provided random instance and parameters are used.
     */
    @Test
    void constructor_whenRandomAndParametersProvided_usesThem() {
        final var random = new Random(SEED);
        final var randomizer = new LaplaceRandomizer(random, MU, B);

        assertSame(random, randomizer.getInternalRandom());
        assertEquals(MU, randomizer.getMu());
        assertEquals(B, randomizer.getB());
    }

    /**
     * A null random instance is rejected.
     */
    @Test
    void constructor_whenRandomIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new LaplaceRandomizer((Random) null));
        assertThrows(NullPointerException.class, () -> new LaplaceRandomizer(null, MU, B));
    }

    /**
     * A location parameter that is not finite is rejected.
     *
     * @param mu invalid location parameter.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY})
    void constructor_whenMuIsInvalid_throwsIllegalArgumentException(final double mu) {
        assertThrows(IllegalArgumentException.class, () -> new LaplaceRandomizer(mu, B));
    }

    /**
     * A scale parameter that is not finite and positive is rejected.
     *
     * @param b invalid scale parameter.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenBIsInvalid_throwsIllegalArgumentException(final double b) {
        assertThrows(IllegalArgumentException.class, () -> new LaplaceRandomizer(MU, b));
    }

    /**
     * A valid location parameter is stored.
     */
    @Test
    void setMu_whenValueIsValid_updatesMu() {
        final var randomizer = new LaplaceRandomizer();

        randomizer.setMu(MU);

        assertEquals(MU, randomizer.getMu());
    }

    /**
     * An invalid location parameter is rejected and the previous one is kept.
     */
    @Test
    void setMu_whenValueIsInvalid_throwsIllegalArgumentException() {
        final var randomizer = new LaplaceRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.setMu(Double.NaN));
        assertEquals(LaplaceRandomizer.DEFAULT_MU, randomizer.getMu());
    }

    /**
     * A valid scale parameter is stored.
     */
    @Test
    void setB_whenValueIsValid_updatesB() {
        final var randomizer = new LaplaceRandomizer();

        randomizer.setB(B);

        assertEquals(B, randomizer.getB());
    }

    /**
     * An invalid scale parameter is rejected and the previous one is kept.
     */
    @Test
    void setB_whenValueIsInvalid_throwsIllegalArgumentException() {
        final var randomizer = new LaplaceRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.setB(0.0));
        assertEquals(LaplaceRandomizer.DEFAULT_B, randomizer.getB());
    }

    /**
     * The type is the Laplace one.
     */
    @Test
    void getType_whenCalled_returnsLaplaceRandomizer() {
        assertEquals(RandomizerType.LAPLACE_RANDOMIZER, new LaplaceRandomizer().getType());
    }

    /**
     * Zeros of the internal random are skipped and the uniform value is inverted.
     */
    @Test
    void nextDouble_whenInternalRandomReturnsZero_invertsNextUniform() {
        final var randomizer = new LaplaceRandomizer(new SequenceRandom(0.0, UNIFORM), MU, B);

        assertEquals(LaplaceDist.invcdf(UNIFORM, MU, B), randomizer.nextDouble(), ERROR);
    }

    /**
     * Values too large for a double are returned as infinities.
     */
    @Test
    void nextDouble_whenValueOverflows_returnsInfinity() {
        final var low = new LaplaceRandomizer(new SequenceRandom(Double.MIN_VALUE), 0.0, Double.MAX_VALUE);
        final var high = new LaplaceRandomizer(new SequenceRandom(Math.nextDown(1.0)), 0.0, Double.MAX_VALUE);

        assertEquals(Double.NEGATIVE_INFINITY, low.nextDouble());
        assertEquals(Double.POSITIVE_INFINITY, high.nextDouble());
    }

    /**
     * The same seed gives the same sequence.
     */
    @Test
    void nextDouble_whenSameSeed_returnsSameSequence() {
        final var first = new LaplaceRandomizer(new Random(SEED), MU, B);
        final var second = new LaplaceRandomizer(new Random(SEED), MU, B);

        assertArrayEquals(first.nextDoubles(LENGTH), second.nextDoubles(LENGTH));
    }

    /**
     * Every value belongs to the support, which is the whole real line.
     */
    @Test
    void nextDouble_whenCalled_returnsFiniteValues() {
        final var randomizer = new LaplaceRandomizer(new Random(SEED), MU, B);

        for (final var value : randomizer.nextDoubles(LENGTH)) {
            assertTrue(Double.isFinite(value));
        }
    }

    /**
     * Values follow the distribution with the default parameters.
     *
     * @throws MaxIterationsExceededException never.
     */
    @Test
    void nextDouble_whenDefaultParameters_followsDistribution() throws MaxIterationsExceededException {
        RandomizerTestHelper.assertFollows(new LaplaceRandomizer(new Random(SEED)),
                new LaplaceDist(LaplaceRandomizer.DEFAULT_MU, LaplaceRandomizer.DEFAULT_B));
    }

    /**
     * Values follow the distribution with parameters different from the default ones.
     *
     * @throws MaxIterationsExceededException never.
     */
    @Test
    void nextDouble_whenCustomParameters_followsDistribution() throws MaxIterationsExceededException {
        RandomizerTestHelper.assertFollows(new LaplaceRandomizer(new Random(SEED), MU, B), new LaplaceDist(MU, B));
    }

    /**
     * The constructor receiving a distribution uses its parameters.
     */
    @Test
    void constructor_whenDistributionProvided_usesItsParameters() {
        final var randomizer = new LaplaceRandomizer(createDistribution());

        assertEquals(DIST_MU, randomizer.getMu());
        assertEquals(DIST_B, randomizer.getB());
        assertNotNull(randomizer.getInternalRandom());
    }

    /**
     * The provided random is kept along with the parameters of the provided distribution.
     */
    @Test
    void constructor_whenRandomAndDistributionProvided_usesThem() {
        final var random = new Random(SEED);

        final var randomizer = new LaplaceRandomizer(random, createDistribution());

        assertSame(random, randomizer.getInternalRandom());
        assertEquals(DIST_MU, randomizer.getMu());
        assertEquals(DIST_B, randomizer.getB());
    }

    /**
     * Modifying the distribution provided to the constructor does not change the randomizer.
     */
    @Test
    void constructor_whenDistributionModifiedAfterwards_keepsParameters() {
        final var distribution = createDistribution();
        final var randomizer = new LaplaceRandomizer(distribution);

        distribution.setMu(OTHER_MU);
        distribution.setB(OTHER_B);

        assertEquals(DIST_MU, randomizer.getMu());
        assertEquals(DIST_B, randomizer.getB());
    }

    /**
     * Modifying the randomizer does not change the distribution provided to the constructor.
     */
    @Test
    void constructor_whenRandomizerModifiedAfterwards_keepsDistribution() {
        final var distribution = createDistribution();
        final var randomizer = new LaplaceRandomizer(distribution);

        randomizer.setMu(OTHER_MU);
        randomizer.setB(OTHER_B);

        assertEquals(DIST_MU, distribution.getMu());
        assertEquals(DIST_B, distribution.getB());
    }

    /**
     * A null distribution is rejected by both constructors.
     */
    @Test
    void constructor_whenDistributionIsNull_throwsNullPointerException() {
        final var random = new Random(SEED);

        assertThrows(NullPointerException.class, () -> new LaplaceRandomizer((LaplaceDist) null));
        assertThrows(NullPointerException.class, () -> new LaplaceRandomizer(random, (LaplaceDist) null));
    }

    /**
     * A null random is rejected even if the distribution is valid.
     */
    @Test
    void constructor_whenRandomIsNullAndDistributionProvided_throwsNullPointerException() {
        final var distribution = createDistribution();

        assertThrows(NullPointerException.class, () -> new LaplaceRandomizer(null, distribution));
    }

    /**
     * Setting a distribution replaces every parameter.
     */
    @Test
    void setDistribution_whenValid_replacesParameters() {
        final var randomizer = new LaplaceRandomizer();

        randomizer.setDistribution(createDistribution());

        assertEquals(DIST_MU, randomizer.getMu());
        assertEquals(DIST_B, randomizer.getB());
    }

    /**
     * Modifying the distribution after setting it does not change the randomizer.
     */
    @Test
    void setDistribution_whenDistributionModifiedAfterwards_keepsParameters() {
        final var randomizer = new LaplaceRandomizer();
        final var distribution = createDistribution();
        randomizer.setDistribution(distribution);

        distribution.setMu(OTHER_MU);
        distribution.setB(OTHER_B);

        assertEquals(DIST_MU, randomizer.getMu());
        assertEquals(DIST_B, randomizer.getB());
    }

    /**
     * Modifying the randomizer does not change the distribution that was set.
     */
    @Test
    void setDistribution_whenRandomizerModifiedAfterwards_keepsDistribution() {
        final var randomizer = new LaplaceRandomizer();
        final var distribution = createDistribution();
        randomizer.setDistribution(distribution);

        randomizer.setMu(OTHER_MU);
        randomizer.setB(OTHER_B);

        assertEquals(DIST_MU, distribution.getMu());
        assertEquals(DIST_B, distribution.getB());
    }

    /**
     * A null distribution is rejected by the setter and the previous parameters are kept.
     */
    @Test
    void setDistribution_whenNull_throwsNullPointerException() {
        final var randomizer = new LaplaceRandomizer(DIST_MU, DIST_B);

        assertThrows(NullPointerException.class, () -> randomizer.setDistribution(null));
        assertEquals(DIST_MU, randomizer.getMu());
        assertEquals(DIST_B, randomizer.getB());
    }

    /**
     * The returned distribution holds the parameters of the randomizer.
     */
    @Test
    void getDistribution_whenCalled_returnsParameters() {
        final var randomizer = new LaplaceRandomizer(DIST_MU, DIST_B);

        final var distribution = randomizer.getDistribution();

        assertEquals(DIST_MU, distribution.getMu());
        assertEquals(DIST_B, distribution.getB());
    }

    /**
     * Modifying the returned distribution does not change the randomizer.
     */
    @Test
    void getDistribution_whenReturnedInstanceModified_keepsParameters() {
        final var randomizer = new LaplaceRandomizer(DIST_MU, DIST_B);
        final var distribution = randomizer.getDistribution();

        distribution.setMu(OTHER_MU);
        distribution.setB(OTHER_B);

        assertEquals(DIST_MU, randomizer.getMu());
        assertEquals(DIST_B, randomizer.getB());
    }

    /**
     * Modifying the randomizer does not change a previously returned distribution.
     */
    @Test
    void getDistribution_whenRandomizerModifiedAfterwards_keepsReturnedInstance() {
        final var randomizer = new LaplaceRandomizer(DIST_MU, DIST_B);
        final var distribution = randomizer.getDistribution();

        randomizer.setMu(OTHER_MU);
        randomizer.setB(OTHER_B);

        assertEquals(DIST_MU, distribution.getMu());
        assertEquals(DIST_B, distribution.getB());
    }

    /**
     * A new distribution instance is returned on each call.
     */
    @Test
    void getDistribution_whenCalledTwice_returnsNewInstances() {
        final var randomizer = new LaplaceRandomizer();

        assertNotSame(randomizer.getDistribution(), randomizer.getDistribution());
    }

    /**
     * Requests receiving a distribution give the values of a randomizer configured with it.
     */
    @Test
    void nextDouble_whenDistributionProvided_returnsValuesOfConfiguredRandomizer() {
        final var distribution = createDistribution();
        final var randomizer = new LaplaceRandomizer(new Random(DISTRIBUTION_SEED));
        final var configured = new LaplaceRandomizer(new Random(DISTRIBUTION_SEED), DIST_MU, DIST_B);

        RandomizerTestHelper.assertSameValues(randomizer, distribution, configured,
                distribution.invcdf(MEDIAN_PROBABILITY));
    }

    /**
     * A request receiving a distribution does not change the parameters.
     */
    @Test
    void nextDouble_whenDistributionProvided_keepsParameters() {
        final var randomizer = new LaplaceRandomizer(new Random(SEED));

        randomizer.nextDouble(createDistribution());

        assertEquals(LaplaceRandomizer.DEFAULT_MU, randomizer.getMu());
        assertEquals(LaplaceRandomizer.DEFAULT_B, randomizer.getB());
    }

    /**
     * Filling an array from a distribution does not change the parameters.
     */
    @Test
    void fill_whenDistributionProvided_keepsParameters() {
        final var randomizer = new LaplaceRandomizer(new Random(SEED));

        randomizer.fill(new double[FILL_LENGTH], createDistribution());

        assertEquals(LaplaceRandomizer.DEFAULT_MU, randomizer.getMu());
        assertEquals(LaplaceRandomizer.DEFAULT_B, randomizer.getB());
    }

    /**
     * Every request rejects a null distribution.
     */
    @Test
    void nextDouble_whenDistributionIsNull_throwsNullPointerException() {
        RandomizerTestHelper.assertRejectsNullDistribution(new LaplaceRandomizer(new Random(SEED)));
    }

    /**
     * Array requests receiving a distribution reject invalid lengths.
     */
    @Test
    void nextDoubles_whenDistributionProvidedAndLengthIsInvalid_throwsIllegalArgumentException() {
        RandomizerTestHelper.assertRejectsInvalidLength(new LaplaceRandomizer(new Random(SEED)),
                createDistribution());
    }

    /**
     * Creates a distribution whose parameters differ from the default ones.
     *
     * @return a new distribution.
     */
    private LaplaceDist createDistribution() {
        return new LaplaceDist(DIST_MU, DIST_B);
    }

    /**
     * Random instance returning a fixed sequence of uniform values.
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
         * Index of the next value to be returned.
         */
        private int index;

        /**
         * Constructor.
         *
         * @param values values to be returned, in order.
         */
        private SequenceRandom(final double... values) {
            this.values = values;
        }

        /**
         * Returns the next value of the sequence.
         *
         * @return next value.
         */
        @Override
        public double nextDouble() {
            return values[index++];
        }
    }
}
