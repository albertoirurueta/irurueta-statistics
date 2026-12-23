# Implementation plan: Fix chi square cdf below 200 degrees of freedom

## Task summary

Source: GitHub issue #34
Base branch: develop
Evidence: text; target: pr

`ChiSqDist.cdf` throws `MaxIterationsExceededException` for ordinary inputs below 200 degrees of freedom, because the
series `Gamma#gser` compares `ap` (which starts at `a = nu / 2`) with the maximum number of iterations instead of
counting iterations. `gammq`, `invgammp` and `ChiSqDist.invcdf` are affected through the same method.

Decisions:
- User decision: this hotfix also covers a second defect found while exploring. From 200 degrees of freedom,
  `Gamma#gammpapprox` picks the wrong tail when the quadrature underflows to zero, so `cdf` returns `-0.0` instead of
  `1.0` for large `x`, and `gammq` returns `-0.0` instead of `1.0` for very small `x`.
- The limit stays at 100 iterations. Measured over `a` from 0.05 to 100 (step 0.05), `gser` needs at most 94.
- `gcf` is not changed: it counts correctly and needed at most 85 iterations in the same measurements.
- No public API change.

Open clarifications: none

## Acceptance criteria coverage

| # | Criterion | Verification method | Covered by tasks | Evidence |
|---|---|---|---|---|
| 1 | "`cdf(x, nu)` does not throw for `nu` from 1 to 400 and `x` from 0 to several times `nu`." | unit tests `ChiSqDistTest`, `GammaTest` | Task 1, Task 3.1 | text |
| 2 | "Values are continuous around `nu = 200`, where the method changes." | unit test `ChiSqDistTest` | Task 1, Task 2, Task 3.2 | text |
| 3 | derived: 100 iterations are enough for all `a < 100` and `x < a + 1` ("check that 100 are enough" in the ticket's suggested fix) | unit test `GammaTest` | Task 1.2 | text |
| 4 | derived: from 200 degrees of freedom, `cdf` tends to 1 for large `x`, and `gammq` to 1 for small `x` | unit tests `GammaTest`, `ChiSqDistTest` | Task 2, Task 3.1 | text |

## Current code state

Java 21 Maven library without dependencies, package `com.irurueta.statistics`; tests mirror sources 1:1 (JUnit 5).

- `src/main/java/com/irurueta/statistics/Gamma.java`
  - `gammp` / `gammq`: quadrature (`gammpapprox`) when `(int) a >= 100`, series (`gser`) when `x < a + 1`, otherwise
    continued fraction (`gcf`).
  - `gser(a, x, maxIterations)` (line 480): `for (; ; )` loop with the faulty check `if (ap >= maxIterations)` (line 496).
  - `gcf(a, x, maxIterations)` (line 528): counts with `i`; the pattern to follow.
  - `gammpapprox(a, x, psig)` (line 574): integrates from `x` to `xu`. When `x > a1`, `ans` is `Q >= 0`; otherwise it is
    `-P <= 0`. Lines 596-600 infer the tail from the sign of `ans`, which is lost when `ans` underflows to zero.
- `ChiSqDist.cdf` calls `gammp(nu / 2, x / 2)`; `ChiSqDist.invcdf` calls `invgammp`. No change needed there.
- `GammaTest` and `ChiSqDistTest` have no test with `a` near or above 100. `GammaTest` has
  `gammp_whenInfiniteX_throwsMaxIterationsExceededException` (through `gcf`), which must keep passing.
- Builds rewrite the tracked `src/main/resources/com/irurueta/statistics/build-info.properties`: restore it with
  `git checkout --` afterwards and never commit it.
- `.secrets.baseline` was already untracked before this work; it is not part of this change.

Reference values, computed with 250-digit decimal arithmetic from the closed form for even `nu`:

| `nu` | `x` | `cdf` |
|---|---|---|
| 190 | 1 | 1.48994930725320905e-177 |
| 150 | 150 | 5.15356399039643032e-01 |
| 198 | 198 | 5.13365802330790433e-01 |
| 200 | 200 | 5.13298798279148705e-01 |
| 200 | 100 | 3.20006532458512524e-10 |
| 400 | 400 | 5.09403418007236319e-01 |

## Implementation steps

### Group 1: Fix and tests (Parallelizable: no — Tasks 1 and 2 edit the same files and Task 3 tests their result)

- [x] Task 1. Count the iterations of the series in `Gamma#gser` _(java)_
  _Done: Gamma.java, GammaTest.java; 19 GammaTest tests pass; Gamma 90.5% line / 83.0% branch coverage (only uncovered line in gser is the max-iterations throw); no new Checkstyle/PMD/SpotBugs issues._
  - [x] Task 1.1. In `Gamma.java`, replace the `for (; ; )` loop of `gser(a, x, maxIterations)` with a counted one and
    compare the counter with the limit. Keep the order of the floating-point operations.
    ```java
    for (var i = 1; ; i++) {
        ++ap;
        del *= x / ap;
        sum += del;
        if (Math.abs(del) < Math.abs(sum) * EPS) {
            return sum * Math.exp(-x + a * Math.log(x) - gln);
        }

        if (i >= maxIterations) {
            throw new MaxIterationsExceededException();
        }
    }
    ```
  - [x] Task 1.2. In `GammaTest`, add
    `gammp_whenSeriesUsedBelowQuadratureThreshold_converges`: for `a` from 0.5 to 99.5 (step 0.5) and also
    `Math.nextDown(100.0)`, evaluate `gammp` and `gammq` at several `x` in `(0, a + 1)`, including
    `Math.nextDown(a + 1.0)`; assert nothing is thrown and that `P + Q` is 1 within `ABSOLUTE_ERROR`.
  - [x] Task 1.3. In `GammaTest`, add `invgammp_whenLargeA_returnsOriginalX`: round trip for values of `a` such as 60,
    80 and 99.5 with `x` close to `a`.
- [x] Task 2. Choose the tail from the integration direction in `Gamma#gammpapprox` _(java)_
  _Done: Gamma.java, GammaTest.java; gammpapprox fully covered; no new Checkstyle/PMD/SpotBugs issues._
  - [x] Task 2.1. In `Gamma.java`, store `final var upperTail = x > a1;`, use it to choose `xu`, and replace the sign
    checks on `ans`. Results do not change when `ans` is not zero.
    ```java
    if (psig != 0) {
        return upperTail ? 1.0 - ans : -ans;
    } else {
        return upperTail ? ans : 1.0 + ans;
    }
    ```
    Add a short comment explaining that the sign of `ans` cannot be used because it may underflow to zero.
  - [x] Task 2.2. In `GammaTest`, add `gammp_whenQuadratureUnderflows_returnsTailLimit` and
    `gammq_whenQuadratureUnderflows_returnsTailLimit`: for `a = 200` and `x = 2000`, `P` is 1 and `Q` is 0; for
    `a = 150` and `x = 0.1`, `P` is 0 and `Q` is 1.
- [x] Task 3. Cover the acceptance criteria in `ChiSqDistTest` _(java)_
  _Done: ChiSqDistTest.java (21 tests pass), plan tolerances unchanged; full suite 226/226; ChiSqDist 100% line and branch coverage; Checkstyle 0, PMD 0, SpotBugs 0; license headers already compliant; Javadoc build passed._
  - [x] Task 3.1. Add `cdf_whenWideRangeOfDegreesOfFreedom_returnsMonotonicValuesInRange`: for every integer `nu` from 1
    to 400 and `x` from 0 to `10 * nu` (step `0.1 * nu`), `cdf` does not throw, stays in `[0, 1]`, does not decrease
    (allow 1e-12 of rounding) and is 1 within `ABSOLUTE_ERROR` at `x = 10 * nu` for `nu >= 10`.
  - [x] Task 3.2. Add `cdf_whenAroundMethodSwitch_isContinuous`: for `x` from 0 to 3000, `cdf(x, Math.nextDown(200.0))`
    and `cdf(x, 200.0)` differ by less than 1e-12.
  - [x] Task 3.3. Add `cdf_whenKnownValues_returnsExpectedValues` with the reference table above. Use a tolerance of
    1e-12, and a relative tolerance of 1e-10 for the two values below 1e-9.
  - [x] Task 3.4. Add `invcdf_whenLargeDegreesOfFreedom_invertsCdf` for `nu` such as 150, 190, 199, 200 and 300 and
    several probabilities.
  - [x] Task 3.5. Validate the group once through the `iru-gate-runner` agent: full unit suite (`iru-java-test`), coverage
    of `Gamma` and `ChiSqDist` (`iru-java-coverage`) and static analysis (`iru-java-code-quality`) with no new findings.

### Group 2: Documentation (Parallelizable: yes)

- [x] Task 4. Document the fix
  _Done: CHANGELOG.md, whats-new.adoc, gamma-function.adoc; Antora build succeeded; 5/5 Mermaid diagrams pass; documentation only, no tests or coverage change._
  - [x] Task 4.1. In `CHANGELOG.md`, add a `### Fixed` section under `## [Unreleased]` with one entry per defect.
  - [x] Task 4.2. Run `/iru-update-docs`: add an `== Unreleased` entry to `docs/modules/ROOT/pages/whats-new.adoc`. In
    `gamma-function.adoc` (line 138), state that the 100 iterations count loop passes and are enough for the whole
    range where the series is used.
