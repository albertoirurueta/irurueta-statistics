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

import com.irurueta.statistics.BinomialDist;
import com.irurueta.statistics.BinomialRandomizer;
import com.irurueta.statistics.DiscreteDistributionDetector;
import com.irurueta.statistics.DistributionType;
import com.irurueta.statistics.MaxIterationsExceededException;

import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

/**
 * Evaluates a binomial distribution, samples it and estimates its parameters back from the samples.
 */
public class BinomialDistributionExample {

    public static void main(final String[] args) throws MaxIterationsExceededException {
        // tag::usage[]
        // 20 trials, each one succeeding with probability 0.3
        final var distribution = new BinomialDist(20, 0.3);

        print("p(6)", distribution.p(6));
        print("cdf(6)", distribution.cdf(6));
        print("invcdf(0.95)", distribution.invcdf(0.95));
        print("mean", distribution.getMean());
        print("variance", distribution.getVariance());
        print("median", distribution.invcdf(0.5));

        // counting failures gives the mirrored distribution
        print("p(14) with q = 0.7", BinomialDist.p(14, 20, 0.7));

        // the seed makes the samples reproducible
        final var randomizer =
                new BinomialRandomizer(new Random(1L), distribution);
        final var samples = randomizer.nextInts(10000);
        print("sample mean",
                Arrays.stream(samples).average().orElseThrow());

        // maximum likelihood estimates of n and q
        final var detector = new DiscreteDistributionDetector();
        detector.add(samples);
        final var fit =
                detector.fit(DistributionType.BINOMIAL).orElseThrow();
        final var estimate = (BinomialDist) fit.getDistribution();
        print("estimated n", estimate.getN());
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
