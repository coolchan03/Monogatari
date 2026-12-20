# Modernization batch 2026-12-20

Branch: `freebuff/70112943439edeacf3f1ff05` (local commits only, nothing pushed or merged into a protected branch).
Environment: Node 24 + npm, JDK 17 and Android SDK platform 37.0 / build-tools 35.0.0 installed under `/tmp/tools`
(outside the repo); no emulator, no device, no browser session.

Status words: **implemented** (code in the working tree), **compiled** (`:app:compileDebugKotlin` ran),
**unit-tested** (tests ran and passed), **live-tested** (request to the real site/service), **not tested**.

## Phase 1 - reconcile development and release code

- Inspected `devel` (`d155582d6`), `v1.11.0` (`dcc529d53`), `v1.11.1-rc1` (`6df91a1ef`) and `v1.11.2-rc1` (`433f6937b`).
  The release line was 16 commits ahead of `devel` with no commits on the other side (merge base = `d155582d6`).
- Fast-forwarded the branch to `v1.11.2-rc1`: no conflicts, so nothing was overwritten. The PWA/Windows app under `web/`
  is kept; the automatic `web/` changes brought in are the relay/Electron hardening and extension publisher pinning
  from `v1.11.2-rc1`.
- Existing documentation (`SOURCE_FIX_TRACKER.md`, `UPSTREAM_REVISION_LEDGER.md`, `PORTED_COMPONENTS.md`,
  `MODERNIZATION_STATUS_20261121.md`) reviewed and updated.

## Phase 2 - parser library and contract v2

- `gradle/libs.versions.toml`: `parsers` `8e4b04f3df` -> `c3b54f97f4`. This is the exact upstream commit
  `c3b54f97f41a3e32c1a2d095a7f6d49dddf814bd` (kotatsu-parsers-redo `master`, 2026-12-20), not a moving branch.
  JitPack serves the artifact; the jar was downloaded and inspected with `javap` (no blind bump).
- Contract changes between the pins: `ParsersApi.VERSION` 2, `ContentType.BOOK`. `ParsersBundleImpl` already had the
  bundle methods; no other contract type changed.
- Monogatari changes:
  - `core/media/MediaType.kt`: `ContentType.BOOK` and `NOVEL` map to `MediaType.BOOK`.
  - `core/model/MangaSource.kt` + `strings.xml`: title for `ContentType.BOOK` ("Book").
  - `core/parser/TextPageData.kt` (new): decodes `data:text/html;charset=utf-8;base64,...` (and percent-encoded data URLs).
  - `core/parser/ParserMangaRepository.kt`: now implements `ContinuousMediaProvider` (the existing book reader's
    interface). `getChapterHtml` requires exactly one page (the contract) and decodes its data URL; `getStreams` is empty.
    Online parser novel/book sources therefore use the existing `MediaReaderActivity` book reader; no new reader was added.
  - The app still enumerates sources through `MangaParserSource.entries` (the compiled bundle) with the existing
    `DirectParsersAccess` opt-in, because no downloaded parser bundle loader exists in Monogatari. Parser instances are
    created through `MangaLoaderContext.newParserInstance` -> `ParsersBundle.newParser`. Loading signed remote bundles
    stays deferred (needs keys and a security review).
- Source ids: 1376 -> 1403; 27 added (4 `BOOK`, 5+ `NOVEL`), none removed. Retired ids unchanged (39).
  New fixtures in `app/src/test/resources/sources/`.
- Tests added: `ParserApiV2Test` (contract version, book/novel content types, all previous-pin ids resolve, live id set
  equals the pinned jar list, every bundle source is found by name), `TextPageDataTest`.
- Live source checks: **not run**. See `SOURCE_FIX_TRACKER.md`.

## Phase 3 - native sources

- The pinned jar carries the upstream fixes for Softkomik (`1101c196`), Ikiru (`7fe2e877`), Comix (`eb712108`),
  MangaForFree (`dca6fade`), MangaK (`ae867a4e`), Toonkotsu (`ca36b52d`), AquaManga (`6baf5b40`), MadaraDex, Manhuaus,
  Azoromoon, and the new NovelCool/Fenrir Realm novel parsers.
- No upstream change exists in this range for the other named sources (list in `SOURCE_FIX_TRACKER.md`). They are not
  claimed as repaired. No source is marked "working" because no live request ran.

## Phase 4 - precise reading positions

- `core/media/TextAnchor.kt` (new): `ReadingAnchor` (book id, chapter id, paragraph index, char offset, 48-char snippet,
  scroll fraction, timestamp) with versioned string serialization, and `TextAnchorResolver` (paragraph index, offset
  mapping, snippet recovery after paragraphs are inserted/edited above).
- `LocalEpubReaderActivity`: saves and restores the text anchor; falls back to the saved fraction, then to the legacy
  pixel offset, then to the chapter start. Saves before a chapter change, after scrolling (800 ms debounce), every 15 s
  while resumed, and on pause/stop. Changing text size captures the anchor, applies the reflow and scrolls back to the
  same sentence. Read-aloud does not touch the position.
- `LocalTextReaderActivity`: same anchor save/restore/autosave for TXT and HTML; old `book_scroll` keys are kept.
- Online novel chapters in `MediaReaderActivity` still use the scroll fraction. Its WebView has JavaScript disabled on
  purpose (security), so no DOM text position is read there. **Not done.**
- Preferences are `SharedPreferences`; no database schema change. Sync between Android and PWA/Windows is **not done**.
- Tests: `ReadingAnchorTest` (serialization, locate/restore, inserted paragraphs, edited text, missing/invalid anchor,
  fraction fallback). Device checks (rotation, fold, real layout) are **not done**.

## Phases 5-9 - not changed in this batch

- Backups (Mangayomi #1203 items), Continue Reading (#1199), Kotatsu-Redo 9.9.x reader items, NewPipeExtractor
  (already v0.27.1 in the baseline), JS extension runtime, and parity work were **not implemented** here.
  Existing behaviour from `v1.11.2-rc1` is kept unchanged.
- Extension repository check: `https://github.com/m2k3a/mangayomi-extensions` (and its `raw` index URL) still returns
  HTTP 404 on 2026-12-20.

## UI/UX update for web, PWA and Windows (ui-ux-pro-max-skill)

Applied guidance from `nextlevelbuilder/ui-ux-pro-max-skill` (design system query: "desktop manga novel reader library app,
Windows Electron", density 7, motion 3, variance 4 -> Minimal Swiss app shell: sidebar + top bar + content, blue primary,
4.5:1 text contrast, visible focus, 150-200 ms transitions, no emoji icons, reduced-motion support).

- `web/src/ui/icons.tsx` (new): inline SVG icons (Library, History, Explore, Offline, Settings, Search, Bookmarks, Updates,
  Source repositories, arrows). The sidebar no longer uses Unicode symbols as icons.
- `web/src/ui/App.tsx`: desktop app shell with grouped sidebar (Browse / Tools), active indicator, route title, global source
  search in the top bar (Ctrl+K), Alt+1..5 navigation shortcuts, and a bridge for native menu navigation. On phones the
  bottom bar keeps only the main 5 destinations.
- `web/src/styles.css`: design tokens (light / dark / AMOLED), top bar, sidebar states, focus rings, hover/elevation,
  custom scrollbars, wider content on large screens, sticky top bar, reduced-motion block. Existing reader styles kept.
- `web/electron/main.cjs`: native Windows menu bar (File, Edit, View, Go, Help) with shortcuts (Ctrl+1..5, Ctrl+Shift+F,
  Ctrl+, zoom, full screen, reload), window size/position/maximized state saved in `userData/window-state.json` and restored
  inside a visible display, About dialog, project link. Security settings (sandbox, context isolation, single instance,
  `app://` origin, senders checks) are unchanged.
- `web/electron/preload.cjs`: adds `onNavigate(cb)` for the menu bridge.
- Verified: `npm run build` (sandbox + `tsc --noEmit` + vite production build) exit 0, `npm test` 42 passed,
  `node --check` on both Electron files passed. The UI was **not** viewed in a screenshot or on Windows/Electron in this
  environment. The Windows installer (`npm run dist:win`) was not built.

## Validation actually run

| Check | Result |
|---|---|
| `./gradlew :app:compileDebugKotlin` with parser `c3b54f97f4` | passed (JDK 17, Android SDK platform 37.0, build-tools 35.0.0; Gradle 9.0.0, `-Xmx1800m`, in-process Kotlin) |
| `./gradlew :app:testDebugUnitTest` | 1043 tests, 0 failed, 4 skipped, BUILD SUCCESSFUL |
| `npm test` in `web/` | 3 files, 42 tests passed |
| `npx tsc --noEmit` in `web/` | passed |
| `npm run build` in `web/` (sandbox + tsc + vite production build) | exit 0, `dist/` written |
| Live sources, device, emulator, Windows packaging, release/R8 build | **not run** |
