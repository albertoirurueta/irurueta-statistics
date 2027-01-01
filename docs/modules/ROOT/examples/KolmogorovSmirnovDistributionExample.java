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

import com.irurueta.statistics.KSDist;
import com.irurueta.statistics.KSRandomizer;
import com.irurueta.statistics.UniformRandomizer;

import java.util.Arrays;
import java.util.Locale;
import java.util.Random;

/**
 * Evaluates the Kolmogorov-Smirnov distribution and uses it to test whether some samples are uniform.
 */
public class KolmogorovSmirnovDistributionExample {

    public static void main(final String[] args) {
        // tag::usage[]
        // the distribution has no parameters
        final var distribution = new KSDist();

        print("p(1)", distribution.p(1.0));
        print("cdf(1)", distribution.cdf(1.0));
        print("qks(1)", KSDist.qks(1.0));
        print("mean", distribution.getMean());
        print("variance", distribution.getVariance());
        print("median", distribution.invcdf(0.5));
        print("critical value at 5%", KSDist.invqks(0.05));

        // test whether 1000 samples are uniform in (0, 1)
        final var uniform = new UniformRandomizer(new Random(1L));
        final var values = uniform.nextDoubles(1000);
        Arrays.sort(values);
        final var n = values.length;
        var d = 0.0;
        for (var i = 0; i < n; i++) {
            // empirical c.d.f. just before and at each sample
            d = Math.max(d, values[i] - (double) i / n);
            d = Math.max(d, (double) (i + 1) / n - values[i]);
        }
        final var root = Math.sqrt(n);
        final var z = (root + 0.12 + 0.11 / root) * d;
        print("D", d);
        print("p-value", KSDist.qks(z));

        // samples of the distribution itself, with a fixed seed
        final var randomizer = new KSRandomizer(new Random(2L));
        print("sample mean",
                Arrays.stream(randomizer.nextDoubles(10000)).average()
                        .orElseThrow());
        // end::usage[]
    }

    private static void print(final String name, final double value) {
        System.out.println(String.format(Locale.ROOT, "%s = %.6g", name, value));
    }
}
