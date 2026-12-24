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

import com.irurueta.statistics.CauchyDist;
import com.irurueta.statistics.CauchyRandomizer;
import com.irurueta.statistics.GeometricDist;
import com.irurueta.statistics.GeometricRandomizer;
import com.irurueta.statistics.WeibullDist;
import com.irurueta.statistics.WeibullRandomizer;

import java.util.Locale;
import java.util.Random;

/**
 * Applies the inverse cdf to uniform values and shows that the result matches the values of the randomizers that
 * sample by inversion.
 */
public class InverseTransformExample {

    public static void main(final String[] args) {
        // tag::usage[]
        // two generators with the same seed give the same uniform values
        final var uniform = new Random(1L);
        final var weibull = new WeibullDist(2.0, 1.5);
        final var weibullRandomizer =
                new WeibullRandomizer(new Random(1L), weibull);

        for (var i = 1; i <= 3; i++) {
            final var u = uniform.nextDouble();
            print("u" + i, u);
            print("  invcdf(u)", weibull.invcdf(u));
            print("  nextDouble()", weibullRandomizer.nextDouble());
        }

        final var cauchy = new CauchyDist(0.0, 1.0);
        final var cauchyRandomizer =
                new CauchyRandomizer(new Random(2L), cauchy);
        print("Cauchy invcdf(u)",
                cauchy.invcdf(new Random(2L).nextDouble()));
        print("Cauchy nextDouble()", cauchyRandomizer.nextDouble());

        // GeometricRandomizer uses ln(u), which is invcdf of 1 - u
        final var geometric = new GeometricDist(0.1);
        final var geometricRandomizer =
                new GeometricRandomizer(new Random(3L), geometric);
        final var u = new Random(3L).nextDouble();
        print("floor(ln u / ln(1 - q))",
                Math.floor(Math.log(u) / Math.log1p(-0.1)));
        print("geometric invcdf(1 - u)", geometric.invcdf(1.0 - u));
        print("geometric nextDouble()", geometricRandomizer.nextDouble());
        // end::usage[]
    }

    private static void print(final String name, final double value) {
        System.out.println(String.format(Locale.ROOT, "%s = %.6g", name, value));
    }
}
