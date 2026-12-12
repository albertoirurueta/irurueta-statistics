# Implementation plan: Code best practices

## Task summary

Source: GitHub issue #29
Base branch: develop
Evidence: text; target: pr

Issue #29 asks to apply the Java best practices defined in this repository's coding skills
(`.claude/skills/iru-java-code-one-task/reference/`) to the existing code, and then to record them in `CLAUDE.md`
so they are preserved:

- **Member ordering** (`class-member-ordering.md`): static constants → static fields → instance fields →
  constructors → methods → nested types, each band ordered `public` → `protected` → package-private → `private`;
  overloads stay contiguous; private helpers live in the private band, not next to their caller.
- **Type inference** (`mandatory-rules.md`, `code-style.md`): `final var` (or `var` when reassigned) for every
  local whose type is inferable, including `for` loop indices.
- **Test method naming**: `methodBeingTested_whenCondition_expectedResult` (the ticket's `""` separators are a
  markdown-eaten underscore; the skill's rule uses `_`).
- **CLAUDE.md** documents these conventions.

Choices made:
- **Tests are split per scenario** (user decision): a test that checks a valid case and an
  `IllegalArgumentException` case becomes two (or more) methods, each with a precise three-part name. The union
  of assertions is unchanged — no assertion is dropped, no expected value or tolerance changes.
- **Checkstyle enforces overload grouping** (user decision): add `OverloadMethodsDeclarationOrder` to
  `checkstyle.xml`. Test naming is documented in `CLAUDE.md` only (checkstyle does not scan test sources).
- **Pure refactor**: no public API change, no numeric change, no change to operation order inside the
  Numerical Recipes routines. Moving a member only moves it (with its Javadoc).
- **Uninitialised numeric locals stay explicit** (`double sum;`, `int j;` in `Erf`/`Gamma`): `var` needs an
  initialiser, and hoisting the first assignment would restructure the Numerical Recipes algorithms. Initialised
  locals (`double d = 0.0;`, `final double a1 = a - 1.0;`) and loop indices become `var`.
- **New/split test methods get a one-line Javadoc** stating scenario and expected result, as the skill's
  mandatory rules require for rewritten test code; test class Javadoc is added where missing.
- **Randomizer overloads are regrouped by name** (all `fill(...)` together, all `nextXxxs(...)` per name
  together), replacing today's grouping by element type.

Open clarifications: none

## Acceptance criteria coverage

| # | Criterion | Verification method | Covered by tasks | Evidence |
|---|---|---|---|---|
| 1 | "Method, variable, inner classes ordering (from public to private depending on access modifier)" | `mvn checkstyle:checkstyle` (DeclarationOrder + OverloadMethodsDeclarationOrder) reports 0 violations; manual review of band order | Task 1, Task 2, Task 3, Task 4, Task 5, Task 6, Task 7, Task 8–17, Task 19 | text |
| 2 | "Type inference usage" | manual: no inferable explicit-type local remains (grep in Task 19) | Task 2, Task 3, Task 4, Task 5, Task 6, Task 7, Task 8–17, Task 19 | text |
| 3 | "Refactor test method names to make sure they follow the pattern: methodBeingTested + "" + conditionOfTest + "" + expectedResult." | grep: every `@Test` method matches `^[a-z]\w*_when\w+_\w+$` (Task 19) | Task 8–17, Task 19 | text |
| 4 | "Then update CLAUDE.md to make sure that these conventions are preserved in the future" | manual: CLAUDE.md has a "Code conventions" section | Task 18 | none |
| 5 | derived: behaviour is unchanged — `mvn test` passes with the same expected values, coverage does not drop, no public API change | unit tests (`iru-java-test`), `iru-java-coverage` | Task 19 | text |

## Current code state

Java 21 Maven library (no wrapper), single package `com.irurueta.statistics`; tests (JUnit 5, no Mockito) mirror
1:1 in `src/test/java`. Checkstyle (`checkstyle.xml`, already has `DeclarationOrder`), PMD and SpotBugs run under
`<reporting>`. Antora docs in `docs/`, `CHANGELOG.md` at root. Precedent: `.archive/implementation_plan_26.md`.

Production ordering problems (`src/main/java/com/irurueta/statistics/`):
- `Randomizer.java`: members grouped by element type — `nextBoolean()` (abstract), `fill(boolean[])`,
  `nextBooleans(int)`, `nextInt()`, `fill(int[])`, … — so the `fill` overloads are scattered; `create(...)`
  overloads (lines 330–406) are contiguous. Constructors: protected, protected, private (OK).
- `UniformRandomizer.java`: 32 public methods; `nextXxx`/`nextXxxs`/`fill` overloads interleaved with each other
  and with `Randomizer` overrides.
- `GaussianRandomizer.java`: private constructor (line 95) between public constructors (54, 68, 81 / 112);
  private static `requirePositive` (162) among public methods; `fill(boolean[], double)` / `nextBooleans` /
  `nextBoolean` overloads to check for contiguity.
- `NormalDist.java`: private helpers `internalP`, `internalCdf`, `internalInvcdf`,
  `requirePositiveStandardDeviation`, `internalMahalanobisDistance` (306–378) precede public `propagate(...)`
  ×4 and `propagateThisDistribution(...)` ×2 (396–483); nested `DerivativeEvaluator` interface last (OK).
- `Gamma.java`: public `invgammp` (540) after private `gser`/`gcf`/`gammpapprox` (390–500).
- `ChiSqDist.java`, `Erf.java`, `BuildInfo.java`, exception classes: ordering already compliant; only `var`
  fixes (`Erf` lines 168, 200–201).

Type inference in production: loop indices `for (int i …)` in `Erf` 168, `Gamma` 261/284, `GaussianRandomizer`
203, `Randomizer` 153/188/223/258/293, `UniformRandomizer` 89; initialised explicit locals in `Erf` 200–201,
`Gamma` 506–508, 547–549. Uninitialised declarations (`Erf` 154–199, `Gamma` 224–228, 407–409, 455–461, 501) stay.

Tests: 106 `@Test` methods across 10 classes, all named `testXxx` (UniformRandomizerTest 43, RandomizerTest 18,
GaussianRandomizerTest 14, NormalDistTest 10, GammaTest 8, ChiSqDistTest 5, ErfTest 4, BuildInfoTest 2,
MaxIterationsExceededExceptionTest 1, StatisticsExceptionTest 1). ~104 explicit-type locals remain (mostly
`for (int i …)` loops and `double`/array locals); many locals are already `final var`. Many tests mix a valid
case with `// Force IllegalArgumentException` assertions.

## Implementation steps

### Group 1: Production code and checkstyle (Parallelizable: yes)

Every task edits a different file; each is a move/`var` refactor with no behaviour change.

- [x] Task 1. Enforce overload grouping in Checkstyle _(java)_ — validated: tests pass, Checkstyle 0 findings.
  - [x] Task 1.1. In `checkstyle.xml`, add `<module name="OverloadMethodsDeclarationOrder"/>` inside `TreeWalker`,
    next to the existing `DeclarationOrder` module.
- [x] Task 2. Reorder and apply `var` in `Randomizer.java` _(java)_ — validated: tests pass, Checkstyle 0 findings.
  - [x] Task 2.1. Keep constants/fields/constructors as they are; order methods public → protected → private,
    with every overload group contiguous: `getInternalRandom`, `setInternalRandom`, `setSeed`, then the
    `nextBoolean`/`nextBooleans`, `nextInt`/`nextInts`, `nextLong`/`nextLongs`, `nextFloat`/`nextFloats`,
    `nextDouble`/`nextDoubles` groups, a single contiguous `fill(boolean[])`…`fill(double[])` group,
    `getType`, and the `create(...)` group. Each distinct method name appears in exactly one contiguous block.
  - [x] Task 2.2. Loop indices → `for (var i = 0; …)`.
- [x] Task 3. Reorder and apply `var` in `UniformRandomizer.java` _(java)_ — validated: tests pass, Checkstyle 0 findings.
  - [x] Task 3.1. Regroup methods so every overload set (`nextBoolean`, `nextBooleans`, `nextInt`, `nextInts`,
    `nextLong`, `nextLongs`, `nextFloat`, `nextFloats`, `nextDouble`, `nextDoubles`, `fill`, …) is contiguous;
    private members (if any) last.
  - [x] Task 3.2. Loop index at line 89 and any other inferable local → `var`.
- [x] Task 4. Reorder and apply `var` in `GaussianRandomizer.java` _(java)_ — validated: tests pass, Checkstyle 0 findings.
  - [x] Task 4.1. Move the private constructor `GaussianRandomizer(double, double, Random)` after all public
    constructors; move `private static double requirePositive(double)` to the end of the method section.
  - [x] Task 4.2. Keep overload groups (`nextBoolean`, `nextBooleans`, `fill`) contiguous.
  - [x] Task 4.3. Loop index at line 203 → `var`.
- [x] Task 5. Reorder `NormalDist.java` _(java)_ — validated: tests pass, Checkstyle 0 findings.
  - [x] Task 5.1. Move the private static helpers (`internalP`, `internalCdf`, `internalInvcdf`,
    `requirePositiveStandardDeviation`, `internalMahalanobisDistance`) after `propagateThisDistribution(...)`,
    keeping the `propagate` and `propagateThisDistribution` overload groups intact; nested
    `DerivativeEvaluator` stays last.
  - [x] Task 5.2. Convert any remaining inferable explicit local to `var`.
- [x] Task 6. Reorder and apply `var` in `Gamma.java` _(java)_ — validated: tests pass, Checkstyle 0 findings.
  - [x] Task 6.1. Move public `invgammp(double, double)` before the private `gser`/`gcf`/`gammpapprox` methods
    (keeping each private overload pair contiguous).
  - [x] Task 6.2. Loop indices (261, 284) and initialised locals (506–508, 547–549, e.g.
    `final var a1 = a - 1.0;`) → `var`; leave uninitialised `double x;`-style declarations untouched. Do not
    reorder statements.
- [x] Task 7. Apply `var` in `Erf.java`, `ChiSqDist.java`, `BuildInfo.java` _(java)_ — validated: tests pass, Checkstyle 0 findings.
  - [x] Task 7.1. `Erf`: loop index 168 and `double d = 0.0; double dd = 0.0;` (200–201) → `var d = 0.0;`
    `var dd = 0.0;`; uninitialised declarations stay.
  - [x] Task 7.2. `ChiSqDist`, `BuildInfo`: confirm ordering is compliant and convert any inferable explicit
    local; no change if already compliant.

### Group 2: Test classes (Parallelizable: yes)

Each task rewrites one test class: order members (constants → fields → lifecycle → tests → private helpers →
nested types), convert inferable locals to `final var` / `var` (loop indices included), split each test per
scenario and name it `methodBeingTested_whenCondition_expectedResult` (`constructor` for constructors), with a
one-line Javadoc per test method and a class Javadoc if missing. The union of assertions, expected values and
tolerances must stay identical; shared setup becomes a private helper or constant, not duplicated logic.
Example:

```java
/** Checks the density computed by the static and instance methods match for valid parameters. */
@Test
void p_whenValidParameters_returnsSameValueForStaticAndInstance() { ... }

/** Checks a non-positive x2 or nu is rejected. */
@Test
void p_whenNonPositiveArgument_throwsIllegalArgumentException() { ... }
```

- [x] Task 8. Refactor `UniformRandomizerTest.java` (43 tests) _(java)_
- [x] Task 9. Refactor `RandomizerTest.java` (18 tests) _(java)_
- [x] Task 10. Refactor `GaussianRandomizerTest.java` (14 tests) _(java)_
- [x] Task 11. Refactor `NormalDistTest.java` (10 tests) _(java)_
- [x] Task 12. Refactor `GammaTest.java` (8 tests) _(java)_
- [x] Task 13. Refactor `ChiSqDistTest.java` (5 tests) _(java)_
- [x] Task 14. Refactor `ErfTest.java` (4 tests) _(java)_
- [x] Task 15. Refactor `BuildInfoTest.java` (2 tests) _(java)_
- [x] Task 16. Refactor `MaxIterationsExceededExceptionTest.java` (1 test) _(java)_
- [x] Task 17. Refactor `StatisticsExceptionTest.java` (1 test) _(java)_

### Group 3: Documentation and validation (Parallelizable: no — documents and validates Groups 1 and 2)

- [x] Task 18. Document the conventions
  - [x] Task 18.1. Add a `## Code conventions` section to `CLAUDE.md`: member ordering (bands and visibility
    order, contiguous overloads, private helpers in the private band, same order in test classes); `final var`
    for inferable locals (exceptions: uninitialised declarations, numeric width, required supertype); `final`
    parameters; test naming `methodBeingTested_whenCondition_expectedResult`, one scenario per test, JUnit
    assertions; point to `.claude/skills/iru-java-code-one-task/reference/` as the source and note that
    Checkstyle enforces `DeclarationOrder` and `OverloadMethodsDeclarationOrder`.
  - [x] Task 18.2. Add an entry under `[Unreleased]` in `CHANGELOG.md` ("Changed: code conventions applied;
    no API or behaviour change") and run `/iru-update-docs` for any Antora page that mentions test naming or
    contribution conventions (no change expected otherwise).
- [x] Task 19. Validate _(java)_
  - [x] Task 19.1. Run the full test suite via the `iru-gate-runner` agent
    (`Agent({description: "Run tests", subagent_type: "iru-gate-runner", prompt: "Invoke Skill({skill: \"iru-java-test\"}) and report pass/fail counts"})`);
    all tests pass.
  - [x] Task 19.2. Run `iru-java-coverage` via `iru-gate-runner`; line coverage is not lower than on `develop`.
  - [x] Task 19.3. Run `iru-java-code-quality` via `iru-gate-runner`; Checkstyle (including the new overload
    check), PMD and SpotBugs report 0 findings.
  - [x] Task 19.4. Grep checks: every `@Test` method name matches `^[a-z]\w*_when\w+_\w+$`; no
    `for (int ` loops and no initialised explicit-type locals remain in `src/` other than the documented
    exceptions; `git diff develop -- src/main` shows only moved members and `var` conversions.
