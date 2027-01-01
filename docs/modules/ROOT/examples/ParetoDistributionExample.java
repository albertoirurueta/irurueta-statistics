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
import com.irurueta.statistics.ParetoDist;
import com.irurueta.statistics.ParetoRandomizer;

import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

/**
 * Evaluates a Pareto distribution, samples it and estimates its parameters back from the samples.
 */
public class ParetoDistributionExample {

    public static void main(final String[] args) {
        // tag::usage[]
        // minimum value of 1 and shape of 3
        final var distribution = new ParetoDist(1.0, 3.0);

        print("p(2)", distribution.p(2.0));
        print("cdf(2)", distribution.cdf(2.0));
        print("invcdf(0.95)", distribution.invcdf(0.95));
        print("mean", distribution.getMean());
        print("variance", distribution.getVariance());
        print("median", distribution.invcdf(0.5));

        // with a shape of 1 or less the mean diverges
        print("mean for alpha = 1",
                new ParetoDist(1.0, 1.0).getMean());

        // the seed makes the samples reproducible
        final var randomizer =
                new ParetoRandomizer(new Random(1L), distribution);
        final var samples = randomizer.nextDoubles(10000);
        print("sample mean",
                Arrays.stream(samples).average().orElseThrow());

        // ln(X / xm) is exponential with rate alpha, of mean 1 / alpha
        print("mean of ln(x / xm)",
                Arrays.stream(samples).map(Math::log).average()
                        .orElseThrow());

        // maximum likelihood estimate of the parameters
        final var detector = new ContinuousDistributionDetector();
        detector.add(samples);
        final var fit =
                detector.fit(DistributionType.PARETO).orElseThrow();
        final var estimate = (ParetoDist) fit.getDistribution();
        print("estimated xm", estimate.getXm());
        print("estimated alpha", estimate.getAlpha());
        // end::usage[]
    }

    private static void print(final String name, final double value) {
        System.out.println(String.format(Locale.ROOT, "%s = %.6g", name, value));
    }
}
