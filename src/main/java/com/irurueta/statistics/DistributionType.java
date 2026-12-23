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
 * Indicates a type of statistical distribution.
 */
public enum DistributionType {

    /**
     * Uniform distribution, modelled by {@link UniformDist}.
     */
    UNIFORM(false, 2),

    /**
     * Normal (Gaussian) distribution, modelled by {@link NormalDist}.
     */
    NORMAL(false, 2),

    /**
     * Exponential distribution, modelled by {@link ExponentialDist}.
     */
    EXPONENTIAL(false, 1),

    /**
     * Cauchy distribution, modelled by {@link CauchyDist}.
     */
    CAUCHY(false, 2),

    /**
     * Logistic distribution, modelled by {@link LogisticDist}.
     */
    LOGISTIC(false, 2),

    /**
     * Lognormal distribution, modelled by {@link LognormalDist}.
     */
    LOGNORMAL(false, 2),

    /**
     * Rayleigh distribution, modelled by {@link RayleighDist}.
     */
    RAYLEIGH(false, 1),

    /**
     * Weibull distribution, modelled by {@link WeibullDist}.
     */
    WEIBULL(false, 2),

    /**
     * Laplace distribution, modelled by {@link LaplaceDist}.
     */
    LAPLACE(false, 2),

    /**
     * Triangular distribution, modelled by {@link TriangularDist}.
     */
    TRIANGULAR(false, 3),

    /**
     * Pareto distribution, modelled by {@link ParetoDist}.
     */
    PARETO(false, 2),

    /**
     * Gumbel (maximum) distribution, modelled by {@link GumbelDist}.
     */
    GUMBEL(false, 2),

    /**
     * Gamma distribution, modelled by {@link GammaDist}.
     */
    GAMMA(false, 2),

    /**
     * Chi squared distribution, modelled by {@link ChiSqDist}.
     */
    CHI_SQUARED(false, 1),

    /**
     * Beta distribution, modelled by {@link BetaDist}.
     */
    BETA(false, 2),

    /**
     * Student's t distribution, modelled by {@link StudentTDist}.
     */
    STUDENT_T(false, 3),

    /**
     * Fisher-Snedecor F distribution, modelled by {@link FDist}.
     */
    F(false, 2),

    /**
     * Kolmogorov-Smirnov distribution, modelled by {@link KSDist}.
     */
    KOLMOGOROV_SMIRNOV(false, 0),

    /**
     * Poisson distribution, modelled by {@link PoissonDist}.
     */
    POISSON(true, 1),

    /**
     * Binomial distribution, modelled by {@link BinomialDist}.
     */
    BINOMIAL(true, 2),

    /**
     * Geometric distribution, modelled by {@link GeometricDist}.
     */
    GEOMETRIC(true, 1);

    /**
     * Indicates whether the distribution is discrete.
     */
    private final boolean discrete;

    /**
     * Number of parameters of the distribution.
     */
    private final int parameterCount;

    /**
     * Constructor.
     *
     * @param discrete       true if the distribution is discrete, false if it is continuous.
     * @param parameterCount number of parameters of the distribution.
     */
    DistributionType(final boolean discrete, final int parameterCount) {
        this.discrete = discrete;
        this.parameterCount = parameterCount;
    }

    /**
     * Indicates whether the distribution is discrete.
     *
     * @return true if the distribution is discrete, false if it is continuous.
     */
    public boolean isDiscrete() {
        return discrete;
    }

    /**
     * Gets the number of parameters of the distribution.
     *
     * @return number of parameters of the distribution.
     */
    public int getParameterCount() {
        return parameterCount;
    }
}
