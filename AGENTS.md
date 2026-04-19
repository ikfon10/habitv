# habiTv - Agent Guide

habiTv is a Java multi-module Maven project that automatically downloads TV replays (Canal+, France TV, Arte, beIN, TF1, RSS feeds, YouTube, etc.) by delegating to external binaries.

## Architecture

- `fwk/api` - plugin interfaces and DTOs
- `fwk/framework` - shared utilities (CmdExecutor, RetrieverUtils, updater)
- `application/core` - orchestration (CoreManager, PluginManager, Search/Download/Export tasks)
- `application/consoleView` - CLI entry point (daemon mode included)
- `application/trayView` - JavaFX GUI in the system tray
- `plugins/<name>` - providers (canalPlus, francetv, arte, ...), downloaders (curl, aria2, ffmpeg), exporters (email, file, cmd)

Plugin discovery is done via a custom JAR loader. Runtime communication uses a Publisher/Subscriber pattern.

## Build

- **Java 21 LTS** (Zulu tested, any 21+ JDK works), **Maven 3.9+**
- **Maven Wrapper**: `./mvnw` (Linux/macOS) or `mvnw.cmd` (Windows) pins Maven **3.9.9** for reproducible builds
- Optional [`justfile`](justfile) recipes (`just verify`, …) wrap the wrapper
- `mvn -U clean verify` - full build + unit tests
- Integration tests are tagged `@Tag("integration")` and run only in the `integration` profile (they require network access)
- **Native installers (jpackage)**: a dedicated `application/habiTv-package` module is not in the tree yet; use the existing `habiTv-windows` / `habiTv-linux` modules or build fat JARs as documented in each module’s `pom.xml`.

## Conventions

- Code comments in English
- UI strings in French (current user base)
- Conventional Commits for PR titles: `type(scope): subject`
- Target `develop` for all PRs (never `master` directly)
- One PR per logical change, squash-merge at the end
- Never commit secrets, personal `configuration.xml`, or `grabconfig.xml`
- **Any subprocess call MUST use `ProcessBuilder(List<String>)`** - never `Runtime.exec(String)`
- **Any new Maven dependency goes in the parent `<dependencyManagement>`** - children reference the version-less coordinates
- SLF4J for logging (`LoggerFactory.getLogger(X.class)`) - never log4j 1.x, never `System.out`
- Use `ExecutorService` / `ScheduledExecutorService` for pools; for one-off
  background work use **`com.dabi.habitv.framework.concurrent.HabitvExecutors`**
  (`newThread` / `namedDaemonFactory`) so thread names are visible in `jstack`.
  Avoid raw `new Thread()` outside that helper (shutdown hooks may use
  `Thread.ofPlatform().name(...)`).

## External binaries (runtime dependencies)

habiTv does not download files in pure Java - it orchestrates external tools.

- `yt-dlp` (required) - covers YouTube, Dailymotion, Vimeo, TF1, 6play, Clubic, and most sites
- `ffmpeg` (required) - export, merge and format conversion
- `curl` (optional) - simple HTTP downloads
- `aria2` (optional) - multi-connection downloads and torrent RSS

**Installation**:
- Linux: `apt install yt-dlp ffmpeg curl aria2`
- macOS: `brew install yt-dlp ffmpeg curl aria2`
- Windows: bundled by the jpackage installer, or `winget install yt-dlp ffmpeg`

Obsolete tools (do not reintroduce): `youtube-dl`, `rtmpdump`, `AdobeHDS.php`.

## Security rules

- No HTTP repositories in any `pom.xml` (Maven 3.8+ blocks them)
- No secrets in source (API keys, tokens, FTP credentials) - use `configuration.xml` or environment variables
- Release `update-manifest.json` entries should include a `sha256` for each plugin JAR so the updater can verify downloads before install
- Never pass a user-provided URL or filename as part of a shell command string

## Required secrets (runtime)

| Variable | Purpose | How to set |
| --- | --- | --- |
| `HABITV_YOUTUBE_API_KEY` (env) or `habitv.youtube.apiKey` (system property) | YouTube Data API v3 key used by the `youtube` plugin. Create one at [Google Cloud Console](https://console.cloud.google.com/apis/credentials). | `export HABITV_YOUTUBE_API_KEY=...` before launching, or pass `-Dhabitv.youtube.apiKey=...` on the JVM. |

Without the YouTube key the `youtube` plugin throws a `TechnicalException` at
first use — by design, no silent fallback.
