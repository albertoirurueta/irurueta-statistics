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
 * Unit tests for {@link GumbelDist}.
 */
class GumbelDistTest {

    /**
     * Location parameter of the distribution under test.
     */
    private static final double MU = 1.5;

    /**
     * Scale parameter of the distribution under test.
     */
    private static final double BETA = 2.5;

    /**
     * Location parameter of a second distribution.
     */
    private static final double OTHER_MU = -7.0;

    /**
     * Scale parameter of a second distribution.
     */
    private static final double OTHER_BETA = 4.0;

    /**
     * Expected mean for {@link #MU} and {@link #BETA}, computed with high precision arithmetic.
     */
    private static final double EXPECTED_MEAN = 2.943039162253832151516;

    /**
     * Expected variance for {@link #BETA}, computed with high precision arithmetic.
     */
    private static final double EXPECTED_VARIANCE = 10.28083791780141522793;

    /**
     * Relative tolerance of comparisons.
     */
    private static final double RELATIVE_TOLERANCE = 1e-10;

    /**
     * Step, relative to the scale, of the numerical differentiation.
     */
    private static final double DERIVATIVE_STEP = 1e-3;

    /**
     * Weight of the nearest samples in the five-point central difference.
     */
    private static final double NEAR_WEIGHT = 8.0;

    /**
     * Denominator, in steps, of the five-point central difference.
     */
    private static final double STENCIL_DENOMINATOR = 12.0;

    /**
     * Checks that the constructor stores the parameters.
     */
    @Test
    void constructor_whenValidParameters_setsValues() {
        final var dist = new GumbelDist(MU, BETA);

        assertEquals(MU, dist.getMu(), 0.0);
        assertEquals(BETA, dist.getBeta(), 0.0);
    }

    /**
     * Checks that the constructor rejects a location that is not finite.
     *
     * @param mu invalid location.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY})
    void constructor_whenInvalidMu_throwsIllegalArgumentException(final double mu) {
        assertThrows(IllegalArgumentException.class, () -> new GumbelDist(mu, BETA));
    }

    /**
     * Checks that the constructor rejects a scale that is not finite and positive.
     *
     * @param beta invalid scale.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenInvalidBeta_throwsIllegalArgumentException(final double beta) {
        assertThrows(IllegalArgumentException.class, () -> new GumbelDist(MU, beta));
    }

    /**
     * Checks that a new location can be set.
     */
    @Test
    void setMu_whenValidValue_updatesMu() {
        final var dist = new GumbelDist(MU, BETA);

        dist.setMu(OTHER_MU);

        assertEquals(OTHER_MU, dist.getMu(), 0.0);
    }

    /**
     * Checks that an invalid location is rejected and the instance is not modified.
     */
    @Test
    void setMu_whenNotFinite_throwsAndKeepsValue() {
        final var dist = new GumbelDist(MU, BETA);

        assertThrows(IllegalArgumentException.class, () -> dist.setMu(Double.NaN));
        assertEquals(MU, dist.getMu(), 0.0);
    }

    /**
     * Checks that a new scale can be set.
     */
    @Test
    void setBeta_whenValidValue_updatesBeta() {
        final var dist = new GumbelDist(MU, BETA);

        dist.setBeta(OTHER_BETA);

        assertEquals(OTHER_BETA, dist.getBeta(), 0.0);
    }

    /**
     * Checks that an invalid scale is rejected and the instance is not modified.
     */
    @Test
    void setBeta_whenZero_throwsAndKeepsValue() {
        final var dist = new GumbelDist(MU, BETA);

        assertThrows(IllegalArgumentException.class, () -> dist.setBeta(0.0));
        assertEquals(BETA, dist.getBeta(), 0.0);
    }

    /**
     * Checks density values against high precision references.
     *
     * @param x        evaluation point.
     * @param expected expected density.
     */
    @ParameterizedTest
    @CsvSource({
            "-9.0, 2.91468231505226052967e-28",
            "-4.0, 4.34504510980930926153e-4",
            "0.0, 1.17842118141551767184e-1",
            "1.5, 1.47151776468576928638e-1",
            "4.0, 1.01858552017432998328e-1",
            "12.0, 5.90895484314526573626e-3",
            "80.0, 9.23024565530470335115e-15"
    })
    void p_whenKnownPoint_returnsReferenceValue(final double x, final double expected) {
        assertRelative(expected, new GumbelDist(MU, BETA).p(x));
    }

    /**
     * Checks that the density is zero, and not NaN, far in the tails and at infinities.
     *
     * @param x evaluation point.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NEGATIVE_INFINITY, -Double.MAX_VALUE, -1e4, Double.MAX_VALUE,
            Double.POSITIVE_INFINITY})
    void p_whenFarInTails_returnsZero(final double x) {
        assertEquals(0.0, GumbelDist.p(x, MU, BETA), 0.0);
    }

    /**
     * Checks that the density is zero when the standardized value overflows.
     */
    @Test
    void p_whenStandardizedValueOverflows_returnsZero() {
        assertEquals(0.0, GumbelDist.p(-1e10, MU, Double.MIN_NORMAL), 0.0);
    }

    /**
     * Checks that the density of NaN is NaN.
     */
    @Test
    void p_whenNaN_returnsNaN() {
        assertTrue(Double.isNaN(GumbelDist.p(Double.NaN, MU, BETA)));
    }

    /**
     * Checks that the density matches the derivative of the c.d.f.
     *
     * @param x evaluation point.
     */
    @ParameterizedTest
    @ValueSource(doubles = {-2.0, 0.0, 1.5, 4.0, 8.0})
    void p_whenComparedWithCentralDifferenceOfCdf_matches(final double x) {
        final var dist = new GumbelDist(MU, BETA);
        final var h = DERIVATIVE_STEP * BETA;

        final var derivative = (NEAR_WEIGHT * (dist.cdf(x + h) - dist.cdf(x - h))
                - (dist.cdf(x + 2.0 * h) - dist.cdf(x - 2.0 * h))) / (STENCIL_DENOMINATOR * h);

        assertRelative(derivative, dist.p(x));
    }

    /**
     * Checks that the static density rejects invalid parameters.
     */
    @Test
    void p_whenInvalidParameters_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> GumbelDist.p(0.0, Double.NaN, BETA));
        assertThrows(IllegalArgumentException.class, () -> GumbelDist.p(0.0, MU, 0.0));
    }

    /**
     * Checks c.d.f. values against high precision references.
     *
     * @param x        evaluation point.
     * @param expected expected probability.
     */
    @ParameterizedTest
    @CsvSource({
            "-9.0, 1.09268356406634942338e-29",
            "-4.0, 1.20361180348421327969e-4",
            "0.0, 1.61682814145126447273e-1",
            "1.5, 3.67879441171442321596e-1",
            "4.0, 6.92200627555346353865e-1",
            "12.0, 9.85116296939657714752e-1",
            "80.0, 9.99999999999976924386e-1"
    })
    void cdf_whenKnownPoint_returnsReferenceValue(final double x, final double expected) {
        assertRelative(expected, new GumbelDist(MU, BETA).cdf(x));
    }

    /**
     * Checks the limits of the c.d.f. at infinities.
     */
    @Test
    void cdf_whenInfinite_returnsLimits() {
        assertEquals(0.0, GumbelDist.cdf(Double.NEGATIVE_INFINITY, MU, BETA), 0.0);
        assertEquals(1.0, GumbelDist.cdf(Double.POSITIVE_INFINITY, MU, BETA), 0.0);
    }

    /**
     * Checks that the c.d.f. of NaN is NaN.
     */
    @Test
    void cdf_whenNaN_returnsNaN() {
        assertTrue(Double.isNaN(GumbelDist.cdf(Double.NaN, MU, BETA)));
    }

    /**
     * Checks that the static c.d.f. rejects invalid parameters.
     */
    @Test
    void cdf_whenInvalidParameters_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> GumbelDist.cdf(0.0, Double.NaN, BETA));
        assertThrows(IllegalArgumentException.class, () -> GumbelDist.cdf(0.0, MU, -1.0));
    }

    /**
     * Checks inverse c.d.f. values against high precision references.
     *
     * @param p        probability.
     * @param expected expected value.
     */
    @ParameterizedTest
    @CsvSource({
            "1e-10, -6.34154384560500370560",
            "0.01, -2.31794906451975276175",
            "0.1, -5.85081113119889439238e-1",
            "0.5, 2.41628230145416081753",
            "0.9, 7.12591831828111380122",
            "0.999, 18.7681376763092890282"
    })
    void invcdf_whenKnownProbability_returnsReferenceValue(final double p, final double expected) {
        assertRelative(expected, new GumbelDist(MU, BETA).invcdf(p));
    }

    /**
     * Checks that the inverse c.d.f. recovers the evaluation point of the c.d.f.
     *
     * @param x evaluation point.
     */
    @ParameterizedTest
    @ValueSource(doubles = {-4.0, -1.0, 0.5, 1.5, 4.0, 12.0})
    void invcdf_whenAppliedToCdf_returnsOriginalPoint(final double x) {
        final var dist = new GumbelDist(MU, BETA);

        assertRelative(x, dist.invcdf(dist.cdf(x)));
    }

    /**
     * Checks that probabilities outside the open unit interval are rejected.
     *
     * @param p invalid probability.
     */
    @ParameterizedTest
    @ValueSource(doubles = {-0.1, 0.0, 1.0, 1.1, Double.NaN})
    void invcdf_whenInvalidProbability_throwsIllegalArgumentException(final double p) {
        final var dist = new GumbelDist(MU, BETA);

        assertThrows(IllegalArgumentException.class, () -> dist.invcdf(p));
    }

    /**
     * Checks that the static inverse c.d.f. rejects invalid parameters.
     */
    @Test
    void invcdf_whenInvalidParameters_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> GumbelDist.invcdf(0.5, Double.NaN, BETA));
        assertThrows(IllegalArgumentException.class, () -> GumbelDist.invcdf(0.5, MU, 0.0));
    }

    /**
     * Checks that static and instance methods give the same results.
     */
    @Test
    void staticMethods_whenSameParameters_matchInstanceMethods() {
        final var dist = new GumbelDist(OTHER_MU, OTHER_BETA);

        assertEquals(GumbelDist.p(MU, OTHER_MU, OTHER_BETA), dist.p(MU), 0.0);
        assertEquals(GumbelDist.cdf(MU, OTHER_MU, OTHER_BETA), dist.cdf(MU), 0.0);
        assertEquals(GumbelDist.invcdf(0.3, OTHER_MU, OTHER_BETA), dist.invcdf(0.3), 0.0);
    }

    /**
     * Checks the mean.
     */
    @Test
    void getMean_whenParametersSet_returnsReferenceValue() {
        assertRelative(EXPECTED_MEAN, new GumbelDist(MU, BETA).getMean());
    }

    /**
     * Checks the variance.
     */
    @Test
    void getVariance_whenParametersSet_returnsReferenceValue() {
        assertRelative(EXPECTED_VARIANCE, new GumbelDist(MU, BETA).getVariance());
    }

    /**
     * Checks that the distribution survives a serialization round trip.
     *
     * @throws IOException            if serialization fails.
     * @throws ClassNotFoundException if deserialization fails.
     */
    @Test
    void serialization_whenRoundTrip_preservesState() throws IOException, ClassNotFoundException {
        final var dist = new GumbelDist(MU, BETA);

        final var result = SerializationHelper.<GumbelDist>deserialize(SerializationHelper.serialize(dist));

        assertNotSame(dist, result);
        assertEquals(MU, result.getMu(), 0.0);
        assertEquals(BETA, result.getBeta(), 0.0);
    }

    /**
     * Checks that the copy constructor creates an independent instance with the same state.
     */
    @Test
    void constructor_whenOtherInstance_createsIndependentCopy() {
        final var dist = new GumbelDist(MU, BETA);

        final var result = new GumbelDist(dist);
        dist.setMu(OTHER_MU);
        dist.setBeta(OTHER_BETA);

        assertEquals(MU, result.getMu(), 0.0);
        assertEquals(BETA, result.getBeta(), 0.0);
    }

    /**
     * Checks that the copy constructor rejects null.
     */
    @Test
    void constructor_whenOtherIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new GumbelDist((GumbelDist) null));
    }

    /**
     * Checks that copy returns an independent instance with the same state.
     */
    @Test
    void copy_whenCalled_returnsIndependentCopy() {
        final var dist = new GumbelDist(MU, BETA);

        final var result = dist.copy();

        assertNotSame(dist, result);
        assertEquals(MU, result.getMu(), 0.0);
        assertEquals(BETA, result.getBeta(), 0.0);
        result.setMu(OTHER_MU);
        assertEquals(MU, dist.getMu(), 0.0);
    }

    /**
     * Checks that copyFrom replaces the state.
     */
    @Test
    void copyFrom_whenOtherInstance_replacesState() {
        final var source = new GumbelDist(MU, BETA);
        final var dist = new GumbelDist(OTHER_MU, OTHER_BETA);

        dist.copyFrom(source);

        assertEquals(MU, dist.getMu(), 0.0);
        assertEquals(BETA, dist.getBeta(), 0.0);
    }

    /**
     * Checks that copying an instance into itself has no effect.
     */
    @Test
    void copyFrom_whenSelf_keepsState() {
        final var dist = new GumbelDist(MU, BETA);

        dist.copyFrom(dist);

        assertEquals(MU, dist.getMu(), 0.0);
        assertEquals(BETA, dist.getBeta(), 0.0);
    }

    /**
     * Checks that copyFrom rejects null.
     */
    @Test
    void copyFrom_whenNull_throwsNullPointerException() {
        final var dist = new GumbelDist(MU, BETA);

        assertThrows(NullPointerException.class, () -> dist.copyFrom(null));
    }

    /**
     * Checks that copyTo stores the state into the destination.
     */
    @Test
    void copyTo_whenDestination_copiesState() {
        final var dist = new GumbelDist(MU, BETA);
        final var result = new GumbelDist(OTHER_MU, OTHER_BETA);

        dist.copyTo(result);

        assertEquals(MU, result.getMu(), 0.0);
        assertEquals(BETA, result.getBeta(), 0.0);
    }

    /**
     * Checks that copyTo rejects null.
     */
    @Test
    void copyTo_whenNull_throwsNullPointerException() {
        final var dist = new GumbelDist(MU, BETA);

        assertThrows(NullPointerException.class, () -> dist.copyTo(null));
    }

    /**
     * Asserts that two values are equal within the relative tolerance.
     *
     * @param expected expected value.
     * @param actual   actual value.
     */
    private static void assertRelative(final double expected, final double actual) {
        assertEquals(expected, actual, Math.abs(expected) * RELATIVE_TOLERANCE);
    }
}
