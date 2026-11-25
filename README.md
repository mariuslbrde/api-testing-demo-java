# Electronics Store — API Testing Starter (Java 21), git created

Starter project for the final API testing assignment, using **Gradle 9.9.0**, **JUnit Jupiter 6.1.3**, **Rest Assured**, and **Java 21**. The provided `electronics-store-0.0.1-SNAPSHOT.jar` is a standalone Spring Boot application that acts as the **system under test (SUT)**. The Gradle project contains the *tests*, not the store application source code.

> **Important:** Start the store in one terminal, then run the Gradle tests in a second terminal. `./gradlew test` does **not** start the store automatically.

## Requirements

- **JDK 21** installed and available as `java` and `javac`. Check with `java -version` and `javac -version`.
- An internet connection on the first Gradle run to download Gradle and Maven dependencies.
- Free TCP port **8080** for the default store configuration.
- No system-wide Gradle installation is needed: this project includes the Gradle Wrapper.

## 1. Start the Electronics Store API

Open a terminal **in the extracted project directory** (the folder containing `build.gradle` and the JAR), then run:

```bash
java -jar electronics-store-0.0.1-SNAPSHOT.jar
```

On Windows PowerShell or Command Prompt, the same `java -jar ...` command works. Keep this terminal open while running the tests. A successful startup ends with a log line similar to `Started ElectronicsStoreApplication`. The process stops when you press **Ctrl+C**.

The bundled JAR listens on **http://localhost:8080** and uses the Spring context path `/api`. Its controllers add another `/api`, so the complete REST base URL for the starter tests is:

```text
http://localhost:8080/api/api
```

**Verify that the server is running** from a second terminal:

```bash
curl http://localhost:8080/api/api/products
```

You should receive a JSON list of products containing `laptop1` (a gaming laptop). Alternatively, open the URL in a browser.

Documentation UI: [http://localhost:8080/api/swagger-ui/index.html](http://localhost:8080/api/swagger-ui/index.html)  
OpenAPI JSON: [http://localhost:8080/api/api-docs](http://localhost:8080/api/api-docs)

### If port 8080 is already taken

Start the JAR on another port, for example **18080**:

```bash
java -jar electronics-store-0.0.1-SNAPSHOT.jar --server.port=18080
```

The new products endpoint is `http://localhost:18080/api/api/products`. When running Gradle tests, supply the matching base URL as shown below. **Do not remove either `/api` segment.**

## 2. Run the starter tests

With the store running in another terminal, use the Gradle Wrapper from the project directory.

**macOS / Linux:**

```bash
./gradlew clean test
```

If needed, enable the executable bit with `chmod +x gradlew` first.

**Windows PowerShell / Command Prompt:**

```powershell
.\gradlew.bat clean test
```

The first run downloads **Gradle 9.9.0** and the project's dependencies. If you don't have an internet connection or access to Maven Central, the build may fail during dependency resolution.

**Optional settings (macOS / Linux):**

```bash
# Select the example QA config (currently points to the same bundled server).
./gradlew test -Denv=qa

# Use a server started on port 18080.
./gradlew test -DbaseUri=http://localhost:18080/api/api

# Override which existing product ID the starter tests inspect.
./gradlew test -Dtest.productId=monitor1

# Run one test class only.
./gradlew test --tests 'com.testautomation.tests.ProductApiTest'
```

On Windows, replace `./gradlew` with `.\gradlew.bat`. Quoting rules for the `--tests` argument may differ between PowerShell and Command Prompt.

The test HTML report is written to:

```text
build/reports/tests/test/index.html
```

## 3. Project structure

```text
build.gradle                               Gradle build and test dependencies
gradlew, gradlew.bat                       Cross-platform Gradle Wrapper
gradle/wrapper/                            Pinned Gradle version and bootstrap JAR
electronics-store-0.0.1-SNAPSHOT.jar       Bundled backend system under test
src/test/java/com/testautomation/
  config/Config.java                       Configuration loading and overrides
  helpers/RequestSpecFactory.java          Shared Rest Assured request setup
  services/ProductService.java             Product API wrapper
  pojos/Product.java                       Product response POJO
  tests/ProductApiTest.java                Example JUnit API tests
src/test/resources/
  config.properties                        Default profile: dev
  env/dev.properties                       Local API and timeout settings
  env/qa.properties                        Example QA profile
```

The included tests demonstrate list lookup, lookup by ID, inventory, and mapping JSON into a POJO. They are **starter examples, not the full final assignment**; extend them with meaningful API and UI coverage according to the separately provided rubric.

## 4. Troubleshooting

| Problem | What to check |
| --- | --- |
| `Connection refused` / tests cannot connect | Is the JAR still running? Does the configured `baseUri` point to the correct port? |
| HTTP `404` at `/api/products` | This bundled server's product endpoint is `/api/api/products` (two `/api` segments). |
| Port 8080 already in use | Stop the other application or use `--server.port=18080`, and override `-DbaseUri`. |
| `JAVA_HOME` / toolchain error | Install **JDK 21** and ensure the IDE and terminal use it. |
| Gradle dependency download fails | Check internet/proxy access to Gradle distributions and Maven Central. |
| Tests work in terminal but fail in IDE | Confirm JDK 21, project reimport, the selected Gradle Wrapper, and the currently running server. |
| QA profile returns 404 or connection errors | Check `src/test/resources/env/qa.properties` and the target server URL. |

### Version notes

- **Gradle:** 9.9.0 (Wrapper downloads this pinned version; the distribution checksum is verified).
- **JUnit:** 6.1.3 (the JUnit BOM aligns Jupiter and Platform components; Gradle's `junit-platform-launcher` is declared explicitly).
- **Java:** 21 for compiling/running tests. The bundled JAR's application classes also run on Java 21.
- Other testing libraries remain at their starter versions intentionally, avoiding unrelated dependency/API changes during the JUnit/Gradle upgrade.
- The bundled store is a **prebuilt binary**. Its Spring Boot dependencies are not upgraded by changing this test project's `build.gradle`. Rebuilding/upgrading the backend requires the store's source project.

No global Gradle installation is needed. For maintainers wishing to refresh the Wrapper's bootstrap scripts/JAR in addition to its pinned distribution, run the Wrapper upgrade task twice on a machine with network access:

```bash
./gradlew wrapper --gradle-version=9.9.0
./gradlew wrapper
```
### Marius Laborde PROJECT
In the docs folder, there are every md files that represents the work based on the different parts of the project : 

- Core setup, Gradle, JUnit & configuration 
- API testing and API end-to-end flows 
- UI testing, Page Objects & end-to-end flows 
- Framework design and configuration 
- Code quality, structure and readability 
- CI / Jenkins Git usage 
- Reporting and logging 
- README and documentation 
- AI-assisted development and prompting 