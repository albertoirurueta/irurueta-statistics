# Implementation plan: Improve documentation

## Task summary

Source: GitHub issue #45
Base branch: develop
Evidence: screenshot,cli; target: pr
Evidence captures: /var/folders/pk/c9h_ys5j7n9djfd4c18pbnhm0000gn/T/iru-evidence-45.DIEXCk

Extend the Antora documentation so that it explains, with MathJax equations, derivations, SVG figures and runnable Java
examples: (1) each of the 21 distributions, (2) how random samples of each one are generated, and (3) how distribution
types are detected and their parameters estimated from samples. Documentation only: `src/` does not change.

Decisions taken here (challenge them in the review):
- **One page per distribution.** The formula sheet is already 319 lines without derivations, figures or code. The 19
  distributions without a page get `<slug>-distribution.adoc`; the normal and chi-squared ones keep their current pages.
  `continuous-distributions-algorithm.adoc` and `discrete-distributions-algorithm.adoc` keep their names and become
  overviews (summary table and relationship diagram), so every existing `xref:` still works.
- **Sampling and detection stay in their two mathematical pages**, because their theory (inverse transform, rejection,
  likelihood, criteria) is shared. Each distribution page only states its sampler and estimator and links there.
- **Figures come from one Java file, `docs/scripts/figures/FigureGenerator.java`**, run with the Java 21 source launcher
  against `target/classes`. Curves are therefore computed by the library, without a new dependency, without entering the
  jar, the tests, the coverage or the Checkstyle scan.
- **Examples are real Java files in the Antora `examples` family**, included in the pages with tags, and their output is
  stored next to them and included too. A script compiles and runs them, so neither code nor output is typed by hand.
- **CI is not changed.** Running the two scripts in the workflows is possible later, but the issue does not ask for it.
- **Generator, runner and examples are untagged tasks**: they are outside the Maven source sets, so the gates of the
  `java` coding skill (JaCoCo coverage, PMD, SpotBugs) do not apply to them.

Open clarifications: none

## Acceptance criteria coverage

| # | Criterion | Verification method | Covered by tasks | Evidence |
|---|---|---|---|---|
| 1 | "Each of the 21 distributions has: description, parameters and support, MathJax equations [...], at least the demonstrations listed in Part 1, SVG figures of p.d.f./mass, c.d.f. and inverse c.d.f., and a Java example." | page checklist script of Task 15.1 over the 21 pages | Tasks 1, 4-10 | text |
| 2 | "Every formula matches the parametrization and the behaviour of the code [...], including `NaN` / `+Infinity` moments and out-of-support values." | numerical check of the documented formulas against the library, Task 15.2 | Tasks 4-10, 15 | text |
| 3 | "The sampling page classifies every randomizer into its family, corrects the 'everything comes from one uniform value' premise, and proves the inverse transform and rejection methods and each derived sampler listed in Part 2." | manual: read the page against Part 2 of the issue (Task 15.3) | Task 11 | none |
| 4 | "The detection page derives every estimator of the 21 `DistributionType` values, explains BIC, AIC, AICc and the Kolmogorov-Smirnov distance, the sample summary, and the limits of the method." | manual: read the page against Part 3 of the issue (Task 15.3) | Task 12 | none |
| 5 | "Code examples exist for the three parts, compile against the current API, and any output shown was obtained by running them with a fixed seed." | `node docs/scripts/examples/run-examples.mjs --check` | Tasks 2, 4-12 | cli |
| 6 | "Figures are SVG, generated reproducibly from the library's own functions, with alt text, and consistent with the existing ones." | regenerating leaves `git status` clean; alt text check in Task 15.1; manual look at rendered figures | Tasks 1, 4-12 | screenshot |
| 7 | "`reference.adoc` lists the sources above with working links, and each mathematical section cites the ones it relies on." | HTTP check of every link in the bibliography, Task 15.1 | Tasks 3-12 | text |
| 8 | "`cd docs && npx antora antora-playbook.yml` builds without warnings or broken `xref:` targets, and MathJax and Mermaid blocks render." | Antora build with `--log-failure-level=warn`, `npm run validate:mermaid`, rendered pages in the browser | Task 15 | screenshot |
| 9 | "`nav.adoc` and `whats-new.adoc` are updated; no production or test code changes other than, if chosen, a figure generator outside `src/main`." | `git diff develop --stat -- src pom.xml` is empty | Tasks 13, 14, 15 | text |

## Current code state

- Java 21 Maven library without dependencies, one package `com.irurueta.statistics`. 18 continuous and 3 discrete
  distributions, a randomizer for each one, and two detectors. All of it is implemented; only documentation is missing.
- Antora 3.2.2 site in `docs/`, `ROOT` module, flat `pages/` folder. `docs/antora-playbook.yml` already configures MathJax
  (`@djencks/asciidoctor-mathjax`, pages declare `:stem: latexmath`) and Mermaid. The build has no warnings today.
- Mathematical pages have formulas without derivations. `docs/modules/ROOT/images` has five SVG plots with a shared style
  (view box `0 0 680 420`, class `nr-chart`, CSS variables with a `prefers-color-scheme: dark` block); no script makes them.
- There is no `examples/` folder in the module. Snippets are written inline and nothing compiles them.
- `docs/scripts/mermaid/*.mjs` sets the convention for scripts: Node ES modules without dependencies, run from `docs/`.
- `docs/ui-bundle.zip`, `docs/build` and `docs/node_modules` are not part of this change; the last two are ignored by git.

Facts that the text must respect (checked in the sources):
- Constructors: `UniformDist(a, b)`, `NormalDist(mu, sig)`, `ExponentialDist(beta)` (rate), `CauchyDist(mu, sig)`,
  `LogisticDist(mu, sig)` (`sig` is the standard deviation), `LognormalDist(mu, sig)`, `RayleighDist(sig)`,
  `WeibullDist(lambda, k)`, `LaplaceDist(mu, b)`, `TriangularDist(a, b, c)` (`c` is the mode), `ParetoDist(xm, alpha)`,
  `GumbelDist(mu, beta)`, `GammaDist(alpha, beta)` (rate), `ChiSqDist(nu)`, `BetaDist(alpha, beta)`,
  `StudentTDist(nu, mu, sig)`, `FDist(nu1, nu2)`, `KSDist()`, `PoissonDist(lambda)`, `BinomialDist(n, successProbability)`,
  `GeometricDist(successProbability)` (failures before the first success).
- Static methods take the evaluation point first and then the parameters in constructor order. `KSDist` ones are `pdfks`,
  `pks`, `qks`, `invpks`, `invqks`.
- `cdf` and `invcdf` throw the checked `MaxIterationsExceededException` in `ChiSqDist`, `GammaDist`, `BetaDist`,
  `StudentTDist`, `FDist`, `PoissonDist` and `BinomialDist`, and through the two interfaces.
- `invcdf` accepts only `0 < p < 1`, except `ChiSqDist`, which accepts `p = 0` and throws for negative values.
- `GeometricRandomizer` computes `floor(ln U / ln(1 - q))` itself; the other inversion randomizers call `invcdf(U)`
  (`KSDist.invpks(U)`).
- `java.util.Random.nextGaussian()` is specified as the polar method in the Java 21 Javadoc, and `SecureRandom` inherits it.
- `SelectionCriterion` has four values: `BIC` (default), `AIC`, `AICC` and `KOLMOGOROV_SMIRNOV`.
- Any Maven build rewrites the tracked file `src/main/resources/com/irurueta/statistics/build-info.properties`: restore it
  with `git checkout -- <file>` after every build and never commit it. `.secrets.baseline` was already untracked before
  this work and is not part of it.

## Implementation steps

Rules for every page: `:description:`, `:keywords:` and `:stem: latexmath` attributes, the AI assistance note, one sentence
per line, and a final "API reference" table with Javadoc and source links as in the current pages. Before writing a
formula, limit or exception, read the matching class in `src/main/java`; the code wins over any textbook. Cite sources with
`xref:reference.adoc#<anchor>[]`. Do not cite Wikipedia. Quote no text from the sources.

### Group 1: Tooling and bibliography (Parallelizable: yes)

- [x] Task 1. Create the figure generator `docs/scripts/figures/FigureGenerator.java`
  - [x] Task 1.1. One file with the license header, in the default package, using only the JDK and the library. Run from
    the repository root after `mvn -q compile`:
    `java -cp target/classes docs/scripts/figures/FigureGenerator.java docs/modules/ROOT/images`.
  - [x] Task 1.2. Chart helper writing the existing style: same view box, `nr-chart` class, CSS variables and dark block,
    grid, axes with labels, title, and a legend with the parameter values. Reuse the curve colours of the current SVGs, and
    give each series its own dash pattern too, so that colour is never the only difference. Add `<title>` and `<desc>`.
    Supports lines, steps (discrete c.d.f. and inverse), stems with dots (mass), bars, points and annotations.
  - [x] Task 1.3. Deterministic output: `Locale.ROOT`, coordinates with 2 decimals, fixed seeds, `\n` line ends, at most
    about 250 points per curve. Non finite and out of range values are clipped or split, never written.
  - [x] Task 1.4. Three figures for each of the 21 distributions, with 3 or 4 representative parameter sets each:
    `<slug>-distribution-pdf.svg`, `-cdf.svg` and `-invcdf.svg`, where `<slug>` is `uniform`, `normal`, `exponential`,
    `cauchy`, `logistic`, `lognormal`, `rayleigh`, `weibull`, `laplace`, `triangular`, `pareto`, `gumbel`, `gamma`,
    `chi-squared`, `beta`, `student-t`, `f`, `kolmogorov-smirnov`, `poisson`, `binomial` and `geometric`. The
    Kolmogorov-Smirnov c.d.f. figure draws both P(z) and Q(z). Poles of densities (beta, gamma, chi-squared, Weibull and F
    with small shapes) are clipped at the top of the chart.
  - [x] Task 1.5. Figures for sampling: `inverse-transform.svg` (uniform values on the vertical axis mapped through a
    c.d.f.), `rejection-sampling.svg` (envelope with accepted and rejected points), and
    `samples-{exponential,gamma,normal,poisson}.svg` (histogram of seeded samples over the theoretical density or mass).
  - [x] Task 1.6. Figures for detection: `ks-distance.svg` (empirical against fitted c.d.f. with the distance marked),
    `detection-fits.svg` (histogram of a seeded sample with the densities of its three best fits) and `detection-bic.svg`
    (difference in BIC of each candidate to the best one, as horizontal bars). The last two use the same sample as the
    example of Task 12.5.
  - [x] Task 1.7. Check: two runs give identical files, every file is well-formed XML (`xmllint --noout`), and a sample of
    each chart type is rendered and looked at in light and dark.
  - Done: 72 SVGs written to `docs/modules/ROOT/images`; two runs identical, `xmllint --noout` clean, all rendered and
    looked at (dark through inline SVG; as `<img>` the figures keep the light palette, like the five existing ones, which
    suits the light-only site). Detection sample: `GammaRandomizer(new Random(7L), 3.0, 1.5)`, `fill` of 1000 values,
    default `ContinuousDistributionDetector`, `add(samples)`, `fit()` (ranking gamma, gumbel, rayleigh). No tests,
    coverage or static analysis apply (outside the Maven source sets).
- [x] Task 2. Create the example runner `docs/scripts/examples/run-examples.mjs`
  - [x] Task 2.1. Compiles every `docs/modules/ROOT/examples/*.java` with `javac -cp target/classes` into a temporary
    folder, runs each `main`, and writes its standard output to `examples/<Name>.txt`. With `--check` it writes nothing and
    fails if any output differs. It also fails when an example does not compile or exits with an error.
  - [x] Task 2.2. Convention for examples: license header, default package, `main`, fixed seeds, output printed with
    `String.format(Locale.ROOT, ...)` and at most 6 significant digits, and a `// tag::usage[]` region with what the page
    shows. Pages include them with `include::example$<Name>.java[tag=usage]` inside a `[source,java]` block, followed by
    `include::example$<Name>.txt[]` in a literal block.
  - [x] Task 2.3. Add the npm scripts `examples`, `examples:check` and `figures` to `docs/package.json`.
  - Done: `run-examples.mjs` and the three npm scripts; tried with no examples and with temporary ones (written, up to
    date, different output, missing output, compile error, non-zero exit, unknown name), then removed.
- [x] Task 3. Extend the bibliography in `docs/modules/ROOT/pages/reference.adoc`
  - [x] Task 3.1. Give every entry an anchor (`[#nr3]`, `[#hill-1970]`, `[#marsaglia-tsang-2000]`,
    `[#hormann-1993-poisson]`, `[#hormann-1993-binomial]`, ...) and group them as in the issue: general, distributions and
    special functions, random sample generation, detection and estimation.
  - [x] Task 3.2. Add the DOI to the current entries, and every new source of the "Trusted sources to cite" section of the
    issue, with its link. The three books without a link are cited without one.
  - Done: 24 anchored entries in four groups; all URLs answered 200 and all 13 DOIs resolve at doi.org. A cross-page
    `xref:reference.adoc#<anchor>[]` with empty text renders as the literal `reference.adoc#<anchor>`: always give it a
    link text, for example `xref:reference.adoc#nr3[Press et al. 2007]`.

### Group 2: Reference page (Parallelizable: yes)

- [x] Task 4. Write `exponential-distribution.adoc` and `examples/ExponentialDistributionExample.java`, the model for every
  other distribution page, with these sections in this order:
  - [x] Task 4.1. Introduction: what it models and its relationships. "Parameters and support": constructor order, valid
    range, exception for invalid values, and the `DEFAULT_*` values of the randomizer.
  - [x] Task 4.2. "Probability density function", "Cumulative distribution function", "Inverse cumulative distribution
    function": equation, derivation and figure in each one. The density section proves that it integrates to 1.
  - [x] Task 4.3. "Mean, variance, median and mode", with derivations. For the exponential: mean 1/β and variance 1/β² by
    parts, median ln 2 / β, mode 0; and the memoryless property.
  - [x] Task 4.4. "Numerical evaluation" (only where the code does something not obvious), "Generating samples" (the
    formula, linking to `random-sampling-algorithms.adoc`), "Estimating the parameters" (the estimator, linking to
    `distribution-detection-algorithm.adoc`), "Example" and "API reference".
  - [x] Task 4.5. Build the site and look at the page before Group 3 starts: equations, figures, code and output render.
  - Done: `exponential-distribution.adoc` and `ExponentialDistributionExample.java`/`.txt`; `examples:check` up to date;
    page built and looked at in headless Chrome (equations, three figures, code and output render). The build reports only
    the four xrefs to pages of Group 3 (gamma, Weibull, Pareto, geometric). No tests, coverage or static analysis apply
    (documentation only). Usage lines of an example stay within 68 characters to avoid horizontal scrolling.

### Group 3: The other 20 distributions (Parallelizable: yes)

Each page follows Task 4 and has its own example class `<Name>DistributionExample.java`; the two pages of normal and
chi-squared keep their current content and gain what is missing. No task here edits the generator, `nav.adoc`,
`reference.adoc` or a page of another task. The derivations listed are the ones that are specific to each distribution.

- [x] Task 5. Normal family
  - [x] Task 5.1. `normal-distribution-algorithm.adoc`: integral of the density with polar coordinates, c.d.f. through
    `erfc` by substitution, moments, median and mode μ. Use the three new figures instead of `normal-distribution-plot.svg`, and delete it.
  - [x] Task 5.2. `lognormal-distribution.adoc`: density by change of variable, moments E[Xⁿ] = exp(nμ + n²σ²/2) by
    completing the square, median exp(μ), mode exp(μ − σ²).
  - Done: both pages, `NormalDistributionExample` and `LognormalDistributionExample` (`.java`/`.txt`, `examples:check` up to date);
    `normal-distribution-plot.svg` deleted (no other reference). Pages built and looked at. No tests or static analysis apply.
- [x] Task 6. Distributions with elementary formulas
  - [x] Task 6.1. `uniform-distribution.adoc`: direct integration; every value of the support is a mode.
  - [x] Task 6.2. `triangular-distribution.adoc`: piecewise integration, c.d.f. value (c − a)/(b − a) at the mode, both
    branches of the inverse, and the cases with the mode at one end.
  - [x] Task 6.3. `laplace-distribution.adoc`: both branches, variance 2b², difference of two exponentials.
  - [x] Task 6.4. `cauchy-distribution.adoc`: arctangent c.d.f., why the integral of the mean diverges so that mean and
    variance are `NaN`, ratio of two standard normal values, Student's t with ν = 1.
  - [x] Task 6.5. `logistic-distribution.adoc`: scale s = √3 σ/π, and why it makes σ the standard deviation (the standard
    logistic distribution has variance π²/3).
  - Done: five pages and their examples (outputs generated with `npm run examples`, `examples:check` up to date);
    formulas and thresholds compared numerically with the library; pages built and looked at in headless Chrome. No
    tests, coverage or static analysis apply (documentation only).
- [x] Task 7. Gamma family
  - [x] Task 7.1. `gamma-distribution.adoc`: normalization from the definition of Γ, c.d.f. as P(α, βx), moments from
    Γ(α + 1) = αΓ(α), sum of exponentials for integer α, mode (α − 1)/β for α ≥ 1.
  - [x] Task 7.2. `chi-squared-distribution-algorithm.adoc`: sum of ν squared normal values, gamma with α = ν/2 and β = 1/2,
    mean ν, variance 2ν, mode max(ν − 2, 0), and the older behaviour of `ChiSqDist`. Use the
    three new figures instead of `chi-squared-distribution-plot.svg`, and delete it. The other three SVGs do not change.
  - [x] Task 7.3. `rayleigh-distribution.adoc`: norm of two normal values in polar coordinates, median σ√(2 ln 2), mode σ.
  - [x] Task 7.4. `weibull-distribution.adoc`: substitution t = (x/λ)^k, moments λⁿ Γ(1 + n/k), hazard rate by k, special
    cases k = 1 and k = 2, mode λ((k − 1)/k)^(1/k) for k > 1 and 0 otherwise.
  - Done: `gamma-`, `rayleigh-`, `weibull-distribution.adoc` written and `chi-squared-distribution-algorithm.adoc` extended, with their four examples run by the script; `chi-squared-distribution-plot.svg` deleted. Formulas and limits checked numerically; the four pages built and looked at. No tests, coverage or static analysis apply (documentation only).
- [x] Task 8. Beta family
  - [x] Task 8.1. `beta-distribution.adoc`: B(α, β) as a ratio of gamma functions, c.d.f. I_x(α, β), moments, mode for
    α, β > 1, shapes of the density.
  - [x] Task 8.2. `student-t-distribution.adoc`: density of Z/√(V/ν) by integrating V out, c.d.f. through I_x by
    substitution, moments and where they are infinite or undefined, limit to the normal distribution, central form, Hill's
    expansion above 10000 degrees of freedom and `MIN_NU`.
  - [x] Task 8.3. `f-distribution.adoc`: ratio of scaled chi-squared values, substitution w = ν₁x/(ν₂ + ν₁x), moments
    and where they are infinite, mode for ν₁ > 2, relation F(1, ν) = t².
  - Done: `beta-distribution.adoc`, `student-t-distribution.adoc`, `f-distribution.adoc` and their examples with
    stored output; pages built and looked at in headless Chrome. The only xref warnings of these pages are to sibling
    pages of other tasks. No tests, coverage or static analysis apply (documentation only).
- [x] Task 9. Extreme values and tails
  - [x] Task 9.1. `pareto-distribution.adoc`: moments and why they diverge for α ≤ 1 and α ≤ 2, ln(X/x_m) is exponential,
    median x_m 2^(1/α), mode x_m.
  - [x] Task 9.2. `gumbel-distribution.adoc`: limit of the maximum of exponential values, moments from Γ′(1) = −γ and
    Γ″(1) = γ² + π²/6, median μ − β ln(ln 2), mode μ.
  - [x] Task 9.3. `kolmogorov-smirnov-distribution.adoc`: supremum of the Brownian bridge (stated, with a reference), the two
    series and their equivalence by the Jacobi theta transformation, why the code switches at z = 1.18 (few terms are
    enough on each side), mean and variance from the alternating series, Newton steps of the inverses.
  - Done: the Pareto, Gumbel and Kolmogorov-Smirnov pages, each with its example (`.java`/`.txt`, output generated by
    `npm run examples`); built and looked at in headless Chrome. Xrefs to sibling pages of this group were still
    unresolved at that time. No tests, coverage or static analysis apply (documentation only).
- [x] Task 10. Discrete distributions, with the convention cdf(k) = P(X ≤ k) and the generalized inverse
  - [x] Task 10.1. `poisson-distribution.adoc`: masses sum to 1, c.d.f. Q(k + 1, λ) by repeated integration by parts,
    moments, limit of the binomial, mode ⌊λ⌋ (and λ − 1 for integer λ), `DiscreteQuantileSearch`.
  - [x] Task 10.2. `binomial-distribution.adoc`: binomial theorem, c.d.f. I_{1−q}(n − k, k + 1) by differentiating with
    respect to q (the sum telescopes), moments as a sum of Bernoulli values, mode ⌊(n + 1)q⌋, accuracy limits.
  - [x] Task 10.3. `geometric-distribution.adoc`: geometric series, closed inverse and its refinement, moments from the
    derivative of the series, memoryless property, mode 0, saturation at `Integer.MAX_VALUE`.
  - Done: the three pages and `PoissonDistributionExample`, `BinomialDistributionExample` and
    `GeometricDistributionExample` (`.java`/`.txt`), up to date; site builds with no message for these pages and they were
    looked at in headless Chrome. No tests, coverage or static analysis apply (documentation only).

### Group 4: Sampling and detection (Parallelizable: yes)

- [x] Task 11. Rewrite `random-sampling-algorithms.adoc`, keeping its formulas and constants
  - [x] Task 11.1. "Sources of randomness": table with the four families of the issue and every randomizer in one of them,
    saying that most samplers start from uniform values but not all of them transform a single one. Uniform scaling, the
    polar method of `nextGaussian()` with its proof, Box-Muller for context, x = μ + σZ.
  - [x] Task 11.2. "Inverse transform": theorem and proof, generalized inverse, `inverse-transform.svg`, derivation of each
    sampler, why zeros are discarded (`nextOpenUniform()`), and U against 1 − U. State that `GeometricRandomizer` evaluates
    its formula directly. Replace `p` with `q` in the geometric formula.
  - [x] Task 11.3. "Rejection": theorem and proof, expected number of iterations, `rejection-sampling.svg`.
  - [x] Task 11.4. Gamma: derivation of the Marsaglia and Tsang transformation and acceptance test, proof of the boost for
    α < 1, use of logarithms. Then the proofs of chi-squared, beta, F and Student's t from gamma values, and log-normal.
  - [x] Task 11.5. Poisson (product of uniform values from exponential waiting times; PTRS) and binomial (symmetry,
    sequential inversion; BTRS), with the idea of transformed rejection and of the squeeze. Do not claim to derive the
    fitted constants: attribute them to Hörmann.
  - [x] Task 11.6. "Integers, floats and booleans" as derived by `DistributionRandomizer`, and `samples-*.svg`.
  - [x] Task 11.7. Examples: `InverseTransformExample` (`invcdf(u)` against the randomizer with the same seed),
    `SamplingFamiliesExample` (one randomizer per family, with `nextDouble`, `fill`, and a request with a `*Dist`) and
    `SamplerValidationExample` (empirical c.d.f. of the samples against `cdf`).
  - Done: page rewritten; `InverseTransformExample`, `SamplingFamiliesExample` and `SamplerValidationExample` with
    outputs from `run-examples.mjs`; Antora build without warnings, rendered page looked at. Documentation only: no tests,
    coverage or static analysis apply.
- [x] Task 12. Rewrite `distribution-detection-algorithm.adoc`, keeping its equations
  - [x] Task 12.1. Mermaid flow of the pipeline; likelihood, log likelihood and properties of the maximum likelihood
    estimator (with references); why log densities are computed directly.
  - [x] Task 12.2. Derivation of the closed-form estimators, of the equations of gamma, chi-squared, Weibull and Gumbel with
    why their root is unique, of the binomial profile likelihood, and of the objectives of logistic, Cauchy, Student's t,
    beta, F and triangular, with their reparametrizations, bounds and unbounded cases. Read each `*Estimator` class first.
  - [x] Task 12.3. The four values of `SelectionCriterion`: where each comes from, its penalty, when to prefer it, and the
    order of ties. The Kolmogorov-Smirnov distance with `ks-distance.svg`, its relation with `KSDist`, that it does not
    penalize parameters, and why there is no p-value.
  - [x] Task 12.4. `SampleSummary` with the second order argument for the two-point replacement, Wilson-Hilferty, and
    "Limits of the method" (best among the candidates, nested families, supports that depend on the parameters).
  - [x] Task 12.5. Examples: `DetectionExample` (ranking, best fit, parameters and scores; same sample as Task 1.6),
    `StreamingDetectionExample`, `CandidatesAndCriterionExample`, `SingleFitExample`, `DiscreteDetectionExample` and
    `ExponentialFitByHandExample` (β, log likelihood and BIC computed by hand and compared with `DistributionFit`).
    Include `detection-fits.svg` and `detection-bic.svg`.
  - Done (Task 12): page rewritten with the derivations of the 21 estimators, the criteria, the summary and the limits;
    six examples (`DetectionExample`, `StreamingDetectionExample`, `CandidatesAndCriterionExample`, `SingleFitExample`,
    `DiscreteDetectionExample`, `ExponentialFitByHandExample`) run with `npm run examples`; Antora build with no warning;
    rendered page looked at. No tests, coverage or static analysis apply (outside the Maven source sets).

### Group 5: Overviews and navigation (Parallelizable: no — Task 14 describes the pages that Task 13 links)

- [x] Task 13. Connect the new pages
  - [x] Task 13.1. `continuous-distributions-algorithm.adoc`: replace the formula sheet, already moved to the new pages,
    with a table (distribution, class, support, parameters, typical use, link) and a Mermaid diagram of the relationships.
    `discrete-distributions-algorithm.adoc`: the same, keeping "Quantile search".
  - [x] Task 13.2. `nav.adoc`: the distribution pages nested under the two overviews.
  - [x] Task 13.3. Cross-references from `distributions.adoc`, `random-generation.adoc`, `distribution-detection.adoc` and the
    documentation map of `index.adoc`. No derivation goes in these pages.
  - [x] Task 13.4. In `gamma-function.adoc` and `incomplete-beta-function.adoc`, link to the distributions that use them.
  - Done: the two overviews replaced by tables and relationship diagrams (formula sheet checked to be covered by the
    distribution pages; only the Weibull section number was missing and was added there), pages nested in `nav.adoc`,
    cross-references added. Antora build without messages, overviews and navigation looked at. Documentation only: no
    tests, coverage or static analysis apply.
- [x] Task 14. Update `whats-new.adoc` ("Unreleased") and the documentation section of `CLAUDE.md` (one page per
  distribution, and the commands that regenerate figures and examples)
  - `whats-new.adoc` and, with the user's approval, `CLAUDE.md` updated.

### Group 6: Verification (Parallelizable: yes)

- [x] Task 15. Verify the whole change; scripts that are only for this check stay out of the repository
  - [x] Task 15.1. Checklist over the 21 pages: every required section, three figures with alt text, an included example and
    at least one citation. Every link of `reference.adoc` answers. No image or example is left without a page using it.
  - [x] Task 15.2. Compare the documented formulas (density, c.d.f., inverse, mean, variance, median, mode) with the library
    at several points and parameters, coded from the text of the pages and not from the sources, and the documented
    `NaN`, `+Infinity`, out of support values and exceptions.
  - [x] Task 15.3. Read the sampling and detection pages against Parts 2 and 3 of the issue and against the `*Randomizer`,
    `GammaSampler` and `*Estimator` classes. Fix every step of a proof that does not follow.
  - [x] Task 15.4. `mvn -q compile`, regenerate the figures and run `run-examples.mjs --check`: `git status` shows no new
    difference. Then `npx antora --log-failure-level=warn antora-playbook.yml` and the Mermaid validation used in CI
    (`npm i --no-save mermaid@11 jsdom@31 puppeteer@25 && npm run validate:mermaid`), with no warning or error.
  - [x] Task 15.5. Look at one page of each kind in the browser: equations, figures, diagrams and code render.
  - [x] Task 15.6. `git diff develop --stat -- src pom.xml` is empty and `mvn test` passes.
  - [x] Task 15.7. Run `/iru-update-docs` to detect any other page or README section left out of date by this change.
