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
 * Unit tests for {@link StudentTDist}.
 */
class StudentTDistTest {

    /**
     * Degrees of freedom used in tests.
     */
    private static final double NU = 5.0;

    /**
     * Location used in tests.
     */
    private static final double MU = 1.5;

    /**
     * Scale used in tests.
     */
    private static final double SIG = 2.0;

    /**
     * Degrees of freedom overwritten or set in tests.
     */
    private static final double OTHER_NU = 7.0;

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
     * Degrees of freedom for which the distribution is numerically normal.
     */
    private static final double NORMAL_NU = 1e15;

    /**
     * Checks that the constructor stores all parameters.
     */
    @Test
    void constructor_whenValidParameters_setsValues() {
        final var dist = new StudentTDist(NU, MU, SIG);

        assertEquals(NU, dist.getNu(), 0.0);
        assertEquals(MU, dist.getMu(), 0.0);
        assertEquals(SIG, dist.getSig(), 0.0);
    }

    /**
     * Checks that invalid degrees of freedom are rejected.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenInvalidNu_throwsIllegalArgumentException(final double nu) {
        assertThrows(IllegalArgumentException.class, () -> new StudentTDist(nu, MU, SIG));
    }

    /**
     * Checks that degrees of freedom below the supported minimum are rejected everywhere.
     */
    @Test
    void constructor_whenNuBelowMinimum_throwsIllegalArgumentException() {
        final var nu = Math.nextDown(StudentTDist.MIN_NU);
        final var dist = new StudentTDist(1.0, MU, SIG);

        assertThrows(IllegalArgumentException.class, () -> new StudentTDist(nu, MU, SIG));
        assertThrows(IllegalArgumentException.class, () -> new StudentTDist(Double.MIN_VALUE, MU, SIG));
        assertThrows(IllegalArgumentException.class, () -> dist.setNu(nu));
        assertThrows(IllegalArgumentException.class, () -> StudentTDist.cdf(1.0, nu, MU, SIG));
        assertEquals(1.0, dist.getNu(), 0.0);
    }

    /**
     * Checks that the smallest supported degrees of freedom can be evaluated.
     */
    @Test
    void cdf_whenMinimumNu_returnsValuesAroundOneHalf() throws MaxIterationsExceededException {
        final var dist = new StudentTDist(StudentTDist.MIN_NU, 0.0, 1.0);

        assertEquals(0.5, dist.cdf(1.0), 1e-12);
        assertEquals(0.5, dist.cdf(-1.0), 1e-12);
        assertEquals(0.0, dist.invcdf(0.5), 0.0);
        assertTrue(dist.p(1.0) > 0.0);
    }

    /**
     * Checks that a non-finite location is rejected.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY})
    void constructor_whenNonFiniteMu_throwsIllegalArgumentException(final double mu) {
        assertThrows(IllegalArgumentException.class, () -> new StudentTDist(NU, mu, SIG));
    }

    /**
     * Checks that an invalid scale is rejected.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenInvalidSig_throwsIllegalArgumentException(final double sig) {
        assertThrows(IllegalArgumentException.class, () -> new StudentTDist(NU, MU, sig));
    }

    /**
     * Checks that nu can be changed.
     */
    @Test
    void setNu_whenValid_setsValue() {
        final var dist = new StudentTDist(NU, MU, SIG);
        dist.setNu(OTHER_NU);

        assertEquals(OTHER_NU, dist.getNu(), 0.0);
    }

    /**
     * Checks that an invalid nu leaves the instance unmodified.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void setNu_whenInvalid_throwsAndKeepsValue(final double nu) {
        final var dist = new StudentTDist(NU, MU, SIG);

        assertThrows(IllegalArgumentException.class, () -> dist.setNu(nu));
        assertEquals(NU, dist.getNu(), 0.0);
    }

    /**
     * Checks that mu can be changed.
     */
    @Test
    void setMu_whenValid_setsValue() {
        final var dist = new StudentTDist(NU, MU, SIG);
        dist.setMu(OTHER_MU);

        assertEquals(OTHER_MU, dist.getMu(), 0.0);
    }

    /**
     * Checks that an invalid mu leaves the instance unmodified.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY})
    void setMu_whenInvalid_throwsAndKeepsValue(final double mu) {
        final var dist = new StudentTDist(NU, MU, SIG);

        assertThrows(IllegalArgumentException.class, () -> dist.setMu(mu));
        assertEquals(MU, dist.getMu(), 0.0);
    }

    /**
     * Checks that sig can be changed.
     */
    @Test
    void setSig_whenValid_setsValue() {
        final var dist = new StudentTDist(NU, MU, SIG);
        dist.setSig(OTHER_SIG);

        assertEquals(OTHER_SIG, dist.getSig(), 0.0);
    }

    /**
     * Checks that an invalid sig leaves the instance unmodified.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void setSig_whenInvalid_throwsAndKeepsValue(final double sig) {
        final var dist = new StudentTDist(NU, MU, SIG);

        assertThrows(IllegalArgumentException.class, () -> dist.setSig(sig));
        assertEquals(SIG, dist.getSig(), 0.0);
    }

    /**
     * Checks the c.d.f. against the reference table.
     */
    @ParameterizedTest
    @CsvSource({
            "1, 0.5, 6.47583617650433274e-1",
            "1, 2, 8.52416382349566726e-1",
            "1, -3, 1.02416382349566726e-1",
            "2, 0.5, 6.66666666666666667e-1",
            "2, 2, 9.08248290463863016e-1",
            "2, -3, 4.77329831333545660e-2",
            "3, 0.5, 6.74276017575924503e-1",
            "3, 2, 9.30337015720578412e-1",
            "3, -3, 2.88344428112186543e-2",
            "4, 0.5, 6.78335018409068363e-1",
            "4, 2, 9.41941738241592203e-1",
            "4, -3, 1.99709840358594136e-2"
    })
    void cdf_whenKnownValue_returnsExpected(final double nu, final double t, final double expected)
            throws MaxIterationsExceededException {
        assertEquals(expected, StudentTDist.cdf(t, nu, 0.0, 1.0), expected * RELATIVE_ERROR);
        assertEquals(expected, StudentTDist.cdf(MU + SIG * t, nu, MU, SIG), expected * RELATIVE_ERROR);
    }

    /**
     * Checks the c.d.f. of far tails and large degrees of freedom against high precision values.
     */
    @ParameterizedTest
    @CsvSource({
            "1, -1e200, 3.18309886183790671538e-201",
            "4, -1e9, 2.99999999999999982312e-36",
            "4, -1e15, 3.00000000000000018766e-60",
            "6, -30, 4.54957352222168809580e-8",
            "1000, -30, 7.68734372202174102062e-142",
            "10000, -30, 1.02216352371278530960e-189",
            "10000, -2, 2.27636303307177205457e-2",
            "10000, 0.5, 6.91456960338383330722e-1",
            "10002, -30, 1.01847358892426551447e-189",
            "10002, -8, 6.91045970080331474495e-16",
            "10002, -2, 2.27636276314529574505e-2",
            "10002, 0.5, 6.91456961438333461700e-1",
            "100000, -30, 3.68926843611111658587e-197",
            "100000, -2, 2.27514817287532318535e-2",
            "100000, 1e-9, 5.00000000398941324420e-1"
    })
    void cdf_whenTailOrLargeNu_keepsRelativePrecision(final double nu, final double t, final double expected)
            throws MaxIterationsExceededException {
        assertEquals(expected, StudentTDist.cdf(t, nu, 0.0, 1.0), expected * RELATIVE_ERROR);
    }

    /**
     * Checks that one degree of freedom gives the Cauchy distribution.
     */
    @ParameterizedTest
    @ValueSource(doubles = {-1000.0, -10.0, -2.0, -1.0, -0.1, 0.0, 0.3, 2.0, 5.0, 100.0})
    void cdf_whenNuIsOne_matchesCauchy(final double offset) throws MaxIterationsExceededException {
        final var x = MU + offset;
        final var p = CauchyDist.p(x, MU, SIG);
        final var cdf = CauchyDist.cdf(x, MU, SIG);

        assertEquals(p, StudentTDist.p(x, 1.0, MU, SIG), p * RELATIVE_ERROR);
        assertEquals(cdf, StudentTDist.cdf(x, 1.0, MU, SIG), cdf * RELATIVE_ERROR);
        assertEquals(x, StudentTDist.invcdf(cdf, 1.0, MU, SIG), Math.max(Math.abs(x), 1.0) * RELATIVE_ERROR);
    }

    /**
     * Checks the symmetry of the density and the c.d.f.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.5, 1.0, 5.0, 200.0, 1e6})
    void cdf_whenMirrored_isSymmetric(final double nu) throws MaxIterationsExceededException {
        final var dist = new StudentTDist(nu, MU, SIG);

        for (final var offset : new double[]{1e-3, 0.5, 1.9, 4.0, 50.0}) {
            assertEquals(dist.p(MU + offset), dist.p(MU - offset), dist.p(MU + offset) * RELATIVE_ERROR);
            assertEquals(1.0, dist.cdf(MU + offset) + dist.cdf(MU - offset), RELATIVE_ERROR);
        }
        assertEquals(0.5, dist.cdf(MU), 0.0);
    }

    /**
     * Checks that values very close to the center keep their precision.
     */
    @ParameterizedTest
    @CsvSource({
            "1, 3.18309886183790671538e-1",
            "4, 0.375",
            "100000, 3.98941324420e-1"
    })
    void cdf_whenTinyT_keepsPrecision(final double nu, final double density) throws MaxIterationsExceededException {
        final var expected = density * 1e-9;

        assertEquals(expected, StudentTDist.cdf(1e-9, nu, 0.0, 1.0) - 0.5, 2e-16);
        assertEquals(expected, 0.5 - StudentTDist.cdf(-1e-9, nu, 0.0, 1.0), 2e-16);
    }

    /**
     * Checks the c.d.f. at infinity.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.5, 5.0, 1e6})
    void cdf_whenInfinite_returnsLimits(final double nu) throws MaxIterationsExceededException {
        assertEquals(0.0, StudentTDist.cdf(Double.NEGATIVE_INFINITY, nu, MU, SIG), 0.0);
        assertEquals(1.0, StudentTDist.cdf(Double.POSITIVE_INFINITY, nu, MU, SIG), 0.0);
    }

    /**
     * Checks that extremely large deviations have no tail probability for large degrees of freedom.
     */
    @ParameterizedTest
    @ValueSource(doubles = {1e5, 1e300})
    void cdf_whenHugeTAndLargeNu_returnsLimits(final double nu) throws MaxIterationsExceededException {
        assertEquals(0.0, StudentTDist.cdf(-1e300, nu, 0.0, 1.0), 0.0);
        assertEquals(1.0, StudentTDist.cdf(1e300, nu, 0.0, 1.0), 0.0);
    }

    /**
     * Checks that NaN propagates through the c.d.f.
     */
    @Test
    void cdf_whenNaN_returnsNaN() throws MaxIterationsExceededException {
        assertTrue(Double.isNaN(StudentTDist.cdf(Double.NaN, NU, MU, SIG)));
    }

    /**
     * Checks that the static c.d.f. validates the parameters.
     */
    @Test
    void cdf_whenInvalidParameters_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> StudentTDist.cdf(POINT, 0.0, MU, SIG));
        assertThrows(IllegalArgumentException.class, () -> StudentTDist.cdf(POINT, NU, Double.NaN, SIG));
        assertThrows(IllegalArgumentException.class, () -> StudentTDist.cdf(POINT, NU, MU, 0.0));
    }

    /**
     * Checks that the instance c.d.f. delegates to the static one.
     */
    @Test
    void cdf_whenInstance_matchesStatic() throws MaxIterationsExceededException {
        assertEquals(StudentTDist.cdf(POINT, NU, MU, SIG), new StudentTDist(NU, MU, SIG).cdf(POINT), 0.0);
    }

    /**
     * Checks the density against high precision reference values.
     */
    @ParameterizedTest
    @CsvSource({
            "2, 0, 3.53553390593273762200e-1",
            "4, 0, 0.375",
            "198, 1.5, 1.29444002839324751042e-01",
            "200, 1.5, 1.29444758809764415286e-01",
            "1000, -30, 1.21513411901354768832e-140",
            "100000, 2, 5.39919113273759909699e-02"
    })
    void p_whenKnownValue_returnsExpected(final double nu, final double t, final double expected) {
        assertEquals(expected, StudentTDist.p(t, nu, 0.0, 1.0), expected * RELATIVE_ERROR);
    }

    /**
     * Checks that large degrees of freedom converge to the normal distribution.
     */
    @ParameterizedTest
    @ValueSource(doubles = {-5.0, -2.0, -0.3, 0.0, 0.7, 3.0})
    void p_whenLargeNu_convergesToNormal(final double t) throws MaxIterationsExceededException {
        final var x = MU + SIG * t;
        final var p = NormalDist.p(x, MU, SIG);
        final var cdf = NormalDist.cdf(x, MU, SIG);

        assertEquals(p, StudentTDist.p(x, NORMAL_NU, MU, SIG), p * RELATIVE_ERROR);
        assertEquals(cdf, StudentTDist.cdf(x, NORMAL_NU, MU, SIG), cdf * RELATIVE_ERROR);
        assertEquals(x, StudentTDist.invcdf(cdf, NORMAL_NU, MU, SIG), Math.max(Math.abs(x), 1.0) * RELATIVE_ERROR);
    }

    /**
     * Checks that the density is zero at infinity.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY})
    void p_whenInfinite_returnsZero(final double x) {
        assertEquals(0.0, StudentTDist.p(x, NU, MU, SIG), 0.0);
    }

    /**
     * Checks that NaN propagates through the density.
     */
    @Test
    void p_whenNaN_returnsNaN() {
        assertTrue(Double.isNaN(StudentTDist.p(Double.NaN, NU, MU, SIG)));
    }

    /**
     * Checks that the static density validates the parameters.
     */
    @Test
    void p_whenInvalidParameters_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> StudentTDist.p(POINT, 0.0, MU, SIG));
        assertThrows(IllegalArgumentException.class, () -> StudentTDist.p(POINT, NU, Double.NaN, SIG));
        assertThrows(IllegalArgumentException.class, () -> StudentTDist.p(POINT, NU, MU, 0.0));
    }

    /**
     * Checks the instance density against the static one and the central difference of the c.d.f.
     */
    @Test
    void p_whenInstance_matchesStaticAndCdfDerivative() throws MaxIterationsExceededException {
        final var dist = new StudentTDist(NU, MU, SIG);
        final var derivative = (dist.cdf(POINT + DERIVATIVE_STEP) - dist.cdf(POINT - DERIVATIVE_STEP))
                / (2.0 * DERIVATIVE_STEP);

        assertEquals(StudentTDist.p(POINT, NU, MU, SIG), dist.p(POINT), 0.0);
        assertEquals(derivative, dist.p(POINT), DERIVATIVE_ERROR);
    }

    /**
     * Checks that the median is the location.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.01, 5.0, 1e6})
    void invcdf_whenHalf_returnsMu(final double nu) throws MaxIterationsExceededException {
        assertEquals(MU, StudentTDist.invcdf(0.5, nu, MU, SIG), 0.0);
    }

    /**
     * Checks that the inverse c.d.f. recovers the probability, tails and center included.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.5, 1.0, 2.0, 5.0, 30.0, 200.0, 8000.0, 10000.0, 10002.0, 1e6, 1e15})
    void invcdf_whenAppliedToProbability_isInverseOfCdf(final double nu) throws MaxIterationsExceededException {
        final var probabilities = new double[]{1e-300, 1e-100, 1e-10, 0.001, 0.2, 0.25, 0.4, 0.4999999, 0.5000001,
            0.7, 0.999, 0.9999999999};

        for (final var p : probabilities) {
            final var x = StudentTDist.invcdf(p, nu, 0.0, 1.0);
            if (Double.isFinite(x)) {
                assertEquals(p, StudentTDist.cdf(x, nu, 0.0, 1.0), p * RELATIVE_ERROR, "p = " + p);
            }
        }
    }

    /**
     * Checks that the inverse c.d.f. recovers the evaluation point.
     */
    @ParameterizedTest
    @ValueSource(doubles = {-1000.0, -4.5, 0.0, 1.5, 1.500001, 3.5, 20.0})
    void invcdf_whenAppliedToCdf_returnsOriginalValue(final double x) throws MaxIterationsExceededException {
        final var dist = new StudentTDist(NU, MU, SIG);

        assertEquals(x, dist.invcdf(dist.cdf(x)), Math.max(Math.abs(x), 1.0) * RELATIVE_ERROR);
    }

    /**
     * Checks quantiles far beyond the reach of the incomplete beta function.
     */
    @Test
    void invcdf_whenFarTail_returnsExpected() throws MaxIterationsExceededException {
        final var expected = -3.18309886183790671538e199;

        assertEquals(expected, StudentTDist.invcdf(1e-200, 1.0, 0.0, 1.0), -expected * RELATIVE_ERROR);
    }

    /**
     * Checks that quantiles beyond the range of a double are infinite.
     */
    @Test
    void invcdf_whenBeyondDoubleRange_returnsInfinity() throws MaxIterationsExceededException {
        assertEquals(Double.NEGATIVE_INFINITY, StudentTDist.invcdf(1e-10, 0.01, 0.0, 1.0), 0.0);
        assertEquals(Double.POSITIVE_INFINITY, StudentTDist.invcdf(0.9999999999, 0.01, 0.0, 1.0), 0.0);
    }

    /**
     * Checks the domain of the inverse c.d.f.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, 1.0, -0.1, 1.1, Double.NaN})
    void invcdf_whenProbabilityOutOfDomain_throwsIllegalArgumentException(final double p) {
        final var dist = new StudentTDist(NU, MU, SIG);

        assertThrows(IllegalArgumentException.class, () -> StudentTDist.invcdf(p, NU, MU, SIG));
        assertThrows(IllegalArgumentException.class, () -> dist.invcdf(p));
    }

    /**
     * Checks that the static inverse c.d.f. validates the parameters.
     */
    @Test
    void invcdf_whenInvalidParameters_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> StudentTDist.invcdf(PROBABILITY, 0.0, MU, SIG));
        assertThrows(IllegalArgumentException.class, () -> StudentTDist.invcdf(PROBABILITY, NU, Double.NaN, SIG));
        assertThrows(IllegalArgumentException.class, () -> StudentTDist.invcdf(PROBABILITY, NU, MU, 0.0));
    }

    /**
     * Checks that the instance inverse c.d.f. delegates to the static one.
     */
    @Test
    void invcdf_whenInstance_matchesStatic() throws MaxIterationsExceededException {
        assertEquals(StudentTDist.invcdf(PROBABILITY, NU, MU, SIG),
                new StudentTDist(NU, MU, SIG).invcdf(PROBABILITY), 0.0);
    }

    /**
     * Checks the mean.
     */
    @Test
    void getMean_whenNuGreaterThanOne_returnsMu() {
        assertEquals(MU, new StudentTDist(1.5, MU, SIG).getMean(), 0.0);
    }

    /**
     * Checks that the mean is undefined.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.5, 1.0})
    void getMean_whenNuAtMostOne_returnsNaN(final double nu) {
        assertTrue(Double.isNaN(new StudentTDist(nu, MU, SIG).getMean()));
    }

    /**
     * Checks the variance.
     */
    @Test
    void getVariance_whenNuGreaterThanTwo_returnsExpected() {
        assertEquals(SIG * SIG * NU / (NU - 2.0), new StudentTDist(NU, MU, SIG).getVariance(), RELATIVE_ERROR);
    }

    /**
     * Checks that the variance diverges.
     */
    @ParameterizedTest
    @ValueSource(doubles = {1.5, 2.0})
    void getVariance_whenNuBetweenOneAndTwo_returnsInfinity(final double nu) {
        assertEquals(Double.POSITIVE_INFINITY, new StudentTDist(nu, MU, SIG).getVariance(), 0.0);
    }

    /**
     * Checks that the variance is undefined.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.5, 1.0})
    void getVariance_whenNuAtMostOne_returnsNaN(final double nu) {
        assertTrue(Double.isNaN(new StudentTDist(nu, MU, SIG).getVariance()));
    }

    /**
     * Checks that the copy constructor copies the state into an independent instance.
     */
    @Test
    void constructor_whenCopying_createsIndependentEqualInstance() {
        final var dist = new StudentTDist(NU, MU, SIG);
        final var result = new StudentTDist(dist);
        assertEquals(NU, result.getNu(), 0.0);
        assertEquals(MU, result.getMu(), 0.0);
        assertEquals(SIG, result.getSig(), 0.0);

        result.setNu(OTHER_NU);
        result.setMu(OTHER_MU);
        result.setSig(OTHER_SIG);
        assertEquals(NU, dist.getNu(), 0.0);
        assertEquals(MU, dist.getMu(), 0.0);
        assertEquals(SIG, dist.getSig(), 0.0);
    }

    /**
     * Checks that the copy constructor rejects null.
     */
    @Test
    void constructor_whenOtherIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new StudentTDist(null));
    }

    /**
     * Checks that copy returns an independent instance with the same state.
     */
    @Test
    void copy_whenCalled_returnsIndependentEqualInstance() {
        final var dist = new StudentTDist(NU, MU, SIG);
        final var result = dist.copy();

        assertNotSame(dist, result);
        assertEquals(NU, result.getNu(), 0.0);
        assertEquals(MU, result.getMu(), 0.0);
        assertEquals(SIG, result.getSig(), 0.0);
        result.setNu(OTHER_NU);
        result.setMu(OTHER_MU);
        result.setSig(OTHER_SIG);
        assertEquals(NU, dist.getNu(), 0.0);
        assertEquals(MU, dist.getMu(), 0.0);
        assertEquals(SIG, dist.getSig(), 0.0);
    }

    /**
     * Checks that copyFrom replaces the state.
     */
    @Test
    void copyFrom_whenOtherInstance_copiesState() {
        final var dist = new StudentTDist(NU, MU, SIG);
        final var result = new StudentTDist(OTHER_NU, OTHER_MU, OTHER_SIG);
        result.copyFrom(dist);

        assertEquals(NU, result.getNu(), 0.0);
        assertEquals(MU, result.getMu(), 0.0);
        assertEquals(SIG, result.getSig(), 0.0);
    }

    /**
     * Checks that copyFrom rejects null.
     */
    @Test
    void copyFrom_whenNull_throwsNullPointerException() {
        final var dist = new StudentTDist(NU, MU, SIG);

        assertThrows(NullPointerException.class, () -> dist.copyFrom(null));
        assertEquals(NU, dist.getNu(), 0.0);
        assertEquals(MU, dist.getMu(), 0.0);
        assertEquals(SIG, dist.getSig(), 0.0);
    }

    /**
     * Checks that copying an instance into itself has no effect.
     */
    @Test
    void copyFrom_whenSelf_keepsState() {
        final var dist = new StudentTDist(NU, MU, SIG);
        dist.copyFrom(dist);

        assertEquals(NU, dist.getNu(), 0.0);
        assertEquals(MU, dist.getMu(), 0.0);
        assertEquals(SIG, dist.getSig(), 0.0);
    }

    /**
     * Checks that copyTo stores the state in the result.
     */
    @Test
    void copyTo_whenOtherInstance_copiesState() {
        final var dist = new StudentTDist(NU, MU, SIG);
        final var result = new StudentTDist(OTHER_NU, OTHER_MU, OTHER_SIG);
        dist.copyTo(result);

        assertEquals(NU, result.getNu(), 0.0);
        assertEquals(MU, result.getMu(), 0.0);
        assertEquals(SIG, result.getSig(), 0.0);
    }

    /**
     * Checks that copyTo rejects null.
     */
    @Test
    void copyTo_whenNull_throwsNullPointerException() {
        final var dist = new StudentTDist(NU, MU, SIG);

        assertThrows(NullPointerException.class, () -> dist.copyTo(null));
    }

    /**
     * Checks that instances survive Java serialization.
     */
    @Test
    void serialization_whenRoundTrip_preservesState() throws IOException, ClassNotFoundException {
        final var dist = new StudentTDist(NU, MU, SIG);
        final var result = SerializationHelper.<StudentTDist>deserialize(SerializationHelper.serialize(dist));

        assertNotSame(dist, result);
        assertEquals(NU, result.getNu(), 0.0);
        assertEquals(MU, result.getMu(), 0.0);
        assertEquals(SIG, result.getSig(), 0.0);
    }
}
