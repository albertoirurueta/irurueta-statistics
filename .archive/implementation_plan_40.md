# Implementation plan: Detection of random distribution

## Task summary

Source: GitHub issue #40
Base branch: develop
Evidence: text; target: pr

Given sampled data, estimate by maximum likelihood the parameters of every distribution of issue #41 (plus `NormalDist`
and `ChiSqDist`, 21 in all), and rank them to detect the one that fits best.

User decisions:
- **BIC ranks by default**; AIC, AICc and the Kolmogorov-Smirnov distance can be selected instead.
- **The type of the samples selects the candidates**: `double` samples test the 18 continuous distributions, `int` samples
  the 3 discrete ones. Densities and masses are never compared.
- **Samples can be provided as a whole array, one by one or block by block**, so that detection works on data sets that do
  not fit in memory.

Decisions taken here (challenge them in the review):
- **Two accumulating detectors**, `ContinuousDistributionDetector` and `DiscreteDistributionDetector`. An array is just one
  block, so the three ways of providing the same samples share one code path. Results can be requested at any time, and
  more samples added afterwards.
- **Bounded memory through a weighted summary** (`SampleSummary`). Many of these distributions (Cauchy, logistic, Laplace,
  Weibull, Gumbel, triangular, Student t, F, binomial) have no fixed-size sufficient statistics, so running sums are not
  enough. The summary keeps distinct values with their counts, and is **exact up to 16384 distinct values** (configurable).
  Above that, neighbouring values are merged into their weighted mean, with smaller clusters towards both tails; the
  minimum and the maximum are always kept exactly. Estimates are then approximate, which the documentation must say.
- **Every candidate is evaluated on the same summary**, never mixing exact sums for some and merged values for others:
  a common approximation largely cancels when likelihoods are compared, a mixed one would bias the ranking.
- **Log densities are computed directly**, not as `Math.log(p(x))`, which is `-Infinity` when `p` underflows in a tail.
  They live in the new package-private estimators; the existing distribution classes and interfaces do not change.
- **A candidate that cannot be fitted is left out of the result** (samples outside its support, degenerate samples, too few
  samples, or no finite maximum likelihood). `detect()` returns an empty `Optional` when none can be fitted.
- **No p-value is reported**: that of the Kolmogorov-Smirnov test is not valid when the parameters come from the same data.

Open clarifications: none

## Acceptance criteria coverage

| # | Criterion | Verification method | Covered by tasks | Evidence |
|---|---|---|---|---|
| 1 | "Detect which random distribution fits best by sampling data" | seeded tests in both detector test classes: the generating distribution ranks first | Tasks 11, 12, 13 | text |
| 2 | "Support all distributions defined in #41" | test that each `DistributionType` has an estimator and is detected from its own samples | Tasks 6-13 | text |
| 3 | "estimate all their parameters" | one estimator test per distribution, comparing with the true parameters | Tasks 6-10 | text |
| 4 | derived: samples given as an array, one by one or in blocks give identical results | unit tests in both detector test classes | Tasks 11, 12 | text |
| 5 | derived: memory stays bounded whatever the number of samples, and detection still works | unit tests in `SampleSummaryTest`; one-million-sample tests in Task 13 | Tasks 2, 13 | text |
| 6 | derived: BIC ranks by default, and AIC, AICc and KS distance can be selected | unit tests in `DistributionFitTest` and the detector test classes | Tasks 1, 4, 11 | text |
| 7 | derived: line coverage of new code is at least 80%, with no new Checkstyle, PMD or SpotBugs issue nor dependency | JaCoCo, static analysis, `git diff develop -- pom.xml` | Task 14 | text |
| 8 | derived: the documentation explains detection, its streaming use and its limits | `/iru-update-docs`; Antora build | Task 15 | none |

## Current code state

Java 21 Maven library without dependencies, single package `com.irurueta.statistics`; tests mirror sources (JUnit 5).

- 18 classes implement `ContinuousDistribution` (`p(double)`, `cdf(double)`), 3 implement `DiscreteDistribution` (`p(int)`,
  `cdf(int)`). The interfaces share no parent, and `cdf` declares `MaxIterationsExceededException`.
- Constructors: `UniformDist(a, b)`, `ExponentialDist(beta)` (rate), `CauchyDist(mu, sig)`, `LogisticDist(mu, sig)` (`sig` is
  the standard deviation, scale `s = sig sqrt(3) / pi`), `LognormalDist(mu, sig)`, `RayleighDist(sig)`,
  `WeibullDist(lambda, k)`, `LaplaceDist(mu, b)`, `TriangularDist(a, b, c)` (`c` is the mode), `ParetoDist(xm, alpha)`,
  `GumbelDist(mu, beta)` (maximum), `GammaDist(alpha, beta)` (rate), `BetaDist(alpha, beta)`, `StudentTDist(nu, mu, sig)`,
  `FDist(nu1, nu2)`, `KSDist()`, `NormalDist(mu, sig)`, `ChiSqDist(nu)`, `PoissonDist(lambda)`,
  `BinomialDist(n, successProbability)`, `GeometricDist(successProbability)` (failures before the first success).
- `ChiSqDist.p` throws for `x <= 0`, and `ChiSqDist.cdf` for `x < 0`. `StudentTDist.MIN_NU` is 1e-300.
- `Gamma.gammln(x)` gives the log gamma function. There is no digamma function, minimizer or general root finder.
- `RandomizerType` names randomizers, not distributions, so it is not reused.
- The randomizers built on `new Random(seed)` provide samples of all 21 distributions for the tests.
- Checkstyle flags magic numbers, repeated literals, hidden fields, trailing comments and declaration order. Every file
  needs the license header, and every member Javadoc; *Numerical Recipes* sections are cited where used.
- Builds rewrite `src/main/resources/com/irurueta/statistics/build-info.properties`: never commit a change to it.
- `.secrets.baseline` was already untracked before this work; it is not part of this change.

## Implementation steps

All classes go in `src/main/java/com/irurueta/statistics/`, with a mirrored test class. Tests always use fixed seeds.

### Group 1: Foundations (Parallelizable: yes)

- [x] Task 1. Add the public enums _(java)_ — DistributionType.java, SelectionCriterion.java; tests in
  DistributionTypeTest and SelectionCriterionTest (100% line coverage), no new Checkstyle/PMD/SpotBugs issues.
  Note: `SelectionCriterionTest` is not in the plan; it was added because `SelectionCriterion` had 0% coverage.
  - [x] Task 1.1. `DistributionType`: one value per distribution (`UNIFORM`, `NORMAL`, `EXPONENTIAL`, `CAUCHY`, `LOGISTIC`,
    `LOGNORMAL`, `RAYLEIGH`, `WEIBULL`, `LAPLACE`, `TRIANGULAR`, `PARETO`, `GUMBEL`, `GAMMA`, `CHI_SQUARED`, `BETA`,
    `STUDENT_T`, `F`, `KOLMOGOROV_SMIRNOV`, `POISSON`, `BINOMIAL`, `GEOMETRIC`), with `isDiscrete()` and
    `getParameterCount()` (0 for `KOLMOGOROV_SMIRNOV`, 3 for `TRIANGULAR` and `STUDENT_T`).
  - [x] Task 1.2. `SelectionCriterion`: `BIC`, `AIC`, `AICC`, `KOLMOGOROV_SMIRNOV`. Lower is better for all of them.
  - [x] Task 1.3. `DistributionTypeTest`: 18 continuous and 3 discrete values, and the parameter count of each.
- [x] Task 2. Add the package-private `SampleSummary` _(java)_ — `SampleSummary.java`, tests in `SampleSummaryTest`
  (98.5% line, 98.1% branch coverage), no new Checkstyle/PMD/SpotBugs issues.
  Note: besides the state (compressed only every `capacity` samples), a read compresses its merged copy when it has more
  than `capacity` distinct values, so `size() <= capacity` always. Empty summaries give `NaN` statistics; quantiles
  interpolate linearly between order statistics.
  - [x] Task 2.1. State: sorted distinct values with `long` weights, an unsorted buffer of new values, total count, and the
    capacity (`DEFAULT_CAPACITY = 16384`, minimum 100, otherwise `IllegalArgumentException`). Memory is
    `O(capacity)`; adding a value is amortized `O(log capacity)`.
    ```java
    void add(double value);                       // the caller has checked that it is finite
    long getCount();
    int size();                                   // number of weighted points
    double value(int i);  long weight(int i);     // ascending order
    double min();  double max();  double mean();  double variance();   // variance divided by the count
    double median();  double quantile(double p);
    long maxWeight();                             // largest number of samples at one point
    boolean isExact();                            // false once values have been merged
    double sum(DoubleUnaryOperator f);            // weighted, compensated sum
    ```
  - [x] Task 2.2. When the buffer is full, sort it and merge it with the points, joining equal values without loss (`-0.0`
    equals `0.0`). Only if more than `capacity` distinct values remain, merge neighbours: a cluster that spans the
    cumulative fractions around `q` may hold at most `max(1, c q (1 - q) count)` samples, `c` being chosen from
    `log(count)` so that at most `capacity / 2` points remain (double it and repeat otherwise). The first and last
    points are never merged. Cite the t-digest algorithm (Dunning and Ertl) in the Javadoc.
  - [x] Task 2.3. Reading the summary flushes the buffer but must not change later results: the same samples in the same
    order give the same points whether or not the summary was read in between. Compress only at fixed sample counts, and
    let reads work on a merged view of points and buffer.
  - [x] Task 2.4. `SampleSummaryTest`: exact statistics below capacity; repeated values stay exact for any count; above
    capacity the size is bounded, the count, minimum and maximum are exact, the mean has 1e-10 relative error, and
    quantiles of 1e6 normal and Cauchy values are within 1% in probability; sorted and reversed input; reads in between;
    values near `Double.MAX_VALUE` do not overflow the mean.
- [x] Task 3. Add package-private numerical helpers _(java)_ — tests in DigammaTest, RootFinderTest and NelderMeadTest (100% line
  coverage for the three classes; branches 100%, 97.4% and 100%), no new Checkstyle/PMD/SpotBugs issues.
  - [x] Task 3.1. `Digamma.digamma(x)` for `x > 0`: recurrence up to a threshold, then the asymptotic series. Test against
    `digamma(1) = -0.5772156649015329`, `digamma(0.5) = -1.9635100260214235`, and the recurrence.
  - [x] Task 3.2. `RootFinder.find(DoubleUnaryOperator f, double lower, double upper)`: Brent's method (NR §9.3); requires a
    sign change, otherwise `IllegalArgumentException`; `MaxIterationsExceededException` if it does not converge.
  - [x] Task 3.3. `NelderMead.minimize(ToDoubleFunction<double[]> f, double[] start, double[] step)`: downhill simplex
    (NR §10.5), treating `NaN` and `+Infinity` as worse than any value, with one restart from the solution. Throws
    `MaxIterationsExceededException`. Test with a quadratic, Rosenbrock's function and an infeasible region.
  - Note (Task 3): files `Digamma.java`, `RootFinder.java`, `NelderMead.java` and their `*Test.java`. Deviation from
    NR §10.5: `NelderMead` also requires a small simplex (1e-8 relative), or a collapsed one (1e-14), because a small
    spread of values alone stops at vertices symmetric around the minimum (e.g. `(x-1)^2` from 0 with step 2 would
    return 0, and the restart would repeat it). `RootFinder` also throws `IllegalArgumentException` if `f` is `NaN`.

### Group 2: Result and estimator contract (Parallelizable: yes)

- [x] Task 4. Add the public `DistributionFit<D>` _(java)_ — `DistributionFit.java`, tests in
  `DistributionFitTest` (100% line and branch coverage), no new Checkstyle/PMD/SpotBugs issues.
  Note: `getDistribution()` returns the held instance, not a copy (`D` is unbounded), so each fit must get its own
  instance.
  - [x] Task 4.1. Immutable `final` class with a package-private constructor: `getType()`, `getDistribution()`,
    `getSampleCount()`, `getLogLikelihood()`, `getKolmogorovSmirnovDistance()`, `getBic()`, `getAic()`, `getAicc()` and
    `getScore(SelectionCriterion)`. `BIC = k ln n - 2 ln L`, `AIC = 2k - 2 ln L`,
    `AICc = AIC + 2k(k + 1) / (n - k - 1)`, `+Infinity` when `n <= k + 1`. Say in the Javadoc that scores can only be
    compared between fits of the same samples.
  - [x] Task 4.2. `DistributionFitTest` with hand-computed values, and `n <= k + 1`.
- [x] Task 5. Add the package-private `DistributionEstimator<D>` _(java)_ — `DistributionEstimator.java`,
  `EstimatorTestHelper.java`, tests in
  `EstimatorTestHelperTest` (no executable code in the interface, so no coverage figure), no new Checkstyle/PMD/SpotBugs
  issues.
  Note: `EstimatorTestHelperTest` is not in the plan; it was added to prove the helper with a hand-written `NormalDist`
  and `PoissonDist` estimator (the project has no Mockito). `logP` must be `-Infinity` outside the support.
  `SampleSummary` already joins repeated values, so `assertWeightsAsRepetitions` compares them with copies moved a few
  ulps apart instead.
  - [x] Task 5.1. Define the contract:
    ```java
    interface DistributionEstimator<D> {
        DistributionType getType();
        /** Maximum likelihood estimate, or empty if the distribution cannot be fitted to the samples. */
        Optional<D> estimate(SampleSummary samples) throws MaxIterationsExceededException;
        /** Natural logarithm of the density or mass, finite wherever p is positive, even if p underflows. */
        double logP(double x, D distribution);
        double cdf(double x, D distribution) throws MaxIterationsExceededException;
    }
    ```
    Estimated parameters that are not finite or not valid give an empty result, never an exception.
  - [x] Task 5.2. Add the test helper `EstimatorTestHelper`: `logP` equals `Math.log(p(x))` where `p` does not underflow and
    is finite where it does; moving each parameter by ±1% (when still valid) does not raise the likelihood; estimates from
    20000 seeded samples are within a given tolerance of the true parameters; an estimate from repeated samples equals
    the one from the same distinct samples with weights.

### Group 3: Estimators (Parallelizable: yes)

Each distribution gets a `final` package-private `XEstimator` and an `XEstimatorTest` that uses the helper and checks when
the result is empty. "Positive samples" means that any value `<= 0` gives an empty result. Constant samples give an empty
result for every distribution with a scale that would become 0.

- [x] Task 6. Closed-form continuous estimators _(java)_ — `{Uniform,Normal,Laplace,Exponential,Rayleigh,Lognormal,Pareto,
  KolmogorovSmirnov}Estimator.java` and tests (100% line coverage; branches 80% to 100%), no new Checkstyle/PMD/SpotBugs
  issues.
  Note: `KolmogorovSmirnovEstimator` repeats two private constants of `KSDist` and `ParetoEstimator` its private
  `logRatio`, because existing classes do not change.
  - [x] Task 6.1. `Uniform` (minimum, maximum), `Normal` (mean, square root of the variance divided by `n`) and `Laplace`
    (median, mean absolute deviation from it).
  - [x] Task 6.2. `Exponential` (`1 / mean`, samples `>= 0`) and `Rayleigh` (`sig^2 = mean(x^2) / 2`, positive samples).
  - [x] Task 6.3. `Lognormal` (mean and standard deviation of `ln x`) and `Pareto` (`xm` the minimum,
    `alpha = 1 / mean(ln(x / xm))`), positive samples.
  - [x] Task 6.4. `KolmogorovSmirnov`: nothing to estimate, positive samples; `logP` uses the logarithm of the leading term of
    each series of `KSDist.pdfks`, so that it stays finite.
- [x] Task 7. Continuous estimators that solve one equation, with `RootFinder` _(java)_ —
  `{Gamma,ChiSquared,Weibull,Gumbel}Estimator.java` and tests (95.5% to 100% line, 84% to 92% branch coverage), no new
  Checkstyle/PMD/SpotBugs issues.
  Note: besides the planned shift, `Gumbel` divides the samples by their range so that sums cannot overflow. Gamma and
  chi-squared `logP` use the density formula with Stirling's series for large shapes.
  - [x] Task 7.1. `Gamma`: `ln(alpha) - digamma(alpha) = ln(mean) - mean(ln x)`, `beta = alpha / mean`; positive samples.
  - [x] Task 7.2. `ChiSquared`: `digamma(nu / 2) = mean(ln(x / 2))`; positive samples.
  - [x] Task 7.3. `Weibull`: `sum(x^k ln x) / sum(x^k) - 1 / k = mean(ln x)`, `lambda = mean(x^k)^(1/k)`; positive samples,
    scaled by their maximum to avoid overflow.
  - [x] Task 7.4. `Gumbel`: `beta = mean(x) - sum(x e^(-x/beta)) / sum(e^(-x/beta))`,
    `mu = -beta ln(mean(e^(-x/beta)))`; samples shifted by their minimum to avoid overflow.
- [x] Task 8. Continuous estimators that minimize, with `NelderMead` _(java)_ —
  `{Logistic,Cauchy,StudentT,Beta,F}Estimator.java` and tests (97% to 100% line, 62% to 94% branch coverage), no new
  Checkstyle/PMD/SpotBugs issues.
  Note: deviations: added package-private `LikelihoodMinimizer` (several starts; throws only if all fail),
  `StandardizedSamples` and `LogBeta` (accurate for large parameters), each with a test. Student t and F search
  `ln(1 + 1 / nu)` instead of `ln nu`, as the likelihood is flat in `ln nu` for large `nu`. `Beta` returns empty outside
  `[1e-8, 1e8]`; `F` also returns empty for constant samples.
  - [x] Task 8.1. Work on standardized samples (median and interquartile range, or the standard deviation when that range is
    0) and on logarithms of positive parameters, with starting values from quantiles or moments.
  - [x] Task 8.2. `Logistic` and `Cauchy`. The Cauchy likelihood is unbounded when at least half of the samples are equal:
    return empty (`2 maxWeight() >= count`).
  - [x] Task 8.3. `StudentT`. The likelihood is unbounded for small `nu`: with `m = maxWeight()`, restrict `nu` to
    `[max(0.1, 2 / (n - 1), 2 m / (n - m)), 1e6]`, and return empty if that range is empty. Start from `nu` = 1, 5 and 30
    and keep the best. Document the restriction.
  - [x] Task 8.4. `Beta` (samples strictly inside `(0, 1)`; the objective only needs the means of `ln x` and `ln(1 - x)`) and
    `F` (positive samples; both parameters in `[0.01, 1e6]`, several starts).
- [x] Task 9. `TriangularEstimator` _(java)_ — `TriangularEstimator.java`, tests in `TriangularEstimatorTest` (97.3% line,
  95.5% branch coverage), no new Checkstyle/PMD/SpotBugs issues.
  Note: deviations: the simplex only considers inner modes, on samples standardized to `[0, 1]` from 3 starts; the two
  end cases are solved with `RootFinder`. About 0.2 s per estimate with 20000 distinct values.
  - [x] Task 9.1. For given ends, the best mode is one of the samples, so evaluate all of them in `O(size)` with cumulative
    sums of `ln(x - a)` and `ln(b - x)`. Minimize over `ln(min - a)` and `ln(b - max)`. Compare with the cases `a = c = min`
    and `b = c = max`, which that parametrization cannot reach.
  - [x] Task 9.2. Test against a brute-force grid on 50 samples, and with the mode at each end.
- [x] Task 10. Discrete estimators, for samples `>= 0` _(java)_ — `{Poisson,Geometric,Binomial}Estimator.java` and tests
  (100% line, 90% to 93% branch coverage), no new Checkstyle/PMD/SpotBugs issues.
  Note: the binomial search computes `ln L(n + 1) - ln L(n)` analytically, because differencing two log likelihoods
  cancels at large `n`.
  - [x] Task 10.1. `Poisson` (`lambda` the mean) and `Geometric` (`1 / (1 + mean)`); empty when all samples are 0.
  - [x] Task 10.2. `Binomial`: maximize the profile likelihood over the integer `n >= max`, with success probability
    `mean / n`: double the step until the likelihood falls, then narrow the bracket. There is no finite maximum when the
    variance is not smaller than the mean: return empty. Return empty also when `n` exceeds `Integer.MAX_VALUE` or the
    probability is 1.
  - [x] Task 10.3. `logP` uses `Gamma.gammln`, which accepts the non-integer values of merged points; `cdf` rounds down.

### Group 4: Detectors (Parallelizable: no — Task 12 extends the class added by Task 11)

- [x] Task 11. Add `DistributionDetector<D>` and `ContinuousDistributionDetector` _(java)_ — `DistributionDetector.java`,
  `ContinuousDistributionDetector.java`, tests in `ContinuousDistributionDetectorTest` (line / branch coverage 94.9% /
  95.5% and 100% / 100%), no new Checkstyle/PMD/SpotBugs issues.
  Note: the base constructor and its two abstract methods (`createEstimator`, `distance`) are package-private, so the
  detectors cannot be extended outside the package. The only uncovered lines leave out a candidate that throws
  `MaxIterationsExceededException`: no input was found that triggers it (about 20000 searched), and there is no Mockito
  to force it. About 900 extreme sample sets let no other exception escape. A detection over 16384 points takes about
  60 ms (slowest candidates: triangular and Student t, about 30 ms), so the distance needs no optimisation; `FDist.cdf`
  is monotone and matches its integrated density for degrees of freedom up to 1e6. No test failed because of its seed.
  - [x] Task 11.1. Public abstract `DistributionDetector<D>` holding the summary, the criterion (default `BIC`) and the
    candidate types (default: all of its kind): `getSampleCount()`, `isExact()`, `reset()`, `getCriterion()`,
    `setCriterion(...)`, `getCandidates()`, `setCandidates(Set<DistributionType>)` (rejects an empty set and types of the
    other kind), and:
    ```java
    /** Fits of all candidates that can be fitted, best first. */
    public List<DistributionFit<D>> fit();
    /** Best fit, or empty if no candidate can be fitted. */
    public Optional<DistributionFit<D>> detect();
    /** Fit of one distribution, that is, the estimate of its parameters. */
    public Optional<DistributionFit<D>> fit(final DistributionType type);
    ```
    A candidate needs more samples than parameters. One that throws `MaxIterationsExceededException`, or whose likelihood
    is not finite, is left out. Ties are resolved by fewer parameters, then by the order of the enum. Constructors: `()` and
    `(int capacity)`.
  - [x] Task 11.2. `ContinuousDistributionDetector`: `add(double)`, `add(double[])` and `add(double[], int offset, int length)`.
    `NaN` and infinite values throw `IllegalArgumentException`, checking the whole block first so that a rejected block adds
    nothing. The selection of estimators is an exhaustive `switch` without `default`, as in `Randomizer.create`.
  - [x] Task 11.3. The Kolmogorov-Smirnov distance is the largest difference between the fitted cdf and the empirical one, just
    before and at each point. Document that merged points add at most the fraction of samples of the largest cluster.
  - [x] Task 11.4. `ContinuousDistributionDetectorTest`: array, one by one and blocks of uneven size give identical fits, below
    and above the capacity; adding samples after a detection; each criterion; candidates; `reset`; invalid values, ranges
    and `null`; no samples, one sample and constant samples; and the documented tie order.
- [x] Task 12. Add `DiscreteDistributionDetector` _(java)_ — `DiscreteDistributionDetector.java`, tests in
  `DiscreteDistributionDetectorTest` (100% line and branch coverage), no new Checkstyle/PMD/SpotBugs issues.
  Note: merged points need not be integers, so the distance groups the points by their ceiling and compares at that
  integer and the one before it, which is the planned comparison for integer points.
  - [x] Task 12.1. The same three `add` methods with `int`. For the distance, compare both cdfs only at integers: at each point
    and at the integer before it.
  - [x] Task 12.2. `DiscreteDistributionDetectorTest` with the cases of Task 11.4 that apply; negative samples give no fit.

### Group 5: Verification and documentation (Parallelizable: no — each task needs the previous one)

- [x] Task 13. Add end-to-end detection tests in both detector test classes _(java)_
  - [x] Task 13.1. For each of the 21 types, 20000 values of its randomizer with a fixed seed: the type ranks first with BIC,
    and its parameters are close to the true ones. Choose parameters at which the distribution is not a special case of
    another (for example `GammaDist(3, 1.5)`, `WeibullDist(2, 1.5)`, `StudentTDist(5, 1, 2)`).
  - [x] Task 13.2. Special cases go to the simpler distribution: exponential over gamma and Weibull, Rayleigh over Weibull,
    chi-squared over gamma, normal and Cauchy over Student t. If a seed fails, find out why before changing it: BIC has a
    small but real error rate, and the explanation goes in the task note.
  - [x] Task 13.3. One million samples added in blocks, so that points are merged: normal, exponential, Cauchy, uniform and
    Weibull are still detected, with the size of the summary bounded. Keep the whole suite reasonably fast, and record the
    time of a detection in the task note.
  - Note (Task 13): tests added to `ContinuousDistributionDetectorTest` and `DiscreteDistributionDetectorTest`; full
    suite 3223 tests, 0 failures (38 s), no new Checkstyle/PMD/SpotBugs issues. A detection of the 18 continuous
    candidates over 20000 values takes about 55 to 100 ms, and adding a million samples in blocks and detecting them
    0.15 to 0.2 s. The bound of the summary size is covered by `SampleSummaryTest`, since the size is not public;
    13.3 asserts `isExact()` is false. Diagnosed failure: the one-million test first used `ExponentialDist(0.5)`, which
    is exactly chi squared with 2 degrees of freedom, so two one-parameter fits tie and noise decides (chi squared
    `nu` = 1.9986 won by 0.17 in log likelihood). The rate is now 1.5. No seed or tolerance was changed.
- [x] Task 14. Verify the whole change _(java)_
  - [x] Task 14.1. Through `iru-gate-runner`: full unit suite; at least 80% line coverage of every new class; Checkstyle, PMD
    and SpotBugs with 0 new issues compared with `develop`; Javadoc build; license headers.
  - [x] Task 14.2. Check with `git diff develop --stat` that no existing production class nor `pom.xml` has changed.
  - Note (Task 14): 3223 tests, 0 failures; line coverage of the new classes 94.9% to 100% (branches 62.5% to 100%,
    lowest `LogisticEstimator`), project 99.2% line and 95.4% branch; Checkstyle, PMD and SpotBugs 0 issues; Javadoc
    build passes (its only warning is the old one in `Gamma`); 70 of 70 new files have the license header.
    `git diff develop --stat` shows only the generated `build-info.properties`, which is not to be committed.

- [x] Task 15. Document the change
  - [x] Task 15.1. Run `/iru-update-docs` on `docs/modules/ROOT/pages/`. New page `distribution-detection.adoc`, linked from
    `nav.adoc` and `index.adoc`: detection from an array, one by one and in blocks, with one Java example of each; criteria
    and candidates; estimating one distribution; when a candidate is left out; and the limits (approximation above the
    capacity, restrictions of Student t and F, no p-value, small samples). New page
    `distribution-detection-algorithm.adoc` under Algorithms: estimator equations, criteria and summary. In
    `whats-new.adoc`: an Unreleased entry.
  - [x] Task 15.2. Add one example to `README.md` and an entry to `CHANGELOG.md`, Unreleased / Added.
  - [x] Task 15.3. Add a detection paragraph to the architecture section of `CLAUDE.md`.
  - [x] Task 15.4. Run `cd docs && npx antora antora-playbook.yml`: no errors or warnings.
  - Note (Task 15): new pages `distribution-detection.adoc` and `distribution-detection-algorithm.adoc`; `nav.adoc`,
    `index.adoc`, `whats-new.adoc`, `README.md`, `CHANGELOG.md` and `CLAUDE.md` updated. The Java examples of the new
    page and of `README.md` compile and run against `target/classes` (checked outside the repository). Antora build
    with no errors or warnings; 8 Mermaid diagrams pass. No external documentation system was updated.
    `package-info.java` still does not mention detection, to leave existing production sources untouched.

