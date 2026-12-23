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
 * Unit tests for {@link BinomialDist}. Reference values were computed with exact rational arithmetic.
 */
class BinomialDistTest {

    /**
     * Relative tolerance of the comparisons.
     */
    private static final double TOLERANCE = 1e-10;

    /**
     * Number of trials used in most tests.
     */
    private static final int N = 10;

    /**
     * Success probability used in most tests.
     */
    private static final double Q = 0.3;

    /**
     * Number of trials of a second distribution.
     */
    private static final int OTHER_N = 100;

    /**
     * Success probability of a second distribution.
     */
    private static final double OTHER_Q = 0.5;

    /**
     * Number of successes where the distribution is evaluated.
     */
    private static final int K = 3;

    /**
     * Probability where the inverse c.d.f. is evaluated.
     */
    private static final double PROBABILITY = 0.5;

    /**
     * Checks that the constructor stores both parameters.
     */
    @Test
    void constructor_whenParametersAreValid_setsThem() {
        assertState(N, Q, new BinomialDist(N, Q));
    }

    /**
     * Checks that the constructor rejects a number of trials that is not positive.
     */
    @ParameterizedTest
    @ValueSource(ints = {0, -1, Integer.MIN_VALUE})
    void constructor_whenNIsInvalid_throwsIllegalArgumentException(final int n) {
        assertThrows(IllegalArgumentException.class, () -> new BinomialDist(n, Q));
    }

    /**
     * Checks that the constructor rejects an invalid success probability.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, 1.0, -0.1, 1.1, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void constructor_whenSuccessProbabilityIsInvalid_throwsIllegalArgumentException(final double q) {
        assertThrows(IllegalArgumentException.class, () -> new BinomialDist(N, q));
    }

    /**
     * Checks that the number of trials can be changed.
     */
    @Test
    void setN_whenValueIsValid_setsIt() {
        final var dist = new BinomialDist(N, Q);

        dist.setN(OTHER_N);

        assertState(OTHER_N, Q, dist);
    }

    /**
     * Checks that an invalid number of trials is rejected and the instance is not modified.
     */
    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void setN_whenValueIsInvalid_throwsIllegalArgumentException(final int n) {
        final var dist = new BinomialDist(N, Q);

        assertThrows(IllegalArgumentException.class, () -> dist.setN(n));

        assertState(N, Q, dist);
    }

    /**
     * Checks that the success probability can be changed.
     */
    @Test
    void setSuccessProbability_whenValueIsValid_setsIt() {
        final var dist = new BinomialDist(N, Q);

        dist.setSuccessProbability(OTHER_Q);

        assertState(N, OTHER_Q, dist);
    }

    /**
     * Checks that an invalid success probability is rejected and the instance is not modified.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, 1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void setSuccessProbability_whenValueIsInvalid_throwsIllegalArgumentException(final double q) {
        final var dist = new BinomialDist(N, Q);

        assertThrows(IllegalArgumentException.class, () -> dist.setSuccessProbability(q));

        assertState(N, Q, dist);
    }

    /**
     * Checks the probability mass function against values computed with exact arithmetic.
     */
    @ParameterizedTest
    @CsvSource({
        "0, 10, 0.3, 2.82475249000000000e-2",
        "3, 10, 0.3, 2.66827932000000000e-1",
        "50, 100, 0.5, 7.95892373871787615e-2",
        "520, 1000, 0.5, 1.13409823711877275e-2"
    })
    void p_whenPointIsInsideSupport_returnsReferenceValue(
            final int k, final int n, final double q, final double expected) {
        assertRelative(expected, BinomialDist.p(k, n, q));
    }

    /**
     * Checks the c.d.f. against values computed with exact arithmetic.
     */
    @ParameterizedTest
    @CsvSource({
        "0, 10, 0.3, 2.82475249000000000e-2",
        "3, 10, 0.3, 6.49610718400000000e-1",
        "50, 100, 0.5, 5.39794618693589381e-1",
        "520, 1000, 0.5, 9.02616835769117256e-1"
    })
    void cdf_whenPointIsInsideSupport_returnsReferenceValue(
            final int k, final int n, final double q, final double expected) throws MaxIterationsExceededException {
        assertRelative(expected, BinomialDist.cdf(k, n, q));
    }

    /**
     * Checks that there is no mass outside the support.
     */
    @ParameterizedTest
    @ValueSource(ints = {Integer.MIN_VALUE, -1, N + 1, Integer.MAX_VALUE})
    void p_whenPointIsOutsideSupport_returnsZero(final int k) {
        assertEquals(0.0, BinomialDist.p(k, N, Q), 0.0);
    }

    /**
     * Checks that the c.d.f. is zero below the support.
     */
    @ParameterizedTest
    @ValueSource(ints = {Integer.MIN_VALUE, -1})
    void cdf_whenPointIsBelowSupport_returnsZero(final int k) throws MaxIterationsExceededException {
        assertEquals(0.0, BinomialDist.cdf(k, N, Q), 0.0);
    }

    /**
     * Checks that the c.d.f. is one from the upper end of the support.
     */
    @ParameterizedTest
    @ValueSource(ints = {N, N + 1, Integer.MAX_VALUE})
    void cdf_whenPointIsNotBelowUpperEnd_returnsOne(final int k) throws MaxIterationsExceededException {
        assertEquals(1.0, BinomialDist.cdf(k, N, Q), 0.0);
    }

    /**
     * Checks that the masses of the whole support add up to one.
     */
    @ParameterizedTest
    @CsvSource({"1, 0.5", "10, 0.3", "100, 0.5", "1000, 0.5", "500, 0.01", "500, 0.99"})
    void p_whenAddedOverSupport_returnsOne(final int n, final double q) {
        var sum = 0.0;
        for (var k = 0; k <= n; k++) {
            sum += BinomialDist.p(k, n, q);
        }

        assertRelative(1.0, sum);
    }

    /**
     * Checks that each mass is the increment of the c.d.f.
     */
    @ParameterizedTest
    @CsvSource({"1, 0.5", "10, 0.3", "100, 0.5", "50, 0.9"})
    void p_whenPointIsInsideSupport_matchesIncrementOfCdf(final int n, final double q)
            throws MaxIterationsExceededException {
        for (var k = 0; k <= n; k++) {
            assertEquals(BinomialDist.p(k, n, q), BinomialDist.cdf(k, n, q) - BinomialDist.cdf(k - 1, n, q),
                    TOLERANCE);
        }
    }

    /**
     * Checks that the inverse c.d.f. recovers every number of successes whose c.d.f. is strictly between 0 and 1 and
     * differs from the previous one.
     */
    @ParameterizedTest
    @CsvSource({"1, 0.5", "10, 0.3", "100, 0.5", "1000, 0.5", "200, 0.01", "200, 0.99", "7000, 0.5"})
    void invcdf_whenAppliedToCdf_returnsOriginalPoint(final int n, final double q)
            throws MaxIterationsExceededException {
        var previous = 0.0;
        var checked = 0;
        for (var k = 0; k <= n; k++) {
            final var cdf = BinomialDist.cdf(k, n, q);
            if (cdf > previous && cdf < 1.0) {
                assertEquals(k, BinomialDist.invcdf(cdf, n, q));
                checked++;
            }
            previous = cdf;
        }

        assertTrue(checked > 0);
    }

    /**
     * Checks that the inverse c.d.f. returns the smallest number of successes reaching the probability.
     */
    @ParameterizedTest
    @CsvSource({
        "1e-300, 0",
        "0.028, 0",
        "0.029, 1",
        "0.5, 3",
        "0.649, 3",
        "0.65, 4",
        "0.999999999999, 10"
    })
    void invcdf_whenProbabilityIsBetweenSteps_returnsSmallestPointReachingIt(
            final double probability, final int expected) throws MaxIterationsExceededException {
        assertEquals(expected, BinomialDist.invcdf(probability, N, Q));
    }

    /**
     * Checks that the inverse c.d.f. rejects probabilities outside its domain.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, 1.0, -0.1, 1.1, Double.NaN})
    void invcdf_whenProbabilityIsOutOfDomain_throwsIllegalArgumentException(final double probability) {
        assertThrows(IllegalArgumentException.class, () -> BinomialDist.invcdf(probability, N, Q));
    }

    /**
     * Checks that the static mass function rejects an invalid number of trials.
     */
    @Test
    void p_whenNIsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> BinomialDist.p(K, 0, Q));
    }

    /**
     * Checks that the static mass function rejects an invalid success probability.
     */
    @Test
    void p_whenSuccessProbabilityIsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> BinomialDist.p(K, N, 0.0));
    }

    /**
     * Checks that the static c.d.f. rejects an invalid number of trials.
     */
    @Test
    void cdf_whenNIsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> BinomialDist.cdf(K, 0, Q));
    }

    /**
     * Checks that the static c.d.f. rejects an invalid success probability.
     */
    @Test
    void cdf_whenSuccessProbabilityIsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> BinomialDist.cdf(K, N, 1.0));
    }

    /**
     * Checks that the static inverse c.d.f. rejects an invalid number of trials.
     */
    @Test
    void invcdf_whenNIsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> BinomialDist.invcdf(PROBABILITY, 0, Q));
    }

    /**
     * Checks that the static inverse c.d.f. rejects an invalid success probability.
     */
    @Test
    void invcdf_whenSuccessProbabilityIsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> BinomialDist.invcdf(PROBABILITY, N, Double.NaN));
    }

    /**
     * Checks that the instance mass function matches the static one.
     */
    @Test
    void p_whenCalledOnInstance_matchesStaticMethod() {
        final var dist = new BinomialDist(N, Q);

        assertEquals(BinomialDist.p(K, N, Q), dist.p(K), 0.0);
    }

    /**
     * Checks that the instance c.d.f. matches the static one, through the interface.
     */
    @Test
    void cdf_whenCalledOnInstance_matchesStaticMethod() throws MaxIterationsExceededException {
        final DiscreteDistribution dist = new BinomialDist(N, Q);

        assertEquals(BinomialDist.cdf(K, N, Q), dist.cdf(K), 0.0);
    }

    /**
     * Checks that the instance inverse c.d.f. matches the static one.
     */
    @Test
    void invcdf_whenCalledOnInstance_matchesStaticMethod() throws MaxIterationsExceededException {
        final var dist = new BinomialDist(N, Q);

        assertEquals(BinomialDist.invcdf(PROBABILITY, N, Q), dist.invcdf(PROBABILITY));
    }

    /**
     * Checks the mean.
     */
    @Test
    void getMean_whenCalled_returnsReferenceValue() {
        assertRelative(3.0, new BinomialDist(N, Q).getMean());
    }

    /**
     * Checks the variance.
     */
    @Test
    void getVariance_whenCalled_returnsReferenceValue() {
        assertRelative(2.1, new BinomialDist(N, Q).getVariance());
    }

    /**
     * Checks that a serialized instance keeps its parameters.
     */
    @Test
    void constructor_whenInstanceIsSerialized_preservesState() throws IOException, ClassNotFoundException {
        final var dist = new BinomialDist(N, Q);

        final var bytes = SerializationHelper.serialize(dist);
        final var result = SerializationHelper.<BinomialDist>deserialize(bytes);

        assertNotSame(dist, result);
        assertState(N, Q, result);
    }

    /**
     * Checks that the copy constructor creates an independent instance.
     */
    @Test
    void constructor_whenCopyingInstance_createsIndependentCopy() {
        final var dist = new BinomialDist(N, Q);

        final var result = new BinomialDist(dist);
        dist.setN(OTHER_N);
        dist.setSuccessProbability(OTHER_Q);

        assertState(N, Q, result);
    }

    /**
     * Checks that the copy constructor rejects a null source.
     */
    @Test
    void constructor_whenSourceIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new BinomialDist(null));
    }

    /**
     * Checks that copy creates an independent instance.
     */
    @Test
    void copy_whenCalled_returnsIndependentCopy() {
        final var dist = new BinomialDist(N, Q);

        final var result = dist.copy();

        assertNotSame(dist, result);
        dist.setN(OTHER_N);
        assertState(N, Q, result);
    }

    /**
     * Checks that copyFrom copies the parameters.
     */
    @Test
    void copyFrom_whenInstanceIsProvided_copiesState() {
        final var dist = new BinomialDist(N, Q);

        dist.copyFrom(new BinomialDist(OTHER_N, OTHER_Q));

        assertState(OTHER_N, OTHER_Q, dist);
    }

    /**
     * Checks that copyFrom rejects a null source and keeps the state.
     */
    @Test
    void copyFrom_whenArgumentIsNull_throwsNullPointerException() {
        final var dist = new BinomialDist(N, Q);

        assertThrows(NullPointerException.class, () -> dist.copyFrom(null));

        assertState(N, Q, dist);
    }

    /**
     * Checks that copying an instance from itself keeps its state.
     */
    @Test
    void copyFrom_whenArgumentIsSameInstance_keepsState() {
        final var dist = new BinomialDist(N, Q);

        dist.copyFrom(dist);

        assertState(N, Q, dist);
    }

    /**
     * Checks that copyTo copies the parameters.
     */
    @Test
    void copyTo_whenInstanceIsProvided_copiesState() {
        final var result = new BinomialDist(OTHER_N, OTHER_Q);

        new BinomialDist(N, Q).copyTo(result);

        assertState(N, Q, result);
    }

    /**
     * Checks that copyTo rejects a null destination.
     */
    @Test
    void copyTo_whenArgumentIsNull_throwsNullPointerException() {
        final var dist = new BinomialDist(N, Q);

        assertThrows(NullPointerException.class, () -> dist.copyTo(null));
    }

    /**
     * Checks that copying an instance into itself keeps its state.
     */
    @Test
    void copyTo_whenArgumentIsSameInstance_keepsState() {
        final var dist = new BinomialDist(N, Q);

        dist.copyTo(dist);

        assertState(N, Q, dist);
    }

    /**
     * Compares two values with the relative tolerance.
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
     * @param n    expected number of trials.
     * @param q    expected success probability.
     * @param dist distribution to be checked.
     */
    private static void assertState(final int n, final double q, final BinomialDist dist) {
        assertEquals(n, dist.getN());
        assertEquals(q, dist.getSuccessProbability(), 0.0);
    }
}
