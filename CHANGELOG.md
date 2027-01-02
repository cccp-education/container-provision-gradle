# Changelog

All notable changes to `container-provision-gradle` are documented in this file.

The format is based on [Keep a Changelog 1.1.0](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Changed

- Re-pinned workspace catalogue to 0.0.281 and conventions workspace plugin to 0.0.62; locks refreshed.
- Durable activation of `verifyNoGuardDuplication` guard.
- Durable activation of `verifyWorkspaceBomPin` and `verifyCentralPortalCentralized` guards.
- Adoption of the `education.cccp.build.components.plugin` convention facade
  (CNV-27 rollout): `gradle-plugin`, `publishing`, `quality`, `lint`, `kover`
  and `hygiene` are composed through a single plugin id.

### Added

- Adoption of the `education.cccp.build.hygiene` convention (CNV-HYG-3 rollout):
  `verifyActionsPinned` scans the repository `.github/` tree (workflows and
  composite actions), `verifyChangelogEntry` validates this root `CHANGELOG.md`,
  and `verifyEvals` stays a zero-fixture no-op; all three are wired to `check`.
  The convention is consumed from the `conventions-gradle` source tree via a
  conditional `includeBuild` (`.deps/conventions-gradle/conventions-plugin` in
  CI, sibling `../conventions-gradle/conventions-plugin` locally) with no
  release or version bump; every Gradle CI job checks out the source tree into
  `.deps/conventions-gradle` first.
- GitHub Actions pinned by full commit SHA across `.github/workflows/test.yml`
  and the composite action `.github/actions/checkout-conventions-source`.

### Changed

- `Test` workflow checks out `cccp-education/conventions-gradle` before any
  Gradle command (source substitution for the hygiene convention).

### Validation

- Local gates: `compileKotlin compileTestKotlin ktlintCheck validatePlugins --offline`
  and `verifyActionsPinned verifyChangelogEntry verifyEvals --offline` green.
- CI proof: manual `test.yml` run to be documented in the session report.
