# Security Policy

## Supported versions

Only the latest release of habiTv receives security fixes. Older versions are provided as-is.

| Version        | Supported          |
| -------------- | ------------------ |
| 4.1.x (latest) | Yes                |
| < 4.1          | No                 |

## Reporting a vulnerability

Please **do not** open a public GitHub issue for security vulnerabilities.

Instead, use GitHub's private vulnerability reporting:

1. Go to the [Security tab](https://github.com/Mika3578/habitv/security) of the repository.
2. Click "Report a vulnerability".
3. Provide a clear description, reproduction steps, and expected vs actual behavior.

You will receive an acknowledgement within 7 days. Fixes are typically released within 30 days depending on severity.

## Scope

In scope:

- The habiTv application (`application/*`, `fwk/*`).
- The bundled plugins (`plugins/*`).
- The update mechanism (`UpdateManager`, plugin JAR fetching).
- Any code executing external binaries (`CmdExecutor` and descendants).

Out of scope:

- Vulnerabilities in third-party binaries (`yt-dlp`, `ffmpeg`, `curl`, `aria2`) - report those upstream.
- Issues requiring physical access to the user's machine.
- Denial-of-service via malformed `configuration.xml` (it is a trusted local file).

## Known trust model

habiTv trusts the content of:

- The local `configuration.xml` and `grabconfig.xml` files.
- The replay provider sites it scrapes (same-origin trust).
- The external binaries available on `PATH` at runtime.

habiTv does NOT trust:

- URLs and filenames returned by third-party sites or RSS feeds - they are passed as separate process arguments, never concatenated into a shell string.
- Plugin JARs downloaded by the built-in updater - when `update-manifest.json` lists a `sha256` for an artifact, the file is checked before it replaces the existing JAR. Locally built or manually copied plugin JARs are not hashed by habiTv.
