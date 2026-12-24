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

import com.irurueta.statistics.BetaDist;
import com.irurueta.statistics.BetaRandomizer;
import com.irurueta.statistics.ContinuousDistributionDetector;
import com.irurueta.statistics.DistributionType;
import com.irurueta.statistics.MaxIterationsExceededException;

import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

/**
 * Evaluates a beta distribution, samples it and estimates its shapes back from the samples.
 */
public class BetaDistributionExample {

    public static void main(final String[] args)
            throws MaxIterationsExceededException {
        // tag::usage[]
        // shapes 2 and 5, on the interval from 0 to 1
        final var distribution = new BetaDist(2.0, 5.0);

        print("p(0.2)", distribution.p(0.2));
        print("cdf(0.2)", distribution.cdf(0.2));
        print("invcdf(0.95)", distribution.invcdf(0.95));
        print("mean", distribution.getMean());
        print("variance", distribution.getVariance());
        print("median", distribution.invcdf(0.5));
        final var alpha = distribution.getAlpha();
        final var beta = distribution.getBeta();
        print("mode", (alpha - 1.0) / (alpha + beta - 2.0));

        // symmetry: 1 - X follows the distribution with swapped shapes
        print("1 - cdf(0.8) with swapped shapes",
                1.0 - BetaDist.cdf(0.8, beta, alpha));

        // the seed makes the samples reproducible
        final var randomizer =
                new BetaRandomizer(new Random(1L), distribution);
        final var samples = randomizer.nextDoubles(10000);
        print("sample mean",
                Arrays.stream(samples).average().orElseThrow());

        // maximum likelihood estimate of the shapes
        final var detector = new ContinuousDistributionDetector();
        detector.add(samples);
        final var fit =
                detector.fit(DistributionType.BETA).orElseThrow();
        final var estimate = (BetaDist) fit.getDistribution();
        print("estimated alpha", estimate.getAlpha());
        print("estimated beta", estimate.getBeta());
        // end::usage[]
    }

    private static void print(final String name, final double value) {
        System.out.println(String.format(Locale.ROOT, "%s = %.6g", name, value));
    }
}
