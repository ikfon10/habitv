# Contributing to habiTv

Thank you for your interest in habiTv. This document explains how we work and
what we expect from contributions.

## Code of conduct

Everyone participating in issues, pull requests, and discussions is expected to
follow the [Contributor Covenant Code of Conduct](CODE_OF_CONDUCT.md).

## Where to start

- **Bug reports**: open an issue with a minimal reproduction, your OS, Java
  version (`java -version`), and the habiTv version or commit you built from.
- **Feature ideas**: open an issue first so we can agree on scope and design.
- **Security issues**: use [GitHub Security advisories](https://github.com/Mika3578/habitv/security/advisories/new)
  (see also [.github/SECURITY.md](.github/SECURITY.md)).

## Development workflow

- Target branch for pull requests: **`develop`** (do not open PRs directly to
  `master`).
- Prefer **Conventional Commits** in PR titles, for example
  `fix(tray): handle null plugin id`.
- Keep changes focused: one logical change per PR makes review and bisection
  easier.
- Match existing project conventions; see [`AGENTS.md`](AGENTS.md) for build
  commands, logging rules, and subprocess safety requirements.

## Build

- **JDK 21** and **Maven 3.9+**
- Full verify: `mvn -U clean verify`
- Integration tests (network): `mvn -Pintegration verify` when relevant

## What we will not merge

- Secrets, personal `configuration.xml`, or `grabconfig.xml`
- HTTP Maven repositories in `pom.xml`
- `Runtime.exec(String)` or other unsafe shell-string subprocess invocation
- New log4j 1.x usage (use SLF4J)

## License

By contributing, you agree that your contributions are licensed under the
Apache License, Version 2.0, the same license as the project.
