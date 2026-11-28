# Contributing to LobbyProtection

Thanks for your interest in contributing!

## Before you start

- Check existing issues and pull requests to avoid duplicate work.
- For major changes, open an issue first to discuss the proposed approach.
- Keep changes focused and explain why they are needed.

## Development setup

1. Install JDK 25 and Maven 3.9+.
2. Clone this repository.
3. Build with `mvn clean package`.
4. Test on a disposable Paper server with the required VynixPL dependency installed. Install WorldEdit when testing region selection features.

## Pull requests

- Use a clear, descriptive title.
- Explain the problem and the solution.
- Include test steps and relevant logs where applicable.
- Update documentation and configuration examples when behavior changes.
- Do not commit server files, credentials, API keys, or generated build output.

## Code expectations

- Follow the existing Java style and package structure.
- Avoid blocking the server's main thread.
- Validate player input and permission checks.
- Preserve existing configuration values when adding new settings.
- Do not claim a feature is tested unless it has actually been tested.

By submitting a contribution, you agree that it may be reviewed and that no contribution is guaranteed to be merged. A project license has not yet been selected, so discuss licensing before submitting substantial contributions.
