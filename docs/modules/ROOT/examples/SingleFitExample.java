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
import com.irurueta.statistics.GammaDist;
import com.irurueta.statistics.WeibullDist;
import com.irurueta.statistics.WeibullRandomizer;

import java.util.Locale;
import java.util.Random;

/**
 * Estimates the parameters of single distributions.
 */
public class SingleFitExample {

    public static void main(final String[] args) {
        // tag::usage[]
        final var samples = new double[2000];
        new WeibullRandomizer(new Random(5L), 2.0, 1.5).fill(samples);

        final var detector = new ContinuousDistributionDetector();
        detector.add(samples);

        final var weibullFit =
                detector.fit(DistributionType.WEIBULL).orElseThrow();
        final var weibull = (WeibullDist) weibullFit.getDistribution();
        print("Weibull scale", weibull.getLambda());
        print("Weibull shape", weibull.getK());
        print("Weibull log likelihood", weibullFit.getLogLikelihood());

        final var gammaFit =
                detector.fit(DistributionType.GAMMA).orElseThrow();
        final var gamma = (GammaDist) gammaFit.getDistribution();
        print("gamma alpha", gamma.getAlpha());
        print("gamma beta", gamma.getBeta());
        print("gamma log likelihood", gammaFit.getLogLikelihood());

        // samples above 1 are outside the support of the beta distribution
        System.out.println("beta fitted = "
                + detector.fit(DistributionType.BETA).isPresent());
        // end::usage[]
    }

    private static void print(final String name, final double value) {
        System.out.println(String.format(Locale.ROOT, "%s = %.6g", name, value));
    }
}
