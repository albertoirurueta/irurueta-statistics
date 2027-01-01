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
import com.irurueta.statistics.CauchyDist;
import com.irurueta.statistics.CauchyRandomizer;
import com.irurueta.statistics.StudentTDist;
import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

/**
 * Evaluates a Cauchy distribution, samples it and estimates its parameters back from the samples.
 */
public class CauchyDistributionExample {

    public static void main(final String[] args) {
        // tag::usage[]
        // location 1 and scale 2
        final var distribution = new CauchyDist(1.0, 2.0);

        print("p(1)", distribution.p(1.0));
        print("cdf(3)", distribution.cdf(3.0));
        print("invcdf(0.75)", distribution.invcdf(0.75));
        print("mean", distribution.getMean());
        print("variance", distribution.getVariance());
        print("median", distribution.invcdf(0.5));

        // Student's t with 1 degree of freedom is the same distribution
        print("Student t p(3)", StudentTDist.p(3.0, 1.0, 1.0, 2.0));
        print("Cauchy p(3)", distribution.p(3.0));

        // the seed makes the samples reproducible
        final var randomizer =
                new CauchyRandomizer(new Random(1L), distribution);
        final var samples = randomizer.nextDoubles(1000000);

        // the sample mean does not settle as more samples are used
        for (final var n : new int[]{100, 10000, 1000000}) {
            print("mean of " + n, Arrays.stream(samples, 0, n)
                    .average().orElseThrow());
        }
        final var sorted = samples.clone();
        Arrays.sort(sorted);
        print("sample median", sorted[sorted.length / 2]);

        // maximum likelihood estimate of the parameters
        final var detector = new ContinuousDistributionDetector();
        detector.add(samples, 0, 10000);
        final var fit =
                detector.fit(DistributionType.CAUCHY).orElseThrow();
        final var estimate = (CauchyDist) fit.getDistribution();
        print("estimated mu", estimate.getMu());
        print("estimated sig", estimate.getSig());
        // end::usage[]
    }

    private static void print(final String name, final double value) {
        System.out.println(String.format(Locale.ROOT, "%s = %.6g", name, value));
    }
}
