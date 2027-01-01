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
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Tests {@link TriangularRandomizer}.
 */
class TriangularRandomizerTest {

    /**
     * Seed used by the random instances.
     */
    private static final long SEED = 1L;

    /**
     * Minimum used by the tests.
     */
    private static final double A = -2.0;

    /**
     * Maximum used by the tests.
     */
    private static final double B = 5.0;

    /**
     * Mode used by the tests.
     */
    private static final double C = 1.0;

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
     * Maximum of the distribution objects used by the tests.
     */
    private static final double DISTRIBUTION_B = 4.0;

    /**
     * The default constructor uses the default parameters.
     */
    @Test
    void constructor_whenNoArguments_usesDefaultParameters() {
        final var randomizer = new TriangularRandomizer();

        assertParameters(randomizer, 0.0, 1.0, 0.5);
    }

    /**
     * The provided parameters are kept.
     */
    @Test
    void constructor_whenParametersProvided_keepsThem() {
        assertParameters(new TriangularRandomizer(A, B, C), A, B, C);
    }

    /**
     * A provided random is used with the default parameters.
     */
    @Test
    void constructor_whenRandomProvided_usesItWithDefaultParameters() {
        final var random = new Random(SEED);

        final var randomizer = new TriangularRandomizer(random);

        assertEquals(random, randomizer.getInternalRandom());
        assertParameters(randomizer, 0.0, 1.0, 0.5);
    }

    /**
     * A provided random and parameters are kept.
     */
    @Test
    void constructor_whenRandomAndParametersProvided_keepsThem() {
        final var random = new Random(SEED);

        final var randomizer = new TriangularRandomizer(random, A, B, C);

        assertEquals(random, randomizer.getInternalRandom());
        assertParameters(randomizer, A, B, C);
    }

    /**
     * A null random is rejected.
     */
    @Test
    void constructor_whenRandomIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new TriangularRandomizer((Random) null));
        assertThrows(NullPointerException.class, () -> new TriangularRandomizer(null, A, B, C));
    }

    /**
     * Invalid parameters are rejected.
     *
     * @param a minimum.
     * @param b maximum.
     * @param c mode.
     */
    @ParameterizedTest
    @CsvSource({"1, 1, 1", "2, 1, 1.5", "0, 1, -1", "0, 1, 2", "NaN, 1, 0.5", "0, Infinity, 0.5", "0, 1, NaN",
            "-1.7E308, 1.7E308, 0"})
    void constructor_whenParametersAreInvalid_throwsIllegalArgumentException(
            final double a, final double b, final double c) {
        final var random = new Random(SEED);

        assertThrows(IllegalArgumentException.class, () -> new TriangularRandomizer(a, b, c));
        assertThrows(IllegalArgumentException.class, () -> new TriangularRandomizer(random, a, b, c));
    }

    /**
     * Valid parameters are set.
     */
    @Test
    void setParameters_whenValid_setsThem() {
        final var randomizer = new TriangularRandomizer();

        randomizer.setParameters(A, B, C);

        assertParameters(randomizer, A, B, C);
    }

    /**
     * Invalid parameters are rejected and the previous ones are kept.
     */
    @Test
    void setParameters_whenInvalid_throwsIllegalArgumentExceptionAndKeepsParameters() {
        final var randomizer = new TriangularRandomizer(A, B, C);

        assertThrows(IllegalArgumentException.class, () -> randomizer.setParameters(B, A, C));

        assertParameters(randomizer, A, B, C);
    }

    /**
     * The type is the triangular one.
     */
    @Test
    void getType_whenCalled_returnsTriangularType() {
        assertEquals(RandomizerType.TRIANGULAR_RANDOMIZER, new TriangularRandomizer().getType());
    }

    /**
     * Instances with the same seed generate the same sequence.
     */
    @Test
    void nextDouble_whenSameSeed_returnsSameSequence() {
        final var first = new TriangularRandomizer(new Random(SEED), A, B, C);
        final var second = new TriangularRandomizer(new Random(SEED), A, B, C);

        for (var i = 0; i < LENGTH; i++) {
            assertEquals(first.nextDouble(), second.nextDouble());
        }
    }

    /**
     * Every value lies inside the support, including the degenerate modes.
     *
     * @param a minimum.
     * @param b maximum.
     * @param c mode.
     */
    @ParameterizedTest
    @CsvSource({"0, 1, 0.5", "-2, 5, 1", "-2, 5, -2", "-2, 5, 5"})
    void nextDouble_whenValuesGenerated_liesInsideSupport(final double a, final double b, final double c) {
        final var randomizer = new TriangularRandomizer(new Random(SEED), a, b, c);

        for (var i = 0; i < LENGTH; i++) {
            final var value = randomizer.nextDouble();
            assertTrue(value >= a && value <= b, () -> "value " + value + " is outside the support");
        }
    }

    /**
     * Values follow the distribution, including the degenerate modes.
     *
     * @param a minimum.
     * @param b maximum.
     * @param c mode.
     * @throws MaxIterationsExceededException if the cumulative distribution function cannot be computed.
     */
    @ParameterizedTest
    @CsvSource({"0, 1, 0.5", "-2, 5, 1", "-2, 5, -2", "-2, 5, 5"})
    void nextDouble_whenManyValuesGenerated_followsDistribution(final double a, final double b, final double c)
            throws MaxIterationsExceededException {
        final var randomizer = new TriangularRandomizer(new Random(SEED), a, b, c);

        RandomizerTestHelper.assertFollows(randomizer, new TriangularDist(a, b, c));
    }

    /**
     * The parameters of the provided distribution are used.
     */
    @Test
    void constructor_whenDistributionProvided_usesItsParameters() {
        final var randomizer = new TriangularRandomizer(new TriangularDist(A, DISTRIBUTION_B, C));

        assertDistributionParameters(randomizer.getDistribution());
    }

    /**
     * The provided random and the parameters of the distribution are used.
     */
    @Test
    void constructor_whenRandomAndDistributionProvided_usesBoth() {
        final var random = new Random(DISTRIBUTION_SEED);

        final var randomizer = new TriangularRandomizer(random, new TriangularDist(A, DISTRIBUTION_B, C));

        assertSame(random, randomizer.getInternalRandom());
        assertDistributionParameters(randomizer.getDistribution());
    }

    /**
     * Changing the distribution after the constructor does not change the randomizer.
     */
    @Test
    void constructor_whenDistributionModifiedAfterwards_keepsParameters() {
        final var distribution = new TriangularDist(A, DISTRIBUTION_B, C);
        final var randomizer = new TriangularRandomizer(distribution);

        distribution.setParameters(
                TriangularRandomizer.DEFAULT_A, TriangularRandomizer.DEFAULT_B, TriangularRandomizer.DEFAULT_C);

        assertDistributionParameters(randomizer.getDistribution());
    }

    /**
     * Changing the randomizer after the constructor does not change the distribution.
     */
    @Test
    void constructor_whenRandomizerModifiedAfterwards_keepsDistribution() {
        final var distribution = new TriangularDist(A, DISTRIBUTION_B, C);
        final var randomizer = new TriangularRandomizer(distribution);

        randomizer.setParameters(
                TriangularRandomizer.DEFAULT_A, TriangularRandomizer.DEFAULT_B, TriangularRandomizer.DEFAULT_C);

        assertDistributionParameters(distribution);
    }

    /**
     * Every parameter is replaced by those of the distribution, and returned by the getter.
     */
    @Test
    void setDistribution_whenValid_setsEveryParameter() {
        final var randomizer = new TriangularRandomizer();

        randomizer.setDistribution(new TriangularDist(A, DISTRIBUTION_B, C));

        assertDistributionParameters(randomizer.getDistribution());
    }

    /**
     * Changing the distribution after the setter does not change the randomizer.
     */
    @Test
    void setDistribution_whenDistributionModifiedAfterwards_keepsParameters() {
        final var distribution = new TriangularDist(A, DISTRIBUTION_B, C);
        final var randomizer = new TriangularRandomizer();
        randomizer.setDistribution(distribution);

        distribution.setParameters(
                TriangularRandomizer.DEFAULT_A, TriangularRandomizer.DEFAULT_B, TriangularRandomizer.DEFAULT_C);

        assertDistributionParameters(randomizer.getDistribution());
    }

    /**
     * Changing the randomizer after the setter does not change the distribution.
     */
    @Test
    void setDistribution_whenRandomizerModifiedAfterwards_keepsDistribution() {
        final var distribution = new TriangularDist(A, DISTRIBUTION_B, C);
        final var randomizer = new TriangularRandomizer();
        randomizer.setDistribution(distribution);

        randomizer.setParameters(
                TriangularRandomizer.DEFAULT_A, TriangularRandomizer.DEFAULT_B, TriangularRandomizer.DEFAULT_C);

        assertDistributionParameters(distribution);
    }

    /**
     * A null distribution is rejected by the setter and the previous parameters are kept.
     */
    @Test
    void setDistribution_whenNull_throwsNullPointerExceptionAndKeepsParameters() {
        final var randomizer = new TriangularRandomizer(new TriangularDist(A, DISTRIBUTION_B, C));

        assertThrows(NullPointerException.class, () -> randomizer.setDistribution(null));
        assertDistributionParameters(randomizer.getDistribution());
    }

    /**
     * Each call returns a new instance.
     */
    @Test
    void getDistribution_whenCalledTwice_returnsNewInstances() {
        final var randomizer = new TriangularRandomizer(new TriangularDist(A, DISTRIBUTION_B, C));

        assertNotSame(randomizer.getDistribution(), randomizer.getDistribution());
    }

    /**
     * Changing the returned distribution does not change the randomizer.
     */
    @Test
    void getDistribution_whenResultModified_keepsParameters() {
        final var randomizer = new TriangularRandomizer(new TriangularDist(A, DISTRIBUTION_B, C));
        final var distribution = randomizer.getDistribution();

        distribution.setParameters(
                TriangularRandomizer.DEFAULT_A, TriangularRandomizer.DEFAULT_B, TriangularRandomizer.DEFAULT_C);

        assertDistributionParameters(randomizer.getDistribution());
    }

    /**
     * Changing the randomizer does not change a previously returned distribution.
     */
    @Test
    void getDistribution_whenRandomizerModifiedAfterwards_keepsResult() {
        final var randomizer = new TriangularRandomizer(new TriangularDist(A, DISTRIBUTION_B, C));
        final var distribution = randomizer.getDistribution();

        randomizer.setParameters(
                TriangularRandomizer.DEFAULT_A, TriangularRandomizer.DEFAULT_B, TriangularRandomizer.DEFAULT_C);

        assertDistributionParameters(distribution);
    }

    /**
     * Requests with a distribution give the values of a randomizer configured with it.
     */
    @Test
    void nextDouble_whenDistributionProvided_matchesConfiguredRandomizer() {
        final var distribution = new TriangularDist(A, DISTRIBUTION_B, C);
        final var randomizer = new TriangularRandomizer(new Random(DISTRIBUTION_SEED));
        final var configured = new TriangularRandomizer(new Random(DISTRIBUTION_SEED), A, DISTRIBUTION_B, C);

        RandomizerTestHelper.assertSameValues(randomizer, distribution, configured, distribution.invcdf(MEDIAN));
    }

    /**
     * A single request with a distribution does not change the stored parameters.
     */
    @Test
    void nextDouble_whenDistributionProvided_keepsStoredParameters() {
        final var randomizer = new TriangularRandomizer();

        randomizer.nextDouble(new TriangularDist(A, DISTRIBUTION_B, C));

        assertEquals(TriangularRandomizer.DEFAULT_A, randomizer.getA());
        assertEquals(TriangularRandomizer.DEFAULT_B, randomizer.getB());
        assertEquals(TriangularRandomizer.DEFAULT_C, randomizer.getC());
    }

    /**
     * Filling an array with a distribution does not change the stored parameters.
     */
    @Test
    void fill_whenDistributionProvided_keepsStoredParameters() {
        final var randomizer = new TriangularRandomizer();

        randomizer.fill(new double[LENGTH], new TriangularDist(A, DISTRIBUTION_B, C));

        assertEquals(TriangularRandomizer.DEFAULT_A, randomizer.getA());
        assertEquals(TriangularRandomizer.DEFAULT_B, randomizer.getB());
        assertEquals(TriangularRandomizer.DEFAULT_C, randomizer.getC());
    }

    /**
     * A null distribution is rejected by both constructors.
     */
    @Test
    void constructor_whenDistributionIsNull_throwsNullPointerException() {
        final var random = new Random(DISTRIBUTION_SEED);

        assertThrows(NullPointerException.class, () -> new TriangularRandomizer((TriangularDist) null));
        assertThrows(NullPointerException.class, () -> new TriangularRandomizer(random, (TriangularDist) null));
    }

    /**
     * A null random is rejected even if the distribution is valid.
     */
    @Test
    void constructor_whenRandomIsNullAndDistributionValid_throwsNullPointerException() {
        final var distribution = new TriangularDist(A, DISTRIBUTION_B, C);

        assertThrows(NullPointerException.class, () -> new TriangularRandomizer(null, distribution));
    }

    /**
     * Every request rejects a null distribution.
     */
    @Test
    void nextDouble_whenDistributionIsNull_throwsNullPointerException() {
        RandomizerTestHelper.assertRejectsNullDistribution(new TriangularRandomizer());
    }

    /**
     * Array requests with a distribution reject invalid lengths.
     */
    @Test
    void nextDoubles_whenLengthIsInvalid_throwsIllegalArgumentException() {
        RandomizerTestHelper.assertRejectsInvalidLength(new TriangularRandomizer(),
                new TriangularDist(A, DISTRIBUTION_B, C));
    }

    /**
     * Asserts the parameters of a randomizer.
     *
     * @param randomizer randomizer to be checked.
     * @param a          expected minimum.
     * @param b          expected maximum.
     * @param c          expected mode.
     */
    private static void assertParameters(
            final TriangularRandomizer randomizer, final double a, final double b, final double c) {
        assertEquals(a, randomizer.getA());
        assertEquals(b, randomizer.getB());
        assertEquals(c, randomizer.getC());
    }

    /**
     * Asserts that a distribution holds the parameters used by the tests.
     *
     * @param distribution distribution to be checked.
     */
    private static void assertDistributionParameters(final TriangularDist distribution) {
        assertEquals(A, distribution.getA());
        assertEquals(DISTRIBUTION_B, distribution.getB());
        assertEquals(C, distribution.getC());
    }
}
