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
import com.irurueta.statistics.ExponentialDist;
import com.irurueta.statistics.ExponentialRandomizer;

import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

/**
 * Evaluates an exponential distribution, samples it and estimates its rate back from the samples.
 */
public class ExponentialDistributionExample {

    public static void main(final String[] args) {
        // tag::usage[]
        // rate of 2 events per unit of time
        final var distribution = new ExponentialDist(2.0);

        print("p(0.5)", distribution.p(0.5));
        print("cdf(0.5)", distribution.cdf(0.5));
        print("invcdf(0.95)", distribution.invcdf(0.95));
        print("mean", distribution.getMean());
        print("variance", distribution.getVariance());
        print("median", distribution.invcdf(0.5));

        // memoryless property: P(X > 1.5 | X > 1) is P(X > 0.5)
        print("P(X > 1.5 | X > 1)",
                (1.0 - distribution.cdf(1.5))
                        / (1.0 - distribution.cdf(1.0)));
        print("P(X > 0.5)", 1.0 - distribution.cdf(0.5));

        // the seed makes the samples reproducible
        final var randomizer =
                new ExponentialRandomizer(new Random(1L), distribution);
        final var samples = randomizer.nextDoubles(10000);
        print("sample mean",
                Arrays.stream(samples).average().orElseThrow());

        // maximum likelihood estimate of the rate
        final var detector = new ContinuousDistributionDetector();
        detector.add(samples);
        final var fit =
                detector.fit(DistributionType.EXPONENTIAL).orElseThrow();
        final var estimate = (ExponentialDist) fit.getDistribution();
        print("estimated beta", estimate.getBeta());
        // end::usage[]
    }

    private static void print(final String name, final double value) {
        System.out.println(String.format(Locale.ROOT, "%s = %.6g", name, value));
    }
}
