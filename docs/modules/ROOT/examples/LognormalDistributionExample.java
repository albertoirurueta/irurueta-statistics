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
import com.irurueta.statistics.LognormalDist;
import com.irurueta.statistics.LognormalRandomizer;

import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

/**
 * Evaluates a log-normal distribution, samples it and estimates its parameters back from the samples.
 */
public class LognormalDistributionExample {

    public static void main(final String[] args) {
        // tag::usage[]
        // ln(X) has mean 1 and standard deviation 0.5
        final var distribution = new LognormalDist(1.0, 0.5);

        print("p(2)", distribution.p(2.0));
        print("cdf(2)", distribution.cdf(2.0));
        print("invcdf(0.95)", distribution.invcdf(0.95));
        print("mean", distribution.getMean());
        print("variance", distribution.getVariance());
        print("median", distribution.invcdf(0.5));

        // the mode is exp(mu - sig^2)
        final var mu = distribution.getMu();
        final var sig = distribution.getSig();
        print("mode", Math.exp(mu - sig * sig));

        // the seed makes the samples reproducible
        final var randomizer =
                new LognormalRandomizer(new Random(1L), distribution);
        final var samples = randomizer.nextDoubles(10000, distribution);
        print("sample mean",
                Arrays.stream(samples).average().orElseThrow());

        // maximum likelihood estimate of the parameters
        final var detector = new ContinuousDistributionDetector();
        detector.add(samples);
        final var fit =
                detector.fit(DistributionType.LOGNORMAL).orElseThrow();
        final var estimate = (LognormalDist) fit.getDistribution();
        print("estimated mu", estimate.getMu());
        print("estimated sig", estimate.getSig());
        // end::usage[]
    }

    private static void print(final String name, final double value) {
        System.out.println(String.format(Locale.ROOT, "%s = %.6g", name, value));
    }
}
