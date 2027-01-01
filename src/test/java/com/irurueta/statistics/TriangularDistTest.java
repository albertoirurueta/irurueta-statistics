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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link TriangularDist}.
 */
class TriangularDistTest {

    /**
     * Minimum of the tested distributions.
     */
    private static final double A = 1.0;

    /**
     * Maximum of the tested distributions.
     */
    private static final double B = 7.0;

    /**
     * Interior mode.
     */
    private static final double C = 3.0;

    /**
     * Relative tolerance.
     */
    private static final double TOLERANCE = 1e-10;

    /**
     * Step of central differences.
     */
    private static final double STEP = 1e-3;

    /**
     * The constructor stores the three parameters.
     */
    @Test
    void constructor_whenValidParameters_setsValues() {
        final var dist = new TriangularDist(A, B, C);

        assertParameters(A, B, C, dist);
    }

    /**
     * The constructor rejects parameters that are not finite, not ordered or whose width overflows.
     */
    @ParameterizedTest
    @CsvSource({
            "NaN, 7, 3", "-Infinity, 7, 3", "1, NaN, 3", "1, Infinity, 3", "1, 7, NaN", "1, 7, Infinity",
            "7, 1, 3", "1, 1, 1", "1, 7, 0.5", "1, 7, 7.5", "-1e308, 1e308, 0"
    })
    void constructor_whenInvalidParameters_throwsIllegalArgumentException(
            final double a, final double b, final double c) {
        assertThrows(IllegalArgumentException.class, () -> new TriangularDist(a, b, c));
    }

    /**
     * The setter replaces the three parameters.
     */
    @Test
    void setParameters_whenValid_setsValues() {
        final var dist = new TriangularDist(A, B, C);

        dist.setParameters(C, B + B, B);

        assertParameters(C, B + B, B, dist);
    }

    /**
     * A failed setter leaves the instance unmodified.
     */
    @Test
    void setParameters_whenInvalid_leavesInstanceUnmodified() {
        final var dist = new TriangularDist(A, B, C);

        assertThrows(IllegalArgumentException.class, () -> dist.setParameters(C, B, A));

        assertParameters(A, B, C, dist);
    }

    /**
     * The density matches the exact values with an interior mode.
     */
    @Test
    void p_whenInteriorMode_returnsKnownValues() {
        assertRelative(1.0 / 6.0, TriangularDist.p(2.0, A, B, C));
        assertRelative(1.0 / 3.0, TriangularDist.p(C, A, B, C));
        assertRelative(0.125, TriangularDist.p(5.5, A, B, C));
    }

    /**
     * The c.d.f. matches the exact values with an interior mode.
     */
    @Test
    void cdf_whenInteriorMode_returnsKnownValues() {
        assertRelative(1.0 / 12.0, TriangularDist.cdf(2.0, A, B, C));
        assertRelative(1.0 / 3.0, TriangularDist.cdf(C, A, B, C));
        assertRelative(0.90625, TriangularDist.cdf(5.5, A, B, C));
    }

    /**
     * The inverse c.d.f. matches the exact values with an interior mode.
     */
    @Test
    void invcdf_whenInteriorMode_returnsKnownValues() {
        assertRelative(2.0954451150103322, TriangularDist.invcdf(0.1, A, B, C));
        assertRelative(3.5358983848622454, TriangularDist.invcdf(0.5, A, B, C));
        assertRelative(5.450806661517033, TriangularDist.invcdf(0.9, A, B, C));
    }

    /**
     * The density matches the exact values when the mode is the minimum.
     */
    @Test
    void p_whenModeAtMinimum_returnsKnownValues() {
        assertRelative(5.0 / 18.0, TriangularDist.p(2.0, A, B, A));
        assertRelative(2.0 / 9.0, TriangularDist.p(3.0, A, B, A));
        assertRelative(1.0 / 12.0, TriangularDist.p(5.5, A, B, A));
    }

    /**
     * The c.d.f. matches the exact values when the mode is the minimum.
     */
    @Test
    void cdf_whenModeAtMinimum_returnsKnownValues() {
        assertRelative(11.0 / 36.0, TriangularDist.cdf(2.0, A, B, A));
        assertRelative(5.0 / 9.0, TriangularDist.cdf(3.0, A, B, A));
        assertRelative(0.9375, TriangularDist.cdf(5.5, A, B, A));
    }

    /**
     * The inverse c.d.f. matches the exact values when the mode is the minimum.
     */
    @Test
    void invcdf_whenModeAtMinimum_returnsKnownValues() {
        assertRelative(1.3079002116969172, TriangularDist.invcdf(0.1, A, B, A));
        assertRelative(2.757359312880715, TriangularDist.invcdf(0.5, A, B, A));
        assertRelative(5.102633403898973, TriangularDist.invcdf(0.9, A, B, A));
    }

    /**
     * The density matches the exact values when the mode is the maximum.
     */
    @Test
    void p_whenModeAtMaximum_returnsKnownValues() {
        assertRelative(1.0 / 18.0, TriangularDist.p(2.0, A, B, B));
        assertRelative(1.0 / 9.0, TriangularDist.p(3.0, A, B, B));
        assertRelative(0.25, TriangularDist.p(5.5, A, B, B));
    }

    /**
     * The c.d.f. matches the exact values when the mode is the maximum.
     */
    @Test
    void cdf_whenModeAtMaximum_returnsKnownValues() {
        assertRelative(1.0 / 36.0, TriangularDist.cdf(2.0, A, B, B));
        assertRelative(1.0 / 9.0, TriangularDist.cdf(3.0, A, B, B));
        assertRelative(0.5625, TriangularDist.cdf(5.5, A, B, B));
    }

    /**
     * The inverse c.d.f. matches the exact values when the mode is the maximum.
     */
    @Test
    void invcdf_whenModeAtMaximum_returnsKnownValues() {
        assertRelative(2.897366596101028, TriangularDist.invcdf(0.1, A, B, B));
        assertRelative(5.242640687119285, TriangularDist.invcdf(0.5, A, B, B));
        assertRelative(6.692099788303083, TriangularDist.invcdf(0.9, A, B, B));
    }

    /**
     * The c.d.f. keeps relative precision close to a mode at the minimum.
     */
    @Test
    void cdf_whenCloseToModeAtMinimum_keepsPrecision() {
        assertRelative(1.9999999999000000729e-10, TriangularDist.cdf(1e-10, 0.0, 1.0, 0.0));
    }

    /**
     * The inverse c.d.f. keeps relative precision for small probabilities.
     */
    @Test
    void invcdf_whenSmallProbabilityAndModeAtMinimum_keepsPrecision() {
        assertRelative(5.0000000000012498994e-13, TriangularDist.invcdf(1e-12, 0.0, 1.0, 0.0));
    }

    /**
     * The density at the ends of the support is its limit.
     */
    @Test
    void p_whenAtEndsOfSupport_returnsLimits() {
        assertEquals(0.0, TriangularDist.p(A, A, B, C), 0.0);
        assertEquals(0.0, TriangularDist.p(B, A, B, C), 0.0);
        assertRelative(1.0 / 3.0, TriangularDist.p(A, A, B, A));
        assertEquals(0.0, TriangularDist.p(B, A, B, A), 0.0);
        assertEquals(0.0, TriangularDist.p(A, A, B, B), 0.0);
        assertRelative(1.0 / 3.0, TriangularDist.p(B, A, B, B));
    }

    /**
     * Outside the support and at infinities the density is 0 and the c.d.f. is 0 below and 1 above.
     */
    @ParameterizedTest
    @CsvSource({"-Infinity, 0", "0.5, 0", "1, 0", "7, 1", "7.5, 1", "Infinity, 1"})
    void cdf_whenOutsideSupport_returnsZeroOrOne(final double x, final double expected) {
        for (final var mode : new double[]{A, C, B}) {
            assertEquals(expected, TriangularDist.cdf(x, A, B, mode), 0.0);
        }
    }

    /**
     * Outside the support and at infinities the density is 0.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NEGATIVE_INFINITY, 0.5, 7.5, Double.POSITIVE_INFINITY})
    void p_whenOutsideSupport_returnsZero(final double x) {
        for (final var mode : new double[]{A, C, B}) {
            assertEquals(0.0, TriangularDist.p(x, A, B, mode), 0.0);
        }
    }

    /**
     * A NaN evaluation point gives a NaN density.
     */
    @Test
    void p_whenNaN_returnsNaN() {
        assertTrue(Double.isNaN(TriangularDist.p(Double.NaN, A, B, C)));
    }

    /**
     * A NaN evaluation point gives a NaN c.d.f.
     */
    @Test
    void cdf_whenNaN_returnsNaN() {
        assertTrue(Double.isNaN(TriangularDist.cdf(Double.NaN, A, B, C)));
    }

    /**
     * The static p method rejects invalid parameters.
     */
    @Test
    void p_whenInvalidParameters_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> TriangularDist.p(0.5, B, A, C));
    }

    /**
     * The static cdf method rejects invalid parameters.
     */
    @Test
    void cdf_whenInvalidParameters_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> TriangularDist.cdf(0.5, B, A, C));
    }

    /**
     * The static invcdf method rejects invalid parameters.
     */
    @Test
    void invcdf_whenInvalidParameters_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> TriangularDist.invcdf(0.5, B, A, C));
    }

    /**
     * The inverse c.d.f. rejects values outside the open interval (0, 1).
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, -0.5, 0.0, 1.0, 1.5})
    void invcdf_whenProbabilityOutOfRange_throwsIllegalArgumentException(final double p) {
        final var dist = new TriangularDist(A, B, C);

        assertThrows(IllegalArgumentException.class, () -> dist.invcdf(p));
    }

    /**
     * The inverse c.d.f. recovers the point where the c.d.f. was evaluated, for every kind of mode.
     */
    @ParameterizedTest
    @ValueSource(doubles = {1.0, 3.0, 7.0})
    void invcdf_whenAppliedToCdf_returnsOriginalValue(final double mode) {
        final var dist = new TriangularDist(A, B, mode);

        for (final var x : new double[]{1.5, 2.5, 3.0, 4.5, 6.5}) {
            assertRelative(x, dist.invcdf(dist.cdf(x)));
        }
    }

    /**
     * The density matches the central difference of the c.d.f., for every kind of mode.
     */
    @ParameterizedTest
    @ValueSource(doubles = {1.0, 3.0, 7.0})
    void p_whenComparedWithCentralDifferenceOfCdf_matches(final double mode) {
        final var dist = new TriangularDist(A, B, mode);

        // points are away from the modes, where the c.d.f. is exactly quadratic
        for (final var x : new double[]{1.5, 2.5, 4.5, 6.5}) {
            final var difference = (dist.cdf(x + STEP) - dist.cdf(x - STEP)) / (2.0 * STEP);
            assertRelative(difference, dist.p(x));
        }
    }

    /**
     * The instance p method matches the static one.
     */
    @Test
    void p_whenInstanceMethod_matchesStaticMethod() {
        final var dist = new TriangularDist(A, B, C);

        assertEquals(TriangularDist.p(2.5, A, B, C), dist.p(2.5), 0.0);
    }

    /**
     * The instance cdf method matches the static one.
     */
    @Test
    void cdf_whenInstanceMethod_matchesStaticMethod() {
        final var dist = new TriangularDist(A, B, C);

        assertEquals(TriangularDist.cdf(2.5, A, B, C), dist.cdf(2.5), 0.0);
    }

    /**
     * The instance invcdf method matches the static one.
     */
    @Test
    void invcdf_whenInstanceMethod_matchesStaticMethod() {
        final var dist = new TriangularDist(A, B, C);

        assertEquals(TriangularDist.invcdf(0.3, A, B, C), dist.invcdf(0.3), 0.0);
    }

    /**
     * The mean is the average of the parameters.
     */
    @Test
    void getMean_whenInteriorMode_returnsMean() {
        assertRelative(11.0 / 3.0, new TriangularDist(A, B, C).getMean());
    }

    /**
     * The variance matches the exact value.
     */
    @Test
    void getVariance_whenInteriorMode_returnsVariance() {
        assertRelative(14.0 / 9.0, new TriangularDist(A, B, C).getVariance());
    }

    /**
     * The variance does not cancel for parameters far from zero.
     */
    @Test
    void getVariance_whenParametersFarFromZero_keepsPrecision() {
        final var offset = 1e8;

        assertRelative(14.0 / 9.0, new TriangularDist(offset, offset + 6.0, offset + 2.0).getVariance());
    }

    /**
     * The copy constructor creates an independent instance with the same state.
     */
    @Test
    void constructor_whenCopy_createsIndependentEqualInstance() {
        final var source = new TriangularDist(A, B, C);

        final var result = new TriangularDist(source);
        source.setParameters(0.0, 1.0, 0.5);

        assertParameters(A, B, C, result);
    }

    /**
     * The copy constructor rejects null.
     */
    @Test
    void constructor_whenCopyOfNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new TriangularDist((TriangularDist) null));
    }

    /**
     * The copy has the same state and is independent.
     */
    @Test
    void copy_whenCalled_returnsIndependentEqualInstance() {
        final var source = new TriangularDist(A, B, C);

        final var result = source.copy();
        source.setParameters(0.0, 1.0, 0.5);

        assertNotSame(source, result);
        assertParameters(A, B, C, result);
    }

    /**
     * Copying from another instance replaces the state.
     */
    @Test
    void copyFrom_whenOtherInstance_copiesState() {
        final var source = new TriangularDist(A, B, C);
        final var result = new TriangularDist(0.0, 1.0, 0.5);

        result.copyFrom(source);

        assertParameters(A, B, C, result);
    }

    /**
     * Copying an instance into itself has no effect.
     */
    @Test
    void copyFrom_whenSelf_keepsState() {
        final var dist = new TriangularDist(A, B, C);

        dist.copyFrom(dist);

        assertParameters(A, B, C, dist);
    }

    /**
     * Copying from null is rejected and leaves the state.
     */
    @Test
    void copyFrom_whenNull_throwsNullPointerException() {
        final var dist = new TriangularDist(A, B, C);

        assertThrows(NullPointerException.class, () -> dist.copyFrom(null));
        assertParameters(A, B, C, dist);
    }

    /**
     * Copying into another instance replaces its state.
     */
    @Test
    void copyTo_whenOtherInstance_copiesState() {
        final var source = new TriangularDist(A, B, C);
        final var result = new TriangularDist(0.0, 1.0, 0.5);

        source.copyTo(result);

        assertParameters(A, B, C, result);
    }

    /**
     * Copying into null is rejected.
     */
    @Test
    void copyTo_whenNull_throwsNullPointerException() {
        final var dist = new TriangularDist(A, B, C);

        assertThrows(NullPointerException.class, () -> dist.copyTo(null));
    }

    /**
     * Serialization preserves the parameters.
     */
    @Test
    void serialization_whenRoundTrip_preservesState() throws IOException, ClassNotFoundException {
        final var dist = new TriangularDist(A, B, C);

        final var bytes = SerializationHelper.serialize(dist);
        final var result = SerializationHelper.<TriangularDist>deserialize(bytes);

        assertNotSame(dist, result);
        assertParameters(A, B, C, result);
    }

    /**
     * Checks a value with relative tolerance.
     *
     * @param expected expected value.
     * @param actual   actual value.
     */
    private static void assertRelative(final double expected, final double actual) {
        assertEquals(expected, actual, TOLERANCE * Math.abs(expected));
    }

    /**
     * Checks the parameters of a distribution.
     *
     * @param a    expected minimum.
     * @param b    expected maximum.
     * @param c    expected mode.
     * @param dist distribution to be checked.
     */
    private static void assertParameters(
            final double a, final double b, final double c, final TriangularDist dist) {
        assertEquals(a, dist.getA(), 0.0);
        assertEquals(b, dist.getB(), 0.0);
        assertEquals(c, dist.getC(), 0.0);
    }
}
