# Implementation plan: Fail release builds that depend on SNAPSHOT versions

## Task summary

Source: GitHub issue #47
Base branch: develop
Evidence: cli; target: pr

A released version must not depend on SNAPSHOT versions, because they can change or be removed. The build must fail when
the project version is a release and any dependency is a SNAPSHOT, while `-SNAPSHOT` development builds keep working with
SNAPSHOT dependencies. This is preventive: no dependency is a SNAPSHOT today.

Choices made without asking:
- The rule is the XML given in the issue, already used in irurueta-numerical. It goes in the default
  `<build><plugins>`, not in a profile, because CI builds with `-P '!extras'` and deploys with `-P sign,extras`.
- No `<phase>` is declared: the `enforce` goal binds to `validate` by default.
- The plugin is declared first, so the rule fails before the other `validate` executions run (Checkstyle ordering and the
  build info script).
- No Java test is added: the behaviour is Maven configuration, so it is checked by running Maven on temporary poms.

Open clarifications: none

## Acceptance criteria coverage

| # | Criterion | Verification method | Covered by tasks | Evidence |
|---|---|---|---|---|
| 1 | "With the current `-SNAPSHOT` project version, the build passes, even with a SNAPSHOT dependency." | `mvn validate` on a temporary pom, and `mvn test` on the real one | Task 1, Task 3.1, Task 3.2, Task 3.3 | cli |
| 2 | "With the project version set to `1.5.0` and a SNAPSHOT dependency, the build fails and names that dependency." | `mvn validate` on a temporary pom: non-zero exit and the dependency in the output | Task 1, Task 3.1, Task 3.2 | cli |
| 3 | "With the project version set to `1.5.0` and only released dependencies, the build passes." | `mvn validate` on a temporary pom | Task 1, Task 3.1, Task 3.2 | cli |
| 4 | "`CHANGELOG.md` and `CLAUDE.md` mention the rule." | `grep` of both files | Task 2 | text |

## Current code state

Java 21 single-module Maven library, version `1.5.0-SNAPSHOT`, no Maven wrapper.

- `pom.xml`: the only dependency is `org.junit.jupiter:junit-jupiter` 5.13.4 (test). `<build><plugins>` starts at line
  117 with the comment `<!-- unit tests plugins -->` and `maven-surefire-plugin`. There is no `maven-enforcer-plugin`.
  Two executions already run in `validate`: `member-ordering` (Checkstyle) and the `groovy-maven-plugin` script.
- That script rewrites the tracked `src/main/resources/com/irurueta/statistics/build-info.properties` on every build. Run
  `git checkout -- src/main/resources/com/irurueta/statistics/build-info.properties` after building; never commit it.
- `.github/workflows/master.yml`, `develop.yml` and `manual_develop.yml` run `mvn install`, `mvn site` and `mvn deploy`,
  so they apply the rule without changes.
- `CHANGELOG.md`: `## [Unreleased]` has `Added`, `Changed` and `Fixed`. `docs/modules/ROOT/pages/whats-new.adoc` has a
  matching `== Unreleased` section with one paragraph per entry.
- `CLAUDE.md`: the `## Common commands` section describes the build and is where the rule belongs.
- `.secrets.baseline` is an untracked file that predates this work: leave it alone.

## Implementation steps

### Group 1: Rule and documentation (Parallelizable: yes)

The tasks touch different files and neither needs the other's result.

- [x] Task 1. Add the enforcer rule to `pom.xml` — `pom.xml`; full suite passes (3235 tests, rule ran and passed); no Java code, so coverage, Javadoc and quality checks do not apply.
  - [x] Task 1.1. Insert this as the first plugin of the default `<build><plugins>`, before `<!-- unit tests plugins -->`:
    ```xml
    <!-- fails the build of a release version that depends on SNAPSHOT versions -->
    <plugin>
        <groupId>org.apache.maven.plugins</groupId>
        <artifactId>maven-enforcer-plugin</artifactId>
        <version>3.7.0</version>
        <executions>
            <execution>
                <id>enforce-release-dependencies</id>
                <goals>
                    <goal>enforce</goal>
                </goals>
                <configuration>
                    <rules>
                        <requireReleaseDeps>
                            <onlyWhenRelease>true</onlyWhenRelease>
                            <message>A release version must not depend on SNAPSHOT versions.</message>
                        </requireReleaseDeps>
                    </rules>
                </configuration>
            </execution>
        </executions>
    </plugin>
    ```
- [x] Task 2. Document the rule — `CHANGELOG.md`, `CLAUDE.md`, `whats-new.adoc`; documentation only, full suite passes; no license header convention for these files.
  - [x] Task 2.1. `CHANGELOG.md`: add under `## [Unreleased]` / `### Changed` that the build of a release version now
    fails if it depends on SNAPSHOT versions (`maven-enforcer-plugin`).
  - [x] Task 2.2. `CLAUDE.md`: after the Checkstyle config paragraph of `## Common commands`, state that
    `maven-enforcer-plugin` (`requireReleaseDeps`, `onlyWhenRelease`) fails any build from `validate` on when the
    project version is a release and any dependency is a SNAPSHOT, and that `-SNAPSHOT` builds are not affected.
  - [x] Task 2.3. `docs/modules/ROOT/pages/whats-new.adoc`: add the matching paragraph to `== Unreleased` in the style
    of its neighbours (`♻️` prefix).

### Group 2: Verification (Parallelizable: yes)

Needs the rule from Task 1.

- [x] Task 3. Verify the rule and the build
  - [x] Task 3.1. In a temporary directory outside the repository, copy `pom.xml`, `checkstyle*.xml`,
    `spotbugs-exclude.xml` and `src`, and install a dummy `com.example:dummy:1.0-SNAPSHOT` jar into a temporary local
    repository, never into `~/.m2`. These options reuse the artifacts already downloaded (verified with Maven 3.9.16):
    ```bash
    -Dmaven.repo.local=<tmp>/repo -Dmaven.repo.local.tail=$HOME/.m2/repository -Dmaven.repo.local.tail.ignoreAvailability=true
    ```
    Done in the session scratchpad (`verify47`).
  - [x] Task 3.2. Run `mvn -B validate` on four variants of the pom and record the exit codes: `1.5.0-SNAPSHOT` without
    and with the dummy dependency (both pass), `1.5.0` without it (passes), `1.5.0` with it (fails and prints
    `com.example:dummy:jar:1.0-SNAPSHOT <--- is not a release dependency`). Done: exit codes 0, 0, 0, 1 as expected.
  - [x] Task 3.3. Run the full `mvn test` on the repository through the `iru-gate-runner` agent, confirm that it passes,
    and restore `build-info.properties`.
    Done: `mvn clean test` passed (3235 tests, 0 failures, 0 errors, 0 skipped); `build-info.properties` restored. No
    production or test classes changed, so coverage and code-quality checks do not apply.
