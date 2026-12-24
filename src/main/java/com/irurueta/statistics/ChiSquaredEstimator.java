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

import java.util.Optional;

/**
 * Maximum likelihood estimator of chi squared distributions.
 * <p>
 * The degrees of freedom {@code nu} are the root of {@code digamma(nu / 2) = mean(ln(x / 2))}. Samples must be
 * positive. Equal samples have a finite estimate, since there is no scale parameter.
 * </p>
 */
final class ChiSquaredEstimator implements DistributionEstimator<ChiSqDist> {

    /**
     * Rate of the gamma distribution equivalent to a chi squared one.
     */
    private static final double RATE = 0.5;

    /**
     * Smallest half of the degrees of freedom of any positive samples: its digamma is below the logarithm of the
     * smallest double.
     */
    private static final double MIN_HALF_NU = 1e-3;

    /**
     * Value of {@code exp(m)} from which {@code exp(m) + 1 / 2} is the root of {@code digamma(y) = m} to double
     * precision.
     */
    private static final double ASYMPTOTIC_THRESHOLD = 1e8;

    /**
     * {@inheritDoc}
     */
    @Override
    public DistributionType getType() {
        return DistributionType.CHI_SQUARED;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<ChiSqDist> estimate(final SampleSummary samples) throws MaxIterationsExceededException {
        if (!(samples.min() > 0.0)) {
            return Optional.empty();
        }

        final var m = samples.sum(Math::log) / samples.getCount() + Math.log(RATE);
        final var exp = Math.exp(m);
        // ln(y - 1 / 2) < digamma(y) < ln(y), so the root is between exp(m) and exp(m) + 1 / 2
        final var halfNu = exp < ASYMPTOTIC_THRESHOLD
                ? RootFinder.find(y -> Digamma.digamma(y) - m, Math.max(exp, MIN_HALF_NU), exp + 1.0)
                : exp + RATE;
        final var nu = halfNu / RATE;
        if (!(nu > 0.0 && Double.isFinite(nu))) {
            return Optional.empty();
        }
        return Optional.of(new ChiSqDist(nu));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double logP(final double x, final ChiSqDist distribution) {
        // ChiSqDist does not define its density at zero
        return x > 0.0
                ? GammaEstimator.logDensity(x, RATE * distribution.getNu(), RATE)
                : Double.NEGATIVE_INFINITY;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double cdf(final double x, final ChiSqDist distribution) throws MaxIterationsExceededException {
        if (!(x > 0.0)) {
            return 0.0;
        }
        final var alpha = RATE * distribution.getNu();
        return GammaEstimator.isLargeShape(alpha)
                ? GammaEstimator.largeShapeCdf(x, alpha, RATE) : distribution.cdf(x);
    }
}
