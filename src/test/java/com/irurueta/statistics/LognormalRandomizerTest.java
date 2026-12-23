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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Random;
import org.junit.jupiter.api.Test;

/**
 * Tests {@link LognormalRandomizer}.
 */
class LognormalRandomizerTest {

    /**
     * Seed used by the random instances.
     */
    private static final long SEED = 1L;

    /**
     * Mean of the logarithm used by the non default tests.
     */
    private static final double MU = 1.0;

    /**
     * Standard deviation of the logarithm used by the non default tests.
     */
    private static final double SIG = 0.5;

    /**
     * Number of values drawn by the tests.
     */
    private static final int LENGTH = 1000;

    /**
     * The empty constructor uses the default parameters.
     */
    @Test
    void constructor_whenNoArguments_usesDefaults() {
        final var randomizer = new LognormalRandomizer();

        assertEquals(LognormalRandomizer.DEFAULT_MU, randomizer.getMu());
        assertEquals(LognormalRandomizer.DEFAULT_SIG, randomizer.getSig());
    }

    /**
     * Provided parameters are kept.
     */
    @Test
    void constructor_whenParametersProvided_usesThem() {
        final var randomizer = new LognormalRandomizer(MU, SIG);

        assertEquals(MU, randomizer.getMu());
        assertEquals(SIG, randomizer.getSig());
    }

    /**
     * The provided random is kept along with the default parameters.
     */
    @Test
    void constructor_whenRandomProvided_usesItAndDefaults() {
        final var random = new Random(SEED);

        final var randomizer = new LognormalRandomizer(random);

        assertEquals(random, randomizer.getInternalRandom());
        assertEquals(LognormalRandomizer.DEFAULT_MU, randomizer.getMu());
        assertEquals(LognormalRandomizer.DEFAULT_SIG, randomizer.getSig());
    }

    /**
     * The provided random and parameters are kept.
     */
    @Test
    void constructor_whenRandomAndParametersProvided_usesThem() {
        final var random = new Random(SEED);

        final var randomizer = new LognormalRandomizer(random, MU, SIG);

        assertEquals(random, randomizer.getInternalRandom());
        assertEquals(MU, randomizer.getMu());
        assertEquals(SIG, randomizer.getSig());
    }

    /**
     * A null random is rejected.
     */
    @Test
    void constructor_whenRandomIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new LognormalRandomizer(null));
        assertThrows(NullPointerException.class, () -> new LognormalRandomizer(null, MU, SIG));
    }

    /**
     * Invalid parameters are rejected.
     */
    @Test
    void constructor_whenParametersAreInvalid_throwsIllegalArgumentException() {
        final var random = new Random(SEED);

        assertThrows(IllegalArgumentException.class, () -> new LognormalRandomizer(Double.NaN, SIG));
        assertThrows(IllegalArgumentException.class, () -> new LognormalRandomizer(MU, 0.0));
        assertThrows(IllegalArgumentException.class,
                () -> new LognormalRandomizer(random, Double.POSITIVE_INFINITY, SIG));
        assertThrows(IllegalArgumentException.class,
                () -> new LognormalRandomizer(random, MU, Double.POSITIVE_INFINITY));
    }

    /**
     * A valid mean is stored.
     */
    @Test
    void setMu_whenValid_updatesValue() {
        final var randomizer = new LognormalRandomizer();

        randomizer.setMu(MU);

        assertEquals(MU, randomizer.getMu());
    }

    /**
     * A non finite mean is rejected and the previous value is kept.
     */
    @Test
    void setMu_whenNotFinite_throwsIllegalArgumentException() {
        final var randomizer = new LognormalRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.setMu(Double.NaN));
        assertEquals(LognormalRandomizer.DEFAULT_MU, randomizer.getMu());
    }

    /**
     * A valid standard deviation is stored.
     */
    @Test
    void setSig_whenValid_updatesValue() {
        final var randomizer = new LognormalRandomizer();

        randomizer.setSig(SIG);

        assertEquals(SIG, randomizer.getSig());
    }

    /**
     * A non positive standard deviation is rejected and the previous value is kept.
     */
    @Test
    void setSig_whenNotPositive_throwsIllegalArgumentException() {
        final var randomizer = new LognormalRandomizer();

        assertThrows(IllegalArgumentException.class, () -> randomizer.setSig(0.0));
        assertEquals(LognormalRandomizer.DEFAULT_SIG, randomizer.getSig());
    }

    /**
     * The type is the log-normal one.
     */
    @Test
    void getType_whenCalled_returnsLognormalType() {
        assertEquals(RandomizerType.LOGNORMAL_RANDOMIZER, new LognormalRandomizer().getType());
    }

    /**
     * The same seed gives the same sequence.
     */
    @Test
    void nextDouble_whenSameSeed_returnsSameSequence() {
        final var first = new LognormalRandomizer(new Random(SEED));
        final var second = new LognormalRandomizer(new Random(SEED));

        assertArrayEquals(first.nextDoubles(LENGTH), second.nextDoubles(LENGTH));
    }

    /**
     * Every value is positive and finite for the default parameters.
     */
    @Test
    void nextDouble_whenDefaultParameters_returnsValuesInSupport() {
        final var values = new LognormalRandomizer(new Random(SEED)).nextDoubles(LENGTH);

        assertTrue(Arrays.stream(values).allMatch(value -> value > 0.0 && Double.isFinite(value)));
    }

    /**
     * A value too large for a double is infinite.
     */
    @Test
    void nextDouble_whenValueOverflows_returnsPositiveInfinity() {
        final var randomizer = new LognormalRandomizer(new Random(SEED), Double.MAX_VALUE, SIG);

        assertEquals(Double.POSITIVE_INFINITY, randomizer.nextDouble());
    }

    /**
     * A value too small for a double is zero.
     */
    @Test
    void nextDouble_whenValueUnderflows_returnsZero() {
        final var randomizer = new LognormalRandomizer(new Random(SEED), -Double.MAX_VALUE, SIG);

        assertEquals(0.0, randomizer.nextDouble());
    }

    /**
     * Values follow the distribution having the default parameters.
     *
     * @throws MaxIterationsExceededException if the cumulative distribution function cannot be computed.
     */
    @Test
    void nextDouble_whenDefaultParameters_followsDistribution() throws MaxIterationsExceededException {
        RandomizerTestHelper.assertFollows(new LognormalRandomizer(new Random(SEED)),
                new LognormalDist(LognormalRandomizer.DEFAULT_MU, LognormalRandomizer.DEFAULT_SIG));
    }

    /**
     * Values follow the distribution having non default parameters.
     *
     * @throws MaxIterationsExceededException if the cumulative distribution function cannot be computed.
     */
    @Test
    void nextDouble_whenCustomParameters_followsDistribution() throws MaxIterationsExceededException {
        RandomizerTestHelper.assertFollows(new LognormalRandomizer(new Random(SEED), MU, SIG),
                new LognormalDist(MU, SIG));
    }
}
