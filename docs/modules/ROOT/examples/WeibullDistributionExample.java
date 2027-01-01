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
import com.irurueta.statistics.WeibullDist;
import com.irurueta.statistics.WeibullRandomizer;

import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

/**
 * Evaluates a Weibull distribution, samples it and estimates its parameters from the samples.
 */
public class WeibullDistributionExample {

    public static void main(final String[] args) throws Exception {
        // tag::usage[]
        // scale 2 and shape 1.5
        final var distribution = new WeibullDist(2.0, 1.5);

        print("p(1)", distribution.p(1.0));
        print("cdf(1)", distribution.cdf(1.0));
        print("invcdf(0.95)", distribution.invcdf(0.95));
        print("mean", distribution.getMean());
        print("variance", distribution.getVariance());
        print("median", distribution.invcdf(0.5));
        print("mode", 2.0 * Math.pow(0.5 / 1.5, 1.0 / 1.5));

        // the hazard rate grows with x because k > 1
        for (final var x : new double[] {0.5, 1.0, 2.0}) {
            print("hazard(" + x + ")",
                    distribution.p(x) / (1.0 - distribution.cdf(x)));
        }

        // the seed makes the samples reproducible
        final var randomizer =
                new WeibullRandomizer(new Random(1L), distribution);
        final var samples = randomizer.nextDoubles(10000);
        print("sample mean",
                Arrays.stream(samples).average().orElseThrow());

        // maximum likelihood estimate of the parameters
        final var detector = new ContinuousDistributionDetector();
        detector.add(samples);
        final var fit =
                detector.fit(DistributionType.WEIBULL).orElseThrow();
        final var estimate = (WeibullDist) fit.getDistribution();
        print("estimated lambda", estimate.getLambda());
        print("estimated k", estimate.getK());
        // end::usage[]
    }

    private static void print(final String name, final double value) {
        System.out.println(String.format(Locale.ROOT, "%s = %.6g", name, value));
    }
}
