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
import com.irurueta.statistics.FDist;
import com.irurueta.statistics.FRandomizer;
import com.irurueta.statistics.MaxIterationsExceededException;
import com.irurueta.statistics.StudentTDist;

import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

/**
 * Evaluates an F distribution, samples it and estimates its degrees of freedom back from the samples.
 */
public class FDistributionExample {

    public static void main(final String[] args)
            throws MaxIterationsExceededException {
        // tag::usage[]
        // 5 and 10 degrees of freedom
        final var distribution = new FDist(5.0, 10.0);

        print("p(1)", distribution.p(1.0));
        print("cdf(1)", distribution.cdf(1.0));
        print("invcdf(0.95)", distribution.invcdf(0.95));
        print("mean", distribution.getMean());
        print("variance", distribution.getVariance());
        print("median", distribution.invcdf(0.5));
        final var nu1 = distribution.getNu1();
        final var nu2 = distribution.getNu2();
        print("mode", (nu1 - 2.0) / nu1 * (nu2 / (nu2 + 2.0)));

        // F(1, nu) is the square of a Student's t value
        print("FDist.cdf(4, 1, 7)", FDist.cdf(4.0, 1.0, 7.0));
        print("P(-2 <= T <= 2)",
                2.0 * StudentTDist.cdf(2.0, 7.0, 0.0, 1.0) - 1.0);

        // the upper tail, without subtracting from 1
        print("P(X > 100)", FDist.cdf(1.0 / 100.0, nu2, nu1));

        // the seed makes the samples reproducible
        final var randomizer =
                new FRandomizer(new Random(1L), distribution);
        final var samples = randomizer.nextDoubles(10000);
        print("sample mean",
                Arrays.stream(samples).average().orElseThrow());

        // maximum likelihood estimate of the degrees of freedom
        final var detector = new ContinuousDistributionDetector();
        detector.add(samples);
        final var fit = detector.fit(DistributionType.F).orElseThrow();
        final var estimate = (FDist) fit.getDistribution();
        print("estimated nu1", estimate.getNu1());
        print("estimated nu2", estimate.getNu2());
        // end::usage[]
    }

    private static void print(final String name, final double value) {
        System.out.println(String.format(Locale.ROOT, "%s = %.6g", name, value));
    }
}
