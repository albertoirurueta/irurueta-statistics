# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project adheres to
[Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [1.5.0] - 2027-01-01

### Added

- 19 randomizers, one for each distribution other than the uniform and normal ones: `ExponentialRandomizer`,
  `CauchyRandomizer`, `LogisticRandomizer`, `LognormalRandomizer`, `RayleighRandomizer`, `WeibullRandomizer`,
  `LaplaceRandomizer`, `TriangularRandomizer`, `ParetoRandomizer`, `GumbelRandomizer`, `GammaRandomizer`,
  `ChiSqRandomizer`, `BetaRandomizer`, `StudentTRandomizer`, `FRandomizer`, `KSRandomizer`, `PoissonRandomizer`,
  `BinomialRandomizer` and `GeometricRandomizer`.
- `DistributionRandomizer`, the abstract base class of those randomizers.
- A `RandomizerType` value for each of them, supported by `Randomizer.create`.
- 19 probability distributions: `UniformDist`, `ExponentialDist`, `CauchyDist`, `LogisticDist`, `LognormalDist`,
  `RayleighDist`, `WeibullDist`, `LaplaceDist`, `TriangularDist`, `ParetoDist`, `GumbelDist`, `GammaDist`,
  `BetaDist`, `StudentTDist`, `FDist`, `KSDist`, `PoissonDist`, `BinomialDist` and `GeometricDist`.
- `ContinuousDistribution` and `DiscreteDistribution` interfaces, implemented by all distributions, including
  `NormalDist` and `ChiSqDist`.
- `Copyable` interface and copy constructors on all distributions, which are now serializable; `Gamma` is
  serializable too.
- `Beta`, with the regularized incomplete beta function `betai` and its inverse `invbetai`.
- `ChiSqDist.getMean` and `ChiSqDist.getVariance`.
- Randomizers with parameters accept the matching distribution object in constructors, in `setDistribution` (with
  `getDistribution`) and in every sample request. `UniformRandomizer` accepts a `UniformDist` in sample requests.
- `ParametricRandomizer`, the abstract base class of the randomizers whose parameters are kept in a distribution.
- Distribution detection: `ContinuousDistributionDetector` and `DiscreteDistributionDetector`, with their base class
  `DistributionDetector`, estimate by maximum likelihood the parameters of every distribution and rank the fits
  (`DistributionFit`) according to a `SelectionCriterion` (BIC by default, AIC, AICc or Kolmogorov-Smirnov distance).
  `DistributionType` names the distributions. Samples can be given as an array, one by one or in blocks, and memory
  does not depend on their number: results are exact up to 16384 distinct values and approximate above that.

### Changed

- The build of a release version now fails if it depends on SNAPSHOT versions (`maven-enforcer-plugin`).
- `new GaussianRandomizer(null)` no longer compiles, because the constructor that receives a `NormalDist` makes a
  literal `null` ambiguous. Write `new GaussianRandomizer((Random) null)`, which still throws `NullPointerException`.

### Fixed

- `Gamma.invgammp`, and therefore `ChiSqDist.invcdf`, returned wrong values for probabilities below about 1e-19 and
  could return `NaN`. The iteration now keeps the solution inside a bracket and runs until it converges.
- `Gamma.factln` and `Gamma.factrl` could return wrong values when first called from several threads at once.
- `ChiSqDist.cdf` threw `MaxIterationsExceededException` for ordinary inputs below 200 degrees of freedom, because
  the series used by `Gamma` compared the shape parameter, instead of the number of iterations, with the limit of
  100 iterations. `ChiSqDist.invcdf`, `Gamma.gammp`, `Gamma.gammq` and `Gamma.invgammp` were affected too.
- From 200 degrees of freedom, `ChiSqDist.cdf` returned `-0.0` instead of `1.0` for large `x`, and `Gamma.gammq`
  returned `-0.0` instead of `1.0` for very small `x`, because the wrong tail was chosen when the quadrature
  underflowed to zero.

## [1.4.2] - 2026-12-12

### Changed

- Fixed all Checkstyle, PMD and SpotBugs findings in `src/main/java` (magic numbers extracted into named constants,
  indentation, redundant modifiers, constructors no longer throw after partially initializing, no change in numeric
  results).
- Wired `maven-checkstyle-plugin` and `maven-pmd-plugin` into `<build>` in `pom.xml` and added
  `spotbugs-exclude.xml`, so the analysis tools use the project ruleset from the command line.
- Renamed the parameters of `NormalDist.setMean` and `NormalDist.setStandardDeviation` to `mean` and
  `standardDeviation`.
- Applied the Java code conventions (member ordering, `var` type inference, test method naming) to production and
  test code; no API or behaviour change.

## [1.4.1] - 2026-11-12

### Changed

- Raised the minimum Java version from 17 to 21 (`maven.compiler.source`/`maven.compiler.target`). Consumers need
  a JDK 21 runtime to use the library.

## [1.4.0] - 2026-07-05

### Added

- Antora-based documentation site under `docs/`, covering installation, random generation, distributions, and the
  underlying gamma-function, error-function, chi-squared-distribution, and normal-distribution algorithms.

### Changed

- Overhauled `README.md` and updated the GitHub Actions workflow definitions. This release contains no changes to
  library source or tests.

## [1.3.4] - 2025-09-18

### Changed

- Updated GitHub Actions workflow definitions, `README.md`, and `mvnsettings.xml`. CI/tooling only, no source
  changes.

## [1.3.3] - 2025-09-17

### Changed

- Removed the now-unused Sonatype OSSRH snapshot repository/`distributionManagement` configuration from `pom.xml`
  and bumped the JUnit Jupiter test dependency to 5.13.4.

## [1.3.2] - 2024-10-18

### Changed

- Explicitly scoped the JUnit Jupiter dependency to `test`, and refactored `BuildInfo`'s internal fields and
  resource-loading code (dropped the `m` field-name prefix, adopted `var`). No behavior change.

## [1.3.1] - 2024-10-13

### Changed

- Release housekeeping only (version bump and workflow/README tweaks); no source changes.

## [1.3.0] - 2024-10-13

### Added

- New `GaussianRandomizer(double mean, double standardDeviation)` convenience constructor.

### Changed

- Migrated the build from Java 7 to Java 17, and the test suite from JUnit 4/Hamcrest to JUnit 5.
- Modernized code style throughout the package: adopted `var` type inference and dropped the Hungarian-notation
  `m` field-name prefix convention.

## [1.2.0] - 2023-11-12

### Changed

- Fixed SonarLint-flagged Javadoc and style issues across `ChiSqDist`, `Erf`, `Gamma`, `GaussianRandomizer`,
  `Randomizer`, `RandomizerType`, and their tests. Javadoc/formatting only, no behavior change.
- Added a `manual_develop.yml` CI workflow.

## [1.1.0] - 2021-12-10

### Changed

- Migrated the CI pipeline to GitHub Actions.
- Tightened the relative-error tolerance in `GaussianRandomizerTest` to fix an intermittent test failure.
- Updated `README.md`.

## [1.0.0] - 2021-12-07

Initial release.

### Added

- `UniformRandomizer` and `GaussianRandomizer` for generating uniformly and Gaussian-distributed pseudo-random
  booleans, ints, longs, floats, and doubles, built on the `Randomizer` abstraction and `RandomizerType`.
- `NormalDist` and `ChiSqDist` distribution classes exposing p.d.f. (`p`), c.d.f. (`cdf`), and inverse c.d.f.
  (`invcdf`), both as static and instance methods.
- `Gamma` and `Erf` special functions (factorials, beta function, incomplete gamma function and its inverse,
  error function and its inverse) underlying the distribution classes.
- `NormalDist.propagate` for non-linear propagation of Gaussian uncertainty through an arbitrary differentiable
  function.
- `MaxIterationsExceededException` / `StatisticsException` for convergence failures in the numerical routines.
- `BuildInfo` singleton exposing build metadata (version, commit, branch) embedded at build time.

[Unreleased]: https://github.com/albertoirurueta/irurueta-statistics/compare/1.5.0...HEAD
[1.5.0]: https://github.com/albertoirurueta/irurueta-statistics/compare/1.4.2...1.5.0
[1.4.2]: https://github.com/albertoirurueta/irurueta-statistics/compare/1.4.1...1.4.2
[1.4.1]: https://github.com/albertoirurueta/irurueta-statistics/compare/1.4.0...1.4.1
[1.4.0]: https://github.com/albertoirurueta/irurueta-statistics/compare/1.3.4...1.4.0
[1.3.4]: https://github.com/albertoirurueta/irurueta-statistics/compare/1.3.3...1.3.4
[1.3.3]: https://github.com/albertoirurueta/irurueta-statistics/compare/1.3.2...1.3.3
[1.3.2]: https://github.com/albertoirurueta/irurueta-statistics/compare/1.3.1...1.3.2
[1.3.1]: https://github.com/albertoirurueta/irurueta-statistics/compare/1.3.0...1.3.1
[1.3.0]: https://github.com/albertoirurueta/irurueta-statistics/compare/1.2.0...1.3.0
[1.2.0]: https://github.com/albertoirurueta/irurueta-statistics/compare/1.1.0...1.2.0
[1.1.0]: https://github.com/albertoirurueta/irurueta-statistics/compare/1.0.0...1.1.0
[1.0.0]: https://github.com/albertoirurueta/irurueta-statistics/releases/tag/1.0.0
