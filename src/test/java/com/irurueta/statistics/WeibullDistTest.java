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
 * Unit tests for {@link WeibullDist}. Reference values were computed with 80-digit decimal arithmetic.
 */
class WeibullDistTest {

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
     * Scale of the distribution used in most tests.
     */
    private static final double LAMBDA = 2.5;

    /**
     * Shape of the distribution used in most tests.
     */
    private static final double K = 1.7;

    /**
     * Scale of a second distribution.
     */
    private static final double OTHER_LAMBDA = 0.8;

    /**
     * Shape of a second distribution, lower than one.
     */
    private static final double OTHER_K = 0.6;

    /**
     * Point where the distribution is evaluated.
     */
    private static final double POINT = 2.0;

    /**
     * Probability where the inverse c.d.f. is evaluated.
     */
    private static final double PROBABILITY = 0.3;

    /**
     * Checks that the constructor stores scale and shape.
     */
    @Test
    void constructor_whenParametersAreValid_setsThem() {
        final var dist = new WeibullDist(LAMBDA, K);

        assertEquals(LAMBDA, dist.getLambda(), 0.0);
        assertEquals(K, dist.getK(), 0.0);
    }

    /**
     * Checks that the constructor rejects an invalid scale.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenLambdaIsInvalid_throwsIllegalArgumentException(final double v) {
        assertThrows(IllegalArgumentException.class, () -> new WeibullDist(v, K));
    }

    /**
     * Checks that the setter rejects an invalid scale and leaves the instance unmodified.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void setLambda_whenValueIsInvalid_throwsIllegalArgumentException(final double v) {
        final var dist = new WeibullDist(LAMBDA, K);

        assertThrows(IllegalArgumentException.class, () -> dist.setLambda(v));

        assertEquals(LAMBDA, dist.getLambda(), 0.0);
    }

    /**
     * Checks that the scale can be changed.
     */
    @Test
    void setLambda_whenValueIsValid_setsIt() {
        final var dist = new WeibullDist(LAMBDA, K);

        dist.setLambda(OTHER_LAMBDA);

        assertEquals(OTHER_LAMBDA, dist.getLambda(), 0.0);
    }

    /**
     * Checks that the constructor rejects an invalid shape.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenKIsInvalid_throwsIllegalArgumentException(final double v) {
        assertThrows(IllegalArgumentException.class, () -> new WeibullDist(LAMBDA, v));
    }

    /**
     * Checks that the setter rejects an invalid shape and leaves the instance unmodified.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void setK_whenValueIsInvalid_throwsIllegalArgumentException(final double v) {
        final var dist = new WeibullDist(LAMBDA, K);

        assertThrows(IllegalArgumentException.class, () -> dist.setK(v));

        assertEquals(K, dist.getK(), 0.0);
    }

    /**
     * Checks that the shape can be changed.
     */
    @Test
    void setK_whenValueIsValid_setsIt() {
        final var dist = new WeibullDist(LAMBDA, K);

        dist.setK(OTHER_K);

        assertEquals(OTHER_K, dist.getK(), 0.0);
    }

    /**
     * Checks the density at a point below the scale.
     */
    @Test
    void p_whenSmallPoint_returnsReferenceValue() {
        assertRelative(0.15001058626689684, WeibullDist.p(0.3, LAMBDA, K));
    }

    /**
     * Checks the c.d.f. at a point below the scale.
     */
    @Test
    void cdf_whenSmallPoint_returnsReferenceValue() {
        assertRelative(0.026835801460749296, WeibullDist.cdf(0.3, LAMBDA, K));
    }

    /**
     * Checks the density at a point close to the scale.
     */
    @Test
    void p_whenIntermediatePoint_returnsReferenceValue() {
        assertRelative(0.2934132920683592, WeibullDist.p(2.0, LAMBDA, K));
    }

    /**
     * Checks the c.d.f. at a point close to the scale.
     */
    @Test
    void cdf_whenIntermediatePoint_returnsReferenceValue() {
        assertRelative(0.4955619007767309, WeibullDist.cdf(2.0, LAMBDA, K));
    }

    /**
     * Checks the density at a point above the scale.
     */
    @Test
    void p_whenLargePoint_returnsReferenceValue() {
        assertRelative(0.014959940380878826, WeibullDist.p(6.0, LAMBDA, K));
    }

    /**
     * Checks the c.d.f. at a point above the scale.
     */
    @Test
    void cdf_whenLargePoint_returnsReferenceValue() {
        assertRelative(0.9880800871309471, WeibullDist.cdf(6.0, LAMBDA, K));
    }

    /**
     * Checks the density at a shape lower than one.
     */
    @Test
    void p_whenShapeIsLowerThanOne_returnsReferenceValue() {
        assertRelative(0.5116179337684131, WeibullDist.p(0.4, OTHER_LAMBDA, OTHER_K));
    }

    /**
     * Checks the c.d.f. at a shape lower than one.
     */
    @Test
    void cdf_whenShapeIsLowerThanOne_returnsReferenceValue() {
        assertRelative(0.4830214813755977, WeibullDist.cdf(0.4, OTHER_LAMBDA, OTHER_K));
    }

    /**
     * Checks the density at a tiny point, where the direct formula of the c.d.f. cancels.
     */
    @Test
    void p_whenTinyPoint_returnsReferenceValue() {
        assertRelative(8.993959065874084e-07, WeibullDist.p(1e-8, LAMBDA, K));
    }

    /**
     * Checks the c.d.f. at a tiny point, where the direct formula of the c.d.f. cancels.
     */
    @Test
    void cdf_whenTinyPoint_returnsReferenceValue() {
        assertRelative(5.2905641563965344e-15, WeibullDist.cdf(1e-8, LAMBDA, K));
    }

    /**
     * Checks the density at a point far in the tail.
     */
    @Test
    void p_whenFarTail_returnsReferenceValue() {
        assertRelative(3.713490211174877e-15, WeibullDist.p(20.0, LAMBDA, K));
    }

    /**
     * Checks the c.d.f. at a point far in the tail.
     */
    @Test
    void cdf_whenFarTail_returnsReferenceValue() {
        assertRelative(0.9999999999999988, WeibullDist.cdf(20.0, LAMBDA, K));
    }

    /**
     * Checks the inverse c.d.f. for an intermediate probability.
     */
    @Test
    void invcdf_whenProbabilityIsIntermediate_returnsReferenceValue() {
        assertRelative(1.3632357002452653, WeibullDist.invcdf(PROBABILITY, LAMBDA, K));
    }

    /**
     * Checks the inverse c.d.f. for a shape lower than one.
     */
    @Test
    void invcdf_whenShapeIsLowerThanOne_returnsReferenceValue() {
        assertRelative(3.212053730832089, WeibullDist.invcdf(0.9, OTHER_LAMBDA, OTHER_K));
    }

    /**
     * Checks the inverse c.d.f. for a tiny probability.
     */
    @Test
    void invcdf_whenProbabilityIsTiny_returnsReferenceValue() {
        assertRelative(3.2778348436503177e-06, WeibullDist.invcdf(1e-10, LAMBDA, K));
    }

    /**
     * Checks the mean for an intermediate shape.
     */
    @Test
    void getMean_whenShapeIsIntermediate_returnsReferenceValue() {
        assertRelative(2.2306112562483107, new WeibullDist(LAMBDA, K).getMean());
    }

    /**
     * Checks the variance for an intermediate shape.
     */
    @Test
    void getVariance_whenShapeIsIntermediate_returnsReferenceValue() {
        assertRelative(1.8240926702865834, new WeibullDist(LAMBDA, K).getVariance());
    }

    /**
     * Checks the mean for a shape lower than one.
     */
    @Test
    void getMean_whenShapeIsLowerThanOne_returnsReferenceValue() {
        assertRelative(1.2036603906012449, new WeibullDist(OTHER_LAMBDA, OTHER_K).getMean());
    }

    /**
     * Checks the variance for a shape lower than one.
     */
    @Test
    void getVariance_whenShapeIsLowerThanOne_returnsReferenceValue() {
        assertRelative(4.477939755698009, new WeibullDist(OTHER_LAMBDA, OTHER_K).getVariance());
    }

    /**
     * Checks the mean for a shape greater than three.
     */
    @Test
    void getMean_whenShapeIsGreaterThanThree_returnsReferenceValue() {
        assertRelative(3.598988706011356, new WeibullDist(4.0, 3.5).getMean());
    }

    /**
     * Checks the variance for a shape greater than three.
     */
    @Test
    void getVariance_whenShapeIsGreaterThanThree_returnsReferenceValue() {
        assertRelative(1.2971640233967618, new WeibullDist(4.0, 3.5).getVariance());
    }

    /**
     * Checks the mean for a very small shape.
     */
    @Test
    void getMean_whenShapeIsVerySmall_returnsReferenceValue() {
        assertRelative(7257600.0, new WeibullDist(2.0, 0.1).getMean());
    }

    /**
     * Checks the variance for a very small shape.
     */
    @Test
    void getVariance_whenShapeIsVerySmall_returnsReferenceValue() {
        assertRelative(9.7315553599488e+18, new WeibullDist(2.0, 0.1).getVariance());
    }

    /**
     * Checks the mean for a shape just below the use of the series.
     */
    @Test
    void getMean_whenShapeIsBelowSeriesThreshold_returnsReferenceValue() {
        assertRelative(1.9772489538850582, new WeibullDist(2.0, 49.0).getMean());
    }

    /**
     * Checks the variance for a shape just below the use of the series.
     */
    @Test
    void getVariance_whenShapeIsBelowSeriesThreshold_returnsReferenceValue() {
        assertRelative(0.0026018839710885934, new WeibullDist(2.0, 49.0).getVariance());
    }

    /**
     * Checks the mean for the first shape using the series.
     */
    @Test
    void getMean_whenShapeReachesSeriesThreshold_returnsReferenceValue() {
        assertRelative(1.9776884065278266, new WeibullDist(2.0, 50.0).getMean());
    }

    /**
     * Checks the variance for the first shape using the series.
     */
    @Test
    void getVariance_whenShapeReachesSeriesThreshold_returnsReferenceValue() {
        assertRelative(0.002501370342405215, new WeibullDist(2.0, 50.0).getVariance());
    }

    /**
     * Checks the mean for a large shape.
     */
    @Test
    void getMean_whenShapeIsLarge_returnsReferenceValue() {
        assertRelative(1.998847544969191, new WeibullDist(2.0, 1000.0).getMean());
    }

    /**
     * Checks the variance for a large shape.
     */
    @Test
    void getVariance_whenShapeIsLarge_returnsReferenceValue() {
        assertRelative(6.562570725939964e-06, new WeibullDist(2.0, 1000.0).getVariance());
    }

    /**
     * Checks the mean for a huge shape.
     */
    @Test
    void getMean_whenShapeIsHuge_returnsReferenceValue() {
        assertRelative(1.9999988455706483, new WeibullDist(2.0, 1e6).getMean());
    }

    /**
     * Checks the variance for a huge shape.
     */
    @Test
    void getVariance_whenShapeIsHuge_returnsReferenceValue() {
        assertRelative(6.579719055130865e-12, new WeibullDist(2.0, 1e6).getVariance());
    }

    /**
     * Checks that a unit shape gives the exponential density.
     */
    @Test
    void p_whenShapeIsOne_matchesExponentialDensity() {
        assertRelative(Math.exp(-POINT / LAMBDA) / LAMBDA, WeibullDist.p(POINT, LAMBDA, 1.0));
    }

    /**
     * Checks that a unit shape gives the exponential c.d.f.
     */
    @Test
    void cdf_whenShapeIsOne_matchesExponentialCdf() {
        assertRelative(-Math.expm1(-POINT / LAMBDA), WeibullDist.cdf(POINT, LAMBDA, 1.0));
    }

    /**
     * Checks that a unit shape gives the exponential inverse c.d.f.
     */
    @Test
    void invcdf_whenShapeIsOne_matchesExponentialInverseCdf() {
        assertRelative(-LAMBDA * Math.log1p(-PROBABILITY), WeibullDist.invcdf(PROBABILITY, LAMBDA, 1.0));
    }

    /**
     * Checks that a unit shape gives the exponential mean.
     */
    @Test
    void getMean_whenShapeIsOne_matchesExponentialMean() {
        assertRelative(LAMBDA, new WeibullDist(LAMBDA, 1.0).getMean());
    }

    /**
     * Checks that a unit shape gives the exponential variance.
     */
    @Test
    void getVariance_whenShapeIsOne_matchesExponentialVariance() {
        assertRelative(LAMBDA * LAMBDA, new WeibullDist(LAMBDA, 1.0).getVariance());
    }

    /**
     * Checks the divergent density at the origin.
     */
    @Test
    void p_whenPointIsZeroAndShapeIsLowerThanOne_returnsInfinity() {
        assertEquals(Double.POSITIVE_INFINITY, WeibullDist.p(0.0, LAMBDA, OTHER_K), 0.0);
    }

    /**
     * Checks the density at the origin for a unit shape.
     */
    @Test
    void p_whenPointIsZeroAndShapeIsOne_returnsInverseScale() {
        assertEquals(1.0 / LAMBDA, WeibullDist.p(0.0, LAMBDA, 1.0), 0.0);
    }

    /**
     * Checks the vanishing density at the origin.
     */
    @Test
    void p_whenPointIsZeroAndShapeIsGreaterThanOne_returnsZero() {
        assertEquals(0.0, WeibullDist.p(0.0, LAMBDA, K), 0.0);
    }

    /**
     * Checks the density when the point is -1.0.
     */
    @Test
    void p_whenPointIsNegative_returnsZero() {
        assertEquals(0.0, WeibullDist.p(-1.0, LAMBDA, K), 0.0);
    }

    /**
     * Checks the c.d.f. when the point is -1.0.
     */
    @Test
    void cdf_whenPointIsNegative_returnsZero() {
        assertEquals(0.0, WeibullDist.cdf(-1.0, LAMBDA, K), 0.0);
    }

    /**
     * Checks the density when the point is NEGATIVE_INFINITY.
     */
    @Test
    void p_whenPointIsNegativeInfinity_returnsZero() {
        assertEquals(0.0, WeibullDist.p(Double.NEGATIVE_INFINITY, LAMBDA, K), 0.0);
    }

    /**
     * Checks the c.d.f. when the point is NEGATIVE_INFINITY.
     */
    @Test
    void cdf_whenPointIsNegativeInfinity_returnsZero() {
        assertEquals(0.0, WeibullDist.cdf(Double.NEGATIVE_INFINITY, LAMBDA, K), 0.0);
    }

    /**
     * Checks the density when the point is POSITIVE_INFINITY.
     */
    @Test
    void p_whenPointIsPositiveInfinity_returnsZero() {
        assertEquals(0.0, WeibullDist.p(Double.POSITIVE_INFINITY, LAMBDA, K), 0.0);
    }

    /**
     * Checks the c.d.f. when the point is POSITIVE_INFINITY.
     */
    @Test
    void cdf_whenPointIsPositiveInfinity_returnsOne() {
        assertEquals(1.0, WeibullDist.cdf(Double.POSITIVE_INFINITY, LAMBDA, K), 0.0);
    }

    /**
     * Checks the density when the point is MAX_VALUE.
     */
    @Test
    void p_whenPointIsHuge_returnsZero() {
        assertEquals(0.0, WeibullDist.p(Double.MAX_VALUE, LAMBDA, K), 0.0);
    }

    /**
     * Checks the c.d.f. when the point is 0.0.
     */
    @Test
    void cdf_whenPointIsZero_returnsZero() {
        assertEquals(0.0, WeibullDist.cdf(0.0, LAMBDA, K), 0.0);
    }

    /**
     * Checks the density when the point is NaN.
     */
    @Test
    void p_whenPointIsNaN_returnsNaN() {
        assertEquals(Double.NaN, WeibullDist.p(Double.NaN, LAMBDA, K), 0.0);
    }

    /**
     * Checks the c.d.f. when the point is NaN.
     */
    @Test
    void cdf_whenPointIsNaN_returnsNaN() {
        assertEquals(Double.NaN, WeibullDist.cdf(Double.NaN, LAMBDA, K), 0.0);
    }

    /**
     * Checks that the static method rejects an invalid lambda.
     */
    @Test
    void p_whenLambdaIsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> WeibullDist.p(POINT, 0.0, K));
    }

    /**
     * Checks that the static method rejects an invalid shape.
     */
    @Test
    void p_whenShapeIsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> WeibullDist.p(POINT, LAMBDA, 0.0));
    }

    /**
     * Checks that the static method rejects an invalid lambda.
     */
    @Test
    void cdf_whenLambdaIsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> WeibullDist.cdf(POINT, 0.0, K));
    }

    /**
     * Checks that the static method rejects an invalid shape.
     */
    @Test
    void cdf_whenShapeIsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> WeibullDist.cdf(POINT, LAMBDA, 0.0));
    }

    /**
     * Checks that the static method rejects an invalid lambda.
     */
    @Test
    void invcdf_whenLambdaIsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> WeibullDist.invcdf(PROBABILITY, 0.0, K));
    }

    /**
     * Checks that the static method rejects an invalid shape.
     */
    @Test
    void invcdf_whenShapeIsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> WeibullDist.invcdf(PROBABILITY, LAMBDA, 0.0));
    }

    /**
     * Checks that probabilities outside the open unit interval are rejected.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, 1.0, -0.5, 2.0, Double.NaN})
    void invcdf_whenProbabilityIsOutOfDomain_throwsIllegalArgumentException(final double probability) {
        final var dist = new WeibullDist(LAMBDA, K);

        assertThrows(IllegalArgumentException.class, () -> dist.invcdf(probability));
    }

    /**
     * Checks that the inverse c.d.f. recovers the point where the c.d.f. was evaluated.
     */
    @ParameterizedTest
    @ValueSource(doubles = {1e-3, 0.5, 2.0, 5.0})
    void invcdf_whenAppliedToCdf_returnsOriginalPoint(final double x) {
        final var dist = new WeibullDist(LAMBDA, K);

        assertRelative(x, dist.invcdf(dist.cdf(x)));
    }

    /**
     * Checks that the density is the derivative of the c.d.f.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.5, 2.0, 5.0})
    void p_whenPointIsInsideSupport_matchesDerivativeOfCdf(final double x) {
        final var dist = new WeibullDist(LAMBDA, K);
        final var h = x * DERIVATIVE_STEP;

        final var derivative = (dist.cdf(x + h) - dist.cdf(x - h)) / (2.0 * h);

        assertEquals(derivative, dist.p(x), Math.abs(derivative) * DERIVATIVE_TOLERANCE);
    }

    /**
     * Checks that the instance density delegates to the static one.
     */
    @Test
    void p_whenCalledOnInstance_matchesStaticMethod() {
        assertEquals(WeibullDist.p(POINT, LAMBDA, K), new WeibullDist(LAMBDA, K).p(POINT), 0.0);
    }

    /**
     * Checks that the instance c.d.f. delegates to the static one.
     */
    @Test
    void cdf_whenCalledOnInstance_matchesStaticMethod() {
        assertEquals(WeibullDist.cdf(POINT, LAMBDA, K), new WeibullDist(LAMBDA, K).cdf(POINT), 0.0);
    }

    /**
     * Checks that the instance inverse c.d.f. delegates to the static one.
     */
    @Test
    void invcdf_whenCalledOnInstance_matchesStaticMethod() {
        assertEquals(WeibullDist.invcdf(PROBABILITY, LAMBDA, K), new WeibullDist(LAMBDA, K).invcdf(PROBABILITY), 0.0);
    }

    /**
     * Checks the serialization round trip.
     */
    @Test
    void constructor_whenInstanceIsSerialized_preservesState() throws IOException, ClassNotFoundException {
        final var dist = new WeibullDist(LAMBDA, K);

        final var result = SerializationHelper.<WeibullDist>deserialize(SerializationHelper.serialize(dist));

        assertNotSame(dist, result);
        assertState(LAMBDA, K, result);
    }

    /**
     * Checks the copy constructor.
     */
    @Test
    void constructor_whenCopyingInstance_createsIndependentCopy() {
        final var dist = new WeibullDist(LAMBDA, K);

        final var result = new WeibullDist(dist);
        dist.setLambda(OTHER_LAMBDA);

        assertState(LAMBDA, K, result);
    }

    /**
     * Checks that the copy constructor rejects null.
     */
    @Test
    void constructor_whenSourceIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new WeibullDist(null));
    }

    /**
     * Checks that copy returns an independent equal instance.
     */
    @Test
    void copy_whenCalled_returnsIndependentCopy() {
        final var dist = new WeibullDist(LAMBDA, K);

        final var result = dist.copy();

        assertNotSame(dist, result);
        assertState(LAMBDA, K, result);
        result.setK(OTHER_K);
        assertState(LAMBDA, K, dist);
    }

    /**
     * Checks that copyFrom copies both parameters.
     */
    @Test
    void copyFrom_whenInstanceIsProvided_copiesState() {
        final var source = new WeibullDist(LAMBDA, K);
        final var destination = new WeibullDist(OTHER_LAMBDA, OTHER_K);

        destination.copyFrom(source);

        assertState(LAMBDA, K, destination);
        assertState(LAMBDA, K, source);
    }

    /**
     * Checks that copyFrom rejects null.
     */
    @Test
    void copyFrom_whenArgumentIsNull_throwsNullPointerException() {
        final var dist = new WeibullDist(LAMBDA, K);

        assertThrows(NullPointerException.class, () -> dist.copyFrom(null));
        assertState(LAMBDA, K, dist);
    }

    /**
     * Checks that copyFrom on itself has no effect.
     */
    @Test
    void copyFrom_whenArgumentIsSameInstance_keepsState() {
        final var dist = new WeibullDist(LAMBDA, K);

        dist.copyFrom(dist);

        assertState(LAMBDA, K, dist);
    }

    /**
     * Checks that copyTo copies both parameters.
     */
    @Test
    void copyTo_whenInstanceIsProvided_copiesState() {
        final var source = new WeibullDist(LAMBDA, K);
        final var destination = new WeibullDist(OTHER_LAMBDA, OTHER_K);

        source.copyTo(destination);

        assertState(LAMBDA, K, destination);
        assertState(LAMBDA, K, source);
    }

    /**
     * Checks that copyTo rejects null.
     */
    @Test
    void copyTo_whenArgumentIsNull_throwsNullPointerException() {
        final var dist = new WeibullDist(LAMBDA, K);

        assertThrows(NullPointerException.class, () -> dist.copyTo(null));
        assertState(LAMBDA, K, dist);
    }

    /**
     * Checks that copyTo on itself has no effect.
     */
    @Test
    void copyTo_whenArgumentIsSameInstance_keepsState() {
        final var dist = new WeibullDist(LAMBDA, K);

        dist.copyTo(dist);

        assertState(LAMBDA, K, dist);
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
     * @param lambda expected scale.
     * @param k      expected shape.
     * @param dist   distribution to be checked.
     */
    private static void assertState(final double lambda, final double k, final WeibullDist dist) {
        assertEquals(lambda, dist.getLambda(), 0.0);
        assertEquals(k, dist.getK(), 0.0);
    }
}
