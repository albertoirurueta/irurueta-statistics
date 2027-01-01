/*
 * Copyright (C) 2015 Alberto Irurueta Carro (alberto@irurueta.com)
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

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Gamma}.
 */
class GammaTest {

    private static final double ABSOLUTE_ERROR = 1e-8;
    private static final int NUMBER_OF_TRIALS = 10;

    private static final double SHAPE_STEP = 0.5;
    private static final int NUMBER_OF_SHAPE_STEPS = 199;
    private static final double QUADRATURE_THRESHOLD = 100.0;
    private static final int NUMBER_OF_SERIES_POINTS = 10;

    private static final double LARGE_SHAPE = 200.0;
    private static final double LARGE_X = 2000.0;
    private static final double MEDIUM_SHAPE = 150.0;
    private static final double SMALL_X = 0.1;

    /**
     * Checks that a new instance has a zero cached logarithm of the gamma function.
     */
    @Test
    void constructor_whenCreated_glnIsZero() {
        final var g = new Gamma();

        assertEquals(0.0, g.getGln(), 0.0);
    }

    /**
     * Checks that the logarithm of the gamma function matches the logarithm of factorials for natural numbers.
     */
    @Test
    void gammln_whenNaturalNumbers_returnsLogOfFactorial() {
        // gamma function is related to factorial for positive natural
        // numbers so that gamma(x) = (x-1)!. Gammln returns its logarithm

        assertEquals(0.0, Gamma.gammln(1.0), 0.0);
        assertEquals(Math.log(1.0), Gamma.gammln(2.0), 0.0);
        assertEquals(Math.log(2.0), Gamma.gammln(3.0), ABSOLUTE_ERROR);
        assertEquals(Math.log(3.0 * 2.0 * 1.0), Gamma.gammln(4.0), ABSOLUTE_ERROR);
        assertEquals(Math.log(4.0 * 3.0 * 2.0 * 1.0), Gamma.gammln(5.0), ABSOLUTE_ERROR);
    }

    /**
     * Checks that the logarithm of the gamma function rejects a zero argument.
     */
    @Test
    void gammln_whenZero_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Gamma.gammln(0.0));
    }

    /**
     * Checks that factorials are computed correctly for valid values.
     */
    @Test
    void factrl_whenValidValues_returnsFactorial() {
        assertEquals(1.0, Gamma.factrl(0), 0.0);
        assertEquals(1.0, Gamma.factrl(1), 0.0);
        assertEquals(2.0, Gamma.factrl(2), 0.0);
        assertEquals(3.0 * 2.0, Gamma.factrl(3), 0.0);
        assertEquals(4.0 * 3.0 * 2.0, Gamma.factrl(4), 0.0);
        assertEquals(5.0 * 4.0 * 3.0 * 2.0, Gamma.factrl(5), 0.0);
        assertEquals(6.0 * 5.0 * 4.0 * 3.0 * 2.0, Gamma.factrl(6), 0.0);
        assertEquals(7.0 * 6.0 * 5.0 * 4.0 * 3.0 * 2.0, Gamma.factrl(7), 0.0);
    }

    /**
     * Checks that factorials reject negative values and values that are too large.
     */
    @Test
    void factrl_whenOutOfRange_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Gamma.factrl(-1));
        assertThrows(IllegalArgumentException.class, () -> Gamma.factrl(171));
    }

    /**
     * Checks that the logarithm of factorials matches the logarithm of the gamma function.
     */
    @Test
    void factln_whenValidValues_matchesGammln() {
        // gamma function is related to factorial by gamma(x) = (x - 1)!

        for (var i = 1; i < Gamma.MAX_CACHED_LOG_FACTORIALS + 1; i++) {
            assertEquals(Gamma.gammln(i), Gamma.factln(i - 1), 0.0);
        }
    }

    /**
     * Checks that the logarithm of factorials rejects negative values.
     */
    @Test
    void factln_whenNegative_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Gamma.factln(-1));
    }

    /**
     * Checks that binomial coefficients match their factorial definition.
     */
    @Test
    void bico_whenValidValues_matchesFactorialDefinition() {
        for (var n = 0; n < NUMBER_OF_TRIALS; n++) {
            for (var k = 0; k < n; k++) {
                assertEquals(Gamma.bico(n, k), Gamma.factrl(n) / (Gamma.factrl(k) * Gamma.factrl(n - k)),
                        ABSOLUTE_ERROR);
            }
        }
    }

    /**
     * Checks that binomial coefficients reject invalid arguments.
     */
    @Test
    void bico_whenInvalidArguments_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Gamma.bico(-1, NUMBER_OF_TRIALS));
        assertThrows(IllegalArgumentException.class, () -> Gamma.bico(NUMBER_OF_TRIALS, -1));
        assertThrows(IllegalArgumentException.class, () -> Gamma.bico(NUMBER_OF_TRIALS, NUMBER_OF_TRIALS + 1));
    }

    /**
     * Checks that the beta function matches its factorial definition for natural numbers.
     */
    @Test
    void beta_whenNaturalNumbers_matchesFactorialDefinition() {
        assertEquals(Gamma.factrl(0) * Gamma.factrl(1) / Gamma.factrl(1 + 2 - 1),
                Gamma.beta(1.0, 2.0), ABSOLUTE_ERROR);
        assertEquals(Gamma.factrl(1) * Gamma.factrl(2) / Gamma.factrl(2 + 3 - 1),
                Gamma.beta(2.0, 3.0), ABSOLUTE_ERROR);
        assertEquals(Gamma.factrl(2) * Gamma.factrl(3) / Gamma.factrl(3 + 4 - 1),
                Gamma.beta(3.0, 4.0), ABSOLUTE_ERROR);
    }

    /**
     * Checks that the beta function rejects zero arguments.
     */
    @Test
    void beta_whenZeroArgument_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> Gamma.beta(0.0, 1.0));
        assertThrows(IllegalArgumentException.class, () -> Gamma.beta(1.0, 0.0));
    }

    /**
     * Checks that the incomplete gamma functions P and Q are complementary.
     *
     * @throws MaxIterationsExceededException if convergence is not reached.
     */
    @Test
    void gammp_whenComparedWithGammq_areComplementary() throws MaxIterationsExceededException {
        final var g = new Gamma();

        assertEquals(1.0 - g.gammq(1.0, 2.0), g.gammp(1.0, 2.0), ABSOLUTE_ERROR);
        assertEquals(1.0 - g.gammq(2.0, 3.0), g.gammp(2.0, 3.0), ABSOLUTE_ERROR);
        assertEquals(g.gammp(3.0, 4.0), 1.0 - g.gammq(3.0, 4.0), ABSOLUTE_ERROR);
    }

    /**
     * Checks that the incomplete gamma function is zero when x is zero.
     *
     * @throws MaxIterationsExceededException if convergence is not reached.
     */
    @Test
    void gammp_whenZeroX_returnsZero() throws MaxIterationsExceededException {
        final var g = new Gamma();

        assertEquals(0.0, g.gammp(1.0, 0.0), 0.0);
    }

    /**
     * Checks that the incomplete gamma function fails to converge for an infinite x.
     */
    @Test
    void gammp_whenInfiniteX_throwsMaxIterationsExceededException() {
        final var g = new Gamma();

        assertThrows(MaxIterationsExceededException.class, () -> g.gammp(1.0, Double.POSITIVE_INFINITY));
    }

    /**
     * Checks that the series converges for every shape parameter below the quadrature threshold and every x below
     * a + 1.
     *
     * @throws MaxIterationsExceededException if convergence is not reached.
     */
    @Test
    void gammp_whenSeriesUsedBelowQuadratureThreshold_converges() throws MaxIterationsExceededException {
        final var g = new Gamma();

        for (var i = 1; i <= NUMBER_OF_SHAPE_STEPS; i++) {
            assertSeriesConverges(g, i * SHAPE_STEP);
        }
        assertSeriesConverges(g, Math.nextDown(QUADRATURE_THRESHOLD));
    }

    /**
     * Checks that P is one and Q is zero when the quadrature underflows in the upper tail, and that P is zero when
     * it underflows in the lower tail.
     *
     * @throws MaxIterationsExceededException if convergence is not reached.
     */
    @Test
    void gammp_whenQuadratureUnderflows_returnsTailLimit() throws MaxIterationsExceededException {
        final var g = new Gamma();

        assertEquals(1.0, g.gammp(LARGE_SHAPE, LARGE_X), 0.0);
        assertEquals(0.0, g.gammp(MEDIUM_SHAPE, SMALL_X), 0.0);
    }

    /**
     * Checks that Q is zero when the quadrature underflows in the upper tail, and that Q is one when it underflows
     * in the lower tail.
     *
     * @throws MaxIterationsExceededException if convergence is not reached.
     */
    @Test
    void gammq_whenQuadratureUnderflows_returnsTailLimit() throws MaxIterationsExceededException {
        final var g = new Gamma();

        assertEquals(0.0, g.gammq(LARGE_SHAPE, LARGE_X), 0.0);
        assertEquals(1.0, g.gammq(MEDIUM_SHAPE, SMALL_X), 0.0);
    }

    /**
     * Checks that the inverse is exact in the far lower tail, where P(1, x) is x and P(2, x) is x squared over 2.
     */
    @Test
    void invgammp_whenFarLowerTail_returnsKnownValues() throws MaxIterationsExceededException {
        final var gamma = new Gamma();

        for (final var p : new double[]{1e-300, 1e-100, 1e-20}) {
            assertEquals(p, gamma.invgammp(p, 1.0), 1e-12 * p);
            final var expected = Math.sqrt(2.0 * p);
            assertEquals(expected, gamma.invgammp(p, 2.0), 1e-9 * expected);
        }
    }

    /**
     * Checks that the inverse never returns NaN and inverts P(a, x) for very small probabilities.
     */
    @Test
    void invgammp_whenVerySmallP_invertsGammp() throws MaxIterationsExceededException {
        final var gamma = new Gamma();

        for (final var a : new double[]{1.0, 2.5, 50.0, 99.9, 250.0, 5000.0}) {
            for (final var p : new double[]{1e-300, 1e-200, 1e-100, 1e-50, 1e-20, 1e-10}) {
                final var x = gamma.invgammp(p, a);

                assertTrue(x > 0.0 && Double.isFinite(x));
                assertEquals(p, gamma.gammp(a, x), 1e-9 * p);
            }
        }
    }

    /**
     * Checks that the tables of factorials are complete when they are first read from several threads.
     */
    @Test
    void factln_whenCalledFromSeveralThreads_returnsSameValues() throws InterruptedException {
        final var threads = new Thread[8];
        final var failures = new AtomicInteger();
        for (var i = 0; i < threads.length; i++) {
            threads[i] = new Thread(() -> {
                for (var n = 0; n < Gamma.MAX_CACHED_LOG_FACTORIALS; n++) {
                    if (Gamma.factln(n) != Gamma.gammln(n + 1.0) || n <= 170 && Gamma.factrl(n) < 1.0) {
                        failures.incrementAndGet();
                    }
                }
            });
            threads[i].start();
        }
        for (final var thread : threads) {
            thread.join();
        }

        assertEquals(0, failures.get());
    }

    /**
     * Checks that the inverse incomplete gamma function inverts gammp for large shape parameters.
     *
     * @throws MaxIterationsExceededException if convergence is not reached.
     */
    @Test
    void invgammp_whenLargeA_returnsOriginalX() throws MaxIterationsExceededException {
        final var g = new Gamma();

        for (final var a : new double[]{60.0, 80.0, 99.5}) {
            for (final var x : new double[]{a - 5.0, a, a + 5.0}) {
                assertEquals(x, g.invgammp(g.gammp(a, x), a), ABSOLUTE_ERROR);
            }
        }
    }

    /**
     * Checks that the inverse incomplete gamma function inverts gammp.
     *
     * @throws MaxIterationsExceededException if convergence is not reached.
     */
    @Test
    void invgammp_whenGammpValues_returnsOriginalX() throws MaxIterationsExceededException {
        final var g = new Gamma();

        assertEquals(2.0, g.invgammp(g.gammp(1.0, 2.0), 1.0), ABSOLUTE_ERROR);
        assertEquals(3.0, g.invgammp(g.gammp(2.0, 3.0), 2.0), ABSOLUTE_ERROR);
        assertEquals(4.0, g.invgammp(g.gammp(3.0, 4.0), 3.0), ABSOLUTE_ERROR);
    }

    /**
     * Checks that a deserialized instance keeps the cached logarithm of the gamma function and gives the same results.
     *
     * @throws IOException                    if serialization fails.
     * @throws ClassNotFoundException         if deserialization fails.
     * @throws MaxIterationsExceededException if convergence is not reached.
     */
    @Test
    void serialization_whenRoundTrip_preservesStateAndResults()
            throws IOException, ClassNotFoundException, MaxIterationsExceededException {
        final var g = new Gamma();
        g.gammp(MEDIUM_SHAPE, LARGE_SHAPE);

        final var bytes = SerializationHelper.serialize(g);
        final var result = SerializationHelper.<Gamma>deserialize(bytes);

        assertNotSame(g, result);
        assertEquals(g.getGln(), result.getGln(), 0.0);
        assertEquals(g.gammp(MEDIUM_SHAPE, LARGE_SHAPE), result.gammp(MEDIUM_SHAPE, LARGE_SHAPE), 0.0);
    }

    /**
     * Asserts that P and Q are computed and are complementary for several values of x in (0, a + 1).
     *
     * @param g instance to be evaluated.
     * @param a shape parameter.
     * @throws MaxIterationsExceededException if convergence is not reached.
     */
    private static void assertSeriesConverges(final Gamma g, final double a) throws MaxIterationsExceededException {
        final var limit = a + 1.0;
        for (var i = 1; i < NUMBER_OF_SERIES_POINTS; i++) {
            final var x = limit * i / NUMBER_OF_SERIES_POINTS;
            assertEquals(1.0, g.gammp(a, x) + g.gammq(a, x), ABSOLUTE_ERROR);
        }
        final var x = Math.nextDown(limit);
        assertEquals(1.0, g.gammp(a, x) + g.gammq(a, x), ABSOLUTE_ERROR);
    }
}
