# Implementation plan: Random distribution models

## Task summary

Source: GitHub issue #41
Base branch: develop
Evidence: text; target: pr

Add 19 distribution entities that hold their parameters and evaluate `p`, `cdf` and `invcdf`, plus the incomplete beta
function they need. All of them, and the existing `NormalDist` and `ChiSqDist`, become `Serializable` and implement a
`Copyable` interface like the one in irurueta-geometry.

User decisions:
- **Two interfaces**, `ContinuousDistribution` and `DiscreteDistribution`. Their `cdf` / `invcdf` declare
  `MaxIterationsExceededException`; classes that cannot fail to converge override them without `throws`.
- **Moments**: `getMean()` / `getVariance()` exist everywhere; `NaN` when undefined, `+Infinity` when divergent.
- **The multivariate normal distribution is out of scope.** irurueta-algebra already has
  `com.irurueta.statistics.MultivariateNormalDist`; a second class with the same name here would clash on the classpath
  and need its own Cholesky decomposition. Its improvements are tracked in albertoirurueta/irurueta-algebra#56.

Decisions taken here (challenge them in the review):
- **Outside the support, new distributions return `p = 0` and `cdf = 0` or `1`** instead of throwing, which is the
  mathematical definition and lets callers treat distributions uniformly. `ChiSqDist` keeps throwing for negative values
  (no behaviour change); its Javadoc and that of the interface say so.
- **`invcdf` accepts only `0 < p < 1`** in new classes, like `NormalDist`, and throws `IllegalArgumentException` otherwise.
  `ChiSqDist` keeps accepting `p = 0`.
- **Discrete `cdf(k)` is `P(X <= k)`** and `invcdf(p)` is the smallest `k` with `cdf(k) >= p`. *Numerical Recipes* uses
  `P(X < k)`; the Javadoc must mention the difference.
- **`GeometricDist` counts failures before the first success** (support 0, 1, 2, ...), so all discrete distributions
  start at 0.
- **`LogisticDist` σ is the standard deviation**, as in *Numerical Recipes*, not the usual scale `s = σ√3/π`.
- **New classes are `final`**: it avoids the SpotBugs constructor-throw finding without the artificial private
  constructors used by `NormalDist`, and guarantees the "same concrete class" rule of `Copyable`. `NormalDist` and
  `ChiSqDist` stay extensible.
- **Instance methods delegate to the static ones**, without cached factors, so there is no derived state to serialize.
- **`KSDist` has no parameters**, so static and instance methods would have the same signature, which Java forbids. Its
  static methods take the *Numerical Recipes* names `pks`, `qks`, `invpks`, `invqks`, plus `pdfks`.
- `Gamma` becomes `Serializable` (its only instance state is one `double`), which solves the `ChiSqDist` field.

Open clarifications: none

## Acceptance criteria coverage

| # | Criterion | Verification method | Covered by tasks | Evidence |
|---|---|---|---|---|
| 1 | "All listed classes exist with the API described in *Scope*." | unit tests, one `*Test` per class | Tasks 1-26 | text |
| 2 | "`mvn test` passes and line coverage of the new code is at least 80%." | full unit suite and JaCoCo | validation of every group, Task 27 | text |
| 3 | "`mvn clean compile checkstyle:checkstyle pmd:pmd spotbugs:spotbugs` reports no new issues." | static analysis against baseline | validation of every group, Task 27 | text |
| 4 | "No new compile or runtime dependency is added to `pom.xml`." | `git diff develop -- pom.xml` is empty | Task 27 | text |
| 5 | derived: values match known references, and `invcdf(cdf(x)) ≈ x` | unit tests | Tasks 4-26 | text |
| 6 | derived: every distribution survives a serialization round trip and follows the `Copyable` contract | unit tests | Tasks 4, 5, 8-26 | text |
| 7 | derived: the documentation describes the new distributions and their formulas | `/iru-update-docs`, Antora build | Task 28 | none |

## Current code state

Java 21 Maven library without dependencies, single package `com.irurueta.statistics`; tests mirror sources 1:1 (JUnit 5).

- `NormalDist`: static and instance `p` / `cdf` / `invcdf`, `getMean`, `getVariance`, `mahalanobisDistance`, `propagate`.
  State `mu`, `sig`. Uses `Erf`.
- `ChiSqDist`: same trio; `cdf` / `invcdf` throw `MaxIterationsExceededException`. State `nu`, `fac`, `final Gamma gamma`.
  No mean or variance getters.
- `Gamma extends GaussLegendreQuadrature`: static `gammln`, `factln`, `bico`, `beta`; instance `gammp`, `gammq`, `invgammp`
  that write the scratch field `gln`. `gammp(a, +Infinity)` throws `MaxIterationsExceededException`.
- `GaussLegendreQuadrature`: package-private static tables `Y`, `W`; protected `N_GAU`, protected constructor.
- `Erf`: static `erf`, `erfc`, `inverf`, `inverfc`.
- Contract to mirror: `../irurueta-geometry/src/main/java/com/irurueta/geometry/Copyable.java` (rules R1-R8). Test helper to
  mirror: `SerializationHelper` in the test sources of the same repository.
- Checkstyle flags magic numbers (other than ±2, ±1, ±0.5, 0), repeated string literals, hidden fields, trailing comments
  and declaration order. License header on every file.
- Builds rewrite `src/main/resources/com/irurueta/statistics/build-info.properties`: never commit a change to it.
- `.secrets.baseline` was already untracked before this work; it is not part of this change.

### Rules common to every distribution (Tasks 8-26)

1. `public final class XDist implements ContinuousDistribution, Copyable<XDist>` (or `DiscreteDistribution`), with
   `private static final long serialVersionUID = 1L` (`Serializable` comes from the interface).
2. Constructor with all the parameters, copy constructor, getter and setter per parameter, named as in the tables below.
   Real parameters must be finite, scale, shape and rate parameters also positive; `NaN` is rejected. Use
   `DistributionValidator`. A failed setter leaves the instance unmodified.
3. Static `p`, `cdf`, `invcdf` receive the evaluation point first and then the parameters in constructor order; instance
   versions delegate to them.
4. `cdf(-Infinity) = 0`, `cdf(+Infinity) = 1`, `p(±Infinity) = 0`, and `NaN` returns `NaN`. Handle these before calling
   `Gamma` or `Beta`, which would not converge.
5. At a finite end of the support the density is its limit, which may be `+Infinity`. Avoid `0 * log(0)`.
6. Use `Math.expm1` / `Math.log1p` where the direct formula cancels, and compute densities through logarithms when gamma
   functions are involved.
7. `copyFrom` assigns fields directly (no setters); `copyTo` is `result.copyFrom(this)`; `null` throws
   `NullPointerException`.
8. Javadoc on everything, with the formula, the support and, where given, the *Numerical Recipes* section.
9. Own test class `XDistTest`: constructor and setters (valid and invalid), known values, static against instance,
   outside the support and infinities, `invcdf` domain, `invcdf(cdf(x)) ≈ x`, `p` against a central difference of `cdf`
   (discrete: `p(k) = cdf(k) - cdf(k - 1)`), moments, serialization round trip, `copy` / `copyFrom` / `copyTo` / copy
   constructor (equal state, independent instances, `null`, self copy). Tolerance 1e-10 relative unless a task says
   otherwise; if a value misses it, find out why instead of loosening it.

### Reference values

Computed with exact rational or 60-digit decimal arithmetic. Do not replace them with the output of the code under test.

`I_x(a, b)`:

| a | b | x | value |
|---|---|---|---|
| 2 | 3 | 0.25 | 2.61718750000000000e-1 |
| 5 | 2 | 0.9 | 8.85735000000000000e-1 |
| 10 | 20 | 0.25 | 1.66304949597879448e-1 |
| 50 | 60 | 0.4 | 1.24706858343100262e-1 |
| 2 | 3 | 1e-6 | 5.99999200000300000e-12 |
| 4000 | 4000 | 0.5 | 0.5 |
| 4000 | 4000 | 0.51 | 9.63190772474718399e-1 |
| 3500 | 5000 | 0.4 | 1.35811580991779512e-2 |
| 4000 | 4000 | 0.1 | 0 (underflow, 9.04e-1778) |
| 4000 | 4000 | 0.9 | 1 |

Student-t `cdf(t)` with μ = 0, σ = 1:

| ν | t = 0.5 | t = 2 | t = -3 |
|---|---|---|---|
| 1 | 6.47583617650433274e-1 | 8.52416382349566726e-1 | 1.02416382349566726e-1 |
| 2 | 6.66666666666666667e-1 | 9.08248290463863016e-1 | 4.77329831333545660e-2 |
| 3 | 6.74276017575924503e-1 | 9.30337015720578412e-1 | 2.88344428112186543e-2 |
| 4 | 6.78335018409068363e-1 | 9.41941738241592203e-1 | 1.99709840358594136e-2 |

F and gamma `cdf`:

| Distribution | x | parameters | value |
|---|---|---|---|
| F | 1 | ν₁ = 4, ν₂ = 6 | 5.24800000000000000e-1 |
| F | 2.5 | ν₁ = 4, ν₂ = 6 | 8.48388671875000000e-1 |
| F | 0.5 | ν₁ = 10, ν₂ = 20 | 1.29839625830400000e-1 |
| F | 3 | ν₁ = 2, ν₂ = 8 | 8.93377759266972095e-1 |
| Gamma | 2 | α = 3, β = 1.5 | 5.76809918873156485e-1 |
| Gamma | 0.1 | α = 2, β = 2 | 1.75230963064217696e-2 |
| Gamma | 10 | α = 5, β = 0.5 | 5.59506714934787589e-1 |

Discrete:

| Distribution | k | parameters | p | cdf |
|---|---|---|---|---|
| Poisson | 0 | λ = 2.5 | 8.20849986238987952e-2 | 8.20849986238987952e-2 |
| Poisson | 3 | λ = 2.5 | 2.13763017249736446e-1 | 7.57576133133065964e-1 |
| Poisson | 10 | λ = 2.5 | 2.15725184495851674e-4 | 9.99938373089875016e-1 |
| Poisson | 100 | λ = 100 | 3.98609968091471352e-2 | 5.26562198529998470e-1 |
| Poisson | 150 | λ = 100 | 6.51116046878634264e-7 | 9.99998766905580840e-1 |
| Poisson | 1000 | λ = 1000 | 1.26146113487214997e-2 | 5.08409367168505991e-1 |
| Binomial | 0 | n = 10, p = 0.3 | 2.82475249000000000e-2 | 2.82475249000000000e-2 |
| Binomial | 3 | n = 10, p = 0.3 | 2.66827932000000000e-1 | 6.49610718400000000e-1 |
| Binomial | 50 | n = 100, p = 0.5 | 7.95892373871787615e-2 | 5.39794618693589381e-1 |
| Binomial | 520 | n = 1000, p = 0.5 | 1.13409823711877275e-2 | 9.02616835769117256e-1 |

Kolmogorov-Smirnov:

| z | P (cdf) | Q | density |
|---|---|---|---|
| 0.3 | 9.30580133456663194e-6 | 9.99990694198665433e-1 | 8.19393419693130279e-4 |
| 0.5 | 3.60547563351249056e-2 | 9.63945243664875094e-1 | 6.39582850940456635e-1 |
| 1 | 7.30000328322645479e-1 | 2.69999671677354521e-1 | 1.07194855835694176e0 |
| 1.17 | 8.70609957814381213e-1 | 1.29390042185618787e-1 | 6.05052961129348545e-1 |
| 1.18 | 8.76546190570234322e-1 | 1.23453809429765678e-1 | 5.82290452766628982e-1 |
| 1.5 | 9.77782037383474871e-1 | 2.22179626165251287e-2 | 1.33307227419880210e-1 |
| 3 | 9.99999969540040511e-1 | 3.04599594894252569e-8 | 3.65519513873103082e-7 |

## Implementation steps

After each group, validate once through the `iru-gate-runner` agent: full unit suite (`iru-java-test`), coverage of the
new classes (`iru-java-coverage`, at least 80%) and static analysis (`iru-java-code-quality`) with no new findings.

### Group 1: Contracts and shared helpers (Parallelizable: yes)

- [x] Task 1. Add the public contracts _(java)_ — implemented (`Copyable.java`, `ContinuousDistribution.java`, `DiscreteDistribution.java`), package description updated in `package-info.java`; interfaces only, no executable lines; no Checkstyle/PMD/SpotBugs issues.
  - [x] Task 1.1. Create `Copyable.java`: `Copyable<T extends Copyable<T>>` with `T copy()`, `void copyFrom(T other)` and
    `void copyTo(T result)`, all abstract. Port the Javadoc contract R1-R8 from irurueta-geometry, replacing the examples
    about geometry with distributions.
  - [x] Task 1.2. Create `ContinuousDistribution.java`:
    ```java
    public interface ContinuousDistribution extends Serializable {
        double p(double x);
        double cdf(double x) throws MaxIterationsExceededException;
        double invcdf(double p) throws MaxIterationsExceededException;
        double getMean();
        double getVariance();
    }
    ```
    Document the conventions on support, infinities, probability domain and undefined moments, and the `ChiSqDist`
    exception to them.
  - [x] Task 1.3. Create `DiscreteDistribution.java`: the same with `double p(int k)`, `double cdf(int k)` and
    `int invcdf(double p)`; document `cdf(k) = P(X <= k)` and that `invcdf` is the smallest `k` with `cdf(k) >= p`.
- [x] Task 2. Add the package-private `DistributionValidator` _(java)_ — implemented (`DistributionValidator.java`, `DistributionValidatorTest.java`); 21 tests, 100% line and branch coverage, no Checkstyle/PMD/SpotBugs issues.
  - [x] Task 2.1. Create `DistributionValidator.java`, a final utility class whose static methods return the validated value
    and throw `IllegalArgumentException` with a message naming the parameter: `requireFinite(double, String)`,
    `requirePositive(double, String)` (finite and `> 0`), `requireProbability(double)` (`0 < p < 1`). All reject `NaN`.
  - [x] Task 2.2. Add `DistributionValidatorTest`: valid values, zero, negative, `NaN` and infinities for each method.
- [x] Task 3. Add the test helper `SerializationHelper` _(java)_ — implemented (`SerializationHelper.java`); test helper, full suite passes (248 tests).
  - [x] Task 3.1. Create `src/test/java/com/irurueta/statistics/SerializationHelper.java` with static `serialize` and
    `deserialize`, mirroring the one in irurueta-geometry, package-private with a private constructor.

### Group 2: Existing distributions and numerical building blocks (Parallelizable: yes)

- [x] Task 4. Retrofit `NormalDist` _(java)_ — implemented (`NormalDist.java`); tests in NormalDistTest (100% line and branch coverage), no new Checkstyle/PMD/SpotBugs issues.
  - [x] Task 4.1. In `NormalDist.java`, implement `ContinuousDistribution` and `Copyable<NormalDist>`; add
    `serialVersionUID`, a public copy constructor, `copy`, `copyFrom` and `copyTo`. Keep every existing signature.
    `copyFrom` throws `IllegalArgumentException` when `getClass() != other.getClass()`, without modifying the instance.
  - [x] Task 4.2. Extend `NormalDistTest` with the serialization round trip, the copy contract (including a
    different concrete class, using a private static nested subclass in the test) and use through
    `ContinuousDistribution`.
- [x] Task 5. Retrofit `ChiSqDist` and make `Gamma` serializable _(java)_ — implemented (`Gamma.java`, `ChiSqDist.java`); tests in ChiSqDistTest and GammaTest (ChiSqDist 100% line and branch, Gamma about 91% line), no new Checkstyle/PMD/SpotBugs issues.
  - [x] Task 5.1. In `Gamma.java`, implement `Serializable` with `serialVersionUID`. The parent stays as it is: it has no
    instance state and its constructor is accessible.
  - [x] Task 5.2. In `ChiSqDist.java`, apply the changes of Task 4.1 with `Copyable<ChiSqDist>`. A copy gets its own
    `Gamma`; `nu` and `fac` are copied directly. Add `getMean()` (ν) and `getVariance()` (2ν).
  - [x] Task 5.3. Extend `ChiSqDistTest` as in Task 4.2, also checking the moments and that `cdf` and `invcdf` give the same
    results after deserialization and copy. Add a serialization test to `GammaTest`.
- [x] Task 6. Add the incomplete beta function `Beta` (NR §6.4) _(java)_ — implemented (`Beta.java`); tests in BetaTest (95.3% line, 84.7% branch coverage), no new Checkstyle/PMD/SpotBugs issues. `invbetai` also rejects NaN `p` and non-positive `a`, `b`.
  - [x] Task 6.1. Create `Beta.java`, a stateless public final class with a private constructor and
    `public static double betai(double a, double b, double x) throws MaxIterationsExceededException`:
    `IllegalArgumentException` unless `a > 0`, `b > 0` and `0 <= x <= 1`; return `x` at 0 and 1; quadrature
    (`betaiapprox`, tables `Y` and `W`) when both `a` and `b` exceed 3000; otherwise the continued fraction `betacf`,
    using the symmetry `I_x(a, b) = 1 - I_{1-x}(b, a)` when `x >= (a + 1) / (a + b + 2)`.
  - [x] Task 6.2. `betacf` counts its iterations and throws `MaxIterationsExceededException` at the limit (10000), instead of
    silently returning like the reference.
  - [x] Task 6.3. In `betaiapprox`, choose the tail from the integration direction, not from the sign of the result. The
    reference has the defect fixed in `Gamma#gammpapprox` by #34: the sign is lost when the quadrature underflows.
  - [x] Task 6.4. Add `public static double invbetai(double p, double a, double b) throws MaxIterationsExceededException`:
    initial guess of the reference, then Halley steps kept inside a bracket `[lo, hi]` that shrinks with the sign of
    `betai(a, b, x) - p`, bisecting when a step leaves it. Return 0 for `p <= 0` and 1 for `p >= 1`; throw
    `MaxIterationsExceededException` when it does not converge.
  - [x] Task 6.5. Add `BetaTest`: the reference table; `I_x(a, b) + I_{1-x}(b, a) = 1`; continuity around `a = b = 3000`;
    invalid arguments; round trip of `invbetai` for `a`, `b` in {0.5, 1, 2, 10, 100, 4000}. Tolerance 1e-10 relative, 1e-9
    for the values that use the quadrature.
- [x] Task 7. Add the package-private `DiscreteQuantileSearch` _(java)_ — implemented (`DiscreteQuantileSearch.java`); tests in DiscreteQuantileSearchTest (100% line and branch coverage), no new Checkstyle/PMD/SpotBugs issues.
  - [x] Task 7.1. Create `DiscreteQuantileSearch.java`: `static int search(double p, int guess, int max, IntCdf cdf) throws
    MaxIterationsExceededException`, returning the smallest `k` in `[0, max]` with `cdf(k) >= p`. Expand a bracket from
    `guess` with doubling steps and then bisect; compute in `long` to avoid overflow; return `max` when no smaller value
    qualifies. `IntCdf` is a package-private nested functional interface that declares the exception.
  - [x] Task 7.2. Add `DiscreteQuantileSearchTest`: guess below, at and above the solution, solution 0, solution `max`, and
    `max = Integer.MAX_VALUE`.

### Group 3: Closed-form continuous distributions (Parallelizable: yes)

Each task creates `XDist.java` and `XDistTest.java` following the common rules. None of their methods throws
`MaxIterationsExceededException`.

- [x] Task 8. `UniformDist(a, b)` _(java)_ — implemented (`UniformDist.java`); 58 tests in UniformDistTest, 100% line and branch coverage, no Checkstyle/PMD/SpotBugs issues.
  - [x] Task 8.1. Requires `a < b`. Density `1 / (b - a)` on `[a, b]`. Mean `(a + b) / 2`, variance `(b - a)² / 12`.
    Getters `getA`, `getB`; a single setter `setRange(a, b)`, since independent setters could not cross each other.
  - [x] Task 8.2. Add `UniformDistTest`.
- [x] Task 9. `ExponentialDist(beta)` — NR §6.14.5 _(java)_ — implemented (`ExponentialDist.java`); 35 tests in ExponentialDistTest, 100% line and branch coverage, no Checkstyle/PMD/SpotBugs issues.
  - [x] Task 9.1. β is the rate: density `β e^(-βx)`, `cdf = -expm1(-βx)`, `invcdf = -log1p(-p) / β`. Mean `1 / β`,
    variance `1 / β²`.
  - [x] Task 9.2. Add `ExponentialDistTest`.
- [x] Task 10. `CauchyDist(mu, sig)` — NR §6.14.2 _(java)_ — implemented (`CauchyDist.java`); 69 tests in CauchyDistTest, 100% line and branch coverage, no Checkstyle/PMD/SpotBugs issues.
  - [x] Task 10.1. `cdf = 0.5 + atan((x - μ) / σ) / π`, `invcdf = μ + σ tan(π (p - 0.5))`. Keep precision in the far left tail
    using `atan2`. Mean and variance are `NaN`.
  - [x] Task 10.2. Add `CauchyDistTest`.
- [x] Task 11. `LogisticDist(mu, sig)` — NR §6.14.4 _(java)_ — implemented (`LogisticDist.java`); 34 tests in LogisticDistTest, 100% line and branch coverage, no Checkstyle/PMD/SpotBugs issues.
  - [x] Task 11.1. σ is the standard deviation. With `z = π (x - μ) / (√3 σ)`: `cdf = 1 / (1 + e^(-z))`, evaluated through
    `e^(-|z|)` to avoid overflow; `invcdf = μ + (√3 σ / π) log(p / (1 - p))`. Mean μ, variance σ².
  - [x] Task 11.2. Add `LogisticDistTest`, including `|z|` above 1000.
- [x] Task 12. `LognormalDist(mu, sig)` — NR §6.14.7 _(java)_ — implemented (`LognormalDist.java`); 83 tests in LognormalDistTest, 100% line and branch coverage, no Checkstyle/PMD/SpotBugs issues.
  - [x] Task 12.1. `cdf` with `Erf.erfc`, `invcdf` with `Erf.inverfc`; `p(0) = 0`. Mean `exp(μ + σ²/2)`, variance
    `expm1(σ²) exp(2μ + σ²)`. The Javadoc states that μ and σ refer to `ln x`.
  - [x] Task 12.2. Add `LognormalDistTest`, also against `NormalDist.cdf(log x)`.
- [x] Task 13. `RayleighDist(sig)` _(java)_ — implemented (`RayleighDist.java`); 33 tests in RayleighDistTest, 100% line and branch coverage, no Checkstyle/PMD/SpotBugs issues.
  - [x] Task 13.1. `cdf = -expm1(-x² / (2σ²))`, `invcdf = σ sqrt(-2 log1p(-p))`. Mean `σ sqrt(π/2)`, variance
    `(4 - π) σ² / 2`.
  - [x] Task 13.2. Add `RayleighDistTest`.
- [x] Task 14. `WeibullDist(lambda, k)` — NR §6.14.6 _(java)_ — implemented (`WeibullDist.java`); 99 tests in WeibullDistTest, 100% line and branch coverage, no Checkstyle/PMD/SpotBugs issues. Variance for k >= 50 uses a Taylor series (the planned gammln form loses accuracy).
  - [x] Task 14.1. λ is the scale and k the shape: `cdf = -expm1(-(x/λ)^k)`, `invcdf = λ (-log1p(-p))^(1/k)`. `p(0)` is
    `+Infinity` for `k < 1`, `1/λ` for `k = 1` and 0 for `k > 1`. Mean `λ Γ(1 + 1/k)`; variance
    `λ² Γ(1 + 2/k) (1 - Γ(1 + 1/k)² / Γ(1 + 2/k))`, with the parenthesis computed by `expm1` on `Gamma.gammln` values.
  - [x] Task 14.2. Add `WeibullDistTest`, also against `ExponentialDist` formulas for `k = 1`.
- [x] Task 15. `LaplaceDist(mu, b)` _(java)_ — implemented (`LaplaceDist.java`); 71 tests in LaplaceDistTest, 100% line and branch coverage, no Checkstyle/PMD/SpotBugs issues.
  - [x] Task 15.1. Density `e^(-|x - μ| / b) / (2b)`; evaluate `cdf` and `invcdf` by halves around μ. Mean μ, variance `2b²`.
  - [x] Task 15.2. Add `LaplaceDistTest`.
- [x] Task 16. `TriangularDist(a, b, c)` _(java)_ — implemented (`TriangularDist.java`); 67 tests in TriangularDistTest, 100% line and branch coverage, no Checkstyle/PMD/SpotBugs issues.
  - [x] Task 16.1. Minimum a, maximum b, mode c, with `a < b` and `a <= c <= b`. Support the degenerate modes `c = a` and
    `c = b` without dividing by zero. Mean `(a + b + c) / 3`, variance `(a² + b² + c² - ab - ac - bc) / 18`. Getters `getA`,
    `getB`, `getC`; a single setter `setParameters(a, b, c)`.
  - [x] Task 16.2. Add `TriangularDistTest`, including both degenerate modes.
- [x] Task 17. `ParetoDist(xm, alpha)` _(java)_ — implemented (`ParetoDist.java`); 40 tests in ParetoDistTest, 100% line and branch coverage, no Checkstyle/PMD/SpotBugs issues.
  - [x] Task 17.1. `cdf = 1 - (xm/x)^α` for `x >= xm`, through `expm1`; `invcdf = xm (1 - p)^(-1/α)`, through `log1p`. Mean
    `α xm / (α - 1)`, or `+Infinity` for `α <= 1`; variance `xm² α / ((α - 1)² (α - 2))`, or `+Infinity` for `α <= 2`.
  - [x] Task 17.2. Add `ParetoDistTest`, covering the three ranges of α for the moments.
- [x] Task 18. `GumbelDist(mu, beta)` _(java)_ — implemented (`GumbelDist.java`); 72 tests in GumbelDistTest, 100% line and branch coverage, no Checkstyle/PMD/SpotBugs issues.
  - [x] Task 18.1. Maximum version: `cdf = exp(-e^(-z))` with `z = (x - μ) / β`, `invcdf = μ - β log(-log p)`. The density
    `exp(-(z + e^(-z))) / β` must return 0, not `NaN`, for very negative z. Mean `μ + γβ` (γ is the Euler-Mascheroni
    constant), variance `π² β² / 6`.
  - [x] Task 18.2. Add `GumbelDistTest`.

### Group 4: Continuous distributions based on special functions (Parallelizable: yes)

`cdf` and `invcdf` throw `MaxIterationsExceededException`, except in `KSDist`.

- [x] Task 19. `GammaDist(alpha, beta)` — NR §6.14.9 _(java)_ — implemented (`GammaDist.java`); 106 tests in GammaDistTest, 100% line and branch coverage, no new Checkstyle/PMD/SpotBugs issues.
  - [x] Task 19.1. β is the rate. `cdf = gammp(α, βx)`, `invcdf = invgammp(p, α) / β`, with a `Gamma` created in the static
    methods. `p(0)` is `+Infinity` for `α < 1`, β for `α = 1` and 0 for `α > 1`. Mean `α / β`, variance `α / β²`.
  - [x] Task 19.2. Add `GammaDistTest` with the reference table, also against `ChiSqDist` for `α = ν/2`, `β = 1/2`.
- [x] Task 20. `BetaDist(alpha, beta)` — NR §6.14.11 _(java)_ — implemented (`BetaDist.java`); 99 tests in BetaDistTest, 100% line and branch coverage, no new Checkstyle/PMD/SpotBugs issues.
  - [x] Task 20.1. `cdf = betai(α, β, x)`, `invcdf = invbetai(p, α, β)`. Density limits at 0 and 1 depend on α and β. Mean
    `α / (α + β)`, variance `αβ / ((α + β)² (α + β + 1))`.
  - [x] Task 20.2. Add `BetaDistTest` with the reference table; for `α = β = 1` it is uniform.
- [x] Task 21. `StudentTDist(nu, mu, sig)` — NR §6.14.3 _(java)_ — implemented (`StudentTDist.java`); 143 tests in StudentTDistTest, 100% line and branch coverage, no new Checkstyle/PMD/SpotBugs issues. Deviations: central form for `t² < min(ν, 1)`, Hill expansion for `ν > 1e4`, first tail term for `|t|/√ν > 1e10`.
  - [x] Task 21.1. With `t = (x - μ) / σ`: when `t² >= ν`, use the tail `0.5 I_{ν/(ν+t²)}(ν/2, 1/2)`; otherwise use
    `0.5 ± 0.5 I_{t²/(ν+t²)}(1/2, ν/2)`, which keeps precision near the center, where the reference loses it. Apply the
    same split to `invcdf`. `invcdf(0.5) = μ`.
  - [x] Task 21.2. Mean μ for `ν > 1`, otherwise `NaN`. Variance `σ² ν / (ν - 2)` for `ν > 2`, `+Infinity` for `1 < ν <= 2`,
    otherwise `NaN`. Setters `setNu`, `setMu`, `setSig`.
  - [x] Task 21.3. Add `StudentTDistTest` with the reference table, symmetry, `CauchyDist` for `ν = 1`, small `|t|` (1e-9)
    and convergence to `NormalDist` for large ν.
- [x] Task 22. `FDist(nu1, nu2)` — NR §6.14.10 _(java)_ — implemented (`FDist.java`); 113 tests in FDistTest, 100% line and branch coverage, no new Checkstyle/PMD/SpotBugs issues. Deviation: `invcdf` inverts the complement only if also `p >= 0.5` or `1 - u < p`.
  - [x] Task 22.1. `cdf = betai(ν₁/2, ν₂/2, ν₁x / (ν₂ + ν₁x))`; `invcdf = ν₂u / (ν₁ (1 - u))` with
    `u = invbetai(p, ν₁/2, ν₂/2)`; when u is above 0.5, invert the complementary function to keep the precision of `1 - u`.
    `p(0)` is `+Infinity` for `ν₁ < 2`, 1 for `ν₁ = 2` and 0 for `ν₁ > 2`.
  - [x] Task 22.2. Mean `ν₂ / (ν₂ - 2)`, or `+Infinity` for `ν₂ <= 2`; variance
    `2ν₂² (ν₁ + ν₂ - 2) / (ν₁ (ν₂ - 2)² (ν₂ - 4))`, or `+Infinity` for `ν₂ <= 4`.
  - [x] Task 22.3. Add `FDistTest` with the reference table, and `F(x; ν₁, ν₂) = 1 - F(1/x; ν₂, ν₁)`.
- [x] Task 23. `KSDist()` — NR §6.14.12 _(java)_ — implemented (`KSDist.java`); 78 tests in KSDistTest, 100% line and branch coverage, no new Checkstyle/PMD/SpotBugs issues. Inverses take Newton steps on the logarithm of P or Q.
  - [x] Task 23.1. Static `pks`, `qks`: the small-z series below 1.18 and the alternating series above it. Compute the factor
    `sqrt(-log y)` directly from z, because y underflows to 0 for small z and the reference would return `NaN`. `qks` must
    not be computed as `1 - pks` above 1.18.
  - [x] Task 23.2. Static `pdfks`, the derivative of each series: `8z Σ (-1)^(k-1) k² e^(-2k²z²)` above 1.18, and
    `(√(2π)/z) Σ e^(-c_k/z²) (2c_k/z³ - 1/z)` with `c_k = (2k - 1)² π² / 8` below it.
  - [x] Task 23.3. Static `invpks`, `invqks`: Newton steps with `pdfks` inside a shrinking bracket, bisecting when a step leaves
    it, with a fixed limit of iterations. `invqks` works on Q directly to keep precision for small q.
  - [x] Task 23.4. Instance `p`, `cdf`, `invcdf` delegate to them. Mean `sqrt(π/2) ln 2`, variance `π²/12 - mean²`. No
    parameters and no setters; `copyFrom` only checks `null`. The Javadoc says it is the limiting distribution of the
    scaled statistic, and gives the finite-sample argument `(√N + 0.12 + 0.11/√N) D`.
  - [x] Task 23.5. Add `KSDistTest` with the reference table (tolerance 1e-10 relative), continuity at 1.18 and very small z.

### Group 5: Discrete distributions (Parallelizable: yes)

`p(k)` and `cdf(k)` are 0 for negative k.

- [x] Task 24. `PoissonDist(lambda)` — NR §6.14.13 _(java)_ — implemented (`PoissonDist.java`); 66 tests in PoissonDistTest, 100% line and branch coverage, no new Checkstyle/PMD/SpotBugs issues.
  - [x] Task 24.1. `p = exp(-λ + k ln λ - ln k!)`, `cdf = gammq(k + 1, λ)` with `k + 1` computed as `double`; `invcdf` with
    `DiscreteQuantileSearch`, starting near λ. `cdf` and `invcdf` throw `MaxIterationsExceededException`. Mean and variance λ.
  - [x] Task 24.2. Add `PoissonDistTest` with the reference table and the exact round trip `invcdf(cdf(k)) = k`, for values of
    `cdf(k)` below 1 that are not saturated.
- [x] Task 25. `BinomialDist(n, p)` — NR §6.14.14 _(java)_ — implemented (`BinomialDist.java`); 86 tests in BinomialDistTest, 100% line and branch coverage, no new Checkstyle/PMD/SpotBugs issues. Precision degrades for very large n (`factln` cancellation, `Beta`).
  - [x] Task 25.1. `n > 0`, `0 < p < 1`; the field and accessors for p are `getSuccessProbability` /
    `setSuccessProbability`, to avoid confusion with the method `p`. Mass through logarithms with `Gamma.factln`;
    `cdf = betai(n - k, k + 1, 1 - p)` for `0 <= k < n` and 1 for `k >= n`; `invcdf` with `DiscreteQuantileSearch`, starting
    near `np` and limited to n. Mean `np`, variance `np(1 - p)`.
  - [x] Task 25.2. Add `BinomialDistTest` with the reference table, the sum of all masses and the exact round trip.
- [x] Task 26. `GeometricDist(p)` _(java)_ — implemented (`GeometricDist.java`); 34 tests in GeometricDistTest, 97.4% line and 94.4% branch coverage, no new Checkstyle/PMD/SpotBugs issues. Where the cdf saturates near 1, `invcdf` follows the closed form and may not be the smallest k.
  - [x] Task 26.1. Failures before the first success, `0 < p < 1`, same accessors as Task 25. `p(k) = p (1 - p)^k`,
    `cdf = -expm1((k + 1) log1p(-p))`. `invcdf` starts from the closed form `ceil(log1p(-q) / log1p(-p)) - 1`, clamps it to
    `[0, Integer.MAX_VALUE]`, and corrects it by one step against `cdf` to absorb rounding. No checked exception. Mean
    `(1 - p) / p`, variance `(1 - p) / p²`.
  - [x] Task 26.2. Add `GeometricDistTest`, including a very small p that clamps the result and the exact round trip.

### Group 6: Final verification and documentation (Parallelizable: no — Task 28 documents the code verified by Task 27)

- [x] Task 27. Verify the whole change _(java)_ — 1733 tests pass; new classes 97.4-100% line coverage; Checkstyle/PMD/SpotBugs 0 issues (develop baseline also 0); Javadoc builds with 1 warning (`Gamma` default constructor, predates this change).
  - [x] Task 27.1. Through `iru-gate-runner`: full unit suite, coverage of every new class, static analysis and the Javadoc
    build.
  - [x] Task 27.2. Check that `git diff develop -- pom.xml` is empty and that `build-info.properties` has no staged change.
- [x] Task 28. Document the new distributions
  - [x] Task 28.1. Run `/iru-update-docs` on `docs/modules/ROOT`: extend `distributions.adoc` (shared interfaces, conventions,
    copy and serialization, one entry per distribution) and `index.adoc`; add pages with formulas for the incomplete beta
    function, continuous and discrete distributions; update `nav.adoc` and the bibliography in `reference.adoc`. Build the site.
  - [x] Task 28.2. Update the feature list and diagram in `README.md`, the architecture section of `CLAUDE.md`, and the
    unreleased section of `CHANGELOG.md` (`### Added`) and `whats-new.adoc`.
    `README.md`, `CLAUDE.md`, `CHANGELOG.md` and `whats-new.adoc` are done. The
    Antora site builds and its 7 Mermaid diagrams pass validation.
