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
import com.irurueta.statistics.DiscreteDistributionDetector;
import com.irurueta.statistics.DistributionType;
import com.irurueta.statistics.MaxIterationsExceededException;
import com.irurueta.statistics.PoissonDist;
import com.irurueta.statistics.PoissonRandomizer;

import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

/**
 * Evaluates a Poisson distribution, samples it and estimates its mean back from the samples.
 */
public class PoissonDistributionExample {

    public static void main(final String[] args) throws MaxIterationsExceededException {
        // tag::usage[]
        // 4 events per interval on average
        final var distribution = new PoissonDist(4.0);

        print("p(3)", distribution.p(3));
        print("p(4)", distribution.p(4));
        print("cdf(3)", distribution.cdf(3));
        print("invcdf(0.95)", distribution.invcdf(0.95));
        print("mean", distribution.getMean());
        print("variance", distribution.getVariance());
        print("median", distribution.invcdf(0.5));

        // limit of the binomial distribution with n q = 4
        print("binomial p(3), n = 100", BinomialDist.p(3, 100, 0.04));
        print("binomial p(3), n = 10000",
                BinomialDist.p(3, 10000, 0.0004));

        // the seed makes the samples reproducible
        final var randomizer =
                new PoissonRandomizer(new Random(1L), distribution);
        final var samples = randomizer.nextInts(10000);
        print("sample mean",
                Arrays.stream(samples).average().orElseThrow());

        // maximum likelihood estimate of lambda
        final var detector = new DiscreteDistributionDetector();
        detector.add(samples);
        final var fit =
                detector.fit(DistributionType.POISSON).orElseThrow();
        final var estimate = (PoissonDist) fit.getDistribution();
        print("estimated lambda", estimate.getLambda());
        // end::usage[]
    }

    private static void print(final String name, final double value) {
        System.out.println(String.format(Locale.ROOT, "%s = %.6g", name, value));
    }

    private static void print(final String name, final int value) {
        System.out.println(String.format(Locale.ROOT, "%s = %d", name, value));
    }
}
