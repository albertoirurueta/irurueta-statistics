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

/**
 * Validates the parameters of the distributions of this package.
 * Every method returns the validated value, so it can be used inline in assignments and constructor chains.
 */
final class DistributionValidator {

    /**
     * Name used in error messages for probability values.
     */
    private static final String PROBABILITY_NAME = "p";

    /**
     * Constructor. Prevents instantiation of this utility class.
     */
    private DistributionValidator() {
    }

    /**
     * Checks that a value is finite.
     *
     * @param value value to be checked.
     * @param name  name of the parameter being checked, included in the error message.
     * @return the validated value.
     * @throws IllegalArgumentException if value is NaN or infinite.
     */
    static double requireFinite(final double value, final String name) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(name + " must be finite");
        }
        return value;
    }

    /**
     * Checks that a value is finite and greater than zero.
     *
     * @param value value to be checked.
     * @param name  name of the parameter being checked, included in the error message.
     * @return the validated value.
     * @throws IllegalArgumentException if value is NaN, infinite, zero or negative.
     */
    static double requirePositive(final double value, final String name) {
        if (!Double.isFinite(value) || value <= 0.0) {
            throw new IllegalArgumentException(name + " must be finite and greater than 0.0");
        }
        return value;
    }

    /**
     * Checks that a probability is strictly between zero and one.
     *
     * @param p probability to be checked.
     * @return the validated probability.
     * @throws IllegalArgumentException if p is NaN, lower than or equal to zero, or greater than or equal to one.
     */
    static double requireProbability(final double p) {
        if (Double.isNaN(p) || p <= 0.0 || p >= 1.0) {
            throw new IllegalArgumentException(PROBABILITY_NAME + " must be between 0.0 and 1.0, both excluded");
        }
        return p;
    }
}
