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
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests for {@link DistributionType}.
 */
class DistributionTypeTest {

    /**
     * Number of continuous distributions.
     */
    private static final int CONTINUOUS_COUNT = 18;

    /**
     * Number of discrete distributions.
     */
    private static final int DISCRETE_COUNT = 3;

    /**
     * Counting the types that are not discrete gives the 18 continuous distributions.
     */
    @Test
    void isDiscrete_whenAllValuesAreChecked_returnsFalseForEighteenTypes() {
        assertEquals(CONTINUOUS_COUNT, Arrays.stream(DistributionType.values())
                .filter(type -> !type.isDiscrete()).count());
    }

    /**
     * Counting the discrete types gives the 3 discrete distributions.
     */
    @Test
    void isDiscrete_whenAllValuesAreChecked_returnsTrueForThreeTypes() {
        assertEquals(DISCRETE_COUNT, Arrays.stream(DistributionType.values())
                .filter(DistributionType::isDiscrete).count());
    }

    /**
     * Poisson, binomial and geometric distributions are discrete.
     *
     * @param type type being checked.
     */
    @ParameterizedTest
    @EnumSource(names = {"POISSON", "BINOMIAL", "GEOMETRIC"})
    void isDiscrete_whenTypeIsDiscrete_returnsTrue(final DistributionType type) {
        assertTrue(type.isDiscrete());
    }

    /**
     * Any other distribution is continuous.
     *
     * @param type type being checked.
     */
    @ParameterizedTest
    @EnumSource(mode = EnumSource.Mode.EXCLUDE, names = {"POISSON", "BINOMIAL", "GEOMETRIC"})
    void isDiscrete_whenTypeIsContinuous_returnsFalse(final DistributionType type) {
        assertFalse(type.isDiscrete());
    }

    /**
     * Each type returns the number of parameters of its distribution.
     *
     * @param type     type being checked.
     * @param expected expected number of parameters.
     */
    @ParameterizedTest
    @CsvSource({
            "UNIFORM, 2",
            "NORMAL, 2",
            "EXPONENTIAL, 1",
            "CAUCHY, 2",
            "LOGISTIC, 2",
            "LOGNORMAL, 2",
            "RAYLEIGH, 1",
            "WEIBULL, 2",
            "LAPLACE, 2",
            "TRIANGULAR, 3",
            "PARETO, 2",
            "GUMBEL, 2",
            "GAMMA, 2",
            "CHI_SQUARED, 1",
            "BETA, 2",
            "STUDENT_T, 3",
            "F, 2",
            "KOLMOGOROV_SMIRNOV, 0",
            "POISSON, 1",
            "BINOMIAL, 2",
            "GEOMETRIC, 1"
    })
    void getParameterCount_whenTypeIsGiven_returnsNumberOfParameters(final DistributionType type, final int expected) {
        assertEquals(expected, type.getParameterCount());
    }
}
