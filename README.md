# Tutorial Ninja Automation - TestNG + Cucumber + ExtentReports

## Overview
This project automates the Tutorial Ninja Demo store using Java 17, Selenium, Cucumber, TestNG and ExtentReports.
It covers registration (happy path + code-first validations) and login (positive & negative).

## Run tests
1. Ensure Java 17 is installed.
2. Unzip project and open in IntelliJ or Eclipse as a Gradle project.
3. Run from command line:
   ```bash
   ./gradlew clean test
   ```

## Reports
- ExtentReports: `target/extent-reports/index.html`
- Cucumber report: `target/cucumber-reports.html`
- Gradle test report: `build/reports/tests/test/index.html`

## Notes
- Uses WebDriverManager to manage ChromeDriver automatically.
- Headless mode by default for CI; edit `DriverFactory` to run headed.
- Validation engine uses Strategy Pattern for field validations.
