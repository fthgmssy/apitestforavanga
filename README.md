# FakeRestAPI – API Automation Tests (JDK 14, Rest Assured, WireMock)

**Author:** Fatih Gümüşsoy

## Overview
This repository contains API test automation for the public FakeRestAPI.  
It supports two execution modes:
- **Real API (smoke only):** Runs non-mutating GET tests against the real service.
- **Local Mock (smoke + CRUD):** Uses an embedded **WireMock** server for stable, fully green CRUD scenarios (no Docker required).

## Tech Stack
- **Language:** Java 14 (JDK 14)
- **Build:** Maven
- **Test Framework:** JUnit 5 (JUnit Jupiter)
- **API Testing:** Rest Assured 5
- **Mocking:** WireMock (embedded, starts/stops automatically in tests)
- **Reporting:** Allure (JUnit 5 adapter) – optional
- **JSON:** Jackson Databind
- **Logging:** SLF4J Simple

## Requirements
- JDK **14**
- Maven **3.9+**
- (Optional) Allure CLI for reports

## Project Structure (high level)
```
src/
  main/java/com/fatihgumussoy/api/...
  test/java/com/fatihgumussoy/tests/...
  test/java/com/fatihgumussoy/tests/support/MockServerExtension.java
pom.xml
```

## How to Run

### 1) Smoke on Real API (no mocks)
Runs only GET tests against the public endpoint.
```bash
mvn -DbaseUrl=https://fakerestapi.azurewebsites.net test
```

### 2) Full Suite with Local Mock (smoke + CRUD)
Starts an embedded WireMock server on **localhost:8089** and executes both smoke and CRUD-tagged tests.
```bash
mvn -Pwith-crud -DuseMock=true test
```

### 3) Allure Report (optional)
```bash
allure serve target/allure-results
```
> Note: Allure is optional. Install the Allure CLI beforehand if you want to use this.

## Test Tags & Profiles
- Tests are tagged with `@Tag("smoke")` and `@Tag("crud")`.
- Default run executes the **smoke** group.
- The `with-crud` Maven profile enables both **smoke** and **crud** groups.

## Configuration
- **baseUrl** (System property): Real API base URL. Default comes from the code, but you can override via `-DbaseUrl=...`.
- **useMock** (System property): When `true`, tests target `http://localhost:8089` and the embedded WireMock stubs are used.

Examples:
```bash
# Real API
mvn -DbaseUrl=https://fakerestapi.azurewebsites.net test

# Local mock
mvn -Pwith-crud -DuseMock=true test
```

## WireMock Stubs (summary)
The embedded server provides:
- `GET /api/v1/Books` → returns a small list JSON
- `POST /api/v1/Books` → creates a book (201)
- `GET /api/v1/Books/{id}` → returns created book JSON
- `PUT /api/v1/Books/{id}` → 200
- `DELETE /api/v1/Books/{id}` → 204

And similarly for Authors:
- `GET /api/v1/Authors`
- `POST /api/v1/Authors`
- `GET /api/v1/Authors/{id}`
- `PUT /api/v1/Authors/{id}`
- `DELETE /api/v1/Authors/{id}`

## Troubleshooting
- **404 on smoke tests (real API):** The upstream API may change. Prefer running with `-DuseMock=true` for stable results.
- **Port 8089 already in use:** Stop the conflicting process or free the port before running `-DuseMock=true`.
- **JDK mismatch:** Ensure `java -version` resolves to **JDK 14** on your shell.

## License
MIT (or project default)
