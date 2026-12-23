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

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests {@link GammaSampler}.
 */
class GammaSamplerTest {

    /**
     * Seed used by the random instances.
     */
    private static final long SEED = 1L;

    /**
     * Number of values drawn when checking their range.
     */
    private static final int DRAWS = 10000;

    /**
     * Shape for which values underflow but logarithms do not.
     */
    private static final double SMALL_SHAPE = 1e-10;

    /**
     * Generated values follow the gamma distribution of rate 1.
     *
     * @param alpha shape parameter.
     * @throws MaxIterationsExceededException if the cumulative distribution function cannot be computed.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.1, 0.5, 1.0, 3.0, 1000.0})
    void next_whenShapeProvided_followsGammaDistribution(final double alpha) throws MaxIterationsExceededException {
        final var randomizer = new SamplerRandomizer(alpha, false);

        RandomizerTestHelper.assertFollows(randomizer, new GammaDist(alpha, 1.0));
    }

    /**
     * Exponentials of the generated logarithms follow the gamma distribution of rate 1.
     *
     * @param alpha shape parameter.
     * @throws MaxIterationsExceededException if the cumulative distribution function cannot be computed.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.1, 0.5, 1.0, 3.0, 1000.0})
    void nextLog_whenShapeProvided_followsLogGammaDistribution(final double alpha)
            throws MaxIterationsExceededException {
        final var randomizer = new SamplerRandomizer(alpha, true);

        RandomizerTestHelper.assertFollows(randomizer, new GammaDist(alpha, 1.0));
    }

    /**
     * Logarithms remain finite for shapes whose values underflow.
     */
    @Test
    void nextLog_whenShapeIsSmall_returnsFiniteValues() {
        final var random = new Random(SEED);

        for (var i = 0; i < DRAWS; i++) {
            assertTrue(Double.isFinite(GammaSampler.nextLog(random, SMALL_SHAPE)));
        }
    }

    /**
     * The smallest shape never gives NaN.
     */
    @Test
    void nextLog_whenShapeIsMinValue_neverReturnsNaN() {
        final var random = new Random(SEED);

        for (var i = 0; i < DRAWS; i++) {
            assertFalse(Double.isNaN(GammaSampler.nextLog(random, Double.MIN_VALUE)));
        }
    }

    /**
     * Very large shapes give finite values.
     *
     * @param alpha shape parameter.
     */
    @ParameterizedTest
    @ValueSource(doubles = {1e20, 1e300, Double.MAX_VALUE})
    void next_whenShapeIsVeryLarge_returnsFiniteValues(final double alpha) {
        final var random = new Random(SEED);

        for (var i = 0; i < DRAWS; i++) {
            final var value = GammaSampler.next(random, alpha);
            assertTrue(Double.isFinite(value) && value > 0.0);
        }
    }

    /**
     * Randomizer drawing its values from the sampler, so that they can be compared with a distribution.
     */
    private static final class SamplerRandomizer extends DistributionRandomizer {

        /**
         * Shape parameter.
         */
        private final double alpha;

        /**
         * Whether values are obtained from their logarithm.
         */
        private final boolean fromLogarithm;

        /**
         * Constructor.
         *
         * @param alpha         shape parameter.
         * @param fromLogarithm whether values are obtained from their logarithm.
         */
        private SamplerRandomizer(final double alpha, final boolean fromLogarithm) {
            super(new Random(SEED));
            this.alpha = alpha;
            this.fromLogarithm = fromLogarithm;
        }

        @Override
        public double nextDouble() {
            final var random = getInternalRandom();
            return fromLogarithm ? Math.exp(GammaSampler.nextLog(random, alpha)) : GammaSampler.next(random, alpha);
        }

        @Override
        public RandomizerType getType() {
            return RandomizerType.GAMMA_RANDOMIZER;
        }
    }
}
