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

import com.irurueta.statistics.BetaDist;
import com.irurueta.statistics.BinomialDist;
import com.irurueta.statistics.CauchyDist;
import com.irurueta.statistics.ChiSqDist;
import com.irurueta.statistics.ContinuousDistribution;
import com.irurueta.statistics.ContinuousDistributionDetector;
import com.irurueta.statistics.DiscreteDistribution;
import com.irurueta.statistics.DistributionFit;
import com.irurueta.statistics.DistributionType;
import com.irurueta.statistics.ExponentialDist;
import com.irurueta.statistics.ExponentialRandomizer;
import com.irurueta.statistics.FDist;
import com.irurueta.statistics.GammaDist;
import com.irurueta.statistics.GammaRandomizer;
import com.irurueta.statistics.GaussianRandomizer;
import com.irurueta.statistics.GeometricDist;
import com.irurueta.statistics.GumbelDist;
import com.irurueta.statistics.KSDist;
import com.irurueta.statistics.LaplaceDist;
import com.irurueta.statistics.LogisticDist;
import com.irurueta.statistics.LognormalDist;
import com.irurueta.statistics.NormalDist;
import com.irurueta.statistics.ParetoDist;
import com.irurueta.statistics.PoissonDist;
import com.irurueta.statistics.PoissonRandomizer;
import com.irurueta.statistics.RayleighDist;
import com.irurueta.statistics.StudentTDist;
import com.irurueta.statistics.TriangularDist;
import com.irurueta.statistics.UniformDist;
import com.irurueta.statistics.WeibullDist;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.TreeSet;

/**
 * Generates the SVG figures of the documentation. Every curve is computed by the classes of the library.
 *
 * <p>Run from the repository root after {@code mvn -q compile}:
 * {@code java -cp target/classes docs/scripts/figures/FigureGenerator.java docs/modules/ROOT/images}.</p>
 *
 * <p>The output is deterministic: all random samples use fixed seeds.</p>
 */
public class FigureGenerator {

    /*
     * Sample shared by detection-fits.svg, detection-bic.svg and the DetectionExample of the documentation. To reproduce
     * it:
     *
     *   var samples = new double[DETECTION_SIZE];                                         // 1000
     *   new GammaRandomizer(new Random(DETECTION_SEED), DETECTION_ALPHA, DETECTION_BETA)  // seed 7, alpha 3, beta 1.5
     *           .fill(samples);                                                           // beta is a rate
     *   var detector = new ContinuousDistributionDetector();                              // default capacity, BIC
     *   detector.add(samples);
     *   var fits = detector.fit();                                                        // best first
     */
    private static final long DETECTION_SEED = 7L;
    private static final double DETECTION_ALPHA = 3.0;
    private static final double DETECTION_BETA = 1.5;
    private static final int DETECTION_SIZE = 1000;

    private static final long SAMPLING_SEED = 1L;
    private static final int SAMPLING_SIZE = 10000;

    private static Path output;

    public static void main(final String[] args) throws Exception {
        if (args.length != 1) {
            System.err.println("usage: FigureGenerator <output directory>");
            System.exit(1);
        }
        output = Path.of(args[0]);
        Files.createDirectories(output);

        continuousFigures();
        kolmogorovSmirnovFigures();
        discreteFigures();
        inverseTransformFigure();
        rejectionSamplingFigure();
        sampleFigures();
        kolmogorovSmirnovDistanceFigure();
        detectionFigures();
    }

    private static void continuousFigures() throws Exception {
        family("uniform", "Uniform distribution", -1.5, 4.5, 1.2, -1.2, 4.2,
                uniform(0, 1), uniform(-1, 1), uniform(1, 4));
        family("normal", "Normal distribution", -5, 6, 0.85, -5, 6,
                normal(0, 1), normal(0, 0.5), normal(0, 2), normal(2, 1));
        family("exponential", "Exponential distribution", 0, 6, 2.1, 0, 8,
                exponential(0.5), exponential(1), exponential(2));
        family("cauchy", "Cauchy distribution", -6, 8, 0.7, -10, 10,
                cauchy(0, 1), cauchy(0, 0.5), cauchy(0, 2), cauchy(2, 1));
        family("logistic", "Logistic distribution", -5, 6, 1, -5, 6,
                logistic(0, 1), logistic(0, 0.5), logistic(0, 2), logistic(2, 1));
        family("lognormal", "Log-normal distribution", 0, 6, 1.8, 0, 10,
                lognormal(0, 0.25), lognormal(0, 0.5), lognormal(0, 1), lognormal(1, 0.5));
        family("rayleigh", "Rayleigh distribution", 0, 8, 1.3, 0, 10,
                rayleigh(0.5), rayleigh(1), rayleigh(2), rayleigh(3));
        family("weibull", "Weibull distribution", 0, 2.5, 2, 0, 4,
                weibull(1, 0.5), weibull(1, 1), weibull(1, 1.5), weibull(1, 5));
        family("laplace", "Laplace distribution", -6, 8, 1.1, -8, 8,
                laplace(0, 1), laplace(0, 0.5), laplace(0, 2), laplace(2, 1));
        family("triangular", "Triangular distribution", -2, 6, 2.2, -1.5, 5.5,
                triangular(0, 1, 0.5), triangular(0, 4, 1), triangular(1, 5, 5), triangular(-1, 3, -1));
        family("pareto", "Pareto distribution", 0, 6, 3.2, 0, 12,
                pareto(1, 1), pareto(1, 2), pareto(1, 3), pareto(2, 2));
        family("gumbel", "Gumbel distribution", -4, 8, 0.8, -4, 10,
                gumbel(0, 1), gumbel(0, 0.5), gumbel(0, 2), gumbel(2, 1));
        family("gamma", "Gamma distribution", 0, 8, 1.2, 0, 8,
                gamma(0.5, 1), gamma(1, 1), gamma(2, 1), gamma(5, 2));
        family("chi-squared", "Chi-squared distribution", 0, 16, 0.6, 0, 20,
                chiSquared(1), chiSquared(2), chiSquared(4), chiSquared(8));
        family("beta", "Beta distribution", 0, 1, 5, 0, 1,
                beta(0.5, 0.5), beta(2, 2), beta(2, 5), beta(5, 1));
        family("student-t", "Student's t distribution (μ = 0, σ = 1)", -5, 5, 0.45, -8, 8,
                studentT(1), studentT(2), studentT(5), studentT(30));
        family("f", "F distribution", 0, 4, 2, 0, 8,
                fisher(1, 1), fisher(2, 5), fisher(5, 10), fisher(20, 40));
    }

    private static void family(final String slug, final String name, final double xMin, final double xMax,
            final double pdfMax, final double qMin, final double qMax, final Model... models) throws Exception {
        final var pdf = new Chart(slug + "-distribution-pdf", name + ": p.d.f.",
                "Probability density function of the " + inSentence(name) + " for " + describe(models)
                        + ".", "x", "p(x)", xMin, xMax, 0, pdfMax);
        final var cdf = new Chart(slug + "-distribution-cdf", name + ": c.d.f.",
                "Cumulative distribution function of the " + inSentence(name) + " for "
                        + describe(models) + ".", "x", "cdf(x)", xMin, xMax, 0, 1);
        final var inverse = new Chart(slug + "-distribution-invcdf", name + ": inverse c.d.f.",
                "Inverse cumulative distribution function (quantile function) of the "
                        + inSentence(name) + " for " + describe(models) + ".",
                "probability p", "invcdf(p)", 0, 1, qMin, qMax);
        for (var i = 0; i < models.length; i++) {
            final var model = models[i];
            final var distribution = model.distribution;
            // ChiSqDist throws when its density is evaluated at 0
            final Function density = distribution instanceof ChiSqDist
                    ? x -> x > 0 ? distribution.p(x) : Double.NaN
                    : distribution::p;
            pdf.line(model.label, i, sample(density, xMin, xMax, model.breaks));
            cdf.line(model.label, i, sample(distribution::cdf, xMin, xMax, model.breaks));
            inverse.line(model.label, i, sampleProbabilities(distribution::invcdf));
        }
        pdf.save();
        cdf.save();
        inverse.save();
    }

    private static String describe(final Model[] models) {
        final var labels = new ArrayList<String>();
        for (final var model : models) {
            labels.add("(" + model.label + ")");
        }
        return String.join(", ", labels);
    }

    private static Model uniform(final double a, final double b) {
        return new Model("a = " + number(a) + ", b = " + number(b), new UniformDist(a, b), a, b);
    }

    private static Model normal(final double mu, final double sig) {
        return new Model("μ = " + number(mu) + ", σ = " + number(sig), new NormalDist(mu, sig));
    }

    private static Model exponential(final double beta) {
        return new Model("β = " + number(beta), new ExponentialDist(beta), 0);
    }

    private static Model cauchy(final double mu, final double sig) {
        return new Model("μ = " + number(mu) + ", σ = " + number(sig), new CauchyDist(mu, sig));
    }

    private static Model logistic(final double mu, final double sig) {
        return new Model("μ = " + number(mu) + ", σ = " + number(sig), new LogisticDist(mu, sig));
    }

    private static Model lognormal(final double mu, final double sig) {
        return new Model("μ = " + number(mu) + ", σ = " + number(sig), new LognormalDist(mu, sig), 0);
    }

    private static Model rayleigh(final double sig) {
        return new Model("σ = " + number(sig), new RayleighDist(sig), 0);
    }

    private static Model weibull(final double lambda, final double k) {
        return new Model("λ = " + number(lambda) + ", k = " + number(k), new WeibullDist(lambda, k), 0);
    }

    private static Model laplace(final double mu, final double b) {
        return new Model("μ = " + number(mu) + ", b = " + number(b), new LaplaceDist(mu, b), mu);
    }

    private static Model triangular(final double a, final double b, final double c) {
        return new Model("a = " + number(a) + ", b = " + number(b) + ", c = " + number(c),
                new TriangularDist(a, b, c), a, b, c);
    }

    private static Model pareto(final double xm, final double alpha) {
        return new Model("xₘ = " + number(xm) + ", α = " + number(alpha), new ParetoDist(xm, alpha), xm);
    }

    private static Model gumbel(final double mu, final double beta) {
        return new Model("μ = " + number(mu) + ", β = " + number(beta), new GumbelDist(mu, beta));
    }

    private static Model gamma(final double alpha, final double beta) {
        return new Model("α = " + number(alpha) + ", β = " + number(beta), new GammaDist(alpha, beta), 0);
    }

    private static Model chiSquared(final double nu) {
        return new Model("ν = " + number(nu), new ChiSqDist(nu), 0);
    }

    private static Model beta(final double alpha, final double beta) {
        return new Model("α = " + number(alpha) + ", β = " + number(beta), new BetaDist(alpha, beta), 0, 1);
    }

    private static Model studentT(final double nu) {
        return new Model("ν = " + number(nu), new StudentTDist(nu, 0, 1));
    }

    private static Model fisher(final double nu1, final double nu2) {
        return new Model("ν₁ = " + number(nu1) + ", ν₂ = " + number(nu2), new FDist(nu1, nu2), 0);
    }

    private static void kolmogorovSmirnovFigures() throws Exception {
        final var name = "Kolmogorov-Smirnov distribution";
        final var pdf = new Chart("kolmogorov-smirnov-distribution-pdf", name + ": p.d.f.",
                "Probability density function p(z) of the Kolmogorov-Smirnov distribution, which has no parameters.",
                "z", "p(z)", 0, 2.5, 0, 2);
        pdf.line("p(z) = pdfks(z)", 0, sample(KSDist::pdfks, 0, 2.5));
        pdf.save();

        final var cdf = new Chart("kolmogorov-smirnov-distribution-cdf", name + ": P(z) and Q(z)",
                "Cumulative distribution function P(z) of the Kolmogorov-Smirnov distribution and its complement Q(z).",
                "z", "probability", 0, 2.5, 0, 1);
        cdf.line("P(z) = pks(z)", 0, sample(KSDist::pks, 0, 2.5));
        cdf.line("Q(z) = qks(z)", 1, sample(KSDist::qks, 0, 2.5));
        cdf.save();

        final var inverse = new Chart("kolmogorov-smirnov-distribution-invcdf", name + ": inverses",
                "Inverse of P(z) (quantile function) and inverse of Q(z) of the Kolmogorov-Smirnov distribution.",
                "probability", "z", 0, 1, 0, 2.5);
        inverse.line("invpks(p)", 0, sampleProbabilities(KSDist::invpks));
        inverse.line("invqks(q)", 1, sampleProbabilities(KSDist::invqks));
        inverse.save();
    }

    private static void discreteFigures() throws Exception {
        discreteFamily("poisson", "Poisson distribution", 20, 0.4, 20,
                new DiscreteModel("λ = 1", new PoissonDist(1)),
                new DiscreteModel("λ = 4", new PoissonDist(4)),
                new DiscreteModel("λ = 10", new PoissonDist(10)));
        discreteFamily("binomial", "Binomial distribution", 20, 0.3, 20,
                new DiscreteModel("n = 10, q = 0.5", new BinomialDist(10, 0.5)),
                new DiscreteModel("n = 20, q = 0.3", new BinomialDist(20, 0.3)),
                new DiscreteModel("n = 20, q = 0.8", new BinomialDist(20, 0.8)));
        discreteFamily("geometric", "Geometric distribution", 12, 0.85, 20,
                new DiscreteModel("q = 0.2", new GeometricDist(0.2)),
                new DiscreteModel("q = 0.5", new GeometricDist(0.5)),
                new DiscreteModel("q = 0.8", new GeometricDist(0.8)));
    }

    // names starting with a proper name (or the F of the F distribution) keep their capital letter in a sentence
    private static String inSentence(final String name) {
        final var proper = List.of("Cauchy", "F ", "Gumbel", "Kolmogorov", "Laplace", "Pareto", "Poisson",
                "Rayleigh", "Student", "Weibull");
        return proper.stream().anyMatch(name::startsWith)
                ? name
                : Character.toLowerCase(name.charAt(0)) + name.substring(1);
    }

    private static void discreteFamily(final String slug, final String name, final int last, final double massMax,
            final int quantileMax, final DiscreteModel... models) throws Exception {
        final var labels = new ArrayList<String>();
        for (final var model : models) {
            labels.add("(" + model.label + ")");
        }
        final var parameters = String.join(", ", labels);
        final var lower = inSentence(name);
        final var pmf = new Chart(slug + "-distribution-pdf", name + ": probability mass",
                "Probability mass function of the " + lower + " for " + parameters + ".",
                "k", "p(k)", -0.5, last + 0.5, 0, massMax);
        final var cdf = new Chart(slug + "-distribution-cdf", name + ": c.d.f.",
                "Cumulative distribution function, a step function, of the " + lower + " for " + parameters + ".",
                "k", "cdf(k)", -0.5, last + 0.5, 0, 1);
        final var inverse = new Chart(slug + "-distribution-invcdf", name + ": inverse c.d.f.",
                "Inverse cumulative distribution function, a step function, of the " + lower + " for " + parameters
                        + ".", "probability p", "invcdf(p)", 0, 1, 0, quantileMax);
        for (var i = 0; i < models.length; i++) {
            final var model = models[i];
            final var distribution = model.distribution;
            final var offset = (i - (models.length - 1) / 2.0) * 0.22;
            final var points = new ArrayList<double[]>();
            for (var k = 0; k <= last; k++) {
                final var mass = distribution.p(k);
                if (mass >= massMax / 500) {
                    points.add(new double[]{k + offset, mass});
                }
            }
            pmf.stems(model.label, i, points);

            final var steps = new ArrayList<double[]>();
            final var jumps = new ArrayList<double[]>();
            steps.add(new double[]{-0.5, 0});
            var previous = 0.0;
            for (var k = 0; k <= last; k++) {
                final var value = distribution.cdf(k);
                steps.add(new double[]{k, previous});
                steps.add(new double[]{k, value});
                if (value > previous) {
                    jumps.add(new double[]{k, value});
                }
                previous = value;
            }
            steps.add(new double[]{last + 0.5, previous});
            cdf.steps(model.label, i, steps, jumps);

            final var quantiles = new ArrayList<double[]>();
            var from = 0.0;
            for (var k = 0; from < 0.999; k++) {
                final var to = distribution.cdf(k);
                if (to - from > 1e-6) {
                    final var quantile = distribution.invcdf(0.5 * (from + to));
                    if (quantile != k) {
                        throw new IllegalStateException("unexpected quantile " + quantile + " instead of " + k);
                    }
                    final var end = Math.min(to, 0.999);
                    quantiles.add(new double[]{from, quantile});
                    quantiles.add(new double[]{end, quantile});
                }
                from = to;
            }
            inverse.steps(model.label, i, quantiles, List.of());
        }
        pmf.save();
        cdf.save();
        inverse.save();
    }

    private static void inverseTransformFigure() throws Exception {
        final var distribution = new ExponentialDist(1);
        final var chart = new Chart("inverse-transform", "Inverse transform sampling",
                "Four uniform values u on the vertical axis are mapped through the c.d.f. of an exponential "
                        + "distribution with rate 1 to the samples x = invcdf(u) on the horizontal axis.",
                "x = invcdf(u)", "u", 0, 4, 0, 1);
        // the values of u label the vertical axis instead of regular ticks
        chart.leftMargin = 90;
        chart.categories = true;
        chart.line("cdf(x), exponential with β = 1", 0, sample(distribution::cdf, 0, 4));
        final var values = new double[]{0.2, 0.5, 0.75, 0.92};
        final var subscripts = new String[]{"₁", "₂", "₃", "₄"};
        for (var i = 0; i < values.length; i++) {
            final var u = values[i];
            final var x = distribution.invcdf(u);
            chart.dashed(0, u, x, u);
            chart.dashed(x, u, x, 0);
            chart.marker(3, x, 0);
            chart.marker(2, 0, u);
            chart.text(0, u, -8, 4, "end", "u" + subscripts[i] + " = " + number(u));
            chart.text(x, 0, 6, -8, "start", "x" + subscripts[i]);
        }
        chart.save();
    }

    private static void rejectionSamplingFigure() throws Exception {
        final var alpha = 2.0;
        final var beta = 5.0;
        final var target = new BetaDist(alpha, beta);
        // the maximum of the density is at its mode
        final var bound = target.p((alpha - 1) / (alpha + beta - 2));
        final var random = new Random(SAMPLING_SEED);
        final var accepted = new ArrayList<double[]>();
        final var rejected = new ArrayList<double[]>();
        for (var i = 0; i < 400; i++) {
            final var x = random.nextDouble();
            final var y = bound * random.nextDouble();
            (y <= target.p(x) ? accepted : rejected).add(new double[]{x, y});
        }
        final var chart = new Chart("rejection-sampling", "Rejection sampling",
                "400 points uniformly distributed below a constant envelope M·g(x) = " + decimals(bound, 3)
                        + " over a beta distribution with α = 2 and β = 5. The " + accepted.size()
                        + " points below the density are accepted (circles) and the " + rejected.size()
                        + " points above it are rejected (crosses).",
                "x", "y", 0, 1, 0, 3);
        chart.line("density p(x)", 0, sample(target::p, 0, 1));
        chart.line("envelope M·g(x)", 2, Arrays.asList(new double[]{0, bound}, new double[]{1, bound}));
        chart.points("accepted (" + accepted.size() + ")", 1, Marker.CIRCLE, accepted);
        chart.points("rejected (" + rejected.size() + ")", 3, Marker.CROSS, rejected);
        chart.save();
    }

    private static void sampleFigures() throws Exception {
        final var values = new double[SAMPLING_SIZE];

        new ExponentialRandomizer(new Random(SAMPLING_SEED), 1).fill(values);
        histogramFigure("samples-exponential", "Samples of an exponential distribution (β = 1)", values,
                new ExponentialDist(1), 0, 6, 40, 1.1);

        new GammaRandomizer(new Random(SAMPLING_SEED), 2, 1).fill(values);
        histogramFigure("samples-gamma", "Samples of a gamma distribution (α = 2, β = 1)", values,
                new GammaDist(2, 1), 0, 9, 45, 0.45);

        new GaussianRandomizer(new Random(SAMPLING_SEED), 0, 1).fill(values);
        histogramFigure("samples-normal", "Samples of a normal distribution (μ = 0, σ = 1)", values,
                new NormalDist(0, 1), -4, 4, 40, 0.45);

        final var lambda = 4.0;
        final var randomizer = new PoissonRandomizer(new Random(SAMPLING_SEED), lambda);
        final var last = 13;
        final var counts = new int[last + 1];
        for (var i = 0; i < SAMPLING_SIZE; i++) {
            final var k = randomizer.nextInt();
            if (k <= last) {
                counts[k]++;
            }
        }
        final var distribution = new PoissonDist(lambda);
        final var chart = new Chart("samples-poisson", "Samples of a Poisson distribution (λ = 4)",
                "Relative frequencies of 10000 samples of a Poisson distribution with λ = 4 (bars) and its "
                        + "probability mass (points).", "k", "probability", -0.5, last + 0.5, 0, 0.25);
        final var bars = new ArrayList<double[]>();
        final var mass = new ArrayList<double[]>();
        for (var k = 0; k <= last; k++) {
            bars.add(new double[]{k - 0.4, k + 0.4, (double) counts[k] / SAMPLING_SIZE});
            mass.add(new double[]{k, distribution.p(k)});
        }
        chart.bars("frequency of the samples", 0, bars);
        chart.points("p(k)", 3, Marker.DIAMOND, mass);
        chart.save();
    }

    private static void histogramFigure(final String name, final String title, final double[] values,
            final ContinuousDistribution distribution, final double xMin, final double xMax, final int bins,
            final double yMax) throws Exception {
        final var chart = new Chart(name, title,
                "Histogram, normalized as a density, of " + values.length + " seeded samples, with the probability "
                        + "density function of the distribution drawn over it.", "x", "density", xMin, xMax, 0, yMax);
        chart.bars("histogram of " + values.length + " samples", 0, histogram(values, xMin, xMax, bins));
        chart.line("p(x)", 3, sample(distribution::p, xMin, xMax));
        chart.save();
    }

    private static List<double[]> histogram(final double[] values, final double xMin, final double xMax,
            final int bins) {
        final var width = (xMax - xMin) / bins;
        final var counts = new int[bins];
        for (final var value : values) {
            final var bin = (int) Math.floor((value - xMin) / width);
            if (bin >= 0 && bin < bins) {
                counts[bin]++;
            }
        }
        final var result = new ArrayList<double[]>();
        for (var i = 0; i < bins; i++) {
            result.add(new double[]{xMin + i * width, xMin + (i + 1) * width, counts[i] / (values.length * width)});
        }
        return result;
    }

    private static void kolmogorovSmirnovDistanceFigure() throws Exception {
        final var values = new double[30];
        new GammaRandomizer(new Random(SAMPLING_SEED), 2, 1).fill(values);
        final var detector = new ContinuousDistributionDetector();
        detector.add(values);
        final var fit = detector.fit(DistributionType.NORMAL).orElseThrow();
        final var distribution = fit.getDistribution();

        Arrays.sort(values);
        var distance = 0.0;
        var at = 0.0;
        var empirical = 0.0;
        var fitted = 0.0;
        final var steps = new ArrayList<double[]>();
        final var xMin = -2.0;
        final var xMax = 9.0;
        steps.add(new double[]{xMin, 0});
        for (var i = 0; i < values.length; i++) {
            final var x = values[i];
            final var cdf = distribution.cdf(x);
            // the empirical distribution just before the point and at the point
            for (final var level : new double[]{(double) i / values.length, (i + 1.0) / values.length}) {
                steps.add(new double[]{x, level});
                if (Math.abs(cdf - level) > distance) {
                    distance = Math.abs(cdf - level);
                    at = x;
                    empirical = level;
                    fitted = cdf;
                }
            }
        }
        steps.add(new double[]{xMax, 1});
        if (Math.abs(distance - fit.getKolmogorovSmirnovDistance()) > 1e-12) {
            throw new IllegalStateException("distance differs from the one of the detector");
        }

        final var chart = new Chart("ks-distance", "Kolmogorov-Smirnov distance",
                "Empirical c.d.f. of 30 samples of a gamma distribution and c.d.f. of the normal distribution fitted "
                        + "to them. The Kolmogorov-Smirnov distance D = " + decimals(distance, 3)
                        + " is the largest vertical difference between both.",
                "x", "cumulative probability", xMin, xMax, 0, 1);
        chart.steps("empirical c.d.f.", 0, steps, List.of());
        chart.line("fitted normal c.d.f.", 1, sample(distribution::cdf, xMin, xMax));
        chart.segment(3, at, empirical, at, fitted);
        chart.marker(3, at, empirical);
        chart.marker(3, at, fitted);
        chart.text(at, 0.5 * (empirical + fitted), 10, 4, "start", "D = " + decimals(distance, 3));
        chart.save();
    }

    private static void detectionFigures() throws Exception {
        final var samples = new double[DETECTION_SIZE];
        new GammaRandomizer(new Random(DETECTION_SEED), DETECTION_ALPHA, DETECTION_BETA).fill(samples);
        final var detector = new ContinuousDistributionDetector();
        detector.add(samples);
        final var fits = detector.fit();

        final var best = fits.subList(0, 3);
        final var names = new ArrayList<String>();
        for (final var fit : best) {
            names.add(typeName(fit.getType()));
        }
        final var chart = new Chart("detection-fits", "Three best fits of 1000 samples",
                "Histogram of 1000 samples of a gamma distribution with α = 3 and β = 1.5, with the densities of the "
                        + "three best fits by BIC: " + String.join(", ", names) + ".",
                "x", "density", 0, 7, 0, 0.6);
        chart.bars("samples", 0, histogram(samples, 0, 7, 35));
        for (var i = 0; i < best.size(); i++) {
            final var distribution = best.get(i).getDistribution();
            chart.line((i + 1) + ". " + names.get(i), i + 1, sample(distribution::p, 0, 7));
        }
        chart.save();

        bicFigure(fits);
    }

    private static void bicFigure(final List<DistributionFit<ContinuousDistribution>> fits) throws IOException {
        final var cap = 1000.0;
        final var bestBic = fits.get(0).getBic();
        final var description = new StringBuilder("Difference between the BIC of each candidate fitted to the same "
                + "1000 gamma samples and the BIC of the best one; lower is better. Bars longer than " + number(cap)
                + " are cut. Candidates that cannot fit the samples are not shown.");
        for (final var fit : fits) {
            description.append(' ').append(typeName(fit.getType())).append(": ")
                    .append(decimals(fit.getBic() - bestBic, 1)).append(';');
        }
        final var chart = new Chart("detection-bic", "Difference in BIC to the best candidate",
                description.toString(), "BIC − best BIC", "", 0, 1.3 * cap, 0, fits.size());
        chart.leftMargin = 150;
        chart.categories = true;
        for (var i = 0; i < fits.size(); i++) {
            final var fit = fits.get(i);
            final var delta = fit.getBic() - bestBic;
            final var row = fits.size() - 1 - i;
            final var length = Math.min(delta, cap);
            chart.horizontalBar(row, length, delta > cap);
            chart.text(0, row + 0.5, -8, 4, "end", typeName(fit.getType()));
            chart.text(length, row + 0.5, 6, 4, "start",
                    (delta > cap ? "> " + number(cap) + ": " : "") + decimals(delta, 1));
        }
        chart.save();
    }

    private static String typeName(final DistributionType type) {
        return switch (type) {
            case STUDENT_T -> "Student's t";
            case CHI_SQUARED -> "chi-squared";
            case KOLMOGOROV_SMIRNOV -> "Kolmogorov-Smirnov";
            case LOGNORMAL -> "log-normal";
            case F -> "F";
            default -> type.name().toLowerCase(Locale.ROOT);
        };
    }

    private static List<double[]> sample(final Function function, final double from, final double to,
            final double... breaks) throws Exception {
        final var width = to - from;
        final var abscissae = new TreeSet<Double>();
        for (var i = 0; i <= 220; i++) {
            abscissae.add(from + width * i / 220);
        }
        for (final var point : breaks) {
            // points at both sides of jumps, corners and poles
            for (final var step : new double[]{-1e-3, -1e-6, -1e-9, 0, 1e-9, 1e-6, 1e-3}) {
                final var x = point + step * width;
                if (x >= from && x <= to) {
                    abscissae.add(x);
                }
            }
        }
        final var result = new ArrayList<double[]>();
        for (final var x : abscissae) {
            result.add(new double[]{x, function.at(x)});
        }
        return result;
    }

    private static List<double[]> sampleProbabilities(final Function quantile) throws Exception {
        final var probabilities = new TreeSet<Double>();
        for (var i = 1; i < 220; i++) {
            probabilities.add(i / 220.0);
        }
        for (final var tail : new double[]{1e-5, 1e-4, 5e-4, 1e-3, 2e-3}) {
            probabilities.add(tail);
            probabilities.add(1 - tail);
        }
        final var result = new ArrayList<double[]>();
        for (final var p : probabilities) {
            result.add(new double[]{p, quantile.at(p)});
        }
        return result;
    }

    private static String number(final double value) {
        return new BigDecimal(value).setScale(6, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

    private static String decimals(final double value, final int digits) {
        return String.format(Locale.ROOT, "%." + digits + "f", value);
    }

    private interface Function {

        double at(double x) throws Exception;
    }

    private enum Marker {
        CIRCLE, SQUARE, DIAMOND, TRIANGLE, CROSS
    }

    private static final class Model {

        private final String label;

        private final ContinuousDistribution distribution;

        private final double[] breaks;

        private Model(final String label, final ContinuousDistribution distribution, final double... breaks) {
            this.label = label;
            this.distribution = distribution;
            this.breaks = breaks;
        }
    }

    private static final class DiscreteModel {

        private final String label;

        private final DiscreteDistribution distribution;

        private DiscreteModel(final String label, final DiscreteDistribution distribution) {
            this.label = label;
            this.distribution = distribution;
        }
    }

    /** SVG chart with the style shared by the figures of the documentation. */
    private static final class Chart {

        private static final double WIDTH = 680;

        private static final double RIGHT = 656;

        private static final double BOTTOM = 376;

        private static final double LEGEND_ROW = 18;

        private static final String[] COLORS = {"#2a78d6", "#1baf7a", "#eda100", "#e34948", "#eb6834"};

        private static final String[] DASHES = {"", "9 4", "2 4", "10 3 2 3", "5 2"};

        private static final String STYLE = """
                <style>
                  .nr-chart { --grid: #e1e0d9; --baseline: #c3c2b7; --text-primary: #0b0b0b; \
                --text-secondary: #52514e; --muted: #898781; }
                  @media (prefers-color-scheme: dark) {
                    :root:not([data-theme="light"]) .nr-chart { --grid: #2c2c2a; --baseline: #383835; \
                --text-primary: #ffffff; --text-secondary: #c3c2b7; --muted: #898781; }
                  }
                  :root[data-theme="dark"] .nr-chart { --grid: #2c2c2a; --baseline: #383835; \
                --text-primary: #ffffff; --text-secondary: #c3c2b7; --muted: #898781; }
                  .nr-chart .grid { stroke: var(--grid); stroke-width: 1; }
                  .nr-chart .baseline { stroke: var(--baseline); stroke-width: 1.25; }
                  .nr-chart .tick-label { fill: var(--muted); font-size: 12px; }
                  .nr-chart .axis-label { fill: var(--text-secondary); font-size: 13px; }
                  .nr-chart .title { fill: var(--text-primary); font-size: 15px; font-weight: 600; }
                  .nr-chart .curve-label { fill: var(--text-secondary); font-size: 12.5px; font-weight: 600; }
                  .nr-chart .asymptote { stroke: var(--muted); stroke-width: 1; stroke-dasharray: 3 3; }
                </style>
                """;

        private final String name;

        private final String title;

        private final String description;

        private final String xLabel;

        private final String yLabel;

        private final double xMin;

        private final double xMax;

        private final double yMin;

        private final double yMax;

        private final List<Legend> legends = new ArrayList<>();

        private final List<Drawing> drawings = new ArrayList<>();

        private double leftMargin = 56;

        private boolean categories;

        private double top;

        private Chart(final String name, final String title, final String description, final String xLabel,
                final String yLabel, final double xMin, final double xMax, final double yMin, final double yMax) {
            this.name = name;
            this.title = title;
            this.description = description;
            this.xLabel = xLabel;
            this.yLabel = yLabel;
            this.xMin = xMin;
            this.xMax = xMax;
            this.yMin = yMin;
            this.yMax = yMax;
        }

        private void line(final String label, final int series, final List<double[]> points) {
            legends.add(new Legend(label, series, Kind.LINE, null));
            drawings.add(svg -> path(svg, series, points, 2.25));
        }

        private void steps(final String label, final int series, final List<double[]> path,
                final List<double[]> dots) {
            legends.add(new Legend(label, series, Kind.LINE, dots.isEmpty() ? null : marker(series)));
            drawings.add(svg -> {
                path(svg, series, path, 1.75);
                for (final var dot : dots) {
                    mark(svg, marker(series), series, dot[0], dot[1], 3.2);
                }
            });
        }

        private void stems(final String label, final int series, final List<double[]> points) {
            legends.add(new Legend(label, series, Kind.LINE, marker(series)));
            drawings.add(svg -> {
                for (final var point : points) {
                    path(svg, series, Arrays.asList(new double[]{point[0], yMin}, point), 1.75);
                    mark(svg, marker(series), series, point[0], point[1], 3.5);
                }
            });
        }

        private void points(final String label, final int series, final Marker marker, final List<double[]> points) {
            legends.add(new Legend(label, series, Kind.MARKER, marker));
            drawings.add(svg -> {
                for (final var point : points) {
                    mark(svg, marker, series, point[0], point[1], 3);
                }
            });
        }

        private void bars(final String label, final int series, final List<double[]> bars) {
            legends.add(new Legend(label, series, Kind.BAR, null));
            drawings.add(svg -> {
                for (final var bar : bars) {
                    final var height = Math.min(bar[2], yMax);
                    if (height > yMin) {
                        rectangle(svg, series, x(bar[0]), y(height), x(bar[1]) - x(bar[0]), y(yMin) - y(height));
                    }
                }
            });
        }

        private void horizontalBar(final int row, final double length, final boolean cut) {
            drawings.add(svg -> {
                final var height = y(row) - y(row + 1.0);
                if (length > 0) {
                    rectangle(svg, 0, x(0), y(row + 1.0) + 0.18 * height, x(length) - x(0), 0.64 * height);
                }
                if (cut) {
                    // a gap with two slashes marks a bar that is cut at the end of the axis
                    final var middle = y(row + 0.5);
                    svg.append("<path d=\"M").append(c(x(length) - 16)).append(',').append(c(middle + 8))
                            .append(" l6,-16 m4,0 l-6,16\" fill=\"none\" class=\"baseline\"/>\n");
                }
            });
        }

        private void dashed(final double x0, final double y0, final double x1, final double y1) {
            drawings.add(svg -> svg.append("<line x1=\"").append(c(x(x0))).append("\" y1=\"").append(c(y(y0)))
                    .append("\" x2=\"").append(c(x(x1))).append("\" y2=\"").append(c(y(y1)))
                    .append("\" class=\"asymptote\"/>\n"));
        }

        private void segment(final int series, final double x0, final double y0, final double x1, final double y1) {
            drawings.add(svg -> svg.append("<line x1=\"").append(c(x(x0))).append("\" y1=\"").append(c(y(y0)))
                    .append("\" x2=\"").append(c(x(x1))).append("\" y2=\"").append(c(y(y1)))
                    .append("\" stroke=\"").append(COLORS[series]).append("\" stroke-width=\"3\"/>\n"));
        }

        private void marker(final int series, final double x, final double y) {
            drawings.add(svg -> mark(svg, Marker.CIRCLE, series, x, y, 4));
        }

        private void text(final double x, final double y, final double dx, final double dy, final String anchor,
                final String text) {
            drawings.add(svg -> svg.append("<text x=\"").append(c(x(x) + dx)).append("\" y=\"")
                    .append(c(y(y) + dy)).append("\" class=\"curve-label\" text-anchor=\"").append(anchor)
                    .append("\">").append(escape(text)).append("</text>\n"));
        }

        private void save() throws IOException {
            final var legend = new StringBuilder();
            var legendX = leftMargin;
            var legendY = 38.0;
            for (final var entry : legends) {
                // estimated width of the sample and of the label
                final var width = 34 + 7.0 * entry.label.length() + 18;
                if (legendX + width - 18 > WIDTH - 4 && legendX > leftMargin) {
                    legendX = leftMargin;
                    legendY += LEGEND_ROW;
                }
                entry.write(legend, legendX, legendY);
                legendX += width;
            }
            top = legends.isEmpty() ? 32 : legendY + 14;

            final var svg = new StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            svg.append("<svg viewBox=\"0 0 680 420\" xmlns=\"http://www.w3.org/2000/svg\" ")
                    .append("font-family=\"system-ui, -apple-system, 'Segoe UI', sans-serif\" class=\"nr-chart\" ")
                    .append("role=\"img\">\n");
            svg.append("<title>").append(escape(title)).append("</title>\n");
            svg.append("<desc>").append(escape(description)).append("</desc>\n\n");
            svg.append(STYLE).append('\n');
            svg.append("<text x=\"").append(number(leftMargin)).append("\" y=\"18\" class=\"title\">")
                    .append(escape(title)).append("</text>\n");
            svg.append(legend);
            axes(svg);
            for (final var drawing : drawings) {
                drawing.write(svg);
            }
            svg.append("</svg>\n");
            Files.writeString(output.resolve(name + ".svg"), svg.toString(), StandardCharsets.UTF_8);
        }

        private void axes(final StringBuilder svg) {
            for (final var value : ticks(xMin, xMax, 8)) {
                verticalLine(svg, value, "grid");
                svg.append("<text x=\"").append(c(x(value))).append("\" y=\"394\" class=\"tick-label\" ")
                        .append("text-anchor=\"middle\">").append(number(value)).append("</text>\n");
            }
            if (!categories) {
                for (final var value : ticks(yMin, yMax, 6)) {
                    horizontalLine(svg, value, "grid");
                    svg.append("<text x=\"").append(c(leftMargin - 8)).append("\" y=\"").append(c(y(value) + 4))
                            .append("\" class=\"tick-label\" text-anchor=\"end\">").append(number(value))
                            .append("</text>\n");
                }
            }
            horizontalLine(svg, Math.max(yMin, 0), "baseline");
            verticalLine(svg, xMin <= 0 && xMax >= 0 ? Math.max(xMin, 0) : xMin, "baseline");
            svg.append("<text x=\"").append(c((leftMargin + RIGHT) / 2))
                    .append("\" y=\"414\" class=\"axis-label\" text-anchor=\"middle\">").append(escape(xLabel))
                    .append("</text>\n");
            if (!yLabel.isEmpty()) {
                final var middle = c((top + BOTTOM) / 2);
                svg.append("<text x=\"14\" y=\"").append(middle)
                        .append("\" class=\"axis-label\" text-anchor=\"middle\" transform=\"rotate(-90 14 ")
                        .append(middle).append(")\">").append(escape(yLabel)).append("</text>\n");
            }
        }

        private void verticalLine(final StringBuilder svg, final double value, final String style) {
            svg.append("<line x1=\"").append(c(x(value))).append("\" y1=\"").append(c(top)).append("\" x2=\"")
                    .append(c(x(value))).append("\" y2=\"").append(c(BOTTOM)).append("\" class=\"")
                    .append(style).append("\"/>\n");
        }

        private void horizontalLine(final StringBuilder svg, final double value, final String style) {
            svg.append("<line x1=\"").append(c(leftMargin)).append("\" y1=\"").append(c(y(value)))
                    .append("\" x2=\"").append(c(RIGHT)).append("\" y2=\"").append(c(y(value)))
                    .append("\" class=\"").append(style).append("\"/>\n");
        }

        /** Writes a polyline, splitting it at NaN values and cutting it at the limits of the plot. */
        private void path(final StringBuilder svg, final int series, final List<double[]> points,
                final double width) {
            final var data = new StringBuilder();
            double[] previous = null;
            var open = false;
            for (final var point : points) {
                if (Double.isNaN(point[0]) || Double.isNaN(point[1])) {
                    previous = null;
                    open = false;
                    continue;
                }
                // infinite values are brought to a finite value far outside the plot
                final var span = yMax - yMin;
                final var current = new double[]{point[0],
                        Math.max(yMin - 1000 * span, Math.min(yMax + 1000 * span, point[1]))};
                if (previous != null) {
                    final var clipped = clip(previous, current);
                    if (clipped == null) {
                        open = false;
                    } else {
                        if (!open) {
                            data.append('M').append(c(x(clipped[0]))).append(',').append(c(y(clipped[1])))
                                    .append(' ');
                        }
                        data.append('L').append(c(x(clipped[2]))).append(',').append(c(y(clipped[3])))
                                .append(' ');
                        // the path stays open only if the segment ends inside the plot
                        open = clipped[2] == current[0] && clipped[3] == current[1];
                    }
                }
                previous = current;
            }
            if (data.isEmpty()) {
                return;
            }
            svg.append("<path d=\"").append(data.toString().trim()).append("\" fill=\"none\" stroke=\"")
                    .append(COLORS[series]).append("\" stroke-width=\"").append(number(width))
                    .append("\" stroke-linejoin=\"round\"").append(dash(series)).append("/>\n");
        }

        /** Liang-Barsky clipping of a segment against the plot; returns null if nothing of it is inside. */
        private double[] clip(final double[] from, final double[] to) {
            final var dx = to[0] - from[0];
            final var dy = to[1] - from[1];
            final var p = new double[]{-dx, dx, -dy, dy};
            final var q = new double[]{from[0] - xMin, xMax - from[0], from[1] - yMin, yMax - from[1]};
            var start = 0.0;
            var end = 1.0;
            for (var i = 0; i < p.length; i++) {
                if (p[i] == 0) {
                    if (q[i] < 0) {
                        return null;
                    }
                } else if (p[i] < 0) {
                    start = Math.max(start, q[i] / p[i]);
                } else {
                    end = Math.min(end, q[i] / p[i]);
                }
            }
            if (start > end) {
                return null;
            }
            return new double[]{
                    start == 0 ? from[0] : from[0] + start * dx,
                    start == 0 ? from[1] : from[1] + start * dy,
                    end == 1 ? to[0] : from[0] + end * dx,
                    end == 1 ? to[1] : from[1] + end * dy};
        }

        private void mark(final StringBuilder svg, final Marker marker, final int series, final double x,
                final double y, final double radius) {
            if (x < xMin || x > xMax || !(y >= yMin && y <= yMax)) {
                return;
            }
            shape(svg, marker, series, x(x), y(y), radius);
        }

        private static void shape(final StringBuilder svg, final Marker marker, final int series, final double x,
                final double y, final double r) {
            final var color = COLORS[series];
            switch (marker) {
                case CIRCLE -> svg.append("<circle cx=\"").append(c(x)).append("\" cy=\"").append(c(y))
                        .append("\" r=\"").append(c(r)).append("\" fill=\"").append(color).append("\"/>\n");
                case SQUARE -> svg.append("<rect x=\"").append(c(x - r)).append("\" y=\"").append(c(y - r))
                        .append("\" width=\"").append(c(2 * r)).append("\" height=\"").append(c(2 * r))
                        .append("\" fill=\"").append(color).append("\"/>\n");
                case DIAMOND -> svg.append("<path d=\"M").append(c(x)).append(',').append(c(y - 1.4 * r))
                        .append(" L").append(c(x + 1.4 * r)).append(',').append(c(y)).append(" L").append(c(x))
                        .append(',').append(c(y + 1.4 * r)).append(" L").append(c(x - 1.4 * r)).append(',')
                        .append(c(y)).append(" Z\" fill=\"").append(color).append("\"/>\n");
                case TRIANGLE -> svg.append("<path d=\"M").append(c(x)).append(',').append(c(y - 1.3 * r))
                        .append(" L").append(c(x + 1.2 * r)).append(',').append(c(y + r)).append(" L")
                        .append(c(x - 1.2 * r)).append(',').append(c(y + r)).append(" Z\" fill=\"").append(color)
                        .append("\"/>\n");
                case CROSS -> svg.append("<path d=\"M").append(c(x - r)).append(',').append(c(y - r))
                        .append(" L").append(c(x + r)).append(',').append(c(y + r)).append(" M").append(c(x - r))
                        .append(',').append(c(y + r)).append(" L").append(c(x + r)).append(',').append(c(y - r))
                        .append("\" fill=\"none\" stroke=\"").append(color).append("\" stroke-width=\"1.5\"/>\n");
            }
        }

        private static void rectangle(final StringBuilder svg, final int series, final double x, final double y,
                final double width, final double height) {
            svg.append("<rect x=\"").append(c(x)).append("\" y=\"").append(c(y)).append("\" width=\"")
                    .append(c(width)).append("\" height=\"").append(c(height)).append("\" fill=\"")
                    .append(COLORS[series]).append("\" fill-opacity=\"").append(series == 0 ? "0.45" : "0.6")
                    .append("\" stroke=\"").append(COLORS[series]).append("\" stroke-width=\"1\"/>\n");
        }

        private static Marker marker(final int series) {
            return Marker.values()[series];
        }

        private static String dash(final int series) {
            return DASHES[series].isEmpty() ? "" : " stroke-dasharray=\"" + DASHES[series] + "\"";
        }

        private double x(final double value) {
            return leftMargin + (value - xMin) / (xMax - xMin) * (RIGHT - leftMargin);
        }

        private double y(final double value) {
            return BOTTOM - (value - yMin) / (yMax - yMin) * (BOTTOM - top);
        }

        private static List<Double> ticks(final double min, final double max, final int count) {
            final var raw = (max - min) / count;
            final var magnitude = Math.pow(10, Math.floor(Math.log10(raw)));
            var step = 10 * magnitude;
            for (final var factor : new double[]{1, 2, 2.5, 5}) {
                if (factor * magnitude >= raw * 0.999) {
                    step = factor * magnitude;
                    break;
                }
            }
            final var result = new ArrayList<Double>();
            for (var i = (long) Math.ceil(min / step - 1e-9); i * step <= max + 1e-9 * step; i++) {
                result.add(i * step);
            }
            return result;
        }

        private static String c(final double value) {
            if (!Double.isFinite(value)) {
                throw new IllegalStateException("non finite coordinate");
            }
            return String.format(Locale.ROOT, "%.2f", value);
        }

        private static String escape(final String text) {
            return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        }

        private enum Kind {
            LINE, MARKER, BAR
        }

        private interface Drawing {

            void write(StringBuilder svg);
        }

        private record Legend(String label, int series, Kind kind, Marker symbol) {

            private void write(final StringBuilder svg, final double x, final double y) {
                switch (kind) {
                    case LINE -> {
                        svg.append("<line x1=\"").append(c(x)).append("\" y1=\"").append(c(y - 4))
                                .append("\" x2=\"").append(c(x + 28)).append("\" y2=\"").append(c(y - 4))
                                .append("\" stroke=\"").append(COLORS[series]).append("\" stroke-width=\"2.25\"")
                                .append(dash(series)).append("/>\n");
                        if (symbol != null) {
                            shape(svg, symbol, series, x + 14, y - 4, 3.2);
                        }
                    }
                    case MARKER -> shape(svg, symbol, series, x + 14, y - 4, 3.5);
                    case BAR -> rectangle(svg, series, x + 4, y - 11, 20, 12);
                }
                svg.append("<text x=\"").append(c(x + 34)).append("\" y=\"").append(c(y))
                        .append("\" class=\"curve-label\">").append(escape(label)).append("</text>\n");
            }
        }
    }
}
