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
import com.irurueta.statistics.ExponentialRandomizer;
import com.irurueta.statistics.GumbelDist;
import com.irurueta.statistics.GumbelRandomizer;

import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

/**
 * Evaluates a Gumbel distribution, compares it with maxima of exponential values and fits it to samples.
 */
public class GumbelDistributionExample {

    public static void main(final String[] args) {
        // tag::usage[]
        // location of 2 and scale of 1.5
        final var distribution = new GumbelDist(2.0, 1.5);

        print("p(3)", distribution.p(3.0));
        print("cdf(3)", distribution.cdf(3.0));
        print("invcdf(0.95)", distribution.invcdf(0.95));
        print("mean", distribution.getMean());
        print("variance", distribution.getVariance());
        print("median", distribution.invcdf(0.5));

        // maxima of 1000 exponential values, shifted by ln(1000)
        final var exponential =
                new ExponentialRandomizer(new Random(1L), 1.0);
        final var maxima = new double[10000];
        for (var i = 0; i < maxima.length; i++) {
            final var values = exponential.nextDoubles(1000);
            maxima[i] = Arrays.stream(values).max().orElseThrow()
                    - Math.log(1000.0);
        }
        final var below = Arrays.stream(maxima)
                .filter(x -> x <= 1.0).count();
        print("fraction of maxima <= 1", (double) below / maxima.length);
        print("Gumbel(0, 1) cdf(1)", GumbelDist.cdf(1.0, 0.0, 1.0));

        // the seed makes the samples reproducible
        final var randomizer =
                new GumbelRandomizer(new Random(2L), distribution);
        final var samples = randomizer.nextDoubles(10000);

        // maximum likelihood estimate of the parameters
        final var detector = new ContinuousDistributionDetector();
        detector.add(samples);
        final var fit =
                detector.fit(DistributionType.GUMBEL).orElseThrow();
        final var estimate = (GumbelDist) fit.getDistribution();
        print("estimated mu", estimate.getMu());
        print("estimated beta", estimate.getBeta());
        // end::usage[]
    }

    private static void print(final String name, final double value) {
        System.out.println(String.format(Locale.ROOT, "%s = %.6g", name, value));
    }
}
