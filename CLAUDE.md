# AORMS-Mobile: notes for coding agents

Start with [README.md](README.md). Ecosystem rules (names, boundaries, design) are in AORMS-Hub `docs/ecosystem/`; this file narrows them.

- **Names.** Only AORMS Suite names; package `com.holagundi.aorms.mobile`. Earlier stored values (the application ID, database and settings
  file names, Keystore aliases, file markers and formats, the server's earlier `service` value) are read only through
  `app/src/main/java/com/holagundi/aorms/mobile/compat/LegacyIds.kt` the application ID in `app/build.gradle.kts` and the test copy of the server contract (`app/src/test/resources/contracts/`); they are listed in
  AORMS-Hub `docs/LEGACY-NAMES.md`, and nothing new is written under them.
- **Company data comes from AORMS Server** (`/v1/mobile/*`, contract `apps/server/contracts/mobile-connection-v1.json` in AORMS-Hub). It is
  held in memory only; the encrypted credential is the only company secret on the phone. The older local practice modules are separate.
- **Design.** Tokens come from AORMS-UI (`design-tokens/`, Compose output `AormsTokens.kt`); ink and white are structure, Radiant Orange is
  activity only. Carbon colours and IBM Plex Sans as in [docs/BRANDING.md](docs/BRANDING.md).
- **Tests before claims.** `./gradlew :app:testDebugUnitTest` (JVM); device checks in `app/src/androidTest` need a phone or emulator. Say what
  was run and what was not.
- **Release signing** comes from the ignored `.signing/release.properties` or `AORMS_MOBILE_*` variables; never commit signing material.
