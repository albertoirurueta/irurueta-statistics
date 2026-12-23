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
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link GammaDist}. Reference values were computed with 60-digit or better decimal arithmetic.
 */
class GammaDistTest {

    /**
     * Relative tolerance of the comparisons.
     */
    private static final double TOLERANCE = 1e-10;

    /**
     * Relative tolerance of the comparisons against numerical derivatives.
     */
    private static final double DERIVATIVE_TOLERANCE = 1e-6;

    /**
     * Relative step of the central differences.
     */
    private static final double DERIVATIVE_STEP = 1e-5;

    /**
     * Shape of the distribution used in most tests.
     */
    private static final double ALPHA = 3.0;

    /**
     * Rate of the distribution used in most tests.
     */
    private static final double BETA = 1.5;

    /**
     * Shape of a second distribution.
     */
    private static final double OTHER_ALPHA = 0.8;

    /**
     * Rate of a second distribution.
     */
    private static final double OTHER_BETA = 0.6;

    /**
     * Point where the distribution is evaluated.
     */
    private static final double POINT = 2.0;

    /**
     * Probability where the inverse c.d.f. is evaluated.
     */
    private static final double PROBABILITY = 0.3;

    /**
     * Value of the error function at one.
     */
    private static final double ERF_OF_ONE = 0.842700792949714869341;

    /**
     * Degrees of freedom of the chi square distributions used for comparison.
     */
    private static final double[] CHI_SQ_DEGREES = {1.0, 2.0, 5.0, 10.0};

    /**
     * Checks that the constructor sets both parameters.
     */
    @Test
    void constructor_whenParametersAreValid_setsThem() {
        assertState(ALPHA, BETA, new GammaDist(ALPHA, BETA));
    }

    /**
     * Checks that the constructor rejects an invalid shape.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenAlphaIsInvalid_throwsIllegalArgumentException(final double v) {
        assertThrows(IllegalArgumentException.class, () -> new GammaDist(v, BETA));
    }

    /**
     * Checks that the setter rejects an invalid shape and leaves the instance unmodified.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void setAlpha_whenValueIsInvalid_throwsIllegalArgumentException(final double v) {
        final var dist = new GammaDist(ALPHA, BETA);

        assertThrows(IllegalArgumentException.class, () -> dist.setAlpha(v));

        assertState(ALPHA, BETA, dist);
    }

    /**
     * Checks that the shape can be changed.
     */
    @Test
    void setAlpha_whenValueIsValid_setsIt() {
        final var dist = new GammaDist(ALPHA, BETA);

        dist.setAlpha(OTHER_ALPHA);

        assertState(OTHER_ALPHA, BETA, dist);
    }

    /**
     * Checks that the constructor rejects an invalid rate.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenBetaIsInvalid_throwsIllegalArgumentException(final double v) {
        assertThrows(IllegalArgumentException.class, () -> new GammaDist(ALPHA, v));
    }

    /**
     * Checks that the setter rejects an invalid rate and leaves the instance unmodified.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void setBeta_whenValueIsInvalid_throwsIllegalArgumentException(final double v) {
        final var dist = new GammaDist(ALPHA, BETA);

        assertThrows(IllegalArgumentException.class, () -> dist.setBeta(v));

        assertState(ALPHA, BETA, dist);
    }

    /**
     * Checks that the rate can be changed.
     */
    @Test
    void setBeta_whenValueIsValid_setsIt() {
        final var dist = new GammaDist(ALPHA, BETA);

        dist.setBeta(OTHER_BETA);

        assertState(ALPHA, OTHER_BETA, dist);
    }

    /**
     * Checks that the static method rejects an invalid shape.
     */
    @Test
    void p_whenAlphaIsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> GammaDist.p(POINT, 0.0, BETA));
    }

    /**
     * Checks that the static method rejects an invalid rate.
     */
    @Test
    void p_whenBetaIsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> GammaDist.p(POINT, ALPHA, 0.0));
    }

    /**
     * Checks that the static method rejects an invalid shape.
     */
    @Test
    void cdf_whenAlphaIsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> GammaDist.cdf(POINT, 0.0, BETA));
    }

    /**
     * Checks that the static method rejects an invalid rate.
     */
    @Test
    void cdf_whenBetaIsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> GammaDist.cdf(POINT, ALPHA, 0.0));
    }

    /**
     * Checks that the static method rejects an invalid shape.
     */
    @Test
    void invcdf_whenAlphaIsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> GammaDist.invcdf(PROBABILITY, 0.0, BETA));
    }

    /**
     * Checks that the static method rejects an invalid rate.
     */
    @Test
    void invcdf_whenBetaIsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> GammaDist.invcdf(PROBABILITY, ALPHA, 0.0));
    }

    /**
     * Checks the c.d.f. of a distribution of shape 3.0 and rate 1.5.
     */
    @Test
    void cdf_whenShapeIsThree_returnsReferenceValue() throws MaxIterationsExceededException {
        assertRelative(5.76809918873156485e-1, GammaDist.cdf(2.0, 3.0, 1.5));
    }

    /**
     * Checks the density of a distribution of shape 3.0 and rate 1.5.
     */
    @Test
    void p_whenShapeIsThree_returnsReferenceValue() {
        assertRelative(0.33606271148308161511, GammaDist.p(2.0, 3.0, 1.5));
    }

    /**
     * Checks the inverse in the far lower tail, where the c.d.f. for shape 1 is beta times x.
     */
    @Test
    void invcdf_whenFarLowerTail_returnsKnownValues() throws MaxIterationsExceededException {
        for (final var p : new double[]{1e-300, 1e-100, 1e-20}) {
            assertEquals(p / 4.0, GammaDist.invcdf(p, 1.0, 4.0), 1e-12 * p);

            final var x = GammaDist.invcdf(p, 250.0, 2.0);
            assertTrue(x > 0.0 && Double.isFinite(x));
            assertEquals(p, GammaDist.cdf(x, 250.0, 2.0), 1e-9 * p);
        }
    }

    /**
     * Checks the inverse c.d.f. of a distribution of shape 3.0 and rate 1.5.
     */
    @Test
    void invcdf_whenShapeIsThree_returnsReferencePoint() throws MaxIterationsExceededException {
        assertRelative(2.0, GammaDist.invcdf(5.76809918873156485e-1, 3.0, 1.5));
    }

    /**
     * Checks the c.d.f. of a distribution of shape 2.0 and rate 2.0.
     */
    @Test
    void cdf_whenShapeIsTwo_returnsReferenceValue() throws MaxIterationsExceededException {
        assertRelative(1.75230963064217696e-2, GammaDist.cdf(0.1, 2.0, 2.0));
    }

    /**
     * Checks the density of a distribution of shape 2.0 and rate 2.0.
     */
    @Test
    void p_whenShapeIsTwo_returnsReferenceValue() {
        assertRelative(0.32749230123119274347, GammaDist.p(0.1, 2.0, 2.0));
    }

    /**
     * Checks the inverse c.d.f. of a distribution of shape 2.0 and rate 2.0.
     */
    @Test
    void invcdf_whenShapeIsTwo_returnsReferencePoint() throws MaxIterationsExceededException {
        assertRelative(0.1, GammaDist.invcdf(1.75230963064217696e-2, 2.0, 2.0));
    }

    /**
     * Checks the c.d.f. of a distribution of shape 5.0 and rate 0.5.
     */
    @Test
    void cdf_whenShapeIsFive_returnsReferenceValue() throws MaxIterationsExceededException {
        assertRelative(5.59506714934787589e-1, GammaDist.cdf(10.0, 5.0, 0.5));
    }

    /**
     * Checks the density of a distribution of shape 5.0 and rate 0.5.
     */
    @Test
    void p_whenShapeIsFive_returnsReferenceValue() {
        assertRelative(0.08773368488392535282, GammaDist.p(10.0, 5.0, 0.5));
    }

    /**
     * Checks the inverse c.d.f. of a distribution of shape 5.0 and rate 0.5.
     */
    @Test
    void invcdf_whenShapeIsFive_returnsReferencePoint() throws MaxIterationsExceededException {
        assertRelative(10.0, GammaDist.invcdf(5.59506714934787589e-1, 5.0, 0.5));
    }

    /**
     * Checks the c.d.f. of a distribution of shape 150.0 and rate 2.0.
     */
    @Test
    void cdf_whenShapeIsLargeAndPointBelowMode_returnsReferenceValue() throws MaxIterationsExceededException {
        assertRelative(0.04606554401489606598, GammaDist.cdf(65.0, 150.0, 2.0));
    }

    /**
     * Checks the density of a distribution of shape 150.0 and rate 2.0.
     */
    @Test
    void p_whenShapeIsLargeAndPointBelowMode_returnsReferenceValue() {
        assertRelative(0.01735820008463869232, GammaDist.p(65.0, 150.0, 2.0));
    }

    /**
     * Checks the inverse c.d.f. of a distribution of shape 150.0 and rate 2.0.
     */
    @Test
    void invcdf_whenShapeIsLargeAndPointBelowMode_returnsReferencePoint() throws MaxIterationsExceededException {
        assertRelative(65.0, GammaDist.invcdf(0.04606554401489606598, 150.0, 2.0));
    }

    /**
     * Checks the c.d.f. of a distribution of shape 150.0 and rate 2.0.
     */
    @Test
    void cdf_whenShapeIsLargeAndPointAtMean_returnsReferenceValue() throws MaxIterationsExceededException {
        assertRelative(0.51085822974935968487, GammaDist.cdf(75.0, 150.0, 2.0));
    }

    /**
     * Checks the density of a distribution of shape 150.0 and rate 2.0.
     */
    @Test
    void p_whenShapeIsLargeAndPointAtMean_returnsReferenceValue() {
        assertRelative(0.06511081891367310260, GammaDist.p(75.0, 150.0, 2.0));
    }

    /**
     * Checks the inverse c.d.f. of a distribution of shape 150.0 and rate 2.0.
     */
    @Test
    void invcdf_whenShapeIsLargeAndPointAtMean_returnsReferencePoint() throws MaxIterationsExceededException {
        assertRelative(75.0, GammaDist.invcdf(0.51085822974935968487, 150.0, 2.0));
    }

    /**
     * Checks the c.d.f. of a distribution of shape 150.0 and rate 2.0.
     */
    @Test
    void cdf_whenShapeIsLargeAndPointAboveMode_returnsReferenceValue() throws MaxIterationsExceededException {
        assertRelative(0.99008988142756661586, GammaDist.cdf(90.0, 150.0, 2.0));
    }

    /**
     * Checks the density of a distribution of shape 150.0 and rate 2.0.
     */
    @Test
    void p_whenShapeIsLargeAndPointAboveMode_returnsReferenceValue() {
        assertRelative(0.00382669951733543096, GammaDist.p(90.0, 150.0, 2.0));
    }

    /**
     * Checks the inverse c.d.f. of a distribution of shape 150.0 and rate 2.0.
     */
    @Test
    void invcdf_whenShapeIsLargeAndPointAboveMode_returnsReferencePoint() throws MaxIterationsExceededException {
        assertRelative(90.0, GammaDist.invcdf(0.99008988142756661586, 150.0, 2.0));
    }

    /**
     * Checks the density of a distribution of shape one half.
     */
    @Test
    void p_whenShapeIsOneHalf_returnsReferenceValue() {
        assertRelative(Math.exp(-POINT) / Math.sqrt(Math.PI * POINT), GammaDist.p(POINT, 0.5, 1.0));
    }

    /**
     * Checks the c.d.f. of a distribution of shape one half, the error function of the square root.
     */
    @Test
    void cdf_whenShapeIsOneHalf_returnsReferenceValue() throws MaxIterationsExceededException {
        assertRelative(ERF_OF_ONE, GammaDist.cdf(1.0, 0.5, 1.0));
    }

    /**
     * Checks that a unit shape gives the exponential density.
     */
    @Test
    void p_whenShapeIsOne_matchesExponentialDensity() {
        assertRelative(BETA * Math.exp(-BETA * POINT), GammaDist.p(POINT, 1.0, BETA));
    }

    /**
     * Checks that a unit shape gives the exponential c.d.f.
     */
    @Test
    void cdf_whenShapeIsOne_matchesExponentialCdf() throws MaxIterationsExceededException {
        assertRelative(-Math.expm1(-BETA * POINT), GammaDist.cdf(POINT, 1.0, BETA));
    }

    /**
     * Checks that a unit shape gives the exponential inverse c.d.f.
     */
    @Test
    void invcdf_whenShapeIsOne_matchesExponentialInverseCdf() throws MaxIterationsExceededException {
        assertRelative(-Math.log1p(-PROBABILITY) / BETA, GammaDist.invcdf(PROBABILITY, 1.0, BETA));
    }

    /**
     * Checks that shape {@code nu / 2} and rate one half give the chi square density.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.1, 1.0, 3.0, 8.0, 20.0})
    void p_whenRateIsOneHalf_matchesChiSqDist(final double x) {
        for (final var nu : CHI_SQ_DEGREES) {
            assertRelative(ChiSqDist.p(x, nu), GammaDist.p(x, nu / 2.0, 0.5));
        }
    }

    /**
     * Checks that shape {@code nu / 2} and rate one half give the chi square c.d.f.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.1, 1.0, 3.0, 8.0, 20.0})
    void cdf_whenRateIsOneHalf_matchesChiSqDist(final double x) throws MaxIterationsExceededException {
        for (final var nu : CHI_SQ_DEGREES) {
            assertRelative(ChiSqDist.cdf(x, nu), GammaDist.cdf(x, nu / 2.0, 0.5));
        }
    }

    /**
     * Checks that shape {@code nu / 2} and rate one half give the chi square inverse c.d.f.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.05, 0.5, 0.95})
    void invcdf_whenRateIsOneHalf_matchesChiSqDist(final double probability) throws MaxIterationsExceededException {
        for (final var nu : CHI_SQ_DEGREES) {
            assertRelative(ChiSqDist.invcdf(probability, nu), GammaDist.invcdf(probability, nu / 2.0, 0.5));
        }
    }

    /**
     * Checks the divergent density at the origin.
     */
    @Test
    void p_whenPointIsZeroAndShapeIsLowerThanOne_returnsInfinity() {
        assertEquals(Double.POSITIVE_INFINITY, GammaDist.p(0.0, 0.5, BETA), 0.0);
    }

    /**
     * Checks the density at the origin for a unit shape.
     */
    @Test
    void p_whenPointIsZeroAndShapeIsOne_returnsRate() {
        assertEquals(BETA, GammaDist.p(0.0, 1.0, BETA), 0.0);
    }

    /**
     * Checks the vanishing density at the origin.
     */
    @Test
    void p_whenPointIsZeroAndShapeIsGreaterThanOne_returnsZero() {
        assertEquals(0.0, GammaDist.p(0.0, ALPHA, BETA), 0.0);
    }

    /**
     * Checks the density when the point is -1.0.
     */
    @Test
    void p_whenPointIsNegative_returnsZero() {
        assertEquals(0.0, GammaDist.p(-1.0, ALPHA, BETA), 0.0);
    }

    /**
     * Checks the c.d.f. when the point is -1.0.
     */
    @Test
    void cdf_whenPointIsNegative_returnsZero() throws MaxIterationsExceededException {
        assertEquals(0.0, GammaDist.cdf(-1.0, ALPHA, BETA), 0.0);
    }

    /**
     * Checks the density when the point is Double.NEGATIVE_INFINITY.
     */
    @Test
    void p_whenPointIsNegativeInfinity_returnsZero() {
        assertEquals(0.0, GammaDist.p(Double.NEGATIVE_INFINITY, ALPHA, BETA), 0.0);
    }

    /**
     * Checks the c.d.f. when the point is Double.NEGATIVE_INFINITY.
     */
    @Test
    void cdf_whenPointIsNegativeInfinity_returnsZero() throws MaxIterationsExceededException {
        assertEquals(0.0, GammaDist.cdf(Double.NEGATIVE_INFINITY, ALPHA, BETA), 0.0);
    }

    /**
     * Checks the density when the point is Double.POSITIVE_INFINITY.
     */
    @Test
    void p_whenPointIsPositiveInfinity_returnsZero() {
        assertEquals(0.0, GammaDist.p(Double.POSITIVE_INFINITY, ALPHA, BETA), 0.0);
    }

    /**
     * Checks the c.d.f. when the point is Double.POSITIVE_INFINITY.
     */
    @Test
    void cdf_whenPointIsPositiveInfinity_returnsOne() throws MaxIterationsExceededException {
        assertEquals(1.0, GammaDist.cdf(Double.POSITIVE_INFINITY, ALPHA, BETA), 0.0);
    }

    /**
     * Checks the density when the point is Double.NaN.
     */
    @Test
    void p_whenPointIsNaN_returnsNaN() {
        assertEquals(Double.NaN, GammaDist.p(Double.NaN, ALPHA, BETA), 0.0);
    }

    /**
     * Checks the c.d.f. when the point is Double.NaN.
     */
    @Test
    void cdf_whenPointIsNaN_returnsNaN() throws MaxIterationsExceededException {
        assertEquals(Double.NaN, GammaDist.cdf(Double.NaN, ALPHA, BETA), 0.0);
    }

    /**
     * Checks the density when the point is Double.MAX_VALUE.
     */
    @Test
    void p_whenPointIsHuge_returnsZero() {
        assertEquals(0.0, GammaDist.p(Double.MAX_VALUE, ALPHA, BETA), 0.0);
    }

    /**
     * Checks the c.d.f. when the point is Double.MAX_VALUE.
     */
    @Test
    void cdf_whenPointIsHuge_returnsOne() throws MaxIterationsExceededException {
        assertEquals(1.0, GammaDist.cdf(Double.MAX_VALUE, ALPHA, BETA), 0.0);
    }

    /**
     * Checks the c.d.f. at the origin.
     */
    @Test
    void cdf_whenPointIsZero_returnsZero() throws MaxIterationsExceededException {
        assertEquals(0.0, GammaDist.cdf(0.0, ALPHA, BETA), 0.0);
    }

    /**
     * Checks that the density remains finite when the product of rate and point underflows.
     */
    @Test
    void p_whenProductUnderflows_returnsFiniteValue() {
        assertRelative(1.0 / Math.sqrt(Math.PI), GammaDist.p(1e-200, 0.5, 1e-200));
    }

    /**
     * Checks that probabilities outside the open unit interval are rejected.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, 1.0, -0.5, 2.0, Double.NaN})
    void invcdf_whenProbabilityIsOutOfDomain_throwsIllegalArgumentException(final double probability) {
        final var dist = new GammaDist(ALPHA, BETA);

        assertThrows(IllegalArgumentException.class, () -> dist.invcdf(probability));
    }

    /**
     * Checks that the inverse c.d.f. recovers the point where the c.d.f. was evaluated.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.1, 0.5, 2.0, 5.0})
    void invcdf_whenAppliedToCdf_returnsOriginalPoint(final double x) throws MaxIterationsExceededException {
        final var dist = new GammaDist(ALPHA, BETA);

        assertRelative(x, dist.invcdf(dist.cdf(x)));
    }

    /**
     * Checks the round trip for a shape lower than one.
     */
    @ParameterizedTest
    @ValueSource(doubles = {1e-3, 0.5, 2.0})
    void invcdf_whenShapeIsLowerThanOne_returnsOriginalPoint(final double x) throws MaxIterationsExceededException {
        final var dist = new GammaDist(0.5, BETA);

        assertRelative(x, dist.invcdf(dist.cdf(x)));
    }

    /**
     * Checks that the density is the derivative of the c.d.f.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.5, 2.0, 5.0})
    void p_whenPointIsInsideSupport_matchesDerivativeOfCdf(final double x) throws MaxIterationsExceededException {
        final var dist = new GammaDist(ALPHA, BETA);
        final var h = x * DERIVATIVE_STEP;

        final var derivative = (dist.cdf(x + h) - dist.cdf(x - h)) / (2.0 * h);

        assertEquals(derivative, dist.p(x), Math.abs(derivative) * DERIVATIVE_TOLERANCE);
    }

    /**
     * Checks that the instance method delegates to the static one.
     */
    @Test
    void p_whenCalledOnInstance_matchesStaticMethod() {
        assertEquals(GammaDist.p(POINT, ALPHA, BETA), new GammaDist(ALPHA, BETA).p(POINT), 0.0);
    }

    /**
     * Checks that the instance method delegates to the static one.
     */
    @Test
    void cdf_whenCalledOnInstance_matchesStaticMethod() throws MaxIterationsExceededException {
        assertEquals(GammaDist.cdf(POINT, ALPHA, BETA), new GammaDist(ALPHA, BETA).cdf(POINT), 0.0);
    }

    /**
     * Checks that the instance method delegates to the static one.
     */
    @Test
    void invcdf_whenCalledOnInstance_matchesStaticMethod() throws MaxIterationsExceededException {
        assertEquals(GammaDist.invcdf(PROBABILITY, ALPHA, BETA), new GammaDist(ALPHA, BETA).invcdf(PROBABILITY), 0.0);
    }

    /**
     * Checks the mean.
     */
    @Test
    void getMean_whenCalled_returnsShapeOverRate() {
        assertRelative(ALPHA / BETA, new GammaDist(ALPHA, BETA).getMean());
    }

    /**
     * Checks the variance.
     */
    @Test
    void getVariance_whenCalled_returnsShapeOverSquaredRate() {
        assertRelative(ALPHA / (BETA * BETA), new GammaDist(ALPHA, BETA).getVariance());
    }

    /**
     * Checks the serialization round trip.
     */
    @Test
    void constructor_whenInstanceIsSerialized_preservesState() throws IOException, ClassNotFoundException {
        final var dist = new GammaDist(ALPHA, BETA);

        final var result = SerializationHelper.<GammaDist>deserialize(SerializationHelper.serialize(dist));

        assertNotSame(dist, result);
        assertState(ALPHA, BETA, result);
    }

    /**
     * Checks the copy constructor.
     */
    @Test
    void constructor_whenCopyingInstance_createsIndependentCopy() {
        final var dist = new GammaDist(ALPHA, BETA);

        final var result = new GammaDist(dist);
        dist.setAlpha(OTHER_ALPHA);

        assertState(ALPHA, BETA, result);
    }

    /**
     * Checks that the copy constructor rejects null.
     */
    @Test
    void constructor_whenSourceIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new GammaDist(null));
    }

    /**
     * Checks that copy returns an independent equal instance.
     */
    @Test
    void copy_whenCalled_returnsIndependentCopy() {
        final var dist = new GammaDist(ALPHA, BETA);

        final var result = dist.copy();

        assertNotSame(dist, result);
        assertState(ALPHA, BETA, result);
        result.setBeta(OTHER_BETA);
        assertState(ALPHA, BETA, dist);
    }

    /**
     * Checks that copyFrom copies both parameters.
     */
    @Test
    void copyFrom_whenInstanceIsProvided_copiesState() {
        final var source = new GammaDist(ALPHA, BETA);
        final var destination = new GammaDist(OTHER_ALPHA, OTHER_BETA);

        destination.copyFrom(source);

        assertState(ALPHA, BETA, destination);
        assertState(ALPHA, BETA, source);
    }

    /**
     * Checks that copyFrom rejects null.
     */
    @Test
    void copyFrom_whenArgumentIsNull_throwsNullPointerException() {
        final var dist = new GammaDist(ALPHA, BETA);

        assertThrows(NullPointerException.class, () -> dist.copyFrom(null));
        assertState(ALPHA, BETA, dist);
    }

    /**
     * Checks that copyFrom on itself has no effect.
     */
    @Test
    void copyFrom_whenArgumentIsSameInstance_keepsState() {
        final var dist = new GammaDist(ALPHA, BETA);

        dist.copyFrom(dist);

        assertState(ALPHA, BETA, dist);
    }

    /**
     * Checks that copyTo copies both parameters.
     */
    @Test
    void copyTo_whenInstanceIsProvided_copiesState() {
        final var source = new GammaDist(ALPHA, BETA);
        final var destination = new GammaDist(OTHER_ALPHA, OTHER_BETA);

        source.copyTo(destination);

        assertState(ALPHA, BETA, destination);
        assertState(ALPHA, BETA, source);
    }

    /**
     * Checks that copyTo rejects null.
     */
    @Test
    void copyTo_whenArgumentIsNull_throwsNullPointerException() {
        final var dist = new GammaDist(ALPHA, BETA);

        assertThrows(NullPointerException.class, () -> dist.copyTo(null));
        assertState(ALPHA, BETA, dist);
    }

    /**
     * Checks that copyTo on itself has no effect.
     */
    @Test
    void copyTo_whenArgumentIsSameInstance_keepsState() {
        final var dist = new GammaDist(ALPHA, BETA);

        dist.copyTo(dist);

        assertState(ALPHA, BETA, dist);
    }

    /**
     * Asserts that a value matches the expected one within the relative tolerance.
     *
     * @param expected expected value.
     * @param actual   obtained value.
     */
    private static void assertRelative(final double expected, final double actual) {
        assertEquals(expected, actual, Math.abs(expected) * TOLERANCE);
    }

    /**
     * Asserts the parameters of a distribution.
     *
     * @param alpha expected shape.
     * @param beta  expected rate.
     * @param dist  distribution to be checked.
     */
    private static void assertState(final double alpha, final double beta, final GammaDist dist) {
        assertEquals(alpha, dist.getAlpha(), 0.0);
        assertEquals(beta, dist.getBeta(), 0.0);
    }
}
