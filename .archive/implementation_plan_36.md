# Implementation plan: Fix the flaky NormalDist propagation tests

## Task summary

Source: GitHub issue #36
Base branch: develop
Evidence: text; target: pr

The tests that compare `NormalDist.propagate` with random samples fail now and then. The library result is right; the
test helper `assertGaussianSamplesPropagation` estimates the variance as `E[y^2] - E[y]^2`, which loses almost all
significant digits when the mean is large compared with the standard deviation.

Decisions:
- Use Welford's running mean and variance in the helper. It is stable, and it does not depend on the evaluator that is
  being checked.
- User decision: the three sampling tests redraw the mean while `|f'(mean)| < 10 * standardDeviation`. A simulation done
  while exploring showed that a stable variance is not enough: within about 1.3 standard deviations of an extremum the
  first-order approximation itself is more than 12% off (about 0.045% of the runs of each sinusoidal test), so 1000
  consecutive runs would probably still fail. This drops less than 1% of the inputs.
- The 12% tolerance (`RELATIVE_ERROR`), the number of samples and the production code do not change.
- No changelog entry or documentation page: only test code changes, and users of the library see no difference.

Open clarifications: none

## Acceptance criteria coverage

| # | Criterion | Verification method | Covered by tasks | Evidence |
|---|---|---|---|---|
| 1 | "The three propagation tests that call `assertGaussianSamplesPropagation` pass in 1000 consecutive runs." | the three `NormalDistTest` tests, repeated 1000 times by a program outside the repository | Task 1.1, Task 1.2, Task 1.4 | text |
| 2 | "The sample standard deviation agrees with the propagated one within the current 12% for the whole input range (standard deviation from 1e-6 to 1e-3, mean from -100 to 100)." Means next to an extremum are excluded by user decision. | unit test `NormalDistTest` at the corners of the range, plus the runs of criterion 1 | Task 1.1, Task 1.3, Task 1.4 | text |

## Current code state

Java 21 Maven library without dependencies, package `com.irurueta.statistics`; tests mirror sources 1:1 (JUnit 5).

- `src/main/java/com/irurueta/statistics/NormalDist.java`: `propagate(evaluator, mean, standardDeviation, result)` sets
  the mean to `f(mean)` and the standard deviation to `|f'(mean) * standardDeviation|`. Correct, not changed.
- `src/test/java/com/irurueta/statistics/NormalDistTest.java`
  - `assertGaussianSamplesPropagation` (line 599): the faulty estimate.
  - Its three callers draw the mean from -100 to 100 and the standard deviation from 1e-6 to 1e-3:
    `propagate_whenSinusoidalAndDistribution_returnsPropagatedDistribution`,
    `propagateThisDistribution_whenSinusoidal_returnsPropagatedDistribution` and
    `propagate_whenPolynomialAndDistribution_returnsPropagatedDistribution`.
  - Nested evaluators `SinusoidalEvaluator` (`sin(x)`) and `PolynomialEvaluator` (`x * x`).
- Builds rewrite the tracked `src/main/resources/com/irurueta/statistics/build-info.properties`: restore it with
  `git checkout --` afterwards and never commit it.
- `.secrets.baseline` was already untracked before this work; it is not part of this change.

## Implementation steps

### Group 1: Stable propagation tests (Parallelizable: yes)

- [x] Task 1. Make the sampling checks of `NormalDistTest` reliable _(java)_ — tests in `NormalDistTest` (34 run, 0 failures; `NormalDist` 100% line and branch coverage), 1000 runs of each sampling test without failures, no new Checkstyle/PMD/SpotBugs issues (test sources are not scanned).
  - [x] Task 1.1. In `assertGaussianSamplesPropagation`, replace `sqrSum` and the final subtraction with Welford's
    algorithm. Keep both assertions as they are. Add a short comment saying why the variance is not computed from the
    sum of squares.
    ```java
    var resultMean = 0.0;
    var sqrDeviationSum = 0.0;
    for (var i = 1; i <= N_SAMPLES; i++) {
        final var y = evaluator.evaluate(gaussRandomizer.nextDouble());

        final var deviation = y - resultMean;
        resultMean += deviation / i;
        sqrDeviationSum += deviation * (y - resultMean);
    }

    final var resultStandardDeviation = Math.sqrt(sqrDeviationSum / N_SAMPLES);
    ```
  - [x] Task 1.2. Add the constant `MIN_DERIVATIVE_FACTOR = 10.0` and the private helper
    `nextMeanAwayFromExtrema(randomizer, evaluator, standardDeviation)`, which draws means from `MIN_RANDOM_VALUE` to
    `MAX_RANDOM_VALUE` until `|evaluateDerivative(mean)| >= MIN_DERIVATIVE_FACTOR * standardDeviation`. Its Javadoc
    explains that the first-order approximation is not accurate next to an extremum. Use it in the three callers only
    (create the standard deviation and the evaluator before the mean). The other propagation tests keep their inputs.
  - [x] Task 1.3. Add `propagate_whenExtremeMeanAndStandardDeviation_matchesRandomSamples`: with `PolynomialEvaluator`,
    for means -100 and 100 and standard deviations 1e-6 and 1e-3, call `assertPropagation` and
    `assertGaussianSamplesPropagation`. Check that it fails with the old estimate at 1e-6, so it guards against the
    defect.
    - Progress: with the old estimate temporarily restored the test failed (3 of 3 attempts) with
      `org.opentest4j.AssertionFailedError: positive delta expected but was: <NaN>`; helper restored afterwards.
  - [x] Task 1.4. Run the three tests 1000 times each without failures, using a small program kept outside the
    repository that calls the compiled test methods. Record the result in the progress note.
    - Progress: 1000 runs each, 0 failures:
      `propagate_whenSinusoidalAndDistribution_returnsPropagatedDistribution`,
      `propagateThisDistribution_whenSinusoidal_returnsPropagatedDistribution` and
      `propagate_whenPolynomialAndDistribution_returnsPropagatedDistribution`. The new corners test was also run 1000
      times with 0 failures. `NormalDistTest`: 34 run, 0 failures, 0 skipped. Harness:
      `/private/tmp/claude-501/s/946642013965/scratchpad/harness/RepeatPropagationTests.java`.
  - [x] Task 1.5. Validate the group once through the `iru-gate-runner` agent: full unit suite (`iru-java-test`) and
    static analysis (`iru-java-code-quality`) with no new findings. Production code does not change, so coverage only
    has to stay the same.
    - Progress: `mvn clean test` 227 run, 0 failures, 0 errors, 0 skipped. `NormalDist` coverage from `NormalDistTest`:
      100% lines (67/67), 100% branches (16/16). Checkstyle, PMD and SpotBugs: 0 issues, but none of them scans test
      sources in this project, so they do not check `NormalDistTest`. License header already compliant; Javadoc added
      to `assertGaussianSamplesPropagation`, Javadoc build passed.
