# Changelogs

Release history for TemsProtect. GitHub Releases are not used; build artifacts are distributed internally and the source history is tracked in git.

26.4.2 - Remove release tracking

- Remove the optional GitHub update checker, its background thread and the status/command update notices
- Remove the `check-updates` and `update-checker-repository` configuration options
- Remove the CI tag trigger now that releases and version tags are no longer used

26.4.1 - Multi-module Gradle layout

- Split the project into `core` and `paper` modules, matching TemsSleep and TemsLogin
- Keep all plugin logic in `core`; move Paper metadata, loader and command registration into `paper`
- Add a core platform interface and ServiceLoader-based Paper module
- Build the shaded jar at `paper/build/libs/TemsProtect-<version>.jar`
- Keep the native Paper command registration, DuckDB loader and branding

26.4.0 - Upstream CoreProtect merge

- Merge upstream CoreProtect through December 2026, including Minecraft 26.4 support
- Add the Bukkit 26.4 adapter and Paper 26.3/26.4 adapter mapping
- Adopt the new command router, Paper dialog/lookup UI, and UI navigation
- Upgrade embedded DuckDB to 2.0.1.0 LTS
- Include upstream security and correctness fixes:
  - MySQL autoDeserialize/local-infile hardening
  - bounded HTTP responses and safer redirects
  - plugin-channel handshake throttling
  - stricter lookup, inspect, and multi-table permission checks
  - Folia region-ownership guards and scheduler fixes
  - ClickHouse upgrade, purge, index, and retention fixes
  - entity/vehicle/container logging attribution fixes
- Keep the native Paper plugin structure, TemsProtect branding, Gradle build, and internal-use policy
- Keep the privacy changes: no bStats, donation keys, statistics uploads, remote crash reports, or remote translation
- Update the CI smoke matrix to Paper 26.3 and 26.4

26.3.3 - Tab completion fix

- Normalize Paper's empty suggestion arguments so first-level suggestions appear after `/temsprotect `
- Allow tab completion for console senders as well as players
- Add regression tests for first-level and help-topic suggestions

26.3.2 - Native Paper plugin

- Replace `plugin.yml` with `paper-plugin.yml`; Paper now lists TemsProtect under **Paper Plugins** in `/plugins`
- Register `/temsprotect`, `/tems`, `/co`, `/core` and `/coreprotect` through Paper's command API
- Move DuckDB library loading to a Paper `PluginLoader` using Paper's Maven mirror
- Declare WorldEdit, FastAsyncWorldEdit and AdvancedChests as optional Paper plugin dependencies
- Remove the `plugin.yml` branch resource; use the release branch internally
- Update README and platform requirements for the Paper plugin format

26.3.1 - Packaging and CI hardening

- Exclude duplicate SLF4J and JSpecify classes from the shaded jar; Paper provides them at runtime
- Remove unused test dependencies from the build
- Add a Dependabot cooldown and manual zizmor runs; zizmor now passes
- Keep the plugin version at 26.3.1 while the internal database schema version remains 2.26.3

26.3 - TemsProtect rebrand and Paper 26.3

- Convert the build from Maven to Gradle (Kotlin DSL, version catalog, wrapper, Java 25 toolchain)
- Rebrand the plugin, command, permissions, configuration folder, messages, documentation and release artifacts to TemsProtect
- Compile against Paper API 26.3.build.262-stable and add the Paper 26.3 adapter
- Track 26.3 shelf mushrooms, red shrubs, straw beds and cushion entities
- Keep `net.coreprotect` packages, the `CoreProtectAPI` class and the `co_` table prefix for plugin and database compatibility
- Add `/temsprotect` and `/tems` commands; keep `/co`, `/core` and `/coreprotect`
- Add `temsprotect.*` permissions with automatic `coreprotect.*` legacy aliases
- Migrate an existing `plugins/CoreProtect` data folder on first start
- Remove bStats, donation-key licence checks, statistics uploads, remote error reporting and remote language translation
- Replace the CoreProtect update endpoints with an opt-in, read-only GitHub release check (disabled by default)
- Make update-alert and status threads daemon threads
- Require Java 25 in the startup version check
- Add JUnit 5 tests for version comparison and 26.x adapter version mapping
- Add GitHub Actions build, test, Paper smoke test and tag-release workflows
- Keep the Artistic License 2.0 and upstream credits
