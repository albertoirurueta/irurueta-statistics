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
 * Unit tests for {@link ParetoDist}. Expected values were computed with 60 digit decimal arithmetic.
 */
class ParetoDistTest {
    /**
     * Scale parameter used by most tests.
     */
    private static final double XM = 2.5;

    /**
     * Shape parameter used by most tests.
     */
    private static final double ALPHA = 3.5;

    /**
     * Scale parameter of the distribution overwritten or modified by tests.
     */
    private static final double OTHER_XM = 0.75;

    /**
     * Shape parameter of the distribution overwritten or modified by tests.
     */
    private static final double OTHER_ALPHA = 1.25;

    /**
     * Relative tolerance of the computed values.
     */
    private static final double RELATIVE_ERROR = 1e-10;

    /**
     * Relative tolerance of the comparison against a numerical derivative.
     */
    private static final double DIFFERENCE_ERROR = 1e-6;

    /**
     * Step of the central difference.
     */
    private static final double STEP = 1e-5;

    /**
     * Point inside the support.
     */
    private static final double X = 4.0;

    /**
     * Point below the support.
     */
    private static final double BELOW = 2.0;

    /**
     * Probability inside its domain.
     */
    private static final double P = 0.3;

    /**
     * Points of the support with known values.
     */
    private static final double[] POINTS = {2.5, 3.0, 4.0, 25.0};

    /**
     * Densities at the known points.
     */
    private static final double[] DENSITIES = {1.4, 0.6163287523367031, 0.16888384720747875, 4.427188724235731e-5};

    /**
     * C.d.f. at the known points.
     */
    private static final double[] CUMULATIVES = {0.0, 0.47171821228282589, 0.80698988890573857, 0.99968377223398316};

    /**
     * Probabilities with known quantiles.
     */
    private static final double[] PROBABILITIES = {1e-12, 0.3, 0.5, 0.999999};

    /**
     * Quantiles of the known probabilities.
     */
    private static final double[] QUANTILES = {
            2.5000000000007143, 2.7682015757521481, 3.0475341355111886, 129.48686697971643};

    /**
     * Values rejected as parameters.
     */
    private static final double[] INVALID_PARAMETERS = {
            0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY};

    /**
     * Values rejected as probabilities.
     */
    private static final double[] INVALID_PROBABILITIES = {0.0, 1.0, -0.5, 1.5, Double.NaN};

    /**
     * Checks that the constructor stores the parameters.
     */
    @Test
    void constructor_whenValidParameters_setsParameters() {
        final var dist = new ParetoDist(XM, ALPHA);

        assertState(XM, ALPHA, dist);
    }

    /**
     * Checks that the constructor rejects invalid parameters.
     */
    @Test
    void constructor_whenInvalidParameters_throwsIllegalArgumentException() {
        for (final var value : INVALID_PARAMETERS) {
            assertThrows(IllegalArgumentException.class, () -> new ParetoDist(value, ALPHA));
            assertThrows(IllegalArgumentException.class, () -> new ParetoDist(XM, value));
        }
    }

    /**
     * Checks that the copy constructor creates an independent instance.
     */
    @Test
    void constructor_whenOtherInstance_copiesState() {
        final var dist = new ParetoDist(XM, ALPHA);

        final var result = new ParetoDist(dist);
        dist.setXm(OTHER_XM);
        dist.setAlpha(OTHER_ALPHA);

        assertState(XM, ALPHA, result);
    }

    /**
     * Checks that the copy constructor rejects null.
     */
    @Test
    void constructor_whenOtherInstanceIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new ParetoDist(null));
    }

    /**
     * Checks that the setter stores the value.
     */
    @Test
    void setXm_whenValid_setsValue() {
        final var dist = new ParetoDist(XM, ALPHA);

        dist.setXm(OTHER_XM);

        assertState(OTHER_XM, ALPHA, dist);
    }

    /**
     * Checks that the setter rejects invalid values without modifying the instance.
     */
    @Test
    void setXm_whenInvalid_throwsIllegalArgumentExceptionAndKeepsState() {
        final var dist = new ParetoDist(XM, ALPHA);

        for (final var value : INVALID_PARAMETERS) {
            assertThrows(IllegalArgumentException.class, () -> dist.setXm(value));
        }

        assertState(XM, ALPHA, dist);
    }

    /**
     * Checks that the setter stores the value.
     */
    @Test
    void setAlpha_whenValid_setsValue() {
        final var dist = new ParetoDist(XM, ALPHA);

        dist.setAlpha(OTHER_ALPHA);

        assertState(XM, OTHER_ALPHA, dist);
    }

    /**
     * Checks that the setter rejects invalid values without modifying the instance.
     */
    @Test
    void setAlpha_whenInvalid_throwsIllegalArgumentExceptionAndKeepsState() {
        final var dist = new ParetoDist(XM, ALPHA);

        for (final var value : INVALID_PARAMETERS) {
            assertThrows(IllegalArgumentException.class, () -> dist.setAlpha(value));
        }

        assertState(XM, ALPHA, dist);
    }

    /**
     * Checks p against known values, in its static and instance versions.
     */
    @Test
    void p_whenInsideDomain_returnsKnownValue() {
        final var dist = new ParetoDist(XM, ALPHA);

        for (var i = 0; i < POINTS.length; i++) {
            assertRelative(DENSITIES[i], ParetoDist.p(POINTS[i], XM, ALPHA));
            assertEquals(ParetoDist.p(POINTS[i], XM, ALPHA), dist.p(POINTS[i]), 0.0);
        }
    }

    /**
     * Checks that static p rejects invalid parameters.
     */
    @Test
    void p_whenInvalidParameters_throwsIllegalArgumentException() {
        for (final var value : INVALID_PARAMETERS) {
            assertThrows(IllegalArgumentException.class, () -> ParetoDist.p(X, value, ALPHA));
            assertThrows(IllegalArgumentException.class, () -> ParetoDist.p(X, XM, value));
        }
    }

    /**
     * Checks cdf against known values, in its static and instance versions.
     */
    @Test
    void cdf_whenInsideDomain_returnsKnownValue() {
        final var dist = new ParetoDist(XM, ALPHA);

        for (var i = 0; i < POINTS.length; i++) {
            assertRelative(CUMULATIVES[i], ParetoDist.cdf(POINTS[i], XM, ALPHA));
            assertEquals(ParetoDist.cdf(POINTS[i], XM, ALPHA), dist.cdf(POINTS[i]), 0.0);
        }
    }

    /**
     * Checks that static cdf rejects invalid parameters.
     */
    @Test
    void cdf_whenInvalidParameters_throwsIllegalArgumentException() {
        for (final var value : INVALID_PARAMETERS) {
            assertThrows(IllegalArgumentException.class, () -> ParetoDist.cdf(X, value, ALPHA));
            assertThrows(IllegalArgumentException.class, () -> ParetoDist.cdf(X, XM, value));
        }
    }

    /**
     * Checks invcdf against known values, in its static and instance versions.
     */
    @Test
    void invcdf_whenInsideDomain_returnsKnownValue() {
        final var dist = new ParetoDist(XM, ALPHA);

        for (var i = 0; i < PROBABILITIES.length; i++) {
            assertRelative(QUANTILES[i], ParetoDist.invcdf(PROBABILITIES[i], XM, ALPHA));
            assertEquals(ParetoDist.invcdf(PROBABILITIES[i], XM, ALPHA), dist.invcdf(PROBABILITIES[i]), 0.0);
        }
    }

    /**
     * Checks that static invcdf rejects invalid parameters.
     */
    @Test
    void invcdf_whenInvalidParameters_throwsIllegalArgumentException() {
        for (final var value : INVALID_PARAMETERS) {
            assertThrows(IllegalArgumentException.class, () -> ParetoDist.invcdf(P, value, ALPHA));
            assertThrows(IllegalArgumentException.class, () -> ParetoDist.invcdf(P, XM, value));
        }
    }

    /**
     * Checks p below the support.
     */
    @Test
    void p_whenBelowSupport_returnsZero() {
        final var dist = new ParetoDist(XM, ALPHA);

        assertEquals(0.0, dist.p(BELOW), 0.0);
        assertEquals(0.0, dist.p(0.0), 0.0);
        assertEquals(0.0, dist.p(-X), 0.0);
        assertEquals(0.0, dist.p(Double.NEGATIVE_INFINITY), 0.0);
    }

    /**
     * Checks p at positive infinity.
     */
    @Test
    void p_whenPositiveInfinity_returnsLimit() {
        assertEquals(0.0, new ParetoDist(XM, ALPHA).p(Double.POSITIVE_INFINITY), 0.0);
    }

    /**
     * Checks p at NaN.
     */
    @Test
    void p_whenNaN_returnsNaN() {
        assertTrue(Double.isNaN(new ParetoDist(XM, ALPHA).p(Double.NaN)));
    }

    /**
     * Checks cdf below the support.
     */
    @Test
    void cdf_whenBelowSupport_returnsZero() {
        final var dist = new ParetoDist(XM, ALPHA);

        assertEquals(0.0, dist.cdf(BELOW), 0.0);
        assertEquals(0.0, dist.cdf(0.0), 0.0);
        assertEquals(0.0, dist.cdf(-X), 0.0);
        assertEquals(0.0, dist.cdf(Double.NEGATIVE_INFINITY), 0.0);
    }

    /**
     * Checks cdf at positive infinity.
     */
    @Test
    void cdf_whenPositiveInfinity_returnsLimit() {
        assertEquals(1.0, new ParetoDist(XM, ALPHA).cdf(Double.POSITIVE_INFINITY), 0.0);
    }

    /**
     * Checks cdf at NaN.
     */
    @Test
    void cdf_whenNaN_returnsNaN() {
        assertTrue(Double.isNaN(new ParetoDist(XM, ALPHA).cdf(Double.NaN)));
    }

    /**
     * Checks that no cancellation happens next to the minimum value.
     */
    @Test
    void cdf_whenCloseToMinimum_keepsPrecision() {
        assertRelative(3.500000288803798e-10, ParetoDist.cdf(2.50000000025, XM, ALPHA));
    }

    /**
     * Checks values differing in too many orders of magnitude for their quotient to be representable.
     */
    @Test
    void cdf_whenQuotientOverflows_returnsKnownValue() {
        assertRelative(0.748811356849042, ParetoDist.cdf(1e300, 1e-300, 1e-3));
    }

    /**
     * Checks the density for values whose quotient is not representable.
     */
    @Test
    void p_whenQuotientOverflows_returnsKnownValue() {
        assertRelative(2.51188643150958e-304, ParetoDist.p(1e300, 1e-300, 1e-3));
    }

    /**
     * Checks that the density is the derivative of the c.d.f.
     */
    @Test
    void p_whenInsideSupport_matchesDerivativeOfCdf() {
        final var dist = new ParetoDist(XM, ALPHA);

        final var derivative = (dist.cdf(X + STEP) - dist.cdf(X - STEP)) / (2.0 * STEP);

        assertEquals(derivative, dist.p(X), DIFFERENCE_ERROR * derivative);
    }

    /**
     * Checks that probabilities outside (0, 1) are rejected.
     */
    @Test
    void invcdf_whenOutsideDomain_throwsIllegalArgumentException() {
        final var dist = new ParetoDist(XM, ALPHA);

        for (final var value : INVALID_PROBABILITIES) {
            assertThrows(IllegalArgumentException.class, () -> dist.invcdf(value));
            assertThrows(IllegalArgumentException.class, () -> ParetoDist.invcdf(value, XM, ALPHA));
        }
    }

    /**
     * Checks that invcdf is the inverse of cdf.
     */
    @Test
    void invcdf_whenAppliedToCdf_returnsOriginalValue() {
        final var dist = new ParetoDist(XM, ALPHA);

        assertRelative(X, dist.invcdf(dist.cdf(X)));
    }

    /**
     * Checks that the mean diverges for small shapes.
     */
    @Test
    void getMean_whenAlphaNotGreaterThanOne_returnsPositiveInfinity() {
        assertEquals(Double.POSITIVE_INFINITY, new ParetoDist(XM, 0.5).getMean(), 0.0);
        assertEquals(Double.POSITIVE_INFINITY, new ParetoDist(XM, 1.0).getMean(), 0.0);
    }

    /**
     * Checks the mean in the range where the variance diverges.
     */
    @Test
    void getMean_whenAlphaBetweenOneAndTwo_returnsFiniteValue() {
        assertRelative(7.5, new ParetoDist(XM, 1.5).getMean());
    }

    /**
     * Checks the mean for large shapes.
     */
    @Test
    void getMean_whenAlphaGreaterThanTwo_returnsKnownValue() {
        assertRelative(3.5, new ParetoDist(XM, ALPHA).getMean());
    }

    /**
     * Checks that the variance diverges for small shapes.
     */
    @Test
    void getVariance_whenAlphaNotGreaterThanOne_returnsPositiveInfinity() {
        assertEquals(Double.POSITIVE_INFINITY, new ParetoDist(XM, 0.5).getVariance(), 0.0);
        assertEquals(Double.POSITIVE_INFINITY, new ParetoDist(XM, 1.0).getVariance(), 0.0);
    }

    /**
     * Checks that the variance diverges up to shape two.
     */
    @Test
    void getVariance_whenAlphaBetweenOneAndTwo_returnsPositiveInfinity() {
        assertEquals(Double.POSITIVE_INFINITY, new ParetoDist(XM, 1.5).getVariance(), 0.0);
        assertEquals(Double.POSITIVE_INFINITY, new ParetoDist(XM, 2.0).getVariance(), 0.0);
    }

    /**
     * Checks the variance for large shapes.
     */
    @Test
    void getVariance_whenAlphaGreaterThanTwo_returnsKnownValue() {
        assertRelative(2.3333333333333335, new ParetoDist(XM, ALPHA).getVariance());
    }

    /**
     * Checks that instances survive serialization.
     */
    @Test
    void serialization_whenRoundTrip_preservesState() throws IOException, ClassNotFoundException {
        final var dist = new ParetoDist(XM, ALPHA);

        final ParetoDist result = SerializationHelper.deserialize(SerializationHelper.serialize(dist));

        assertNotSame(dist, result);
        assertState(XM, ALPHA, result);
    }

    /**
     * Checks that copy returns an independent instance.
     */
    @Test
    void copy_whenCalled_returnsIndependentInstanceWithSameState() {
        final var dist = new ParetoDist(XM, ALPHA);

        final var result = dist.copy();
        dist.setXm(OTHER_XM);
        dist.setAlpha(OTHER_ALPHA);

        assertNotSame(dist, result);
        assertState(XM, ALPHA, result);
    }

    /**
     * Checks that copyFrom copies the whole state.
     */
    @Test
    void copyFrom_whenOtherInstance_copiesState() {
        final var dist = new ParetoDist(XM, ALPHA);
        final var result = new ParetoDist(OTHER_XM, OTHER_ALPHA);

        result.copyFrom(dist);
        dist.setXm(OTHER_XM);
        dist.setAlpha(OTHER_ALPHA);

        assertState(XM, ALPHA, result);
    }

    /**
     * Checks that copyFrom rejects null.
     */
    @Test
    void copyFrom_whenNull_throwsNullPointerException() {
        final var dist = new ParetoDist(XM, ALPHA);

        assertThrows(NullPointerException.class, () -> dist.copyFrom(null));
    }

    /**
     * Checks that self copyFrom has no effect.
     */
    @Test
    void copyFrom_whenSameInstance_keepsState() {
        final var dist = new ParetoDist(XM, ALPHA);

        dist.copyFrom(dist);

        assertState(XM, ALPHA, dist);
    }

    /**
     * Checks that copyTo copies the whole state.
     */
    @Test
    void copyTo_whenOtherInstance_copiesState() {
        final var dist = new ParetoDist(XM, ALPHA);
        final var result = new ParetoDist(OTHER_XM, OTHER_ALPHA);

        dist.copyTo(result);
        dist.setXm(OTHER_XM);
        dist.setAlpha(OTHER_ALPHA);

        assertState(XM, ALPHA, result);
    }

    /**
     * Checks that copyTo rejects null.
     */
    @Test
    void copyTo_whenNull_throwsNullPointerException() {
        final var dist = new ParetoDist(XM, ALPHA);

        assertThrows(NullPointerException.class, () -> dist.copyTo(null));
    }

    /**
     * Checks that self copyTo has no effect.
     */
    @Test
    void copyTo_whenSameInstance_keepsState() {
        final var dist = new ParetoDist(XM, ALPHA);

        dist.copyTo(dist);

        assertState(XM, ALPHA, dist);
    }

    /**
     * Asserts the parameters of a distribution.
     *
     * @param xm    expected scale parameter.
     * @param alpha expected shape parameter.
     * @param dist  distribution to be checked.
     */
    private static void assertState(final double xm, final double alpha, final ParetoDist dist) {
        assertEquals(xm, dist.getXm(), 0.0);
        assertEquals(alpha, dist.getAlpha(), 0.0);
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
