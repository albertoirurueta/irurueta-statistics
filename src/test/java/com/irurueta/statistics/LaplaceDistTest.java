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
 * Unit tests for {@link LaplaceDist}.
 */
class LaplaceDistTest {

    /**
     * Location of the distribution under test.
     */
    private static final double MU = 1.5;

    /**
     * Scale of the distribution under test.
     */
    private static final double B = 0.75;

    /**
     * Location of the distribution overwritten in tests.
     */
    private static final double OTHER_MU = -7.0;

    /**
     * Scale of the distribution overwritten in tests.
     */
    private static final double OTHER_B = 4.0;

    /**
     * Relative tolerance.
     */
    private static final double TOLERANCE = 1e-10;

    /**
     * Step of the central difference.
     */
    private static final double STEP = 1e-6;

    /**
     * Absolute tolerance of the central difference, limited by its truncation and rounding.
     */
    private static final double DIFFERENCE_TOLERANCE = 1e-8;

    /**
     * Variance of the distribution under test.
     */
    private static final double VARIANCE = 1.125;

    /**
     * Checks that the constructor stores both parameters.
     */
    @Test
    void constructor_whenValidParameters_setsValues() {
        final var dist = new LaplaceDist(MU, B);

        assertEquals(MU, dist.getMu(), 0.0);
        assertEquals(B, dist.getB(), 0.0);
    }

    /**
     * Checks that a non-finite location is rejected.
     *
     * @param mu invalid location.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY})
    void constructor_whenInvalidMu_throwsIllegalArgumentException(final double mu) {
        assertThrows(IllegalArgumentException.class, () -> new LaplaceDist(mu, B));
    }

    /**
     * Checks that an invalid scale is rejected.
     *
     * @param b invalid scale.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void constructor_whenInvalidB_throwsIllegalArgumentException(final double b) {
        assertThrows(IllegalArgumentException.class, () -> new LaplaceDist(MU, b));
    }

    /**
     * Checks that the copy constructor creates an independent equal instance.
     */
    @Test
    void constructor_whenOtherInstance_copiesState() {
        final var source = new LaplaceDist(MU, B);

        final var dist = new LaplaceDist(source);
        source.setMu(OTHER_MU);
        source.setB(OTHER_B);

        assertEquals(MU, dist.getMu(), 0.0);
        assertEquals(B, dist.getB(), 0.0);
    }

    /**
     * Checks that the copy constructor rejects null.
     */
    @Test
    void constructor_whenOtherIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new LaplaceDist(null));
    }

    /**
     * Checks that the location can be changed.
     */
    @Test
    void setMu_whenValidValue_updatesMu() {
        final var dist = new LaplaceDist(MU, B);

        dist.setMu(OTHER_MU);

        assertEquals(OTHER_MU, dist.getMu(), 0.0);
    }

    /**
     * Checks that an invalid location is rejected without modifying the instance.
     */
    @Test
    void setMu_whenInvalidValue_throwsAndKeepsState() {
        final var dist = new LaplaceDist(MU, B);

        assertThrows(IllegalArgumentException.class, () -> dist.setMu(Double.NaN));
        assertEquals(MU, dist.getMu(), 0.0);
    }

    /**
     * Checks that the scale can be changed.
     */
    @Test
    void setB_whenValidValue_updatesB() {
        final var dist = new LaplaceDist(MU, B);

        dist.setB(OTHER_B);

        assertEquals(OTHER_B, dist.getB(), 0.0);
    }

    /**
     * Checks that an invalid scale is rejected without modifying the instance.
     */
    @Test
    void setB_whenInvalidValue_throwsAndKeepsState() {
        final var dist = new LaplaceDist(MU, B);

        assertThrows(IllegalArgumentException.class, () -> dist.setB(0.0));
        assertEquals(B, dist.getB(), 0.0);
    }

    /**
     * Checks the density against high precision reference values.
     *
     * @param x evaluation point.
     * @param expected reference value.
     */
    @ParameterizedTest
    @CsvSource({
            "-2.0, 6.26904170099680547e-3",
            "0.5, 1.75731425410484513e-1",
            "1.5, 6.66666666666666667e-1",
            "2.25, 2.45252960780961548e-1",
            "6.0, 1.65250145111090562e-3",
            "40.0, 3.38941960042954563e-23"
    })
    void p_whenKnownPoint_returnsReferenceValue(final double x, final double expected) {
        assertEquals(expected, new LaplaceDist(MU, B).p(x), TOLERANCE * expected);
    }

    /**
     * Checks the c.d.f. against high precision reference values.
     *
     * @param x evaluation point.
     * @param expected reference value.
     */
    @ParameterizedTest
    @CsvSource({
            "-30.0, 2.87476113214677990e-19",
            "-2.0, 4.70178127574760410e-3",
            "0.5, 1.31798569057863385e-1",
            "1.5, 0.5",
            "2.25, 8.16060279414278839e-1",
            "6.0, 9.98760623911666821e-1"
    })
    void cdf_whenKnownPoint_returnsReferenceValue(final double x, final double expected) {
        assertEquals(expected, new LaplaceDist(MU, B).cdf(x), TOLERANCE * expected);
    }

    /**
     * Checks the inverse c.d.f. against high precision reference values.
     *
     * @param probability probability.
     * @param expected reference value.
     */
    @ParameterizedTest
    @CsvSource({
            "1e-10, -1.52495278120353836e+1",
            "0.1, 2.92921565674424761e-1",
            "0.3, 1.11688078217550696",
            "0.5, 1.5",
            "0.8, 2.18721804890561647",
            "0.999, 6.16095607381664314"
    })
    void invcdf_whenKnownProbability_returnsReferenceValue(final double probability, final double expected) {
        assertEquals(expected, new LaplaceDist(MU, B).invcdf(probability), TOLERANCE * Math.abs(expected));
    }

    /**
     * Checks that static and instance methods agree.
     *
     * @param x evaluation point.
     */
    @ParameterizedTest
    @ValueSource(doubles = {-2.0, 0.5, 1.5, 6.0})
    void p_whenStaticOrInstance_returnsSameValues(final double x) {
        final var dist = new LaplaceDist(MU, B);
        final var probability = dist.cdf(x);
        assertEquals(LaplaceDist.p(x, MU, B), dist.p(x), 0.0);
        assertEquals(LaplaceDist.cdf(x, MU, B), probability, 0.0);
        assertEquals(LaplaceDist.invcdf(probability, MU, B), dist.invcdf(probability), 0.0);
    }

    /**
     * Checks that the density vanishes at infinities.
     */
    @Test
    void p_whenInfinitePoint_returnsZero() {
        final var dist = new LaplaceDist(MU, B);

        assertEquals(0.0, dist.p(Double.NEGATIVE_INFINITY), 0.0);
        assertEquals(0.0, dist.p(Double.POSITIVE_INFINITY), 0.0);
    }

    /**
     * Checks the c.d.f. limits at infinities.
     */
    @Test
    void cdf_whenInfinitePoint_returnsZeroOrOne() {
        final var dist = new LaplaceDist(MU, B);

        assertEquals(0.0, dist.cdf(Double.NEGATIVE_INFINITY), 0.0);
        assertEquals(1.0, dist.cdf(Double.POSITIVE_INFINITY), 0.0);
    }

    /**
     * Checks that a NaN point gives a NaN density.
     */
    @Test
    void p_whenNaNPoint_returnsNaN() {
        assertTrue(Double.isNaN(new LaplaceDist(MU, B).p(Double.NaN)));
    }

    /**
     * Checks that a NaN point gives a NaN c.d.f.
     */
    @Test
    void cdf_whenNaNPoint_returnsNaN() {
        assertTrue(Double.isNaN(new LaplaceDist(MU, B).cdf(Double.NaN)));
    }

    /**
     * Checks that all static methods reject an invalid scale.
     *
     * @param b invalid scale.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void p_whenInvalidScale_throwsIllegalArgumentException(final double b) {
        assertThrows(IllegalArgumentException.class, () -> LaplaceDist.p(MU, MU, b));
        assertThrows(IllegalArgumentException.class, () -> LaplaceDist.cdf(MU, MU, b));
        assertThrows(IllegalArgumentException.class, () -> LaplaceDist.invcdf(0.5, MU, b));
    }

    /**
     * Checks that all static methods reject a non-finite location.
     */
    @Test
    void p_whenInvalidLocation_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> LaplaceDist.p(MU, Double.NaN, B));
        assertThrows(IllegalArgumentException.class, () -> LaplaceDist.cdf(MU, Double.NaN, B));
        assertThrows(IllegalArgumentException.class, () -> LaplaceDist.invcdf(0.5, Double.NaN, B));
    }

    /**
     * Checks that probabilities outside (0, 1) are rejected.
     *
     * @param probability invalid probability.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, 1.0, -0.1, 1.1, Double.NaN})
    void invcdf_whenProbabilityOutOfRange_throwsIllegalArgumentException(final double probability) {
        final var dist = new LaplaceDist(MU, B);
        assertThrows(IllegalArgumentException.class, () -> dist.invcdf(probability));
    }

    /**
     * Checks that the inverse c.d.f. recovers the evaluation point.
     *
     * @param x evaluation point.
     */
    @ParameterizedTest
    @ValueSource(doubles = {-5.0, -1.0, 0.5, 1.5, 2.0, 4.0})
    void invcdf_whenAppliedToCdf_returnsOriginalPoint(final double x) {
        final var dist = new LaplaceDist(MU, B);
        assertEquals(x, dist.invcdf(dist.cdf(x)), TOLERANCE * Math.abs(x));
    }

    /**
     * Checks the density against a central difference of the c.d.f.
     *
     * @param x evaluation point, away from the location where the density has a kink.
     */
    @ParameterizedTest
    @ValueSource(doubles = {-2.0, 0.5, 1.0, 2.0, 4.0})
    void p_whenComparedToCdfDifference_matches(final double x) {
        final var dist = new LaplaceDist(MU, B);
        final var difference = (dist.cdf(x + STEP) - dist.cdf(x - STEP)) / (2.0 * STEP);
        assertEquals(difference, dist.p(x), DIFFERENCE_TOLERANCE);
    }

    /**
     * Checks that the mean is the location.
     */
    @Test
    void getMean_whenCalled_returnsMu() {
        assertEquals(MU, new LaplaceDist(MU, B).getMean(), 0.0);
    }

    /**
     * Checks that the variance is twice the squared scale.
     */
    @Test
    void getVariance_whenCalled_returnsTwiceSquaredScale() {
        assertEquals(VARIANCE, new LaplaceDist(MU, B).getVariance(), 0.0);
    }

    /**
     * Checks a serialization round trip.
     */
    @Test
    void constructor_whenSerializedAndDeserialized_preservesState() throws IOException, ClassNotFoundException {
        final var dist = new LaplaceDist(MU, B);

        final var bytes = SerializationHelper.serialize(dist);
        final var result = SerializationHelper.<LaplaceDist>deserialize(bytes);

        assertNotSame(dist, result);
        assertEquals(MU, result.getMu(), 0.0);
        assertEquals(B, result.getB(), 0.0);
    }

    /**
     * Checks that copy creates an independent equal instance.
     */
    @Test
    void copy_whenCalled_returnsIndependentEqualInstance() {
        final var dist = new LaplaceDist(MU, B);

        final var result = dist.copy();

        assertNotSame(dist, result);
        assertEquals(MU, result.getMu(), 0.0);
        assertEquals(B, result.getB(), 0.0);
        result.setMu(OTHER_MU);
        assertEquals(MU, dist.getMu(), 0.0);
    }

    /**
     * Checks that copyFrom replaces the state.
     */
    @Test
    void copyFrom_whenOtherInstance_copiesState() {
        final var source = new LaplaceDist(MU, B);
        final var result = new LaplaceDist(OTHER_MU, OTHER_B);

        result.copyFrom(source);

        assertEquals(MU, result.getMu(), 0.0);
        assertEquals(B, result.getB(), 0.0);
    }

    /**
     * Checks that copyFrom rejects null.
     */
    @Test
    void copyFrom_whenNull_throwsNullPointerException() {
        final var dist = new LaplaceDist(MU, B);

        assertThrows(NullPointerException.class, () -> dist.copyFrom(null));
    }

    /**
     * Checks that copyFrom on itself has no effect.
     */
    @Test
    void copyFrom_whenSameInstance_keepsState() {
        final var dist = new LaplaceDist(MU, B);

        dist.copyFrom(dist);

        assertEquals(MU, dist.getMu(), 0.0);
        assertEquals(B, dist.getB(), 0.0);
    }

    /**
     * Checks that copyTo stores the state.
     */
    @Test
    void copyTo_whenOtherInstance_copiesState() {
        final var source = new LaplaceDist(MU, B);
        final var result = new LaplaceDist(OTHER_MU, OTHER_B);

        source.copyTo(result);

        assertEquals(MU, result.getMu(), 0.0);
        assertEquals(B, result.getB(), 0.0);
    }

    /**
     * Checks that copyTo rejects null.
     */
    @Test
    void copyTo_whenNull_throwsNullPointerException() {
        final var dist = new LaplaceDist(MU, B);

        assertThrows(NullPointerException.class, () -> dist.copyTo(null));
    }

    /**
     * Checks that copyTo on itself has no effect.
     */
    @Test
    void copyTo_whenSameInstance_keepsState() {
        final var dist = new LaplaceDist(MU, B);

        dist.copyTo(dist);

        assertEquals(MU, dist.getMu(), 0.0);
        assertEquals(B, dist.getB(), 0.0);
    }
}
