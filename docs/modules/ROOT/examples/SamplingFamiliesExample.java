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

import com.irurueta.statistics.GammaDist;
import com.irurueta.statistics.GammaRandomizer;
import com.irurueta.statistics.GaussianRandomizer;
import com.irurueta.statistics.NormalDist;
import com.irurueta.statistics.PoissonDist;
import com.irurueta.statistics.PoissonRandomizer;
import com.irurueta.statistics.UniformDist;
import com.irurueta.statistics.UniformRandomizer;
import com.irurueta.statistics.WeibullDist;
import com.irurueta.statistics.WeibullRandomizer;

import java.util.Locale;
import java.util.Random;

/**
 * Generates values with one or two randomizers of each sampling family, one at a time, in arrays and for a
 * distribution given with the request.
 */
public class SamplingFamiliesExample {

    public static void main(final String[] args) {
        // tag::usage[]
        // direct: a uniform value scaled to a range
        final var uniform = new UniformRandomizer(new Random(1L));
        print("uniform in [0, 1)", uniform.nextDouble());
        print("uniform in [2, 5)", uniform.nextDoubles(3, 2.0, 5.0));
        print("uniform request",
                uniform.nextDouble(new UniformDist(-1.0, 1.0)));

        // inverse transform
        final var weibull =
                new WeibullRandomizer(new Random(1L), 2.0, 1.5);
        print("Weibull", weibull.nextDouble());
        final var values = new double[3];
        weibull.fill(values);
        print("Weibull fill", values);
        print("Weibull request",
                weibull.nextDouble(new WeibullDist(1.0, 3.0)));

        // Gaussian based
        final var gaussian =
                new GaussianRandomizer(new Random(1L), 10.0, 2.0);
        print("Gaussian", gaussian.nextDouble());
        print("Gaussian array", gaussian.nextDoubles(3));
        print("Gaussian request",
                gaussian.nextDouble(new NormalDist(0.0, 1.0)));

        // rejection
        final var gamma =
                new GammaRandomizer(new Random(1L), 2.5, 2.0);
        print("gamma", gamma.nextDouble());
        print("gamma array", gamma.nextDoubles(3));
        print("gamma request",
                gamma.nextDouble(new GammaDist(0.5, 1.0)));

        // multiplication of uniform values below 10, PTRS from 10 on
        final var poisson =
                new PoissonRandomizer(new Random(1L), 4.0);
        print("Poisson", poisson.nextDoubles(5));
        print("Poisson request",
                poisson.nextDoubles(5, new PoissonDist(100.0)));
        // end::usage[]
    }

    private static void print(final String name, final double... values) {
        final var builder = new StringBuilder(name).append(" =");
        for (final var value : values) {
            builder.append(String.format(Locale.ROOT, " %.6g", value));
        }
        System.out.println(builder);
    }
}
