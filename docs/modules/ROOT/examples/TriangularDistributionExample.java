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
import com.irurueta.statistics.TriangularDist;
import com.irurueta.statistics.TriangularRandomizer;
import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

/**
 * Evaluates a triangular distribution, samples it and estimates its parameters back from the samples.
 */
public class TriangularDistributionExample {

    public static void main(final String[] args) {
        // tag::usage[]
        // between 1 and 6, with mode at 2
        final var distribution = new TriangularDist(1.0, 6.0, 2.0);

        print("p(2)", distribution.p(2.0));
        print("cdf(2)", distribution.cdf(2.0));
        print("invcdf(0.1)", distribution.invcdf(0.1));
        print("invcdf(0.9)", distribution.invcdf(0.9));
        print("mean", distribution.getMean());
        print("variance", distribution.getVariance());
        print("median", distribution.invcdf(0.5));

        // the seed makes the samples reproducible
        final var randomizer =
                new TriangularRandomizer(new Random(1L), distribution);
        final var samples = randomizer.nextDoubles(10000);
        print("sample mean",
                Arrays.stream(samples).average().orElseThrow());

        // maximum likelihood estimate of the parameters
        final var detector = new ContinuousDistributionDetector();
        detector.add(samples);
        final var fit =
                detector.fit(DistributionType.TRIANGULAR).orElseThrow();
        final var estimate = (TriangularDist) fit.getDistribution();
        print("estimated a", estimate.getA());
        print("estimated b", estimate.getB());
        print("estimated c", estimate.getC());
        // end::usage[]
    }

    private static void print(final String name, final double value) {
        System.out.println(String.format(Locale.ROOT, "%s = %.6g", name, value));
    }
}
