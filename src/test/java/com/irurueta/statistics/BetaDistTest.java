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
 * Unit tests for {@link BetaDist}. Reference values were computed with exact rational or high precision arithmetic.
 */
class BetaDistTest {

    /**
     * Relative tolerance of the comparisons.
     */
    private static final double TOLERANCE = 1e-10;

    /**
     * Relative tolerance for values computed with the quadrature.
     */
    private static final double QUADRATURE_TOLERANCE = 1e-9;

    /**
     * Relative tolerance of the comparisons against numerical derivatives.
     */
    private static final double DERIVATIVE_TOLERANCE = 1e-6;

    /**
     * Relative step of the central differences.
     */
    private static final double DERIVATIVE_STEP = 1e-5;

    /**
     * First shape parameter used in most tests.
     */
    private static final double ALPHA = 2.0;

    /**
     * Second shape parameter used in most tests.
     */
    private static final double BETA = 3.0;

    /**
     * First shape parameter of a second distribution.
     */
    private static final double OTHER_ALPHA = 0.8;

    /**
     * Second shape parameter of a second distribution.
     */
    private static final double OTHER_BETA = 5.5;

    /**
     * Value of both parameters whose product overflows.
     */
    private static final double HUGE = 1e200;

    /**
     * Point where the distribution is evaluated.
     */
    private static final double POINT = 0.25;

    /**
     * Probability where the inverse c.d.f. is evaluated.
     */
    private static final double PROBABILITY = 0.3;

    /**
     * Checks that the constructor stores both shape parameters.
     */
    @Test
    void constructor_whenParametersAreValid_setsThem() {
        assertState(ALPHA, BETA, new BetaDist(ALPHA, BETA));
    }

    /**
     * Checks that the constructor rejects an invalid first shape.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenAlphaIsInvalid_throwsIllegalArgumentException(final double v) {
        assertThrows(IllegalArgumentException.class, () -> new BetaDist(v, BETA));
    }

    /**
     * Checks that the setter rejects an invalid first shape and leaves the instance unmodified.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void setAlpha_whenValueIsInvalid_throwsIllegalArgumentException(final double v) {
        final var dist = new BetaDist(ALPHA, BETA);

        assertThrows(IllegalArgumentException.class, () -> dist.setAlpha(v));

        assertState(ALPHA, BETA, dist);
    }

    /**
     * Checks that the first shape can be changed.
     */
    @Test
    void setAlpha_whenValueIsValid_setsIt() {
        final var dist = new BetaDist(ALPHA, BETA);

        dist.setAlpha(OTHER_ALPHA);

        assertState(OTHER_ALPHA, BETA, dist);
    }

    /**
     * Checks that the constructor rejects an invalid second shape.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenBetaIsInvalid_throwsIllegalArgumentException(final double v) {
        assertThrows(IllegalArgumentException.class, () -> new BetaDist(ALPHA, v));
    }

    /**
     * Checks that the setter rejects an invalid second shape and leaves the instance unmodified.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void setBeta_whenValueIsInvalid_throwsIllegalArgumentException(final double v) {
        final var dist = new BetaDist(ALPHA, BETA);

        assertThrows(IllegalArgumentException.class, () -> dist.setBeta(v));

        assertState(ALPHA, BETA, dist);
    }

    /**
     * Checks that the second shape can be changed.
     */
    @Test
    void setBeta_whenValueIsValid_setsIt() {
        final var dist = new BetaDist(ALPHA, BETA);

        dist.setBeta(OTHER_BETA);

        assertState(ALPHA, OTHER_BETA, dist);
    }

    /**
     * Checks the c.d.f. against values computed with exact arithmetic.
     */
    @ParameterizedTest
    @CsvSource({
        "2, 3, 0.25, 2.61718750000000000e-1",
        "5, 2, 0.9, 8.85735000000000000e-1",
        "10, 20, 0.25, 1.66304949597879448e-1",
        "50, 60, 0.4, 1.24706858343100262e-1",
        "2, 3, 1e-6, 5.99999200000300000e-12"
    })
    void cdf_whenParametersAreSmall_returnsReferenceValue(
            final double a, final double b, final double x,
            final double expected) throws MaxIterationsExceededException {
        assertRelative(expected, BetaDist.cdf(x, a, b));
    }

    /**
     * Checks the c.d.f. of large parameters, including underflow, against high precision arithmetic.
     */
    @ParameterizedTest
    @CsvSource({
        "4000, 4000, 0.5, 0.5",
        "4000, 4000, 0.51, 9.63190772474718399e-1",
        "3500, 5000, 0.4, 1.35811580991779512e-2",
        "4000, 4000, 0.1, 0.0",
        "4000, 4000, 0.9, 1.0"
    })
    void cdf_whenParametersAreLarge_returnsReferenceValue(
            final double a, final double b, final double x,
            final double expected) throws MaxIterationsExceededException {
        assertEquals(expected, BetaDist.cdf(x, a, b), QUADRATURE_TOLERANCE * expected);
    }

    /**
     * Checks the density against values computed with exact arithmetic.
     */
    @ParameterizedTest
    @CsvSource({
        "2, 3, 0.25, 1.6875",
        "5, 2, 0.9, 1.9683",
        "10, 20, 0.25, 3.230764101611698",
        "50, 60, 0.4, 4.418347199192259",
        "2, 3, 1e-6, 1.1999976000012e-05",
        "0.5, 0.5, 0.25, 0.7351051938957228"
    })
    void p_whenPointIsInsideSupport_returnsReferenceValue(
            final double a, final double b, final double x, final double expected) {
        assertRelative(expected, BetaDist.p(x, a, b));
    }

    /**
     * Checks the inverse c.d.f. against distributions whose quantiles have a closed form.
     */
    @ParameterizedTest
    @CsvSource({
        "2, 3, 0.26171875, 0.25",
        "5, 2, 0.885735, 0.9",
        "0.5, 0.5, 0.3, 0.20610737385376346",
        "1, 3, 0.3, 0.11209599825739935",
        "2.5, 1, 0.3, 0.6178008505674119"
    })
    void invcdf_whenQuantileIsKnown_returnsReferenceValue(
            final double a, final double b, final double probability,
            final double expected) throws MaxIterationsExceededException {
        assertRelative(expected, BetaDist.invcdf(probability, a, b));
    }

    /**
     * Checks that both parameters equal to one give the uniform distribution.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.001, 0.25, 0.5, 0.75, 0.999})
    void cdf_whenBothParametersAreOne_matchesUniformDistribution(final double x) throws MaxIterationsExceededException {
        assertEquals(1.0, BetaDist.p(x, 1.0, 1.0), TOLERANCE);
        assertRelative(x, BetaDist.cdf(x, 1.0, 1.0));
        assertRelative(x, BetaDist.invcdf(x, 1.0, 1.0));
    }

    /**
     * Checks the density at zero for each range of the first shape parameter.
     */
    @Test
    void p_whenPointIsZero_returnsLimit() {
        assertEquals(Double.POSITIVE_INFINITY, BetaDist.p(0.0, 0.5, BETA), 0.0);
        assertEquals(BETA, BetaDist.p(0.0, 1.0, BETA), 0.0);
        assertEquals(0.0, BetaDist.p(0.0, ALPHA, BETA), 0.0);
    }

    /**
     * Checks the density at one for each range of the second shape parameter.
     */
    @Test
    void p_whenPointIsOne_returnsLimit() {
        assertEquals(Double.POSITIVE_INFINITY, BetaDist.p(1.0, ALPHA, 0.5), 0.0);
        assertEquals(ALPHA, BetaDist.p(1.0, ALPHA, 1.0), 0.0);
        assertEquals(0.0, BetaDist.p(1.0, ALPHA, BETA), 0.0);
    }

    /**
     * Checks that the density is zero outside the support.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NEGATIVE_INFINITY, -1.0, -1e-300, 1.5, 2.0, Double.POSITIVE_INFINITY})
    void p_whenPointIsOutsideSupport_returnsZero(final double x) {
        assertEquals(0.0, BetaDist.p(x, ALPHA, BETA), 0.0);
    }

    /**
     * Checks that the c.d.f. is zero below the support and at its lower end.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NEGATIVE_INFINITY, -1.0, 0.0})
    void cdf_whenPointIsNotAboveSupport_returnsZero(final double x) throws MaxIterationsExceededException {
        assertEquals(0.0, BetaDist.cdf(x, ALPHA, BETA), 0.0);
    }

    /**
     * Checks that the c.d.f. is one above the support and at its upper end.
     */
    @ParameterizedTest
    @ValueSource(doubles = {1.0, 2.0, Double.POSITIVE_INFINITY})
    void cdf_whenPointIsNotBelowSupport_returnsOne(final double x) throws MaxIterationsExceededException {
        assertEquals(1.0, BetaDist.cdf(x, ALPHA, BETA), 0.0);
    }

    /**
     * Checks that the density of NaN is NaN.
     */
    @Test
    void p_whenPointIsNaN_returnsNaN() {
        assertTrue(Double.isNaN(BetaDist.p(Double.NaN, ALPHA, BETA)));
    }

    /**
     * Checks that the c.d.f. of NaN is NaN.
     */
    @Test
    void cdf_whenPointIsNaN_returnsNaN() throws MaxIterationsExceededException {
        assertTrue(Double.isNaN(BetaDist.cdf(Double.NaN, ALPHA, BETA)));
    }

    /**
     * Checks that the static density rejects an invalid alpha.
     */
    @Test
    void p_whenAlphaIsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> BetaDist.p(POINT, 0.0, BETA));
    }

    /**
     * Checks that the static density rejects an invalid beta.
     */
    @Test
    void p_whenBetaIsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> BetaDist.p(POINT, ALPHA, 0.0));
    }

    /**
     * Checks that the static c.d.f. rejects an invalid alpha.
     */
    @Test
    void cdf_whenAlphaIsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> BetaDist.cdf(POINT, 0.0, BETA));
    }

    /**
     * Checks that the static c.d.f. rejects an invalid beta.
     */
    @Test
    void cdf_whenBetaIsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> BetaDist.cdf(POINT, ALPHA, 0.0));
    }

    /**
     * Checks that the static inverse c.d.f. rejects an invalid alpha.
     */
    @Test
    void invcdf_whenAlphaIsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> BetaDist.invcdf(PROBABILITY, 0.0, BETA));
    }

    /**
     * Checks that the static inverse c.d.f. rejects an invalid beta.
     */
    @Test
    void invcdf_whenBetaIsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> BetaDist.invcdf(PROBABILITY, ALPHA, 0.0));
    }

    /**
     * Checks that the inverse c.d.f. rejects probabilities outside (0, 1).
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, 1.0, -0.5, 1.5, Double.NaN})
    void invcdf_whenProbabilityIsOutOfDomain_throwsIllegalArgumentException(final double probability) {
        assertThrows(IllegalArgumentException.class, () -> BetaDist.invcdf(probability, ALPHA, BETA));
    }

    /**
     * Checks that inverting the c.d.f. returns the original point.
     */
    @ParameterizedTest
    @ValueSource(doubles = {1e-6, 0.01, 0.25, 0.5, 0.75, 0.99})
    void invcdf_whenAppliedToCdf_returnsOriginalPoint(final double x) throws MaxIterationsExceededException {
        final var dist = new BetaDist(ALPHA, BETA);

        assertRelative(x, dist.invcdf(dist.cdf(x)));
    }

    /**
     * Checks that the density is the derivative of the c.d.f.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.05, 0.25, 0.5, 0.75, 0.95})
    void p_whenPointIsInsideSupport_matchesDerivativeOfCdf(final double x) throws MaxIterationsExceededException {
        final var dist = new BetaDist(ALPHA, BETA);
        final var h = DERIVATIVE_STEP * x;

        final var derivative = (dist.cdf(x + h) - dist.cdf(x - h)) / (2.0 * h);

        assertEquals(derivative, dist.p(x), DERIVATIVE_TOLERANCE * derivative);
    }

    /**
     * Checks that the instance density matches the static one.
     */
    @Test
    void p_whenCalledOnInstance_matchesStaticMethod() {
        final var dist = new BetaDist(ALPHA, BETA);

        assertEquals(BetaDist.p(POINT, ALPHA, BETA), dist.p(POINT), 0.0);
    }

    /**
     * Checks that the instance c.d.f. matches the static one.
     */
    @Test
    void cdf_whenCalledOnInstance_matchesStaticMethod() throws MaxIterationsExceededException {
        final var dist = new BetaDist(ALPHA, BETA);

        assertEquals(BetaDist.cdf(POINT, ALPHA, BETA), dist.cdf(POINT), 0.0);
    }

    /**
     * Checks that the instance inverse c.d.f. matches the static one.
     */
    @Test
    void invcdf_whenCalledOnInstance_matchesStaticMethod() throws MaxIterationsExceededException {
        final var dist = new BetaDist(ALPHA, BETA);

        assertEquals(BetaDist.invcdf(PROBABILITY, ALPHA, BETA), dist.invcdf(PROBABILITY), 0.0);
    }

    /**
     * Checks the mean.
     */
    @Test
    void getMean_whenCalled_returnsReferenceValue() {
        assertRelative(0.4, new BetaDist(ALPHA, BETA).getMean());
    }

    /**
     * Checks the variance.
     */
    @Test
    void getVariance_whenCalled_returnsReferenceValue() {
        assertRelative(0.04, new BetaDist(ALPHA, BETA).getVariance());
    }

    /**
     * Checks that the moments of huge parameters do not overflow.
     */
    @Test
    void getVariance_whenParametersAreHuge_returnsFiniteValue() {
        final var dist = new BetaDist(HUGE, HUGE);

        assertRelative(0.5, dist.getMean());
        assertRelative(0.25 / (2.0 * HUGE), dist.getVariance());
    }

    /**
     * Checks that serialization preserves the state.
     */
    @Test
    void constructor_whenInstanceIsSerialized_preservesState() throws IOException, ClassNotFoundException {
        final var dist = new BetaDist(ALPHA, BETA);

        final var bytes = SerializationHelper.serialize(dist);
        final var result = SerializationHelper.<BetaDist>deserialize(bytes);

        assertNotSame(dist, result);
        assertState(ALPHA, BETA, result);
    }

    /**
     * Checks that the copy constructor creates an independent instance.
     */
    @Test
    void constructor_whenCopyingInstance_createsIndependentCopy() {
        final var dist = new BetaDist(ALPHA, BETA);

        final var result = new BetaDist(dist);
        dist.setAlpha(OTHER_ALPHA);

        assertState(ALPHA, BETA, result);
    }

    /**
     * Checks that the copy constructor rejects a null instance.
     */
    @Test
    void constructor_whenSourceIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new BetaDist(null));
    }

    /**
     * Checks that copy creates an independent instance.
     */
    @Test
    void copy_whenCalled_returnsIndependentCopy() {
        final var dist = new BetaDist(ALPHA, BETA);

        final var result = dist.copy();

        assertNotSame(dist, result);
        dist.setBeta(OTHER_BETA);
        assertState(ALPHA, BETA, result);
    }

    /**
     * Checks that copyFrom copies the state of another instance.
     */
    @Test
    void copyFrom_whenInstanceIsProvided_copiesState() {
        final var source = new BetaDist(ALPHA, BETA);
        final var dist = new BetaDist(OTHER_ALPHA, OTHER_BETA);

        dist.copyFrom(source);
        source.setAlpha(OTHER_ALPHA);

        assertState(ALPHA, BETA, dist);
    }

    /**
     * Checks that copyFrom rejects a null instance and leaves the instance unmodified.
     */
    @Test
    void copyFrom_whenArgumentIsNull_throwsNullPointerException() {
        final var dist = new BetaDist(ALPHA, BETA);

        assertThrows(NullPointerException.class, () -> dist.copyFrom(null));

        assertState(ALPHA, BETA, dist);
    }

    /**
     * Checks that copying an instance into itself keeps its state.
     */
    @Test
    void copyFrom_whenArgumentIsSameInstance_keepsState() {
        final var dist = new BetaDist(ALPHA, BETA);

        dist.copyFrom(dist);

        assertState(ALPHA, BETA, dist);
    }

    /**
     * Checks that copyTo copies the state into another instance.
     */
    @Test
    void copyTo_whenInstanceIsProvided_copiesState() {
        final var dist = new BetaDist(ALPHA, BETA);
        final var result = new BetaDist(OTHER_ALPHA, OTHER_BETA);

        dist.copyTo(result);
        dist.setAlpha(OTHER_ALPHA);

        assertState(ALPHA, BETA, result);
    }

    /**
     * Checks that copyTo rejects a null instance.
     */
    @Test
    void copyTo_whenArgumentIsNull_throwsNullPointerException() {
        final var dist = new BetaDist(ALPHA, BETA);

        assertThrows(NullPointerException.class, () -> dist.copyTo(null));
    }

    /**
     * Checks that copying an instance to itself keeps its state.
     */
    @Test
    void copyTo_whenArgumentIsSameInstance_keepsState() {
        final var dist = new BetaDist(ALPHA, BETA);

        dist.copyTo(dist);

        assertState(ALPHA, BETA, dist);
    }

    /**
     * Compares two values with a relative tolerance.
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
     * @param alpha expected first shape parameter.
     * @param beta  expected second shape parameter.
     * @param dist  distribution to be checked.
     */
    private static void assertState(final double alpha, final double beta, final BetaDist dist) {
        assertEquals(alpha, dist.getAlpha(), 0.0);
        assertEquals(beta, dist.getBeta(), 0.0);
    }
}
