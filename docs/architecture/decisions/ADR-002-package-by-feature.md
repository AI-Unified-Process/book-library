# ADR-002: Package by feature

**Status:** Accepted
**Date:** 2026-10-14
**Requirements:** NFR-010

## Context

NFR-010 requires the package rules of docs/architecture.md to be checked by automated architecture tests, so that a
violation fails the build. The rules need a structure that a test can check. The Book Library is small, and most
changes touch one feature at a time: the catalog search, or borrowing and returning.

## Decision

We organize the code by feature: one package per feature, with `ui` and `domain` inside. Cross-cutting code (layout,
configuration, security, shared UI components) lives in `core`. Inside a feature, the calls go `ui → service →
repository`; views never call a repository. ArchUnit rules in `ArchitectureTest` check this on every `./mvnw test`.

## Consequences

- Everything needed to understand or change a feature lives in one package.
- A view reaches the data only through its domain service, so every business rule holds for every caller.
- A new feature means a new package with `ui` and `domain`; the architecture tests cover it without a change.
- **Alternatives considered:** package by layer (`ui`, `service`, `repository` at the top); lost because a change to
  one use case would touch every top-level package, and the rules between features could not be checked.
