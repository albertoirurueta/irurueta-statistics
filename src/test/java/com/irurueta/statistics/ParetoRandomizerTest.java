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
}
