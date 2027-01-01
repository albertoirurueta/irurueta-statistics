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
import com.irurueta.statistics.GaussianRandomizer;

import java.util.Locale;
import java.util.Random;

/**
 * Adds samples to a detector one by one, as arrays and as blocks, past the capacity of its summary.
 */
public class StreamingDetectionExample {

    public static void main(final String[] args) {
        // tag::usage[]
        final var randomizer =
                new GaussianRandomizer(new Random(1L), 5.0, 2.0);
        final var detector = new ContinuousDistributionDetector();

        // one value at a time
        for (var i = 0; i < 100; i++) {
            detector.add(randomizer.nextDouble());
        }
        // a whole array
        final var block = new double[10000];
        randomizer.fill(block);
        detector.add(block);
        printState(detector);

        // part of an array, block after block
        for (var i = 0; i < 20; i++) {
            randomizer.fill(block);
            detector.add(block, 0, 5000);
        }
        printState(detector);

        final var best = detector.detect().orElseThrow();
        System.out.println("best type = " + best.getType());
        // end::usage[]
    }

    private static void printState(
            final ContinuousDistributionDetector detector) {
        System.out.println(String.format(Locale.ROOT,
                "samples = %d, exact = %b",
                detector.getSampleCount(), detector.isExact()));
    }
}
