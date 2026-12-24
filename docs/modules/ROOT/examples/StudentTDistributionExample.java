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
import com.irurueta.statistics.MaxIterationsExceededException;
import com.irurueta.statistics.NormalDist;
import com.irurueta.statistics.StudentTDist;
import com.irurueta.statistics.StudentTRandomizer;

import java.util.Locale;
import java.util.Random;

/**
 * Evaluates a Student's t distribution, samples it and estimates its parameters back from the samples.
 */
public class StudentTDistributionExample {

    public static void main(final String[] args)
            throws MaxIterationsExceededException {
        // tag::usage[]
        // 5 degrees of freedom, location 10 and scale 2
        final var distribution = new StudentTDist(5.0, 10.0, 2.0);

        print("p(10)", distribution.p(10.0));
        print("cdf(12)", distribution.cdf(12.0));
        print("invcdf(0.975)", distribution.invcdf(0.975));
        print("mean", distribution.getMean());
        print("variance", distribution.getVariance());
        print("median", distribution.invcdf(0.5));

        // with 1 degree of freedom there is no mean and no variance
        final var cauchy = new StudentTDist(1.0, 0.0, 1.0);
        print("mean for nu = 1", cauchy.getMean());
        print("variance for nu = 1", cauchy.getVariance());

        // quantiles approach those of the normal distribution
        for (final var nu : new double[]{5.0, 100.0, 20000.0}) {
            print("invcdf(0.975) for nu = " + (int) nu,
                    StudentTDist.invcdf(0.975, nu, 0.0, 1.0));
        }
        print("normal invcdf(0.975)", NormalDist.invcdf(0.975, 0.0, 1.0));

        // the seed makes the samples reproducible
        final var randomizer =
                new StudentTRandomizer(new Random(1L), distribution);
        final var samples = randomizer.nextDoubles(10000);

        // maximum likelihood estimate of the three parameters
        final var detector = new ContinuousDistributionDetector();
        detector.add(samples);
        final var fit =
                detector.fit(DistributionType.STUDENT_T).orElseThrow();
        final var estimate = (StudentTDist) fit.getDistribution();
        print("estimated nu", estimate.getNu());
        print("estimated mu", estimate.getMu());
        print("estimated sig", estimate.getSig());
        // end::usage[]
    }

    private static void print(final String name, final double value) {
        System.out.println(String.format(Locale.ROOT, "%s = %.6g", name, value));
    }
}
