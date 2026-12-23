/*
 * Copyright (C) 2012 Alberto Irurueta Carro (alberto@irurueta.com)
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
 * Indicates type of Randomizer.
 */
public enum RandomizerType {

    /**
     * Type used for Uniform randomizers where generated values are uniformly
     * distributed.
     */
    UNIFORM_RANDOMIZER,

    /**
     * Type used for Gaussian randomizers where generated values are distributed
     * following a Gaussian distribution.
     */
    GAUSSIAN_RANDOMIZER,

    /**
     * Type used for exponential randomizers where generated values follow an exponential
     * distribution.
     */
    EXPONENTIAL_RANDOMIZER,

    /**
     * Type used for Cauchy randomizers where generated values follow a Cauchy
     * distribution.
     */
    CAUCHY_RANDOMIZER,

    /**
     * Type used for logistic randomizers where generated values follow a logistic
     * distribution.
     */
    LOGISTIC_RANDOMIZER,

    /**
     * Type used for lognormal randomizers where generated values follow a lognormal
     * distribution.
     */
    LOGNORMAL_RANDOMIZER,

    /**
     * Type used for Rayleigh randomizers where generated values follow a Rayleigh
     * distribution.
     */
    RAYLEIGH_RANDOMIZER,

    /**
     * Type used for Weibull randomizers where generated values follow a Weibull
     * distribution.
     */
    WEIBULL_RANDOMIZER,

    /**
     * Type used for Laplace randomizers where generated values follow a Laplace
     * distribution.
     */
    LAPLACE_RANDOMIZER,

    /**
     * Type used for triangular randomizers where generated values follow a triangular
     * distribution.
     */
    TRIANGULAR_RANDOMIZER,

    /**
     * Type used for Pareto randomizers where generated values follow a Pareto
     * distribution.
     */
    PARETO_RANDOMIZER,

    /**
     * Type used for Gumbel randomizers where generated values follow a Gumbel
     * distribution.
     */
    GUMBEL_RANDOMIZER,

    /**
     * Type used for gamma randomizers where generated values follow a gamma
     * distribution.
     */
    GAMMA_RANDOMIZER,

    /**
     * Type used for chi squared randomizers where generated values follow a chi squared
     * distribution.
     */
    CHI_SQUARED_RANDOMIZER,

    /**
     * Type used for beta randomizers where generated values follow a beta
     * distribution.
     */
    BETA_RANDOMIZER,

    /**
     * Type used for Student's t randomizers where generated values follow a Student's t
     * distribution.
     */
    STUDENT_T_RANDOMIZER,

    /**
     * Type used for Fisher-Snedecor F randomizers where generated values follow a Fisher-Snedecor F
     * distribution.
     */
    F_RANDOMIZER,

    /**
     * Type used for Kolmogorov-Smirnov randomizers where generated values follow a Kolmogorov-Smirnov
     * distribution.
     */
    KOLMOGOROV_SMIRNOV_RANDOMIZER,

    /**
     * Type used for Poisson randomizers where generated values follow a Poisson
     * distribution.
     */
    POISSON_RANDOMIZER,

    /**
     * Type used for binomial randomizers where generated values follow a binomial
     * distribution.
     */
    BINOMIAL_RANDOMIZER,

    /**
     * Type used for geometric randomizers where generated values follow a geometric
     * distribution.
     */
    GEOMETRIC_RANDOMIZER
}
