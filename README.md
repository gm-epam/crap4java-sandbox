# crap4java + JaCoCo: sandbox

Two demo Spring Boot projects (Maven and Gradle) and a clone of `crap4java`. They show how to find methods that are both complex and poorly covered by tests.

## 1. What is CRAP

**CRAP** (Change Risk Anti-Patterns) estimates how risky it is to change a method. Two factors create the risk: the method's complexity and weak test coverage. A simple method without tests is not scary, and a complex method with tests is tolerable. The combination is dangerous.

```
CRAP = CC² × (1 − coverage)³ + CC
```

- `CC` (Cyclomatic Complexity) is the number of independent paths through a method: 1 plus the number of branches.
- `coverage` is the share of the method's instructions covered by tests, from 0 to 1.

The score **never drops below CC**: you cannot cure a complex method with tests alone, you have to simplify it.

### Example

```java
double discount(boolean vip, int years, double amount) {  // start: CC = 1
    if (amount <= 0) return 0;                            // +1 (if)
    double d = 0;                                         // +0
    if (vip) d += 0.10;                                   // +1 (if)
    if (years > 5 && amount > 100) d += 0.05;             // +2 (if and &&)
    if (amount > 1000) d += 0.02;                         // +1 (if)
    return amount * d;                                    // +0
}                                                         // total: 1 + 1 + 1 + 2 + 1 = 6
```

| Method | CC | Coverage | CRAP |
|---|---|---|---|
| `getName()` (getter) | 1 | 0% | 2 |
| `discount()` | 6 | 100% | 6 |
| `discount()` | 6 | 80% | 6.3 |
| `discount()` | 6 | 0% | 42 |

A getter without tests is harmless. `discount()` without tests scores 42, and with tests 6.

## 2. What is crap4java

A command-line tool that computes CRAP for every method of a Maven or Gradle project.

1. Runs the tests with JaCoCo (Java Code Coverage, a library that measures code coverage) and gets coverage per method.
2. Computes CC from the sources (via `javac`): +1 for `if`, loops, `catch`, `?:`, each `case` (including `default`), `&&`, `||`. Constructors do not appear in the report.
3. Prints a table, worst methods on top.
4. Returns exit code `2` if any method has CRAP **above 8.0** (`0` means all good, `1` means invalid arguments).

The 8.0 threshold is hard-coded. Consequence: CC 5 needs about 51% coverage, 6 about 62%, 7 about 73%, 8 only 100%, and **for CC ≥ 9 the threshold is unreachable**, the method must be split.

Real output for `maven-demo` (rows for test methods omitted):

```
Method                         Class                                 CC    Cov%     CRAP
----------------------------------------------------------------------------------------
discount                       demo.shop.DiscountService              6   83.8%      6.2
baseRate                       demo.shop.ShippingService              5  100.0%      5.0
grade                          demo.shop.GradeService                 3   83.3%      3.0
weightSurcharge                demo.shop.ShippingService              3  100.0%      3.0
fragileSurcharge               demo.shop.ShippingService              3  100.0%      3.0
grade                          demo.shop.GradeController              1    0.0%      2.0
main                           demo.shop.MavenDemoApplication         1    0.0%      2.0
cost                           demo.shop.ShippingService              2  100.0%      2.0
```

`N/A` in the coverage column means there is no JaCoCo data (this is what test methods look like).

## 3. What is JaCoCo

JaCoCo shows which code was executed during tests. It works on bytecode, so no source changes are needed. It provides the coverage for crap4java.

1. Tests run with the JaCoCo Java agent, which inserts probes into the bytecode.
2. After the tests the agent writes a binary file, `jacoco.exec`.
3. The report step turns it into XML and HTML.

crap4java takes the **INSTRUCTION** counter (bytecode instructions) per method from the XML.

### Several tests are merged

A probe only turns on and never off, so JaCoCo takes the **union** of what all tests executed. It is not a sum of percentages.

```java
public String grade(int score) {   // CC = 3, 12 instructions
    if (score >= 90) return "A";
    if (score >= 50) return "B";
    return "F";
}
```

| Tests | Covered | CRAP |
|---|---|---|
| `grade(95)` | 5 of 12 | about 5 (calculated) |
| `grade(95)` + `grade(70)` | 10 of 12 = 83.3% | 3.0 (verified by running) |
| + `grade(10)` | 12 of 12 = 100% | 3.0 |

The first check `score >= 90` is executed by both tests but counted once. That is why it is 10 of 12, not "42% + 67%".

## 4. How they work together

In one run crap4java:

1. deletes old coverage;
2. runs the tests with JaCoCo (Maven: `mvn` with the JaCoCo goals, Gradle: `gradlew test jacocoTestReport`);
3. reads the JaCoCo XML report;
4. computes CC from the sources;
5. combines CC and coverage into CRAP.

JaCoCo is responsible for coverage; crap4java for complexity, CRAP and the threshold.

## 5. Large project

CRAP is computed **per method**. There is no overall project number (average or sum), and that is deliberate: thousands of simple methods with CRAP around 2 would hide a single method with CRAP 93. A project passes if **no method is above 8.0**.

- Look at the top of the table: the worst methods are there.
- CC ≥ 9: split the method. CC 4–8 with low coverage: write more tests. CC 1–2: ignore.
- For legacy code run `--changed` (only changed files). A full run would show hundreds of violations at once.
- Multi-module projects: crap4java groups files by module and runs the build for each one separately.
- Only tests run by `mvn test` and `gradle test` count. Failsafe (`*IT`, short for Integration Test) is not counted.

## 6. How to run

You need a **JDK** (Java Development Kit), not a JRE (Java Runtime Environment, which can only run programs). For Maven projects `mvn` on the PATH (crap4java does not use `mvnw`, the Maven Wrapper). For Gradle projects a `gradlew` (Gradle Wrapper) is enough.

```bash
# 1. Build crap4java (once)
cd crap4java && mvn -DskipTests package

# 2. Run from the root of the project you are analyzing
cd ../maven-demo        # or gradle-demo
java -jar ../crap4java/target/crap4java-0.1.0-SNAPSHOT.jar; echo "exit=$?"
```

| Arguments | What is analyzed |
|---|---|
| (none) | All `.java` files under `src/` |
| `--changed` | Only changed files |
| `File.java ...` | The given files |
| `module-a module-b` | `src/` of each folder |
| `--help` | Usage |

crap4java runs JaCoCo itself, so there is no need to run it manually. A manual run only makes sense to look at the HTML report:

```bash
# Maven: no plugin needed in pom.xml
cd maven-demo
mvn org.jacoco:jacoco-maven-plugin:0.8.14:prepare-agent test org.jacoco:jacoco-maven-plugin:0.8.14:report
open target/site/jacoco/index.html

# Gradle: the plugin in build.gradle is required (see gradle-demo/build.gradle)
cd gradle-demo
./gradlew test jacocoTestReport
open build/reports/jacoco/test/html/index.html
```

Minimal JaCoCo setup for Gradle:

```groovy
plugins { id 'jacoco' }

jacoco { toolVersion = '0.8.14' }

tasks.named('jacocoTestReport') {
    dependsOn tasks.named('test')
    reports { xml.required = true }   // crap4java reads exactly the XML
}
```

XML reports: `maven-demo/target/site/jacoco/jacoco.xml` and `gradle-demo/build/reports/jacoco/test/jacocoTestReport.xml`.

## 7. Demo projects

| Folder | What it is |
|---|---|
| `maven-demo/` | Spring Boot 4.2.1, Maven, Java 21. JaCoCo is not declared in `pom.xml` |
| `gradle-demo/` | The same code on Gradle, JaCoCo in `build.gradle` |
| `crap4java/` | Clone of `IstiN/crap4java` |

The code is identical in both projects (package `demo.shop`). The story of `ShippingService.cost`, for which crap4java computed CC = 10:

| Step | Coverage | CRAP | Result |
|---|---|---|---|
| No tests | 0% | 110 | threshold exceeded |
| 8 tests for all branches | 100% | 10.0 | threshold still exceeded |
| Method split into `baseRate`, `weightSurcharge`, `fragileSurcharge` | 100% | maximum 5.0 | threshold passed, exit code 0 |

Conclusion: with CC > 8 tests do not help, you need to refactor. Maven and Gradle give identical results.

## 8. Common problems

| Problem | Cause |
|---|---|
| `N/A` for main code | No XML report. In Gradle `xml.required = true` is needed |
| `Coverage command failed` | The build failed. Judging by the code, the same happens in Gradle without the `jacoco` plugin (not tested) |
| Both `pom.xml` and `build.gradle` in a folder | Maven is chosen |
| CC differs between crap4java and JaCoCo | crap4java counts from sources (including `default`), JaCoCo from bytecode |
| Test without `assert` | Still gives coverage: JaCoCo shows that code ran, not that it is correct |
| Threshold 8.0 | Hard-coded in `CliApplication`, not configurable |

## 9. Original and fork

Original: [unclebob/crap4java](https://github.com/unclebob/crap4java) (modeled after `crap4clj`). Fork: [IstiN/crap4java](https://github.com/IstiN/crap4java).

The fork added **Gradle support** and upgraded **JaCoCo to 0.8.14** (required for Java 25). The formula and threshold are the same.
