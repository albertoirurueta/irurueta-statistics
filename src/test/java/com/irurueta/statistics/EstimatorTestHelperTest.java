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

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Optional;
import java.util.Random;

import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

/**
 * Tests of {@link EstimatorTestHelper}, using minimal estimators of a continuous and a discrete distribution.
 */
class EstimatorTestHelperTest {

    /**
     * Seed of the randomizers.
     */
    private static final int SEED = 1;

    /**
     * Mean of the normal distribution, zero so that the absolute change of parameters is exercised.
     */
    private static final double MU = 0.0;

    /**
     * Standard deviation of the normal distribution.
     */
    private static final double SIGMA = 2.0;

    /**
     * Mean of the Poisson distribution.
     */
    private static final double LAMBDA = 3.5;

    /**
     * Most likely value of the Poisson distribution.
     */
    private static final double MODE = 3.0;

    /**
     * Largest error of the estimated parameters.
     */
    private static final double TOLERANCE = 0.1;

    /**
     * Factor making an estimate clearly wrong.
     */
    private static final double BIAS = 1.05;

    /**
     * Point of the normal distribution where its density underflows.
     */
    private static final double FAR = 1000.0;

    /**
     * Distinct values of the weighted samples.
     */
    private static final double[] VALUES = {0.0, 1.0, 2.0, 5.0, 9.0};

    /**
     * Repetitions of the weighted samples.
     */
    private static final int[] WEIGHTS = {4, 3, 2, 2, 1};

    /**
     * Parameters of a normal distribution.
     */
    private static final EstimatorTestHelper.Parameters<NormalDist> NORMAL = new EstimatorTestHelper.Parameters<>(
            d -> new double[]{d.getMean(), d.getStandardDeviation()}, v -> new NormalDist(v[0], v[1]));

    /**
     * Parameters of a Poisson distribution.
     */
    private static final EstimatorTestHelper.Parameters<PoissonDist> POISSON = new EstimatorTestHelper.Parameters<>(
            d -> new double[]{d.getLambda()}, v -> new PoissonDist(v[0]));

    /**
     * The helper accepts a correct continuous estimator.
     */
    @Test
    void assertRecovers_whenContinuousEstimatorIsCorrect_passes() throws MaxIterationsExceededException {
        final var estimator = new NormalEstimator();
        final var expected = new NormalDist(MU, SIGMA);
        final var values = new GaussianRandomizer(new Random(SEED), expected)
                .nextDoubles(EstimatorTestHelper.SAMPLES);

        EstimatorTestHelper.assertRecovers(estimator, NORMAL, values, expected, TOLERANCE, TOLERANCE);
        EstimatorTestHelper.assertLogP(estimator, expected, MU, SIGMA, FAR);
        EstimatorTestHelper.assertWeightsAsRepetitions(estimator, NORMAL, VALUES, WEIGHTS);
        EstimatorTestHelper.assertEmpty(estimator, SIGMA, SIGMA);
    }

    /**
     * The helper accepts a correct discrete estimator.
     */
    @Test
    void assertRecovers_whenDiscreteEstimatorIsCorrect_passes() throws MaxIterationsExceededException {
        final var estimator = new PoissonEstimator(1.0);
        final var expected = new PoissonDist(LAMBDA);
        final var values = new PoissonRandomizer(new Random(SEED), expected)
                .nextDoubles(EstimatorTestHelper.SAMPLES);

        EstimatorTestHelper.assertRecovers(estimator, POISSON, values, expected, TOLERANCE);
        EstimatorTestHelper.assertLogP(estimator, expected, 0.0, MODE, FAR);
        EstimatorTestHelper.assertOutsideSupport(estimator, expected, -1.0);
        EstimatorTestHelper.assertWeightsAsRepetitions(estimator, POISSON, VALUES, WEIGHTS);
        EstimatorTestHelper.assertEmpty(estimator, 0.0, 0.0);
    }

    /**
     * The helper rejects an estimate not maximizing the likelihood.
     */
    @Test
    void assertMaximumLikelihood_whenEstimateIsBiased_fails() {
        final var estimator = new PoissonEstimator(BIAS);
        final var samples = EstimatorTestHelper.summarize(VALUES);

        assertThrows(AssertionFailedError.class,
                () -> EstimatorTestHelper.assertMaximumLikelihood(estimator, POISSON, samples));
    }

    /**
     * Estimator of a normal distribution.
     */
    private static final class NormalEstimator implements DistributionEstimator<NormalDist> {

        @Override
        public DistributionType getType() {
            return DistributionType.NORMAL;
        }

        @Override
        public Optional<NormalDist> estimate(final SampleSummary samples) {
            final var variance = samples.variance();
            return variance > 0.0 ? Optional.of(new NormalDist(samples.mean(), Math.sqrt(variance)))
                    : Optional.empty();
        }

        @Override
        public double logP(final double x, final NormalDist distribution) {
            final var sigma = distribution.getStandardDeviation();
            final var z = (x - distribution.getMean()) / sigma;
            return -0.5 * z * z - Math.log(sigma * Math.sqrt(2.0 * Math.PI));
        }

        @Override
        public double cdf(final double x, final NormalDist distribution) {
            return distribution.cdf(x);
        }
    }

    /**
     * Estimator of a Poisson distribution, whose estimate can be biased.
     *
     * @param bias factor applied to the estimate, 1 for the maximum likelihood estimate.
     */
    private record PoissonEstimator(double bias) implements DistributionEstimator<PoissonDist> {

        @Override
        public DistributionType getType() {
            return DistributionType.POISSON;
        }

        @Override
        public Optional<PoissonDist> estimate(final SampleSummary samples) {
            final var mean = samples.mean();
            return mean > 0.0 ? Optional.of(new PoissonDist(bias * mean)) : Optional.empty();
        }

        @Override
        public double logP(final double x, final PoissonDist distribution) {
            final var lambda = distribution.getLambda();
            return x < 0.0 ? Double.NEGATIVE_INFINITY : x * Math.log(lambda) - lambda - Gamma.gammln(x + 1.0);
        }

        @Override
        public double cdf(final double x, final PoissonDist distribution) throws MaxIterationsExceededException {
            return distribution.cdf((int) Math.floor(x));
        }
    }
}
