# Implementation plan: Fix checkstyle, spotbugs, PMD and CPD

## Task summary

Source: GitHub issue #26
Base branch: develop

Issue #26 reports 105 static-analysis findings in `src/main/java` (Checkstyle 92, SpotBugs 8, PMD 5, CPD 0). The
issue body lists every finding with file, line and the change to make. This plan implements those changes without
altering numeric results or public API (apart from two renamed `NormalDist` setter parameter names).

Choices made without asking (all taken from the issue body, verified earlier in a scratch copy):
- `HiddenField` is relaxed in `checkstyle.xml` (`ignoreConstructorParameter`, `ignoreSetter`) instead of renaming
  public parameters; only the two `NormalDist` setters, whose parameter names differ from their field names, are renamed.
- Constructor-throw findings are fixed by validating inside `this(...)` argument expressions (no API change), not by
  making classes `final`.
- The two `Randomizer` EI_EXPOSE_REP findings are false positives (sharing the `Random` is the API's purpose) and are
  suppressed through `spotbugs-exclude.xml`, not `@SuppressFBWarnings` (the library has no dependencies).
- Magic numbers become named `private static final` constants with unchanged literal values and operation order.

Open clarifications: none

## Acceptance criteria coverage

| # | Criterion | Covered by tasks |
|---|---|---|
| 1 | "`mvn checkstyle:checkstyle` (project ruleset, with and without `-Dcheckstyle.config.location`) reports 0 violations." | Task 1, Task 2, Task 3, Task 4, Task 5, Task 6, Task 7, Task 8, Task 9, Task 10, Task 11 |
| 2 | "`mvn pmd:pmd pmd:cpd` reports 0 violations and 0 duplications." | Task 2, Task 3, Task 5, Task 6, Task 8, Task 11 |
| 3 | "`mvn spotbugs:spotbugs` reports 0 bugs." | Task 2, Task 7, Task 8, Task 9, Task 10, Task 11 |
| 4 | "`mvn test` passes with no changes to expected numeric values in existing tests." | Task 11 |
| 5 | "No public API signature changes other than the two renamed `NormalDist` setter parameter names." | Task 8, Task 11 |

## Current code state

Java 21 Maven library, package `com.irurueta.statistics` (`src/main/java`), tests mirror 1:1 in `src/test/java`
(JUnit 5). Antora docs in `docs/` (`docs/modules/ROOT/pages/whats-new.adoc`), `CHANGELOG.md` at the root.

- `checkstyle.xml` (root): ruleset used by `<reporting>` only. `HiddenField` is declared with defaults.
- `pom.xml`: `maven-checkstyle-plugin` (3.6.0, `configLocation checkstyle.xml`) and `maven-pmd-plugin` (3.27.0) are
  declared only under `<reporting>`; `spotbugs-maven-plugin` 4.9.6.0 is declared under both `<build>` and `<reporting>`.
  `CLAUDE.md` documents `mvn ... checkstyle:checkstyle` from the command line, which therefore ignores `checkstyle.xml`.
- Findings per file (line numbers are for `develop` at `821d94e`):
  - `Gamma.java`: 30 MagicNumber (`gammln` 122-128, `factrl` 150, `bico` 201/206, 402/404, `invgammp` 446-482), 4 Indentation
    (`COF` 62-65), 1 PMD UselessParentheses (480, `x -= (t = u / (...));`).
  - `Erf.java`: 11 MagicNumber (112-122 `inverfc`, 159/165 `erfccheb`), 7 Indentation (`COF` 56-62), PMD UselessParentheses (124).
  - `GaussLegendreQuadrature.java`: 12 Indentation (`Y` 31-36, `W` 42-47).
  - `ChiSqDist.java`: 7 MagicNumber (226, 253, 285, 297), 2 HiddenField (50, 75, config only), 1 MultipleStringLiterals (136,
    `"nu must be greater than 0.0"`), PMD UselessParentheses (297, `0.693147180559945309 * (0.5 * nu)`), SpotBugs
    CT_CONSTRUCTOR_THROW (52, constructor calls `setNu`).
  - `NormalDist.java`: 2 MagicNumber (294, 314), 4 HiddenField (66/85/105; the 85 and 105 ones need renames), 2 RedundantModifier (474,
    482, `final` on `DerivativeEvaluator` interface method parameters), 1 MultipleStringLiterals (226,
    `"standard deviation must be greater than zero"`), PMD UselessParentheses (294), SpotBugs CT_CONSTRUCTOR_THROW (67).
  - `BuildInfo.java`: RedundantModifier + PMD UnnecessaryModifier (130, `try (final var stream = ...)`).
  - `Randomizer.java`: HiddenField (75, 99; config only), CT_CONSTRUCTOR_THROW (65, 78), EI_EXPOSE_REP (89), EI_EXPOSE_REP2 (103).
  - `GaussianRandomizer.java`: HiddenField (6, config only), CT_CONSTRUCTOR_THROW (69, 102).
- CPD finds no duplication; nothing to do.
- Analysis commands (the build rewrites the tracked `src/main/resources/com/irurueta/statistics/build-info.properties` on every run;
  run `git checkout -- src/main/resources/com/irurueta/statistics/build-info.properties` afterwards and never commit it):
  `mvn -B clean compile checkstyle:checkstyle -Dcheckstyle.config.location=checkstyle.xml pmd:pmd pmd:cpd spotbugs:spotbugs`.

## Implementation steps

### Group 1: Build and rule configuration (Parallelizable: yes)

Tasks touch different files and neither depends on the other.

- [x] Task 1. Relax `HiddenField` in `checkstyle.xml` _(java)_
  - [x] Task 1.1. Replace `<module name="HiddenField"/>` with a module carrying `ignoreConstructorParameter` and `ignoreSetter` set to `true`.
- [x] Task 2. Wire the analysis plugins and the SpotBugs exclusion in `pom.xml` _(java)_
  - [x] Task 2.1. Add `maven-checkstyle-plugin` (3.6.0, `<configLocation>checkstyle.xml</configLocation>`) under `<build><plugins>` so the command line uses the project ruleset.
  - [x] Task 2.2. Add `maven-pmd-plugin` (3.27.0) under `<build><plugins>`.
  - [x] Task 2.3. Create `spotbugs-exclude.xml` at the repository root: a `FindBugsFilter` that excludes bug patterns `EI_EXPOSE_REP,EI_EXPOSE_REP2` for class `com.irurueta.statistics.Randomizer`, with a comment explaining it is intentional shared-`Random` API.
  - [x] Task 2.4. Add `<configuration><excludeFilterFile>spotbugs-exclude.xml</excludeFilterFile></configuration>` to **both** `spotbugs-maven-plugin` entries (`<build>` and `<reporting>`).
  - [x] Task 2.5. Update the analysis command in `CLAUDE.md` if it still implies the `-Dcheckstyle.config.location` workaround (it should not need it any more).

### Group 2: Source fixes (Parallelizable: yes)

Each task edits one distinct main file and no shared test file; the only validation happens once in Group 3.
No test changes are expected; the existing tests must keep passing unchanged.

- [x] Task 3. Fix `BuildInfo` _(java)_
  - [x] Task 3.1. Remove `final` from the resource in `try (final var stream = ...)` (line 130).
- [x] Task 4. Fix indentation in `GaussLegendreQuadrature` _(java)_
  - [x] Task 4.1. Reformat `Y` and `W`: `= {` ends the declaration line, elements indented 8 spaces, `};` alone on its own line at 4 spaces. Do not change any value.
- [x] Task 5. Fix `Erf` _(java)_
  - [x] Task 5.1. Reformat the `COF` initialiser as in Task 4.1.
  - [x] Task 5.2. Extract the 11 magic numbers (`±100.0`, `-2.0`, `-0.70711`, `2.30753`, `0.27061`, `0.99229`, `0.04481`, `1.12837916709551257`, `4.0`, `0.5`) into documented `private static final double` constants; keep values and evaluation order identical.
  - [x] Task 5.3. Remove the parentheses in `return (p < 1.0 ? x : -x);` (line 124).
- [x] Task 6. Fix `Gamma` _(java)_
  - Note: refactor only, no behavioural change; line coverage 77.9% is pre-existing (no test changes in scope); 0 Checkstyle/PMD/CPD/SpotBugs issues.
  - [x] Task 6.1. Reformat the `COF` initialiser as in Task 4.1.
  - [x] Task 6.2. Extract the 30 magic numbers (Lanczos constants and loop bound `14` in `gammln`, `171` as `MAX_FACTORIALS + 1` in `factrl`, `0.5` in `bico`, quadrature limits `11.5/6.0/7.5/5.0`, `100.`, the `invgammp` initial-guess coefficients and iteration bound `12`) into documented constants; unchanged values and order of operations.
  - [x] Task 6.3. Replace `x -= (t = u / (...));` (line 480) with `t = u / (...);` followed by `x -= t;`.
  - [x] Task 6.4. Optional, not required by the project ruleset: `for (; ; )` (line 305) and the chained assignments (lines 121, 304) are only flagged by the Sun ruleset, not by `checkstyle.xml`; leave them unchanged unless Task 11.1 reports them.
- [x] Task 7. Fix `ChiSqDist` _(java)_
  - [x] Task 7.1. Extract the 7 magic numbers (`0.5`, `-0.5`, ln 2 `0.693147180559945309`) into named constants.
  - [x] Task 7.2. In `fac(nu)` compute `0.5 * nu` once into a local and use it in both places; do not just delete the parentheses (floating-point order must not change).
  - [x] Task 7.3. Extract `"nu must be greater than 0.0"` and the setter's argument check into a `private static final String` constant (MultipleStringLiterals, line 136).
  - [x] Task 7.4. Fix CT_CONSTRUCTOR_THROW: `public ChiSqDist(final double nu)` delegates with `this(requirePositive(nu), ...)` to a private constructor that only assigns fields (`new Gamma()` and `nu`); `requirePositive` throws the same `IllegalArgumentException` as `setNu` today. Keep `setNu` behaviour unchanged.
- [x] Task 8. Fix `NormalDist` _(java)_
  - [x] Task 8.1. Rename the parameters of `setMean` and `setStandardDeviation` to `mean` and `standardDeviation`, updating their Javadoc (the only API-visible change; constructor parameters stay as they are).
  - [x] Task 8.2. Replace the 2 magic numbers (`-0.5`, `0.5`) with named constants; remove the parentheses in `(GAUSSIAN_NORM / sig) * Math.exp(...)` (line 294).
  - [x] Task 8.3. Remove `final` from the parameters of `DerivativeEvaluator.evaluate` and `evaluateDerivative` (lines 474, 482).
  - [x] Task 8.4. Extract `"standard deviation must be greater than zero"` into a constant (MultipleStringLiterals, line 226).
  - [x] Task 8.5. Fix CT_CONSTRUCTOR_THROW as in Task 7.4: `NormalDist(mu, sig)` validates `sig` inside the `this(...)` arguments; same `IllegalArgumentException` as `setStandardDeviation`.
- [x] Task 9. Fix `Randomizer` _(java)_
  - [x] Task 9.1. `protected Randomizer(final Random internalRandom)` becomes `this(Objects.requireNonNull(internalRandom), null)` delegating to `private Randomizer(final Random internalRandom, final Void unused)` that only assigns the field (add the `java.util.Objects` import in checkstyle `ImportOrder`). `Randomizer()` keeps delegating. `NullPointerException` must still be thrown for a null argument.
- [x] Task 10. Fix `GaussianRandomizer` _(java)_
  - [x] Task 10.1. The 3-argument constructor `(Random, double mean, double standardDeviation)` validates the standard deviation inside a `this(...)` argument expression (private helper that returns it or throws `IllegalArgumentException`) and delegates to a private constructor that calls `super(internalRandom)` and assigns fields. Note the resulting exception order when both arguments are invalid (IAE before NPE); keep the tests that exercise null `Random` and bad standard deviation separately.
  - [x] Task 10.2. The constructor `(double, double)` keeps delegating via `this(new Random(), ...)`.

### Group 3: Validation and documentation (Parallelizable: no — validates the result of Groups 1 and 2)

- [x] Task 11. Verify all tools and the test suite _(java)_
  - [x] Task 11.1. Run, via the `iru-gate-runner` agent (`iru-java-code-quality`), `mvn -B clean compile checkstyle:checkstyle pmd:pmd pmd:cpd spotbugs:spotbugs` and confirm 0 Checkstyle violations, 0 PMD violations, 0 CPD duplications, 0 SpotBugs bugs. Also run `mvn checkstyle:checkstyle` without `-Dcheckstyle.config.location` and confirm 0 violations (proves the `pom.xml` wiring).
  - [x] Task 11.2. Run the full unit suite through `iru-gate-runner` (`iru-java-test`) and confirm it passes with no edits to expected numeric values; confirm coverage stays at or above its current level.
  - [x] Task 11.3. Confirm `git status` shows no committed change to `src/main/resources/com/irurueta/statistics/build-info.properties` (restore it with `git checkout --`) and no public signature changes beyond the two `NormalDist` setter parameter names.
- [x] Task 12. Document the change
  - [x] Task 12.1. Add a "Changed" entry to `CHANGELOG.md` (unreleased section) and a short note in `docs/modules/ROOT/pages/whats-new.adoc` covering the static-analysis fixes, the `pom.xml` plugin wiring and the two renamed `NormalDist` setter parameters; run `/iru-update-docs` if the docs build is required.
