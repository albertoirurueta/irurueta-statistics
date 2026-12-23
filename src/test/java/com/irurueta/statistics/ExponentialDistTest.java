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
 * Unit tests for {@link ExponentialDist}.
 */
class ExponentialDistTest {

    /**
     * Rate of the distribution used in most tests.
     */
    private static final double BETA = 2.5;

    /**
     * Another rate, used to check setters, copies and values.
     */
    private static final double OTHER_BETA = 0.4;

    /**
     * Relative tolerance of numerical comparisons.
     */
    private static final double RELATIVE_ERROR = 1e-10;

    /**
     * Step of the central difference.
     */
    private static final double STEP = 1e-5;

    /**
     * Relative tolerance of the central difference, limited by its truncation error.
     */
    private static final double DIFFERENCE_ERROR = 1e-8;

    /**
     * Checks that the constructor stores the rate.
     */
    @Test
    void constructor_whenValidRate_setsRate() {
        assertEquals(BETA, new ExponentialDist(BETA).getBeta(), 0.0);
    }

    /**
     * Checks that the constructor rejects invalid rates.
     */
    @Test
    void constructor_whenInvalidRate_throwsIllegalArgumentException() {
        for (final var beta : new double[]{0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class, () -> new ExponentialDist(beta));
        }
    }

    /**
     * Checks that the copy constructor creates an independent instance.
     */
    @Test
    void constructor_whenOtherInstance_copiesState() {
        final var dist = new ExponentialDist(BETA);

        final var result = new ExponentialDist(dist);
        dist.setBeta(OTHER_BETA);

        assertEquals(BETA, result.getBeta(), 0.0);
    }

    /**
     * Checks that the copy constructor rejects null.
     */
    @Test
    void constructor_whenOtherInstanceIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new ExponentialDist((ExponentialDist) null));
    }

    /**
     * Checks that the rate can be changed.
     */
    @Test
    void setBeta_whenValidRate_setsRate() {
        final var dist = new ExponentialDist(BETA);

        dist.setBeta(OTHER_BETA);

        assertEquals(OTHER_BETA, dist.getBeta(), 0.0);
    }

    /**
     * Checks that an invalid rate is rejected without modifying the instance.
     */
    @Test
    void setBeta_whenInvalidRate_throwsAndKeepsRate() {
        final var dist = new ExponentialDist(BETA);

        for (final var beta : new double[]{0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class, () -> dist.setBeta(beta));
        }
        assertEquals(BETA, dist.getBeta(), 0.0);
    }

    /**
     * Checks density values computed with 60-digit decimal arithmetic.
     */
    @Test
    void p_whenInsideSupport_returnsKnownValues() {
        assertRelative(0.33833820809153172973, ExponentialDist.p(0.8, BETA));
        assertRelative(0.0013827109253696839578, ExponentialDist.p(3.0, BETA));
        assertRelative(0.019914827347145577192, ExponentialDist.p(7.5, OTHER_BETA));
        assertRelative(2.4999999999937500000, ExponentialDist.p(1e-12, BETA));
    }

    /**
     * Checks the density at the finite end of the support.
     */
    @Test
    void p_whenAtOrigin_returnsRate() {
        assertEquals(BETA, ExponentialDist.p(0.0, BETA), 0.0);
    }

    /**
     * Checks c.d.f. values computed with 60-digit decimal arithmetic.
     */
    @Test
    void cdf_whenInsideSupport_returnsKnownValues() {
        assertRelative(0.86466471676338730811, ExponentialDist.cdf(0.8, BETA));
        assertRelative(0.99944691562985216642, ExponentialDist.cdf(3.0, BETA));
        assertRelative(0.95021293163213605702, ExponentialDist.cdf(7.5, OTHER_BETA));
        assertRelative(2.4999999999968750000e-12, ExponentialDist.cdf(1e-12, BETA));
    }

    /**
     * Checks quantiles computed with 60-digit decimal arithmetic.
     */
    @Test
    void invcdf_whenValidProbability_returnsKnownValues() {
        assertRelative(0.27725887222397812377, ExponentialDist.invcdf(0.5, BETA));
        assertRelative(1.8420680743952365472, ExponentialDist.invcdf(0.99, BETA));
        assertRelative(0.26340128914456575307, ExponentialDist.invcdf(0.1, OTHER_BETA));
        assertRelative(4.0000000000020000000e-13, ExponentialDist.invcdf(1e-12, BETA));
    }

    /**
     * Checks that p is zero below the support.
     */
    @Test
    void p_whenBelowSupport_returnsZero() {
        assertEquals(0.0, ExponentialDist.p(-1.0, BETA), 0.0);
        assertEquals(0.0, ExponentialDist.p(Double.NEGATIVE_INFINITY, BETA), 0.0);
    }

    /**
     * Checks that cdf is zero below the support.
     */
    @Test
    void cdf_whenBelowSupport_returnsZero() {
        assertEquals(0.0, ExponentialDist.cdf(-1.0, BETA), 0.0);
        assertEquals(0.0, ExponentialDist.cdf(Double.NEGATIVE_INFINITY, BETA), 0.0);
    }

    /**
     * Checks the density at positive infinity.
     */
    @Test
    void p_whenPositiveInfinity_returnsZero() {
        assertEquals(0.0, ExponentialDist.p(Double.POSITIVE_INFINITY, BETA), 0.0);
    }

    /**
     * Checks the c.d.f. at positive infinity.
     */
    @Test
    void cdf_whenPositiveInfinity_returnsOne() {
        assertEquals(1.0, ExponentialDist.cdf(Double.POSITIVE_INFINITY, BETA), 0.0);
    }

    /**
     * Checks that p propagates NaN.
     */
    @Test
    void p_whenNaN_returnsNaN() {
        assertTrue(Double.isNaN(ExponentialDist.p(Double.NaN, BETA)));
    }

    /**
     * Checks that cdf propagates NaN.
     */
    @Test
    void cdf_whenNaN_returnsNaN() {
        assertTrue(Double.isNaN(ExponentialDist.cdf(Double.NaN, BETA)));
    }

    /**
     * Checks that static p rejects invalid rates.
     */
    @Test
    void p_whenInvalidRate_throwsIllegalArgumentException() {
        for (final var beta : new double[]{0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class, () -> ExponentialDist.p(0.5, beta));
        }
    }

    /**
     * Checks that instance p delegates to the static method.
     */
    @Test
    void p_whenCalledOnInstance_matchesStaticMethod() {
        final var dist = new ExponentialDist(BETA);

        assertEquals(ExponentialDist.p(0.3, BETA), dist.p(0.3), 0.0);
    }

    /**
     * Checks that static cdf rejects invalid rates.
     */
    @Test
    void cdf_whenInvalidRate_throwsIllegalArgumentException() {
        for (final var beta : new double[]{0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class, () -> ExponentialDist.cdf(0.5, beta));
        }
    }

    /**
     * Checks that instance cdf delegates to the static method.
     */
    @Test
    void cdf_whenCalledOnInstance_matchesStaticMethod() {
        final var dist = new ExponentialDist(BETA);

        assertEquals(ExponentialDist.cdf(0.3, BETA), dist.cdf(0.3), 0.0);
    }

    /**
     * Checks that static invcdf rejects invalid rates.
     */
    @Test
    void invcdf_whenInvalidRate_throwsIllegalArgumentException() {
        for (final var beta : new double[]{0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY}) {
            assertThrows(IllegalArgumentException.class, () -> ExponentialDist.invcdf(0.5, beta));
        }
    }

    /**
     * Checks that instance invcdf delegates to the static method.
     */
    @Test
    void invcdf_whenCalledOnInstance_matchesStaticMethod() {
        final var dist = new ExponentialDist(BETA);

        assertEquals(ExponentialDist.invcdf(0.3, BETA), dist.invcdf(0.3), 0.0);
    }

    /**
     * Checks the domain of the inverse c.d.f.
     */
    @Test
    void invcdf_whenProbabilityOutOfDomain_throwsIllegalArgumentException() {
        final var dist = new ExponentialDist(BETA);

        for (final var p : new double[]{0.0, 1.0, -0.5, 1.5, Double.NaN}) {
            assertThrows(IllegalArgumentException.class, () -> ExponentialDist.invcdf(p, BETA));
            assertThrows(IllegalArgumentException.class, () -> dist.invcdf(p));
        }
    }

    /**
     * Checks that the inverse c.d.f. inverts the c.d.f.
     */
    @Test
    void invcdf_whenAppliedToCdf_returnsOriginalValue() {
        final var dist = new ExponentialDist(BETA);

        for (final var x : new double[]{1e-8, 0.1, 0.8, 2.0, 4.0}) {
            assertRelative(x, dist.invcdf(dist.cdf(x)));
        }
    }

    /**
     * Checks that the density is the derivative of the c.d.f.
     */
    @Test
    void p_whenComparedWithCentralDifferenceOfCdf_matches() {
        final var dist = new ExponentialDist(BETA);

        for (final var x : new double[]{0.1, 0.8, 2.0}) {
            final var difference = (dist.cdf(x + STEP) - dist.cdf(x - STEP)) / (2.0 * STEP);
            assertEquals(difference, dist.p(x), DIFFERENCE_ERROR * dist.p(x));
        }
    }

    /**
     * Checks the mean.
     */
    @Test
    void getMean_whenCalled_returnsInverseOfRate() {
        assertRelative(0.4, new ExponentialDist(BETA).getMean());
    }

    /**
     * Checks the variance.
     */
    @Test
    void getVariance_whenCalled_returnsInverseOfSquaredRate() {
        assertRelative(0.16, new ExponentialDist(BETA).getVariance());
    }

    /**
     * Checks the serialization round trip.
     */
    @Test
    void constructor_whenSerializedAndDeserialized_preservesState() throws IOException, ClassNotFoundException {
        final var dist = new ExponentialDist(BETA);

        final var bytes = SerializationHelper.serialize(dist);
        final ExponentialDist result = SerializationHelper.deserialize(bytes);

        assertNotSame(dist, result);
        assertEquals(BETA, result.getBeta(), 0.0);
    }

    /**
     * Checks that copy returns an independent instance.
     */
    @Test
    void copy_whenCalled_returnsIndependentInstanceWithSameState() {
        final var dist = new ExponentialDist(BETA);

        final var result = dist.copy();

        assertNotSame(dist, result);
        assertEquals(BETA, result.getBeta(), 0.0);
        result.setBeta(OTHER_BETA);
        assertEquals(BETA, dist.getBeta(), 0.0);
    }

    /**
     * Checks that copyFrom replaces the state of the destination.
     */
    @Test
    void copyFrom_whenOtherInstance_copiesState() {
        final var dist = new ExponentialDist(OTHER_BETA);
        final var other = new ExponentialDist(BETA);

        dist.copyFrom(other);

        assertEquals(BETA, dist.getBeta(), 0.0);
        other.setBeta(OTHER_BETA);
        assertEquals(BETA, dist.getBeta(), 0.0);
    }

    /**
     * Checks that copyFrom rejects null.
     */
    @Test
    void copyFrom_whenNull_throwsNullPointerException() {
        final var dist = new ExponentialDist(BETA);

        assertThrows(NullPointerException.class, () -> dist.copyFrom(null));
    }

    /**
     * Checks that copyFrom into itself has no effect.
     */
    @Test
    void copyFrom_whenSelf_keepsState() {
        final var dist = new ExponentialDist(BETA);

        dist.copyFrom(dist);

        assertEquals(BETA, dist.getBeta(), 0.0);
    }

    /**
     * Checks that copyTo replaces the state of the destination.
     */
    @Test
    void copyTo_whenOtherInstance_copiesState() {
        final var dist = new ExponentialDist(OTHER_BETA);
        final var other = new ExponentialDist(BETA);

        other.copyTo(dist);

        assertEquals(BETA, dist.getBeta(), 0.0);
        other.setBeta(OTHER_BETA);
        assertEquals(BETA, dist.getBeta(), 0.0);
    }

    /**
     * Checks that copyTo rejects null.
     */
    @Test
    void copyTo_whenNull_throwsNullPointerException() {
        final var dist = new ExponentialDist(BETA);

        assertThrows(NullPointerException.class, () -> dist.copyTo(null));
    }

    /**
     * Checks that copyTo into itself has no effect.
     */
    @Test
    void copyTo_whenSelf_keepsState() {
        final var dist = new ExponentialDist(BETA);

        dist.copyTo(dist);

        assertEquals(BETA, dist.getBeta(), 0.0);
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
