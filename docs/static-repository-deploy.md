# Static repository publication (`habitv-repo`)

Habitv publishes Maven artifacts and external tool binaries to a local staging
directory that is committed in the `habitv-repo` Git repository and served
publicly via GitHub Pages.

| Role | Location |
|------|----------|
| Application sources | `habitv/` (this repository) |
| Local Maven staging (build only) | `${habitv.deploy.repository.url}` or `${habitv.static.repo.path}` (see below) |
| Public runtime download URL | `https://mika3578.github.io/habitv-repo/repository/` |

**Strict separation:** Maven uses a `file://` URL only at build/deploy time.
Habitv at runtime never reads that path; it downloads from the HTTPS URL in
`FrameworkConf.UPDATE_URL` after GitHub Pages publishes the `habitv-repo`
checkout.

## Why plain `mvn deploy` fails

The root POM has no default `<distributionManagement>` and does not reference
legacy `dabiboo.free.fr` hosts. Without a deployment target, Maven stops
immediately with:

```text
Deployment failed: repository element was not specified in the POM inside
distributionManagement element or in -DaltDeploymentRepository=id::url parameter
```

Deployment is opt-in: activate the `static-repo-deploy` profile and pass the
file repository URL (or rely on the profile default under `${user.home}/dev/...`).

## Maven deploy to a local `habitv-repo` checkout (`static-repo-deploy`)

Profile `static-repo-deploy` adds profile-scoped `<distributionManagement>` for
both releases and snapshots (same file tree; SNAPSHOT versions stay enabled).

Property `habitv.deploy.repository.url` must be a full `file://` URL. On
Windows, prefer forward slashes in the path segment.

Windows PowerShell:

```powershell
mvn -B -ntp -DskipTests deploy -Pstatic-repo-deploy `
  "-Dhabitv.deploy.repository.url=file:///C:/Users/Mika/dev/habitv-repo/repository"
```

Linux/macOS:

```bash
mvn -B -ntp -DskipTests deploy -Pstatic-repo-deploy \
  "-Dhabitv.deploy.repository.url=file://$HOME/dev/habitv-repo/repository"
```

After deploy, artifacts appear under
`<habitv-repo>/repository/com/dabi/habitv/`. Commit and push the `habitv-repo`
repository to publish; runtime update URLs consume the tree via HTTPS at
`https://mika3578.github.io/habitv-repo/repository/` once Pages has deployed.

Profile default (when the property is omitted):

```text
file:///${user.home}/dev/habitv-repo/repository
```

Override when your checkout lives elsewhere (no machine-specific paths in the
POM).

### SNAPSHOT artifact accumulation

Maven 3 deploys timestamped SNAPSHOT JARs by default (for example
`arte-4.1.0-20260518.163022-1.jar`). Those files accumulate under
`habitv-repo/repository/`. Prune old timestamped builds on the **habitv-repo**
side with a dedicated script or manual cleanup — not inside Habitv application
runtime. A future helper may live at `scripts/prune-maven-snapshots.ps1` in the
`habitv-repo` repository.

## One-command workflow (preferred)

The `static-repo-publish` profile adds a final reactor module,
`build/static-repo-publisher`, and activates the local file
`distributionManagement` used for the static repository deploy.

Windows PowerShell:

```powershell
mvn -B -ntp -DskipTests clean deploy -Pstatic-repo-publish `
  '-DaltDeploymentRepository=habitv-local::default::file:///${habitv.static.repo.path}' `
  "-pl=!application/habiTv"
```

Linux/macOS (PowerShell when available; otherwise metadata and `index.html` only):

```bash
mvn -B -ntp -DskipTests clean deploy -Pstatic-repo-publish \
  '-DaltDeploymentRepository=habitv-local::default::file:///${habitv.static.repo.path}' \
  '-pl=!application/habiTv'
```

What this single command does:

1. **Maven deploy** — publishes plugin and framework JARs under
   `${habitv.static.repo.path}/com/dabi/habitv/`.
2. **`static-repo-publisher`** (final module) — generates:
   - `plugins.txt`
   - `habitv-update-manifest.properties`
   - `index.html` directory listings
   - `tools/<tool>/<version>/<tool>.zip` (Windows/PowerShell only)

## Static repository contract

Runtime consumption must work from a public static host with no credentials and no
host-provided autoindex. The generated tree must include:

- `repository/plugins.txt`
- `repository/com/dabi/habitv/...` (Maven path layout)
- `index.html` files with anchor links in directories used by
  `FindArtifactUtils` fallback discovery:
  - `repository/`, `repository/com/`, `repository/com/dabi/`,
    `repository/com/dabi/habitv/`
  - each `repository/com/dabi/habitv/<artifactId>/`
  - each `repository/com/dabi/habitv/<artifactId>/<version>/`

No GitHub Packages endpoint is used, and runtime update checks must never require a
token.

`application/habiTv` remains excluded (`-pl=!application/habiTv`) because of the
existing JDK/`utils4j` compile blocker, which is unrelated to static repository
deployment.

Inspect the resolved staging path:

```powershell
mvn help:evaluate "-Dexpression=habitv.static.repo.path" -q "-DforceStdout"
```

Override the staging path:

```powershell
mvn -B -ntp -DskipTests clean deploy -Pstatic-repo-publish `
  "-Dhabitv.static.repo.path=$env:USERPROFILE/dev/habitv-repo/repository" `
  '-DaltDeploymentRepository=habitv-local::default::file:///${habitv.static.repo.path}' `
  "-pl=!application/habiTv"
```

Nothing is written under the `habitv` source tree; output goes only to
`${habitv.static.repo.path}` (default `${user.home}/dev/habitv-repo/repository`).
The `repository/` directory is listed in `.gitignore` as a safety net.

## Default local staging path

Root `pom.xml` defines:

```xml
<habitv.static.repo.path>${user.home}/dev/habitv-repo/repository</habitv.static.repo.path>
```

| OS | Example |
|----|---------|
| Windows | `C:/Users/<user>/dev/habitv-repo/repository` |
| Linux | `/home/<user>/dev/habitv-repo/repository` |
| macOS | `/Users/<user>/dev/habitv-repo/repository` |

## Workspace layout

```text
${user.home}/dev/
  habitv/                      # application (clone)
  habitv-repo/                 # static artifacts (clone)
    repository/
      com/dabi/habitv/...      # Maven layout (from deploy)
      tools/...                # external tools (from publisher)
      plugins.txt
      habitv-update-manifest.properties
      index.html
```

## Manual fallback scripts

If you deploy without the profile, run the publisher script after `mvn deploy`:

```powershell
.\scripts\static-repo\publish-repository-extras.ps1 -RepositoryPath (mvn help:evaluate "-Dexpression=habitv.static.repo.path" -q "-DforceStdout")
```

```bash
./scripts/static-repo/publish-repository-extras.sh
```

Tool sources: `scripts/static-repo/tool-sources.properties` (includes `yt-dlp`;
publish `tools/yt-dlp/latest/yt-dlp.zip` to `habitv-repo` in a follow-up PR).

Skipped by default: `rtmpdump` (no reliable upstream Windows binary), `adobeHDS`
(runtime expects `AdobeHDS.exe`; plugin ships `AdobeHDS.php` only).

## Publish to GitHub Pages

After the Maven command completes, commit the sibling `habitv-repo` checkout:

```powershell
cd $env:USERPROFILE\dev\habitv-repo
git status --short
git add repository
git commit -m "repo: publish habitv artifacts and tools"
git push
```

GitHub Pages serves `repository/` at
`https://mika3578.github.io/habitv-repo/repository/`.

## Runtime update discovery

When `-Dhabitv.update.enabled=true` (optional `-Dhabitv.update.url=...`):

1. **Plugins** — `plugins.txt` or `habitv-update-manifest.properties` plugin entries.
2. **Artifact versions** — manifest, optional `index.html`, then Maven path layout.
3. **External tools** — manifest `tool` entries, then `tools/<name>/<version>/<file>`.

Updates are **disabled by default**. If GitHub Pages is unreachable, Habitv keeps
local plugins and tools.

### Development snapshot updates

Maven deploy publishes timestamped SNAPSHOT JARs (for example
`arte-4.1.0-20260518.163022-1.jar`). Normal users must keep
`updateConfig/autoriseSnapshot` set to `false` in `configuration.xml`.

For local development against the published static repository, run Habitv with an
explicit JVM override (configuration value is read first, then overridden only
when the property is set):

```bash
java -Dhabitv.update.enabled=true \
  -Dhabitv.update.autoriseSnapshot=true \
  -jar habitv.jar
```

Supported values for `habitv.update.autoriseSnapshot` are `true` and `false`
only. Invalid values are ignored and leave the XML setting in effect. The
updater logs when the XML value is overridden.

## Layout validation command

After publishing metadata/index files, validate the generated repository layout:

```bash
python scripts/static-repo/validate_repository_layout.py "<path-to-repository>"
```

Windows example:

```powershell
python .\scripts\static-repo\validate_repository_layout.py `
  "$env:USERPROFILE/dev/habitv-repo/repository"
```

## Validation URLs

- https://mika3578.github.io/habitv-repo/repository/
- https://mika3578.github.io/habitv-repo/repository/plugins.txt
- https://mika3578.github.io/habitv-repo/repository/com/dabi/habitv/
- https://mika3578.github.io/habitv-repo/repository/tools/

## Clone setup

```bash
mkdir -p "$HOME/dev" && cd "$HOME/dev"
git clone https://github.com/Mika3578/habitv.git
git clone https://github.com/Mika3578/habitv-repo.git
```

```powershell
mkdir "$env:USERPROFILE\dev"; cd "$env:USERPROFILE\dev"
git clone https://github.com/Mika3578/habitv.git
git clone https://github.com/Mika3578/habitv-repo.git
```
