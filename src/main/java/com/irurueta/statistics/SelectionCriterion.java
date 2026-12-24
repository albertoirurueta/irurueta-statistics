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
 * Criterion used to rank the distributions fitted to a set of samples. For every criterion, the lower the score, the
 * better the distribution fits the samples.
 */
public enum SelectionCriterion {

    /**
     * Bayesian information criterion, {@code k ln n - 2 ln L}, for {@code k} parameters, {@code n} samples and
     * likelihood {@code L}.
     */
    BIC,

    /**
     * Akaike information criterion, {@code 2k - 2 ln L}, for {@code k} parameters and likelihood {@code L}.
     */
    AIC,

    /**
     * Akaike information criterion corrected for small sample sizes, {@code AIC + 2k(k + 1) / (n - k - 1)}.
     */
    AICC,

    /**
     * Kolmogorov-Smirnov distance, the largest difference between the empirical cumulative distribution of the samples
     * and that of the fitted distribution.
     */
    KOLMOGOROV_SMIRNOV
}
