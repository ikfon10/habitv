# habiTv

[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](https://opensource.org/licenses/Apache-2.0)
[![Java](https://img.shields.io/badge/Java-21-orange)](https://adoptium.net/)
[![Maven](https://img.shields.io/badge/build-Maven-C71A36?logo=apachemaven)](https://maven.apache.org/)

habiTv automatically discovers and downloads TV replay episodes. You choose
shows or feeds; habiTv polls providers, downloads new episodes, and can run
custom commands after each download (encode, move, upload, and so on).

The app can run as a **system-tray GUI** (JavaFX) or as a **CLI** daemon with
file-based logs.

## Features

- Plugin architecture: providers, downloaders, and exporters are loaded as JARs
- Tray notifications when a new episode finishes
- RSS support for feeds that link to supported video hosts

## Requirements

- **JDK 21** and **Maven 3.9+** to build from source
- Runtime tools (see [`AGENTS.md`](AGENTS.md)): **`yt-dlp`** and **`ffmpeg`** are
  required for most workflows; **`curl`** and **`aria2`** are optional helpers

## Quick start (source)

```bash
mvn -U clean verify
```

Run the packaged application from the Maven modules under `application/` as
documented in [`AGENTS.md`](AGENTS.md).

## Providers and plugins

The repository ships many provider and helper plugins. Site coverage changes
when broadcasters update their platforms, so treat this list as **what is
shipped in-tree**, not a guarantee of availability.

| Area | Modules (examples) |
| --- | --- |
| French broadcast / sports | `arte`, `beinsport`, `canalPlus`, `pluzz`, `6play`, `wat`, `lequipe`, `clubic`, `footyroom`, `mlssoccer`, `globalnews`, `sfr` |
| Generic | `RSS`, `youtube` |
| Download / export | `aria2`, `curl`, `ffmpeg`, `file`, `email`, `cmd` |
| Legacy / removal candidates | `adobeHDS`, `rtmpDump` |

For subprocess and dependency rules, read [`AGENTS.md`](AGENTS.md).

## Contributing

See [`CONTRIBUTING.md`](CONTRIBUTING.md) and [`CODE_OF_CONDUCT.md`](CODE_OF_CONDUCT.md).
Pull requests should target the **`develop`** branch.

## Support and security

- [`SUPPORT.md`](SUPPORT.md)
- [Security policy](.github/SECURITY.md)

## License

Licensed under the Apache License, Version 2.0. See [`LICENSE`](LICENSE) and
[`NOTICE`](NOTICE).

---

habiTv est un logiciel de téléchargement automatique de replays TV ; l'interface
utilisateur reste principalement en français pour la base d'utilisateurs
actuelle, tandis que la documentation développeur est en anglais.
