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

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Detects which statistical distribution fits a set of samples best. For every candidate distribution, its parameters
 * are estimated by maximum likelihood, and the resulting fits are ranked according to a {@link SelectionCriterion}.
 * <p>
 * Use {@link ContinuousDistributionDetector} for {@code double} samples and {@link DiscreteDistributionDetector} for
 * {@code int} samples. Densities and probability masses are never compared, so each detector only tests the
 * distributions of its kind.
 *
 * <h2>Providing samples</h2>
 * Samples can be added one by one, as a whole array or block by block, in any combination: the same samples in the
 * same order always give the same results. Results can be requested at any time, and more samples can be added
 * afterwards.
 *
 * <h2>Memory and accuracy</h2>
 * Memory does not depend on the number of samples: only a summary of them is kept, holding the distinct values and
 * the number of times each one appears. The summary is exact while the number of distinct values does not exceed its
 * capacity (16384 by default). Above that, neighbouring values are merged into their weighted mean, less so towards
 * both tails, while the minimum and the maximum are always kept exactly. From then on {@link #isExact()} returns false,
 * and estimates, likelihoods, scores and distances are approximations. Every merged point keeps the mean, the variance
 * and the range of its samples, which keeps likelihoods comparable between distributions. The capacity is at least
 * {@link #MIN_CAPACITY}.
 *
 * <h2>Candidates that are left out</h2>
 * A candidate is not included in the results when it cannot be fitted to the samples:
 * <ul>
 * <li>there are not more samples than parameters of the distribution;</li>
 * <li>some sample is outside the support of the distribution (for instance, negative samples for the exponential
 * distribution, or samples not strictly between 0 and 1 for the beta distribution);</li>
 * <li>the samples are degenerate (for instance, all equal for a distribution with a scale parameter);</li>
 * <li>there is no finite maximum of the likelihood (for instance, binomial samples whose variance is not smaller than
 * their mean, or Cauchy samples at least half of which are equal);</li>
 * <li>an iterative method does not converge; or</li>
 * <li>the likelihood or the Kolmogorov-Smirnov distance of the estimated distribution is not finite.</li>
 * </ul>
 * Some estimates are restricted to a range: the degrees of freedom of Student's t distribution to at most 1e6, with a
 * lower bound of at least 0.1 that grows for small or repeated samples, so that the likelihood stays bounded; both
 * degrees of freedom of the F distribution to [0.01, 1e6]; and the parameters of the beta distribution to
 * (1e-8, 1e8).
 *
 * <h2>Interpreting the results</h2>
 * The first fit is the best one among the candidates, which does not imply that it is a good one. No p-value is
 * reported, since that of the Kolmogorov-Smirnov test is not valid when the parameters have been estimated from the
 * same samples. With few samples, several distributions usually explain them similarly well. Fits with equal scores are
 * sorted by their number of parameters, fewest first, and then by the order of {@link DistributionType}.
 *
 * <h2>Thread safety</h2>
 * Instances are not thread safe, not even for concurrent calls to methods that only read results, because reading
 * updates internal caches.
 *
 * @param <D> type of the detected distributions.
 */
public abstract class DistributionDetector<D> {

    /**
     * Smallest capacity of a detector. With fewer points, merged samples are too coarse for the likelihoods of
     * similar distributions to be compared reliably.
     */
    public static final int MIN_CAPACITY = 1000;

    /**
     * Order of the fits having the same score: fewer parameters first, then the order of the types.
     */
    private static final Comparator<DistributionType> TIE_ORDER =
            Comparator.comparingInt(DistributionType::getParameterCount).thenComparing(Comparator.naturalOrder());

    /**
     * Indicates whether this detector handles discrete distributions.
     */
    private final boolean discrete;

    /**
     * Maximum number of points of the summary.
     */
    private final int capacity;

    /**
     * Summary of the samples.
     */
    private SampleSummary summary;

    /**
     * Criterion used to rank the fits.
     */
    private SelectionCriterion criterion = SelectionCriterion.BIC;

    /**
     * Types of the distributions to be tested.
     */
    private Set<DistributionType> candidates;

    /**
     * Constructor.
     *
     * @param discrete true to detect discrete distributions, false to detect continuous ones.
     * @param capacity maximum number of points of the summary of the samples, already checked with
     *                 {@link #requireCapacity(int)}.
     */
    DistributionDetector(final boolean discrete, final int capacity) {
        this.discrete = discrete;
        this.capacity = capacity;
        summary = new SampleSummary(capacity);
        candidates = EnumSet.noneOf(DistributionType.class);
        for (final var type : DistributionType.values()) {
            if (type.isDiscrete() == discrete) {
                candidates.add(type);
            }
        }
    }

    /**
     * Gets the number of samples added since this instance was created or last reset.
     *
     * @return number of samples.
     */
    public long getSampleCount() {
        return summary.getCount();
    }

    /**
     * Indicates whether results are computed from the exact samples.
     *
     * @return false once different values have been merged to keep memory bounded, so that results are approximate,
     * true otherwise.
     */
    public boolean isExact() {
        return summary.isExact();
    }

    /**
     * Removes all samples. The criterion and the candidates are kept.
     */
    public void reset() {
        summary = new SampleSummary(capacity);
    }

    /**
     * Gets the criterion used to rank the fits.
     *
     * @return criterion, {@link SelectionCriterion#BIC} by default.
     */
    public SelectionCriterion getCriterion() {
        return criterion;
    }

    /**
     * Sets the criterion used to rank the fits.
     *
     * @param criterion criterion.
     * @throws NullPointerException if {@code criterion} is {@code null}.
     */
    public void setCriterion(final SelectionCriterion criterion) {
        this.criterion = Objects.requireNonNull(criterion);
    }

    /**
     * Gets the types of the distributions tested by {@link #fit()} and {@link #detect()}.
     *
     * @return an unmodifiable copy of the candidates, by default all the types of the kind of this detector.
     */
    public Set<DistributionType> getCandidates() {
        return Collections.unmodifiableSet(EnumSet.copyOf(candidates));
    }

    /**
     * Sets the types of the distributions tested by {@link #fit()} and {@link #detect()}. The set is copied.
     *
     * @param candidates types to be tested, all of them of the kind (continuous or discrete) of this detector.
     * @throws NullPointerException     if {@code candidates} or any of its elements is {@code null}.
     * @throws IllegalArgumentException if the set is empty or contains a type of the other kind (this instance is left
     *                                  unmodified).
     */
    public void setCandidates(final Set<DistributionType> candidates) {
        if (candidates.isEmpty()) {
            throw new IllegalArgumentException("candidates must not be empty");
        }
        final var copy = EnumSet.noneOf(DistributionType.class);
        for (final var type : candidates) {
            requireSameKind(type);
            copy.add(type);
        }
        this.candidates = copy;
    }

    /**
     * Fits all the candidate distributions to the samples and ranks them according to the criterion.
     *
     * @return the fits of the candidates that can be fitted, best first. It is an unmodifiable list, which is empty if
     * no candidate can be fitted, for instance when there are no samples. Every call returns new distribution
     * instances.
     */
    public List<DistributionFit<D>> fit() {
        final var fits = new ArrayList<DistributionFit<D>>();
        for (final var type : candidates) {
            fit(type).ifPresent(fits::add);
        }
        final Comparator<DistributionFit<D>> byScore = Comparator.comparingDouble(f -> f.getScore(criterion));
        fits.sort(byScore.thenComparing(DistributionFit::getType, TIE_ORDER));
        return Collections.unmodifiableList(fits);
    }

    /**
     * Fits one distribution to the samples, that is, estimates its parameters. The distribution does not need to be one
     * of the candidates.
     *
     * @param type type of the distribution, of the kind (continuous or discrete) of this detector.
     * @return the fit, or empty if the distribution cannot be fitted to the samples.
     * @throws NullPointerException     if {@code type} is {@code null}.
     * @throws IllegalArgumentException if the type is not of the kind of this detector.
     */
    public Optional<DistributionFit<D>> fit(final DistributionType type) {
        requireSameKind(type);
        if (summary.getCount() <= type.getParameterCount()) {
            return Optional.empty();
        }
        return fitWith(createEstimator(type));
    }

    /**
     * Detects the candidate distribution that fits the samples best according to the criterion.
     *
     * @return the best fit, or empty if no candidate can be fitted to the samples.
     */
    public Optional<DistributionFit<D>> detect() {
        return fit().stream().findFirst();
    }

    /**
     * Creates the estimator of a distribution.
     *
     * @param type type of the distribution, of the kind of this detector.
     * @return the estimator.
     */
    abstract DistributionEstimator<? extends D> createEstimator(DistributionType type);

    /**
     * Computes the Kolmogorov-Smirnov distance, the largest difference between the cumulative distribution function of
     * a distribution and the empirical one of the samples.
     *
     * @param <T>          type of the distribution.
     * @param samples      summary of the samples, not empty.
     * @param estimator    estimator evaluating the distribution.
     * @param distribution distribution to be compared with the samples.
     * @return the distance.
     * @throws MaxIterationsExceededException if the cumulative distribution function cannot be computed.
     */
    abstract <T> double distance(SampleSummary samples, DistributionEstimator<T> estimator, T distribution)
            throws MaxIterationsExceededException;

    /**
     * Checks the capacity of a detector.
     *
     * @param capacity capacity to be checked.
     * @return the capacity.
     * @throws IllegalArgumentException if capacity is lower than {@link #MIN_CAPACITY}.
     */
    static int requireCapacity(final int capacity) {
        if (capacity < MIN_CAPACITY) {
            throw new IllegalArgumentException("capacity must be at least " + MIN_CAPACITY);
        }
        return capacity;
    }

    /**
     * Adds a sample to the summary.
     *
     * @param value sample, which must be finite.
     */
    void addValue(final double value) {
        summary.add(value);
    }

    /**
     * Fits the distribution of an estimator to the samples.
     *
     * @param <T>       type of the distribution.
     * @param estimator estimator of the distribution.
     * @return the fit, or empty if the distribution cannot be fitted to the samples.
     */
    private <T extends D> Optional<DistributionFit<D>> fitWith(final DistributionEstimator<T> estimator) {
        try {
            final var estimate = estimator.estimate(summary);
            if (estimate.isEmpty()) {
                return Optional.empty();
            }

            final var distribution = estimate.get();
            final var logLikelihood = summary.sum(x -> estimator.logP(x, distribution));
            if (!Double.isFinite(logLikelihood)) {
                return Optional.empty();
            }

            final var distance = distance(summary, estimator, distribution);
            return Double.isFinite(distance)
                    ? Optional.of(new DistributionFit<>(estimator.getType(), distribution, summary.getCount(),
                    logLikelihood, distance))
                    : Optional.empty();
        } catch (final MaxIterationsExceededException e) {
            // a distribution that cannot be computed is left out
            return Optional.empty();
        }
    }

    /**
     * Checks that a type of distribution can be handled by this detector.
     *
     * @param type type of distribution.
     * @throws NullPointerException     if {@code type} is {@code null}.
     * @throws IllegalArgumentException if the type is not of the kind of this detector.
     */
    private void requireSameKind(final DistributionType type) {
        if (type.isDiscrete() != discrete) {
            throw new IllegalArgumentException(type + " is not " + (discrete ? "discrete" : "continuous"));
        }
    }
}
