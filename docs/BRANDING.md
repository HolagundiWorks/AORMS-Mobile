# AORMS-Mobile brand guide

Updated 2026-12-01. AORMS-Mobile follows the AORMS Suite design rules: design tokens come from AORMS-UI (`HolagundiWorks/AORMS-UI`,
`design-tokens/`, including the generated Compose file `AormsTokens.kt`); ink and white carry structure and **Radiant Orange `#FF4F18` is
for activity only** (current destination, selection, progress), never decoration or small text on its own. Suite plan and brand guidelines:
`HolagundiWorks/AORMS-Hub`, `docs/04-design/BRAND_GUIDELINES.md`.

## Names

| Surface | Name |
|---|---|
| Android app | AORMS-Mobile |
| Isolated Android debug build | AORMS-Mobile API Dev |
| Web office application | AORMS-Hub |
| Windows drafting and estimating application | AORMS-Works |
| Organisation-owned backend | AORMS Server |
| Product family | AORMS Suite |

Kotlin namespace: `com.holagundi.aorms.mobile`. The release Android application ID remains `com.holagundi.archiman` for upgrades; API Dev builds add `.apidev`.

## Platform implementation today

| Area | Implemented source and treatment |
|---|---|
| Theme | `ui/theme/AormsTheme.kt`: light primary `#B83E16`, dark primary `#E0703A` (to move to the AORMS-UI tokens) |
| Type | Bundled IBM Plex Sans through `CarbonTypography.kt`; Carbon controls and spacing |
| Neutral surfaces | Light `#F4F4F4` with `#161616` text; dark `#161616` with `#F4F4F4` text; white/gray tile levels |

Reserve semantic support colours for success, warning, error and information. Honour System/Light/Dark preferences, keep readable contrast
and preserve accessible control behaviour. A full accessibility audit has not been rerun since the move to the suite rules.

## Marks

Use the white three-circle AORMS mark on the app tile. Keep its geometry and clear space (one quarter of tile width); no second logo,
gradient, shadow or mascot. The artwork source is `brand/` in AORMS-UI.

## Product language

The current Mobile destination is **Practice > Live company sync**. Use **Company connection**, **View company tasks** and **Edit company
project**; **New company project** for creation and **Delete company project** for removal. The confirmation names the project and requires
typing DELETE; describe the removal from live views and the retention of records and audit history accurately. Project and task writes
require an active connection and permissions; read-only accounts see task records without write controls. Do not promise offline company
access, backup and restore, saved drafts or automatic offline replay; the older local practice modules are separate.

Development builds and demo companies stay clearly labelled. Source paths above are relative to
`app/src/main/java/com/holagundi/aorms/mobile`.
