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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link ChiSqDist}.
 */
class ChiSqDistTest {

    private static final double MIN_RANDOM_VALUE = 0.0;
    private static final double MAX_RANDOM_VALUE = 10.0;

    private static final double ABSOLUTE_ERROR = 1e-6;

    private static final int MAX_DEGREES_OF_FREEDOM = 400;
    private static final int NUMBER_OF_STEPS = 100;
    private static final double STEP_FACTOR = 0.1;
    private static final int MIN_DEGREES_OF_FREEDOM_FOR_UPPER_TAIL = 10;
    private static final double ROUNDING_ERROR = 1e-12;

    private static final double SWITCH_DEGREES_OF_FREEDOM = 200.0;
    private static final int MAX_SWITCH_VALUE = 3000;

    private static final double SMALL_VALUE = 1e-9;
    private static final double RELATIVE_ERROR = 1e-10;

    /**
     * Reference values computed with 250-digit decimal arithmetic, as {nu, x, cdf}.
     */
    private static final double[][] KNOWN_VALUES = {
            {190.0, 1.0, 1.48994930725320905e-177},
            {150.0, 150.0, 5.15356399039643032e-01},
            {198.0, 198.0, 5.13365802330790433e-01},
            {200.0, 200.0, 5.13298798279148705e-01},
            {200.0, 100.0, 3.20006532458512524e-10},
            {400.0, 400.0, 5.09403418007236319e-01}
    };

    /**
     * Checks that the constructor stores the degrees of freedom.
     */
    @Test
    void constructor_whenValidNu_setsNu() {
        final var randomizer = new UniformRandomizer();
        final var nu = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);

        final var dist = new ChiSqDist(nu);

        assertEquals(nu, dist.getNu(), 0.0);
    }

    /**
     * Checks that the constructor throws {@link IllegalArgumentException} for a zero degrees of freedom.
     */
    @Test
    void constructor_whenZeroNu_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new ChiSqDist(0.0));
    }

    /**
     * Checks that the initial degrees of freedom are returned.
     */
    @Test
    void getNu_whenInitialized_returnsInitialValue() {
        final var randomizer = new UniformRandomizer();
        final var nu = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);

        final var dist = new ChiSqDist(nu);

        assertEquals(nu, dist.getNu(), 0.0);
    }

    /**
     * Checks that new degrees of freedom are stored.
     */
    @Test
    void setNu_whenValid_updatesNu() {
        final var randomizer = new UniformRandomizer();
        final var nu = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
        final var nu2 = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);

        final var dist = new ChiSqDist(nu);

        dist.setNu(nu2);

        assertEquals(nu2, dist.getNu(), 0.0);
    }

    /**
     * Checks that a zero degrees of freedom throws {@link IllegalArgumentException}.
     */
    @Test
    void setNu_whenZero_throwsIllegalArgumentException() {
        final var dist = new ChiSqDist(randomNu());

        assertThrows(IllegalArgumentException.class, () -> dist.setNu(0.0));
    }

    /**
     * Checks that static and instance p.d.f. agree and vanish for very large values.
     */
    @Test
    void p_whenValidArguments_returnsConsistentValues() {
        final var randomizer = new UniformRandomizer();
        final var nu = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
        final var x2 = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);

        final var dist = new ChiSqDist(nu);

        assertEquals(ChiSqDist.p(x2, nu), dist.p(x2), 0.0);

        assertEquals(0.0, dist.p(Double.MAX_VALUE), ABSOLUTE_ERROR);
        assertEquals(0.0, ChiSqDist.p(Double.MAX_VALUE, nu), ABSOLUTE_ERROR);
    }

    /**
     * Checks that a zero value throws {@link IllegalArgumentException} in the instance p.d.f.
     */
    @Test
    void p_whenInstanceAndZeroValue_throwsIllegalArgumentException() {
        final var dist = new ChiSqDist(randomNu());

        assertThrows(IllegalArgumentException.class, () -> dist.p(0.0));
    }

    /**
     * Checks that a zero value throws {@link IllegalArgumentException} in the static p.d.f.
     */
    @Test
    void p_whenStaticAndZeroValue_throwsIllegalArgumentException() {
        final var nu = randomNu();

        assertThrows(IllegalArgumentException.class, () -> ChiSqDist.p(0.0, nu));
    }

    /**
     * Checks that a zero degrees of freedom throws {@link IllegalArgumentException} in the static p.d.f.
     */
    @Test
    void p_whenStaticAndZeroNu_throwsIllegalArgumentException() {
        final var x2 = randomNu();

        assertThrows(IllegalArgumentException.class, () -> ChiSqDist.p(x2, 0.0));
    }

    /**
     * Checks static/instance consistency, monotonicity and range of the c.d.f.
     */
    @Test
    void cdf_whenValidArguments_returnsConsistentMonotonicValuesInRange() throws MaxIterationsExceededException {
        final var randomizer = new UniformRandomizer();
        final var nu = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);

        final var x2a = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
        final var x2b = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);

        final var x2min = Math.min(x2a, x2b);
        final var x2max = Math.max(x2a, x2b);

        final var dist = new ChiSqDist(nu);

        // check correctness
        assertEquals(ChiSqDist.cdf(x2min, nu), dist.cdf(x2min), 0.0);
        assertEquals(ChiSqDist.cdf(x2max, nu), dist.cdf(x2max), 0.0);

        assertTrue(dist.cdf(x2min) <= dist.cdf(x2max));
        assertTrue(ChiSqDist.cdf(x2min, nu) <= ChiSqDist.cdf(x2max, nu));

        assertTrue(dist.cdf(x2min) >= 0.0 && dist.cdf(x2min) <= 1.0);
        assertTrue(dist.cdf(x2max) >= 0.0 && dist.cdf(x2max) <= 1.0);
    }

    /**
     * Checks that a negative value throws {@link IllegalArgumentException} in the instance c.d.f.
     */
    @Test
    void cdf_whenInstanceAndNegativeValue_throwsIllegalArgumentException() {
        final var dist = new ChiSqDist(randomNu());

        assertThrows(IllegalArgumentException.class, () -> dist.cdf(-1.0));
    }

    /**
     * Checks that a negative value throws {@link IllegalArgumentException} in the static c.d.f.
     */
    @Test
    void cdf_whenStaticAndNegativeValue_throwsIllegalArgumentException() {
        final var nu = randomNu();

        assertThrows(IllegalArgumentException.class, () -> ChiSqDist.cdf(-1.0, nu));
    }

    /**
     * Checks that a zero degrees of freedom throws {@link IllegalArgumentException} in the static c.d.f.
     */
    @Test
    void cdf_whenStaticAndZeroNu_throwsIllegalArgumentException() {
        final var x2 = randomNu();

        assertThrows(IllegalArgumentException.class, () -> ChiSqDist.cdf(x2, 0.0));
    }

    /**
     * Checks that the inverse c.d.f. is the inverse of the c.d.f. for instance and static methods.
     */
    @Test
    void invcdf_whenValidArguments_invertsCdf() throws MaxIterationsExceededException {
        final var randomizer = new UniformRandomizer();
        final var nu = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
        final var x2 = randomizer.nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
        final var p = randomizer.nextDouble(); //between 0.0 and 1.0

        final var dist = new ChiSqDist(nu);

        assertEquals(x2, dist.invcdf(dist.cdf(x2)), ABSOLUTE_ERROR);
        assertEquals(p, dist.cdf(dist.invcdf(p)), ABSOLUTE_ERROR);

        assertEquals(x2, ChiSqDist.invcdf(ChiSqDist.cdf(x2, nu), nu), ABSOLUTE_ERROR);
        assertEquals(p, ChiSqDist.cdf(ChiSqDist.invcdf(p, nu), nu), ABSOLUTE_ERROR);
    }

    /**
     * Checks that for every degrees of freedom from 1 to 400 the c.d.f. is computed, stays within [0, 1], does not
     * decrease and tends to one.
     *
     * @throws MaxIterationsExceededException if convergence is not reached.
     */
    @Test
    void cdf_whenWideRangeOfDegreesOfFreedom_returnsMonotonicValuesInRange() throws MaxIterationsExceededException {
        for (var nu = 1; nu <= MAX_DEGREES_OF_FREEDOM; nu++) {
            var previous = 0.0;
            for (var i = 0; i <= NUMBER_OF_STEPS; i++) {
                final var x = i * STEP_FACTOR * nu;

                final var value = ChiSqDist.cdf(x, nu);

                final var message = "nu = " + nu + ", x = " + x + ", cdf = " + value;
                assertTrue(value >= 0.0 && value <= 1.0, message);
                assertTrue(value >= previous - ROUNDING_ERROR, message);
                previous = value;
            }
            if (nu >= MIN_DEGREES_OF_FREEDOM_FOR_UPPER_TAIL) {
                assertEquals(1.0, previous, ABSOLUTE_ERROR, "nu = " + nu);
            }
        }
    }

    /**
     * Checks that the c.d.f. is continuous at 200 degrees of freedom, where the computation method changes.
     *
     * @throws MaxIterationsExceededException if convergence is not reached.
     */
    @Test
    void cdf_whenAroundMethodSwitch_isContinuous() throws MaxIterationsExceededException {
        final var below = Math.nextDown(SWITCH_DEGREES_OF_FREEDOM);

        for (var x = 0; x <= MAX_SWITCH_VALUE; x++) {
            assertEquals(ChiSqDist.cdf(x, below), ChiSqDist.cdf(x, SWITCH_DEGREES_OF_FREEDOM), ROUNDING_ERROR,
                    "x = " + x);
        }
    }

    /**
     * Checks that the c.d.f. matches reference values.
     *
     * @throws MaxIterationsExceededException if convergence is not reached.
     */
    @Test
    void cdf_whenKnownValues_returnsExpectedValues() throws MaxIterationsExceededException {
        for (final var knownValue : KNOWN_VALUES) {
            final var nu = knownValue[0];
            final var x = knownValue[1];
            final var expected = knownValue[2];
            final var tolerance = expected < SMALL_VALUE ? expected * RELATIVE_ERROR : ROUNDING_ERROR;

            assertEquals(expected, ChiSqDist.cdf(x, nu), tolerance, "nu = " + nu + ", x = " + x);
        }
    }

    /**
     * Checks that the inverse c.d.f. inverts the c.d.f. for large degrees of freedom.
     *
     * @throws MaxIterationsExceededException if convergence is not reached.
     */
    @Test
    void invcdf_whenLargeDegreesOfFreedom_invertsCdf() throws MaxIterationsExceededException {
        for (final var nu : new double[]{150.0, 190.0, 199.0, 200.0, 300.0}) {
            for (final var p : new double[]{0.001, 0.1, 0.5, 0.9, 0.999}) {
                final var x = ChiSqDist.invcdf(p, nu);

                assertEquals(p, ChiSqDist.cdf(x, nu), ABSOLUTE_ERROR, "nu = " + nu + ", p = " + p);
            }
        }
    }

    /**
     * Checks that a zero degrees of freedom throws {@link IllegalArgumentException} in the static inverse c.d.f.
     */
    @Test
    void invcdf_whenStaticAndZeroNu_throwsIllegalArgumentException() {
        final var p = new UniformRandomizer().nextDouble();

        assertThrows(IllegalArgumentException.class, () -> ChiSqDist.invcdf(p, 0.0));
    }

    /**
     * Checks that probabilities outside the open interval (0, 1) throw {@link IllegalArgumentException} in the
     * static inverse c.d.f.
     */
    @Test
    void invcdf_whenStaticAndInvalidProbability_throwsIllegalArgumentException() {
        final var nu = randomNu();

        assertThrows(IllegalArgumentException.class, () -> ChiSqDist.invcdf(-1.0, nu));
        assertThrows(IllegalArgumentException.class, () -> ChiSqDist.invcdf(1.0, nu));
    }

    /**
     * Checks that probabilities outside the open interval (0, 1) throw {@link IllegalArgumentException} in the
     * instance inverse c.d.f.
     */
    @Test
    void invcdf_whenInstanceAndInvalidProbability_throwsIllegalArgumentException() {
        final var dist = new ChiSqDist(randomNu());

        assertThrows(IllegalArgumentException.class, () -> dist.invcdf(-1.0));
        assertThrows(IllegalArgumentException.class, () -> dist.invcdf(1.0));
    }

    private static double randomNu() {
        return new UniformRandomizer().nextDouble(MIN_RANDOM_VALUE, MAX_RANDOM_VALUE);
    }
}
