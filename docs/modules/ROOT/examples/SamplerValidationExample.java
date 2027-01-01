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

import com.irurueta.statistics.ContinuousDistribution;
import com.irurueta.statistics.DiscreteDistribution;
import com.irurueta.statistics.ExponentialDist;
import com.irurueta.statistics.ExponentialRandomizer;
import com.irurueta.statistics.GammaDist;
import com.irurueta.statistics.GammaRandomizer;
import com.irurueta.statistics.KSDist;
import com.irurueta.statistics.MaxIterationsExceededException;
import com.irurueta.statistics.PoissonDist;
import com.irurueta.statistics.PoissonRandomizer;

import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

/**
 * Validates samplers by comparing the empirical cdf of their samples with the cdf of the distribution.
 */
public class SamplerValidationExample {

    private static final int SAMPLES = 100000;

    public static void main(final String[] args)
            throws MaxIterationsExceededException {
        // tag::usage[]
        // SAMPLES is 100000
        final var exponential = new ExponentialDist(2.0);
        report("exponential", distance(
                new ExponentialRandomizer(new Random(1L), exponential)
                        .nextDoubles(SAMPLES),
                exponential));

        final var gamma = new GammaDist(0.5, 2.0);
        report("gamma", distance(
                new GammaRandomizer(new Random(1L), gamma)
                        .nextDoubles(SAMPLES),
                gamma));

        final var poisson = new PoissonDist(30.0);
        report("Poisson", distance(
                new PoissonRandomizer(new Random(1L), poisson)
                        .nextDoubles(SAMPLES),
                poisson));

        // a wrong model: gamma samples against an exponential
        report("gamma vs exponential", distance(
                new GammaRandomizer(new Random(1L), gamma)
                        .nextDoubles(SAMPLES),
                new ExponentialDist(4.0)));
        // end::usage[]
    }

    // tag::distance[]
    // largest difference between the empirical and theoretical c.d.f.
    static double distance(final double[] values,
            final ContinuousDistribution distribution)
            throws MaxIterationsExceededException {
        Arrays.sort(values);
        var result = 0.0;
        for (var i = 0; i < values.length; i++) {
            final var cdf = distribution.cdf(values[i]);
            // the empirical c.d.f. just before and at the value
            result = Math.max(result, Math.max(
                    cdf - (double) i / values.length,
                    (i + 1.0) / values.length - cdf));
        }
        return result;
    }

    static double distance(final double[] values,
            final DiscreteDistribution distribution)
            throws MaxIterationsExceededException {
        Arrays.sort(values);
        var result = 0.0;
        var count = 0;
        final var max = (int) values[values.length - 1];
        for (var k = 0; k <= max; k++) {
            while (count < values.length && values[count] <= k) {
                count++;
            }
            result = Math.max(result, Math.abs(
                    (double) count / values.length
                            - distribution.cdf(k)));
        }
        return result;
    }
    // end::distance[]

    private static void report(final String name, final double distance) {
        final var z = Math.sqrt(SAMPLES) * distance;
        System.out.println(String.format(Locale.ROOT, "%s: D = %.6g, sqrt(n) D = %.6g, p-value = %.6g",
                name, distance, z, KSDist.qks(z)));
    }
}
