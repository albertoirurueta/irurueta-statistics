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
 * Maximum likelihood estimator of {@link CauchyDist}, found numerically on standardized samples.
 * <p>
 * The likelihood is unbounded when at least half of the samples are equal, so that no estimate exists then.
 */
final class CauchyEstimator implements DistributionEstimator<CauchyDist> {

    /**
     * Starting scale of standardized samples: half of their interquartile range.
     */
    private static final double START_SCALE = 0.5;

    /**
     * Initial displacement of the search.
     */
    private static final double STEP = 0.25;

    /**
     * {@inheritDoc}
     */
    @Override
    public DistributionType getType() {
        return DistributionType.CAUCHY;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<CauchyDist> estimate(final SampleSummary samples) throws MaxIterationsExceededException {
        final var standardized = StandardizedSamples.of(samples);
        if (standardized.isEmpty() || 2 * samples.maxWeight() >= samples.getCount()) {
            return Optional.empty();
        }

        // parameters are the location and the logarithm of the scale
        final var data = standardized.get();
        final var solution = LikelihoodMinimizer.minimize(
                v -> {
                    final var scale = Math.exp(v[1]);
                    return v[1] + data.mean(z -> logOnePlusSquare((z - v[0]) / scale));
                },
                new double[]{STEP, STEP}, new double[]{0.0, Math.log(START_SCALE)});

        final var mu = data.location(solution[0]);
        final var sig = data.scale(Math.exp(solution[1]));
        return Double.isFinite(mu) && sig > 0.0 && Double.isFinite(sig)
                ? Optional.of(new CauchyDist(mu, sig)) : Optional.empty();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double logP(final double x, final CauchyDist distribution) {
        final var sig = distribution.getSig();
        return -Math.log(Math.PI * sig) - logOnePlusSquare((x - distribution.getMu()) / sig);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double cdf(final double x, final CauchyDist distribution) {
        return distribution.cdf(x);
    }

    /**
     * Computes the logarithm of {@code 1 + t^2} without overflow.
     *
     * @param t value.
     * @return logarithm of {@code 1 + t^2}.
     */
    private static double logOnePlusSquare(final double t) {
        final var u = Math.abs(t);
        if (u <= 1.0) {
            return Math.log1p(u * u);
        }
        final var inverse = 1.0 / u;
        return 2.0 * Math.log(u) + Math.log1p(inverse * inverse);
    }
}
