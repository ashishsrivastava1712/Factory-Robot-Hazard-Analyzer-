# Factory Robot Hazard Analyzer — Smart Workplace Safety System

A modular, production-grade Java application designed to evaluate, validate, and quantify workplace safety hazards when autonomous industrial robotic arms operate alongside human technicians on a factory floor.

---

## Project Overview

In modern automated manufacturing environments, high-speed robotic arms weld, lift, and assemble components in close proximity to human operators. When a robotic arm loses calibration precision or surrounding machinery deteriorates mechanically, the probability of a workplace incident escalates sharply.

**Factory Robot Hazard Analyzer** acts as a **digital safety auditor** that transforms three real-time floor measurements into a single, deterministic **Robot Hazard Risk Score**:

1. **Robot Arm Precision (`0.0` to `1.0`):** Measures mechanical accuracy (`1.0` = perfect calibration, `0.0` = severe positional drift).
2. **Worker Density (`1` to `20`):** Counts the number of human operators present inside the robot's active safety perimeter.
3. **Machinery State (`Worn`, `Faulty`, or `Critical`):** Captures the mechanical health of adjacent industrial equipment.

### Hazard Risk Formula

The total hazard risk combines **arm inaccuracy risk** with **human exposure to degraded machinery**:

$$\text{Hazard Risk Score} = \left((1.0 - \text{Arm Precision}) \times 15.0\right) + \left(\text{Worker Density} \times \text{Machine Risk Factor}\right)$$

| Machinery State | Risk Factor Multiplier | Operational Meaning |
|:---|:---:|:---|
| **`Worn`** | `1.3` | Standard operational wear with minor mechanical vibration |
| **`Faulty`** | `2.0` | Active equipment malfunction warning requiring attention |
| **`Critical`** | `3.0` | Severe mechanical defect posing maximum workplace danger |

**Score Range Bounds:**
- **Minimum Possible Score:** `1.3` (`armPrecision = 1.0`, `workerDensity = 1`, `machineryState = Worn`)
- **Maximum Possible Score:** `75.0` (`armPrecision = 0.0`, `workerDensity = 20`, `machineryState = Critical`)

---

## Key Features & Design Concepts

- **Immutable Domain Modeling (`RobotHazardInput`):** Captures telemetry inside a value object whose fields are `private final` with zero mutators, preventing accidental state corruption during safety audits.
- **Fail-Fast Input Validation (`HazardInputValidator`):** Enforces strict domain invariants in deterministic order (`null` check → arm precision finite & `[0.0, 1.0]` check → worker density `[1, 20]` check → exact case-sensitive machinery state check) before any arithmetic executes.
- **Custom Checked Domain Exception (`RobotSafetyException`):** Extends `java.lang.Exception` to force explicit error handling and deliver actionable human-readable safety messages instead of raw stack traces.
- **Type-Safe Enum Mapping (`MachineryState`):** Converts untrusted console strings into strictly typed enum constants (`Worn`, `Faulty`, `Critical`) with strict case sensitivity and `null`-safe error translation.
- **Strategy Design Pattern (`MachineryRiskStrategy`):** Encapsulates state-specific risk multipliers in dedicated classes (`WornRiskStrategy`, `FaultyRiskStrategy`, `CriticalRiskStrategy`), adhering to the Open/Closed Principle and eliminating brittle conditional chains.
- **Factory Design Pattern (`MachineryRiskFactory`):** Centralizes strategy instantiation using a Java 17 exhaustive `switch` expression over `MachineryState`.
- **Constructor Dependency Injection (`RobotHazardAuditor`):** Decouples validation and strategy dispatch from risk orchestration, enabling clean unit testing and extensible substitution.
- **GitFlow Iterative Engineering (`UC1`–`UC8`):** Built across 8 progressive feature milestones with automated JUnit 5 verification at every integration step.

---

## Tech Stack

| Layer | Technology |
|:---|:---|
| **Language** | Java SE 17 |
| **Build System** | Apache Maven (`maven-compiler-plugin`, `maven-surefire-plugin`) |
| **Testing Framework** | JUnit 5 (Jupiter API & Parameterized Tests `5.10.2`) |
| **Design Patterns** | Strategy Pattern, Factory Pattern, Dependency Injection, Immutable DTO |
| **Version Control** | Git & GitHub (GitFlow: `main`, `develop`, `feature/UC1`–`feature/UC8`) |

---

## Detailed System Architecture

### Component & Data Flow Diagram

```mermaid
flowchart TD
    CLI["FactoryRobotHazardAnalyzer (CLI Entry Point)"] -->|"Builds immutable DTO"| DTO["RobotHazardInput (Model)"]
    CLI -->|"Injects dependencies & invokes calculateHazardRisk()"| AUD["RobotHazardAuditor (Orchestrator)"]
    AUD -->|"1. Validate telemetry"| VAL["HazardInputValidator (Validation)"]
    VAL -->|"Parse & verify enum"| ENM["MachineryState (Enum)"]
    VAL -.->|"Invalid input"| EXC["RobotSafetyException (Checked Exception)"]
    ENM -.->|"Unsupported / null / case-mismatch"| EXC
    AUD -->|"2. Request strategy for MachineryState"| FAC["MachineryRiskFactory (Factory)"]
    FAC -->|"Worn"| SW["WornRiskStrategy (1.3)"]
    FAC -->|"Faulty"| SF["FaultyRiskStrategy (2.0)"]
    FAC -->|"Critical"| SC["CriticalRiskStrategy (3.0)"]
    SW -.->|"implements"| INT["MachineryRiskStrategy (Interface)"]
    SF -.->|"implements"| INT
    SC -.->|"implements"| INT
    AUD -->|"3. Compute score via strategy.getRiskFactor()"| OUT["Console Output: Robot Hazard Risk Score"]
    EXC -.->|"Caught by CLI"| ERR["Console Output: Exact Error Message"]
```

### Runtime Execution Sequence

```mermaid
sequenceDiagram
    actor Operator
    participant CLI as FactoryRobotHazardAnalyzer
    participant Input as RobotHazardInput
    participant Auditor as RobotHazardAuditor
    participant Validator as HazardInputValidator
    participant State as MachineryState
    participant Factory as MachineryRiskFactory
    participant Strategy as MachineryRiskStrategy

    Operator->>CLI: Enter armPrecision, workerDensity, machineryState
    CLI->>Input: new RobotHazardInput(precision, density, state)
    CLI->>Auditor: calculateHazardRisk(input)
    Auditor->>Validator: validate(input)
    Validator->>Validator: Check non-null, precision in [0.0,1.0] & finite, density in [1,20]
    Validator->>State: fromString(machineryState)
    alt Validation Fails
        State-->>Auditor: throws RobotSafetyException
        Auditor-->>CLI: propagates RobotSafetyException
        CLI-->>Operator: Print safetyEx.getMessage()
    else Validation Succeeds
        State-->>Validator: MachineryState enum constant
        Validator-->>Auditor: validated MachineryState
        Auditor->>Factory: createStrategy(state)
        Factory-->>Auditor: Concrete MachineryRiskStrategy
        Auditor->>Strategy: getRiskFactor()
        Strategy-->>Auditor: 1.3 | 2.0 | 3.0
        Auditor-->>CLI: ((1.0 - precision) * 15.0) + (density * riskFactor)
        CLI-->>Operator: Print "Robot Hazard Risk Score: <score>"
    end
```

### Package & Class Responsibility Table

| Package | Class / Interface | Role & Responsibility |
|:---|:---|:---|
| `com.factory.robot` | `FactoryRobotHazardAnalyzer` | Console entry point (`main`); prints banner/prompts, reads stdin via `Scanner`, wires dependencies, executes audit, and formats either the computed score or `RobotSafetyException` message. |
| `com.factory.robot.auditor` | `RobotHazardAuditor` | Core orchestration engine; accepts `HazardInputValidator` and `MachineryRiskFactory` via constructor injection and computes the final hazard formula. |
| `com.factory.robot.model` | `RobotHazardInput` | Immutable telemetry DTO encapsulating `armPrecision` (`double`), `workerDensity` (`int`), and `machineryState` (`String`). |
| `com.factory.robot.validation` | `HazardInputValidator` | Fail-fast validation gate verifying non-null input, finite precision within `[0.0, 1.0]`, density within `[1, 20]`, and delegating state parsing to `MachineryState`. |
| `com.factory.robot.enums` | `MachineryState` | Defines supported states (`Worn`, `Faulty`, `Critical`) and provides strict case-sensitive `fromString(String)` conversion. |
| `com.factory.robot.factory` | `MachineryRiskFactory` | Dispatches a `MachineryState` enum value to its corresponding concrete `MachineryRiskStrategy` implementation (rejecting `null`). |
| `com.factory.robot.strategy` | `MachineryRiskStrategy` | Functional contract (`double getRiskFactor()`) abstracting state-specific risk factor lookup. |
| `com.factory.robot.strategy` | `WornRiskStrategy` | Concrete strategy returning risk factor `1.3`. |
| `com.factory.robot.strategy` | `FaultyRiskStrategy` | Concrete strategy returning risk factor `2.0`. |
| `com.factory.robot.strategy` | `CriticalRiskStrategy` | Concrete strategy returning risk factor `3.0`. |
| `com.factory.robot.exception` | `RobotSafetyException` | Custom checked domain exception conveying exact workplace safety validation errors. |

---

## Development Milestones (`UC1`–`UC8`)

The codebase evolved cleanly through 8 incremental GitFlow feature branches merged into `develop`:

| Milestone | Scope & Deliverable |
|:---|:---|
| **UC1** | Static startup banner and Maven project scaffolding (`pom.xml` + standard layout). |
| **UC2** | Interactive console input collection for arm precision, worker density, and machinery state. |
| **UC3** | Core mathematical hazard risk assessment formula implementation. |
| **UC4** | Conditional boundary validation (`armPrecision` in `0.0–1.0`, `workerDensity` in `1–20`). |
| **UC5** | Refactored input checks into dedicated modular validation methods (`HazardInputValidator`). |
| **UC6** | Introduced custom checked `RobotSafetyException` for structured domain error reporting. |
| **UC7** | Replaced raw string comparisons with type-safe `MachineryState` enum mapping. |
| **UC8** | Full modular OOP architecture refactoring introducing `RobotHazardInput`, `MachineryRiskStrategy` hierarchy, `MachineryRiskFactory`, and `RobotHazardAuditor` with dependency injection. |

---

## Complete Directory Structure

```text
Factory-Robot-Hazard-Analyzer-/
├── pom.xml
├── .gitignore
└── src/
    ├── main/
    │   └── java/
    │       └── com/factory/robot/
    │           ├── FactoryRobotHazardAnalyzer.java
    │           ├── auditor/
    │           │   └── RobotHazardAuditor.java
    │           ├── enums/
    │           │   └── MachineryState.java
    │           ├── exception/
    │           │   └── RobotSafetyException.java
    │           ├── factory/
    │           │   └── MachineryRiskFactory.java
    │           ├── model/
    │           │   └── RobotHazardInput.java
    │           ├── strategy/
    │           │   ├── CriticalRiskStrategy.java
    │           │   ├── FaultyRiskStrategy.java
    │           │   ├── MachineryRiskStrategy.java
    │           │   └── WornRiskStrategy.java
    │           └── validation/
    │               └── HazardInputValidator.java
    └── test/
        └── java/
            └── com/factory/robot/
                ├── FactoryRobotHazardAnalyzerTest.java
                ├── auditor/
                │   └── RobotHazardAuditorTest.java
                ├── enums/
                │   └── MachineryStateTest.java
                ├── exception/
                │   └── RobotSafetyExceptionTest.java
                ├── factory/
                │   └── MachineryRiskFactoryTest.java
                ├── model/
                │   └── RobotHazardInputTest.java
                ├── strategy/
                │   ├── CriticalRiskStrategyTest.java
                │   ├── FaultyRiskStrategyTest.java
                │   ├── MachineryRiskStrategyTest.java
                │   └── WornRiskStrategyTest.java
                └── validation/
                    └── HazardInputValidatorTest.java
```

---

## Test Suite Inventory & Verification Coverage

The test suite mirrors every production package 1-to-1 under `src/test/java/com/factory/robot/`, comprising **11 test classes** and **161 JUnit 5 test executions** (0 failures, 0 errors, 0 skipped).

### Test Folders & Packages

- `src/test/java/com/factory/robot` — End-to-end CLI workflow tests (`System.in` / `System.out` redirection)
- `src/test/java/com/factory/robot/auditor` — Orchestration, exact formula math, boundary corners, and DI integration tests
- `src/test/java/com/factory/robot/enums` — Strict enum lookup, case-sensitivity, and null/blank rejection tests
- `src/test/java/com/factory/robot/exception` — Checked exception hierarchy and exact message preservation tests
- `src/test/java/com/factory/robot/factory` — Factory dispatch, instance creation, and null-safety tests
- `src/test/java/com/factory/robot/model` — DTO field getters, raw value preservation, and reflection-based immutability tests
- `src/test/java/com/factory/robot/strategy` — Interface contract, concrete risk multipliers, severity ordering, and extensibility tests
- `src/test/java/com/factory/robot/validation` — Boundary edges, non-finite IEEE-754 floats, and fail-fast validation precedence tests

### Complete File-by-File Test Suite Inventory

| Test Package | Test Class File | Test Count | Verified Scenarios |
|:---|:---|:---:|:---|
| `com.factory.robot` | `FactoryRobotHazardAnalyzerTest.java` | **18** | Banner/prompt ordering; happy-path CLI runs across `Worn`, `Faulty`, `Critical` and boundary corners (`16.3`, `2.0`, `60.0`, `75.0`); CLI validation error output for invalid precision (`-0.001`, `1.001`, `1.3`), invalid density (`0`, `-5`, `21`), unsupported/case-mismatched/blank machinery states without printing a score. |
| `com.factory.robot.auditor` | `RobotHazardAuditorTest.java` | **38** | Exact formula verification across all 3 states & all 4 valid boundary corners (`0.0/1`, `1.0/1`, `0.0/20`, `1.0/20`); rejection of invalid/non-finite precision (`-0.001`, `-1.0`, `1.001`, `1.3`, `NaN`, `+Infinity`, `-Infinity`), invalid density (`-5`, `0`, `21`, `26`), blank/case-mismatched/null states, and `null` input with exact error messages; custom injected `MachineryRiskFactory` collaboration. |
| `com.factory.robot.enums` | `MachineryStateTest.java` | **23** | Exact enum constant count & order (`Worn`, `Faulty`, `Critical`); valid `fromString` conversions; rejection of 7 case-mismatched variants (`worn`, `WORN`, `faulty`, etc.), 11 blank/whitespace/padded/unsupported strings, and `null` with exact `"Error: Unsupported machinery state"` message. |
| `com.factory.robot.exception` | `RobotSafetyExceptionTest.java` | **8** | Exact preservation of all 4 domain error messages; verified checked `Exception` inheritance (not `RuntimeException`); empty and `null` message handling; throw/catch integrity. |
| `com.factory.robot.factory` | `MachineryRiskFactoryTest.java` | **8** | Concrete strategy dispatch (`WornRiskStrategy` `1.3`, `FaultyRiskStrategy` `2.0`, `CriticalRiskStrategy` `3.0`); exhaustive `@EnumSource` coverage; fresh instance per invocation; `null` rejection with exact `"Error: Unsupported machinery state"` message. |
| `com.factory.robot.model` | `RobotHazardInputTest.java` | **9** | Getter initialization across typical and boundary inputs; raw preservation of `NaN`, `Infinity`, negative density, and `null`/blank state for downstream validation; reflection verification that all 3 fields are `private final` with zero setters; instance independence. |
| `com.factory.robot.strategy` | `MachineryRiskStrategyTest.java` | **6** | Reflection check confirming single-method interface (`double getRiskFactor()`); polymorphic dispatch across all 3 strategies; strict severity ordering (`1.3 < 2.0 < 3.0`); lambda extensibility check. |
| `com.factory.robot.strategy` | `WornRiskStrategyTest.java` | **4** | Interface implementation, exact `1.3` multiplier, determinism across calls/instances, strictly positive and below `FaultyRiskStrategy`. |
| `com.factory.robot.strategy` | `FaultyRiskStrategyTest.java` | **4** | Interface implementation, exact `2.0` multiplier, determinism across calls/instances, strictly between `Worn` and `Critical`. |
| `com.factory.robot.strategy` | `CriticalRiskStrategyTest.java` | **4** | Interface implementation, exact `3.0` multiplier, determinism across calls/instances, highest built-in multiplier. |
| `com.factory.robot.validation` | `HazardInputValidatorTest.java` | **39** | All 4 valid boundary corners (`0.0`/`1.0` × `1`/`20`) + mid-range inputs; `null` input rejection; 10 invalid/non-finite precision tests (`-0.001`, `-Double.MIN_VALUE`, `1.001`, `NaN`, `±Infinity`, etc.); 8 invalid density tests (`Integer.MIN_VALUE`, `-5`, `0`, `21`, `Integer.MAX_VALUE`, etc.); 11 invalid/blank/case-mismatched state strings + `null` state; fail-fast precedence order verification. |
| **Total** | **11 Test Classes** | **161** | **100% Pass Rate (0 Failures, 0 Errors, 0 Skipped)** |

---

## Sample Input / Output

### Example 1 — Valid Audit (`Critical` State)

```text
Factory Robot Hazard Analyzer
Enter Arm Precision:
0.5
Enter Worker Density:
10
Enter Machinery State:
Critical
Robot Hazard Risk Score: 37.5
```

### Example 2 — Valid Audit (`Worn` Boundary Minimum)

```text
Factory Robot Hazard Analyzer
Enter Arm Precision:
1.0
Enter Worker Density:
1
Enter Machinery State:
Worn
Robot Hazard Risk Score: 1.3
```

### Example 3 — Validation Error (Out-of-Range Arm Precision)

```text
Factory Robot Hazard Analyzer
Enter Arm Precision:
1.3
Enter Worker Density:
10
Enter Machinery State:
Worn
Error: Arm precision must be 0.0-1.0
```

### Example 4 — Validation Error (Case-Mismatched Machinery State)

```text
Factory Robot Hazard Analyzer
Enter Arm Precision:
0.5
Enter Worker Density:
10
Enter Machinery State:
critical
Error: Unsupported machinery state
```

---

## Setup Instructions

### Prerequisites
- **Java Development Kit (JDK):** Java 17 or higher (`java -version`)
- **Apache Maven:** Maven 3.9+ (`mvn -version`)

### Clone & Build

```bash
git clone https://github.com/AshishSrivastava01/Factory-Robot-Hazard-Analyzer-.git
cd Factory-Robot-Hazard-Analyzer-
mvn clean compile
```

---

## Execution Steps

Compile and launch the interactive console application:

```bash
mvn compile
java -cp target/classes com.factory.robot.FactoryRobotHazardAnalyzer
```

Follow the on-screen prompts to enter **Arm Precision** (`0.0`–`1.0`), **Worker Density** (`1`–`20`), and **Machinery State** (`Worn`, `Faulty`, or `Critical`).

---

## How to Clone, Set Up & Run (For Other Users)

Anyone cloning this repository onto a new machine (reviewers, teammates, or contributors) can get up and running in a few minutes:

### 1. Check Prerequisites
- **Git** (`git --version`)
- **JDK 17+** (`java -version`)
- **Apache Maven 3.9+** (`mvn -v`)
- *(No database or external services required!)*

### 2. Clone the Repository
```bash
# Option A: HTTPS (recommended for quick cloning)
git clone https://github.com/ashishsrivastava1712/Factory-Robot-Hazard-Analyzer-.git
cd Factory-Robot-Hazard-Analyzer-

# Option B: SSH (if you have GitHub SSH keys configured)
git clone git@github.com:ashishsrivastava1712/Factory-Robot-Hazard-Analyzer-.git
cd Factory-Robot-Hazard-Analyzer-
```
*(If you plan to submit changes via Pull Request, click **Fork** on GitHub first and clone your forked repository URL instead.)*

### 3. Switch to the Code Branch (`develop`)
> **Important:** The default `main` branch contains only the project documentation (`README.md`). All application source code and automated tests live on the **`develop`** branch.

```bash
git fetch --all
git checkout develop
```

### 4. Configure Your Local Machine
No database, `.env`, or external service setup is required — this is a self-contained Java 17 Maven application.

### 5. Run Tests & Start the Application
```bash
# 1. Compile and run all 161 JUnit 5 unit tests
mvn clean test

# 2. Run the interactive CLI application
java -cp target/classes com.factory.robot.FactoryRobotHazardAnalyzer
```
**IDE Setup (IntelliJ IDEA / Eclipse / VS Code):** Import as a Maven project (`pom.xml`), select JDK 17+, and run `com.factory.robot.FactoryRobotHazardAnalyzer`.

**Verify:** Enter `0.5`, `10`, `Critical` when prompted → prints `Robot Hazard Risk Score: 37.5`.

### 6. Common First-Time Setup Tips
- **Don't see `src/` after cloning?** Run `git checkout develop` — you are still on the documentation-only `main` branch.
- **Port conflict (`8080` or `5173` already in use)?** Stop the process occupying the port or override the port locally before starting.
- **Permission error on `./mvnw` (macOS/Linux)?** Run `chmod +x mvnw` once before executing `./mvnw`.

---

## How to Start the Application

Follow these step-by-step instructions to start the **Factory Robot Hazard Analyzer** interactive CLI application:

### Step 1: Clone & Switch to the Code Branch (`develop`)
```bash
git clone https://github.com/ashishsrivastava1712/Factory-Robot-Hazard-Analyzer-.git
cd Factory-Robot-Hazard-Analyzer-
git checkout develop
```

### Step 2: Compile the Project
Make sure **JDK 17+** and **Apache Maven 3.9+** are installed, then compile:
```bash
mvn clean compile
```

### Step 3: Launch the Application
**Option A — Run via `java` CLI:**
```bash
java -cp target/classes com.factory.robot.FactoryRobotHazardAnalyzer
```

**Option B — Run via Maven Exec Plugin:**
```bash
mvn exec:java -Dexec.mainClass="com.factory.robot.FactoryRobotHazardAnalyzer"
```

**Option C — From IntelliJ IDEA / Eclipse:**
Open `src/main/java/com/factory/robot/FactoryRobotHazardAnalyzer.java` and run the `main()` method.

### Step 4: Interact with the Console Prompts
When started, enter the three values as prompted:
```text
Enter Arm Precision (0.0 - 1.0):
0.5
Enter Worker Density (1 - 20):
10
Enter Machinery State (Worn/Faulty/Critical):
Critical
Robot Hazard Risk Score: 37.5
```

---

## Testing Instructions

Run the complete JUnit 5 test suite (161 tests across 11 classes):

```bash
mvn test
```

Run a specific test class (for example, the validator or auditor suite):

```bash
mvn test -Dtest=HazardInputValidatorTest
mvn test -Dtest=RobotHazardAuditorTest
```

---

## Author

**Ashish Srivastava**
