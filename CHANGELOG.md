# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

- **Demo accounts as CSV files**
    - The accounts are a dump of the database (`src/main/resources/dataset`) loaded into an empty
      database. Same accounts as before. `scripts/dataset.sh` checks, refreshes or exports it.
    - The service no longer calls nor waits for the back-office at startup. The accounts of the users
      added in the back-office since then are created by `POST /security/seeder/sync`, unchanged.
    - The roles and permissions are still synchronized at each startup, and the roles of the accounts
      when the demo data is enabled.
    - `POST /security/seeder/reset` keeps its contract and is now all or nothing.
    - The integration tests run on PostgreSQL 17 (Testcontainers) with the Liquibase changelogs,
      instead of H2. Docker is required.
    - `seeder.source` and `seeder.dependencies-check` are no longer read.

### Version

- [v1.1.1] Statistic event `USER_LOGGED_IN` sent on each login
    - New properties `avenirs.back-office.access.endpoint` and `avenirs.statistics.*`. The actor
      secret must be the same as the one of the api.
- [v1.1.0] Refactoring of feature security
    - Feature centric organization
    - Hexagonal architecture
    - CI
    - Unit test and Integration tests
    - Documentation
- [v1.0.0] CI moved to avenirs-workflows

## [Unreleased] Initial version

- First implementation. Need refactoring.
