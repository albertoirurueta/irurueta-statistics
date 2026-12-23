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
 * Unit tests for {@link LognormalDist}. Reference values were computed with 150-digit decimal arithmetic.
 */
class LognormalDistTest {

    /**
     * Maximum relative error.
     */
    private static final double TOLERANCE = 1e-10;

    /**
     * Relative step of the central differences.
     */
    private static final double STEP = 1e-5;

    /**
     * Maximum relative error of a central difference.
     */
    private static final double DERIVATIVE_TOLERANCE = 1e-8;

    /**
     * Mean of the logarithm of the distribution under test.
     */
    private static final double MU = 1.5;

    /**
     * Standard deviation of the logarithm of the distribution under test.
     */
    private static final double SIG = 2.0;

    /**
     * Mean of the logarithm of a second distribution.
     */
    private static final double OTHER_MU = -1.0;

    /**
     * Standard deviation of the logarithm of a second distribution.
     */
    private static final double OTHER_SIG = 0.25;

    /**
     * Point where the distribution is evaluated.
     */
    private static final double X = 0.5;

    /**
     * Probability where the inverse is evaluated.
     */
    private static final double PROBABILITY = 0.3;

    /**
     * Mean of the logarithm for which one factor of the variance underflows.
     */
    private static final double UNDERFLOW_MU = -1000.0;

    /**
     * Standard deviation of the logarithm for which one factor of the variance overflows.
     */
    private static final double OVERFLOW_SIG = 30.0;

    /**
     * Value of exp(-200), the variance for the underflowing mean and overflowing standard deviation.
     */
    private static final double EXP_MINUS_200 = 1.38389652673673753e-87;

    /**
     * The constructor keeps valid parameters.
     */
    @Test
    void constructor_whenParametersAreValid_setsParameters() {
        final var dist = new LognormalDist(MU, SIG);

        assertEquals(MU, dist.getMu());
        assertEquals(SIG, dist.getSig());
    }

    /**
     * The constructor rejects a location which is not finite.
     *
     * @param mu invalid location.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void constructor_whenMuIsNotFinite_throwsIllegalArgumentException(final double mu) {
        assertThrows(IllegalArgumentException.class, () -> new LognormalDist(mu, SIG));
    }

    /**
     * The constructor rejects a scale which is not finite and positive.
     *
     * @param sig invalid scale.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenSigIsInvalid_throwsIllegalArgumentException(final double sig) {
        assertThrows(IllegalArgumentException.class, () -> new LognormalDist(MU, sig));
    }

    /**
     * Valid values are stored by the setters.
     */
    @Test
    void setMu_whenValueIsValid_setsValue() {
        final var dist = new LognormalDist(MU, SIG);

        dist.setMu(OTHER_MU);

        assertEquals(OTHER_MU, dist.getMu());
    }

    /**
     * An invalid location is rejected and the instance is not modified.
     */
    @Test
    void setMu_whenValueIsNaN_throwsAndKeepsValue() {
        final var dist = new LognormalDist(MU, SIG);

        assertThrows(IllegalArgumentException.class, () -> dist.setMu(Double.NaN));
        assertEquals(MU, dist.getMu());
    }

    /**
     * A valid scale is stored.
     */
    @Test
    void setSig_whenValueIsValid_setsValue() {
        final var dist = new LognormalDist(MU, SIG);

        dist.setSig(OTHER_SIG);

        assertEquals(OTHER_SIG, dist.getSig());
    }

    /**
     * An invalid scale is rejected and the instance is not modified.
     */
    @Test
    void setSig_whenValueIsZero_throwsAndKeepsValue() {
        final var dist = new LognormalDist(MU, SIG);

        assertThrows(IllegalArgumentException.class, () -> dist.setSig(0.0));
        assertEquals(SIG, dist.getSig());
    }

    /**
     * Density matches the reference values.
     *
     * @param x        evaluation point.
     * @param mu       mean of the logarithm.
     * @param sig      standard deviation of the logarithm.
     * @param expected expected density.
     */
    @ParameterizedTest
    @CsvSource({
        "1.0, 0.0, 1.0, 3.98942280401432703e-01",
        "0.5, 0.0, 1.0, 6.27496077115924367e-01",
        "2.5, 0.0, 1.0, 1.04871066889649825e-01",
        "3.0, 1.0, 0.5, 2.60838872701925961e-01",
        "0.01, 0.0, 1.0, 9.90238664959178921e-04",
        "100.0, 0.0, 1.0, 9.90238664959178762e-08",
        "0.5, 1.5, 2.0, 2.18673538604623408e-01",
        "0.001, 0.5, 2.0, 2.09363098931300257e-01"
    })
    void p_whenInsideSupport_returnsReferenceValue(
            final double x, final double mu, final double sig, final double expected) {
        assertRelative(expected, LognormalDist.p(x, mu, sig), TOLERANCE);
        assertRelative(expected, new LognormalDist(mu, sig).p(x), TOLERANCE);
    }

    /**
     * Cumulative distribution matches the reference values.
     *
     * @param x        evaluation point.
     * @param mu       mean of the logarithm.
     * @param sig      standard deviation of the logarithm.
     * @param expected expected probability.
     */
    @ParameterizedTest
    @CsvSource({
        "1.0, 0.0, 1.0, 0.5",
        "0.5, 0.0, 1.0, 2.44108595785582722e-01",
        "2.5, 0.0, 1.0, 8.20242786104214638e-01",
        "3.0, 1.0, 0.5, 5.78174100802873125e-01",
        "0.01, 0.0, 1.0, 2.06064339597172021e-06",
        "100.0, 0.0, 1.0, 9.99997939356604082e-01",
        "0.5, 1.5, 2.0, 1.36413918773038295e-01",
        "0.001, 0.5, 2.0, 1.06164352513868135e-04"
    })
    void cdf_whenInsideSupport_returnsReferenceValue(
            final double x, final double mu, final double sig, final double expected) {
        assertRelative(expected, LognormalDist.cdf(x, mu, sig), TOLERANCE);
        assertRelative(expected, new LognormalDist(mu, sig).cdf(x), TOLERANCE);
    }

    /**
     * Cumulative distribution equals the normal one evaluated at the logarithm.
     *
     * @param x evaluation point.
     */
    @ParameterizedTest
    @ValueSource(doubles = {1e-3, 0.5, 1.0, 4.0, 50.0, 1e4})
    void cdf_whenInsideSupport_matchesNormalCdfOfLogarithm(final double x) {
        assertRelative(NormalDist.cdf(Math.log(x), MU, SIG), LognormalDist.cdf(x, MU, SIG), TOLERANCE);
    }

    /**
     * Inverse cumulative distribution matches the reference values.
     *
     * @param p        probability.
     * @param mu       mean of the logarithm.
     * @param sig      standard deviation of the logarithm.
     * @param expected expected value.
     */
    @ParameterizedTest
    @CsvSource({
        "0.5, 0.0, 1.0, 1.0",
        "0.25, 0.0, 1.0, 5.09416283863277419e-01",
        "0.975, 0.0, 1.0, 7.09907138423133333",
        "0.1, 1.0, 0.5, 1.43221789349868489",
        "1e-10, 1.5, 2.0, 1.33675316183911654e-05",
        "0.999999, -1.0, 0.25, 1.20726331777065377"
    })
    void invcdf_whenProbabilityIsValid_returnsReferenceValue(
            final double p, final double mu, final double sig, final double expected) {
        assertRelative(expected, LognormalDist.invcdf(p, mu, sig), TOLERANCE);
        assertRelative(expected, new LognormalDist(mu, sig).invcdf(p), TOLERANCE);
    }

    /**
     * The inverse recovers the point where the cumulative distribution was evaluated.
     *
     * @param x evaluation point.
     */
    @ParameterizedTest
    @ValueSource(doubles = {1e-3, 0.5, 1.0, 4.0, 50.0, 1e3})
    void invcdf_whenAppliedToCdf_returnsOriginalValue(final double x) {
        final var dist = new LognormalDist(MU, SIG);

        assertRelative(x, dist.invcdf(dist.cdf(x)), TOLERANCE);
    }

    /**
     * Probabilities outside (0, 1) are rejected.
     *
     * @param p invalid probability.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, 1.0, -0.5, 1.5, Double.NaN})
    void invcdf_whenProbabilityIsInvalid_throwsIllegalArgumentException(final double p) {
        final var dist = new LognormalDist(MU, SIG);

        assertThrows(IllegalArgumentException.class, () -> dist.invcdf(p));
        assertThrows(IllegalArgumentException.class, () -> LognormalDist.invcdf(p, MU, SIG));
    }

    /**
     * Static methods reject invalid parameters.
     */
    @Test
    void p_whenParametersAreInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> LognormalDist.p(X, Double.NaN, SIG));
        assertThrows(IllegalArgumentException.class, () -> LognormalDist.p(X, MU, 0.0));
    }

    /**
     * Static methods reject invalid parameters.
     */
    @Test
    void cdf_whenParametersAreInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> LognormalDist.cdf(X, Double.NaN, SIG));
        assertThrows(IllegalArgumentException.class, () -> LognormalDist.cdf(X, MU, 0.0));
    }

    /**
     * Static methods reject invalid parameters.
     */
    @Test
    void invcdf_whenParametersAreInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> LognormalDist.invcdf(PROBABILITY, Double.NaN, SIG));
        assertThrows(IllegalArgumentException.class, () -> LognormalDist.invcdf(PROBABILITY, MU, 0.0));
    }

    /**
     * Density is zero at and below the lower end of the support, and at infinity.
     *
     * @param x evaluation point.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NEGATIVE_INFINITY, -1.0, 0.0, Double.POSITIVE_INFINITY})
    void p_whenOutsideSupport_returnsZero(final double x) {
        assertEquals(0.0, new LognormalDist(MU, SIG).p(x));
    }

    /**
     * Cumulative distribution is zero at and below the lower end of the support.
     *
     * @param x evaluation point.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NEGATIVE_INFINITY, -1.0, 0.0})
    void cdf_whenBelowSupport_returnsZero(final double x) {
        assertEquals(0.0, new LognormalDist(MU, SIG).cdf(x));
    }

    /**
     * Cumulative distribution is one at infinity.
     */
    @Test
    void cdf_whenPositiveInfinity_returnsOne() {
        assertEquals(1.0, new LognormalDist(MU, SIG).cdf(Double.POSITIVE_INFINITY));
    }

    /**
     * NaN is propagated by the density and the cumulative distribution.
     */
    @Test
    void cdf_whenNaN_returnsNaN() {
        final var dist = new LognormalDist(MU, SIG);

        assertTrue(Double.isNaN(dist.p(Double.NaN)));
        assertTrue(Double.isNaN(dist.cdf(Double.NaN)));
    }

    /**
     * Density is the derivative of the cumulative distribution.
     *
     * @param x evaluation point.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.1, 1.0, 4.0, 20.0})
    void p_whenInsideSupport_matchesCentralDifferenceOfCdf(final double x) {
        final var dist = new LognormalDist(MU, SIG);
        final var h = STEP * x;

        final var derivative = (dist.cdf(x + h) - dist.cdf(x - h)) / (2.0 * h);

        assertRelative(derivative, dist.p(x), DERIVATIVE_TOLERANCE);
    }

    /**
     * Mean and variance match the reference values.
     *
     * @param mu       mean of the logarithm.
     * @param sig      standard deviation of the logarithm.
     * @param mean     expected mean.
     * @param variance expected variance.
     */
    @ParameterizedTest
    @CsvSource({
        "0.0, 1.0, 1.64872127070012819, 4.67077427047160487",
        "1.0, 0.5, 3.08021684891803105, 2.69475812434494788",
        "1.5, 2.0, 33.1154519586923115, 58777.5085567693604",
        "-1.0, 0.25, 3.79557188183089589e-01, 9.29130774347518458e-03",
        "0.5, 1e-4, 1.64872127894373444, 2.71828186923327333e-08"
    })
    void getVariance_whenParametersAreSet_returnsReferenceMoments(
            final double mu, final double sig, final double mean, final double variance) {
        final var dist = new LognormalDist(mu, sig);

        assertRelative(mean, dist.getMean(), TOLERANCE);
        assertRelative(variance, dist.getVariance(), TOLERANCE);
    }

    /**
     * A finite variance is returned even if the factors of its textbook formula would overflow and underflow.
     */
    @Test
    void getVariance_whenFactorsWouldOverflow_returnsFiniteValue() {
        final var dist = new LognormalDist(UNDERFLOW_MU, OVERFLOW_SIG);

        assertRelative(EXP_MINUS_200, dist.getVariance(), TOLERANCE);
    }

    /**
     * Moments which overflow are infinite.
     */
    @Test
    void getVariance_whenItOverflows_returnsPositiveInfinity() {
        final var dist = new LognormalDist(-UNDERFLOW_MU, OVERFLOW_SIG);

        assertEquals(Double.POSITIVE_INFINITY, dist.getMean());
        assertEquals(Double.POSITIVE_INFINITY, dist.getVariance());
    }

    /**
     * Serialization preserves the parameters.
     *
     * @throws IOException            if serialization fails.
     * @throws ClassNotFoundException if deserialization fails.
     */
    @Test
    void serialization_whenRoundTrip_preservesState() throws IOException, ClassNotFoundException {
        final var dist = new LognormalDist(MU, SIG);

        final var result = SerializationHelper.<LognormalDist>deserialize(SerializationHelper.serialize(dist));

        assertNotSame(dist, result);
        assertEquals(MU, result.getMu());
        assertEquals(SIG, result.getSig());
    }

    /**
     * The copy constructor creates an independent instance with equal state.
     */
    @Test
    void constructor_whenCopying_createsIndependentInstance() {
        final var dist = new LognormalDist(MU, SIG);

        final var result = new LognormalDist(dist);
        dist.setMu(OTHER_MU);
        dist.setSig(OTHER_SIG);

        assertEquals(MU, result.getMu());
        assertEquals(SIG, result.getSig());
    }

    /**
     * The copy constructor rejects null.
     */
    @Test
    void constructor_whenOtherIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new LognormalDist(null));
    }

    /**
     * Copy returns an independent instance with equal state.
     */
    @Test
    void copy_whenCalled_returnsIndependentInstance() {
        final var dist = new LognormalDist(MU, SIG);

        final var result = dist.copy();
        dist.setMu(OTHER_MU);
        dist.setSig(OTHER_SIG);

        assertNotSame(dist, result);
        assertEquals(MU, result.getMu());
        assertEquals(SIG, result.getSig());
    }

    /**
     * copyFrom replaces the state.
     */
    @Test
    void copyFrom_whenOtherIsProvided_replacesState() {
        final var source = new LognormalDist(MU, SIG);
        final var result = new LognormalDist(OTHER_MU, OTHER_SIG);

        result.copyFrom(source);

        assertEquals(MU, result.getMu());
        assertEquals(SIG, result.getSig());
    }

    /**
     * Self copy has no effect.
     */
    @Test
    void copyFrom_whenSelf_keepsState() {
        final var dist = new LognormalDist(MU, SIG);

        dist.copyFrom(dist);

        assertEquals(MU, dist.getMu());
        assertEquals(SIG, dist.getSig());
    }

    /**
     * copyFrom rejects null.
     */
    @Test
    void copyFrom_whenOtherIsNull_throwsNullPointerException() {
        final var dist = new LognormalDist(MU, SIG);

        assertThrows(NullPointerException.class, () -> dist.copyFrom(null));
    }

    /**
     * copyTo writes the state into the result.
     */
    @Test
    void copyTo_whenResultIsProvided_copiesState() {
        final var source = new LognormalDist(MU, SIG);
        final var result = new LognormalDist(OTHER_MU, OTHER_SIG);

        source.copyTo(result);

        assertEquals(MU, result.getMu());
        assertEquals(SIG, result.getSig());
    }

    /**
     * copyTo rejects null.
     */
    @Test
    void copyTo_whenResultIsNull_throwsNullPointerException() {
        final var dist = new LognormalDist(MU, SIG);

        assertThrows(NullPointerException.class, () -> dist.copyTo(null));
    }

    /**
     * Asserts that two values are equal up to a relative error.
     *
     * @param expected  expected value.
     * @param actual    actual value.
     * @param tolerance maximum relative error.
     */
    private static void assertRelative(final double expected, final double actual, final double tolerance) {
        assertEquals(expected, actual, tolerance * Math.abs(expected));
    }
}
