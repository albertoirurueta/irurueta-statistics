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

import com.irurueta.statistics.ContinuousDistributionDetector;
import com.irurueta.statistics.DistributionType;
import com.irurueta.statistics.GaussianRandomizer;
import com.irurueta.statistics.NormalDist;

import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

/**
 * Evaluates a normal distribution, propagates it through a function, samples it and fits it again.
 */
public class NormalDistributionExample {

    public static void main(final String[] args) {
        // tag::usage[]
        // mean 10 and standard deviation 2.5
        final var distribution = new NormalDist(10.0, 2.5);

        print("p(12)", distribution.p(12.0));
        print("cdf(12)", distribution.cdf(12.0));
        print("invcdf(0.95)", distribution.invcdf(0.95));
        print("mean", distribution.getMean());
        print("variance", distribution.getVariance());
        print("median", distribution.invcdf(0.5));
        print("Mahalanobis distance of 12",
                distribution.mahalanobisDistance(12.0));

        // upper tail P(X > 30), by symmetry instead of 1 - cdf(30)
        print("P(X > 30)", distribution.cdf(2.0 * 10.0 - 30.0));

        // propagate x ~ N(3, 0.1) through y = x^2
        final var square = new NormalDist.DerivativeEvaluator() {
            @Override
            public double evaluate(final double x) {
                return x * x;
            }

            @Override
            public double evaluateDerivative(final double x) {
                return 2.0 * x;
            }
        };
        final var propagated =
                NormalDist.propagate(square, new NormalDist(3.0, 0.1));
        print("propagated mean", propagated.getMean());
        print("propagated deviation", propagated.getStandardDeviation());

        // the seed makes the samples reproducible
        final var randomizer =
                new GaussianRandomizer(new Random(1L), distribution);
        final var samples = randomizer.nextDoubles(10000, distribution);
        print("sample mean",
                Arrays.stream(samples).average().orElseThrow());

        // maximum likelihood estimate of the parameters
        final var detector = new ContinuousDistributionDetector();
        detector.add(samples);
        final var fit =
                detector.fit(DistributionType.NORMAL).orElseThrow();
        final var estimate = (NormalDist) fit.getDistribution();
        print("estimated mu", estimate.getMean());
        print("estimated sigma", estimate.getStandardDeviation());
        // end::usage[]
    }

    private static void print(final String name, final double value) {
        System.out.println(String.format(Locale.ROOT, "%s = %.6g", name, value));
    }
}
