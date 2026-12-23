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
 * Unit tests for {@link RayleighDist}.
 */
class RayleighDistTest {

    /**
     * Scale parameter used by most tests.
     */
    private static final double SIG = 2.5;

    /**
     * Scale parameter of the instance overwritten in copy tests.
     */
    private static final double OTHER_SIG = 0.75;

    /**
     * Relative tolerance of the comparisons with reference values.
     */
    private static final double TOLERANCE = 1e-10;

    /**
     * Points where the distribution is evaluated.
     */
    private static final double[] POINTS = {1e-8, 0.5, 2.5, 7.5, 30.0};

    /**
     * Density at each of {@link #POINTS}, computed with 60-digit arithmetic.
     */
    private static final double[] DENSITIES = {1.60000000000000000207e-9, 7.84158938645404241777e-2,
            2.42612263885053369442e-1, 1.33307958458907677954e-2, 2.58248935681014643863e-31};

    /**
     * C.d.f. at each of {@link #POINTS}, computed with 60-digit arithmetic.
     */
    private static final double[] CUMULATIVES = {8.00000000000000030276e-18, 1.98013266932446977792e-2,
            3.93469340287366576396e-1, 9.88891003461757693504e-1, 1.0};

    /**
     * Probabilities where the inverse c.d.f. is evaluated.
     */
    private static final double[] PROBABILITIES = {1e-10, 0.3, 0.5, 0.999};

    /**
     * Inverse c.d.f. at each of {@link #PROBABILITIES}, computed with 60-digit arithmetic.
     */
    private static final double[] QUANTILES = {3.53553390602112603406e-5, 2.11150107725147858570,
            2.94352505628868672753, 9.29230547212459551999};

    /**
     * Mean for {@link #SIG}, computed with 60-digit arithmetic.
     */
    private static final double MEAN = 3.13328534328875062802;

    /**
     * Variance for {@link #SIG}, computed with 60-digit arithmetic.
     */
    private static final double VARIANCE = 2.68252295753189612980;

    /**
     * Points where round trips and derivatives are checked.
     */
    private static final double[] INTERIOR_POINTS = {0.5, 1.0, 2.5, 5.0, 7.5};

    /**
     * Step of the five-point central difference.
     */
    private static final double STEP = 1e-3;

    /**
     * Weight of the nearest samples in the five-point central difference.
     */
    private static final double NEAR_WEIGHT = 8.0;

    /**
     * Denominator factor of the five-point central difference.
     */
    private static final double STENCIL_DENOMINATOR = 12.0;

    /**
     * Invalid values of the scale parameter.
     */
    private static final double[] INVALID_SIGS = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY,
            Double.NEGATIVE_INFINITY};

    /**
     * Values outside the domain of the inverse c.d.f.
     */
    private static final double[] INVALID_PROBABILITIES = {0.0, 1.0, -0.5, 1.5, Double.NaN};

    /**
     * Checks that the constructor stores the scale parameter.
     */
    @Test
    void constructor_whenValidSig_setsValue() {
        final var dist = new RayleighDist(SIG);

        assertEquals(SIG, dist.getSig(), 0.0);
    }

    /**
     * Checks that the constructor rejects non-positive and non-finite scale parameters.
     */
    @Test
    void constructor_whenInvalidSig_throwsIllegalArgumentException() {
        for (final var sig : INVALID_SIGS) {
            assertThrows(IllegalArgumentException.class, () -> new RayleighDist(sig));
        }
    }

    /**
     * Checks that the copy constructor creates an independent instance with the same state.
     */
    @Test
    void constructor_whenOtherInstance_copiesState() {
        final var source = new RayleighDist(SIG);

        final var dist = new RayleighDist(source);
        source.setSig(OTHER_SIG);

        assertEquals(SIG, dist.getSig(), 0.0);
    }

    /**
     * Checks that the copy constructor rejects a null instance.
     */
    @Test
    void constructor_whenNullInstance_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new RayleighDist((RayleighDist) null));
    }

    /**
     * Checks that a new scale parameter can be set.
     */
    @Test
    void setSig_whenValidValue_updatesValue() {
        final var dist = new RayleighDist(SIG);

        dist.setSig(OTHER_SIG);

        assertEquals(OTHER_SIG, dist.getSig(), 0.0);
    }

    /**
     * Checks that an invalid scale parameter is rejected and the instance is not modified.
     */
    @Test
    void setSig_whenInvalidValue_throwsAndKeepsState() {
        final var dist = new RayleighDist(SIG);

        for (final var sig : INVALID_SIGS) {
            assertThrows(IllegalArgumentException.class, () -> dist.setSig(sig));
        }
        assertEquals(SIG, dist.getSig(), 0.0);
    }

    /**
     * Checks the density against reference values.
     */
    @Test
    void p_whenInsideSupport_returnsReferenceValue() {
        for (var i = 0; i < POINTS.length; i++) {
            assertRelative(DENSITIES[i], RayleighDist.p(POINTS[i], SIG));
        }
    }

    /**
     * Checks the c.d.f. against reference values.
     */
    @Test
    void cdf_whenInsideSupport_returnsReferenceValue() {
        for (var i = 0; i < POINTS.length; i++) {
            assertRelative(CUMULATIVES[i], RayleighDist.cdf(POINTS[i], SIG));
        }
    }

    /**
     * Checks the inverse c.d.f. against reference values.
     */
    @Test
    void invcdf_whenValidProbability_returnsReferenceValue() {
        for (var i = 0; i < PROBABILITIES.length; i++) {
            assertRelative(QUANTILES[i], RayleighDist.invcdf(PROBABILITIES[i], SIG));
        }
    }

    /**
     * Checks that the instance density delegates to the static one.
     */
    @Test
    void p_whenInstanceMethod_matchesStaticMethod() {
        final var dist = new RayleighDist(SIG);

        for (final var x : POINTS) {
            assertEquals(RayleighDist.p(x, SIG), dist.p(x), 0.0);
        }
    }

    /**
     * Checks that the instance c.d.f. delegates to the static one.
     */
    @Test
    void cdf_whenInstanceMethod_matchesStaticMethod() {
        final var dist = new RayleighDist(SIG);

        for (final var x : POINTS) {
            assertEquals(RayleighDist.cdf(x, SIG), dist.cdf(x), 0.0);
        }
    }

    /**
     * Checks that the instance inverse c.d.f. delegates to the static one.
     */
    @Test
    void invcdf_whenInstanceMethod_matchesStaticMethod() {
        final var dist = new RayleighDist(SIG);

        for (final var probability : PROBABILITIES) {
            assertEquals(RayleighDist.invcdf(probability, SIG), dist.invcdf(probability), 0.0);
        }
    }

    /**
     * Checks the density below and at the lower end of the support and at infinities.
     */
    @Test
    void p_whenOutsideSupportOrInfinite_returnsZero() {
        final var dist = new RayleighDist(SIG);

        assertEquals(0.0, dist.p(-1.0), 0.0);
        assertEquals(0.0, dist.p(0.0), 0.0);
        assertEquals(0.0, dist.p(Double.NEGATIVE_INFINITY), 0.0);
        assertEquals(0.0, dist.p(Double.POSITIVE_INFINITY), 0.0);
    }

    /**
     * Checks that the density does not become NaN for huge ratios between point and scale.
     */
    @Test
    void p_whenRatioOverflows_returnsZero() {
        assertEquals(0.0, RayleighDist.p(Double.MAX_VALUE, Double.MIN_NORMAL), 0.0);
        assertEquals(0.0, RayleighDist.p(Double.MAX_VALUE, 0.5), 0.0);
    }

    /**
     * Checks that the density of NaN is NaN.
     */
    @Test
    void p_whenNaN_returnsNaN() {
        assertTrue(Double.isNaN(RayleighDist.p(Double.NaN, SIG)));
    }

    /**
     * Checks the c.d.f. below the support and at infinities.
     */
    @Test
    void cdf_whenOutsideSupportOrInfinite_returnsZeroOrOne() {
        final var dist = new RayleighDist(SIG);

        assertEquals(0.0, dist.cdf(-1.0), 0.0);
        assertEquals(0.0, dist.cdf(0.0), 0.0);
        assertEquals(0.0, dist.cdf(Double.NEGATIVE_INFINITY), 0.0);
        assertEquals(1.0, dist.cdf(Double.POSITIVE_INFINITY), 0.0);
    }

    /**
     * Checks that the c.d.f. of NaN is NaN.
     */
    @Test
    void cdf_whenNaN_returnsNaN() {
        assertTrue(Double.isNaN(RayleighDist.cdf(Double.NaN, SIG)));
    }

    /**
     * Checks that the static p method rejects invalid scale parameters.
     */
    @Test
    void p_whenInvalidSig_throwsIllegalArgumentException() {
        for (final var sig : INVALID_SIGS) {
            assertThrows(IllegalArgumentException.class, () -> RayleighDist.p(SIG, sig));
        }
    }

    /**
     * Checks that the static cdf method rejects invalid scale parameters.
     */
    @Test
    void cdf_whenInvalidSig_throwsIllegalArgumentException() {
        for (final var sig : INVALID_SIGS) {
            assertThrows(IllegalArgumentException.class, () -> RayleighDist.cdf(SIG, sig));
        }
    }

    /**
     * Checks that the static invcdf method rejects invalid scale parameters.
     */
    @Test
    void invcdf_whenInvalidSig_throwsIllegalArgumentException() {
        for (final var sig : INVALID_SIGS) {
            assertThrows(IllegalArgumentException.class, () -> RayleighDist.invcdf(PROBABILITIES[1], sig));
        }
    }

    /**
     * Checks that probabilities outside (0, 1) are rejected.
     */
    @Test
    void invcdf_whenProbabilityOutsideDomain_throwsIllegalArgumentException() {
        final var dist = new RayleighDist(SIG);

        for (final var probability : INVALID_PROBABILITIES) {
            assertThrows(IllegalArgumentException.class, () -> dist.invcdf(probability));
            assertThrows(IllegalArgumentException.class, () -> RayleighDist.invcdf(probability, SIG));
        }
    }

    /**
     * Checks that the inverse c.d.f. inverts the c.d.f.
     */
    @Test
    void invcdf_whenAppliedToCdf_returnsOriginalPoint() {
        final var dist = new RayleighDist(SIG);

        for (final var x : INTERIOR_POINTS) {
            assertRelative(x, dist.invcdf(dist.cdf(x)));
        }
    }

    /**
     * Checks that the density is the derivative of the c.d.f.
     */
    @Test
    void p_whenComparedWithCentralDifferenceOfCdf_matches() {
        final var dist = new RayleighDist(SIG);

        for (final var x : INTERIOR_POINTS) {
            final var near = dist.cdf(x + STEP) - dist.cdf(x - STEP);
            final var far = dist.cdf(x + 2.0 * STEP) - dist.cdf(x - 2.0 * STEP);
            final var derivative = (NEAR_WEIGHT * near - far) / (STENCIL_DENOMINATOR * STEP);

            assertRelative(derivative, dist.p(x));
        }
    }

    /**
     * Checks the mean against its reference value.
     */
    @Test
    void getMean_whenCalled_returnsReferenceValue() {
        assertRelative(MEAN, new RayleighDist(SIG).getMean());
    }

    /**
     * Checks the variance against its reference value.
     */
    @Test
    void getVariance_whenCalled_returnsReferenceValue() {
        assertRelative(VARIANCE, new RayleighDist(SIG).getVariance());
    }

    /**
     * Checks that an instance survives a serialization round trip.
     */
    @Test
    void constructor_whenSerializedAndDeserialized_preservesState() throws IOException, ClassNotFoundException {
        final var dist = new RayleighDist(SIG);

        final var bytes = SerializationHelper.serialize(dist);
        final var result = SerializationHelper.<RayleighDist>deserialize(bytes);

        assertNotSame(dist, result);
        assertEquals(SIG, result.getSig(), 0.0);
    }

    /**
     * Checks that copy returns an independent instance with the same state.
     */
    @Test
    void copy_whenCalled_returnsIndependentEqualInstance() {
        final var dist = new RayleighDist(SIG);

        final var result = dist.copy();

        assertNotSame(dist, result);
        assertEquals(SIG, result.getSig(), 0.0);
        result.setSig(OTHER_SIG);
        assertEquals(SIG, dist.getSig(), 0.0);
    }

    /**
     * Checks that copyFrom copies the state without linking both instances.
     */
    @Test
    void copyFrom_whenOtherInstance_copiesState() {
        final var source = new RayleighDist(SIG);
        final var result = new RayleighDist(OTHER_SIG);

        result.copyFrom(source);

        assertEquals(SIG, result.getSig(), 0.0);
        source.setSig(OTHER_SIG);
        assertEquals(SIG, result.getSig(), 0.0);
    }

    /**
     * Checks that copyFrom rejects a null instance.
     */
    @Test
    void copyFrom_whenNull_throwsNullPointerException() {
        final var dist = new RayleighDist(SIG);

        assertThrows(NullPointerException.class, () -> dist.copyFrom(null));
        assertEquals(SIG, dist.getSig(), 0.0);
    }

    /**
     * Checks that copyFrom on the same instance has no effect.
     */
    @Test
    void copyFrom_whenSameInstance_keepsState() {
        final var dist = new RayleighDist(SIG);

        dist.copyFrom(dist);

        assertEquals(SIG, dist.getSig(), 0.0);
    }

    /**
     * Checks that copyTo copies the state without linking both instances.
     */
    @Test
    void copyTo_whenOtherInstance_copiesState() {
        final var source = new RayleighDist(SIG);
        final var result = new RayleighDist(OTHER_SIG);

        source.copyTo(result);

        assertEquals(SIG, result.getSig(), 0.0);
        source.setSig(OTHER_SIG);
        assertEquals(SIG, result.getSig(), 0.0);
    }

    /**
     * Checks that copyTo rejects a null instance.
     */
    @Test
    void copyTo_whenNull_throwsNullPointerException() {
        final var dist = new RayleighDist(SIG);

        assertThrows(NullPointerException.class, () -> dist.copyTo(null));
        assertEquals(SIG, dist.getSig(), 0.0);
    }

    /**
     * Checks that copyTo on the same instance has no effect.
     */
    @Test
    void copyTo_whenSameInstance_keepsState() {
        final var dist = new RayleighDist(SIG);

        dist.copyTo(dist);

        assertEquals(SIG, dist.getSig(), 0.0);
    }

    /**
     * Asserts that a value matches the expected one within the relative tolerance.
     *
     * @param expected expected value.
     * @param actual   actual value.
     */
    private static void assertRelative(final double expected, final double actual) {
        assertEquals(expected, actual, Math.abs(expected) * TOLERANCE);
    }
}
