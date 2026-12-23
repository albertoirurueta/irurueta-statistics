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
 * Unit tests for {@link UniformDist}.
 */
class UniformDistTest {

    /**
     * Lower limit of the distribution under test.
     */
    private static final double A = 2.3;

    /**
     * Upper limit of the distribution under test.
     */
    private static final double B = 7.9;

    /**
     * Point inside the support where the distribution is evaluated.
     */
    private static final double X = 4.1;

    /**
     * Probability where the inverse c.d.f. is evaluated.
     */
    private static final double PROBABILITY = 0.3;

    /**
     * Density {@code 1 / (B - A)}, computed with 50 digit arithmetic.
     */
    private static final double EXPECTED_DENSITY = 0.17857142857142855;

    /**
     * C.d.f. at {@code X}, computed with 50 digit arithmetic.
     */
    private static final double EXPECTED_CDF = 0.32142857142857137;

    /**
     * Inverse c.d.f. at {@code PROBABILITY}, computed with 50 digit arithmetic.
     */
    private static final double EXPECTED_INVCDF = 3.98;

    /**
     * Mean, computed with 50 digit arithmetic.
     */
    private static final double EXPECTED_MEAN = 5.1;

    /**
     * Variance, computed with 50 digit arithmetic.
     */
    private static final double EXPECTED_VARIANCE = 2.6133333333333338;

    /**
     * Lower limit of a second distribution, not overlapping the first one.
     */
    private static final double OTHER_A = -20.0;

    /**
     * Upper limit of a second distribution.
     */
    private static final double OTHER_B = -10.0;

    /**
     * Relative tolerance of the comparisons.
     */
    private static final double TOLERANCE = 1e-10;

    /**
     * Step of the central difference.
     */
    private static final double STEP = 1e-4;

    /**
     * Checks that the constructor stores both limits.
     */
    @Test
    void constructor_whenValidRange_setsLimits() {
        final var dist = new UniformDist(A, B);

        assertState(A, B, dist);
    }

    /**
     * Checks that the constructor rejects invalid ranges.
     */
    @ParameterizedTest
    @CsvSource({
            "NaN, 1.0",
            "0.0, NaN",
            "-Infinity, 1.0",
            "0.0, Infinity",
            "1.0, 1.0",
            "2.0, 1.0",
            "-1.7976931348623157E308, 1.7976931348623157E308"
    })
    void constructor_whenInvalidRange_throwsIllegalArgumentException(final double a, final double b) {
        assertThrows(IllegalArgumentException.class, () -> new UniformDist(a, b));
    }

    /**
     * Checks that a range not overlapping the previous one can be set.
     */
    @Test
    void setRange_whenValidRange_updatesLimits() {
        final var dist = new UniformDist(A, B);

        dist.setRange(OTHER_A, OTHER_B);

        assertState(OTHER_A, OTHER_B, dist);
    }

    /**
     * Checks that an invalid range is rejected and the instance is left unmodified.
     */
    @ParameterizedTest
    @CsvSource({
            "NaN, 1.0",
            "0.0, NaN",
            "-Infinity, 1.0",
            "0.0, Infinity",
            "1.0, 1.0",
            "2.0, 1.0",
            "-1.7976931348623157E308, 1.7976931348623157E308"
    })
    void setRange_whenInvalidRange_throwsAndKeepsState(final double a, final double b) {
        final var dist = new UniformDist(A, B);

        assertThrows(IllegalArgumentException.class, () -> dist.setRange(a, b));
        assertState(A, B, dist);
    }

    /**
     * Checks the density against its expected value, both statically and on an instance.
     */
    @Test
    void p_whenInsideSupport_returnsExpectedValue() {
        final var dist = new UniformDist(A, B);

        assertRelative(EXPECTED_DENSITY, UniformDist.p(X, A, B));
        assertRelative(EXPECTED_DENSITY, dist.p(X));
    }

    /**
     * Checks the c.d.f. against its expected value, both statically and on an instance.
     */
    @Test
    void cdf_whenInsideSupport_returnsExpectedValue() {
        final var dist = new UniformDist(A, B);

        assertRelative(EXPECTED_CDF, UniformDist.cdf(X, A, B));
        assertRelative(EXPECTED_CDF, dist.cdf(X));
    }

    /**
     * Checks the inverse c.d.f. against its expected value, both statically and on an instance.
     */
    @Test
    void invcdf_whenValidProbability_returnsExpectedValue() {
        final var dist = new UniformDist(A, B);

        assertRelative(EXPECTED_INVCDF, UniformDist.invcdf(PROBABILITY, A, B));
        assertRelative(EXPECTED_INVCDF, dist.invcdf(PROBABILITY));
    }

    /**
     * Checks that the density at both ends of the support is the one inside it.
     */
    @Test
    void p_whenAtEndOfSupport_returnsDensity() {
        final var dist = new UniformDist(A, B);

        assertRelative(EXPECTED_DENSITY, dist.p(A));
        assertRelative(EXPECTED_DENSITY, dist.p(B));
    }

    /**
     * Checks that the density is zero outside the support.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NEGATIVE_INFINITY, -100.0, 2.2, 8.0, 100.0, Double.POSITIVE_INFINITY})
    void p_whenOutsideSupport_returnsZero(final double x) {
        final var dist = new UniformDist(A, B);

        assertEquals(0.0, dist.p(x), 0.0);
    }

    /**
     * Checks that the c.d.f. is zero at and below the lower limit.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NEGATIVE_INFINITY, -100.0, 2.3})
    void cdf_whenBelowSupport_returnsZero(final double x) {
        final var dist = new UniformDist(A, B);

        assertEquals(0.0, dist.cdf(x), 0.0);
    }

    /**
     * Checks that the c.d.f. is one at and above the upper limit.
     */
    @ParameterizedTest
    @ValueSource(doubles = {7.9, 100.0, Double.POSITIVE_INFINITY})
    void cdf_whenAboveSupport_returnsOne(final double x) {
        final var dist = new UniformDist(A, B);

        assertEquals(1.0, dist.cdf(x), 0.0);
    }

    /**
     * Checks that a NaN evaluation point gives a NaN density.
     */
    @Test
    void p_whenNaN_returnsNaN() {
        assertTrue(Double.isNaN(new UniformDist(A, B).p(Double.NaN)));
    }

    /**
     * Checks that a NaN evaluation point gives a NaN c.d.f.
     */
    @Test
    void cdf_whenNaN_returnsNaN() {
        assertTrue(Double.isNaN(new UniformDist(A, B).cdf(Double.NaN)));
    }

    /**
     * Checks that the static p method rejects an invalid range.
     */
    @Test
    void p_whenInvalidRange_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> UniformDist.p(X, B, A));
    }

    /**
     * Checks that the static cdf method rejects an invalid range.
     */
    @Test
    void cdf_whenInvalidRange_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> UniformDist.cdf(X, B, A));
    }

    /**
     * Checks that the static invcdf method rejects an invalid range.
     */
    @Test
    void invcdf_whenInvalidRange_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> UniformDist.invcdf(PROBABILITY, B, A));
    }

    /**
     * Checks that the inverse c.d.f. only accepts probabilities strictly between zero and one.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, -0.5, 0.0, 1.0, 2.0})
    void invcdf_whenProbabilityOutsideDomain_throwsIllegalArgumentException(final double p) {
        final var dist = new UniformDist(A, B);

        assertThrows(IllegalArgumentException.class, () -> dist.invcdf(p));
        assertThrows(IllegalArgumentException.class, () -> UniformDist.invcdf(p, A, B));
    }

    /**
     * Checks that the inverse c.d.f. undoes the c.d.f.
     */
    @ParameterizedTest
    @ValueSource(doubles = {2.4, 4.1, 5.0, 7.8})
    void invcdf_whenAppliedToCdf_returnsOriginalValue(final double x) {
        final var dist = new UniformDist(A, B);

        assertRelative(x, dist.invcdf(dist.cdf(x)));
    }

    /**
     * Checks that the density matches the central difference of the c.d.f.
     */
    @Test
    void p_whenInsideSupport_matchesCentralDifferenceOfCdf() {
        final var dist = new UniformDist(A, B);

        final var difference = (dist.cdf(X + STEP) - dist.cdf(X - STEP)) / (2.0 * STEP);

        assertRelative(difference, dist.p(X));
    }

    /**
     * Checks the mean of the distribution.
     */
    @Test
    void getMean_whenValidRange_returnsMidpoint() {
        assertRelative(EXPECTED_MEAN, new UniformDist(A, B).getMean());
    }

    /**
     * Checks the variance of the distribution.
     */
    @Test
    void getVariance_whenValidRange_returnsExpectedValue() {
        assertRelative(EXPECTED_VARIANCE, new UniformDist(A, B).getVariance());
    }

    /**
     * Checks that a serialized and deserialized distribution keeps its state.
     */
    @Test
    void serialization_whenRoundTrip_keepsState() throws IOException, ClassNotFoundException {
        final var dist = new UniformDist(A, B);

        final var bytes = SerializationHelper.serialize(dist);
        final var result = SerializationHelper.<UniformDist>deserialize(bytes);

        assertNotSame(dist, result);
        assertState(A, B, result);
    }

    /**
     * Checks that the copy constructor creates an independent instance with the same state.
     */
    @Test
    void constructor_whenOtherInstance_copiesState() {
        final var dist = new UniformDist(A, B);

        final var result = new UniformDist(dist);
        dist.setRange(OTHER_A, OTHER_B);

        assertState(A, B, result);
    }

    /**
     * Checks that the copy constructor rejects a null instance.
     */
    @Test
    void constructor_whenOtherInstanceIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new UniformDist(null));
    }

    /**
     * Checks that copy returns an independent instance with the same state.
     */
    @Test
    void copy_whenCalled_returnsIndependentInstanceWithSameState() {
        final var dist = new UniformDist(A, B);

        final var result = dist.copy();

        assertNotSame(dist, result);
        assertState(A, B, result);

        result.setRange(OTHER_A, OTHER_B);
        assertState(A, B, dist);
    }

    /**
     * Checks that copyFrom replaces the state with the one of the source, which remains independent.
     */
    @Test
    void copyFrom_whenOtherInstance_copiesState() {
        final var dist = new UniformDist(A, B);
        final var other = new UniformDist(OTHER_A, OTHER_B);

        other.copyFrom(dist);
        dist.setRange(OTHER_A, OTHER_B);

        assertState(A, B, other);
    }

    /**
     * Checks that copying an instance into itself keeps its state.
     */
    @Test
    void copyFrom_whenSameInstance_keepsState() {
        final var dist = new UniformDist(A, B);

        dist.copyFrom(dist);

        assertState(A, B, dist);
    }

    /**
     * Checks that copyFrom rejects a null source and leaves the instance unmodified.
     */
    @Test
    void copyFrom_whenNull_throwsNullPointerException() {
        final var dist = new UniformDist(A, B);

        assertThrows(NullPointerException.class, () -> dist.copyFrom(null));
        assertState(A, B, dist);
    }

    /**
     * Checks that copyTo stores the state of the instance into the result.
     */
    @Test
    void copyTo_whenOtherInstance_copiesState() {
        final var dist = new UniformDist(A, B);
        final var other = new UniformDist(OTHER_A, OTHER_B);

        dist.copyTo(other);

        assertState(A, B, other);
        assertState(A, B, dist);
    }

    /**
     * Checks that copyTo rejects a null result.
     */
    @Test
    void copyTo_whenNull_throwsNullPointerException() {
        final var dist = new UniformDist(A, B);

        assertThrows(NullPointerException.class, () -> dist.copyTo(null));
    }

    /**
     * Asserts that a value matches the expected one within the relative tolerance.
     *
     * @param expected expected value.
     * @param actual   value being checked.
     */
    private static void assertRelative(final double expected, final double actual) {
        assertEquals(expected, actual, TOLERANCE * Math.abs(expected));
    }

    /**
     * Asserts the limits of a distribution.
     *
     * @param a    expected lower limit.
     * @param b    expected upper limit.
     * @param dist distribution being checked.
     */
    private static void assertState(final double a, final double b, final UniformDist dist) {
        assertEquals(a, dist.getA(), 0.0);
        assertEquals(b, dist.getB(), 0.0);
    }
}
