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
 * Unit tests for {@link KSDist}.
 */
class KSDistTest {

    /**
     * Point used to compare instance and static methods.
     */
    private static final double POINT = 0.8;

    /**
     * Probability used to compare instance and static inverse functions.
     */
    private static final double PROBABILITY = 0.3;

    /**
     * Value of z where the series change.
     */
    private static final double THRESHOLD = 1.18;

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
    private static final double DERIVATIVE_ERROR = 1e-8;

    /**
     * Checks the c.d.f., complementary c.d.f. and density against high precision reference values.
     */
    @ParameterizedTest
    @CsvSource({
            "0.3, 9.30580133456663194e-6, 9.99990694198665433e-1, 8.19393419693130279e-4",
            "0.5, 3.60547563351249056e-2, 9.63945243664875094e-1, 6.39582850940456635e-1",
            "1.0, 7.30000328322645479e-1, 2.69999671677354521e-1, 1.07194855835694176e0",
            "1.17, 8.70609957814381213e-1, 1.29390042185618787e-1, 6.05052961129348545e-1",
            "1.18, 8.76546190570234322e-1, 1.23453809429765678e-1, 5.82290452766628982e-1",
            "1.5, 9.77782037383474871e-1, 2.22179626165251287e-2, 1.33307227419880210e-1",
            "3.0, 9.99999969540040511e-1, 3.04599594894252569e-8, 3.65519513873103082e-7"
    })
    void pks_whenKnownValue_matchesReference(final double z, final double p, final double q, final double density) {
        assertEquals(p, KSDist.pks(z), p * RELATIVE_ERROR);
        assertEquals(q, KSDist.qks(z), q * RELATIVE_ERROR);
        assertEquals(density, KSDist.pdfks(z), density * RELATIVE_ERROR);
    }

    /**
     * Checks that tiny values of very small z keep their relative precision.
     */
    @ParameterizedTest
    @CsvSource({
            "0.042, 1.09745424617979678171e-302, 3.65231063766375193798e-298",
            "0.1, 6.60930524224547052274e-53, 1.62417139743297617385e-49"
    })
    void pks_whenVerySmallValue_keepsRelativePrecision(final double z, final double p, final double density) {
        assertEquals(p, KSDist.pks(z), p * RELATIVE_ERROR);
        assertEquals(density, KSDist.pdfks(z), density * RELATIVE_ERROR);
        assertEquals(1.0, KSDist.qks(z), 0.0);
    }

    /**
     * Checks that values where the exponentials underflow give zero instead of NaN.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.04, 0.01, 1e-10, 1e-200, 1e-320, Double.MIN_VALUE})
    void pks_whenUnderflow_returnsZero(final double z) {
        assertEquals(0.0, KSDist.pks(z), 0.0);
        assertEquals(1.0, KSDist.qks(z), 0.0);
        assertEquals(0.0, KSDist.pdfks(z), 0.0);
    }

    /**
     * Checks that the complementary c.d.f. of large values is not computed by subtraction.
     */
    @Test
    void qks_whenFarTail_keepsRelativePrecision() {
        final var q = 2.76779305347347512208e-87;
        final var density = 1.10711722138938997739e-85;

        assertEquals(q, KSDist.qks(10.0), q * RELATIVE_ERROR);
        assertEquals(density, KSDist.pdfks(10.0), density * RELATIVE_ERROR);
        assertEquals(1.0, KSDist.pks(10.0), 0.0);
    }

    /**
     * Checks the values outside the support.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NEGATIVE_INFINITY, -1.0, 0.0})
    void pks_whenOutsideSupport_returnsLimits(final double z) {
        assertEquals(0.0, KSDist.pks(z), 0.0);
        assertEquals(1.0, KSDist.qks(z), 0.0);
        assertEquals(0.0, KSDist.pdfks(z), 0.0);
    }

    /**
     * Checks the values at infinity and at huge z.
     */
    @ParameterizedTest
    @ValueSource(doubles = {1e200, Double.MAX_VALUE, Double.POSITIVE_INFINITY})
    void pks_whenHugeOrInfinite_returnsLimits(final double z) {
        assertEquals(1.0, KSDist.pks(z), 0.0);
        assertEquals(0.0, KSDist.qks(z), 0.0);
        assertEquals(0.0, KSDist.pdfks(z), 0.0);
    }

    /**
     * Checks that NaN propagates through all functions.
     */
    @Test
    void pks_whenNaN_returnsNaN() {
        assertTrue(Double.isNaN(KSDist.pks(Double.NaN)));
        assertTrue(Double.isNaN(KSDist.qks(Double.NaN)));
        assertTrue(Double.isNaN(KSDist.pdfks(Double.NaN)));
    }

    /**
     * Checks that both series join continuously.
     */
    @Test
    void pks_whenAroundThreshold_isContinuous() {
        final var below = Math.nextDown(THRESHOLD);

        assertEquals(KSDist.pks(THRESHOLD), KSDist.pks(below), 1e-15);
        assertEquals(KSDist.qks(THRESHOLD), KSDist.qks(below), 1e-15);
        assertEquals(KSDist.pdfks(THRESHOLD), KSDist.pdfks(below), 1e-14);
    }

    /**
     * Checks the inverse c.d.f. against high precision reference values, tails included.
     */
    @ParameterizedTest
    @CsvSource({
            "1e-300, 4.21362432719460042185e-2",
            "1e-10, 2.20135542529282968172e-1",
            "0.001, 3.74219690278278394047e-1",
            "0.1, 5.71173265106340144470e-1",
            "0.3, 7.06732652306897968231e-1",
            "0.5, 8.27573555189907716922e-1",
            "0.7, 9.73063375332372637594e-1",
            "0.9, 1.22384787021708230093",
            "0.999, 1.94947460350437529186",
            "0.9999999999, 3.44376233411657173278"
    })
    void invpks_whenKnownValue_returnsExpected(final double p, final double expected) {
        assertEquals(expected, KSDist.invpks(p), expected * RELATIVE_ERROR);
    }

    /**
     * Checks the inverse complementary c.d.f. against high precision reference values, tails included.
     */
    @ParameterizedTest
    @CsvSource({
            "1e-300, 1.85939328152864646881e1",
            "1e-20, 4.83450354433838747070",
            "1e-5, 2.47043241615007280743",
            "0.3, 9.73063375332372637594e-1",
            "0.9, 5.71173265106340144470e-1",
            "0.999999, 2.77539353998615623276e-1"
    })
    void invqks_whenKnownValue_returnsExpected(final double q, final double expected) {
        assertEquals(expected, KSDist.invqks(q), expected * RELATIVE_ERROR);
    }

    /**
     * Checks that the inverse functions converge for the most extreme probabilities.
     */
    @ParameterizedTest
    @ValueSource(doubles = {Double.MIN_VALUE, Double.MIN_NORMAL})
    void invpks_whenExtremeProbability_returnsFiniteValue(final double probability) {
        final var lowerQuantile = KSDist.invpks(probability);
        final var upperQuantile = KSDist.invqks(probability);

        assertTrue(lowerQuantile > 0.04 && lowerQuantile < 0.05);
        assertTrue(upperQuantile > 18.0 && upperQuantile < 20.0);
    }

    /**
     * Checks the domain of the inverse functions.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.0, 1.0, -0.1, 1.1, Double.NaN})
    void invpks_whenProbabilityOutOfDomain_throwsIllegalArgumentException(final double p) {
        final var dist = new KSDist();

        assertThrows(IllegalArgumentException.class, () -> KSDist.invpks(p));
        assertThrows(IllegalArgumentException.class, () -> KSDist.invqks(p));
        assertThrows(IllegalArgumentException.class, () -> dist.invcdf(p));
    }

    /**
     * Checks that the inverse c.d.f. recovers the evaluation point.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.05, 0.1, 0.3, 0.5, 0.8, 1.0, 1.17, 1.18, 1.5, 2.0})
    void invcdf_whenAppliedToCdf_returnsOriginalValue(final double z) {
        final var dist = new KSDist();

        assertEquals(z, dist.invcdf(dist.cdf(z)), z * RELATIVE_ERROR);
    }

    /**
     * Checks that the inverse complementary c.d.f. recovers the evaluation point far in the tail.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.3, 1.0, 1.18, 3.0, 10.0, 18.0})
    void invqks_whenAppliedToQks_returnsOriginalValue(final double z) {
        assertEquals(z, KSDist.invqks(KSDist.qks(z)), z * RELATIVE_ERROR);
    }

    /**
     * Checks that instance methods match the static ones.
     */
    @Test
    void cdf_whenInstance_matchesStatic() {
        final var dist = new KSDist();

        assertEquals(KSDist.pdfks(POINT), dist.p(POINT), 0.0);
        assertEquals(KSDist.pks(POINT), dist.cdf(POINT), 0.0);
        assertEquals(KSDist.invpks(PROBABILITY), dist.invcdf(PROBABILITY), 0.0);
    }

    /**
     * Checks the density against the central difference of the c.d.f.
     */
    @ParameterizedTest
    @ValueSource(doubles = {0.4, 0.8, 1.3, 2.0})
    void p_whenEvaluated_matchesCdfDerivative(final double z) {
        final var dist = new KSDist();
        final var derivative = (dist.cdf(z + DERIVATIVE_STEP) - dist.cdf(z - DERIVATIVE_STEP))
                / (2.0 * DERIVATIVE_STEP);

        assertEquals(derivative, dist.p(z), DERIVATIVE_ERROR);
    }

    /**
     * Checks the mean.
     */
    @Test
    void getMean_whenCalled_returnsExpected() {
        final var expected = 0.86873116063615914183;

        assertEquals(expected, new KSDist().getMean(), expected * RELATIVE_ERROR);
    }

    /**
     * Checks the variance.
     */
    @Test
    void getVariance_whenCalled_returnsExpected() {
        final var expected = 0.06777320396386507938;

        assertEquals(expected, new KSDist().getVariance(), expected * RELATIVE_ERROR);
    }

    /**
     * Checks that the copy constructor creates a new instance.
     */
    @Test
    void constructor_whenCopying_createsNewInstance() {
        final var dist = new KSDist();
        final var result = new KSDist(dist);

        assertNotSame(dist, result);
        assertEquals(dist.cdf(POINT), result.cdf(POINT), 0.0);
    }

    /**
     * Checks that the copy constructor rejects null.
     */
    @Test
    void constructor_whenOtherIsNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> new KSDist(null));
    }

    /**
     * Checks that copy returns a different instance.
     */
    @Test
    void copy_whenCalled_returnsNewInstance() {
        final var dist = new KSDist();

        assertNotSame(dist, dist.copy());
    }

    /**
     * Checks that copying from another instance or itself succeeds.
     */
    @Test
    void copyFrom_whenNotNull_succeeds() {
        final var dist = new KSDist();

        assertDoesNotThrow(() -> dist.copyFrom(new KSDist()));
        assertDoesNotThrow(() -> dist.copyFrom(dist));
    }

    /**
     * Checks that copyFrom rejects null.
     */
    @Test
    void copyFrom_whenNull_throwsNullPointerException() {
        final var dist = new KSDist();

        assertThrows(NullPointerException.class, () -> dist.copyFrom(null));
    }

    /**
     * Checks that copying into another instance succeeds.
     */
    @Test
    void copyTo_whenNotNull_succeeds() {
        final var dist = new KSDist();

        assertDoesNotThrow(() -> dist.copyTo(new KSDist()));
    }

    /**
     * Checks that copyTo rejects null.
     */
    @Test
    void copyTo_whenNull_throwsNullPointerException() {
        final var dist = new KSDist();

        assertThrows(NullPointerException.class, () -> dist.copyTo(null));
    }

    /**
     * Checks that instances survive Java serialization.
     */
    @Test
    void serialization_whenRoundTrip_preservesBehaviour() throws IOException, ClassNotFoundException {
        final var dist = new KSDist();
        final var result = SerializationHelper.<KSDist>deserialize(SerializationHelper.serialize(dist));

        assertNotSame(dist, result);
        assertEquals(dist.cdf(POINT), result.cdf(POINT), 0.0);
    }
}
