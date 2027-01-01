# Implementation plan: Randomizers accept distribution objects

## Task summary

Source: GitHub issue #44
Base branch: develop
Evidence: text; target: pr

Randomizers are configured with loose parameters, although each has a matching `*Dist` class that already holds and
validates them. Let the 19 randomizers with parameters accept that distribution in constructors, in a setter (with a
getter) and in each sample request, and let `UniformRandomizer` accept a `UniformDist` in sample requests only.

Decisions taken here (challenge them in the review):
- **New public abstract class `ParametricRandomizer<D> extends DistributionRandomizer`**, extended by the 18 randomizers
  that keep their parameters in a distribution. It holds the 15 sample-request overloads once, instead of repeating them
  in 18 classes. `DistributionRandomizer` and `KSRandomizer` are not modified, as the issue requires.
- **`GaussianRandomizer` keeps its parent class and its two `double` fields**, so it declares the overloads itself, as
  does `UniformRandomizer`. Making `GaussianRandomizer` a `ParametricRandomizer` would save code, but the documented
  guarantees of `DistributionRandomizer` (never `NaN`) do not hold for it.
- **Requests do not copy the distribution**: it is validated once and only read, so no object is created per value.
- **The distribution is validated before the array length and before any random value is consumed.**

Open clarifications: none

## Acceptance criteria coverage

| # | Criterion | Verification method | Covered by tasks | Evidence |
|---|---|---|---|---|
| 1 | "AC1 (R1). For each of the 19 randomizers, both new constructors give the parameters of the distribution" | unit test in each `*RandomizerTest` | Tasks 4-9 | text |
| 2 | "AC2 (R2). The setter replaces every parameter and the getter returns them" | unit test in each `*RandomizerTest` | Tasks 4-9 | text |
| 3 | "AC3 (R3). Changing a distribution object after it was used does not change the randomizer, and the other way round" | unit test in each `*RandomizerTest` | Tasks 4-9 | text |
| 4 | "AC4 (R4). Values requested with a distribution equal those of a randomizer configured with it" | unit test in each `*RandomizerTest` | Tasks 1, 3, 4-9 | text |
| 5 | "AC5 (R4). Requesting values with a distribution leaves the stored parameters unchanged" | unit test in each `*RandomizerTest` | Tasks 4-9 | text |
| 6 | "AC6 (R5). `UniformRandomizer` values for a `UniformDist` equal those for its limits" | unit test in `UniformRandomizerTest` | Task 10 | text |
| 7 | "AC7 (R6). A `null` distribution throws `NullPointerException`" | unit test in each `*RandomizerTest` | Tasks 1, 3, 4-10 | text |
| 8 | "AC8 (R6). A `null` `Random` with a valid distribution throws `NullPointerException`" | unit test in each `*RandomizerTest` | Tasks 4-9 | text |
| 9 | "AC9 (R1, R2, R4). An instance of a subclass of a distribution class is accepted" | unit tests in `GaussianRandomizerTest` and `ChiSqRandomizerTest` | Tasks 7, 9 | text |
| 10 | "AC10 (R6). A distribution with parameters the randomizer does not accept throws `IllegalArgumentException`" | unit test in `ChiSqRandomizerTest` | Task 7 | text |
| 11 | "AC11 (R6). Array requests with an invalid length throw `IllegalArgumentException`" | unit test in each `*RandomizerTest` | Tasks 1, 3, 4-10 | text |
| 12 | "AC12 (R7). Existing behaviour is unchanged" | full unit suite; `git diff develop` | Tasks 2, 11 | text |
| 13 | "AC13 (R1, R2, R4, R5). The change meets the quality gates of the project" | JaCoCo, Checkstyle, PMD, SpotBugs | Task 11 | text |
| 14 | "AC-DOC. Functional documentation: Antora module ROOT and `README.md`" | `/iru-update-docs`; `cd docs && npx antora antora-playbook.yml` | Task 12 | none |

## Current code state

Java 21 Maven library without dependencies, single package `com.irurueta.statistics`; tests mirror sources (JUnit 5).

- `Randomizer` (abstract): wraps a `java.util.Random`; its constructor rejects `null` with `NullPointerException`.
- `DistributionRandomizer extends Randomizer` (abstract): derives `nextInt`, `nextLong` (truncated), `nextFloat` and
  `nextBoolean(threshold)` from `nextDouble()`. `KSRandomizer`, `DistributionRandomizerTest` and `GammaSamplerTest`
  extend it, so it must get no new abstract member.
- 18 `final` randomizers extend it with a `private final XDist distribution` field, constructors `()`, `(params)`,
  `(Random)` and `(Random, params)`, a getter and setter per parameter (`TriangularRandomizer.setParameters(a, b, c)`),
  and a `nextDouble()` that reads that field.
- `GeometricRandomizer.nextDouble()` reads `getSuccessProbability()` of the randomizer, not the field. It must read the
  provided distribution instead.
- `ChiSqRandomizer.requireNu` rejects `NaN`, infinity and `Double.MIN_VALUE`, which `ChiSqDist` accepts.
- `GaussianRandomizer extends Randomizer` (not `final`): fields `mean` and `standardDeviation`, a private constructor
  `(standardDeviation, mean, internalRandom)` that takes validated values, and the private `requirePositive`.
- `UniformRandomizer extends Randomizer` (not `final`): `nextDouble(min, max)`; some `next*s(length, min, max)` do not
  check the length and must stay so.
- The 17 distributions other than `NormalDist` and `ChiSqDist` used here are `final`, with a copy constructor and a
  `copyFrom` that throw `NullPointerException` for `null`. `copyFrom` of `NormalDist` and `ChiSqDist` rejects subclasses,
  so they must be read through their public getters.
- `new XRandomizer(null)` is called without a cast in the tests of Gaussian, Cauchy, Gumbel and Lognormal.

## Implementation steps

Every new member has complete Javadoc; parameters are `final`; overloads of a name stay contiguous (Checkstyle).
In the randomizers, the parameter of `generate` and `requireValid` is named `sampled` (Checkstyle `HiddenField`).

### Group 1: Shared base (Parallelizable: no — Task 3 uses the class added by Task 1)

- [x] Task 1. Add `ParametricRandomizer<D>` _(java)_ _(tests in `ParametricRandomizerTest`; 100% line and branch coverage; no new Checkstyle/PMD/SpotBugs issues. `final` omitted on the two abstract method parameters, which Checkstyle rejects as redundant)_
  - [x] Task 1.1. _(`ParametricRandomizer.java`)_ Create `src/main/java/com/irurueta/statistics/ParametricRandomizer.java`, with the license header:
    ```java
    public abstract class ParametricRandomizer<D> extends DistributionRandomizer {
        protected ParametricRandomizer(final Random internalRandom) { super(internalRandom); }

        public abstract D getDistribution();                    // a new instance on each call
        public abstract void setDistribution(final D distribution); // copies the parameters

        public double nextDouble(final D distribution) {
            requireValid(distribution);
            return generate(distribution);
        }
        // nextInt, nextLong: (int), (long) cast; nextFloat: (float) cast; nextBoolean(threshold, d): value < threshold
        // fill(int[] | long[] | float[] | double[], d) and fill(boolean[], threshold, d)
        // nextInts, nextLongs, nextFloats, nextDoubles (length, d) and nextBooleans(length, threshold, d)

        protected abstract double generate(final D distribution); // distribution already validated
        protected void requireValid(final D distribution) { Objects.requireNonNull(distribution); }
    }
    ```
    Every `fill` calls `requireValid` once before the loop, so that an empty array is checked too. Every `next*s` calls
    `requireValid` first and then throws `IllegalArgumentException` if `length <= 0`.
  - [x] Task 1.2. _(`ParametricRandomizerTest.java`, 24 tests)_ Add `ParametricRandomizerTest`, with a nested subclass whose `generate` returns the value of its
    distribution: each of the 15 requests gives the expected value (including truncation towards zero of a negative one),
    a `null` distribution is rejected before a wrong length and with an empty array, lengths 0 and -1 are rejected, and an
    overridden `requireValid` is applied to every request.
- [x] Task 2. Remove the ambiguity of literal `null` arguments in existing tests _(java)_ — 4 casts in the four randomizer tests; full suite passes (2362 tests).
  - [x] Task 2.1. Change `new XRandomizer(null)` to `new XRandomizer((Random) null)` in `GaussianRandomizerTest`,
    `CauchyRandomizerTest`, `GumbelRandomizerTest` and `LognormalRandomizerTest`. No other change to existing tests.
- [x] Task 3. Add shared assertions to `RandomizerTestHelper` _(java)_ — `RandomizerTestHelper.java`; compiles, not yet called by any test (Group 2 uses it).
  - [x] Task 3.1. `assertSameValues(ParametricRandomizer<D> randomizer, D distribution, Randomizer configured, double threshold)`:
    compares the 15 requests with a distribution against the existing methods of `configured`, with arrays of length 10.
    Both are built by the caller on `new Random(42L)`.
  - [x] Task 3.2. `assertRejectsNullDistribution(ParametricRandomizer<D>)`: every request, also `fill` with empty arrays,
    throws `NullPointerException`.
  - [x] Task 3.3. `assertRejectsInvalidLength(ParametricRandomizer<D>, D)`: the 5 `next*s` methods throw
    `IllegalArgumentException` for lengths 0 and -1.

### Group 2: Randomizers (Parallelizable: yes)

**Common change** for each class of Tasks 4-8 (example for gamma):

```java
public final class GammaRandomizer extends ParametricRandomizer<GammaDist> {
    public GammaRandomizer(final GammaDist distribution) { this(new Random(), distribution); }
    public GammaRandomizer(final Random internalRandom, final GammaDist distribution) {
        super(internalRandom);
        this.distribution = new GammaDist(distribution);
    }
    @Override public GammaDist getDistribution() { return new GammaDist(distribution); }
    @Override public void setDistribution(final GammaDist distribution) { this.distribution.copyFrom(distribution); }
    @Override public double nextDouble() { return generate(distribution); }
    @Override protected double generate(final GammaDist distribution) { /* body of the current nextDouble() */ }
}
```

`generate` must read only its argument, never the field or the getters of the randomizer, and must consume the internal
random exactly as `nextDouble()` does today.

**Common tests** for each class of Tasks 4-9, with a distribution whose parameters differ from the defaults, one scenario
per method: both constructors (AC1), and that the provided `Random` is kept; `setDistribution` and `getDistribution`
(AC2); independence in both directions after the constructor, the setter and the getter, and a new instance on each call
(AC3); the 15 requests with the median of the distribution as threshold (AC4); stored parameters unchanged after
`nextDouble(d)` and `fill(array, d)` (AC5); `null` distribution in both constructors, the setter (previous parameters
kept) and every request (AC7); `null` random with a valid distribution (AC8); invalid lengths (AC11).

- [x] Task 4. Location and scale randomizers _(java)_ — implemented, tests added; 100% line coverage (no branches). No new Checkstyle/PMD/SpotBugs issues.
  - [x] Task 4.1. Apply the common change and tests to `CauchyRandomizer` and `LogisticRandomizer`. _(`CauchyRandomizer.java`, `LogisticRandomizer.java` and their tests)_
  - [x] Task 4.2. Apply them to `LaplaceRandomizer` and `GumbelRandomizer`. _(`LaplaceRandomizer.java`, `GumbelRandomizer.java` and their tests)_
  - [x] Task 4.3. Apply them to `LognormalRandomizer`. _(`LognormalRandomizer.java` and its test)_
- [x] Task 5. Other randomizers with a closed-form inverse _(java)_ — `Exponential`, `Rayleigh`, `Weibull`, `Pareto` and `Triangular` randomizers and their tests; 100% line and branch coverage. No new Checkstyle/PMD/SpotBugs issues.
  - [x] Task 5.1. Apply the common change and tests to `ExponentialRandomizer` and `RayleighRandomizer`.
  - [x] Task 5.2. Apply them to `WeibullRandomizer` (the `NaN` fallback returns `lambda` of the argument) and
    `ParetoRandomizer`.
  - [x] Task 5.3. Apply them to `TriangularRandomizer`, with `new TriangularDist(-2.0, 4.0, 1.0)` in the setter test.
- [x] Task 6. Randomizers based on gamma values _(java)_ — `Gamma`, `Beta`, `StudentT` and `F` randomizers and their tests; 100% line and branch coverage. No new Checkstyle/PMD/SpotBugs issues.
  - [x] Task 6.1. Apply the common change and tests to `GammaRandomizer`, with `new GammaDist(3.0, 1.5)`.
  - [x] Task 6.2. Apply them to `BetaRandomizer`, `StudentTRandomizer` and `FRandomizer`.
- [x] Task 7. `ChiSqRandomizer` _(java)_ — `ChiSqRandomizer.java`, `ChiSqRandomizerTest.java`; 100% line and branch coverage. No new Checkstyle/PMD/SpotBugs issues.
  - [x] Task 7.1. Apply the common change with these differences, because `ChiSqDist` is not `final` and accepts more
    values: the constructor delegates to `this(internalRandom, distribution.getNu())`; `getDistribution()` returns
    `new ChiSqDist(getNu())`; `setDistribution(d)` calls `setNu(d.getNu())`; `requireValid(d)` calls
    `requireNu(d.getNu())`. Update the class Javadoc.
  - [x] Task 7.2. Add the common tests, plus: a subclass of `ChiSqDist` with 5.0 degrees of freedom is accepted by the
    constructor, setter and `nextDouble(d)`, and `getDistribution().getClass() == ChiSqDist.class` (AC9); `NaN` and
    infinite degrees of freedom are rejected by constructor, setter and request, keeping `getNu() == 5.0` (AC10), also
    with an empty array.
- [x] Task 8. Discrete randomizers _(java)_ — implemented, tests added; 100% line coverage (branches: Poisson 100%, Binomial 95%). No new Checkstyle/PMD/SpotBugs issues.
  - [x] Task 8.1. Apply the common change and tests to `PoissonRandomizer`, with `new PoissonDist(100.0)` and also a mean
    below 10, so that both algorithms are compared. _(`PoissonRandomizer.java`, `PoissonRandomizerTest.java`)_
  - [x] Task 8.2. Apply them to `BinomialRandomizer`, also with both algorithms (`n s` below and above 10). _(`BinomialRandomizer.java`, `BinomialRandomizerTest.java`)_
  - [x] Task 8.3. Apply them to `GeometricRandomizer`, reading the success probability from the argument. _(`GeometricRandomizer.java`, `GeometricRandomizerTest.java`)_
- [x] Task 9. `GaussianRandomizer` _(java)_ — `GaussianRandomizer.java`, `GaussianRandomizerTest.java`; 99.1% line and 93.8% branch coverage. No new Checkstyle/PMD/SpotBugs issues.
  - [x] Task 9.1. Add the constructors `(NormalDist)` and `(Random, NormalDist)`, delegating to the private constructor
    with `requirePositive(distribution.getStandardDeviation())` and `distribution.getMean()`; `getDistribution()`,
    returning `new NormalDist(mean, standardDeviation)`; and `setDistribution(d)`, which reads and validates both values
    before assigning any.
  - [x] Task 9.2. Add the 15 requests with a `NormalDist`, with the same order of checks as `ParametricRandomizer` and the
    same formula as the existing methods, `standardDeviation * nextGaussian() + mean`. Existing methods do not change.
  - [x] Task 9.3. Add the common tests to `GaussianRandomizerTest`, written without the helper, which needs a
    `ParametricRandomizer`; and AC9 with a subclass of `NormalDist` of mean 5.0 and standard deviation 2.0, whose
    `getDistribution().getClass()` is `NormalDist.class`.
- [x] Task 10. `UniformRandomizer` _(java)_ — `UniformRandomizer.java`, `UniformRandomizerTest.java`; 100% line and branch coverage. No new Checkstyle/PMD/SpotBugs issues.
  - [x] Task 10.1. Add the 15 requests with a `UniformDist`: `nextDouble(d)` is `nextDouble(d.getA(), d.getB())`, and the
    other types derive from it (`float` cast, truncation towards zero, `value < threshold`). The distribution is checked
    first, then the length. No constructor, setter or getter. Document that `int` and `long` values differ from those of
    `nextInt(min, max)`. Existing methods do not change.
  - [x] Task 10.2. Add to `UniformRandomizerTest` the cases of AC6 with `new UniformDist(-1.5, 3.5)` and `new Random(42L)`,
    including the 1000 values in range, and those of AC7 and AC11.

### Group 3: Verification and documentation (Parallelizable: no — Task 12 documents the code verified by Task 11)

- [x] Task 11. Verify the whole change _(java)_ — 2748 tests pass; line coverage at least 99.08% and branch coverage at least 93.75% on every modified class; 0 Checkstyle/PMD/SpotBugs issues (develop baseline 0); Javadoc build passes; license headers compliant.
  - [x] Task 11.1. Through `iru-gate-runner`: full unit suite; at least 80% line coverage of every modified class;
    Checkstyle, PMD and SpotBugs with 0 new issues compared with `develop`; Javadoc build.
  - [x] Task 11.2. Check with `git diff develop` that `KSRandomizer.java`, `RandomizerType.java`, `Randomizer.java`,
    `DistributionRandomizer.java` and `pom.xml` have no changes, and that the only lines changed (not added) in existing
    tests are the 4 casts of Task 2.
    _(Protected files unchanged. Changed lines in tests: the 4 casts, plus one class Javadoc line of `RandomizerTestHelper`, extended by Task 3.)_
- [x] Task 12. Document the change _(`random-generation.adoc`, `whats-new.adoc`, `README.md`, `CHANGELOG.md` and `CLAUDE.md` updated; Antora build without errors or warnings. The changelog also notes that an uncast `new GaussianRandomizer(null)` no longer compiles, as the user asked.)_
  - [x] Task 12.1. Run `/iru-update-docs` on `docs/modules/ROOT/pages/`. In `random-generation.adoc`: a section on passing a
    distribution in a constructor, a setter and a sample request, with one Java example of each; the table of randomizer
    and distribution classes; the copy semantics; a note that `int` and `long` values of a `UniformDist` are truncated,
    so they differ from `nextInt(min, max)`; the sentence that lists constructors and accessors; and the API reference
    with `ParametricRandomizer`. In `whats-new.adoc`: an Unreleased entry. No diagrams.
  - [x] Task 12.2. Add one example to `README.md`, section "Generate pseudo-random values", and an entry to `CHANGELOG.md`,
    Unreleased / Added.
  - [x] Task 12.3. Update the randomizers paragraph of the architecture section of `CLAUDE.md`. _(Applied after the user's approval.)_
  - [x] Task 12.4. Run `cd docs && npx antora antora-playbook.yml`: no errors or warnings.
