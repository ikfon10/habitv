# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Changed

- **P2.5 (partial)** — named background threads: new **`HabitvExecutors`** in
  `fwk/framework` (`newThread`, `namedDaemonFactory`); **`CmdExecutor`** worker
  and killer threads use it; **trayView** (`DownloadController`,
  `UpdateController`, `ToDownloadController`, `HabitTvViewManager`) and CLI
  **shutdown hooks** (`ConsoleLauncher`, `HabiTvSplashScreen`) use named
  threads / `Thread.ofPlatform()`. **Download search** no longer called
  `Runnable.run()` on the FX thread (now starts a proper background thread).
- Removed unused **`RTMPDUMP_CMD`** from **`ArteConf`** (rtmpdump is obsolete).

### Breaking

- **Removed legacy downloader plugins** `rtmpDump` and `adobeHDS` from the Maven reactor (including the embedded `AdobeHDS.php`). HDS and RTMP download paths are no longer shipped; use **`yt-dlp`** / **`ffmpeg`** instead.
- **Plugin auto-update** now prefers **`update-manifest.json`** published next to `plugins.txt` under `{UPDATE_URL}` (for GitHub Releases: `…/releases/latest/download/update-manifest.json`). Each plugin entry must include `version`, `url`, and ideally **`sha256`** (hex); the updater verifies the digest before installing when `sha256` is present. If the manifest is missing, the old Maven-style HTML directory index is still attempted as a fallback (not applicable to raw GitHub “latest/download” URLs).

### Added

- **Phase 2.4 — typed Jackson parsing (partial)**:
  - New **`JsonParseUtils`** helper in `fwk/framework` with a shared
    `ObjectMapper` (`FAIL_ON_UNKNOWN_PROPERTIES=false`) and typed
    `parse(..., Class<T>)` / `parse(..., TypeReference<T>)` overloads for
    both `String` and `InputStream`; wraps `IOException` as
    `TechnicalException`. Covered by `JsonParseUtilsTest` (5 cases).
  - **SFR plugin** migrated to a typed `SfrEpisode` record
    (`@JsonIgnoreProperties(ignoreUnknown=true)`,
    `@JsonProperty`-annotated fields); drops the `@SuppressWarnings("unchecked")`
    at the parse site. Other providers (canalPlus, pluzz, youtube,
    globalnews) still use `Map<String, Object>` casts — tracked as a
    follow-up; moving them requires writing provider-specific record
    hierarchies for deeply nested JSON.
- **Phase 2.5 — JUnit 5 + test stack**:
  - Live provider/downloader harness tests (`BasePluginProviderTester` /
    `BasePluginUpdateTester` subclasses, `MessageReceiverTest`, etc.) use
    **`@Tag("integration")`** and run only with **`mvn -Pintegration`** /
    **`just integration`** (default `verify` stays offline-friendly).
  - Replaced JUnit 4 with **JUnit Jupiter 5.11**, **Mockito 5.14**
    (`mockito-junit-jupiter`), and **AssertJ 3.27** (managed in the parent
    BOM / `dependencyManagement`); all module `junit:junit` test deps
    migrated.
  - **`plugin-tester`** now depends on **`junit-jupiter-api`** (compile) for
    lifecycle annotations on the shared harness in `src/main`.
  - Surefire excludes **`integration`** by default; **`integration` Maven
    profile** runs only tagged tests (`combine.self="override"` on groups).
  - **JaCoCo `check`** on **`fwk/framework`** and **`application/core`**
    (line `COVEREDRATIO` minimum **0.08** until coverage is raised toward
    the 60% goal in `tests.mdc`).
  - `@TempDir` for `FileChecksumUtilsTest`; `@Disabled` for legacy/skipped
    cases (`GrabConfigDAOTest`, `XMLUserConfigTest`, `DownloadTaskTest` local
    path, `TestFfmpegCmdExecutor` fake progression).
- **Phase 2.3 — typed exception hierarchy + UI handler**:
  - New marker interface **`HabiTvException`** (with a `getUserMessage()`
    default).
  - New abstract roots **`HabiTvBusinessException`** (user-recoverable) and
    **`HabiTvTechnicalException`** (infrastructure/bug).
  - Existing exceptions retrofitted:
    `TechnicalException`, `ExecutorFailedException`, `ExportFailedException`,
    `HungProcessException` → technical;
    `DownloadFailedException`, `InvalidEpisodeException` → business (marker
    interface, stays checked);
    `ExecutorStoppedException` → `HabiTvException` only (control-flow signal).
  - Removed side-effect logging from the `ExecutorFailedException`
    constructor (callers decide when to log — no duplicates on rethrow).
  - Added `ExceptionHierarchyTest` to pin the categorization.
- **`UiExceptionHandler`** (new, in `application/trayView`): registered by
  `HabiTvSplashScreen`. Routes business errors to a warning dialog with the
  localized message; technical errors to an error dialog with expandable
  stack-trace and an "Ouvrir le dossier du log" button (opens the Logback
  log folder via `java.awt.Desktop`). `ExecutorStoppedException` is silently
  ignored.

### Style

- **Spotless baseline applied** across the reactor (296 files reformatted)
  with palantir-java-format 2.50 for Java and sortPom for every `pom.xml`
  (including XML prolog and 2-space indentation). The `quality` workflow
  now enforces `spotless:check` (no longer `continue-on-error`).

### Security

- **CodeQL fixes for 10 high-severity alerts on PR #21**:
  - **Zip Slip (CWE-22) in `ZipUtils`**: rewrote `unZipIt` to canonicalize each
    entry path and reject anything that resolves outside the destination
    folder. Extraction now uses try-with-resources, SLF4J logging, and a
    dedicated `TechnicalException` wrapper instead of
    `System.out`/`printStackTrace`.
  - **Uncontrolled path traversal (CWE-22) in `Updater`** (7 annotated
    locations): all file operations in `update(...)`, `updateFile(File,
    File)`, and `downloadFile(...)` now go through
    `Updater.ensureInside(base, candidate)` which canonicalizes both paths
    and refuses anything outside the configured update folder. Artifact
    names are validated against `[A-Za-z0-9._-]+` up front.
  - **URL scheme pinning**: `Updater.downloadFile` now only accepts
    `https://` and `file://` URLs (was: whatever `new URL(String)` would
    parse).
  - **Path traversal in `JarUpdater.getCurrentVersion`**: reads go through
    `Updater.ensureInside`.
  - **ReDoS (CWE-1333) in `SFRPluginManager`**: regex
    `"var url = \"(.*)\";"` replaced with the non-backtracking
    `"var url = \"([^\"]*)\";"`.
- **Dependency bumps per Snyk advisory** (PR #21, 5 new issues):
  - **Jackson** `2.17.2` → **`2.21.2`** — fixes
    [SNYK-JAVA-COMFASTERXMLJACKSONCORE-15365924](https://security.snyk.io/vuln/SNYK-JAVA-COMFASTERXMLJACKSONCORE-15365924)
    and
    [SNYK-JAVA-COMFASTERXMLJACKSONCORE-15907551](https://security.snyk.io/vuln/SNYK-JAVA-COMFASTERXMLJACKSONCORE-15907551)
    (CVSS 8.7 high, resource-allocation DoS in `jackson-core`).
  - **Logback** `1.5.15` → **`1.5.25`** — fixes the medium- and
    low-severity `logback-core` external-initialization issues
    (CVE-2026-1225).
  - **`commons-lang` 2.6 → `commons-lang3` 3.18.0** — drops the vulnerable
    2.x line **and** clears the follow-up Snyk advisory against
    `commons-lang3 3.17.0` (CVE-2025-48924, CVSS 8.8 high, uncontrolled
    recursion via `ClassUtils.getClass`; fixed in 3.18.0).
    Imports rewritten across 7 plugin modules
    (`org.apache.commons.lang.* → org.apache.commons.lang3.*`).
- **Hardcoded YouTube Data API key removed** from
  `plugins/youtube/.../YoutubeConf.java` (it was committed in earlier
  releases and remains in the git history). The key must now be supplied via
  the `habitv.youtube.apiKey` system property or the
  `HABITV_YOUTUBE_API_KEY` environment variable; `YoutubeConf.requireApiKey()`
  throws a `TechnicalException` if neither is set. **The previously-committed
  key has been added to `.gitleaks.toml`'s stopwords so historical commits
  don't keep tripping the scan — rotate it in Google Cloud Console.**
- **Phase 2.2 — `CmdExecutor` hardening**: every external command now goes
  through `ProcessBuilder(List<String>)` instead of
  `Runtime.getRuntime().exec(String)`, removing shell-injection risk on the
  `cmd` argument. A new shell-like `CommandLineTokenizer` (with unit tests)
  converts legacy `String` command lines into argv; when a `cmdProcessor`
  template is provided, its tokens are preserved verbatim and only
  occurrences of `#CMD#` are substituted with the raw command string.
- `CmdExecutor.stop()` and the hung-process killer now call
  `Process.destroy()` then escalate to `Process.destroyForcibly()` after a
  5-second grace period, preventing zombies when children ignore the first
  signal.
- Background threads are named (`CmdExecutor-Out-*` / `CmdExecutor-Killer-*`)
  and flagged daemon; child I/O is read as **UTF-8**; interrupted waits
  restore the interrupt flag.

### Changed (breaking for existing user configs)

- **Phase 2.1 renames**: fixed longstanding misspellings in identifiers and
  sample configs.
  - Java: `Retreive*` → `Retrieve*`, `retreive` → `retrieve`,
    `RETREIVE` → `RETRIEVE`, `RTMDUMP` → `RTMPDUMP`. Affected public names
    include `RetreiveEvent` (→ `RetrieveEvent`),
    `SearchStateEnum.ALL_RETREIVE_DONE` (→ `ALL_RETRIEVE_DONE`),
    `TaskTypeEnum.retreive` (→ `retrieve`),
    `FrameworkConf.RTMDUMP` (→ `RTMPDUMP`).
  - Sample XML config files updated:
    `application/core/configuration.xml` (`<retreive>` → `<retrieve>`) and
    `application/consoleView/config.xml` (`<taskName>retreive</taskName>` →
    `<taskName>retrieve</taskName>`).
  - **Note**: existing user `configuration.xml` files with `<retreive>` will
    silently ignore that pool-size override once deployed against this build.
    The full migration path is tracked under plan phase 5.1
    (`UserConfigMigrator` v4 → v5).

### Added

- **Quality tooling (plan phase 1.11-1.18)**: plugin configuration in parent
  `pom.xml` for **Spotless** (palantir-java-format), **Checkstyle** 10
  (minimal style; generated JAXB suppressed), **PMD**, **SpotBugs**, and
  **OWASP Dependency-Check**; JaCoCo runs by default and produces reports.
- Quality checks are grouped in a `quality` Maven profile
  (`./mvnw -Pquality verify`). They are reported by the new **`quality.yml`**
  GitHub Actions workflow (non-blocking via `continue-on-error` until we
  clean up violations).
- OWASP dep-check runs weekly via **`dependency-check.yml`** and uploads
  SARIF to GitHub code scanning.
- **gitleaks** scans on every push/PR (and weekly) via **`gitleaks.yml`**.
- **`.pre-commit-config.yaml`** with whitespace / line-ending / YAML / XML
  / merge-conflict / large-file hooks and gitleaks.
- `build.yml` now uploads **JaCoCo** coverage artifacts alongside Surefire.
- **CI**: GitHub Actions workflows — `build.yml` with a **Java 21 / Ubuntu +
  Windows + macOS** matrix (package verify) plus an Ubuntu-only **unit tests**
  job for `fwk/framework` and `application/core`; **`codeql.yml`** for weekly
  Java security scans.
- Root `pom.xml` now declares **`<modules>`** (`fwk`, `application`, `plugins`)
  and `fwk/pom.xml` aggregates `api` + `framework`, so `./mvnw clean verify`
  builds the whole reactor.
- `plugins/pom.xml` includes `plugin-tester` in the reactor (required by other
  plugin modules as a test dependency).

### Changed

- **Build**: Java **21** (`maven.compiler.release`), Maven Compiler **3.13**,
  Surefire **3.5.2**, JAR plugin **3.4.2**, Shade **3.6** where used.
- **Logging**: migrated from **log4j 1.x** to **SLF4J** + **Logback**; runtime
  configuration uses `logback.xml` and `LogUtils` reloads via Logback Joran.
- **XML binding**: **Jakarta XML Bind 4** + `jaxb2-maven-plugin` for XSDs;
  application code and tests use `xsd/*.xsd` on the classpath for validation.
- **JavaFX**: `trayView` now depends on **OpenJFX 21** (Maven coordinates) instead
  of bundled `jfxrt` / `jdk.home` system paths.
- **Dependencies**: centralized bumps in parent `dependencyManagement` (Jackson
  2.17, Guava 33, jsoup 1.17, JUnit 4.13, commons-cli 1.9, etc.).
- **POM hygiene**: child modules reference parent **`4.1.0-SNAPSHOT`**; fixed
  `framework` module version typo (`SNASPHOT` → `SNAPSHOT`); every
  `fwk/*` and `plugins/*` module now uses an explicit
  `<relativePath>../../pom.xml</relativePath>` and inherits directly from
  `com.dabi.habitv:parent` (plus `adobeHDS` realigned from `plugins`);
  all plugin versions unified to `4.1.0-SNAPSHOT` so parent-managed
  `${project.version}` resolves `api`/`framework`/`plugin-tester` from the
  reactor on any environment (including CI without access to
  `maven.pkg.github.com`).
- **SLF4J ergonomics**: fixed `LOG.xxx(obj)` call sites that no longer
  compile with SLF4J (must use `"{}"` pattern).

### Added

- Apache-2.0 `LICENSE`, `NOTICE`, `CHANGELOG.md`, `CONTRIBUTING.md`,
  `CODE_OF_CONDUCT.md`, and `SUPPORT.md`.
- Modernized root `README.md` with accurate build prerequisites and links to
  community documentation.
