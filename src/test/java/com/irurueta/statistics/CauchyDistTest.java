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
 * Unit tests for {@link CauchyDist}.
 */
class CauchyDistTest {

    /**
     * Location used in tests.
     */
    private static final double MU = 1.5;

    /**
     * Scale used in tests.
     */
    private static final double SIG = 2.0;

    /**
     * Location overwritten or set in tests.
     */
    private static final double OTHER_MU = -7.0;

    /**
     * Scale overwritten or set in tests.
     */
    private static final double OTHER_SIG = 4.0;

    /**
     * Point one scale above the location.
     */
    private static final double POINT = 3.5;

    /**
     * Probability used to evaluate the inverse c.d.f.
     */
    private static final double PROBABILITY = 0.3;

    /**
     * Relative tolerance of reference values.
     */
    private static final double RELATIVE_ERROR = 1e-10;

    /**
     * Step of the central difference.
     */
    private static final double DERIVATIVE_STEP = 1e-5;

    /**
     * Absolute tolerance of the central difference.
     */
    private static final double DERIVATIVE_ERROR = 1e-9;

    /**
     * Checks that the constructor stores location and scale.
     */
    @Test
    void constructor_whenValidParameters_setsValues() {
        final var dist = new CauchyDist(MU, SIG);

        assertEquals(MU, dist.getMu(), 0.0);
        assertEquals(SIG, dist.getSig(), 0.0);
    }

    /**
     * Checks that a non-finite location is rejected.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY})
    void constructor_whenNonFiniteMu_throwsIllegalArgumentException(final double mu) {
        assertThrows(IllegalArgumentException.class, () -> new CauchyDist(mu, SIG));
    }

    /**
     * Checks that an invalid scale is rejected.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenInvalidSig_throwsIllegalArgumentException(final double sig) {
        assertThrows(IllegalArgumentException.class, () -> new CauchyDist(MU, sig));
    }

    /**
     * Checks that the location can be changed.
     */
    @Test
    void setMu_whenFinite_setsValue() {
        final var dist = new CauchyDist(MU, SIG);
        dist.setMu(OTHER_MU);

        assertEquals(OTHER_MU, dist.getMu(), 0.0);
    }

    /**
     * Checks that an invalid location leaves the instance unmodified.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY})
    void setMu_whenNonFinite_throwsAndKeepsValue(final double mu) {
        final var dist = new CauchyDist(MU, SIG);

        assertThrows(IllegalArgumentException.class, () -> dist.setMu(mu));
        assertEquals(MU, dist.getMu(), 0.0);
    }

    /**
     * Checks that the scale can be changed.
     */
    @Test
    void setSig_whenPositive_setsValue() {
        final var dist = new CauchyDist(MU, SIG);
        dist.setSig(OTHER_SIG);

        assertEquals(OTHER_SIG, dist.getSig(), 0.0);
    }

    /**
     * Checks that an invalid scale leaves the instance unmodified.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void setSig_whenInvalid_throwsAndKeepsValue(final double sig) {
        final var dist = new CauchyDist(MU, SIG);

        assertThrows(IllegalArgumentException.class, () -> dist.setSig(sig));
        assertEquals(SIG, dist.getSig(), 0.0);
    }

    /**
     * Checks the density against high precision reference values.
     */
    @ParameterizedTest
    @CsvSource({
            "1.5, 1.59154943091895335769e-1",
            "3.5, 7.95774715459476678844e-2",
            "-4.5, 1.59154943091895335769e-2",
            "10.0, 8.34911176875516515509e-3"
    })
    void p_whenKnownValue_returnsExpected(final double x, final double expected) {
        assertEquals(expected, CauchyDist.p(x, MU, SIG), Math.abs(expected) * RELATIVE_ERROR);
    }

    /**
     * Checks that the density does not underflow when the squared standardized value overflows.
     */
    @Test
    void p_whenFarTailAndTinyScale_keepsPrecision() {
        final var expected = 3.18309886183790666787e-101;

        assertEquals(expected, CauchyDist.p(1e-100, 0.0, 1e-300), expected * RELATIVE_ERROR);
    }

    /**
     * Checks that the density is zero at infinity.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY})
    void p_whenInfinite_returnsZero(final double x) {
        assertEquals(0.0, CauchyDist.p(x, MU, SIG), 0.0);
    }

    /**
     * Checks that NaN propagates through the density.
     */
    @Test
    void p_whenNaN_returnsNaN() {
        assertTrue(Double.isNaN(CauchyDist.p(Double.NaN, MU, SIG)));
    }

    /**
     * Checks that the static density validates the parameters.
     */
    @Test
    void p_whenInvalidParameters_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> CauchyDist.p(POINT, Double.NaN, SIG));
        assertThrows(IllegalArgumentException.class, () -> CauchyDist.p(POINT, MU, 0.0));
    }

    /**
     * Checks the instance density against the static one and the central difference of the c.d.f.
     */
    @Test
    void p_whenInstance_matchesStaticAndCdfDerivative() {
        final var dist = new CauchyDist(MU, SIG);
        final var derivative = (dist.cdf(POINT + DERIVATIVE_STEP) - dist.cdf(POINT - DERIVATIVE_STEP))
                / (2.0 * DERIVATIVE_STEP);

        assertEquals(CauchyDist.p(POINT, MU, SIG), dist.p(POINT), 0.0);
        assertEquals(derivative, dist.p(POINT), DERIVATIVE_ERROR);
    }

    /**
     * Checks the c.d.f. against high precision reference values.
     */
    @ParameterizedTest
    @CsvSource({
            "1.5, 0.5",
            "3.5, 0.75",
            "-4.5, 1.02416382349566725825e-1",
            "10.0, 9.26441556026737751918e-1"
    })
    void cdf_whenKnownValue_returnsExpected(final double x, final double expected) {
        assertEquals(expected, CauchyDist.cdf(x, MU, SIG), Math.abs(expected) * RELATIVE_ERROR);
    }

    /**
     * Checks that tiny probabilities of the left tail keep their relative precision.
     */
    @ParameterizedTest
    @CsvSource({
            "-1e10, 3.18309886183790671537e-11",
            "-1e300, 3.18309886183790654825e-301"
    })
    void cdf_whenFarLeftTail_keepsRelativePrecision(final double x, final double expected) {
        assertEquals(expected, CauchyDist.cdf(x, 0.0, 1.0), Math.abs(expected) * RELATIVE_ERROR);
    }

    /**
     * Checks the c.d.f. at infinity.
     */
    @Test
    void cdf_whenInfinite_returnsLimits() {
        assertEquals(0.0, CauchyDist.cdf(Double.NEGATIVE_INFINITY, MU, SIG), 0.0);
        assertEquals(1.0, CauchyDist.cdf(Double.POSITIVE_INFINITY, MU, SIG), 0.0);
    }

    /**
     * Checks that NaN propagates through the c.d.f.
     */
    @Test
    void cdf_whenNaN_returnsNaN() {
        assertTrue(Double.isNaN(CauchyDist.cdf(Double.NaN, MU, SIG)));
    }

    /**
     * Checks that the static c.d.f. validates the parameters.
     */
    @Test
    void cdf_whenInvalidParameters_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> CauchyDist.cdf(POINT, Double.NaN, SIG));
        assertThrows(IllegalArgumentException.class, () -> CauchyDist.cdf(POINT, MU, 0.0));
    }

    /**
     * Checks that the instance c.d.f. delegates to the static one.
     */
    @Test
    void cdf_whenInstance_matchesStatic() {
        final var dist = new CauchyDist(MU, SIG);

        assertEquals(CauchyDist.cdf(POINT, MU, SIG), dist.cdf(POINT), 0.0);
    }

    /**
     * Checks the inverse c.d.f. against high precision reference values, tails included.
     */
    @ParameterizedTest
    @CsvSource({
            "0.1, -4.65536707435050643989",
            "0.3, 4.69149439892781216293e-2",
            "0.5, 1.5",
            "0.8, 4.25276384094234788404",
            "0.99, 65.1410319075478595169",
            "1e-10, -6.36619772217581319861e9",
            "1e-300, -6.36619772367581327122e299",
            "0.9999999999, 6.36619719843429550283e9"
    })
    void invcdf_whenKnownValue_returnsExpected(final double x, final double expected) {
        assertEquals(expected, CauchyDist.invcdf(x, MU, SIG), Math.abs(expected) * RELATIVE_ERROR);
    }

    /**
     * Checks the domain of the inverse c.d.f.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, 1.0, -0.1, 1.1, Double.NaN})
    void invcdf_whenProbabilityOutOfDomain_throwsIllegalArgumentException(final double p) {
        final var dist = new CauchyDist(MU, SIG);

        assertThrows(IllegalArgumentException.class, () -> CauchyDist.invcdf(p, MU, SIG));
        assertThrows(IllegalArgumentException.class, () -> dist.invcdf(p));
    }

    /**
     * Checks that the static inverse c.d.f. validates the parameters.
     */
    @Test
    void invcdf_whenInvalidParameters_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> CauchyDist.invcdf(PROBABILITY, Double.NaN, SIG));
        assertThrows(IllegalArgumentException.class, () -> CauchyDist.invcdf(PROBABILITY, MU, 0.0));
    }

    /**
     * Checks that the inverse c.d.f. recovers the evaluation point.
     */
    @ParameterizedTest
    @ValueSource(doubles = {-1000.0, -4.5, 0.0, 1.5, 3.5, 100.0})
    void invcdf_whenAppliedToCdf_returnsOriginalValue(final double x) {
        final var dist = new CauchyDist(MU, SIG);

        assertEquals(x, dist.invcdf(dist.cdf(x)), Math.max(Math.abs(x), 1.0) * RELATIVE_ERROR);
    }

    /**
     * Checks that the instance inverse c.d.f. delegates to the static one.
     */
    @Test
    void invcdf_whenInstance_matchesStatic() {
        final var dist = new CauchyDist(MU, SIG);

        assertEquals(CauchyDist.invcdf(PROBABILITY, MU, SIG), dist.invcdf(PROBABILITY), 0.0);
    }

    /**
     * Checks that the mean is undefined.
     */
    @Test
    void getMean_whenCalled_returnsNaN() {
        assertTrue(Double.isNaN(new CauchyDist(MU, SIG).getMean()));
    }

    /**
     * Checks that the variance is undefined.
     */
    @Test
    void getVariance_whenCalled_returnsNaN() {
        assertTrue(Double.isNaN(new CauchyDist(MU, SIG).getVariance()));
    }

    /**
     * Checks that the copy constructor copies the state into an independent instance.
     */
    @Test
    void constructor_whenCopying_createsIndependentEqualInstance() {
        final var dist = new CauchyDist(MU, SIG);
        final var result = new CauchyDist(dist);
        assertEquals(MU, result.getMu(), 0.0);
        assertEquals(SIG, result.getSig(), 0.0);

        result.setMu(OTHER_MU);
        result.setSig(OTHER_SIG);
        assertEquals(MU, dist.getMu(), 0.0);
        assertEquals(SIG, dist.getSig(), 0.0);
    }

    /**
     * Checks that the copy constructor rejects null.
     */
    @Test
    void constructor_whenOtherIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new CauchyDist(null));
    }

    /**
     * Checks that copy returns an independent instance with the same state.
     */
    @Test
    void copy_whenCalled_returnsIndependentEqualInstance() {
        final var dist = new CauchyDist(MU, SIG);
        final var result = dist.copy();

        assertNotSame(dist, result);
        assertEquals(MU, result.getMu(), 0.0);
        assertEquals(SIG, result.getSig(), 0.0);
        result.setMu(OTHER_MU);
        assertEquals(MU, dist.getMu(), 0.0);
        assertEquals(SIG, dist.getSig(), 0.0);
    }

    /**
     * Checks that copyFrom replaces the state.
     */
    @Test
    void copyFrom_whenOtherInstance_copiesState() {
        final var dist = new CauchyDist(MU, SIG);
        final var result = new CauchyDist(OTHER_MU, OTHER_SIG);
        result.copyFrom(dist);

        assertEquals(MU, result.getMu(), 0.0);
        assertEquals(SIG, result.getSig(), 0.0);
    }

    /**
     * Checks that copyFrom rejects null.
     */
    @Test
    void copyFrom_whenNull_throwsNullPointerException() {
        final var dist = new CauchyDist(MU, SIG);

        assertThrows(NullPointerException.class, () -> dist.copyFrom(null));
        assertEquals(MU, dist.getMu(), 0.0);
        assertEquals(SIG, dist.getSig(), 0.0);
    }

    /**
     * Checks that copying an instance into itself has no effect.
     */
    @Test
    void copyFrom_whenSelf_keepsState() {
        final var dist = new CauchyDist(MU, SIG);
        dist.copyFrom(dist);

        assertEquals(MU, dist.getMu(), 0.0);
        assertEquals(SIG, dist.getSig(), 0.0);
    }

    /**
     * Checks that copyTo stores the state in the result.
     */
    @Test
    void copyTo_whenOtherInstance_copiesState() {
        final var dist = new CauchyDist(MU, SIG);
        final var result = new CauchyDist(OTHER_MU, OTHER_SIG);
        dist.copyTo(result);

        assertEquals(MU, result.getMu(), 0.0);
        assertEquals(SIG, result.getSig(), 0.0);
    }

    /**
     * Checks that copyTo rejects null.
     */
    @Test
    void copyTo_whenNull_throwsNullPointerException() {
        final var dist = new CauchyDist(MU, SIG);

        assertThrows(NullPointerException.class, () -> dist.copyTo(null));
    }

    /**
     * Checks that instances survive Java serialization.
     */
    @Test
    void serialization_whenRoundTrip_preservesState() throws IOException, ClassNotFoundException {
        final var dist = new CauchyDist(MU, SIG);
        final var result = SerializationHelper.<CauchyDist>deserialize(SerializationHelper.serialize(dist));

        assertNotSame(dist, result);
        assertEquals(MU, result.getMu(), 0.0);
        assertEquals(SIG, result.getSig(), 0.0);
    }
}
