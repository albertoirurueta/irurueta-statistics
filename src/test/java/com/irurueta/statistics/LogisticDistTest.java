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
 * Unit tests for {@link LogisticDist}.
 */
class LogisticDistTest {

    /**
     * Relative tolerance.
     */
    private static final double TOLERANCE = 1e-10;

    /**
     * Relative tolerance of numerical derivatives.
     */
    private static final double DERIVATIVE_TOLERANCE = 1e-7;

    /**
     * Step of central differences.
     */
    private static final double STEP = 1e-5;

    /**
     * Mean used in most tests.
     */
    private static final double MU = 1.5;

    /**
     * Standard deviation used in most tests.
     */
    private static final double SIG = 2.0;

    /**
     * Alternative mean.
     */
    private static final double OTHER_MU = -7.0;

    /**
     * Alternative standard deviation.
     */
    private static final double OTHER_SIG = 4.0;

    /**
     * Evaluation point.
     */
    private static final double X = 2.0;

    /**
     * Probability.
     */
    private static final double PROBABILITY = 0.9;

    /**
     * Value of z whose magnitude would overflow a naive implementation, as a distance from the mean.
     */
    private static final double FAR = 2000.0;

    /**
     * Checks that the constructor stores the parameters.
     */
    @Test
    void constructor_whenValidParameters_setsState() {
        final var dist = new LogisticDist(MU, SIG);

        assertState(MU, SIG, dist);
    }

    /**
     * Checks that the constructor rejects a mean that is not finite.
     */
    @Test
    void constructor_whenMuIsNotFinite_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new LogisticDist(Double.NaN, SIG));
        assertThrows(IllegalArgumentException.class, () -> new LogisticDist(Double.POSITIVE_INFINITY, SIG));
    }

    /**
     * Checks that the constructor rejects an invalid standard deviation.
     */
    @Test
    void constructor_whenSigIsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> new LogisticDist(MU, 0.0));
        assertThrows(IllegalArgumentException.class, () -> new LogisticDist(MU, -1.0));
        assertThrows(IllegalArgumentException.class, () -> new LogisticDist(MU, Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> new LogisticDist(MU, Double.POSITIVE_INFINITY));
    }

    /**
     * Checks that setters store valid values.
     */
    @Test
    void setters_whenValidValues_setState() {
        final var dist = new LogisticDist(MU, SIG);

        dist.setMu(OTHER_MU);
        dist.setSig(OTHER_SIG);

        assertState(OTHER_MU, OTHER_SIG, dist);
    }

    /**
     * Checks that setters reject invalid values and leave the instance unmodified.
     */
    @Test
    void setters_whenInvalidValues_throwsIllegalArgumentException() {
        final var dist = new LogisticDist(MU, SIG);

        assertThrows(IllegalArgumentException.class, () -> dist.setMu(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> dist.setSig(0.0));

        assertState(MU, SIG, dist);
    }

    /**
     * Checks the density against high precision values.
     */
    @Test
    void p_whenKnownValues_returnsExpectedDensity() {
        assertRelative(4.53449841058554459e-01, LogisticDist.p(0.0, 0.0, 1.0));
        assertRelative(2.15458376728019152e-01, LogisticDist.p(X, MU, SIG));
        assertRelative(1.48127140509000804e-02, LogisticDist.p(-3.0, MU, SIG));
        assertRelative(4.06767661320263623e-04, LogisticDist.p(10.0, MU, SIG));
        assertRelative(3.08699839493372564e-09, LogisticDist.p(-20.0, MU, SIG));
        assertRelative(1.23991158889369409e-304, LogisticDist.p(-770.0, MU, SIG));
    }

    /**
     * Checks the c.d.f. against high precision values.
     */
    @Test
    void cdf_whenKnownValues_returnsExpectedProbability() {
        assertRelative(0.5, LogisticDist.cdf(0.0, 0.0, 1.0));
        assertRelative(6.11459150805744533e-01, LogisticDist.cdf(X, MU, SIG));
        assertRelative(1.66092207662243800e-02, LogisticDist.cdf(-3.0, MU, SIG));
        assertRelative(9.99551273113363226e-01, LogisticDist.cdf(10.0, MU, SIG));
        assertRelative(3.40390284208186640e-09, LogisticDist.cdf(-20.0, MU, SIG));
        assertRelative(1.36719817345087894e-304, LogisticDist.cdf(-770.0, MU, SIG));
    }

    /**
     * Checks the inverse c.d.f. against high precision values.
     */
    @Test
    void invcdf_whenKnownValues_returnsExpectedQuantile() {
        assertRelative(3.92278679843278377e+00, LogisticDist.invcdf(PROBABILITY, MU, SIG));
        assertRelative(-9.22786798432783439e-01, LogisticDist.invcdf(0.1, MU, SIG));
        assertRelative(-7.60189017561054925e+02, LogisticDist.invcdf(1e-300, MU, SIG));
        assertRelative(1.67337792485310501e+01, LogisticDist.invcdf(0.999999, MU, SIG));
        assertRelative(-9.34279586921049510e-01, LogisticDist.invcdf(0.3, 0.0, SIG));
        assertRelative(9.34279586921049288e-01, LogisticDist.invcdf(0.7, 0.0, SIG));
    }

    /**
     * Checks that the inverse c.d.f. keeps relative precision near the median.
     */
    @Test
    void invcdf_whenNearMedian_keepsRelativePrecision() {
        assertEquals(MU, LogisticDist.invcdf(0.5, MU, SIG), 0.0);
        assertRelative(4.41063152831159542e-10, LogisticDist.invcdf(0.5000000001, 0.0, SIG));
        assertRelative(-4.41063152831159542e-10, LogisticDist.invcdf(0.4999999999, 0.0, SIG));
    }

    /**
     * Checks that values of z above 1000 in magnitude do not overflow.
     */
    @Test
    void cdf_whenZIsAbove1000_returnsLimitsWithoutOverflow() {
        assertEquals(1.0, LogisticDist.cdf(MU + FAR, MU, SIG), 0.0);
        assertEquals(0.0, LogisticDist.cdf(MU - FAR, MU, SIG), 0.0);
    }

    /**
     * Checks that the density for values of z above 1000 in magnitude is zero.
     */
    @Test
    void p_whenZIsAbove1000_returnsZero() {
        assertEquals(0.0, LogisticDist.p(MU + FAR, MU, SIG), 0.0);
        assertEquals(0.0, LogisticDist.p(MU - FAR, MU, SIG), 0.0);
    }

    /**
     * Checks the values at infinity.
     */
    @Test
    void cdf_whenInfinite_returnsLimits() {
        assertEquals(0.0, LogisticDist.cdf(Double.NEGATIVE_INFINITY, MU, SIG), 0.0);
        assertEquals(1.0, LogisticDist.cdf(Double.POSITIVE_INFINITY, MU, SIG), 0.0);
    }

    /**
     * Checks that the density at infinity is zero.
     */
    @Test
    void p_whenInfinite_returnsZero() {
        assertEquals(0.0, LogisticDist.p(Double.NEGATIVE_INFINITY, MU, SIG), 0.0);
        assertEquals(0.0, LogisticDist.p(Double.POSITIVE_INFINITY, MU, SIG), 0.0);
    }

    /**
     * Checks that NaN is propagated.
     */
    @Test
    void p_whenNaN_returnsNaN() {
        assertTrue(Double.isNaN(LogisticDist.p(Double.NaN, MU, SIG)));
    }

    /**
     * Checks that NaN is propagated by the c.d.f.
     */
    @Test
    void cdf_whenNaN_returnsNaN() {
        assertTrue(Double.isNaN(LogisticDist.cdf(Double.NaN, MU, SIG)));
    }

    /**
     * Checks that the static p method rejects invalid parameters.
     */
    @Test
    void p_whenInvalidParameters_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> LogisticDist.p(X, Double.NaN, SIG));
        assertThrows(IllegalArgumentException.class, () -> LogisticDist.p(X, MU, 0.0));
    }

    /**
     * Checks that the static cdf method rejects invalid parameters.
     */
    @Test
    void cdf_whenInvalidParameters_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> LogisticDist.cdf(X, Double.NaN, SIG));
        assertThrows(IllegalArgumentException.class, () -> LogisticDist.cdf(X, MU, 0.0));
    }

    /**
     * Checks that the static invcdf method rejects invalid parameters.
     */
    @Test
    void invcdf_whenInvalidParameters_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> LogisticDist.invcdf(PROBABILITY, Double.NaN, SIG));
        assertThrows(IllegalArgumentException.class, () -> LogisticDist.invcdf(PROBABILITY, MU, 0.0));
    }

    /**
     * Checks that probabilities outside (0, 1) are rejected.
     */
    @Test
    void invcdf_whenProbabilityOutOfDomain_throwsIllegalArgumentException() {
        final var dist = new LogisticDist(MU, SIG);

        assertThrows(IllegalArgumentException.class, () -> dist.invcdf(0.0));
        assertThrows(IllegalArgumentException.class, () -> dist.invcdf(1.0));
        assertThrows(IllegalArgumentException.class, () -> dist.invcdf(Double.NaN));
    }

    /**
     * Checks that the inverse c.d.f. reverses the c.d.f.
     */
    @Test
    void invcdf_whenAppliedToCdf_returnsOriginalValue() {
        final var dist = new LogisticDist(MU, SIG);

        for (final var x : new double[]{-10.0, -1.0, 0.5, 2.0, 7.0}) {
            assertRelative(x, dist.invcdf(dist.cdf(x)));
        }
    }

    /**
     * Checks the density against a central difference of the c.d.f.
     */
    @Test
    void p_whenComparedWithCentralDifference_matches() {
        final var dist = new LogisticDist(MU, SIG);

        for (final var x : new double[]{-4.0, 0.0, 1.5, 3.0, 6.0}) {
            final var derivative = (dist.cdf(x + STEP) - dist.cdf(x - STEP)) / (2.0 * STEP);
            assertEquals(derivative, dist.p(x), derivative * DERIVATIVE_TOLERANCE);
        }
    }

    /**
     * Checks that instance methods match static ones through the interface.
     */
    @Test
    void cdf_whenUsedThroughContinuousDistribution_matchesStaticMethods() throws MaxIterationsExceededException {
        final ContinuousDistribution dist = new LogisticDist(MU, SIG);

        assertEquals(LogisticDist.p(X, MU, SIG), dist.p(X), 0.0);
        assertEquals(LogisticDist.cdf(X, MU, SIG), dist.cdf(X), 0.0);
        assertEquals(LogisticDist.invcdf(PROBABILITY, MU, SIG), dist.invcdf(PROBABILITY), 0.0);
    }

    /**
     * Checks the mean.
     */
    @Test
    void getMean_whenCalled_returnsMu() {
        assertEquals(MU, new LogisticDist(MU, SIG).getMean(), 0.0);
    }

    /**
     * Checks the variance.
     */
    @Test
    void getVariance_whenCalled_returnsSquaredSig() {
        assertEquals(SIG * SIG, new LogisticDist(MU, SIG).getVariance(), 0.0);
    }

    /**
     * Checks that a serialized and deserialized distribution keeps its state.
     */
    @Test
    void serialization_whenRoundTrip_keepsState() throws IOException, ClassNotFoundException {
        final var dist = new LogisticDist(MU, SIG);

        final var bytes = SerializationHelper.serialize(dist);
        final var result = SerializationHelper.<LogisticDist>deserialize(bytes);

        assertNotSame(dist, result);
        assertState(MU, SIG, result);
    }

    /**
     * Checks that the copy constructor creates an independent instance with the same state.
     */
    @Test
    void constructor_whenCopying_returnsIndependentInstanceWithSameState() {
        final var dist = new LogisticDist(MU, SIG);

        final var result = new LogisticDist(dist);

        assertNotSame(dist, result);
        assertState(MU, SIG, result);
        result.setMu(OTHER_MU);
        result.setSig(OTHER_SIG);
        assertState(MU, SIG, dist);
    }

    /**
     * Checks that copy creates an independent instance with the same state.
     */
    @Test
    void copy_whenCopying_returnsIndependentInstanceWithSameState() {
        final var dist = new LogisticDist(MU, SIG);

        final var result = dist.copy();

        assertNotSame(dist, result);
        assertState(MU, SIG, result);
        result.setMu(OTHER_MU);
        result.setSig(OTHER_SIG);
        assertState(MU, SIG, dist);
    }

    /**
     * Checks that the copy constructor rejects null.
     */
    @Test
    void constructor_whenOtherIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new LogisticDist(null));
    }

    /**
     * Checks that copyFrom copies the state into an independent instance.
     */
    @Test
    void copyFrom_whenCalled_copiesState() {
        final var dist = new LogisticDist(MU, SIG);
        final var result = new LogisticDist(OTHER_MU, OTHER_SIG);

        result.copyFrom(dist);

        assertState(MU, SIG, result);
        result.setMu(OTHER_MU);
        assertState(MU, SIG, dist);
    }

    /**
     * Checks that copyFrom rejects null.
     */
    @Test
    void copyFrom_whenNull_throwsNullPointerException() {
        final var dist = new LogisticDist(MU, SIG);

        assertThrows(NullPointerException.class, () -> dist.copyFrom(null));

        assertState(MU, SIG, dist);
    }

    /**
     * Checks that copyFrom with itself keeps the state.
     */
    @Test
    void copyFrom_whenSelf_keepsState() {
        final var dist = new LogisticDist(MU, SIG);

        dist.copyFrom(dist);

        assertState(MU, SIG, dist);
    }

    /**
     * Checks that copyTo copies the state into an independent instance.
     */
    @Test
    void copyTo_whenCalled_copiesState() {
        final var dist = new LogisticDist(MU, SIG);
        final var result = new LogisticDist(OTHER_MU, OTHER_SIG);

        dist.copyTo(result);

        assertState(MU, SIG, result);
        result.setMu(OTHER_MU);
        assertState(MU, SIG, dist);
    }

    /**
     * Checks that copyTo rejects null.
     */
    @Test
    void copyTo_whenNull_throwsNullPointerException() {
        final var dist = new LogisticDist(MU, SIG);

        assertThrows(NullPointerException.class, () -> dist.copyTo(null));

        assertState(MU, SIG, dist);
    }

    /**
     * Checks that copyTo with itself keeps the state.
     */
    @Test
    void copyTo_whenSelf_keepsState() {
        final var dist = new LogisticDist(MU, SIG);

        dist.copyTo(dist);

        assertState(MU, SIG, dist);
    }

    /**
     * Checks a value with relative tolerance.
     *
     * @param expected expected value.
     * @param actual   actual value.
     */
    private static void assertRelative(final double expected, final double actual) {
        assertEquals(expected, actual, Math.abs(expected) * TOLERANCE);
    }

    /**
     * Checks the parameters of a distribution.
     *
     * @param mu   expected mean.
     * @param sig  expected standard deviation.
     * @param dist distribution to be checked.
     */
    private static void assertState(final double mu, final double sig, final LogisticDist dist) {
        assertEquals(mu, dist.getMu(), 0.0);
        assertEquals(sig, dist.getSig(), 0.0);
    }
}
