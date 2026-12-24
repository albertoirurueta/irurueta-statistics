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
import com.irurueta.statistics.Gamma;
import com.irurueta.statistics.GammaDist;
import com.irurueta.statistics.GammaRandomizer;

import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

/**
 * Evaluates a gamma distribution, samples it and estimates its parameters from the samples.
 */
public class GammaDistributionExample {

    public static void main(final String[] args) throws Exception {
        // tag::usage[]
        // shape 3 and rate 2
        final var distribution = new GammaDist(3.0, 2.0);

        print("p(1)", distribution.p(1.0));
        print("cdf(1)", distribution.cdf(1.0));
        print("invcdf(0.95)", distribution.invcdf(0.95));
        print("mean", distribution.getMean());
        print("variance", distribution.getVariance());
        print("median", distribution.invcdf(0.5));
        print("mode", (distribution.getAlpha() - 1.0)
                / distribution.getBeta());

        // integer shape: closed form of the c.d.f. at x = 1
        final var z = distribution.getBeta() * 1.0;
        print("closed form cdf(1)",
                1.0 - Math.exp(-z) * (1.0 + z + z * z / 2.0));

        // upper tail without subtracting from 1
        print("P(X > 15)", new Gamma().gammq(3.0, 2.0 * 15.0));

        // the seed makes the samples reproducible
        final var randomizer =
                new GammaRandomizer(new Random(1L), distribution);
        final var samples = randomizer.nextDoubles(10000);
        print("sample mean",
                Arrays.stream(samples).average().orElseThrow());

        // maximum likelihood estimate of the parameters
        final var detector = new ContinuousDistributionDetector();
        detector.add(samples);
        final var fit =
                detector.fit(DistributionType.GAMMA).orElseThrow();
        final var estimate = (GammaDist) fit.getDistribution();
        print("estimated alpha", estimate.getAlpha());
        print("estimated beta", estimate.getBeta());
        // end::usage[]
    }

    private static void print(final String name, final double value) {
        System.out.println(String.format(Locale.ROOT, "%s = %.6g", name, value));
    }
}
