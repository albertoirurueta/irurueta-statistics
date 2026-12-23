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

import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link GeometricDist}.
 */
class GeometricDistTest {

    /**
     * Success probability used in most tests.
     */
    private static final double PROB = 0.3;

    /**
     * Another success probability, used to check setters, copies and values.
     */
    private static final double OTHER_PROB = 0.75;

    /**
     * Very small success probability.
     */
    private static final double SMALL_PROB = 1e-9;

    /**
     * Relative tolerance of numerical comparisons.
     */
    private static final double RELATIVE_ERROR = 1e-10;

    /**
     * Largest number of values checked in the round trip of each distribution.
     */
    private static final int ROUND_TRIP_VALUES = 1000;

    /**
     * Largest c.d.f. value checked in the round trip, to avoid saturated values.
     */
    private static final double MAX_ROUND_TRIP_CDF = 1.0 - 1e-12;

    /**
     * Number of consecutive values checked.
     */
    private static final int STEPS = 15;

    /**
     * Values outside the open interval (0, 1).
     */
    private static final double[] INVALID_PROBABILITIES = {0.0, 1.0, -0.5, 1.5, Double.NaN,
            Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY};

    /**
     * Checks that the constructor stores the success probability.
     */
    @Test
    void constructor_whenValidProbability_setsProbability() {
        assertEquals(PROB, new GeometricDist(PROB).getSuccessProbability(), 0.0);
    }

    /**
     * Checks that the constructor rejects invalid success probabilities.
     */
    @Test
    void constructor_whenInvalidProbability_throwsIllegalArgumentException() {
        for (final var s : INVALID_PROBABILITIES) {
            assertThrows(IllegalArgumentException.class, () -> new GeometricDist(s));
        }
    }

    /**
     * Checks that the copy constructor creates an independent instance.
     */
    @Test
    void constructor_whenOtherInstance_copiesState() {
        final var dist = new GeometricDist(PROB);

        final var result = new GeometricDist(dist);
        dist.setSuccessProbability(OTHER_PROB);

        assertEquals(PROB, result.getSuccessProbability(), 0.0);
    }

    /**
     * Checks that the copy constructor rejects null.
     */
    @Test
    void constructor_whenOtherInstanceIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new GeometricDist((GeometricDist) null));
    }

    /**
     * Checks that the success probability can be changed.
     */
    @Test
    void setSuccessProbability_whenValidProbability_setsProbability() {
        final var dist = new GeometricDist(PROB);

        dist.setSuccessProbability(OTHER_PROB);

        assertEquals(OTHER_PROB, dist.getSuccessProbability(), 0.0);
    }

    /**
     * Checks that an invalid probability is rejected without modifying the instance.
     */
    @Test
    void setSuccessProbability_whenInvalidProbability_throwsAndKeepsProbability() {
        final var dist = new GeometricDist(PROB);

        for (final var s : INVALID_PROBABILITIES) {
            assertThrows(IllegalArgumentException.class, () -> dist.setSuccessProbability(s));
        }
        assertEquals(PROB, dist.getSuccessProbability(), 0.0);
    }

    /**
     * Checks mass values computed with 60-digit decimal arithmetic.
     */
    @Test
    void p_whenInsideSupport_returnsKnownValues() {
        assertRelative(0.3, GeometricDist.p(0, PROB));
        assertRelative(1.0290000000000000535e-1, GeometricDist.p(3, PROB));
        assertRelative(2.3937679889283607375e-4, GeometricDist.p(20, PROB));
        assertRelative(7.32421875e-4, GeometricDist.p(5, OTHER_PROB));
        assertRelative(9.9900049983287551679e-10, GeometricDist.p(1_000_000, SMALL_PROB));
    }

    /**
     * Checks c.d.f. values computed with 60-digit decimal arithmetic.
     */
    @Test
    void cdf_whenInsideSupport_returnsKnownValues() {
        assertRelative(0.3, GeometricDist.cdf(0, PROB));
        assertRelative(7.599000000000000199e-1, GeometricDist.cdf(3, PROB));
        assertRelative(9.9944145413591667371e-1, GeometricDist.cdf(20, PROB));
        assertRelative(9.99755859375e-1, GeometricDist.cdf(5, OTHER_PROB));
        assertRelative(1.00000000000000006228e-9, GeometricDist.cdf(0, SMALL_PROB));
        assertRelative(9.9950116612500857632e-4, GeometricDist.cdf(1_000_000, SMALL_PROB));
        assertRelative(3.99999999999399962893e-12, GeometricDist.cdf(3, 1e-12));
    }

    /**
     * Checks that the c.d.f. does not overflow at the largest value.
     */
    @Test
    void cdf_whenLargestValue_returnsOne() {
        assertEquals(1.0, GeometricDist.cdf(Integer.MAX_VALUE, PROB), 0.0);
        assertEquals(0.0, GeometricDist.p(Integer.MAX_VALUE, PROB), 0.0);
    }

    /**
     * Checks that p and cdf are zero for negative values.
     */
    @Test
    void p_whenBelowSupport_returnsZero() {
        assertEquals(0.0, GeometricDist.p(-1, PROB), 0.0);
        assertEquals(0.0, GeometricDist.p(Integer.MIN_VALUE, PROB), 0.0);
    }

    /**
     * Checks that cdf is zero for negative values.
     */
    @Test
    void cdf_whenBelowSupport_returnsZero() {
        assertEquals(0.0, GeometricDist.cdf(-1, PROB), 0.0);
        assertEquals(0.0, GeometricDist.cdf(Integer.MIN_VALUE, PROB), 0.0);
    }

    /**
     * Checks that static p rejects invalid success probabilities.
     */
    @Test
    void p_whenInvalidSuccessProbability_throwsIllegalArgumentException() {
        for (final var s : INVALID_PROBABILITIES) {
            assertThrows(IllegalArgumentException.class, () -> GeometricDist.p(1, s));
        }
    }

    /**
     * Checks that instance p delegates to the static method.
     */
    @Test
    void p_whenCalledOnInstance_matchesStaticMethod() {
        final var dist = new GeometricDist(PROB);

        assertEquals(GeometricDist.p(1, PROB), dist.p(1), 0.0);
    }

    /**
     * Checks that static cdf rejects invalid success probabilities.
     */
    @Test
    void cdf_whenInvalidSuccessProbability_throwsIllegalArgumentException() {
        for (final var s : INVALID_PROBABILITIES) {
            assertThrows(IllegalArgumentException.class, () -> GeometricDist.cdf(1, s));
        }
    }

    /**
     * Checks that instance cdf delegates to the static method.
     */
    @Test
    void cdf_whenCalledOnInstance_matchesStaticMethod() {
        final var dist = new GeometricDist(PROB);

        assertEquals(GeometricDist.cdf(1, PROB), dist.cdf(1), 0.0);
    }

    /**
     * Checks that static invcdf rejects invalid success probabilities.
     */
    @Test
    void invcdf_whenInvalidSuccessProbability_throwsIllegalArgumentException() {
        for (final var s : INVALID_PROBABILITIES) {
            assertThrows(IllegalArgumentException.class, () -> GeometricDist.invcdf(0.5, s));
        }
    }

    /**
     * Checks that instance invcdf delegates to the static method.
     */
    @Test
    void invcdf_whenCalledOnInstance_matchesStaticMethod() {
        final var dist = new GeometricDist(PROB);

        assertEquals(GeometricDist.invcdf(0.5, PROB), dist.invcdf(0.5), 0.0);
    }

    /**
     * Checks the domain of the inverse c.d.f.
     */
    @Test
    void invcdf_whenProbabilityOutOfDomain_throwsIllegalArgumentException() {
        final var dist = new GeometricDist(PROB);

        for (final var s : INVALID_PROBABILITIES) {
            assertThrows(IllegalArgumentException.class, () -> GeometricDist.invcdf(s, PROB));
            assertThrows(IllegalArgumentException.class, () -> dist.invcdf(s));
        }
    }

    /**
     * Checks quantiles computed with 60-digit decimal arithmetic.
     */
    @Test
    void invcdf_whenValidProbability_returnsKnownValues() {
        assertEquals(0, GeometricDist.invcdf(0.1, PROB));
        assertEquals(1, GeometricDist.invcdf(0.5, PROB));
        assertEquals(12, GeometricDist.invcdf(0.99, PROB));
        assertEquals(4, GeometricDist.invcdf(0.999, OTHER_PROB));
        assertEquals(693_146, GeometricDist.invcdf(0.5, 1e-6));
        assertEquals(693_147_180, GeometricDist.invcdf(0.5, SMALL_PROB));
    }

    /**
     * Checks that a very small success probability limits the result to the largest integer.
     */
    @Test
    void invcdf_whenVerySmallSuccessProbability_returnsMaxValue() {
        assertEquals(Integer.MAX_VALUE, GeometricDist.invcdf(0.5, 1e-12));
        assertEquals(Integer.MAX_VALUE, GeometricDist.invcdf(0.5, Double.MIN_VALUE));
        assertEquals(Integer.MAX_VALUE, GeometricDist.invcdf(Math.nextDown(1.0), Double.MIN_VALUE));
    }

    /**
     * Checks that the smallest value is returned where many consecutive values of the c.d.f. are equal.
     */
    @Test
    void invcdf_whenCdfSaturates_returnsSmallestValue() {
        final var s = 1e-6;
        final var p = 1.0 - 1e-15;

        final var k = GeometricDist.invcdf(p, s);

        assertTrue(GeometricDist.cdf(k, s) >= p);
        assertTrue(GeometricDist.cdf(k - 1, s) < p);
        // the closed form alone overshoots, because later values have the same c.d.f.
        assertTrue(k < Math.ceil(Math.log1p(-p) / Math.log1p(-s)) - 1.0);
    }

    /**
     * Checks that the smallest probability gives the first value of the support.
     */
    @Test
    void invcdf_whenSmallestProbability_returnsZero() {
        assertEquals(0, GeometricDist.invcdf(Double.MIN_VALUE, PROB));
    }

    /**
     * Checks that the inverse c.d.f. exactly inverts the c.d.f.
     */
    @Test
    void invcdf_whenAppliedToCdf_returnsOriginalValue() {
        for (final var s : new double[]{SMALL_PROB, 1e-3, 0.1, PROB, 0.5, OTHER_PROB, 0.99}) {
            final var dist = new GeometricDist(s);
            for (var k = 0; k < ROUND_TRIP_VALUES && dist.cdf(k) < MAX_ROUND_TRIP_CDF; k++) {
                assertEquals(k, dist.invcdf(dist.cdf(k)));
            }
        }
    }

    /**
     * Checks that a probability slightly above a step of the c.d.f. gives the next value.
     */
    @Test
    void invcdf_whenJustAboveStep_returnsNextValue() {
        final var dist = new GeometricDist(PROB);

        for (var k = 0; k < STEPS; k++) {
            assertEquals(k + 1, dist.invcdf(Math.nextUp(dist.cdf(k))));
        }
    }

    /**
     * Checks that the mass is the difference of consecutive c.d.f. values.
     */
    @Test
    void p_whenComparedWithDifferenceOfCdf_matches() {
        final var dist = new GeometricDist(PROB);

        for (var k = 0; k < STEPS; k++) {
            assertRelative(dist.cdf(k) - dist.cdf(k - 1), dist.p(k));
        }
    }

    /**
     * Checks the mean.
     */
    @Test
    void getMean_whenCalled_returnsExpectedValue() {
        assertRelative(2.33333333333333348136, new GeometricDist(PROB).getMean());
        assertRelative(9.99999998999999880791e8, new GeometricDist(SMALL_PROB).getMean());
    }

    /**
     * Checks the variance.
     */
    @Test
    void getVariance_whenCalled_returnsExpectedValue() {
        assertRelative(7.77777777777777856727, new GeometricDist(PROB).getVariance());
        assertRelative(9.99999998999999872e17, new GeometricDist(SMALL_PROB).getVariance());
    }

    /**
     * Checks the serialization round trip.
     */
    @Test
    void constructor_whenSerializedAndDeserialized_preservesState() throws IOException, ClassNotFoundException {
        final var dist = new GeometricDist(PROB);

        final var bytes = SerializationHelper.serialize(dist);
        final GeometricDist result = SerializationHelper.deserialize(bytes);

        assertNotSame(dist, result);
        assertEquals(PROB, result.getSuccessProbability(), 0.0);
    }

    /**
     * Checks that copy returns an independent instance.
     */
    @Test
    void copy_whenCalled_returnsIndependentInstanceWithSameState() {
        final var dist = new GeometricDist(PROB);

        final var result = dist.copy();

        assertNotSame(dist, result);
        assertEquals(PROB, result.getSuccessProbability(), 0.0);
        result.setSuccessProbability(OTHER_PROB);
        assertEquals(PROB, dist.getSuccessProbability(), 0.0);
    }

    /**
     * Checks that copyFrom replaces the state of the destination.
     */
    @Test
    void copyFrom_whenOtherInstance_copiesState() {
        final var dist = new GeometricDist(OTHER_PROB);
        final var other = new GeometricDist(PROB);

        dist.copyFrom(other);
        other.setSuccessProbability(OTHER_PROB);

        assertEquals(PROB, dist.getSuccessProbability(), 0.0);
    }

    /**
     * Checks that copyFrom rejects null.
     */
    @Test
    void copyFrom_whenNull_throwsNullPointerException() {
        final var dist = new GeometricDist(PROB);

        assertThrows(NullPointerException.class, () -> dist.copyFrom(null));
    }

    /**
     * Checks that copyFrom into itself has no effect.
     */
    @Test
    void copyFrom_whenSelf_keepsState() {
        final var dist = new GeometricDist(PROB);

        dist.copyFrom(dist);

        assertEquals(PROB, dist.getSuccessProbability(), 0.0);
    }

    /**
     * Checks that copyTo replaces the state of the destination.
     */
    @Test
    void copyTo_whenOtherInstance_copiesState() {
        final var dist = new GeometricDist(OTHER_PROB);
        final var other = new GeometricDist(PROB);

        other.copyTo(dist);
        other.setSuccessProbability(OTHER_PROB);

        assertEquals(PROB, dist.getSuccessProbability(), 0.0);
    }

    /**
     * Checks that copyTo rejects null.
     */
    @Test
    void copyTo_whenNull_throwsNullPointerException() {
        final var dist = new GeometricDist(PROB);

        assertThrows(NullPointerException.class, () -> dist.copyTo(null));
    }

    /**
     * Checks that copyTo into itself has no effect.
     */
    @Test
    void copyTo_whenSelf_keepsState() {
        final var dist = new GeometricDist(PROB);

        dist.copyTo(dist);

        assertEquals(PROB, dist.getSuccessProbability(), 0.0);
    }

    /**
     * Asserts that two values agree within the relative tolerance.
     *
     * @param expected expected value.
     * @param actual   actual value.
     */
    private static void assertRelative(final double expected, final double actual) {
        assertEquals(expected, actual, RELATIVE_ERROR * Math.abs(expected));
    }
}
