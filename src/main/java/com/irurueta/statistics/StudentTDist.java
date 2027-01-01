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
 * Student's t distribution with {@code nu} degrees of freedom, location {@code mu} and scale {@code sig}, having
 * density {@code p(x) = G((nu + 1) / 2) / (G(nu / 2) * sqrt(nu * pi) * sig) * (1 + t^2 / nu)^(-(nu + 1) / 2)},
 * where {@code t = (x - mu) / sig} and {@code G} is the gamma function. Its support is all real values.
 * This class is based in code of Numerical Recipes 3rd ed. section 6.14.3.
 * <p>
 * The c.d.f. and its inverse are computed with the incomplete beta function. Beyond {@value #LARGE_NU} degrees of
 * freedom the incomplete beta function loses precision, so Hill's normalizing expansion (ACM algorithm 395) is used
 * instead.
 * </p>
 * <p>
 * Instances are serializable and can be deep copied following the contract of {@link Copyable}.
 * </p>
 */
public final class StudentTDist implements ContinuousDistribution, Copyable<StudentTDist> {
    /**
     * Smallest degrees of freedom supported. The incomplete beta function underflows for smaller values, and the
     * distribution could not be evaluated.
     */
    public static final double MIN_NU = 1.0e-300;

    /**
     * Version of the serialized form of this class.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Name of the degrees of freedom parameter used in error messages.
     */
    private static final String NU_NAME = "nu";

    /**
     * Name of the location parameter used in error messages.
     */
    private static final String MU_NAME = "mu";

    /**
     * Name of the scale parameter used in error messages.
     */
    private static final String SIG_NAME = "sig";

    /**
     * Degrees of freedom above which Hill's expansion replaces the incomplete beta function.
     */
    private static final double LARGE_NU = 1e4;

    /**
     * Value of {@code |t| / sqrt(nu)} above which the tail is given by the first term of its series.
     */
    private static final double FAR_TAIL = 1e10;

    /**
     * Value of {@code t^2 / nu} below which {@code log1p(t^2 / nu)} equals its argument.
     */
    private static final double TINY_RATIO = 1e-20;

    /**
     * Normal deviate beyond which the tail probability is below the smallest double.
     */
    private static final double MAX_DEVIATE = 100.0;

    /**
     * Value of {@code nu / 2} above which the ratio of gamma functions is computed with its asymptotic series.
     */
    private static final double GAMMA_SERIES_THRESHOLD = 100.0;

    /**
     * Coefficient of {@code 1 / z} in the series of {@code ln G(z + 1/2) - ln G(z) - ln(z) / 2}.
     */
    private static final double SERIES_C1 = -1.0 / 8.0;

    /**
     * Coefficient of {@code 1 / z^3} in the series of the logarithm of the ratio of gamma functions.
     */
    private static final double SERIES_C3 = 1.0 / 192.0;

    /**
     * Coefficient of {@code 1 / z^5} in the series of the logarithm of the ratio of gamma functions.
     */
    private static final double SERIES_C5 = -1.0 / 640.0;

    /**
     * Offset of the degrees of freedom in Hill's expansion.
     */
    private static final double HILL_OFFSET = 0.5;

    /**
     * Factor of the squared offset degrees of freedom in Hill's expansion.
     */
    private static final double HILL_B = 48.0;

    /**
     * Coefficient of {@code z^3} in the first order term of Hill's expansion.
     */
    private static final double HILL_THREE = 3.0;

    /**
     * Coefficient of {@code z^6} in the second order term of Hill's expansion.
     */
    private static final double HILL_C6 = 0.4;

    /**
     * Coefficient of {@code z^4} in the second order term of Hill's expansion.
     */
    private static final double HILL_C4 = 3.3;

    /**
     * Coefficient of {@code z^2} in the second order term of Hill's expansion.
     */
    private static final double HILL_C2 = 24.0;

    /**
     * Independent coefficient of the second order term of Hill's expansion.
     */
    private static final double HILL_C0 = 85.5;

    /**
     * Coefficient of {@code z^4} in the denominator of the second order term of Hill's expansion.
     */
    private static final double HILL_D4 = 0.8;

    /**
     * Constant of the denominator of the second order term of Hill's expansion.
     */
    private static final double HILL_D0 = 100.0;

    /**
     * Number of fixed point iterations to invert Hill's expansion.
     */
    private static final int HILL_INVERSE_ITERATIONS = 4;

    /**
     * Square root of 2.
     */
    private static final double SQRT2 = Math.sqrt(2.0);

    /**
     * Degrees of freedom.
     */
    private double nu;

    /**
     * Location (median and mode) of the distribution.
     */
    private double mu;

    /**
     * Scale of the distribution.
     */
    private double sig;

    /**
     * Constructor with degrees of freedom, location and scale.
     *
     * @param nu  degrees of freedom, must be finite and not smaller than {@link #MIN_NU}.
     * @param mu  location of the distribution, must be finite.
     * @param sig scale of the distribution, must be finite and greater than zero.
     * @throws IllegalArgumentException if any parameter is not valid.
     */
    public StudentTDist(final double nu, final double mu, final double sig) {
        this.nu = requireNu(nu);
        this.mu = DistributionValidator.requireFinite(mu, MU_NAME);
        this.sig = DistributionValidator.requirePositive(sig, SIG_NAME);
    }

    /**
     * Copy constructor.
     *
     * @param other instance to copy from.
     * @throws NullPointerException if {@code other} is {@code null}.
     */
    public StudentTDist(final StudentTDist other) {
        nu = other.nu;
        mu = other.mu;
        sig = other.sig;
    }

    /**
     * Gets the degrees of freedom of this distribution.
     *
     * @return degrees of freedom of this distribution.
     */
    public double getNu() {
        return nu;
    }

    /**
     * Sets the degrees of freedom of this distribution.
     *
     * @param nu degrees of freedom of the distribution, must be finite and not smaller than {@link #MIN_NU}.
     * @throws IllegalArgumentException if {@code nu} is not finite or is smaller than {@link #MIN_NU} (this instance is left
     *                                  unmodified).
     */
    public void setNu(final double nu) {
        this.nu = requireNu(nu);
    }

    /**
     * Gets the location of this distribution.
     *
     * @return location of this distribution.
     */
    public double getMu() {
        return mu;
    }

    /**
     * Sets the location of this distribution.
     *
     * @param mu location of the distribution, must be finite.
     * @throws IllegalArgumentException if {@code mu} is not finite (this instance is left
     *                                  unmodified).
     */
    public void setMu(final double mu) {
        this.mu = DistributionValidator.requireFinite(mu, MU_NAME);
    }

    /**
     * Gets the scale of this distribution.
     *
     * @return scale of this distribution.
     */
    public double getSig() {
        return sig;
    }

    /**
     * Sets the scale of this distribution.
     *
     * @param sig scale of the distribution, must be finite and greater than zero.
     * @throws IllegalArgumentException if {@code sig} is not finite and greater than zero (this instance is left
     *                                  unmodified).
     */
    public void setSig(final double sig) {
        this.sig = DistributionValidator.requirePositive(sig, SIG_NAME);
    }

    /**
     * Evaluates the probability density function (p.d.f.) of a Student's t distribution.
     *
     * @param x   value where the p.d.f. is evaluated.
     * @param nu  degrees of freedom, must be finite and not smaller than {@link #MIN_NU}.
     * @param mu  location of the distribution, must be finite.
     * @param sig scale of the distribution, must be finite and greater than zero.
     * @return density at {@code x}, 0 at infinity, or {@code NaN} if {@code x} is {@code NaN}.
     * @throws IllegalArgumentException if any parameter is not valid.
     */
    public static double p(final double x, final double nu, final double mu, final double sig) {
        checkParameters(nu, mu, sig);

        final var t = (x - mu) / sig;
        return Math.exp(logNormalization(nu) - 0.5 * (nu + 1.0) * log1pRatio(Math.abs(t), nu) - Math.log(sig));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double p(final double x) {
        return p(x, nu, mu, sig);
    }

    /**
     * Evaluates the cumulative distribution function (c.d.f.) of a Student's t distribution. With
     * {@code t = (x - mu) / sig}, the tail beyond {@code |t|} is {@code I_{nu / (nu + t^2)}(nu / 2, 1 / 2) / 2}, where
     * {@code I} is the incomplete beta function. Near the center, where {@code t^2 < min(nu, 1)}, the equivalent form
     * {@code 0.5 - I_{t^2 / (nu + t^2)}(1 / 2, nu / 2) / 2} is used to keep precision.
     *
     * @param x   value where the c.d.f. is evaluated.
     * @param nu  degrees of freedom, must be finite and not smaller than {@link #MIN_NU}.
     * @param mu  location of the distribution, must be finite.
     * @param sig scale of the distribution, must be finite and greater than zero.
     * @return probability of being lower than or equal to {@code x}, or {@code NaN} if {@code x} is {@code NaN}.
     * @throws IllegalArgumentException       if any parameter is not valid.
     * @throws MaxIterationsExceededException if convergence cannot be reached.
     */
    public static double cdf(final double x, final double nu, final double mu, final double sig)
            throws MaxIterationsExceededException {
        checkParameters(nu, mu, sig);

        final var t = (x - mu) / sig;
        if (Double.isNaN(t)) {
            return Double.NaN;
        }

        final var tail = tail(Math.abs(t), nu);
        return t > 0.0 ? 1.0 - tail : tail;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double cdf(final double x) throws MaxIterationsExceededException {
        return cdf(x, nu, mu, sig);
    }

    /**
     * Evaluates the inverse cumulative distribution function of a Student's t distribution.
     * <p>
     * Values beyond the range of a double are returned as infinity.
     * </p>
     *
     * @param p   probability, between 0 and 1 (both excluded).
     * @param nu  degrees of freedom, must be finite and not smaller than {@link #MIN_NU}.
     * @param mu  location of the distribution, must be finite.
     * @param sig scale of the distribution, must be finite and greater than zero.
     * @return value for which the c.d.f. is equal to {@code p}.
     * @throws IllegalArgumentException       if any argument is not valid.
     * @throws MaxIterationsExceededException if convergence cannot be reached.
     */
    public static double invcdf(final double p, final double nu, final double mu, final double sig)
            throws MaxIterationsExceededException {
        DistributionValidator.requireProbability(p);
        checkParameters(nu, mu, sig);

        if (p == 0.5) {
            return mu;
        }
        final var t = inverseTail(p < 0.5 ? p : 1.0 - p, nu);
        return mu + sig * (p < 0.5 ? -t : t);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double invcdf(final double p) throws MaxIterationsExceededException {
        return invcdf(p, nu, mu, sig);
    }

    /**
     * Gets the mean, which is {@code mu} when {@code nu > 1} and undefined otherwise.
     *
     * @return mean, or {@code NaN} if undefined.
     */
    @Override
    public double getMean() {
        return nu > 1.0 ? mu : Double.NaN;
    }

    /**
     * Gets the variance, which is {@code sig^2 * nu / (nu - 2)} when {@code nu > 2}, infinite when
     * {@code 1 < nu <= 2} and undefined otherwise.
     *
     * @return variance, {@code +Infinity} if divergent, or {@code NaN} if undefined.
     */
    @Override
    public double getVariance() {
        if (nu > 2.0) {
            return sig * sig * (nu / (nu - 2.0));
        }
        return nu > 1.0 ? Double.POSITIVE_INFINITY : Double.NaN;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public StudentTDist copy() {
        return new StudentTDist(this);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void copyFrom(final StudentTDist other) {
        nu = other.nu;
        mu = other.mu;
        sig = other.sig;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void copyTo(final StudentTDist result) {
        result.copyFrom(this);
    }

    /**
     * Checks the degrees of freedom of the distribution.
     *
     * @param nu degrees of freedom.
     * @return provided degrees of freedom.
     * @throws IllegalArgumentException if {@code nu} is not finite or is smaller than {@link #MIN_NU}.
     */
    private static double requireNu(final double nu) {
        DistributionValidator.requirePositive(nu, NU_NAME);
        if (nu < MIN_NU) {
            throw new IllegalArgumentException(NU_NAME + " must not be smaller than " + MIN_NU);
        }
        return nu;
    }

    /**
     * Checks the parameters of the distribution.
     *
     * @param nu  degrees of freedom.
     * @param mu  location.
     * @param sig scale.
     * @throws IllegalArgumentException if any parameter is not valid.
     */
    private static void checkParameters(final double nu, final double mu, final double sig) {
        requireNu(nu);
        DistributionValidator.requireFinite(mu, MU_NAME);
        DistributionValidator.requirePositive(sig, SIG_NAME);
    }

    /**
     * Computes {@code ln G(a + 1/2) - ln G(a)}. For large values of {@code a} the difference of logarithms would
     * cancel, so its asymptotic series is used.
     *
     * @param a argument of the gamma function, greater than zero.
     * @return logarithm of the ratio of gamma functions.
     */
    private static double logGammaRatio(final double a) {
        if (a < GAMMA_SERIES_THRESHOLD) {
            return Gamma.gammln(a + 0.5) - Gamma.gammln(a);
        }
        final var inv = 1.0 / a;
        final var inv2 = inv * inv;
        return 0.5 * Math.log(a) + inv * (SERIES_C1 + inv2 * (SERIES_C3 + inv2 * SERIES_C5));
    }

    /**
     * Computes the logarithm of the normalization factor of the density of the standard distribution.
     *
     * @param nu degrees of freedom.
     * @return logarithm of the normalization factor.
     */
    private static double logNormalization(final double nu) {
        return logGammaRatio(0.5 * nu) - 0.5 * Math.log(nu * Math.PI);
    }

    /**
     * Computes {@code ln(1 + t^2 / nu)} without overflowing.
     *
     * @param t  absolute value of the standardized variable.
     * @param nu degrees of freedom.
     * @return the logarithm.
     */
    private static double log1pRatio(final double t, final double nu) {
        final var r = t / Math.sqrt(nu);
        if (r <= 1.0) {
            return Math.log1p(r * r);
        }
        final var inv = 1.0 / r;
        return 2.0 * Math.log(r) + Math.log1p(inv * inv);
    }

    /**
     * Computes the logarithm of the constant {@code c} such that the tail beyond a very large {@code t} is
     * {@code c * (t / sqrt(nu))^(-nu) / 2}.
     *
     * @param nu degrees of freedom.
     * @return logarithm of {@code 1 / (a * B(a, 1/2))}, where {@code a = nu / 2} and {@code B} is the beta function.
     */
    private static double logFarTailFactor(final double nu) {
        final var a = 0.5 * nu;
        return logGammaRatio(a) - Math.log(a) - Gamma.gammln(0.5);
    }

    /**
     * Computes the probability of the standard distribution of being greater than {@code t}.
     *
     * @param t  value, zero or positive.
     * @param nu degrees of freedom.
     * @return upper tail probability.
     * @throws MaxIterationsExceededException if convergence cannot be reached.
     */
    private static double tail(final double t, final double nu) throws MaxIterationsExceededException {
        if (t == Double.POSITIVE_INFINITY) {
            return 0.0;
        }
        if (t == 0.0) {
            return 0.5;
        }
        if (nu > LARGE_NU) {
            return hillTail(t, nu);
        }

        final var r = t / Math.sqrt(nu);
        if (r > FAR_TAIL) {
            // nu / (nu + t^2) may underflow, while its power to nu / 2 does not
            return 0.5 * Math.exp(logFarTailFactor(nu) - nu * Math.log(r));
        }
        if (t * t < Math.min(nu, 1.0)) {
            final var r2 = r * r;
            return 0.5 - 0.5 * Beta.betai(0.5, 0.5 * nu, r2 / (1.0 + r2));
        }
        return 0.5 * Beta.betai(0.5 * nu, 0.5, 1.0 / (1.0 + r * r));
    }

    /**
     * Computes the value of the standard distribution whose upper tail probability is {@code q}.
     *
     * @param q  upper tail probability, greater than 0 and lower than 0.5.
     * @param nu degrees of freedom.
     * @return value, zero or positive.
     * @throws MaxIterationsExceededException if convergence cannot be reached.
     */
    private static double inverseTail(final double q, final double nu) throws MaxIterationsExceededException {
        if (nu > LARGE_NU) {
            return hillInverseTail(q, nu);
        }

        final var logR = (logFarTailFactor(nu) - Math.log(2.0 * q)) / nu;
        if (logR > Math.log(FAR_TAIL)) {
            return Math.exp(logR + 0.5 * Math.log(nu));
        }

        if (q <= tail(Math.sqrt(Math.min(nu, 1.0)), nu)) {
            final var x = Beta.invbetai(2.0 * q, 0.5 * nu, 0.5);
            return Math.sqrt(nu * ((1.0 - x) / x));
        }
        final var x = Beta.invbetai(1.0 - 2.0 * q, 0.5, 0.5 * nu);
        return Math.sqrt(nu * (x / (1.0 - x)));
    }

    /**
     * Computes the upper tail probability using Hill's expansion, which transforms {@code t} into a standard normal
     * deviate.
     *
     * @param t  value, zero or positive and finite.
     * @param nu degrees of freedom, large.
     * @return upper tail probability.
     */
    private static double hillTail(final double t, final double nu) {
        final var a = nu - HILL_OFFSET;
        final var r = t / Math.sqrt(nu);
        final var z = r * r < TINY_RATIO ? t * Math.sqrt(a / nu) : Math.sqrt(a * log1pRatio(t, nu));
        if (z > MAX_DEVIATE) {
            return 0.0;
        }
        return 0.5 * Erf.erfc((z + hillCorrection(z, a)) / SQRT2);
    }

    /**
     * Inverts {@link #hillTail(double, double)}.
     *
     * @param q  upper tail probability, greater than 0 and lower than 0.5.
     * @param nu degrees of freedom, large.
     * @return value, zero or positive.
     */
    private static double hillInverseTail(final double q, final double nu) {
        final var a = nu - HILL_OFFSET;
        final var deviate = SQRT2 * Erf.inverfc(2.0 * q);
        var z = deviate;
        // the correction is tiny, so fixed point iterations converge very quickly
        for (var i = 0; i < HILL_INVERSE_ITERATIONS; i++) {
            z = deviate - hillCorrection(z, a);
        }
        final var w = z * z / a;
        return w < TINY_RATIO ? z * Math.sqrt(nu / a) : Math.sqrt(nu * Math.expm1(w));
    }

    /**
     * Computes the correction that Hill's expansion adds to {@code z = sqrt(a * ln(1 + t^2 / nu))}.
     *
     * @param z uncorrected normal deviate.
     * @param a degrees of freedom minus one half.
     * @return correction.
     */
    private static double hillCorrection(final double z, final double a) {
        final var b = HILL_B * a * a;
        final var y = z * z;
        final var second = (((HILL_C6 * y + HILL_C4) * y + HILL_C2) * y + HILL_C0) / (HILL_D4 * y * y + HILL_D0 + b);
        return z * (y + HILL_THREE - second) / b;
    }
}
