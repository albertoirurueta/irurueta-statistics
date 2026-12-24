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
import com.irurueta.statistics.ExponentialDist;
import com.irurueta.statistics.ExponentialRandomizer;

import java.util.Locale;
import java.util.Random;

/**
 * Computes the exponential fit and its BIC by hand and compares them with those of the detector.
 */
public class ExponentialFitByHandExample {

    public static void main(final String[] args) {
        // tag::usage[]
        final var samples = new double[100];
        new ExponentialRandomizer(new Random(11L), 2.0).fill(samples);

        // by hand
        final var n = samples.length;
        var sum = 0.0;
        for (final var x : samples) {
            sum += x;
        }
        final var beta = n / sum;
        final var logLikelihood = n * Math.log(beta) - beta * sum;
        // one parameter
        final var bic = Math.log(n) - 2.0 * logLikelihood;
        print("sum of samples", sum);
        print("beta by hand", beta);
        print("log likelihood by hand", logLikelihood);
        print("BIC by hand", bic);

        // with the detector
        final var detector = new ContinuousDistributionDetector();
        detector.add(samples);
        final var fit =
                detector.fit(DistributionType.EXPONENTIAL).orElseThrow();
        final var distribution = (ExponentialDist) fit.getDistribution();
        print("beta", distribution.getBeta());
        print("log likelihood", fit.getLogLikelihood());
        print("BIC", fit.getBic());
        // end::usage[]
    }

    private static void print(final String name, final double value) {
        System.out.println(String.format(Locale.ROOT, "%s = %.6g", name, value));
    }
}
