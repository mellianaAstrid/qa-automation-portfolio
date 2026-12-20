# QA Automation Portfolio

BDD test automation with **Java 17, Cucumber, REST Assured, and Appium**, running on **GitHub Actions** and **GitLab CI** with scheduled nightly runs and HTML reports.

## What is covered

| Area | Tag | Description |
|---|---|---|
| REST API | `@api` | Booking lifecycle (create, read, update, delete) and access control against the public restful-booker API |
| Settlement | `@settlement` | T0-T3 bucket allocation by business days, plus source-vs-app reconciliation that detects wrong-bucket, right-amount defects |
| Mobile | `@mobile` | Appium (UiAutomator2) Android smoke test, run locally against an emulator, excluded from CI |

## Run

```bash
# API + settlement (what CI runs)
mvn test -Dcucumber.filter.tags="not @mobile"

# Only settlement logic (fully offline)
mvn test -Dcucumber.filter.tags="@settlement"

# Mobile: start an emulator and the Appium server (appium --port 4723), then
mvn test -Dcucumber.filter.tags="@mobile"
```

Reports: `target/cucumber-report.html`.

## Structure

```
src/test/resources/features/   Gherkin scenarios (api, settlement, mobile)
src/test/java/.../api          REST Assured step definitions
src/test/java/.../settlement   bucket + reconciliation logic and steps
src/test/java/.../mobile       Appium driver, hooks, steps
.github/workflows/ci.yml       GitHub Actions (push, PR, nightly)
.gitlab-ci.yml                 GitLab CI equivalent
```

## Design notes

- Tags decide what runs where, so CI stays fast and deterministic while mobile stays local.
- The reconciliation scenarios model a real class of defect: totals match but a transaction lands in the wrong settlement bucket.
- The API base URL can be overridden with `-Dapi.baseUrl=...`.
