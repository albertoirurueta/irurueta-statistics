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
import com.irurueta.statistics.LogisticRandomizer;
import com.irurueta.statistics.SelectionCriterion;

import java.util.EnumSet;
import java.util.Locale;
import java.util.Random;

/**
 * Restricts the candidates of a detector and ranks them with every criterion.
 */
public class CandidatesAndCriterionExample {

    public static void main(final String[] args) {
        // tag::usage[]
        final var samples = new double[500];
        new LogisticRandomizer(new Random(3L), 0.0, 1.0).fill(samples);

        final var detector = new ContinuousDistributionDetector();
        detector.add(samples);
        detector.setCandidates(EnumSet.of(DistributionType.NORMAL,
                DistributionType.LAPLACE, DistributionType.LOGISTIC,
                DistributionType.STUDENT_T));

        // the fits are the same, only their order and scores change
        for (final var criterion : SelectionCriterion.values()) {
            detector.setCriterion(criterion);
            System.out.println(criterion);
            for (final var fit : detector.fit()) {
                print("  " + fit.getType(), fit.getScore(criterion));
            }
        }
        // end::usage[]
    }

    private static void print(final String name, final double value) {
        System.out.println(String.format(Locale.ROOT, "%s = %.6g", name, value));
    }
}
