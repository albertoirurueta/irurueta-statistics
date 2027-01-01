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
import com.irurueta.statistics.RayleighDist;
import com.irurueta.statistics.RayleighRandomizer;

import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

/**
 * Evaluates a Rayleigh distribution, samples it and estimates its scale from the samples.
 */
public class RayleighDistributionExample {

    public static void main(final String[] args) throws Exception {
        // tag::usage[]
        // scale of 2
        final var distribution = new RayleighDist(2.0);

        print("p(1)", distribution.p(1.0));
        print("cdf(1)", distribution.cdf(1.0));
        print("invcdf(0.95)", distribution.invcdf(0.95));
        print("mean", distribution.getMean());
        print("variance", distribution.getVariance());
        print("median", distribution.invcdf(0.5));
        print("mode", distribution.getSig());

        // norm of two independent normal values of deviation 2
        final var random = new Random(2L);
        var below = 0;
        for (var i = 0; i < 10000; i++) {
            final var x = 2.0 * random.nextGaussian();
            final var y = 2.0 * random.nextGaussian();
            if (Math.hypot(x, y) <= 1.0) {
                below++;
            }
        }
        print("fraction of norms below 1", below / 10000.0);

        // the seed makes the samples reproducible
        final var randomizer =
                new RayleighRandomizer(new Random(1L), distribution);
        final var samples = randomizer.nextDoubles(10000);
        print("sample mean",
                Arrays.stream(samples).average().orElseThrow());

        // maximum likelihood estimate of the parameters
        final var detector = new ContinuousDistributionDetector();
        detector.add(samples);
        final var fit =
                detector.fit(DistributionType.RAYLEIGH).orElseThrow();
        final var estimate = (RayleighDist) fit.getDistribution();
        print("estimated sig", estimate.getSig());
        // end::usage[]
    }

    private static void print(final String name, final double value) {
        System.out.println(String.format(Locale.ROOT, "%s = %.6g", name, value));
    }
}
