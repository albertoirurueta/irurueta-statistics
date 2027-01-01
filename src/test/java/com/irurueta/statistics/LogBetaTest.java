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

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Tests of {@link LogBeta}.
 */
class LogBetaTest {

    /**
     * Relative tolerance.
     */
    private static final double TOLERANCE = 1e-12;

    /**
     * Large second parameter.
     */
    private static final double LARGE = 1e12;

    /**
     * The result matches the difference of logarithms of the gamma function, in all the ranges of the parameters.
     */
    @ParameterizedTest
    @CsvSource({"0.5,0.5", "2,5", "0.5,100", "100,2.5", "31,45", "200,300"})
    void logBeta_whenModerateParameters_matchesGammaFunctions(final double a, final double b) {
        final var expected = Gamma.gammln(a) + Gamma.gammln(b) - Gamma.gammln(a + b);

        assertEquals(expected, LogBeta.logBeta(a, b), TOLERANCE * Math.max(1.0, Math.abs(expected)));
    }

    /**
     * No precision is lost for very large parameters, since B(1, b) = 1 / b.
     */
    @Test
    void logBeta_whenOneParameterIsHuge_keepsPrecision() {
        assertEquals(-Math.log(LARGE), LogBeta.logBeta(1.0, LARGE), TOLERANCE * Math.log(LARGE));
        assertEquals(-Math.log(LARGE), LogBeta.logBeta(LARGE, 1.0), TOLERANCE * Math.log(LARGE));
    }
}
