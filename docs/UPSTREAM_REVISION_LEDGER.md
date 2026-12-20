# Upstream code and dependency revision ledger

Checked: October 13, 2026 (GitHub repository metadata and head commits). These are **upstream HEADs**, not proof Monogatari has copied or integrated those revisions. Keep attribution and redistribution notices in `OpenSourceLicensesActivity` and license files.

| Upstream | Current HEAD (at check time) | License | Monogatari integration | Update action |
|---|---|---|---|---|
| [Kotatsu-Redo](https://github.com/Kotatsu-Redo/Kotatsu-Redo) | [`6e0cfdc55d`](https://github.com/Kotatsu-Redo/Kotatsu-Redo/commit/6e0cfdc55dac5f27873f2e3634e1191eeb07132d) | GPL-3.0 | Android base and shared UI; exact fork baseline not reconstructed | Compare upstream feature-level patches and retain Monogatari-specific UI and Hilt startup fixes |
| [kotatsu-parsers-redo](https://github.com/Kotatsu-Redo/kotatsu-parsers-redo) | [`b3c0000245`](https://github.com/Kotatsu-Redo/kotatsu-parsers-redo/commit/b3c000024563920d3eecde5816f2e9d3734fa467) | GPL-3.0 | **Pinned to `b3c0000245`** in `gradle/libs.versions.toml` (JitPack dependency `clquwu:kotatsu-parsers-redo`) | Confirm JitPack fork commit parity and review source-specific fixes; do not update blindly |
| [Mangayomi](https://github.com/kodjodevf/mangayomi) | [`a4b9ca4380`](https://github.com/kodjodevf/mangayomi/commit/a4b9ca43805fd230653b97fb45bd9fcead803761) | Apache-2.0 | JS-style source compatibility and multi-media concepts; no generic Dart runtime | Compare source APIs and extension format compatibility, preserve Apache notices |
| [NewPipeExtractor](https://github.com/TeamNewPipe/NewPipeExtractor) | [`8443c91bf4`](https://github.com/TeamNewPipe/NewPipeExtractor/commit/8443c91bf4276c326f7b33e30a36d88e0ab94cfe) | GPL-3.0 | Gradle dependency pinned to `v0.26.5` | Review relevant extractor fixes and regression-test hosts; current HEAD is a Checkstyle bump, not necessarily a player fix |

## Review and merge gate

1. Identify precisely which upstream commit(s), file(s), extension schemas and source parsers changed.
2. Check licenses, contributor attribution and app-specific patches. In particular, don't restore the removed sponsor solicitation, disable the new cold-start test, or reintroduce main-thread Hilt assertions.
3. Apply small, inspectable patches only after testing. Preserve Hilt/QuickJS, media filters, translations, security and custom navigation.
4. Run `testDebugUnitTest`, `assembleDebug`, unsigned R8 release build and the Android 15 cold-start smoke test; verify individual source behavior separately.
5. Update this ledger with *the actually integrated revision*, test evidence, changes and owner. Updating this markdown file alone is never evidence an upstream feature has been ported.

An automated daily watch is configured to report meaningful changes only. **There is no automatic upstream merge or push.**

## Audit gate for upstream updates (#84)

Before any upstream change is merged, fill in this table in the pull request description. A change is **not** merged if any
"Local-only" file would be overwritten or any answer is "unknown".

| Question | Answer |
|---|---|
| Upstream project and exact commit range | |
| Files touched upstream (list) | |
| Overlap with Local-only files below | none / list |
| Licence of every touched file unchanged? | yes / no |
| Hilt startup, sponsor removal and cold-start smoke test still intact? | yes / no |
| Unit tests, debug APK, R8 release and emulator smoke green on the PR? | link |

**Local-only files and packages (never overwritten by a copy from upstream; merge by hand):**
`core/media/`, `core/qa/`, `core/ui/MonogatariChrome.kt`, `core/ui/AccentColors.kt`, `discover/`, `builtin/`, `jsext/`, `sourcerepo/`,
`sourcescore/`, `sourcehealth/`, `reader/translate/`, `main/ui/MoreDestinations.kt`, `main/ui/NavLayoutPolicy.kt`,
`explore/data/DefaultSourcePresets.kt`, `docs/`, `scripts/ci-smoke-startup.sh`, `.github/workflows/build-check.yml`, and the
`ThemeOverlay`/`strings.xml` additions marked Monogatari.

Ported components and their licences are listed in `PORTED_COMPONENTS.md`.

## Modernization pass 2026-12-20

| Upstream | Checked | Integrated | Notes |
|---|---|---|---|
| Monogatari `devel` vs `v1.11.2-rc1` | 2026-12-20 | fast-forward merge of `v1.11.2-rc1` (`433f6937b`) | `devel` was `d155582d6` (v1.10.0 line); `v1.11.0`, `v1.11.1-rc1`, `v1.11.2-rc1` were 5/8/16 commits ahead. No conflicts; `web/` PWA/Windows kept. |
| kotatsu-parsers-redo | `c3b54f97f4` (master HEAD 2026-12-20) | pinned `c3b54f97f4` in `gradle/libs.versions.toml` | Was `8e4b04f3df` (contract v1). New contract is v2 (`ParsersApi.VERSION=2`, `ContentType.BOOK`). 103 upstream commits since `8e4b04f3df`; no source removed, 27 added. JitPack jar inspected with `javap`. |
| NewPipeExtractor | v0.27.1 (already in rc1) | kept | No further change. |
| Mangayomi backup/reader PRs (#1199, #1203) | not reviewed in code this session | no | Reader resume for EPUB/TXT implemented locally as text anchors; backup items not changed. |

## Modernization pass 2026-11-10

| Upstream | Checked | Integrated | Notes |
|---|---|---|---|
| Monogatari v1.8.1 | `57cd30b0a` | merged (`a30cf50f0`) | `devel` was still `773883694` |
| kotatsu-parsers-redo | master `68f3fed395` | pinned `68f3fed395` | JitPack artifact exists; no API breaks |
| OkHttp | 5.5.1 (Maven Central latest) | yes | |
| NewPipeExtractor | v0.27.0 (JitPack ok) | yes, compile + unit tests only | dev-only SoundCloud/Bandcamp fixes not evaluated |
| Mangayomi `fdc74ea5` provenance fix | concept | re-implemented natively as `JsPublisherPolicy` | no Dart/Flutter code ported |
| Kotatsu-Redo app, Keiyoushi, Mangayomi v0.9.95 other items | not yet reviewed | no | |
