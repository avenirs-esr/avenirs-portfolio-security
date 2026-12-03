# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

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
