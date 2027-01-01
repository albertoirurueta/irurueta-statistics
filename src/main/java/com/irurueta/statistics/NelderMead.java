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

import java.util.function.ToDoubleFunction;

/**
 * Minimizes a multidimensional function without derivatives using the downhill simplex method of Nelder and Mead.
 * <p>
 * See Numerical Recipes (3rd Edition), section 10.5. Unlike the book, a small spread of the values of the function is
 * not enough to stop: the simplex must also be small, since vertices placed symmetrically around a minimum have equal
 * values while still being far from it.
 * </p>
 */
final class NelderMead {

    /**
     * Maximum number of function evaluations of each of the two searches.
     */
    private static final int MAX_EVALUATIONS = 20000;

    /**
     * Relative spread of the function values below which a small simplex has converged.
     */
    private static final double VALUE_TOLERANCE = 1e-12;

    /**
     * Relative size below which a simplex is small.
     */
    private static final double SIZE_TOLERANCE = 1e-8;

    /**
     * Relative size below which a simplex cannot be reduced further, whatever the spread of its values is.
     */
    private static final double COLLAPSE_TOLERANCE = 1e-14;

    /**
     * Value preventing a division by zero when computing the relative spread of the values.
     */
    private static final double TINY = 1e-10;

    /**
     * Factor reflecting the worst vertex through the centroid of the other ones.
     */
    private static final double REFLECTION = -1.0;

    /**
     * Factor moving a reflected vertex further away from the centroid.
     */
    private static final double EXPANSION = 2.0;

    /**
     * Factor moving a vertex towards the centroid, or towards the best vertex when the simplex shrinks.
     */
    private static final double CONTRACTION = 0.5;

    /**
     * Function being minimized.
     */
    private final ToDoubleFunction<double[]> f;

    /**
     * Initial displacement along each dimension.
     */
    private final double[] step;

    /**
     * Vertices of the simplex.
     */
    private final double[][] vertices;

    /**
     * Value of the function at each vertex.
     */
    private final double[] values;

    /**
     * Number of evaluations of the function made by this search.
     */
    private int evaluations;

    /**
     * Index of the vertex with the lowest value.
     */
    private int best;

    /**
     * Index of the vertex with the highest value.
     */
    private int worst;

    /**
     * Index of the vertex with the second highest value.
     */
    private int secondWorst;

    /**
     * Creates the initial simplex, made of the starting point and one point displaced along each dimension.
     *
     * @param f     function being minimized.
     * @param start starting point.
     * @param step  initial displacement along each dimension.
     */
    private NelderMead(final ToDoubleFunction<double[]> f, final double[] start, final double[] step) {
        this.f = f;
        this.step = step.clone();
        final var dimensions = start.length;
        vertices = new double[dimensions + 1][];
        values = new double[dimensions + 1];
        for (var i = 0; i <= dimensions; i++) {
            vertices[i] = start.clone();
            if (i > 0) {
                vertices[i][i - 1] += step[i - 1];
            }
            values[i] = evaluate(vertices[i]);
        }
    }

    /**
     * Searches a local minimum of a function, restarting the search once from the solution found to escape from a
     * simplex that has degenerated.
     *
     * @param f     function to be minimized, which must not modify its argument. NaN and positive infinity, which can
     *              be used to mark unfeasible points, are considered worse than any other value.
     * @param start starting point.
     * @param step  initial displacement along each dimension, setting the scale of the search.
     * @return point where the minimum has been found.
     * @throws IllegalArgumentException       if start is empty, step has a different length, any coordinate is not
     *                                        finite or any displacement is zero.
     * @throws MaxIterationsExceededException if the method does not converge, for instance because no feasible point
     *                                        is found.
     */
    static double[] minimize(final ToDoubleFunction<double[]> f, final double[] start, final double[] step)
            throws MaxIterationsExceededException {
        if (start.length == 0 || start.length != step.length) {
            throw new IllegalArgumentException("start and step must have the same non zero length");
        }
        for (var i = 0; i < start.length; i++) {
            DistributionValidator.requireFinite(start[i], "start");
            if (DistributionValidator.requireFinite(step[i], "step") == 0.0) {
                throw new IllegalArgumentException("step must not be 0.0");
            }
        }

        final var solution = new NelderMead(f, start, step).search();
        return new NelderMead(f, solution, step).search();
    }

    /**
     * Transforms the simplex until it converges.
     *
     * @return the best vertex.
     * @throws MaxIterationsExceededException if the method does not converge.
     */
    private double[] search() throws MaxIterationsExceededException {
        while (true) {
            rank();
            if (hasConverged()) {
                return vertices[best].clone();
            }
            if (evaluations >= MAX_EVALUATIONS) {
                throw new MaxIterationsExceededException("minimization did not converge");
            }
            transform();
        }
    }

    /**
     * Finds the best, worst and second worst vertices.
     */
    private void rank() {
        best = 0;
        worst = values[0] > values[1] ? 0 : 1;
        secondWorst = 1 - worst;
        for (var i = 0; i < values.length; i++) {
            if (values[i] <= values[best]) {
                best = i;
            }
            if (values[i] > values[worst]) {
                secondWorst = worst;
                worst = i;
            } else if (values[i] > values[secondWorst] && i != worst) {
                secondWorst = i;
            }
        }
    }

    /**
     * Indicates whether the search is finished, which requires a feasible best vertex.
     *
     * @return true if the simplex has converged.
     */
    private boolean hasConverged() {
        final var low = values[best];
        if (low == Double.POSITIVE_INFINITY) {
            return false;
        }
        final var size = size();
        if (size <= COLLAPSE_TOLERANCE) {
            return true;
        }
        final var high = values[worst];
        final var spread = 2.0 * Math.abs(high - low) / (Math.abs(high) + Math.abs(low) + TINY);
        return size <= SIZE_TOLERANCE && spread <= VALUE_TOLERANCE;
    }

    /**
     * Computes the size of the simplex relative to the magnitude of the best vertex and the initial displacements.
     *
     * @return largest relative distance along any dimension between the best vertex and any other one.
     */
    private double size() {
        var size = 0.0;
        for (final var vertex : vertices) {
            for (var j = 0; j < step.length; j++) {
                final var scale = Math.abs(vertices[best][j]) + Math.abs(step[j]);
                size = Math.max(size, Math.abs(vertex[j] - vertices[best][j]) / scale);
            }
        }
        return size;
    }

    /**
     * Makes one step of the method: a reflection, possibly followed by an expansion, a contraction or a shrinkage.
     */
    private void transform() {
        final var reflected = moveWorst(REFLECTION);
        if (reflected >= values[secondWorst]) {
            final var previous = values[worst];
            if (moveWorst(CONTRACTION) >= previous) {
                shrink();
            }
        } else if (reflected <= values[best]) {
            moveWorst(EXPANSION);
        }
    }

    /**
     * Moves the worst vertex along the line joining it with the centroid of the other ones, keeping the new point only
     * if it improves the value.
     *
     * @param factor position of the new point, as a multiple of the offset of the worst vertex from the centroid.
     * @return value of the function at the new point.
     */
    private double moveWorst(final double factor) {
        final var point = new double[step.length];
        for (var j = 0; j < point.length; j++) {
            var sum = 0.0;
            for (var i = 0; i < vertices.length; i++) {
                if (i != worst) {
                    sum += vertices[i][j];
                }
            }
            final var centroid = sum / point.length;
            point[j] = centroid + factor * (vertices[worst][j] - centroid);
        }

        final var value = evaluate(point);
        if (value < values[worst]) {
            vertices[worst] = point;
            values[worst] = value;
        }
        return value;
    }

    /**
     * Contracts every vertex towards the best one.
     */
    private void shrink() {
        for (var i = 0; i < vertices.length; i++) {
            if (i != best) {
                for (var j = 0; j < step.length; j++) {
                    vertices[i][j] = vertices[best][j] + CONTRACTION * (vertices[i][j] - vertices[best][j]);
                }
                values[i] = evaluate(vertices[i]);
            }
        }
    }

    /**
     * Evaluates the function, replacing undefined values by positive infinity.
     *
     * @param point point where the function is evaluated.
     * @return value of the function.
     */
    private double evaluate(final double[] point) {
        evaluations++;
        final var value = f.applyAsDouble(point);
        return Double.isNaN(value) ? Double.POSITIVE_INFINITY : value;
    }
}
