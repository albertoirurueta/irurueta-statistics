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
 * Unit tests for {@link PoissonDist}. Reference values were computed with exact or 60-digit decimal arithmetic.
 */
class PoissonDistTest {

    /**
     * Relative tolerance of the comparisons.
     */
    private static final double TOLERANCE = 1e-10;

    /**
     * Absolute tolerance of the comparisons between probabilities and differences of the c.d.f.
     */
    private static final double DIFFERENCE_TOLERANCE = 1e-12;

    /**
     * Largest value of the c.d.f. considered not saturated.
     */
    private static final double SATURATION_LIMIT = 1.0 - 1e-12;

    /**
     * Mean of the distribution used in most tests.
     */
    private static final double LAMBDA = 2.5;

    /**
     * Mean of a second distribution.
     */
    private static final double OTHER_LAMBDA = 100.0;

    /**
     * Value where the distribution is evaluated.
     */
    private static final int POINT = 3;

    /**
     * Probability where the inverse c.d.f. is evaluated.
     */
    private static final double PROBABILITY = 0.3;

    /**
     * Checks that the constructor sets the mean.
     */
    @Test
    void constructor_whenParameterIsValid_setsIt() {
        assertEquals(LAMBDA, new PoissonDist(LAMBDA).getLambda(), 0.0);
    }

    /**
     * Checks that the constructor rejects an invalid mean.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenLambdaIsInvalid_throwsIllegalArgumentException(final double v) {
        assertThrows(IllegalArgumentException.class, () -> new PoissonDist(v));
    }

    /**
     * Checks that the mean can be changed.
     */
    @Test
    void setLambda_whenValueIsValid_setsIt() {
        final var dist = new PoissonDist(LAMBDA);

        dist.setLambda(OTHER_LAMBDA);

        assertEquals(OTHER_LAMBDA, dist.getLambda(), 0.0);
    }

    /**
     * Checks that the setter rejects an invalid mean and leaves the instance unmodified.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void setLambda_whenValueIsInvalid_throwsIllegalArgumentException(final double v) {
        final var dist = new PoissonDist(LAMBDA);

        assertThrows(IllegalArgumentException.class, () -> dist.setLambda(v));

        assertEquals(LAMBDA, dist.getLambda(), 0.0);
    }

    /**
     * Checks that the static methods reject an invalid mean.
     */
    @Test
    void p_whenLambdaIsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> PoissonDist.p(POINT, 0.0));
    }

    /**
     * Checks that the static method rejects an invalid mean.
     */
    @Test
    void cdf_whenLambdaIsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> PoissonDist.cdf(POINT, 0.0));
    }

    /**
     * Checks that the static method rejects an invalid mean.
     */
    @Test
    void invcdf_whenLambdaIsInvalid_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> PoissonDist.invcdf(PROBABILITY, 0.0));
    }

    /**
     * Checks the probability mass function against the reference table.
     */
    @ParameterizedTest
    @CsvSource({
            "0, 2.5, 8.20849986238987952e-2",
            "3, 2.5, 2.13763017249736446e-1",
            "10, 2.5, 2.15725184495851674e-4",
            "100, 100, 3.98609968091471352e-2",
            "150, 100, 6.51116046878634264e-7",
            "1000, 1000, 1.26146113487214997e-2"
    })
    void p_whenValueIsInReferenceTable_returnsReferenceValue(
            final int k, final double lambda, final double expected) {
        assertRelative(expected, PoissonDist.p(k, lambda));
    }

    /**
     * Checks the c.d.f. against the reference table.
     */
    @ParameterizedTest
    @CsvSource({
            "0, 2.5, 8.20849986238987952e-2",
            "3, 2.5, 7.57576133133065964e-1",
            "10, 2.5, 9.99938373089875016e-1",
            "100, 100, 5.26562198529998470e-1",
            "150, 100, 9.99998766905580840e-1",
            "1000, 1000, 5.08409367168505991e-1"
    })
    void cdf_whenValueIsInReferenceTable_returnsReferenceValue(
            final int k, final double lambda, final double expected) throws MaxIterationsExceededException {
        assertRelative(expected, PoissonDist.cdf(k, lambda));
    }

    /**
     * Checks that negative values have no probability.
     */
    @ParameterizedTest
    @ValueSource(ints = {-1, Integer.MIN_VALUE})
    void p_whenValueIsNegative_returnsZero(final int k) {
        assertEquals(0.0, PoissonDist.p(k, LAMBDA), 0.0);
    }

    /**
     * Checks that the c.d.f. vanishes for negative values.
     */
    @ParameterizedTest
    @ValueSource(ints = {-1, Integer.MIN_VALUE})
    void cdf_whenValueIsNegative_returnsZero(final int k) throws MaxIterationsExceededException {
        assertEquals(0.0, PoissonDist.cdf(k, LAMBDA), 0.0);
    }

    /**
     * Checks the probability of the largest integer, which must not overflow.
     */
    @Test
    void p_whenValueIsMaxInteger_returnsZero() {
        assertEquals(0.0, PoissonDist.p(Integer.MAX_VALUE, LAMBDA), 0.0);
    }

    /**
     * Checks the c.d.f. of the largest integer, which must not overflow.
     */
    @Test
    void cdf_whenValueIsMaxInteger_returnsOne() throws MaxIterationsExceededException {
        assertEquals(1.0, PoissonDist.cdf(Integer.MAX_VALUE, LAMBDA), 0.0);
    }

    /**
     * Checks that the probability is the increment of the c.d.f.
     */
    @ParameterizedTest
    @ValueSource(doubles = {LAMBDA, 98.0, OTHER_LAMBDA, 1000.0})
    void p_whenValueIsInsideSupport_matchesDifferenceOfCdf(final double lambda)
            throws MaxIterationsExceededException {
        final var dist = new PoissonDist(lambda);
        final var limit = (int) (2.0 * lambda) + 20;

        for (var k = 0; k <= limit; k++) {
            assertEquals(dist.cdf(k) - dist.cdf(k - 1), dist.p(k), DIFFERENCE_TOLERANCE);
        }
    }

    /**
     * Checks that probabilities outside the open unit interval are rejected.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, 1.0, -0.5, 2.0, Double.NaN})
    void invcdf_whenProbabilityIsOutOfDomain_throwsIllegalArgumentException(final double probability) {
        final var dist = new PoissonDist(LAMBDA);

        assertThrows(IllegalArgumentException.class, () -> dist.invcdf(probability));
    }

    /**
     * Checks that the inverse c.d.f. recovers every value whose c.d.f. is not saturated.
     */
    @ParameterizedTest
    @ValueSource(doubles = {1e-3, LAMBDA, 98.0, OTHER_LAMBDA, 1000.0})
    void invcdf_whenAppliedToCdf_returnsOriginalValue(final double lambda) throws MaxIterationsExceededException {
        final var dist = new PoissonDist(lambda);
        var checked = 0;

        for (var k = 0; k <= (int) (2.0 * lambda) + 20; k++) {
            final var cdf = dist.cdf(k);
            if (cdf > 0.0 && cdf < SATURATION_LIMIT) {
                assertEquals(k, dist.invcdf(cdf));
                checked++;
            }
        }

        assertTrue(checked > 0);
    }

    /**
     * Checks that a probability slightly above the c.d.f. gives the next value.
     */
    @Test
    void invcdf_whenProbabilityIsAboveCdf_returnsNextValue() throws MaxIterationsExceededException {
        final var dist = new PoissonDist(LAMBDA);

        assertEquals(POINT + 1, dist.invcdf(Math.nextUp(dist.cdf(POINT))));
    }

    /**
     * Checks that a tiny probability gives the lower end of the support.
     */
    @Test
    void invcdf_whenProbabilityIsTiny_returnsZero() throws MaxIterationsExceededException {
        assertEquals(0, PoissonDist.invcdf(Double.MIN_VALUE, LAMBDA));
    }

    /**
     * Checks that the largest probability below one gives a finite value in the upper tail.
     */
    @ParameterizedTest
    @ValueSource(doubles = {LAMBDA, OTHER_LAMBDA, 1000.0})
    void invcdf_whenProbabilityIsAlmostOne_returnsUpperTailValue(final double lambda)
            throws MaxIterationsExceededException {
        final var probability = Math.nextDown(1.0);

        final var k = PoissonDist.invcdf(probability, lambda);

        assertTrue(k > lambda);
        assertTrue(k < 2.0 * lambda + 30.0);
        assertTrue(PoissonDist.cdf(k, lambda) >= probability);
        assertTrue(PoissonDist.cdf(k - 1, lambda) < probability);
    }

    /**
     * Checks that the result is limited to the largest integer when the mean exceeds it.
     */
    @Test
    void invcdf_whenLambdaExceedsIntegerRange_returnsMaxInteger() throws MaxIterationsExceededException {
        assertEquals(Integer.MAX_VALUE, PoissonDist.invcdf(PROBABILITY, 1e12));
    }

    /**
     * Checks that the instance method delegates to the static one.
     */
    @Test
    void p_whenCalledOnInstance_matchesStaticMethod() {
        assertEquals(PoissonDist.p(POINT, LAMBDA), new PoissonDist(LAMBDA).p(POINT), 0.0);
    }

    /**
     * Checks that the instance method delegates to the static one.
     */
    @Test
    void cdf_whenCalledOnInstance_matchesStaticMethod() throws MaxIterationsExceededException {
        assertEquals(PoissonDist.cdf(POINT, LAMBDA), new PoissonDist(LAMBDA).cdf(POINT), 0.0);
    }

    /**
     * Checks that the instance method delegates to the static one.
     */
    @Test
    void invcdf_whenCalledOnInstance_matchesStaticMethod() throws MaxIterationsExceededException {
        assertEquals(PoissonDist.invcdf(PROBABILITY, LAMBDA), new PoissonDist(LAMBDA).invcdf(PROBABILITY));
    }

    /**
     * Checks the mean.
     */
    @Test
    void getMean_whenCalled_returnsLambda() {
        assertEquals(LAMBDA, new PoissonDist(LAMBDA).getMean(), 0.0);
    }

    /**
     * Checks the variance.
     */
    @Test
    void getVariance_whenCalled_returnsLambda() {
        assertEquals(LAMBDA, new PoissonDist(LAMBDA).getVariance(), 0.0);
    }

    /**
     * Checks the serialization round trip.
     */
    @Test
    void constructor_whenInstanceIsSerialized_preservesState() throws IOException, ClassNotFoundException {
        final var dist = new PoissonDist(LAMBDA);

        final var result = SerializationHelper.<PoissonDist>deserialize(SerializationHelper.serialize(dist));

        assertNotSame(dist, result);
        assertState(LAMBDA, result);
    }

    /**
     * Checks the copy constructor.
     */
    @Test
    void constructor_whenCopyingInstance_createsIndependentCopy() {
        final var dist = new PoissonDist(LAMBDA);

        final var result = new PoissonDist(dist);
        dist.setLambda(OTHER_LAMBDA);

        assertState(LAMBDA, result);
    }

    /**
     * Checks that the copy constructor rejects null.
     */
    @Test
    void constructor_whenSourceIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new PoissonDist(null));
    }

    /**
     * Checks that copy returns an independent equal instance.
     */
    @Test
    void copy_whenCalled_returnsIndependentCopy() {
        final var dist = new PoissonDist(LAMBDA);

        final var result = dist.copy();

        assertNotSame(dist, result);
        assertState(LAMBDA, result);
        result.setLambda(OTHER_LAMBDA);
        assertState(LAMBDA, dist);
    }

    /**
     * Checks that copyFrom copies the parameter.
     */
    @Test
    void copyFrom_whenInstanceIsProvided_copiesState() {
        final var source = new PoissonDist(LAMBDA);
        final var destination = new PoissonDist(OTHER_LAMBDA);

        destination.copyFrom(source);

        assertState(LAMBDA, destination);
        assertState(LAMBDA, source);
    }

    /**
     * Checks that copyFrom rejects null.
     */
    @Test
    void copyFrom_whenArgumentIsNull_throwsNullPointerException() {
        final var dist = new PoissonDist(LAMBDA);

        assertThrows(NullPointerException.class, () -> dist.copyFrom(null));
        assertState(LAMBDA, dist);
    }

    /**
     * Checks that copyFrom on itself has no effect.
     */
    @Test
    void copyFrom_whenArgumentIsSameInstance_keepsState() {
        final var dist = new PoissonDist(LAMBDA);

        dist.copyFrom(dist);

        assertState(LAMBDA, dist);
    }

    /**
     * Checks that copyTo copies the parameter.
     */
    @Test
    void copyTo_whenInstanceIsProvided_copiesState() {
        final var source = new PoissonDist(LAMBDA);
        final var destination = new PoissonDist(OTHER_LAMBDA);

        source.copyTo(destination);

        assertState(LAMBDA, destination);
        assertState(LAMBDA, source);
    }

    /**
     * Checks that copyTo rejects null.
     */
    @Test
    void copyTo_whenArgumentIsNull_throwsNullPointerException() {
        final var dist = new PoissonDist(LAMBDA);

        assertThrows(NullPointerException.class, () -> dist.copyTo(null));
        assertState(LAMBDA, dist);
    }

    /**
     * Checks that copyTo on itself has no effect.
     */
    @Test
    void copyTo_whenArgumentIsSameInstance_keepsState() {
        final var dist = new PoissonDist(LAMBDA);

        dist.copyTo(dist);

        assertState(LAMBDA, dist);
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
     * Asserts the parameter of a distribution.
     *
     * @param lambda expected mean.
     * @param dist   distribution to be checked.
     */
    private static void assertState(final double lambda, final PoissonDist dist) {
        assertEquals(lambda, dist.getLambda(), 0.0);
    }
}
