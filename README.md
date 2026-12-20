# QA Automation Portfolio

![CI](https://github.com/mellianaAstrid/qa-automation-portfolio/actions/workflows/ci.yml/badge.svg)

BDD test automation with **Java 17, Cucumber, and REST Assured**, running on **GitHub Actions** with a scheduled nightly run and an HTML report on every build.

## What is covered

| Area | Tag | Description |
|---|---|---|
| REST API | `@api` | Booking lifecycle (create, read, update, delete) and access control against the public restful-booker API |
| Settlement | `@settlement` | T0–T3 bucket allocation by business days, plus source-vs-app reconciliation that detects wrong-bucket, right-amount defects |

## Run locally

Requires JDK 17 and Maven.

```bash
# API + settlement (what CI runs)
mvn test

# Settlement logic only (fully offline)
mvn test -Dcucumber.filter.tags="@settlement"
```

Report: `target/cucumber-report.html`

## Structure

```
src/test/resources/features/   Gherkin scenarios (api, settlement)
src/test/java/.../api          REST Assured step definitions
src/test/java/.../settlement   Bucket and reconciliation logic, plus steps
.github/workflows/ci.yml       GitHub Actions (push, PR, nightly 08:00 WIB)
```

## Design notes

- Tags separate test areas, so any area can be run on its own.
- The reconciliation scenarios model a real class of defect: totals match, but a transaction lands in the wrong settlement bucket.
- API tests call a public demo service, so an occasional failure can come from the service being unavailable rather than from the code. The base URL can be overridden with `-Dapi.baseUrl=...`.
