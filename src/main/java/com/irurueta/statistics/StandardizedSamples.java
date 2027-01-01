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
package com.irurueta.statistics;

import java.util.Optional;
import java.util.function.DoubleUnaryOperator;

/**
 * Samples shifted by their median and divided by their interquartile range, or by their standard deviation when that
 * range is zero, so that minimizations do not depend on the location and scale of the data.
 */
final class StandardizedSamples {

    /**
     * Probability of the lower quartile.
     */
    private static final double LOWER_QUARTILE = 0.25;

    /**
     * Probability of the upper quartile.
     */
    private static final double UPPER_QUARTILE = 0.75;

    /**
     * Value subtracted from the samples.
     */
    private final double center;

    /**
     * Value dividing the shifted samples.
     */
    private final double scale;

    /**
     * Standardized values of the points.
     */
    private final double[] values;

    /**
     * Fraction of the samples held by each point.
     */
    private final double[] fractions;

    /**
     * Constructor.
     *
     * @param center    value subtracted from the samples.
     * @param scale     value dividing the shifted samples.
     * @param values    standardized values of the points.
     * @param fractions fraction of the samples held by each point.
     */
    private StandardizedSamples(final double center, final double scale, final double[] values,
            final double[] fractions) {
        this.center = center;
        this.scale = scale;
        this.values = values;
        this.fractions = fractions;
    }

    /**
     * Standardizes some samples.
     *
     * @param samples summary of the samples.
     * @return standardized samples, or empty if there are no samples, all of them are equal or their spread cannot be
     * represented.
     */
    static Optional<StandardizedSamples> of(final SampleSummary samples) {
        if (samples.getCount() == 0 || samples.min() == samples.max()) {
            return Optional.empty();
        }

        final var center = samples.median();
        var scale = samples.quantile(UPPER_QUARTILE) - samples.quantile(LOWER_QUARTILE);
        if (scale == 0.0) {
            scale = Math.sqrt(samples.variance());
        }
        if (!(scale > 0.0 && Double.isFinite(scale))) {
            return Optional.empty();
        }

        final var values = new double[samples.size()];
        final var fractions = new double[values.length];
        final var count = (double) samples.getCount();
        for (var i = 0; i < values.length; i++) {
            values[i] = (samples.value(i) - center) / scale;
            if (!Double.isFinite(values[i])) {
                return Optional.empty();
            }
            fractions[i] = samples.weight(i) / count;
        }
        return Optional.of(new StandardizedSamples(center, scale, values, fractions));
    }

    /**
     * Converts a standardized location into the units of the samples.
     *
     * @param location standardized location.
     * @return location.
     */
    double location(final double location) {
        return center + scale * location;
    }

    /**
     * Converts a standardized scale into the units of the samples.
     *
     * @param width standardized scale.
     * @return scale.
     */
    double scale(final double width) {
        return scale * width;
    }

    /**
     * Computes the mean over all samples of a function of their standardized values.
     *
     * @param f function, evaluated once for every point.
     * @return mean of the values of the function.
     */
    double mean(final DoubleUnaryOperator f) {
        var result = 0.0;
        for (var i = 0; i < values.length; i++) {
            result += fractions[i] * f.applyAsDouble(values[i]);
        }
        return result;
    }
}
