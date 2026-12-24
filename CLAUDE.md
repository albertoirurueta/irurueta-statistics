# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project overview

`irurueta-statistics` is a small, dependency-free Java 21 library (Maven, `com.irurueta:irurueta-statistics`) providing pseudo-random number generation and common statistical distributions. All production code lives under the single package `com.irurueta.statistics` in `src/main/java`; tests mirror it in `src/test/java` (one `*Test.java` per class with executable code, plus the `SerializationHelper` test utility, JUnit 5).

## Common commands

```bash
mvn test                                   # run the full unit test suite
mvn test -Dtest=ChiSqDistTest              # run a single test class
mvn test -Dtest=ChiSqDistTest#testCdf      # run a single test method
mvn package                                # build the jar, runs JaCoCo agent
mvn clean jacoco:prepare-agent test jacoco:report   # generate coverage report (target/site/jacoco)
mvn clean compile checkstyle:checkstyle pmd:pmd spotbugs:spotbugs  # static analysis (Checkstyle/PMD/SpotBugs)
mvn checkstyle:check@member-ordering       # member ordering of production and test sources (fails on violations)
mvn site                                   # full Maven site (javadoc, coverage, static analysis reports)
```

Checkstyle config is `checkstyle.xml` at the repo root (120-char line limit, mandatory package-info Javadoc, no tabs, etc.) — reports go to `target/checkstyle-result.xml`, `target/pmd.xml`, `target/spotbugsXml.xml`.

`maven-enforcer-plugin` (`requireReleaseDeps`, `onlyWhenRelease`) fails any build from `validate` on when the project
version is a release and any dependency is a SNAPSHOT. `-SNAPSHOT` builds are not affected.

Antora documentation source lives in `docs/modules/ROOT`; build it locally with:

```bash
cd docs && npx antora antora-playbook.yml
```

Each of the 21 distributions has its own page (`<slug>-distribution.adoc`; normal and chi-squared keep
`*-distribution-algorithm.adoc`), and `continuous-distributions-algorithm.adoc` and
`discrete-distributions-algorithm.adoc` are overviews. After `mvn -q compile`, from `docs/`, `npm run figures`
regenerates the figures of `docs/scripts/figures/FigureGenerator.java`, and `npm run examples` (or `examples:check`)
regenerates (or verifies) the output of the examples in `docs/modules/ROOT/examples`; never edit their `.txt` files by
hand.

## Architecture

The library is organized around two independent concerns: randomizers, and distributions built on shared special functions.

**Randomizers** (`Randomizer` abstract class → `UniformRandomizer`, `GaussianRandomizer`, `DistributionRandomizer`): wrap a `java.util.Random` (or `SecureRandom`) instance and expose typed `next*`/`fill`/`next*s` generation methods. `Randomizer.create(...)` is a factory with an exhaustive `switch` over `RandomizerType` (no `default`, so a new type without a randomizer does not compile; a `null` type gives a `UniformRandomizer`); `GaussianRandomizer` layers mean/standard-deviation parameters on top of `Random.nextGaussian()`, while `UniformRandomizer` delegates directly to the underlying `Random`/`SecureRandom` methods.

Every other distribution has a `final` `*Randomizer` extending the abstract `DistributionRandomizer`, which derives integers (truncated towards zero and saturated), floats and booleans from `nextDouble()`. All but `KSRandomizer`, which has no parameters and extends it directly, do so through the abstract `ParametricRandomizer<D>`, which holds the sample requests that receive a distribution; its subclasses implement `getDistribution` (a new instance), `setDistribution` (copies), `nextDouble()`, `getType()` and `generate(D)`, which reads only its argument and consumes the internal random exactly as `nextDouble()` does, and may override `requireValid(D)` (`ChiSqRandomizer`). `GaussianRandomizer` (same constructors, setter, getter and requests with a `NormalDist`) and `UniformRandomizer` (requests with a `UniformDist` only) declare those overloads themselves. Requests do not copy the distribution, and validate it before the array length and before consuming random values. Each `DistributionRandomizer` subclass with parameters keeps them in the matching `*Dist`, which validates them (`ChiSqRandomizer` adds its own checks), declares `DEFAULT_*` constants, never returns `NaN`, and takes uniform values from `nextOpenUniform()`, never from `nextDouble()` of the internal random, which can return 0. Closed-form inverse cdfs are used where they exist; gamma, chi-squared, beta, Student t and F use the package-private `GammaSampler` (Marsaglia and Tsang), working with logarithms to avoid underflow; Poisson and binomial use Hörmann's transformed rejection for large means. Tests of randomizers always seed the `Random` and compare the empirical cdf with the distribution through `RandomizerTestHelper`. The multivariate Gaussian randomizer lives in irurueta-algebra (same package, `MultivariateGaussianRandomizer`) — never add a class with that name here.

**Distributions**: every distribution implements `ContinuousDistribution` or `DiscreteDistribution` (both `Serializable`, with `p`, `cdf`, `invcdf`, `getMean`, `getVariance`) and `Copyable<T>` (`copy`, `copyFrom`, `copyTo`, plus a copy constructor; contract in the `Copyable` Javadoc). Continuous: `NormalDist`, `ChiSqDist`, `UniformDist`, `ExponentialDist`, `CauchyDist`, `LogisticDist`, `LognormalDist`, `RayleighDist`, `WeibullDist`, `LaplaceDist`, `TriangularDist`, `ParetoDist`, `GumbelDist`, `GammaDist`, `BetaDist`, `StudentTDist`, `FDist`, `KSDist`. Discrete: `PoissonDist`, `BinomialDist`, `GeometricDist`. Each offers the evaluations both as static methods (evaluation point first, then parameters in constructor order) and as instance methods that delegate to them; `KSDist` has no parameters, so its static methods are `pdfks`, `pks`, `qks`, `invpks`, `invqks`. The multivariate normal distribution lives in irurueta-algebra (same package, `MultivariateNormalDist`), because it needs matrices and irurueta-algebra depends on this library — never add a class with that name here.

Conventions: outside the support `p` is 0 and `cdf` is 0 or 1 (no exception); `invcdf` accepts only `0 < p < 1`; moments are `NaN` when undefined and `+Infinity` when divergent; discrete `cdf(k)` is `P(X <= k)` (*Numerical Recipes* uses `P(X < k)`). `ChiSqDist` keeps its older behaviour (throws for negative values, accepts `p = 0`). New distribution classes are `final` and validate parameters with the package-private `DistributionValidator`.

**Detection**: `ContinuousDistributionDetector` (`double`, 18 types) and `DiscreteDistributionDetector` (`int`, 3 types) extend `DistributionDetector<D>`, accumulate samples (value, array or block) and rank maximum likelihood fits (`DistributionFit`) by `SelectionCriterion` (BIC by default; lower is better; ties go to fewer parameters, then `DistributionType` order). Samples are kept in the package-private `SampleSummary` (distinct values with counts, merged t-digest style above 16384 of them), and every candidate is evaluated on that same summary. Each `DistributionType` has a package-private `*Estimator` implementing `DistributionEstimator<D>`, which computes log densities directly (never `Math.log(p(x))`) and returns empty, without exceptions, for samples it cannot fit; they solve their equations with `RootFinder` or `NelderMead`. Existing distribution classes know nothing about detection. A new distribution needs a `DistributionType` value, an estimator, a case in both `createEstimator` switches and an `*EstimatorTest` using `EstimatorTestHelper`. Detectors are not thread safe.

**Special functions**: `Erf` (error function and inverse), `Gamma` (log gamma, factorials, incomplete gamma `gammp`/`gammq`/`invgammp`) and `Beta` (incomplete beta `betai`/`invbetai`). `Gamma extends GaussLegendreQuadrature`, inheriting the quadrature tables (`Y`, `W`, `N_GAU`) used for large arguments (`ASWITCH` threshold); `Beta` uses the same tables when both parameters exceed 3000. `Gamma` caches `gln` and factorial tables, and `ChiSqDist` holds a per-instance `Gamma` to reuse across calls. Discrete `invcdf` for Poisson and binomial uses `DiscreteQuantileSearch`.

Known accuracy limits: `Beta.betai` loses precision when one parameter is very large and the other is 3000 or less (about 4e-7 relative at 1e8), inherited by `BetaDist`, `FDist`, `BinomialDist`; the `BinomialDist` mass has about 2e-6 relative error at n = 1e9. `StudentTDist` rejects degrees of freedom below `StudentTDist.MIN_NU` (1e-300).

Most of this traces back to *Numerical Recipes, 3rd Edition* (class Javadocs cite the section, e.g. §6.14.1 for `NormalDist`, §6.4 for `Beta`, §6.2.2 for `Erf`) — when modifying the numerical algorithms, cross-check against that reference rather than re-deriving from scratch.

`NormalDist.propagate(...)` implements non-linear propagation of Gaussian uncertainty through an arbitrary differentiable 1D function via a `DerivativeEvaluator` callback interface (evaluate value + derivative at the mean), following a first-order Taylor/Jacobian approximation (ported from `propagateUncertainty.m`, referenced in the Javadoc).

Numerically unstable inputs to the incomplete gamma and beta routines can fail to converge; this surfaces as a checked `MaxIterationsExceededException` (extends `StatisticsException`, the package's base checked exception) from `Gamma.gammp`/`gammq`/`invgammp`, `Beta.betai`/`invbetai` and the `cdf`/`invcdf` of `ChiSqDist`, `GammaDist`, `BetaDist`, `StudentTDist`, `FDist`, `PoissonDist` and `BinomialDist`. The interfaces declare it, so callers using them must handle or propagate it.

`BuildInfo` is a singleton (soft-referenced) that reads `build-info.properties`, a resource generated at build time by the `groovy-maven-plugin` execution in `pom.xml` (captures version/commit/branch from CI env vars); it has no bearing on the statistical/randomizer logic.

## Code conventions

The full rules live in `.claude/skills/iru-java-code-one-task/reference/` (`class-member-ordering.md`,
`mandatory-rules.md`, `code-style.md`, `testing.md`); this is the summary to keep new code consistent.

- **Member ordering** (production and test classes): static constants, static fields, instance fields,
  constructors, methods, nested types. Within each band order members `public`, `protected`, package-private,
  `private`. Overloads of the same method name stay contiguous. Private helpers live in the private band, not next
  to their caller. In test classes: constants, fields, lifecycle methods, tests, private helpers, nested types.
  **New members are inserted in their band, never appended at the end of the class**: in a test class a new test
  goes before the first private helper. Overloads share one visibility; a less visible helper gets its own name.
  `checkstyle-ordering.xml` enforces all of this on production **and test** sources (`DeclarationOrder`,
  `OverloadMethodsDeclarationOrder`, `InnerTypeLast` and `MatchXpath` rules for the visibility order of methods and
  constructors and for lifecycle methods before tests). Its `member-ordering` execution runs in the `validate`
  phase, so any `mvn` build from `validate` on (`compile`, `test`, `package`) fails on a violation; run it alone
  with `mvn checkstyle:check@member-ordering`. The same rules are in `checkstyle.xml`: change both files together.
- **Type inference**: use `final var` (or `var` when the variable is reassigned) for every local whose type can be
  inferred, including `for` loop indices. Exceptions: uninitialised declarations (e.g. `double sum;` in the
  Numerical Recipes routines), cases needing a specific numeric width, or a required supertype.
- **Parameters** are declared `final`.
- **Test naming**: `methodBeingTested_whenCondition_expectedResult` (use `constructor` for constructors), one
  scenario per test method, each with a one-line Javadoc, using JUnit assertions. `checkstyle.xml` does not scan
  test sources, so this is a review convention.
