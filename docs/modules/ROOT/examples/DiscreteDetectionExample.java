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

import com.irurueta.statistics.BinomialRandomizer;
import com.irurueta.statistics.DiscreteDistributionDetector;
import com.irurueta.statistics.DistributionType;
import com.irurueta.statistics.PoissonDist;
import com.irurueta.statistics.PoissonRandomizer;

import java.util.Locale;
import java.util.Random;

/**
 * Detects the distribution of integer samples.
 */
public class DiscreteDetectionExample {

    public static void main(final String[] args) {
        // tag::usage[]
        final var samples = new int[5000];
        new PoissonRandomizer(new Random(1L), 4.0).fill(samples);

        final var detector = new DiscreteDistributionDetector();
        detector.add(samples);
        for (final var fit : detector.fit()) {
            print(fit.getType() + " BIC", fit.getBic());
        }
        final var best = detector.detect().orElseThrow();
        if (best.getDistribution() instanceof PoissonDist poisson) {
            print("lambda", poisson.getLambda());
        }

        // binomial samples have a variance smaller than their mean
        detector.reset();
        new BinomialRandomizer(new Random(2L), 10, 0.4).fill(samples);
        detector.add(samples);
        for (final var fit : detector.fit()) {
            print(fit.getType() + " BIC", fit.getBic());
        }
        System.out.println("best type = "
                + detector.detect().orElseThrow().getType());
        // end::usage[]
    }

    private static void print(final String name, final double value) {
        System.out.println(String.format(Locale.ROOT, "%s = %.6g", name, value));
    }
}
