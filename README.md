# Electronics Store Test Automation

Java 21 test automation for a bundled Electronics Store API and the SauceDemo website. The project uses Gradle, JUnit Jupiter, Rest Assured, Selenium WebDriver, and Allure.

The API and UI tests cover two separate systems: the local Electronics Store API and SauceDemo.

## Requirements

- JDK 21
- Internet access for the first Gradle dependency download
- Chrome or Firefox for UI tests
- SauceDemo credentials supplied through environment variables for UI tests
- The repository includes the Gradle Wrapper; a separate Gradle installation is not required

## Run API tests

Start the bundled API on port `18080`:

```bash
java -jar electronics-store-0.0.1-SNAPSHOT.jar --server.port=18080
```

In a second terminal, run:

```bash
./gradlew test -Ptag=api -DbaseUri=http://localhost:18080/api/api
```

## Run UI tests

Set `SAUCEDEMO_USERNAME` and `SAUCEDEMO_PASSWORD` in the environment, then run:

```bash
./gradlew test -Ptag=ui -Dui.headless=true
```

On macOS or Linux:

```bash
export SAUCEDEMO_USERNAME=your_demo_username
export SAUCEDEMO_PASSWORD=your_demo_password
```

On Windows PowerShell:

```powershell
$env:SAUCEDEMO_USERNAME = "your_demo_username"
$env:SAUCEDEMO_PASSWORD = "your_demo_password"
```

Never commit credentials or include their values in documentation.

## Run all tests locally

Keep the API running on port `18080`, set the SauceDemo environment variables, then run:

```bash
./gradlew test -DbaseUri=http://localhost:18080/api/api -Dui.headless=true
```

The API and UI tests can also be run separately using the commands above.

## Reports

The Gradle JUnit HTML report is generated at:

```text
build/reports/tests/test/index.html
```

Allure results are written to `build/allure-results`. To run tests and generate a local Allure report:

```bash
./gradlew allureReport --depends-on-tests
```

To serve an Allure report locally after test results have been generated:

```bash
./gradlew allureServe
```

Jenkins also publishes JUnit results and the Allure report. See [Jenkins CI](docs/jenkins-ci.md).

## Configuration

The default environment is `dev`. API settings, UI URL, browser, and headless mode are configured in `src/test/resources/env/dev.properties`. The API test base URL can be overridden with `-DbaseUri=...`.

UI credentials are read from `SAUCEDEMO_USERNAME` and `SAUCEDEMO_PASSWORD`; they are not stored in the repository.

## Project structure

- `src/test/java/com/testautomation/config/` — configuration and WebDriver creation
- `src/test/java/com/testautomation/helpers/` — shared request setup, test data, and UI flows
- `src/test/java/com/testautomation/services/` — API operations
- `src/test/java/com/testautomation/pojos/` — API request and response models
- `src/test/java/com/testautomation/pages/` — Selenium Page Objects and shared components
- `src/test/java/com/testautomation/tests/` — API and UI test scenarios
- `src/test/resources/` — environment and JUnit settings
- `Jenkinsfile` — API and UI CI stages

## Documentation

- [API tests](docs/api-testing.md)
- [UI tests](docs/ui-testing.md)
- [Framework structure and configuration](docs/framework-structure.md)
- [Jenkins CI and test evidence](docs/jenkins-ci.md)
- [AI-assisted development](docs/ai-usage.md)
- [Project overview and development notes](MasterREADME.md)