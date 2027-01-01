# Implementation plan: Random generators for other well known distributions

## Task summary

Source: GitHub issue #39
Base branch: develop
Evidence: text; target: pr

`Randomizer` only has uniform and Gaussian implementations. Issue #41 added 19 distributions, so 19 of the 21
distributions of the library (all but `UniformDist` and `NormalDist`) have no random generator. Add one randomizer class
for each of them, each with its own `RandomizerType` and reachable through `Randomizer.create`.

User decisions:
- **One class per distribution** (`GammaRandomizer`, `PoissonRandomizer`, ...), like `GaussianRandomizer`.
- **Dedicated sampling algorithms** where the inverse cdf has no closed form; closed-form inverses elsewhere.
- **Multivariate Gaussian**: validate the class irurueta-algebra already has, and file an issue there only if it is wrong.
  Result: `com.irurueta.statistics.MultivariateGaussianRandomizer` (irurueta-algebra `master`) is correct. With 2 million
  samples in 1, 2, 3 and 5 dimensions, mean and covariance are within 2.6 standard errors and the Mahalanobis distances
  have the chi-squared mean and variance; asymmetric, indefinite, singular and `NaN` covariances are rejected. No issue is
  filed and no work is needed here.

Decisions taken here (challenge them in the review):
- **A public abstract class `DistributionRandomizer extends Randomizer`** holds what the 19 classes share, so each one only
  implements `nextDouble()` and `getType()`. `UniformRandomizer` and `GaussianRandomizer` are not modified.
- **Integers**: `nextInt()` and `nextLong()` truncate `nextDouble()` towards zero, as `GaussianRandomizer` does, and
  saturate at the limits of the type. Discrete values are exact in a `double`, so nothing is lost for them.
- **Booleans**: `nextBoolean()` is true with probability 1/2, as in the existing randomizers. `nextBoolean(threshold)` is
  true when a generated value is lower than the threshold, as in `GaussianRandomizer`.
- **New classes are `final`** and keep their parameters in an instance of the matching `*Dist`, which validates them.
- **Default parameters** are the standard form of each distribution (table below), needed by `Randomizer.create(type)`.
- **`Randomizer.create(null, random)` still returns a uniform randomizer**, as today.
- **No checked exceptions**: no sampler calls an `invcdf` that can throw `MaxIterationsExceededException`.

Open clarifications: none

## Acceptance criteria coverage

| # | Criterion | Verification method | Covered by tasks | Evidence |
|---|---|---|---|---|
| 1 | "Support all distributions defined in #41" | unit tests, one `*RandomizerTest` per class | Tasks 4-22 | text |
| 2 | derived: every `RandomizerType` can be created with `Randomizer.create` | unit test over all enum values in `RandomizerTest` | Task 23 | text |
| 3 | derived: generated values follow the matching distribution | unit tests comparing the empirical cdf with `*Dist.cdf` | Tasks 3-22 | text |
| 4 | derived: the behaviour of the existing randomizers does not change | existing `RandomizerTest`, `UniformRandomizerTest`, `GaussianRandomizerTest` | Tasks 1, 23, 24 | text |
| 5 | "irurueta-algebra, will support multivariate gaussian distribution, so it should have a randomizer for that distribution too" | already verified during planning (see Task summary); reported in the pull request | Task 24 | text |
| 6 | derived: no new dependency, at least 80% line coverage of new code, no new static analysis finding | `git diff develop -- pom.xml`, JaCoCo, Checkstyle, PMD, SpotBugs | Task 24 | text |
| 7 | derived: the documentation describes the new randomizers and their algorithms | `/iru-update-docs`, Antora build | Task 25 | none |

## Current code state

Java 21 Maven library without dependencies, single package `com.irurueta.statistics`; tests mirror sources 1:1 (JUnit 5).

- `Randomizer` (abstract): wraps a `java.util.Random`; abstract `nextBoolean`, `nextInt`, `nextLong`, `nextFloat`,
  `nextDouble`, `getType`; concrete `fill(array)` and `next*s(length)`. `create(type, random)` returns a
  `GaussianRandomizer` for `GAUSSIAN_RANDOMIZER` and a `UniformRandomizer` for anything else.
- `RandomizerType`: `UNIFORM_RANDOMIZER`, `GAUSSIAN_RANDOMIZER`.
- `GaussianRandomizer`: the model to follow. `DEFAULT_*` constants; constructors `()`, `(params)`, `(Random)`,
  `(Random, params)`; getters and setters; `nextBoolean(threshold)`, `fill(boolean[], threshold)`,
  `nextBooleans(length, threshold)`.
- `*Dist` classes: validate their parameters in constructor and setters. One setter is joint:
  `TriangularDist.setParameters(a, b, c)`. `ChiSqDist` accepts `NaN` and infinity; the other classes do not.
- `DistributionValidator` (package-private): `requireFinite`, `requirePositive`, `requireProbability`.
- `Gamma.gammln(double)`: static, no iterations. `KSDist.invpks(double)`: throws no checked exception.
- Mockito is not a dependency and must not be added: a private static nested subclass inside the test replaces it.
- Checkstyle flags magic numbers (other than ±2, ±1, ±0.5, 0), repeated string literals, hidden fields, trailing comments
  and declaration order. License header on every file.
- Builds rewrite `src/main/resources/com/irurueta/statistics/build-info.properties`: never commit a change to it.
- `.secrets.baseline` was already untracked before this work; it is not part of this change.

### Rules common to every randomizer (Tasks 4-22)

1. `public final class XRandomizer extends DistributionRandomizer`, with a `private final XDist distribution` field.
2. `public static final` `DEFAULT_*` constants with the values of the table, and four constructors: `()`, `(params)`,
   `(Random)` and `(Random, params)`. A `null` `Random` throws `NullPointerException`; invalid parameters throw
   `IllegalArgumentException`. `KSRandomizer` has no parameters, so only `()` and `(Random)`.
3. Getter and setter per parameter, with the names of the matching `*Dist`, delegating to `distribution`.
4. Override only `nextDouble()` and `getType()`. Never return `NaN`.
5. Uniform values come from `nextOpenUniform()`, never from `nextDouble()` of the internal random, which can return 0.
6. Javadoc on everything: parameters, support, algorithm with its reference, and what happens when a value overflows.
7. Own test class `XRandomizerTest`: constructors and setters (valid and invalid, `null` random), `getType`, same seed gives
   the same sequence, every value inside the support, and the empirical distribution for the default parameters and for
   every parameter set named in the task, through `RandomizerTestHelper`. **Always seed the `Random`** so no test is flaky.
   If a comparison fails, find out why; do not change the seed or loosen the tolerance to make it pass.

| Randomizer | `RandomizerType` | Defaults |
|---|---|---|
| `ExponentialRandomizer` | `EXPONENTIAL_RANDOMIZER` | β = 1 |
| `CauchyRandomizer` | `CAUCHY_RANDOMIZER` | μ = 0, σ = 1 |
| `LogisticRandomizer` | `LOGISTIC_RANDOMIZER` | μ = 0, σ = 1 (standard deviation) |
| `LognormalRandomizer` | `LOGNORMAL_RANDOMIZER` | μ = 0, σ = 1 |
| `RayleighRandomizer` | `RAYLEIGH_RANDOMIZER` | σ = 1 |
| `WeibullRandomizer` | `WEIBULL_RANDOMIZER` | λ = 1, k = 1 |
| `LaplaceRandomizer` | `LAPLACE_RANDOMIZER` | μ = 0, b = 1 |
| `TriangularRandomizer` | `TRIANGULAR_RANDOMIZER` | a = 0, b = 1, c = 0.5 |
| `ParetoRandomizer` | `PARETO_RANDOMIZER` | xₘ = 1, α = 1 |
| `GumbelRandomizer` | `GUMBEL_RANDOMIZER` | μ = 0, β = 1 |
| `GammaRandomizer` | `GAMMA_RANDOMIZER` | α = 1, β = 1 |
| `ChiSqRandomizer` | `CHI_SQUARED_RANDOMIZER` | ν = 1 |
| `BetaRandomizer` | `BETA_RANDOMIZER` | α = 1, β = 1 |
| `StudentTRandomizer` | `STUDENT_T_RANDOMIZER` | ν = 1, μ = 0, σ = 1 |
| `FRandomizer` | `F_RANDOMIZER` | ν₁ = 1, ν₂ = 1 |
| `KSRandomizer` | `KOLMOGOROV_SMIRNOV_RANDOMIZER` | none |
| `PoissonRandomizer` | `POISSON_RANDOMIZER` | λ = 1 |
| `BinomialRandomizer` | `BINOMIAL_RANDOMIZER` | n = 1, p = 0.5 |
| `GeometricRandomizer` | `GEOMETRIC_RANDOMIZER` | p = 0.5 |

## Implementation steps

After each group, validate once through the `iru-gate-runner` agent: full unit suite (`iru-java-test`), coverage of the
new classes (`iru-java-coverage`, at least 80%) and static analysis (`iru-java-code-quality`) with no new findings.

### Group 1: Shared building blocks (Parallelizable: no — Task 3 is tested with the helper of Task 2)

- [x] Task 1. Add the randomizer types and the common base class _(java)_ — `RandomizerType`, `DistributionRandomizer`; tests in `DistributionRandomizerTest` (100% line and branch coverage, no new Checkstyle/PMD/SpotBugs issues). The zero-skipping uniform is also available as package-private static `openUniform(Random)`, used by `GammaSampler`.
  - [x] Task 1.1. Add the 19 constants of the table to `RandomizerType.java`, after the existing two and in table order, each
    with Javadoc. The existing constants keep their ordinals.
  - [x] Task 1.2. Create `DistributionRandomizer.java`, `public abstract class DistributionRandomizer extends Randomizer`, with
    a protected constructor receiving a `Random`:
    ```java
    public boolean nextBoolean()                    // getInternalRandom().nextBoolean()
    public boolean nextBoolean(double threshold)    // nextDouble() < threshold
    public void fill(boolean[] array, double threshold)
    public boolean[] nextBooleans(int length, double threshold)  // IllegalArgumentException if length <= 0
    public int nextInt()                            // (int) nextDouble()
    public long nextLong()                          // (long) nextDouble()
    public float nextFloat()                        // (float) nextDouble()
    protected final double nextOpenUniform()        // uniform in (0, 1), repeats while the internal random returns 0
    ```
  - [x] Task 1.3. Add `DistributionRandomizerTest` with a private static nested subclass that returns fixed values: truncation and
    saturation of `nextInt` and `nextLong` (including negative and infinite values), threshold methods, invalid length, and
    `nextOpenUniform` skipping a 0 returned by the internal random.
- [x] Task 2. Add the test helper `RandomizerTestHelper` _(java)_ — test source; continuous overload exercised by `GammaSamplerTest`, discrete overload first exercised in Group 4. The discrete check also compares at `min - 1`.
  - [x] Task 2.1. Create `src/test/java/com/irurueta/statistics/RandomizerTestHelper.java`, package-private with a private
    constructor, like `SerializationHelper`. `assertFollows(Randomizer, ContinuousDistribution)` draws 100000 values, sorts
    them and checks that the largest distance between the empirical and the theoretical cdf is below `1.95 / sqrt(n)` (the
    0.1% critical value of the Kolmogorov-Smirnov test). `assertFollows(Randomizer, DiscreteDistribution)` compares both cdfs
    at every integer between the smallest and the largest generated value, with the same limit.
- [x] Task 3. Add the package-private sampler `GammaSampler` _(java)_ — tests in `GammaSamplerTest` (100% line and branch coverage, no new Checkstyle/PMD/SpotBugs issues).
  - [x] Task 3.1. Create `GammaSampler.java`, a final utility class for the standard gamma distribution (rate 1), using Marsaglia
    and Tsang (2000), as *Numerical Recipes* §7.3 does:
    ```java
    static double next(Random random, double alpha)
    static double nextLog(Random random, double alpha)
    ```
    For `alpha >= 1`: `d = alpha - 1/3`, `c = 1 / sqrt(9 d)`; repeat with `x` Gaussian, `v = (1 + c x)^3 > 0` and `u` uniform
    in (0, 1) until `ln u < x²/2 + d (1 - v + ln v)`; the result is `d v`. For `alpha < 1`, work with logarithms:
    `ln g(alpha) = ln g(alpha + 1) + ln(u) / alpha`, because the value itself underflows for small `alpha`. `nextLog` may
    return `-Infinity` when `ln(u) / alpha` overflows; document it.
  - [x] Task 3.2. Add `GammaSamplerTest`: compare with `GammaDist(alpha, 1)` for `alpha` 0.1, 0.5, 1, 3 and 1000; `nextLog` is
    finite for `alpha = 1e-10` and never `NaN` for `Double.MIN_VALUE`; a very large `alpha` returns finite values.

### Group 2: Randomizers with a direct transformation (Parallelizable: yes)

Tasks 4-12 return `XDist.invcdf(nextOpenUniform(), params)`, all of them closed forms.

- [x] Task 4. `ExponentialRandomizer` _(java)_ — tests in `ExponentialRandomizerTest` (100% line coverage), no new Checkstyle/PMD/SpotBugs issues.
  - [x] Task 4.1. Create `ExponentialRandomizer.java` and `ExponentialRandomizerTest`; also test β = 2.5.
- [x] Task 5. `CauchyRandomizer` _(java)_ — tests in `CauchyRandomizerTest` (100% line coverage), no new Checkstyle/PMD/SpotBugs issues.
  - [x] Task 5.1. Create `CauchyRandomizer.java` and `CauchyRandomizerTest`; also test μ = -3, σ = 2.
- [x] Task 6. `LogisticRandomizer` _(java)_ — tests in `LogisticRandomizerTest` (100% line coverage), no new Checkstyle/PMD/SpotBugs issues.
  - [x] Task 6.1. Create `LogisticRandomizer.java` and `LogisticRandomizerTest`; also test μ = 5, σ = 3.
- [x] Task 7. `RayleighRandomizer` _(java)_ — tests in `RayleighRandomizerTest` (100% line coverage), no new Checkstyle/PMD/SpotBugs issues.
  - [x] Task 7.1. Create `RayleighRandomizer.java` and `RayleighRandomizerTest`; also test σ = 4.
- [x] Task 8. `WeibullRandomizer` _(java)_ — tests in `WeibullRandomizerTest` (100% line and branch coverage), no new Checkstyle/PMD/SpotBugs issues. `nextDouble` returns λ instead of `NaN` for a subnormal k.
  - [x] Task 8.1. Create `WeibullRandomizer.java` and `WeibullRandomizerTest`; also test λ = 2, k = 0.5 and λ = 3, k = 4.
- [x] Task 9. `LaplaceRandomizer` _(java)_ — tests in `LaplaceRandomizerTest` (100% line coverage), no new Checkstyle/PMD/SpotBugs issues.
  - [x] Task 9.1. Create `LaplaceRandomizer.java` and `LaplaceRandomizerTest`; also test μ = -1, b = 2.
- [x] Task 10. `TriangularRandomizer` _(java)_ — tests in `TriangularRandomizerTest` (100% line coverage), no new Checkstyle/PMD/SpotBugs issues.
  - [x] Task 10.1. Create `TriangularRandomizer.java` and `TriangularRandomizerTest`, with `getA`, `getB`, `getC` and
    `setParameters(a, b, c)`; also test the modes c = a and c = b.
- [x] Task 11. `ParetoRandomizer` _(java)_ — tests in `ParetoRandomizerTest` (100% line coverage), no new Checkstyle/PMD/SpotBugs issues.
  - [x] Task 11.1. Create `ParetoRandomizer.java` and `ParetoRandomizerTest`; also test xₘ = 2, α = 3.
- [x] Task 12. `GumbelRandomizer` _(java)_ — tests in `GumbelRandomizerTest` (100% line coverage), no new Checkstyle/PMD/SpotBugs issues.
  - [x] Task 12.1. Create `GumbelRandomizer.java` and `GumbelRandomizerTest`; also test μ = 1, β = 2.
- [x] Task 13. `LognormalRandomizer` _(java)_ — tests in `LognormalRandomizerTest` (100% line coverage), no new Checkstyle/PMD/SpotBugs issues.
  - [x] Task 13.1. Create `LognormalRandomizer.java` and `LognormalRandomizerTest`. Generate `exp(μ + σ z)` with `z` from
    `nextGaussian()`; also test μ = 1, σ = 0.5.
- [x] Task 14. `KSRandomizer` _(java)_ — tests in `KSRandomizerTest` (100% line coverage), no new Checkstyle/PMD/SpotBugs issues.
  - [x] Task 14.1. Create `KSRandomizer.java` and `KSRandomizerTest`. Generate `KSDist.invpks(nextOpenUniform())`, which is
    iterative but always ends and throws no checked exception.

### Group 3: Randomizers based on gamma values (Parallelizable: yes)

`g(a)` is a value of `GammaSampler.next` and `lg(a)` one of `GammaSampler.nextLog`.

- [x] Task 15. `GammaRandomizer` _(java)_ — tests in `GammaRandomizerTest` (100% line and branch coverage), no new Checkstyle/PMD/SpotBugs issues.
  - [x] Task 15.1. Create `GammaRandomizer.java` and `GammaRandomizerTest`. Generate `g(α) / β`; also test α = 0.3, β = 2 and
    α = 20, β = 0.5.
- [x] Task 16. `ChiSqRandomizer` _(java)_ — tests in `ChiSqRandomizerTest` (100% line and branch coverage), no new Checkstyle/PMD/SpotBugs issues. `Double.MIN_VALUE` is rejected, because `ChiSqDist` cannot handle it.
  - [x] Task 16.1. Create `ChiSqRandomizer.java` and `ChiSqRandomizerTest`. Generate `2 g(ν / 2)`. Validate ν with
    `DistributionValidator.requirePositive`, because `ChiSqDist` accepts `NaN` and infinity; also test ν = 5 and ν = 300.
- [x] Task 17. `BetaRandomizer` _(java)_ — tests in `BetaRandomizerTest` (100% line and branch coverage), no new Checkstyle/PMD/SpotBugs issues.
  - [x] Task 17.1. Create `BetaRandomizer.java` and `BetaRandomizerTest`. Generate `1 / (1 + exp(lg(β) - lg(α)))`, which does not
    underflow for small parameters. When both logarithms are `-Infinity`, return 1 with probability `α / (α + β)` and 0
    otherwise, the limit of the distribution; also test (0.2, 0.3), (2, 5), (500, 300) and `Double.MIN_VALUE` for both.
- [x] Task 18. `StudentTRandomizer` _(java)_ — tests in `StudentTRandomizerTest` (100% line and branch coverage), no new Checkstyle/PMD/SpotBugs issues.
  - [x] Task 18.1. Create `StudentTRandomizer.java` and `StudentTRandomizerTest`. Generate
    `μ + z exp(ln σ + (ln(ν / 2) - lg(ν / 2)) / 2)` with `z` Gaussian, and μ when `z` is 0. Values that do not fit in a double
    are infinite; document it. Also test ν = 3, μ = 1, σ = 2; ν = 50; and that ν = `StudentTDist.MIN_NU` never gives `NaN`.
- [x] Task 19. `FRandomizer` _(java)_ — tests in `FRandomizerTest` (100% line and branch coverage), no new Checkstyle/PMD/SpotBugs issues.
  - [x] Task 19.1. Create `FRandomizer.java` and `FRandomizerTest`. Generate `exp(lg(ν₁ / 2) - lg(ν₂ / 2) + ln ν₂ - ln ν₁)`,
    replacing a half that underflows to 0 by `Double.MIN_VALUE`. When both gamma logarithms are `-Infinity`, return
    `+Infinity` with probability `ν₁ / (ν₁ + ν₂)` and 0 otherwise; also test (4, 6), (10, 20) and `Double.MIN_VALUE` for both.

### Group 4: Discrete randomizers (Parallelizable: yes)

`nextDouble()` returns an integer value between 0 and `Integer.MAX_VALUE`, the range of `DiscreteDistribution`.

- [x] Task 20. `PoissonRandomizer` _(java)_ — tests in `PoissonRandomizerTest` (100% line and branch coverage), no new Checkstyle/PMD/SpotBugs issues.
  - [x] Task 20.1. Create `PoissonRandomizer.java`. For λ < 10, multiply uniform values until the product is below `exp(-λ)`. For
    λ >= 10, use the transformed rejection method PTRS of Hörmann (1993), with `Gamma.gammln(k + 1)` for `ln k!`:
    ```
    b = 0.931 + 2.53 sqrt(λ);  a = -0.059 + 0.02483 b;  1/α = 1.1239 + 1.1328 / (b - 3.4);  vr = 0.9277 - 3.6224 / (b - 2)
    repeat: u = U - 0.5, v = V, us = 0.5 - |u|, k = floor((2a / us + b) u + λ + 0.43)
      accept if us >= 0.07 and v <= vr;  reject if k < 0 or (us < 0.013 and v > us)
      accept if ln(v (1/α) / (a / us² + b)) <= k ln λ - λ - ln k!
    ```
    From λ = 2^32 every value exceeds the range, so return `Integer.MAX_VALUE` without iterating; saturate below it too.
  - [x] Task 20.2. Add `PoissonRandomizerTest`; also test λ = 0.1, 9.99, 10, 100 and 1e6, and saturation at 1e10 and
    `Double.MAX_VALUE`.
- [x] Task 21. `BinomialRandomizer` _(java)_ — tests in `BinomialRandomizerTest` (100% line, 95% branch coverage), no new Checkstyle/PMD/SpotBugs issues. Inversion also restarts when the term probability underflows to 0.
  - [x] Task 21.1. Create `BinomialRandomizer.java`, with `getN`, `setN`, `getSuccessProbability` and `setSuccessProbability`. Work
    with `s = min(p, 1 - p)` and return `n - k` when p > 0.5. For `n s < 10`, invert sequentially from
    `exp(n log1p(-s))`, starting again if rounding takes `k` above `n`. For `n s >= 10`, use the method BTRS of Hörmann
    (1993), in double arithmetic so that `n + 1` does not overflow:
    ```
    σ = sqrt(n s (1 - s));  b = 1.15 + 2.53 σ;  a = -0.0873 + 0.0248 b + 0.01 s;  c = n s + 0.5
    vr = 0.92 - 4.2 / b;  α = (2.83 + 5.1 / b) σ;  m = floor((n + 1) s);  h = ln m! + ln (n - m)!
    repeat: u = U - 0.5, v = V, us = 0.5 - |u|, k = floor((2a / us + b) u + c)
      reject if k < 0 or k > n;  accept if us >= 0.07 and v <= vr
      accept if ln(v α / (a / us² + b)) <= h - ln k! - ln (n - k)! + (k - m) ln(s / (1 - s))
    ```
  - [x] Task 21.2. Add `BinomialRandomizerTest`; also test (10, 0.3), (10, 0.9), (100, 0.1), (1000, 0.5), (1000, 0.97), and that
    n = `Integer.MAX_VALUE` stays in range with a mean within 5 standard errors.
- [x] Task 22. `GeometricRandomizer` _(java)_ — tests in `GeometricRandomizerTest` (100% line coverage), no new Checkstyle/PMD/SpotBugs issues.
  - [x] Task 22.1. Create `GeometricRandomizer.java`: `floor(ln(U) / log1p(-p))`, failures before the first success as in
    `GeometricDist`, saturated at `Integer.MAX_VALUE`.
  - [x] Task 22.2. Add `GeometricRandomizerTest`; also test p = 0.01 and 0.99, and saturation for p = 1e-300.

### Group 5: Factory (Parallelizable: yes)

- [x] Task 23. Support every type in `Randomizer.create` _(java)_ — tests in RandomizerTest (126 pass, full suite 2338 pass); Randomizer 97.7% line, 100% branch coverage; no new Checkstyle/PMD/SpotBugs issues; Javadoc build passed.
  - [x] Task 23.1. In `Randomizer.java`, replace the `if` of `create(RandomizerType, Random)` by a `null` check that keeps
    returning a `UniformRandomizer`, and an exhaustive `switch` expression without `default`, so that a new type without a
    randomizer does not compile. Update the class Javadoc, which says that only two distributions are implemented.
  - [x] Task 23.2. Extend `RandomizerTest`: for every `RandomizerType`, `create(type)`, `create(type, true)` and
    `create(type, random)` return a randomizer of that type, with a secure or the provided internal random; `null` type
    returns a uniform randomizer; `null` random throws `NullPointerException` for every type.

### Group 6: Final verification and documentation (Parallelizable: no — Task 25 documents the code verified by Task 24)

- [x] Task 24. Verify the whole change _(java)_ — 2338 tests pass; every new class 100% line coverage (branch 120/121 over the listed classes); Checkstyle/PMD/SpotBugs 0 (baseline 0); Javadoc builds; `source:jar` was left out of the verification command because the pom already attaches sources.
  - [x] Task 24.1. Through `iru-gate-runner`: full unit suite, coverage of every new class, static analysis and the Javadoc
    build.
  - [x] Task 24.2. Check that `git diff develop -- pom.xml` is empty, that `build-info.properties` has no change to commit, and that
    `UniformRandomizer`, `GaussianRandomizer` and their tests are not modified.
- [x] Task 25. Document the new randomizers — documentation updated; the Antora site builds.
  - [x] Task 25.1. Run `/iru-update-docs` on `docs/modules/ROOT`: extend `random-generation.adoc` (table of randomizers, types and
    defaults, an example of a continuous and a discrete one, meaning of integers and booleans, link to
    `MultivariateGaussianRandomizer` of irurueta-algebra), add a page on the sampling algorithms with their formulas, and update
    `index.adoc`, `nav.adoc` and the bibliography in `reference.adoc` (Marsaglia and Tsang 2000; Hörmann 1993, both papers;
    *Numerical Recipes* §7.3). Build the site.
  - [x] Task 25.2. Update the feature list, diagram and class table in `README.md`, the architecture section of `CLAUDE.md`, and the
    unreleased section of `CHANGELOG.md` (`### Added`) and `whats-new.adoc`.
    `README.md`, `CLAUDE.md`, `CHANGELOG.md` and `whats-new.adoc` are done.
