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

/**
 * Result of fitting one statistical distribution to a set of samples: the distribution with the parameters estimated by
 * maximum likelihood, and the values telling how well it fits those samples.
 * <p>
 * For every score, the lower its value, the better the distribution fits the samples. Scores can only be compared
 * between fits of the same samples: likelihoods, and hence the information criteria, depend on the number of samples
 * and on their values.
 * <p>
 * The values of a fit never change. The distribution returned by {@link #getDistribution()} is however the instance
 * held by this fit, and distributions are mutable: modifying it does not update the likelihood, the distance or the
 * scores, so copy it before changing its parameters.
 *
 * @param <D> type of the fitted distribution.
 */
public final class DistributionFit<D> {

    /**
     * Type of the fitted distribution.
     */
    private final DistributionType type;

    /**
     * Fitted distribution.
     */
    private final D distribution;

    /**
     * Number of samples the distribution has been fitted to.
     */
    private final long sampleCount;

    /**
     * Natural logarithm of the likelihood of the samples.
     */
    private final double logLikelihood;

    /**
     * Kolmogorov-Smirnov distance between the samples and the distribution.
     */
    private final double kolmogorovSmirnovDistance;

    /**
     * Constructor.
     *
     * @param type                      type of the fitted distribution, not {@code null}.
     * @param distribution              fitted distribution, not {@code null}. It is not copied.
     * @param sampleCount               number of samples the distribution has been fitted to.
     * @param logLikelihood             natural logarithm of the likelihood of the samples.
     * @param kolmogorovSmirnovDistance Kolmogorov-Smirnov distance between the samples and the distribution.
     */
    DistributionFit(final DistributionType type, final D distribution, final long sampleCount,
                    final double logLikelihood, final double kolmogorovSmirnovDistance) {
        this.type = type;
        this.distribution = distribution;
        this.sampleCount = sampleCount;
        this.logLikelihood = logLikelihood;
        this.kolmogorovSmirnovDistance = kolmogorovSmirnovDistance;
    }

    /**
     * Gets the type of the fitted distribution.
     *
     * @return type of the distribution.
     */
    public DistributionType getType() {
        return type;
    }

    /**
     * Gets the fitted distribution, holding the estimated parameters.
     *
     * @return the distribution held by this fit, not a copy.
     */
    public D getDistribution() {
        return distribution;
    }

    /**
     * Gets the number of samples the distribution has been fitted to.
     *
     * @return number of samples.
     */
    public long getSampleCount() {
        return sampleCount;
    }

    /**
     * Gets the natural logarithm of the likelihood of the samples for the fitted distribution.
     *
     * @return log likelihood.
     */
    public double getLogLikelihood() {
        return logLikelihood;
    }

    /**
     * Gets the Kolmogorov-Smirnov distance, the largest difference between the empirical cumulative distribution of the
     * samples and that of the fitted distribution.
     *
     * @return Kolmogorov-Smirnov distance.
     */
    public double getKolmogorovSmirnovDistance() {
        return kolmogorovSmirnovDistance;
    }

    /**
     * Gets the Bayesian information criterion, {@code k ln n - 2 ln L}, for {@code k} parameters, {@code n} samples and
     * likelihood {@code L}.
     * <p>
     * It can only be compared between fits of the same samples.
     *
     * @return Bayesian information criterion.
     */
    public double getBic() {
        return type.getParameterCount() * Math.log(sampleCount) - 2.0 * logLikelihood;
    }

    /**
     * Gets the Akaike information criterion, {@code 2k - 2 ln L}, for {@code k} parameters and likelihood {@code L}.
     * <p>
     * It can only be compared between fits of the same samples.
     *
     * @return Akaike information criterion.
     */
    public double getAic() {
        return 2.0 * type.getParameterCount() - 2.0 * logLikelihood;
    }

    /**
     * Gets the Akaike information criterion corrected for small sample sizes,
     * {@code AIC + 2k(k + 1) / (n - k - 1)}, for {@code k} parameters and {@code n} samples.
     * <p>
     * It can only be compared between fits of the same samples.
     *
     * @return corrected Akaike information criterion, or positive infinity if {@code n <= k + 1}, when the correction
     * is not defined.
     */
    public double getAicc() {
        final var k = type.getParameterCount();
        final var degreesOfFreedom = sampleCount - k - 1;
        if (degreesOfFreedom <= 0) {
            return Double.POSITIVE_INFINITY;
        }
        return getAic() + 2.0 * k * (k + 1) / degreesOfFreedom;
    }

    /**
     * Gets the score of this fit according to provided criterion. The lower the score, the better the fit.
     * <p>
     * Scores can only be compared between fits of the same samples, and obtained with the same criterion.
     *
     * @param criterion criterion used to score the fit.
     * @return the value of {@link #getBic()}, {@link #getAic()}, {@link #getAicc()} or
     * {@link #getKolmogorovSmirnovDistance()}, depending on the criterion.
     * @throws NullPointerException if {@code criterion} is {@code null}.
     */
    public double getScore(final SelectionCriterion criterion) {
        return switch (criterion) {
            case BIC -> getBic();
            case AIC -> getAic();
            case AICC -> getAicc();
            case KOLMOGOROV_SMIRNOV -> getKolmogorovSmirnovDistance();
        };
    }
}
