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

import com.irurueta.statistics.ChiSqDist;
import com.irurueta.statistics.ChiSqRandomizer;
import com.irurueta.statistics.ContinuousDistributionDetector;
import com.irurueta.statistics.DistributionType;
import com.irurueta.statistics.GammaDist;

import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

/**
 * Evaluates a chi-squared distribution, samples it and estimates its degrees of freedom.
 */
public class ChiSquaredDistributionExample {

    public static void main(final String[] args) throws Exception {
        // tag::usage[]
        // 5 degrees of freedom
        final var distribution = new ChiSqDist(5.0);

        print("p(3)", distribution.p(3.0));
        print("cdf(3)", distribution.cdf(3.0));
        print("invcdf(0.95)", distribution.invcdf(0.95));
        print("mean", distribution.getMean());
        print("variance", distribution.getVariance());
        print("median", distribution.invcdf(0.5));
        print("mode", Math.max(distribution.getNu() - 2.0, 0.0));

        // the same distribution as a gamma of shape 5/2 and rate 1/2
        print("gamma p(3)", GammaDist.p(3.0, 2.5, 0.5));
        print("gamma cdf(3)", GammaDist.cdf(3.0, 2.5, 0.5));

        // the seed makes the samples reproducible
        final var randomizer =
                new ChiSqRandomizer(new Random(1L), distribution);
        final var samples = randomizer.nextDoubles(10000);
        print("sample mean",
                Arrays.stream(samples).average().orElseThrow());

        // maximum likelihood estimate of the parameters
        final var detector = new ContinuousDistributionDetector();
        detector.add(samples);
        final var fit =
                detector.fit(DistributionType.CHI_SQUARED).orElseThrow();
        final var estimate = (ChiSqDist) fit.getDistribution();
        print("estimated nu", estimate.getNu());
        // end::usage[]
    }

    private static void print(final String name, final double value) {
        System.out.println(String.format(Locale.ROOT, "%s = %.6g", name, value));
    }
}
