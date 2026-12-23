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

import java.util.Random;

/**
 * Generates values of the standard gamma distribution, that is, having shape {@code alpha > 0} and rate 1, using the
 * method of G. Marsaglia and W. W. Tsang, "A simple method for generating gamma variables", ACM Transactions on
 * Mathematical Software 26 (2000), as <i>Numerical Recipes, 3rd Edition</i> does in section 7.3.
 * <p>
 * Shapes are not validated: callers must provide a finite value greater than zero.
 * </p>
 */
final class GammaSampler {

    /**
     * Offset subtracted from the shape by the method of Marsaglia and Tsang.
     */
    private static final double SHAPE_OFFSET = 1.0 / 3.0;

    /**
     * Factor of the scale applied to Gaussian values, and exponent of the transformation.
     */
    private static final double CUBE = 3.0;

    /**
     * Constructor. Prevents instantiation of this utility class.
     */
    private GammaSampler() {
    }

    /**
     * Returns a value following a gamma distribution of rate 1.
     *
     * @param random instance in charge of generating pseudo-random values.
     * @param alpha  shape parameter, finite and greater than zero.
     * @return value greater than or equal to 0. It is 0 when the value underflows, which happens for small shapes.
     */
    static double next(final Random random, final double alpha) {
        return alpha < 1.0 ? Math.exp(nextLog(random, alpha)) : nextForLargeShape(random, alpha);
    }

    /**
     * Returns the natural logarithm of a value following a gamma distribution of rate 1. It remains accurate for
     * small shapes, where the value itself underflows.
     *
     * @param random instance in charge of generating pseudo-random values.
     * @param alpha  shape parameter, finite and greater than zero.
     * @return logarithm of the value. It is {@link Double#NEGATIVE_INFINITY} when the logarithm does not fit in a
     * double, which only happens for extremely small shapes.
     */
    static double nextLog(final Random random, final double alpha) {
        if (alpha < 1.0) {
            // a value of shape alpha is one of shape alpha + 1 times u^(1 / alpha)
            final var boosted = nextForLargeShape(random, alpha + 1.0);
            return Math.log(boosted) + Math.log(DistributionRandomizer.openUniform(random)) / alpha;
        }
        return Math.log(nextForLargeShape(random, alpha));
    }

    /**
     * Applies the rejection method of Marsaglia and Tsang, which requires a shape of at least 1.
     *
     * @param random instance in charge of generating pseudo-random values.
     * @param alpha  shape parameter, finite and not lower than 1.
     * @return value following a gamma distribution of rate 1.
     */
    private static double nextForLargeShape(final Random random, final double alpha) {
        final var d = alpha - SHAPE_OFFSET;
        // equal to 1 / sqrt(9 d), written so that it does not overflow for huge shapes
        final var c = 1.0 / (CUBE * Math.sqrt(d));
        while (true) {
            final var x = random.nextGaussian();
            final var t = c * x;
            final var base = 1.0 + t;
            if (base <= 0.0) {
                continue;
            }

            // 1 - v + ln(v) with v = (1 + t)^3, expanded to avoid cancellation when t is small
            final var remainder = CUBE * (Math.log1p(t) - t) - t * t * (CUBE + t);
            final var logU = Math.log(DistributionRandomizer.openUniform(random));
            if (logU < 0.5 * x * x + d * remainder) {
                return d * base * base * base;
            }
        }
    }
}
