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
import com.irurueta.statistics.ContinuousDistributionDetector;
import com.irurueta.statistics.DistributionFit;
import com.irurueta.statistics.GammaDist;
import com.irurueta.statistics.GammaRandomizer;

import java.util.Locale;
import java.util.Random;

/**
 * Detects the distribution of samples of a gamma distribution and prints the ranking and the best fit.
 */
public class DetectionExample {

    public static void main(final String[] args) {
        // tag::usage[]
        // 1000 samples of a gamma distribution with alpha 3 and rate 1.5
        final var samples = new double[1000];
        new GammaRandomizer(new Random(7L), 3.0, 1.5).fill(samples);

        final var detector = new ContinuousDistributionDetector();
        detector.add(samples);

        // every candidate that can be fitted, best first (BIC by default)
        final var fits = detector.fit();
        final var bestBic = fits.get(0).getBic();
        for (final var fit : fits.subList(0, 5)) {
            printRank(fit, bestBic);
        }
        System.out.println("fitted candidates = " + fits.size());

        final var best = detector.detect().orElseThrow();
        System.out.println("best type = " + best.getType());
        if (best.getDistribution() instanceof GammaDist gamma) {
            print("alpha", gamma.getAlpha());
            print("beta", gamma.getBeta());
        }
        print("log likelihood", best.getLogLikelihood());
        print("BIC", best.getBic());
        print("AIC", best.getAic());
        print("AICc", best.getAicc());
        print("KS distance", best.getKolmogorovSmirnovDistance());
        // end::usage[]
    }

    private static void print(final String name, final double value) {
        System.out.println(String.format(Locale.ROOT, "%s = %.6g", name, value));
    }

    private static void printRank(
            final DistributionFit<ContinuousDistribution> fit,
            final double bestBic) {
        System.out.println(String.format(Locale.ROOT,
                "%-9s BIC - best = %.3g, KS distance = %.3g",
                fit.getType(), fit.getBic() - bestBic,
                fit.getKolmogorovSmirnovDistance()));
    }
}
