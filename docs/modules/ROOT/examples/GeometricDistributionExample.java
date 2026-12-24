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

import com.irurueta.statistics.DiscreteDistributionDetector;
import com.irurueta.statistics.DistributionType;
import com.irurueta.statistics.GeometricDist;
import com.irurueta.statistics.GeometricRandomizer;

import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

/**
 * Evaluates a geometric distribution, samples it and estimates its success probability back from the samples.
 */
public class GeometricDistributionExample {

    public static void main(final String[] args) {
        // tag::usage[]
        // each trial succeeds with probability 0.2
        final var distribution = new GeometricDist(0.2);

        print("p(2)", distribution.p(2));
        print("cdf(2)", distribution.cdf(2));
        print("invcdf(0.95)", distribution.invcdf(0.95));
        print("mean", distribution.getMean());
        print("variance", distribution.getVariance());
        print("median", distribution.invcdf(0.5));

        // memoryless property: P(X >= 5 | X >= 3) is P(X >= 2)
        print("P(X >= 5 | X >= 3)",
                (1.0 - distribution.cdf(4))
                        / (1.0 - distribution.cdf(2)));
        print("P(X >= 2)", 1.0 - distribution.cdf(1));

        // results are limited to Integer.MAX_VALUE
        final var rare = new GeometricDist(1.0e-10);
        print("rare invcdf(0.5)", rare.invcdf(0.5));
        print("rare cdf(MAX_VALUE)", rare.cdf(Integer.MAX_VALUE));

        // the seed makes the samples reproducible
        final var randomizer =
                new GeometricRandomizer(new Random(1L), distribution);
        final var samples = randomizer.nextInts(10000);
        print("sample mean",
                Arrays.stream(samples).average().orElseThrow());

        // maximum likelihood estimate of the success probability
        final var detector = new DiscreteDistributionDetector();
        detector.add(samples);
        final var fit =
                detector.fit(DistributionType.GEOMETRIC).orElseThrow();
        final var estimate = (GeometricDist) fit.getDistribution();
        print("estimated q", estimate.getSuccessProbability());
        // end::usage[]
    }

    private static void print(final String name, final double value) {
        System.out.println(String.format(Locale.ROOT, "%s = %.6g", name, value));
    }

    private static void print(final String name, final int value) {
        System.out.println(String.format(Locale.ROOT, "%s = %d", name, value));
    }
}
