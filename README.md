# LobbyProtection

**Your Lobby. Your Rules. Your Protection.**

Developed by **VynixStudioIndevs**.

LobbyProtection is a Paper plugin for managing protected lobby worlds and WorldEdit-selected lobby regions.

## Requirements

- Java 25 or newer
- Paper 26.1.2 (the project currently targets this API)
- **VynixPL (required runtime dependency)**
- WorldEdit 7.3.9 or compatible (optional; required only for selection-based region commands)

> VynixPL must be installed and enabled before LobbyProtection. The plugin declares it as a hard dependency in `plugin.yml`.

## Installation

1. Install VynixPL in the server's `plugins/` directory.
2. Install the LobbyProtection JAR.
3. Optionally install WorldEdit if you want to create additional cuboid lobby regions.
4. Restart the server.

## Features represented in this source snapshot

- Automatically registers the first normal-environment world as the `main` world lobby when no `main` lobby exists.
- Supports world-wide and WorldEdit-selected cuboid lobby records.
- Per-lobby protection settings and persistent YAML configuration.
- Lobby spawn management and `/lobby` commands.
- Inventory GUI for lobby management.

This repository is an early source snapshot. Review and test the implementation against your target Paper build before using it on a production server. A declared hard dependency does not by itself mean the VynixPL API is integrated; this snapshot currently does not import VynixPL API classes.

## Build from source

### Prerequisites

- JDK 25
- Apache Maven 3.9+

### Build

```bash
mvn clean package
```

The compiled JAR is generated in `target/`.

## Commands

| Command | Description |
|---|---|
| `/lobby` | Teleport to the default lobby |
| `/lobby add <name>` | Create a region lobby from the current WorldEdit selection |
| `/lobby remove <name>` | Remove a lobby record |
| `/lobby list` | List registered lobbies |
| `/lobby info <name>` | Show lobby information |
| `/lobby tp <name>` | Teleport to a named lobby |
| `/lobby setdefault <name>` | Set the default lobby |
| `/lobby protection <name>` | Open protection settings for a lobby |
| `/lobby gui` | Open the management GUI |
| `/lobby fly` | Toggle lobby flight |
| `/lobby build` | Toggle build bypass |
| `/lobby players` | Toggle player visibility |
| `/lobby expand <name>` | Update a lobby region from a new WorldEdit selection |
| `/lobby region <name>` | View region information |
| `/lobby enable <name>` | Enable a lobby |
| `/lobby disable <name>` | Disable a lobby |
| `/lobby reload` | Reload configuration |
| `/setlobby [name]` | Set a lobby spawn |

## Configuration

- `config.yml` — general settings
- `messages.yml` — plugin messages
- `lobbies.yml` — generated lobby records

## GitHub

- Source archive: [`LobbyProtection-source.tar.gz`](./LobbyProtection-source.tar.gz)
- Issues and bug reports: [GitHub Issues](https://github.com/vynixstudioofficial-cell/LobbyProtection/issues)
- Feature requests: [Feature Request](https://github.com/vynixstudioofficial-cell/LobbyProtection/issues/new?template=feature_request.yml)
- Contributions: [CONTRIBUTING.md](./CONTRIBUTING.md)

## License

No license has been selected yet. Until a license is added, standard copyright applies; do not assume the source is licensed for redistribution or modification.

---

**LobbyProtection** by VynixStudioIndevs.
