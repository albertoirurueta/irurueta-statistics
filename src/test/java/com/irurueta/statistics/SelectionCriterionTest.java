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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests for {@link SelectionCriterion}.
 */
class SelectionCriterionTest {

    /**
     * The available criteria are BIC, AIC, AICc and the Kolmogorov-Smirnov distance.
     */
    @Test
    void values_whenCalled_returnsAllCriteria() {
        assertArrayEquals(new SelectionCriterion[]{SelectionCriterion.BIC, SelectionCriterion.AIC,
                SelectionCriterion.AICC, SelectionCriterion.KOLMOGOROV_SMIRNOV}, SelectionCriterion.values());
    }

    /**
     * Each criterion is obtained from its name.
     */
    @Test
    void valueOf_whenNameIsValid_returnsCriterion() {
        for (final var criterion : SelectionCriterion.values()) {
            assertEquals(criterion, SelectionCriterion.valueOf(criterion.name()));
        }
    }
}
