# irurueta-statistics

📊 **Irurueta Statistics** is a lightweight Java library for pseudo-random number generation and for working with common statistical distributions.

It provides randomizers that produce values following uniform, Gaussian and other distributions, distribution classes that evaluate probability density, cumulative distribution, and inverse cumulative distribution functions, and the low-level special functions (gamma, beta, error function) used to implement them.

[![Build Status](https://github.com/albertoirurueta/irurueta-statistics/actions/workflows/master.yml/badge.svg)](https://github.com/albertoirurueta/irurueta-statistics/actions)
[![Build Status](https://github.com/albertoirurueta/irurueta-statistics/actions/workflows/develop.yml/badge.svg)](https://github.com/albertoirurueta/irurueta-statistics/actions)

[![Bugs](https://sonarcloud.io/api/project_badges/measure?project=albertoirurueta_irurueta-statistics&metric=bugs)](https://sonarcloud.io/dashboard?id=albertoirurueta_irurueta-statistics)
[![Code Smells](https://sonarcloud.io/api/project_badges/measure?project=albertoirurueta_irurueta-statistics&metric=code_smells)](https://sonarcloud.io/dashboard?id=albertoirurueta_irurueta-statistics)
[![Coverage](https://sonarcloud.io/api/project_badges/measure?project=albertoirurueta_irurueta-statistics&metric=coverage)](https://sonarcloud.io/dashboard?id=albertoirurueta_irurueta-statistics)

[![Duplicated lines](https://sonarcloud.io/api/project_badges/measure?project=albertoirurueta_irurueta-statistics&metric=duplicated_lines_density)](https://sonarcloud.io/dashboard?id=albertoirurueta_irurueta-statistics)
[![Lines of code](https://sonarcloud.io/api/project_badges/measure?project=albertoirurueta_irurueta-statistics&metric=ncloc)](https://sonarcloud.io/dashboard?id=albertoirurueta_irurueta-statistics)

[![Maintainability](https://sonarcloud.io/api/project_badges/measure?project=albertoirurueta_irurueta-statistics&metric=sqale_rating)](https://sonarcloud.io/dashboard?id=albertoirurueta_irurueta-statistics)
[![Quality gate](https://sonarcloud.io/api/project_badges/measure?project=albertoirurueta_irurueta-statistics&metric=alert_status)](https://sonarcloud.io/dashboard?id=albertoirurueta_irurueta-statistics)
[![Reliability](https://sonarcloud.io/api/project_badges/measure?project=albertoirurueta_irurueta-statistics&metric=reliability_rating)](https://sonarcloud.io/dashboard?id=albertoirurueta_irurueta-statistics)

[![Security](https://sonarcloud.io/api/project_badges/measure?project=albertoirurueta_irurueta-statistics&metric=security_rating)](https://sonarcloud.io/dashboard?id=albertoirurueta_irurueta-statistics)
[![Technical debt](https://sonarcloud.io/api/project_badges/measure?project=albertoirurueta_irurueta-statistics&metric=sqale_index)](https://sonarcloud.io/dashboard?id=albertoirurueta_irurueta-statistics)
[![Vulnerabilities](https://sonarcloud.io/api/project_badges/measure?project=albertoirurueta_irurueta-statistics&metric=vulnerabilities)](https://sonarcloud.io/dashboard?id=albertoirurueta_irurueta-statistics)

## ✨ Features

- `UniformRandomizer` and `GaussianRandomizer` for generating pseudo-random booleans, ints, longs, floats, and doubles.
- A randomizer for each of the other distributions (from `ExponentialRandomizer` to `GeometricRandomizer`), all of them available through `Randomizer.create`.
- Distribution classes exposing p.d.f. (or p.m.f.), c.d.f., and inverse c.d.f., both as static and instance methods:
  - Continuous: normal, chi-squared, uniform, exponential, Cauchy, logistic, log-normal, Rayleigh, Weibull, Laplace, triangular, Pareto, Gumbel, gamma, beta, Student's t, F and Kolmogorov-Smirnov.
  - Discrete: Poisson, binomial and geometric.
- Common `ContinuousDistribution` and `DiscreteDistribution` interfaces; all distributions are serializable and deep copyable (`Copyable`).
- Detection of the distribution that fits some samples best, estimating its parameters by maximum likelihood, from arrays, single values or blocks of data sets of any size.
- Non-linear propagation of Gaussian uncertainty through arbitrary differentiable functions.
- `Gamma`, `Beta` and `Erf` special functions (factorials, beta function, incomplete gamma and beta functions, error function and its inverse) used internally and available for direct use.
- Implementation based on the algorithms in _Numerical Recipes, 3rd Edition_.
- No runtime third-party dependencies.

```mermaid
graph LR
    Randomizer["Randomizer"] --> Uniform["UniformRandomizer"]
    Randomizer --> Gaussian["GaussianRandomizer"]
    Randomizer --> Others["DistributionRandomizer and 19 subclasses"]
    Special["Gamma / Beta / Erf"] --> Cont["ContinuousDistribution"]
    Special --> Disc["DiscreteDistribution"]
    Cont --> ContImpl["NormalDist, ChiSqDist and 16 more"]
    Disc --> DiscImpl["PoissonDist, BinomialDist, GeometricDist"]
    ContImpl --> Propagate["Gaussian uncertainty propagation (NormalDist)"]
```

## 🚦 Project status

- Current development version: `1.5.0-SNAPSHOT`
- Java target: Java 21
- Build system: Maven
- License: Apache License 2.0
- Quality checks: GitHub Actions, JaCoCo, Surefire, and SonarCloud

## 📚 Documentation

- [Project documentation](https://albertoirurueta.github.io/irurueta-statistics/)
- [Javadoc report](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/index.html)
- [JaCoCo coverage report](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/jacoco/index.html)
- [Surefire test report](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/surefire.html)
- [Maven site report](http://albertoirurueta.github.io/irurueta-statistics/mvn-site)
- [SonarCloud dashboard](https://sonarcloud.io/dashboard?id=albertoirurueta_irurueta-statistics)

The Antora documentation source lives in [`docs/modules/ROOT`](docs/modules/ROOT).

## 📦 Installation

### Maven

For a released dependency, pin the version you want to use. Example:

```xml
<dependency>
    <groupId>com.irurueta</groupId>
    <artifactId>irurueta-statistics</artifactId>
    <version>1.4.2</version>
</dependency>
```

For local development against the current repository snapshot:

```xml
<dependency>
    <groupId>com.irurueta</groupId>
    <artifactId>irurueta-statistics</artifactId>
    <version>1.5.0-SNAPSHOT</version>
</dependency>
```

### Gradle

```kotlin
dependencies {
    implementation("com.irurueta:irurueta-statistics:1.4.2")
}
```

## 🚀 Quick examples

### Generate pseudo-random values

```java
import com.irurueta.statistics.UniformRandomizer;
import com.irurueta.statistics.GaussianRandomizer;

UniformRandomizer uniformRandomizer = new UniformRandomizer();
double uniformValue = uniformRandomizer.nextDouble(0.0, 10.0);

GaussianRandomizer gaussianRandomizer = new GaussianRandomizer(0.0, 1.0);
double gaussianValue = gaussianRandomizer.nextDouble();
```

Classes used: [`UniformRandomizer`](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/UniformRandomizer.html) ([source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/UniformRandomizer.java)), [`GaussianRandomizer`](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/GaussianRandomizer.html) ([source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/GaussianRandomizer.java)).

Values of the other distributions are generated with their own randomizers:

```java
import com.irurueta.statistics.GammaRandomizer;
import com.irurueta.statistics.PoissonRandomizer;

double waitingTime = new GammaRandomizer(2.0, 0.5).nextDouble(); // shape, rate
int events = new PoissonRandomizer(4.5).nextInt();
```

Randomizers also accept the matching distribution object, to configure them or on a single request:

```java
import com.irurueta.statistics.NormalDist;
import com.irurueta.statistics.GaussianRandomizer;

GaussianRandomizer randomizer = new GaussianRandomizer(new NormalDist(10.0, 2.5));
double sample = randomizer.nextDouble();
double other = randomizer.nextDouble(new NormalDist(0.0, 1.0)); // the stored parameters do not change
```

### Evaluate a normal distribution

```java
import com.irurueta.statistics.NormalDist;

NormalDist dist = new NormalDist(0.0, 1.0);
double density = dist.p(1.5);
double probability = dist.cdf(1.5);
double x = dist.invcdf(0.975);
```

Classes used: [`NormalDist`](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/NormalDist.html) ([source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/NormalDist.java)).

### Evaluate a chi-squared distribution

```java
import com.irurueta.statistics.ChiSqDist;

double degreesOfFreedom = 5.0;
double probability = ChiSqDist.cdf(3.2, degreesOfFreedom);
```

Classes used: [`ChiSqDist`](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/ChiSqDist.html) ([source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/ChiSqDist.java)).

### Evaluate other distributions

```java
import com.irurueta.statistics.PoissonDist;
import com.irurueta.statistics.WeibullDist;

double quantile = new WeibullDist(2.0, 1.5).invcdf(0.9);
double atMostThree = PoissonDist.cdf(3, 2.5); // throws the checked MaxIterationsExceededException
```

### Detect the distribution of some data

```java
import com.irurueta.statistics.ContinuousDistributionDetector;
import com.irurueta.statistics.GaussianRandomizer;

GaussianRandomizer randomizer = new GaussianRandomizer(5.0, 2.0);
ContinuousDistributionDetector detector = new ContinuousDistributionDetector();
double[] block = new double[1000];
for (int i = 0; i < 100; i++) { // add(value) and whole arrays work too
    randomizer.fill(block);
    detector.add(block);
}
detector.detect().ifPresent(fit -> System.out.println(fit.getType() + " BIC=" + fit.getBic()));
```

Use `DiscreteDistributionDetector` for `int` samples. See the [distribution detection documentation](https://albertoirurueta.github.io/irurueta-statistics/) for criteria, candidates and limits.

Classes used: [`ContinuousDistributionDetector`](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/ContinuousDistributionDetector.html) ([source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/ContinuousDistributionDetector.java)), [`DistributionFit`](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/DistributionFit.html) ([source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/DistributionFit.java)).

### Propagate Gaussian uncertainty through a function

```java
import com.irurueta.statistics.NormalDist;
import com.irurueta.statistics.NormalDist.DerivativeEvaluator;

NormalDist input = new NormalDist(2.0, 0.1);
DerivativeEvaluator square = new DerivativeEvaluator() {
    @Override
    public double evaluate(double x) {
        return x * x;
    }

    @Override
    public double evaluateDerivative(double x) {
        return 2.0 * x;
    }
};

NormalDist propagated = NormalDist.propagate(square, input);
```

Classes used: [`NormalDist`](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/NormalDist.html) ([source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/NormalDist.java)), [`NormalDist.DerivativeEvaluator`](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/NormalDist.DerivativeEvaluator.html) ([source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/NormalDist.java)).

## 🛠️ Build from source

Clone the repository and run Maven:

```bash
git clone https://github.com/albertoirurueta/irurueta-statistics.git
cd irurueta-statistics
mvn test
```

Useful commands:

```bash
mvn test          # run unit tests
mvn package       # build the JAR and generate JaCoCo coverage
mvn site          # generate Maven site reports
```

To build the Antora documentation locally:

```bash
cd docs
npx antora antora-playbook.yml
```

The output of the documentation examples and the figures of the distributions are generated from the library.
After changing either, regenerate them:

```bash
mvn -q compile            # in the repository root
cd docs
npm run examples          # or npm run examples:check to only verify the stored output
npm run figures
```

## 🧮 Supported statistical building blocks

| Class | Purpose | Javadoc | Source |
| --- | --- | --- | --- |
| `UniformRandomizer` | Generates pseudo-random values uniformly distributed. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/UniformRandomizer.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/UniformRandomizer.java) |
| `GaussianRandomizer` | Generates pseudo-random values following a normal distribution. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/GaussianRandomizer.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/GaussianRandomizer.java) |
| `DistributionRandomizer` | Base class of the randomizers of other distributions. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/DistributionRandomizer.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/DistributionRandomizer.java) |
| `ExponentialRandomizer` | Generates exponential distributed values. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/ExponentialRandomizer.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/ExponentialRandomizer.java) |
| `CauchyRandomizer` | Generates Cauchy distributed values. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/CauchyRandomizer.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/CauchyRandomizer.java) |
| `LogisticRandomizer` | Generates logistic distributed values. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/LogisticRandomizer.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/LogisticRandomizer.java) |
| `LognormalRandomizer` | Generates log-normal distributed values. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/LognormalRandomizer.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/LognormalRandomizer.java) |
| `RayleighRandomizer` | Generates Rayleigh distributed values. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/RayleighRandomizer.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/RayleighRandomizer.java) |
| `WeibullRandomizer` | Generates Weibull distributed values. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/WeibullRandomizer.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/WeibullRandomizer.java) |
| `LaplaceRandomizer` | Generates Laplace distributed values. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/LaplaceRandomizer.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/LaplaceRandomizer.java) |
| `TriangularRandomizer` | Generates triangular distributed values. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/TriangularRandomizer.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/TriangularRandomizer.java) |
| `ParetoRandomizer` | Generates Pareto distributed values. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/ParetoRandomizer.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/ParetoRandomizer.java) |
| `GumbelRandomizer` | Generates Gumbel distributed values. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/GumbelRandomizer.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/GumbelRandomizer.java) |
| `GammaRandomizer` | Generates gamma distributed values. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/GammaRandomizer.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/GammaRandomizer.java) |
| `ChiSqRandomizer` | Generates chi-squared distributed values. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/ChiSqRandomizer.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/ChiSqRandomizer.java) |
| `BetaRandomizer` | Generates beta distributed values. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/BetaRandomizer.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/BetaRandomizer.java) |
| `StudentTRandomizer` | Generates Student's t distributed values. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/StudentTRandomizer.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/StudentTRandomizer.java) |
| `FRandomizer` | Generates F distributed values. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/FRandomizer.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/FRandomizer.java) |
| `KSRandomizer` | Generates Kolmogorov-Smirnov distributed values. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/KSRandomizer.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/KSRandomizer.java) |
| `PoissonRandomizer` | Generates Poisson distributed values. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/PoissonRandomizer.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/PoissonRandomizer.java) |
| `BinomialRandomizer` | Generates binomial distributed values. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/BinomialRandomizer.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/BinomialRandomizer.java) |
| `GeometricRandomizer` | Generates geometric distributed values. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/GeometricRandomizer.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/GeometricRandomizer.java) |
| `NormalDist` | p.d.f., c.d.f., inverse c.d.f., and Gaussian uncertainty propagation. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/NormalDist.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/NormalDist.java) |
| `ChiSqDist` | p.d.f., c.d.f., and inverse c.d.f. of the chi-squared distribution. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/ChiSqDist.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/ChiSqDist.java) |
| `ContinuousDistribution` | Common interface of continuous distributions. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/ContinuousDistribution.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/ContinuousDistribution.java) |
| `DiscreteDistribution` | Common interface of discrete distributions. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/DiscreteDistribution.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/DiscreteDistribution.java) |
| `Copyable` | Deep copy contract. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/Copyable.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/Copyable.java) |
| `Beta` | Regularized incomplete beta function and its inverse. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/Beta.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/Beta.java) |
| `UniformDist` | Uniform distribution. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/UniformDist.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/UniformDist.java) |
| `ExponentialDist` | Exponential distribution. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/ExponentialDist.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/ExponentialDist.java) |
| `CauchyDist` | Cauchy distribution. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/CauchyDist.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/CauchyDist.java) |
| `LogisticDist` | Logistic distribution. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/LogisticDist.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/LogisticDist.java) |
| `LognormalDist` | Log-normal distribution. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/LognormalDist.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/LognormalDist.java) |
| `RayleighDist` | Rayleigh distribution. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/RayleighDist.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/RayleighDist.java) |
| `WeibullDist` | Weibull distribution. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/WeibullDist.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/WeibullDist.java) |
| `LaplaceDist` | Laplace distribution. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/LaplaceDist.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/LaplaceDist.java) |
| `TriangularDist` | Triangular distribution. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/TriangularDist.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/TriangularDist.java) |
| `ParetoDist` | Pareto distribution. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/ParetoDist.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/ParetoDist.java) |
| `GumbelDist` | Gumbel distribution. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/GumbelDist.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/GumbelDist.java) |
| `GammaDist` | Gamma distribution. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/GammaDist.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/GammaDist.java) |
| `BetaDist` | Beta distribution. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/BetaDist.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/BetaDist.java) |
| `StudentTDist` | Student's t distribution. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/StudentTDist.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/StudentTDist.java) |
| `FDist` | F (Fisher-Snedecor) distribution. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/FDist.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/FDist.java) |
| `KSDist` | Kolmogorov-Smirnov distribution. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/KSDist.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/KSDist.java) |
| `PoissonDist` | Poisson distribution. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/PoissonDist.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/PoissonDist.java) |
| `BinomialDist` | Binomial distribution. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/BinomialDist.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/BinomialDist.java) |
| `GeometricDist` | Geometric distribution. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/GeometricDist.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/GeometricDist.java) |
| `ContinuousDistributionDetector` | Detects which continuous distribution fits `double` samples best. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/ContinuousDistributionDetector.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/ContinuousDistributionDetector.java) |
| `DiscreteDistributionDetector` | Detects which discrete distribution fits `int` samples best. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/DiscreteDistributionDetector.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/DiscreteDistributionDetector.java) |
| `DistributionFit` | Estimated distribution along with its scores. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/DistributionFit.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/DistributionFit.java) |
| `Gamma` | Gamma function, factorials, beta function, incomplete gamma function. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/Gamma.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/Gamma.java) |
| `Erf` | Error function, complementary error function, and their inverses. | [javadoc](https://albertoirurueta.github.io/irurueta-statistics/mvn-site/apidocs/com/irurueta/statistics/Erf.html) | [source](https://github.com/albertoirurueta/irurueta-statistics/blob/master/src/main/java/com/irurueta/statistics/Erf.java) |

## 🤝 Contributing

Issues and pull requests are welcome.
Before submitting a change, run:

```bash
mvn test
```

For changes affecting documentation, also run:

```bash
cd docs
npx antora antora-playbook.yml
```

## 📄 License

This project is licensed under the [Apache License 2.0](https://www.apache.org/licenses/LICENSE-2.0).
