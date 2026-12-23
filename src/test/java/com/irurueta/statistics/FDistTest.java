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
 * Unit tests for {@link FDist}.
 */
class FDistTest {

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
     * Numerator degrees of freedom used in most tests.
     */
    private static final double NU1 = 5.0;

    /**
     * Denominator degrees of freedom used in most tests.
     */
    private static final double NU2 = 7.0;

    /**
     * Numerator degrees of freedom of a second distribution.
     */
    private static final double OTHER_NU1 = 1.5;

    /**
     * Denominator degrees of freedom of a second distribution.
     */
    private static final double OTHER_NU2 = 12.0;

    /**
     * Point where the distribution is evaluated.
     */
    private static final double POINT = 2.0;

    /**
     * Probability where the inverse c.d.f. is evaluated.
     */
    private static final double PROBABILITY = 0.3;

    /**
     * Checks that the constructor stores the degrees of freedom.
     */
    @Test
    void constructor_whenParametersAreValid_setsThem() {
        final var dist = new FDist(NU1, NU2);

        assertState(NU1, NU2, dist);
    }

    /**
     * Checks that the constructor rejects an invalid nu1.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenNu1IsInvalid_throwsIllegalArgumentException(final double v) {
        assertThrows(IllegalArgumentException.class, () -> new FDist(v, NU2));
    }

    /**
     * Checks that the setter rejects an invalid nu1 and leaves the instance unmodified.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void setNu1_whenValueIsInvalid_throwsIllegalArgumentException(final double v) {
        final var dist = new FDist(NU1, NU2);

        assertThrows(IllegalArgumentException.class, () -> dist.setNu1(v));

        assertState(NU1, NU2, dist);
    }

    /**
     * Checks that nu1 can be changed.
     */
    @Test
    void setNu1_whenValueIsValid_setsIt() {
        final var dist = new FDist(NU1, NU2);

        dist.setNu1(OTHER_NU1);

        assertState(OTHER_NU1, NU2, dist);
    }

    /**
     * Checks that the constructor rejects an invalid nu2.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenNu2IsInvalid_throwsIllegalArgumentException(final double v) {
        assertThrows(IllegalArgumentException.class, () -> new FDist(NU1, v));
    }

    /**
     * Checks that the setter rejects an invalid nu2 and leaves the instance unmodified.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void setNu2_whenValueIsInvalid_throwsIllegalArgumentException(final double v) {
        final var dist = new FDist(NU1, NU2);

        assertThrows(IllegalArgumentException.class, () -> dist.setNu2(v));

        assertState(NU1, NU2, dist);
    }

    /**
     * Checks that nu2 can be changed.
     */
    @Test
    void setNu2_whenValueIsValid_setsIt() {
        final var dist = new FDist(NU1, NU2);

        dist.setNu2(OTHER_NU2);

        assertState(NU1, OTHER_NU2, dist);
    }

    /**
     * Checks the c.d.f. against its reference value at 1.0 with 4.0 and 6.0 degrees of freedom.
     */
    @Test
    void cdf_whenCenterOfFourAndSix_returnsReferenceValue() throws MaxIterationsExceededException {
        assertRelative(5.24800000000000000e-1, FDist.cdf(1.0, 4.0, 6.0));
    }

    /**
     * Checks the inverse c.d.f. against the reference table at 1.0 with 4.0 and 6.0 degrees of freedom.
     */
    @Test
    void invcdf_whenCenterOfFourAndSix_returnsReferencePoint() throws MaxIterationsExceededException {
        assertRelative(1.0, FDist.invcdf(5.24800000000000000e-1, 4.0, 6.0));
    }

    /**
     * Checks the c.d.f. against its reference value at 2.5 with 4.0 and 6.0 degrees of freedom.
     */
    @Test
    void cdf_whenUpperTailOfFourAndSix_returnsReferenceValue() throws MaxIterationsExceededException {
        assertRelative(8.48388671875000000e-1, FDist.cdf(2.5, 4.0, 6.0));
    }

    /**
     * Checks the inverse c.d.f. against the reference table at 2.5 with 4.0 and 6.0 degrees of freedom.
     */
    @Test
    void invcdf_whenUpperTailOfFourAndSix_returnsReferencePoint() throws MaxIterationsExceededException {
        assertRelative(2.5, FDist.invcdf(8.48388671875000000e-1, 4.0, 6.0));
    }

    /**
     * Checks the c.d.f. against its reference value at 0.5 with 10.0 and 20.0 degrees of freedom.
     */
    @Test
    void cdf_whenTenAndTwenty_returnsReferenceValue() throws MaxIterationsExceededException {
        assertRelative(1.29839625830400000e-1, FDist.cdf(0.5, 10.0, 20.0));
    }

    /**
     * Checks the inverse c.d.f. against the reference table at 0.5 with 10.0 and 20.0 degrees of freedom.
     */
    @Test
    void invcdf_whenTenAndTwenty_returnsReferencePoint() throws MaxIterationsExceededException {
        assertRelative(0.5, FDist.invcdf(1.29839625830400000e-1, 10.0, 20.0));
    }

    /**
     * Checks the c.d.f. against its reference value at 3.0 with 2.0 and 8.0 degrees of freedom.
     */
    @Test
    void cdf_whenTwoAndEight_returnsReferenceValue() throws MaxIterationsExceededException {
        assertRelative(8.93377759266972095e-1, FDist.cdf(3.0, 2.0, 8.0));
    }

    /**
     * Checks the inverse c.d.f. against the reference table at 3.0 with 2.0 and 8.0 degrees of freedom.
     */
    @Test
    void invcdf_whenTwoAndEight_returnsReferencePoint() throws MaxIterationsExceededException {
        assertRelative(3.0, FDist.invcdf(8.93377759266972095e-1, 2.0, 8.0));
    }

    /**
     * Checks the density, which is exactly 0.41472 at 1 for 4 and 6 degrees of freedom.
     */
    @Test
    void p_whenPointIsOne_returnsReferenceValue() {
        assertRelative(0.41472, FDist.p(1.0, 4.0, 6.0));
    }

    /**
     * Checks the density in the upper tail, computed with exact rational arithmetic.
     */
    @Test
    void p_whenUpperTail_returnsReferenceValue() {
        assertRelative(0.098876953125, FDist.p(2.5, 4.0, 6.0));
    }

    /**
     * Checks the density against the closed form of one and one degrees of freedom.
     */
    @ParameterizedTest
    @ValueSource(doubles = {1e-310, 1e-8, 0.3, 1.0, 7.0, 1e8})
    void p_whenBothParametersAreOne_matchesClosedForm(final double x) {
        assertRelative(1.0 / (Math.PI * Math.sqrt(x) * (1.0 + x)), FDist.p(x, 1.0, 1.0));
    }

    /**
     * Checks the c.d.f. against the closed form of one and one degrees of freedom.
     */
    @ParameterizedTest
    @ValueSource(doubles = {1e-310, 1e-8, 0.3, 1.0, 7.0, 1e8})
    void cdf_whenBothParametersAreOne_matchesClosedForm(final double x) throws MaxIterationsExceededException {
        assertRelative(2.0 / Math.PI * Math.atan(Math.sqrt(x)), FDist.cdf(x, 1.0, 1.0));
    }

    /**
     * Checks that nu1 * x overflowing a double does not spoil the c.d.f.
     */
    @Test
    void cdf_whenProductOverflows_returnsReferenceValue() throws MaxIterationsExceededException {
        // with nu1 = 2 the c.d.f. is 1 - (1 + 2 x / nu2)^(-nu2 / 2)
        assertRelative(-Math.expm1(-3.1 * Math.log(10.0)), FDist.cdf(1e308, 2.0, 0.02));
    }

    /**
     * Checks the density and c.d.f. at the largest double.
     */
    @Test
    void cdf_whenPointIsHuge_returnsOne() throws MaxIterationsExceededException {
        assertEquals(1.0, FDist.cdf(Double.MAX_VALUE, NU1, NU2), 0.0);
        assertEquals(0.0, FDist.p(Double.MAX_VALUE, NU1, NU2), 0.0);
    }

    /**
     * Checks the symmetry between both degrees of freedom.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.1, 0.5, 1.0, 2.0, 10.0})
    void cdf_whenArgumentsAreReciprocal_isComplementary(final double x) throws MaxIterationsExceededException {
        final var expected = 1.0 - FDist.cdf(1.0 / x, NU2, NU1);

        assertRelative(expected, FDist.cdf(x, NU1, NU2));
    }

    /**
     * Checks the inverse c.d.f. against the closed form of two numerator degrees of freedom.
     */
    @ParameterizedTest
    @ValueSource(doubles = {1e-20, 1e-6, 0.3, 0.5, 0.9, 0.999999})
    void invcdf_whenNu1IsTwo_matchesClosedForm(final double probability) throws MaxIterationsExceededException {
        final var expected = 4.0 * Math.expm1(-0.25 * Math.log1p(-probability));

        assertRelative(expected, FDist.invcdf(probability, 2.0, 8.0));
    }

    /**
     * Checks a tiny probability whose incomplete beta inverse is above 0.5, where 1 - p cannot be used.
     */
    @Test
    void invcdf_whenTinyProbabilityAndLargeNu1_matchesClosedForm() throws MaxIterationsExceededException {
        // with nu2 = 2 the c.d.f. is w^(nu1 / 2)
        final var w = Math.pow(1e-20, 0.01);

        assertRelative(w / (100.0 * (1.0 - w)), FDist.invcdf(1e-20, 200.0, 2.0));
    }

    /**
     * Checks a quantile whose incomplete beta inverse is indistinguishable from 1.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.3, 0.5, 0.9})
    void invcdf_whenComplementIsTiny_matchesClosedForm(final double probability) throws MaxIterationsExceededException {
        // with nu1 = 2 the c.d.f. is 1 - (1 + 2 x / nu2)^(-nu2 / 2)
        final var expected = 0.01 * Math.expm1(-100.0 * Math.log1p(-probability));

        assertRelative(expected, FDist.invcdf(probability, 2.0, 0.02));
    }

    /**
     * Checks a quantile beyond the range of a double.
     */
    @Test
    void invcdf_whenQuantileExceedsDoubleRange_returnsInfinity() throws MaxIterationsExceededException {
        assertEquals(Double.POSITIVE_INFINITY, FDist.invcdf(0.9999, 2.0, 0.02), 0.0);
    }

    /**
     * Checks that probabilities outside the open unit interval are rejected.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, 1.0, -0.5, 2.0, Double.NaN})
    void invcdf_whenProbabilityIsOutOfDomain_throwsIllegalArgumentException(final double probability) {
        final var dist = new FDist(NU1, NU2);

        assertThrows(IllegalArgumentException.class, () -> dist.invcdf(probability));
    }

    /**
     * Checks that the inverse c.d.f. recovers the point where the c.d.f. was evaluated.
     */
    @ParameterizedTest
    @ValueSource(doubles = {1e-3, 0.3, 1.0, 2.0, 5.0})
    void invcdf_whenAppliedToCdf_returnsOriginalPoint(final double x) throws MaxIterationsExceededException {
        final var dist = new FDist(NU1, NU2);

        assertRelative(x, dist.invcdf(dist.cdf(x)));
    }

    /**
     * Checks that the density is the derivative of the c.d.f.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.3, 1.0, 3.0})
    void p_whenPointIsInsideSupport_matchesDerivativeOfCdf(final double x) throws MaxIterationsExceededException {
        final var dist = new FDist(NU1, NU2);
        final var h = x * DERIVATIVE_STEP;

        final var derivative = (dist.cdf(x + h) - dist.cdf(x - h)) / (2.0 * h);

        assertEquals(derivative, dist.p(x), Math.abs(derivative) * DERIVATIVE_TOLERANCE);
    }

    /**
     * Checks the divergent density at the origin.
     */
    @Test
    void p_whenPointIsZeroAndNu1IsLowerThanTwo_returnsLimit() {
        assertEquals(Double.POSITIVE_INFINITY, FDist.p(0.0, 1.5, NU2), 0.0);
    }

    /**
     * Checks the unit density at the origin.
     */
    @Test
    void p_whenPointIsZeroAndNu1IsTwo_returnsLimit() {
        assertEquals(1.0, FDist.p(0.0, 2.0, NU2), 0.0);
    }

    /**
     * Checks the vanishing density at the origin.
     */
    @Test
    void p_whenPointIsZeroAndNu1IsGreaterThanTwo_returnsLimit() {
        assertEquals(0.0, FDist.p(0.0, 3.0, NU2), 0.0);
    }

    /**
     * Checks the density when the point is -1.0.
     */
    @Test
    void p_whenPointIsNegative_returnsZero() {
        assertEquals(0.0, FDist.p(-1.0, NU1, NU2), 0.0);
    }

    /**
     * Checks the c.d.f. when the point is -1.0.
     */
    @Test
    void cdf_whenPointIsNegative_returnsZero() throws MaxIterationsExceededException {
        assertEquals(0.0, FDist.cdf(-1.0, NU1, NU2), 0.0);
    }

    /**
     * Checks the c.d.f. when the point is 0.0.
     */
    @Test
    void cdf_whenPointIsZero_returnsZero() throws MaxIterationsExceededException {
        assertEquals(0.0, FDist.cdf(0.0, NU1, NU2), 0.0);
    }

    /**
     * Checks the density when the point is NEGATIVE_INFINITY.
     */
    @Test
    void p_whenPointIsNegativeInfinity_returnsZero() {
        assertEquals(0.0, FDist.p(Double.NEGATIVE_INFINITY, NU1, NU2), 0.0);
    }

    /**
     * Checks the c.d.f. when the point is NEGATIVE_INFINITY.
     */
    @Test
    void cdf_whenPointIsNegativeInfinity_returnsZero() throws MaxIterationsExceededException {
        assertEquals(0.0, FDist.cdf(Double.NEGATIVE_INFINITY, NU1, NU2), 0.0);
    }

    /**
     * Checks the density when the point is POSITIVE_INFINITY.
     */
    @Test
    void p_whenPointIsPositiveInfinity_returnsZero() {
        assertEquals(0.0, FDist.p(Double.POSITIVE_INFINITY, NU1, NU2), 0.0);
    }

    /**
     * Checks the c.d.f. when the point is POSITIVE_INFINITY.
     */
    @Test
    void cdf_whenPointIsPositiveInfinity_returnsOne() throws MaxIterationsExceededException {
        assertEquals(1.0, FDist.cdf(Double.POSITIVE_INFINITY, NU1, NU2), 0.0);
    }

    /**
     * Checks the density when the point is NaN.
     */
    @Test
    void p_whenPointIsNaN_returnsNaN() {
        assertEquals(Double.NaN, FDist.p(Double.NaN, NU1, NU2), 0.0);
    }

    /**
     * Checks the c.d.f. when the point is NaN.
     */
    @Test
    void cdf_whenPointIsNaN_returnsNaN() throws MaxIterationsExceededException {
        assertEquals(Double.NaN, FDist.cdf(Double.NaN, NU1, NU2), 0.0);
    }

    /**
     * Checks the mean for nu2 greater than two.
     */
    @Test
    void getMean_whenNu2IsGreaterThanTwo_returnsValue() {
        assertRelative(1.5, new FDist(4.0, 6.0).getMean());
    }

    /**
     * Checks the divergent mean.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.5, 2.0})
    void getMean_whenNu2IsNotGreaterThanTwo_returnsInfinity(final double v) {
        assertEquals(Double.POSITIVE_INFINITY, new FDist(NU1, v).getMean(), 0.0);
    }

    /**
     * Checks the variance for nu2 greater than four.
     */
    @Test
    void getVariance_whenNu2IsGreaterThanFour_returnsValue() {
        assertRelative(4.5, new FDist(4.0, 6.0).getVariance());
    }

    /**
     * Checks that the variance does not overflow for huge degrees of freedom.
     */
    @Test
    void getVariance_whenDegreesOfFreedomAreHuge_returnsValue() {
        assertRelative(4e-200, new FDist(1e200, 1e200).getVariance());
    }

    /**
     * Checks the divergent variance.
     */
    @ParameterizedTest
    @ValueSource(doubles = {1.0, 2.0, 3.0, 4.0})
    void getVariance_whenNu2IsNotGreaterThanFour_returnsInfinity(final double v) {
        assertEquals(Double.POSITIVE_INFINITY, new FDist(NU1, v).getVariance(), 0.0);
    }

    /**
     * Checks that the static method rejects an invalid nu1.
     */
    @Test
    void p_whenNu1IsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> FDist.p(POINT, 0.0, NU2));
    }

    /**
     * Checks that the static method rejects an invalid nu2.
     */
    @Test
    void p_whenNu2IsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> FDist.p(POINT, NU1, 0.0));
    }

    /**
     * Checks that the static method rejects an invalid nu1.
     */
    @Test
    void cdf_whenNu1IsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> FDist.cdf(POINT, 0.0, NU2));
    }

    /**
     * Checks that the static method rejects an invalid nu2.
     */
    @Test
    void cdf_whenNu2IsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> FDist.cdf(POINT, NU1, 0.0));
    }

    /**
     * Checks that the static method rejects an invalid nu1.
     */
    @Test
    void invcdf_whenNu1IsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> FDist.invcdf(PROBABILITY, 0.0, NU2));
    }

    /**
     * Checks that the static method rejects an invalid nu2.
     */
    @Test
    void invcdf_whenNu2IsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> FDist.invcdf(PROBABILITY, NU1, 0.0));
    }

    /**
     * Checks that the instance density delegates to the static one.
     */
    @Test
    void p_whenCalledOnInstance_matchesStaticMethod() {
        assertEquals(FDist.p(POINT, NU1, NU2), new FDist(NU1, NU2).p(POINT), 0.0);
    }

    /**
     * Checks that the instance c.d.f. delegates to the static one.
     */
    @Test
    void cdf_whenCalledOnInstance_matchesStaticMethod() throws MaxIterationsExceededException {
        assertEquals(FDist.cdf(POINT, NU1, NU2), new FDist(NU1, NU2).cdf(POINT), 0.0);
    }

    /**
     * Checks that the instance inverse c.d.f. delegates to the static one.
     */
    @Test
    void invcdf_whenCalledOnInstance_matchesStaticMethod() throws MaxIterationsExceededException {
        assertEquals(FDist.invcdf(PROBABILITY, NU1, NU2), new FDist(NU1, NU2).invcdf(PROBABILITY), 0.0);
    }

    /**
     * Checks use through the common interface.
     */
    @Test
    void cdf_whenUsedThroughInterface_returnsReferenceValue() throws MaxIterationsExceededException {
        final ContinuousDistribution dist = new FDist(4.0, 6.0);

        assertRelative(5.24800000000000000e-1, dist.cdf(1.0));
    }

    /**
     * Checks the serialization round trip.
     */
    @Test
    void constructor_whenInstanceIsSerialized_preservesState() throws IOException, ClassNotFoundException {
        final var dist = new FDist(NU1, NU2);

        final var result = SerializationHelper.<FDist>deserialize(SerializationHelper.serialize(dist));

        assertNotSame(dist, result);
        assertState(NU1, NU2, result);
    }

    /**
     * Checks the copy constructor.
     */
    @Test
    void constructor_whenCopyingInstance_createsIndependentCopy() {
        final var dist = new FDist(NU1, NU2);

        final var result = new FDist(dist);
        dist.setNu1(OTHER_NU1);

        assertState(NU1, NU2, result);
    }

    /**
     * Checks that the copy constructor rejects null.
     */
    @Test
    void constructor_whenSourceIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new FDist(null));
    }

    /**
     * Checks that copy returns an independent equal instance.
     */
    @Test
    void copy_whenCalled_returnsIndependentCopy() {
        final var dist = new FDist(NU1, NU2);

        final var result = dist.copy();

        assertNotSame(dist, result);
        assertState(NU1, NU2, result);
        result.setNu2(OTHER_NU2);
        assertState(NU1, NU2, dist);
    }

    /**
     * Checks that copyFrom copies both parameters.
     */
    @Test
    void copyFrom_whenInstanceIsProvided_copiesState() {
        final var source = new FDist(NU1, NU2);
        final var destination = new FDist(OTHER_NU1, OTHER_NU2);

        destination.copyFrom(source);

        assertState(NU1, NU2, destination);
        assertState(NU1, NU2, source);
    }

    /**
     * Checks that copyFrom rejects null.
     */
    @Test
    void copyFrom_whenArgumentIsNull_throwsNullPointerException() {
        final var dist = new FDist(NU1, NU2);

        assertThrows(NullPointerException.class, () -> dist.copyFrom(null));
        assertState(NU1, NU2, dist);
    }

    /**
     * Checks that copyFrom on itself has no effect.
     */
    @Test
    void copyFrom_whenArgumentIsSameInstance_keepsState() {
        final var dist = new FDist(NU1, NU2);

        dist.copyFrom(dist);

        assertState(NU1, NU2, dist);
    }

    /**
     * Checks that copyTo copies both parameters.
     */
    @Test
    void copyTo_whenInstanceIsProvided_copiesState() {
        final var source = new FDist(NU1, NU2);
        final var destination = new FDist(OTHER_NU1, OTHER_NU2);

        source.copyTo(destination);

        assertState(NU1, NU2, destination);
        assertState(NU1, NU2, source);
    }

    /**
     * Checks that copyTo rejects null.
     */
    @Test
    void copyTo_whenArgumentIsNull_throwsNullPointerException() {
        final var dist = new FDist(NU1, NU2);

        assertThrows(NullPointerException.class, () -> dist.copyTo(null));
        assertState(NU1, NU2, dist);
    }

    /**
     * Checks that copyTo on itself has no effect.
     */
    @Test
    void copyTo_whenArgumentIsSameInstance_keepsState() {
        final var dist = new FDist(NU1, NU2);

        dist.copyTo(dist);

        assertState(NU1, NU2, dist);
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
     * @param nu1  expected numerator degrees of freedom.
     * @param nu2  expected denominator degrees of freedom.
     * @param dist distribution to be checked.
     */
    private static void assertState(final double nu1, final double nu2, final FDist dist) {
        assertEquals(nu1, dist.getNu1(), 0.0);
        assertEquals(nu2, dist.getNu2(), 0.0);
    }
}
