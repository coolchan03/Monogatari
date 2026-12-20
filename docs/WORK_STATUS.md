# Monogatari work checkpoint

## 2026-12-20 — Build artifacts produced in the cloud workspace (not published)
- Android debug APK: `./gradlew :app:assembleDebug` BUILD SUCCESSFUL (JDK 17, SDK platform 37.0, build-tools 35.0.0) -> `app/build/outputs/apk/debug/app-debug.apk` (package `io.github.coolchan03.monogatari.debug`, 83.5 MB). Contains parser `c3b54f97f4`, contract v2, text anchors and current `web/` (unrelated to APK). Not installed on a device.
- Windows desktop zip: `npx electron-builder --win zip -c.win.signAndEditExecutable=false` exit 0 -> `web/release/Monogatari-1.9.0-win.zip` (119 MB, contains `Monogatari.exe`, Electron 37.2.0, new desktop UI). The NSIS installer and portable exe could not be built on this Linux host: electron-builder reports `wine is required`. No code signing (signAndEditExecutable=false; unsigned, no icon/version resource edit). Not run on Windows.
- No release was published and nothing was pushed. Remaining feature phases (backups, Continue Reading, JS runtime, online-novel text anchors, further source repairs) are still open.

## 2026-12-20 — Modernization batch (local branch `freebuff/70112943439edeacf3f1ff05`, nothing pushed)
- Baseline: fast-forward merge of `v1.11.2-rc1` (`433f6937b`) onto `devel` `d155582d6`; no conflicts. PWA/Windows `web/` kept.
- Parsers: `gradle/libs.versions.toml` `8e4b04f3df` -> `c3b54f97f4` (contract v2, `ContentType.BOOK`); jar inspected with `javap`. App changes: `MediaType.kt`, `MangaSource.kt`, `strings.xml`, new `TextPageData.kt`, `ParserMangaRepository.kt` implements `ContinuousMediaProvider`. Tests: `ParserApiV2Test`, `TextPageDataTest`; fixtures `parser_ids_8e4b04f3df.txt`, `parser_ids_c3b54f97f4.txt`.
- Reader positions: new `core/media/TextAnchor.kt`; `LocalEpubReaderActivity` and `LocalTextReaderActivity` save/restore text anchors with autosave (scroll debounce, 15 s timer, chapter change, pause/stop); EPUB text-size change keeps the sentence. Tests: `ReadingAnchorTest`. Online novel WebView reader not changed (JS disabled).
- Checks run: `./gradlew :app:compileDebugKotlin :app:testDebugUnitTest --offline` with JDK 17 + SDK platform 37.0 -> BUILD SUCCESSFUL, 1043 tests, 0 failed, 4 skipped. Web: `npm test` 42 passed, `npx tsc --noEmit` passed, `npm run build` exit 0.
- Not done: live source checks, device checks, `assembleRelease`/R8, lint, Windows packaging, phases 5-9 (backups, Continue Reading, JS runtime, parity), online novel text anchors. `m2k3a/mangayomi-extensions` still HTTP 404.
- Details: docs/MODERNIZATION_20261220.md, docs/SOURCE_FIX_TRACKER.md.
- Follow-up (same day): desktop/web UI update from ui-ux-pro-max-skill: `web/src/ui/icons.tsx` (new), `App.tsx` sidebar/top bar/global search/shortcuts, `styles.css` tokens and polish, Electron native menu + window state + navigation bridge (`main.cjs`, `preload.cjs`). Web: `npm test` 42 passed, `npm run build` exit 0, `node --check` on Electron files OK. Not viewed in a screenshot or on Windows/Electron here; Windows installer not built.

## 2026-11-26 — Modernization session (local branch `ccr-42ef8621-bz8mn3`, nothing pushed)
- Start: devel d155582 (PWA + Windows merged, Android still 1.10.0). No "Tunnel to Surface" tool and no attached computer folder exist in this session; local commits only, no push.
- Done (local commits, not pushed): merged v1.11.1-rc1 (68428f8; conflict only in this file; web/ untouched, Android now 1.11.1-rc1, parsers b049587f96, NewPipeExtractor v0.27.1, OkHttp 5.5.1). Web: `npm ci`, `npm test` (36 tests incl. 21 new relay tests), `npm run build` pass. Relay hardened (Origin required when ALLOWED_ORIGIN set, per-hop redirect validation, CGNAT/IPv4-mapped IPv6 blocked, body cap); Electron path-prefix, navigation-origin and IPC sender checks (ae0b1b8).
- Later in session (no SDK): web publisher pinning + approval UI (cecd5c6; 42 web tests, tsc, build pass); parser pin -> 8e4b04f3df with manifest hosts (UNCOMPILED), see docs/SOURCE_FIX_TRACKER.md.
- BLOCKED: no Android SDK in this container; installing it was denied by the permission classifier, so no Gradle compile/test/R8/lint was run. The 1.11 reference of 1,010 tests is NOT re-verified. Parser bump to 8e4b04f3df and all native/Keiyoushi source fixes (Softkomik, MangaDotNet, Ikiru, ...) live in the external kotatsu-parsers-redo library and need a compile environment plus a parser fork; not started. Download queue, reader, animated images, sync not started.
- Release metadata: GitHub release v1.11.1-rc1 is listed as a normal release though its notes say prerelease (remote not edited).
- No operation currently active.

## 2026-11-22 (later) - v1.11.1-rc1 prerelease prep
- Done locally: ported Kotatsu-Redo sync merge fix + tests; MissingExtensionSource for MANGAYOMI_* names; opt-in live smoke tests (parsers + JS host) and their results; workflow `prerelease` input; version 1.11.1-rc1 (code 36); notes/changelog/status docs.
- Verified: `:app:testDebugUnitTest` 1021 tests, 0 failures (before the live-test classes were added; they skip unless MONOGATARI_LIVE_TESTS=1). Not verified: sync server round trip, device behaviour.
- Operation in progress: final test run, then commit/push and dispatch publish-release.yml (prerelease=true, tag v1.11.1-rc1).

## 2026-11-22 - v1.11.0 preparation (branch `ccr-bf323bfe-6yd048`, pushed through f52e913; newer work local until pushed)
- Step: owner asked to address the remaining checklist items and publish a new version. Added: stats + per-title prefs move in MigrateUseCase, ChapterGapDetector + chapters-tab note, Continue hidden for finished last-read title, Library last category restore, Suggestions "Not interested" + Undo (local only), version 1.11.0 / code 35, CHANGELOG and docs/RELEASE_1_11_0_NOTES.md.
- Verified: `:app:testDebugUnitTest` 1004 tests, 0 failures (14 new ChapterGapDetectorTest); `scripts/validate-ui-a11y.py` passes; `:app:minifyReleaseWithR8` passes. Not device-verified. Item-by-item status in docs/MODERNIZATION_STATUS_20261121.md.
- Added GenreLabels (6 tests); full suite now 1010 tests, 0 failures. Dry run of ef5f9a2 (run 44965729250): CI validation + unit tests passed, release build in progress when last checked.
- Dry run of ef5f9a2 (run 44965729250) succeeded. Pushed dcc529d. Operation in progress: real publish dispatched for tag v1.11.0 from branch ccr-bf323bfe-6yd048 at dcc529d (not merged into devel). Result: run 44967056938 succeeded; https://github.com/coolchan03/Monogatari/releases/tag/v1.11.0 published 2026-11-22 00:44 UTC (not draft, not prerelease), built from dcc529d, APK sha256 c1b9abe039b9f129b316661c37eef142a3044a00233df24e1c92f5a18149d248. devel not updated; not device-verified.

## 2026-11-21 - Post-1.10.0 modernization checklist (branch `ccr-bf323bfe-6yd048`, local only, nothing pushed)
- Active step: checklist section 1 / phase 1-2 (parser upgrade `68f3fed395` -> `b049587f96`). Owner waived the Tunnel to Surface requirement for this session; no push or merge without authorization.
- Finding: the JitPack artifact `com.github.clquwu:kotatsu-parsers-redo:b049587f96` now exists (9.9 MB jar). It still bundles the contract classes and all parsers; `MangaParserSource` is now a class (companion `entries`/`find`/`valueOf`) extending `ParserMangaSource`, `MangaLoaderContext` gains abstract `parsers: ParsersBundle`, `MangaParser.source` is `ParserMangaSource`. Static linking works without any remote bundle download.
- Done: parsers bumped to `b049587f96`; `:app:compileDebugKotlin` is green (0 errors) after adapting MangaLoaderContextImpl (`parsers = ParsersBundleImpl`), MangaLinkResolver (`resolveLink`), Migration16To17 (index instead of `ordinal`), MirrorSwitcher, MangaSourcesRepository, WelcomeViewModel (no EnumSet over parser sources), and the `DirectParsersAccess` opt-in in app/build.gradle.
- ID diff old vs new jar: 1385 -> 1376 source names; 39 removed (retired), 30 added. Retired-ID handling is still to do.
- First full test run after the bump: 981 tests, 1 failure (`SourceIndexHealthTest.mangayomiParserFiltersOnlyRecentConfirmedBroken`, a time bomb: fixed `now` of 2027-01-15 vs the real clock; test fixed, unrelated to the parser).
- Added `core/model/RetiredMangaSource.kt` (39 retired ids kept verbatim, shown as "<title> (retired)", adult flag kept, NetTruyen replacement hints only) and `RetiredSourcesTest` with a 1385-id baseline snapshot.
- Verified: `:app:testDebugUnitTest` = 990 tests, 0 failures, 0 errors, 2 skipped (includes 9 new RetiredSourcesTest). Debug Kotlin compile green. Not verified: parser behaviour against live sites, device run, migrations on a real DB, release/R8 build.
- Committed locally as f9307ea (not pushed).
- NewPipeExtractor v0.27.0 -> v0.27.1 (only POM change: jsoup 1.23.2 -> 1.24.1): `:app:testDebugUnitTest` 990 tests, 0 failures. Committed locally. Compile/unit tests only; SoundCloud/Bandcamp/YouTube behaviour not tested (needs live network + device).
- `:app:minifyReleaseWithR8` passes. Full per-item status (done / partial / unverified / deferred): docs/MODERNIZATION_STATUS_20261121.md.
- Committed locally (not pushed): f9307ea parsers, 662f215 NewPipe. No operation currently active.

## 2026-11-10 — Modernization session (local branch `ccr-c0c4a160-e5p0d2`, nothing pushed)
- Step: Part 1 baseline. v1.8.1 (57cd30b) merged into the branch (`a30cf50f0`), devel was still 7738836.
- Done (local commits, not pushed): baseline 891 tests green; parsers -> 68f3fed395; OkHttp 5.5.1; NewPipeExtractor v0.27.0; JS extension publisher pinning (13 tests). Latest full run: 904 tests, 0 failures. No operation currently active.
- Next: see docs/MODERNIZATION_HANDOFF.md.
- Note: no "Tunnel to Surface" tool exists in this session; work is local commits only, no push.

## 2026-11-04 — v1.7.0 released (public)
- https://github.com/coolchan03/Monogatari/releases/tag/v1.7.0 built from `devel` `1868824` (drafts merged; build check run 41646355333 green; release run 41649543431 started by one owner-approved connector workflow dispatch; not draft, not prerelease). APK SHA-256 `54fbaa39aa06c73a81a9515b14a27b8713da6fe6cbea6060716229972f742324`.
- Sources and integrations: Audiobookshelf and Subsonic/Navidrome (API keys & accounts, Test connection; built from docs, never tested against a real server), media.ccc.de + Bandcamp via NewPipe, podcast directory search, OPDS presets (Gutenberg, Unglue.it). Sync and safety: Nearby trusted devices (HMAC challenge), multi-file transfers, favourites conflict sheet, backup reminders + Last backup line, restore preview. Not device-verified yet.
- Open: Komga/Kavita/Emby integrations, covers/progress for the audio servers, more verified OPDS catalogs, source picker in search (see docs/FUTURE_VERSION_ROADMAP.md).

## 2026-11-03 — v1.6.0 released (public)
- https://github.com/coolchan03/Monogatari/releases/tag/v1.6.0 built from `devel` `3da5eed` (drafts merged; build check run 41555117883 green; release run 41557489593 started by one owner-approved connector workflow dispatch; not draft, not prerelease). APK SHA-256 `bb5bc5fb7bdd1121445e9ee850be4f0b08129d03bb526ba45a5ff135497f1364`.
- Reading and media: offline video downloads + Listen in background (videodl/), activity stats across media (stats/activity/), YouTube/NewPipe subscription import, download queue summary and Retry failed, Library undo and multi-select, launcher shortcuts and Share to Monogatari, storage overview, offline videos listed in the Library and Storage screen. Not device-verified yet.
- Next approved batches: sync and safety, content (see docs/FUTURE_VERSION_ROADMAP.md).

## 2026-11-02 — v1.5.0 released (public)
- https://github.com/coolchan03/Monogatari/releases/tag/v1.5.0 built from `devel` `0a57cd2` (drafts merged; build check run 41328945579 green; release run 41330493378 started by one owner-approved connector workflow dispatch; not draft, not prerelease). APK SHA-256 `ce06d970173efb050eaba4ca24a3c92455ab2b8bba4493e3623b2ce290a8a7d5`.
- Look and navigation: Explore tab renamed Sources (source catalog shortcut renamed Source catalog), pull-to-refresh on Discover / Discover books and videos / Library, Library Continue button, first-run Set up Monogatari flow (new installs only; Run setup again in Settings > Advanced), shared mascot empty states. Not device-verified yet.
- Next approved batches: reading and media, sync and safety, content (see docs/FUTURE_VERSION_ROADMAP.md).

## 2026-11-01 — v1.4.4 released (public)
- https://github.com/coolchan03/Monogatari/releases/tag/v1.4.4 built from `devel` `0266d99` (drafts merged; build check run 41308312739 green; release run 41309913167 started by one owner-approved connector workflow dispatch; not draft, not prerelease). APK SHA-256 `77fa5d77822de1fd2bd7e6a5de0193371d7508042f3471ec2d3d68f42b610f0d`.
- 12 recommended extension repositories seeded once (about 183 runnable extensions); Source repositories > Get more sources bulk install (anime / books / manga, adult and other languages optional; torrent/debrid excluded); main search type follows the Discover/Library chip (MainSearchScope.followSection). Not device-verified yet.

## 2026-10-31 — v1.4.3 released (public)
- https://github.com/coolchan03/Monogatari/releases/tag/v1.4.3 built from `devel` `801d826` (drafts merged; build check run 41152453504 green; release run 41153844733 started by one owner-approved connector workflow dispatch; not draft, not prerelease). APK SHA-256 `19a4f9262986babbe5a74d62e431128f3a8b45042c05754c0d1b3abc580131f7`.
- Nearby offline sync: ACCESS_WIFI_STATE / CHANGE_WIFI_STATE no longer capped at Android 11 (likely cause, unconfirmed), prerequisite check (Play services, Bluetooth, Wi-Fi, location, airplane mode, permissions), status-code messages, state fixes, Troubleshooting card with Check this device. Owner to retest on the Razr and the tablet and report the status line and bracketed code if it still fails.

## 2026-10-29 — v1.4.2 released (public)
- https://github.com/coolchan03/Monogatari/releases/tag/v1.4.2 built from `devel` `3973ce8` (drafts merged; build check run 40967994160 green; release run 40970548070 started by one owner-approved connector workflow dispatch; not draft, not prerelease). APK SHA-256 `84a54c6c614bcf409a8fa5564da2e8d400fcc55e40563f1b809c0a4cc1a51e20`.
- Search clean-up: shared MainSearchScope, in-place results chips, honest search-bar hint, AppRouter.openMainSearch entry point used by Discover/Library/Books catalog, Discover remembers its last chip. Not device-verified yet.

## 2026-10-23 — v1.4.1 released (public)
- https://github.com/coolchan03/Monogatari/releases/tag/v1.4.1 built from `devel` `54f2209` (drafts merged; build check run 39978458243 green; release started by one owner-approved connector workflow dispatch; not draft, not prerelease). APK SHA-256 `162e81a8fa66317518080bae57c533b07f16baec654d4fabe16a64999ccafd1f`.
- Library covers every medium (On this device section, Recommended strip), Library replaces On device on the default bar (one-time migration, pref `nav_layout_v3`), Discover opens on All. Not device-verified yet.

## 2026-10-23 — v1.4.0 released (public)
- https://github.com/coolchan03/Monogatari/releases/tag/v1.4.0 built from `devel` `7ff9186` (drafts merged; build check run 39957411594 green; release started by one owner-approved connector workflow dispatch; not draft, not prerelease; first release using the commit-recording check from the v1.4 audit R01 fix). APK SHA-256 `c5d27076350b9a90382c61bdf70e166868606b1f706d9c9e7ba772a9bdd1b673`.
- Includes Settings groups, rebuilt Library, AniList/MyAnimeList fallback, opt-in auto-download, themed screens + mascot, and the v1.4 audit fixes (docs/MONOGATARI_V1_4_AUDIT_FINDINGS_20261022.md). Not device-verified yet; open items are listed in docs/FUTURE_VERSION_ROADMAP.md.

## 2026-10-21 — v1.3.0 released (public)
- https://github.com/coolchan03/Monogatari/releases/tag/v1.3.0 built from `devel` `0f7cb5f` (drafts merged; build check run 39525327963 green; release started by one owner-approved connector workflow dispatch; not draft, not prerelease). APK SHA-256 `fb79ac670109f95fd9557831f5777cfe5175a08ef83df8f513b68c92ceae66af`.
- Includes Add files, Add to library from Discover, 8-item navigation, Mangayomi extension/library import, shelf timeout fix. Not device-verified yet.

## 2026-10-21 — Add files to the library (working tree, uncommitted)
- "Add files" (outlined button + overflow item) on All media (UnifiedLibraryFragment), Books tab button, Favourites menu item; router `core/media/LocalFileImporter.kt` (classify + shared book import, now also used by BookCatalogFragment), comics via ImportService, videos/audio kept by uri in `core/media/LocalMediaShelf.kt` (prefs `monogatari_local_media`), played in MediaFeedPlayerActivity (new extra `media_feed.local_uri`).
- Status: LocalFileImporterTest (7 tests) green with standalone kotlinc; Android code not compiled locally; not committed; not device-verified.

## 2026-10-21 — post-1.2.0 batch (drafts branch `d1d743b`, CI run 39517947734 green, unreleased)
- Nav bar: up to 8 items (floating pill compacts/scrolls; overflow listed in More); new tabs News & RSS, Podcasts, All media, Book catalog (fragments with thin activity hosts); shortcuts Search, Downloads, Statistics, Sources, Settings.
- Mangayomi import matched to the current format (.backup zip with .backup.db JSON v2): installs every installed JS extension (repos, else backup sourceCode with the repo checks, else sourceCodeUrl), adds https extension repos, imports manga/anime/novel library even without the extension, large backups (base64 APKs) no longer rejected, encrypted backups explained.
- Discover: long-press > Add to library (built-in titles directly; AniList titles via exact-title lookup on enabled sources of that type).
- Fix: timeouts inside runCatchingCancellable cancelled whole Discover shelves / left Books-Videos shelves spinning; now withTimeoutOrNull.
- Status: implemented, CI green; not device-verified; real Mangayomi backup not tested (owner's file >30 MB).

## 2026-10-20 — v1.2.0 released (public)
- https://github.com/coolchan03/Monogatari/releases/tag/v1.2.0 built from `devel` `c50d9bb` (drafts merged; build check run 39470441626 green; release started by one owner-approved connector workflow dispatch; not draft, not prerelease). APK SHA-256 `e3adc2dd527fe5397d90f337f159551b9c3786eab6a57e0f3a3707e5e5f8cac1`.
- Not device-verified yet.

## 2026-10-20 — v1.2 candidate batch (drafts branch `93c1e29`, CI run 39433462300 green, unreleased)
- Main search bar: filter icon picks All/Manga/Books/Video/Audio (remembered, prefs `monogatari_search`).
- NewPipe: no-query lists use kiosks (YouTube trending_movies_and_shows/music/gaming; PeerTube Trending; SoundCloud New & hot), fallback to the old fixed search.
- New Discover books / Discover videos pages (discover/media/): parallel cover shelves, scoped search, chips; optional nav items + More entries.
- Airing reminders: follow from "Airing this week" (long-press); worker every 3 h; prefs `monogatari_airing_reminders`.
- Nearby: history conflict review sheet (SyncConflictPlanner); new per-device ledger prefs `monogatari_nearby_sync_ledger`.
- Earlier in this batch: Discover as a tab, search type chips, Discover shelves, Books catalog autoload, feed fixes + cache, restyled secondary screens, restore settings groups, Airing this week.
- Status: implemented, unit tests + build + cold-start smoke green; NOT device-verified (feeds and NewPipe kiosks unreachable from the sandbox).

## 2026-10-20 — 1.0.2 work on devel; v1.1+ progress on drafts branch
- `devel` `c4da23b` (green, run 39346646019): GitHub Actions on Node 24 versions; 124 screen texts moved to `strings_monogatari_ui.xml`; quoted strings keep edge spaces. Not released; version still 1.0.1 until owner device feedback.
- Drafts branch `9372d4c` (green, run 39346922739): Mihon import carries reading position; Nearby receive picks settings groups and offers Send back (two-way sync); smart collections in the Library; Discover "For you" ranking from local history; Test Center checks for these.

## 2026-10-20 — post-1.1.0 batch (drafts branch, unreleased)
- Search: Manga/Books/Video/Audio chips on the results screen (phone + tablet layouts); global type filter now also hides history/favourites/local rows.
- Discover: Video/Books/Audio open on a shelf of popular titles from built-in sources (Dailymotion, Odysee, IA Video; Gutenberg, Royal Road, Open Library; LibriVox, IA Audio); Books catalog opens with the last search or Standard Ebooks new releases.
- v1.3 draft: "Airing this week" chip in Discover Video (AniList airingSchedules, 7 days, episode + local time badge).
- v1.1 follow-up: normal backup restore asks which settings groups to apply (shared SettingsGroupsDialog, also used by Nearby).
- Feeds: OkHttp fetch with browser UA, https-only redirects, lenient FeedXml parsing (Android rejected the old secure-processing flag), any public https feed, included_feeds_v2 (9 feeds), per-feed article cache, All feeds chip, mascot empty state.
- UI: core/ui/MonogatariViews.kt; backup import, Nearby, WebDAV, licences, StoryWeaver, feed player restyled with header/section cards.
- Status: implemented; CI in progress; feed hosts unreachable from the sandbox; not device-verified.

## 2026-10-20 — Discover as a normal tab (after v1.1.0, unreleased)
- Owner report: Discover opened as a separate page over the main screen (back arrow, navigation bar hidden).
- New `discover/DiscoverFragment.kt` (logic moved from the activity) is the `nav_discover` tab in `MainNavigationDelegate`; Explore's "Discover" menu switches to that tab when it is on the bar. `DiscoverActivity` is now only a host for the fragment, used from More / Test Center or when Discover is not on the bar.
- Status: implemented; CI pending; not device-verified.

## 2026-10-20 — v1.1.0 released
- https://github.com/coolchan03/Monogatari/releases/tag/v1.1.0 built from `devel` `3d3e25a` (drafts branch merged; build check run 39349438710 green; tag push blocked by proxy, release started by one owner-approved connector workflow dispatch). APK SHA-256 `f1b102fdefd3af9322ccd5febaedd7617a108264d7d1a82e20c92cc109308662`.
- Implemented and CI/unit-tested, NOT device-verified: Mihon import, Nearby two-way sync with settings groups, Discover "For you", smart collections, side-by-side translation, player auto-next, EPUB read-aloud.
- Audit note (2026-10-20): style grep found fixed 15sp text in OpenSourceLicensesActivity and ForeignBackupReviewActivity; no screen has been visually checked (no screenshots yet). Next proposed: CI screenshot pass (light/dark), tablet/Razr layout check, real .tachibk import test.

## 2026-10-19 — v1.0.1 released
- https://github.com/coolchan03/Monogatari/releases/tag/v1.0.1 built from `devel` `1d06598` (build check run 39330141224 green; release started by one owner-approved connector workflow dispatch). APK SHA-256 `831005d4ce7744689f8629011f6bb6c04019d9ef913d178d76e34f155b4714ca`.
- Contents: owner feedback fixes, full-resolution Kitsune art, consistent screens (see `docs/RELEASE_1_0_1_NOTES.md`). v1.1+ drafts stay on `claude/monogatari-v1-release-sq1t2k`, which has `devel` merged back in.
- Next: owner device test with the Test Center; 1.0.2 candidates: move hard-coded screen text to string resources, update deprecated GitHub Actions (checkout/upload-artifact/setup-gradle v4).

## 2026-10-19 — v1.0.1 release line
- Built on `devel` (v1.0.0) as local `release-1.0.1`: owner-feedback fixes (cherry-picked `d20cb3b`), new Kitsune art (`182b9b5`), and a screen-consistency pass (Books, Library, feeds, News, Discover, EPUB/PDF readers, player, Nearby, WebDAV, backup import, Source log, StoryWeaver, fiction browser). v1.1+ drafts excluded.
- Operation: push to `devel`, wait for build check, start the release workflow for `v1.0.1`, verify APK and SHA-256, then merge `devel` back into `claude/monogatari-v1-release-sq1t2k`.

## 2026-10-19 — v1.0.0 released; owner feedback batch (v1.0.1 candidate) and post-1.0 drafts
- **Released:** https://github.com/coolchan03/Monogatari/releases/tag/v1.0.0 built from `85343a2` (run 39272192778). APK SHA-256 `809bafa5a812fb02693adb6b14f6dd67c917afcbd332855c35a71c8e14355fcb`. The release was started with one owner-approved GitHub connector workflow dispatch (this session cannot push tags).
- Owner feedback fixed in code: theme now follows the phone until chosen (was forced dark); Settings gear always on the main toolbar; podcast/RSS and News screens rebuilt with chips + menu like the rest of the app, with included feeds pre-installed and News loading immediately; Discover actions are chips; larger YouTube/Dailymotion/Twitch thumbnails.
- Image audit: Kitsune stickers are 64x64 originals (scripts/kitsune/sticker_atlas.b64) enlarged 4x and reduced to 32 colours, which is why they look soft. No higher-resolution originals exist; the deleted vector Kitsune set is still in git history. New art or a decision is needed.
- Post-1.0 drafts on this branch: Mihon import, sync conflict planner, settings transfer groups, taste profile, side-by-side translation, smart collections, Komga client, auto-next episode, EPUB read-aloud. See FUTURE_VERSION_ROADMAP.md.

## 2026-10-19 — v1.0.0 release preparation (owner approved: "do everything")
- Review pass over all unmerged finishing code: fixed WebView handling so provider CAPTCHA frames (e.g. challenges.cloudflare.com) can load inside FanFiction.net/FictionPress/StoryWeaver pages, and routed their outside links through the safe-link check.
- Version 1.0.0 (versionCode 18). Tracker 83 DONE in code; device acceptance follows the release.
- Release workflow also runs on a pushed `v*` tag (git route, no connector write). Notes from `docs/RELEASE_1_0_0_NOTES.md`.
- Next operations: push branch, green build-check, merge into `devel` (merge commit, no history rewrite), green build-check on devel, push tag `v1.0.0`, verify the signed APK, release commit and SHA-256.

## 2026-10-19 — finishing batch 2
- Operation: commit and push batch 2 (#21, #23, #32, #66, #14, #63/#69) to `claude/monogatari-v1-release-sq1t2k`, then read build-check for the new head.
- Not verified on device.

## 2026-10-18 — Claude cloud session, v1.0 finishing batch 1
- Branch `claude/monogatari-v1-release-sq1t2k` from finish-83 head `a3837b2`. Push via this container's git remote (owner approved; no Tunnel to Surface tool here). GitHub connector is read-only. No local SDK (owner declined), so GitHub Actions does the compiling.
- Baseline build-check run 39176557261 on `a3837b2`: unit tests PASS, debug APK PASS, R8 release was still running at the time of writing.
- Operation: commit batch 1 (diagnostics triage, per-source search retry/CAPTCHA action, a11y labels, future roadmap), push, then read the build-check result for the new head.
- Pushed `b303510` (4 commits on top of `a3837b2`). Build check run 39177526228: unit tests, debug APK, unsigned R8 release and Android 15 cold-start emulator smoke test all SUCCESS. Baseline run 39176557261 on `a3837b2`: build job SUCCESS, cold-start cancelled by the push.
- Not verified: no device, provider or TalkBack test. The 14 PARTIAL items stay PARTIAL.

## 2026-10-15 — Release follow-through

- GitHub Actions for `5b5b988` passed both full unit/build/R8 and cold-start emulator jobs (`38667817650`).
- Independently queried all six built-in entertainment/news RSS endpoints: six HTTP 200 XML responses. Two included podcasts are 1.2–1.7 MB, exceeding the existing 1 MB feed cap. Increased bounded podcast feed budget to 4 MB; HTTPS-to-HTTP redirects are now rejected before following them.
- Fixed an additional duplicated illustration in filtered Suggestions and outdated QA wording.
- Aligned the 83-feature tracker with source reality: 56 DONE, 27 PARTIAL, 0 PENDING across 83 active Android milestones (seven sources now have code paths; provider testing pending). Third-party API providers are marked PARTIAL until credential/device testing, not falsely completed.
- Pending after code release: fresh GitHub CI and device feedback for high-resolution art, video subtitles, live server credentials, and remaining optional sources.


## 2026-10-14 — User-recalled enhancements (source patch prepared, pending GitHub Actions)

- Requests: Kotatsu/Mangayomi-inspired selectable appearance; All/Manga/Books/Video/Audio search modes; included entertainment and news RSS; replace duplicate/stale/blurry imagery; simultaneous multi-source tests that keep the screen awake.
- Files touched: AppearanceSettingsFragment + pref_appearance + strings, SearchMenuProvider/SearchViewModel + opt_search_kind, NewsFeedActivity/Policy and MediaFeedActivity/Playlist, JsSourceDiagnostics/SourceScanManager/SourceSweepCheckpoint, PublicBookCatalog, eight empty-state view models, tests and image audit documentation.
- Source probes: Kotlin coroutines limited to 4 simultaneous built-in and 2 installed JS sources; checkpoint appends synchronized. Both diagnostic screens already set FLAG_KEEP_SCREEN_ON only when resumed and actively scanning.
- Images: no exact duplicate binaries among 56 PNG/WebP images; Kitsune sticker originals are 256x256 and need better masters for large usage. Improved Open Library and Google Books remote covers and reassigned repeated empty-state forms; remaining device image inspection is NOT completed.
- On-device feedback: guided test center now asks separately about theme styles, scoped search, feeds/playlists, image quality and concurrent scans.
- Local build unrun (no JDK/SDK installed); push then verify GitHub Actions before marking tested. Never replace or reset the user's original dirty P: checkout.


## 2026-10-14 — Continue partial/pending requirements (active)

- Canonical integration target: GitHub `devel`. Claude's more recent `ccr-94e2bfd8-3w4etd` at `d3119cb` is 45 commits ahead of the stale default, including mascot, large-screen, OCR, backups and media providers. Keep ALL of those changes.
- Protected: original dirty `P:\\AI Projects\\Monogatari`; development worktree `C:\\Users\\coolc\\Monogatari-Audit-Final` from the newest Claude branch. Previous stale-baseline repair commit `f6598a7` is retained but not integrated wholesale.
- Implemented in current working batch: preferred book catalog provider and stable grouped identity; import cleanup after failed/cancelled file copy; feed HTTPS URL normalization and redirect checking; Podcasting 2.0 transcript/subtitle links, duration/chapters preservation, DASH/HLS classification; cancellation of removed feed in-flight loads; regression tests.
- Next exact operation: check diffs and tests, commit and push through Tunnel to Surface, then run GitHub Actions. No Android SDK/JDK installed locally; device-only playback and OEM startup must not be claimed as verified.
- The Android-only 83-feature roadmap tracks incomplete provider and device testing. Native Windows development is not in scope.


## 2026-10-13 — Startup crash diagnosis (current)

- **Canonical GitHub branch:** `devel` (only active remote branch; old tips preserved by archive tags). Do not create another development branch.
- **Previously merged head:** `a029f45eac9f143bc0293d0350a08753aa4574fd`; Claude's changes plus guarded ACRA lifecycle callbacks. CI build passed but did not launch app.
- **Repair head:** `e2c72be15b4a9a81d3282198650918fc85e566b6`; first diagnostic build `5169d2f` reproduced the crash, second build verified correction.
- **Observed issue:** User reports immediate on-device crash and ~4.10 KB of app data. APK packaging inspected: prior debug APK is ~47 MB with arm64-v8a native libraries. 4 KB is saved data, not APK size.
- **Crash reproduced:** Android 15 smoke run `38467173560` failed at `NetworkModule.provideBaseHttpClient(NetworkModule.kt:68)`: `IllegalStateException: Calling this from the main thread is prohibited`, during Hilt application injection. This is a confirmed cause of the pre-screen launch failure.
- **Fix shipped and verified:** `e2c72be15b4a9a81d3282198650918fc85e566b6` removes the invalid main-thread assertion without weakening TLS, guards ACRA-disabled paths, and bumps to v0.13.1. GitHub Actions [38469889807](https://github.com/coolchan03/Monogatari/actions/runs/38469889807) passed unit tests, debug APK build, R8 release build and a real emulator cold-start smoke test. The signed debug APK is [published here](https://github.com/coolchan03/Monogatari/releases/tag/v0.13.1-launch-fix-debug). Motorola device testing is still outstanding.
- **Device debugging:** No authorized device was attached to `adb` when checked; do not claim the phone crash has been reproduced without a log. Do not uninstall or clear data.
- **Next step:** install and test the published v0.13.1 debug APK on the Motorola device. If a device-specific crash remains, use `scripts/capture-startup-crash.ps1` to collect a targeted stack trace; never clear saved data without a backup.

## Historical checkpoint — 2026-10-12

- Date: 2026-10-12, America/Chicago
- Current branch: batch-08-10-extension-security.
- Last completed milestone: Steps 4-5 passed GitHub Actions run 38292011053 and fast-forwarded to default devel at e497d88de. Verified by git ls-remote.
- Current operation: Step 8 partial, replacing hardcoded JS source index list with BuildConfig.DEFAULT_REPOS, configured from monogatari.repos or MONOGATARI_REPOS. Existing 15 URLs set through tunnel as GitHub Actions secret (confirmed by gh secret list).
- Files edited: app/build.gradle, SourceRepoStore.kt, .github/workflows/build-check.yml, .github/workflows/publish-release.yml.
- Remaining Step 8 tasks: Implement and test monogatari://setup?repos= handler, verify workflows and Gradle compile; do not claim completion until these pass.
- Steps 9-10 not started, despite batch branch name.
- Next exact action: git diff/code QA, commit and push Step 8 partial; inspect CI. If failure, diagnose and fix before default-branch merge. Then implement deep link and scope JS extension cookie access.
- Important: Only edit/push GitHub through Tunnel to Surface. On every new turn, call Tunnel to Surface FIRST.
- Safety: Existing untracked .release-temp/ and source-audit/ left untouched. Installed old app backup/restore still requires manual test. Signed releases require keystore; do not publish unsigned APK as signed.
- Timeout behavior: Cannot detect exact ChatGPT timeout moment; use this file and Git/CI timestamps for last durable checkpoint.
`n## 2026-10-14 - Bucket 1 mascot integration IN PROGRESS`n- Through Tunnel to Surface: editing current checkout ccr-94e2bfd8-3w4etd, commit e89d11adc.`n- Scope: 8 simple Kitsune sticker roles, hidden muscular male form, theme-aware accents, UI placement, retire old vector placeholders, available CI build/test.`n- Do not claim bucket 1 complete until committed, pushed and build checked; phone review remains external.

- Current local milestone: 8 compressed app-ready sticker PNGs and matching legacy/adaptive launcher icons, widgets and store art exported; theme-aware reusable renderer; Home, More, Discover, Books, empty states and hidden male form wired. CI build and push still outstanding.

## 2026-10-14 — Bucket 2 large-screen integration (active)
- Scope: true search-and-details dual-pane at >=840dp; improve tablet library, book catalog, portrait/landscape details, keyboard usability and large-screen insets.
- Start head: 1cc79aad8 on ccr-94e2bfd8-3w4etd. Preserve data, apps and source IDs. Do not install SDK locally.
- Next: inspect layouts, add tested width policy, implement and push via Tunnel to Surface; confirm CI.

## 2026-10-15 - Remaining 14 Android items, isolated finishing worktree
- Source: published devel `eaae55c1fcfe9972809e95974396759fd8968f0f`, 69 DONE, 14 PARTIAL. PR list empty at initial check; latest build-check still running.
- Working branch: `finish-83-20261015`; new isolated worktree `C:/Users/coolc/Monogatari-Finish83-20261015` clean at creation. Original dirty P: worktree and older audit worktrees untouched.
- Active operation: implement and test outstanding OCR bubble geometry and translated text fitting (#21/#23), then additional feasible roadmap gaps; verify GitHub-hosted CI before any completion claims.
- No SDK/JDK/emulator installation on owner devices. All pushes, PRs, merges, dispatches and release changes through Tunnel to Surface. Do not release v1.0.0 until all items validated.

## 2026-10-15 - OCR, catalog, responsive and cross-source finishing branch
- Pushed `a4605f1` (#21/#23), `612f4f3` (#14/#17/#63/#66) and `6370587` (#37) to `finish-83-20261015` through Tunnel. None has yet been merged into `devel`.
- CI `38841599631` on `6370587` failed compiling the new `MangaDuplicatePolicyTest.kt` because its final class brace was omitted. Fixed in working tree. This is not a production regression in application code; fresh CI still required.
- Verified StoryWeaver public `https://storyweaver.org.in/api/v1/books-search?query=cat&per_page=2&page=1` returns HTTP 200 with 1931 real matching public story records (title/author/illustrator/cover/publisher). Implemented parser, official-source reader WebView and official-site fallback, and tests. No invented PDF/EPUB link, site scraping or anti-bot bypass.
- Still open: cross-media filters (#32), global chrome/dark/accessibility (#11/#18/#69), foldable/window/device acceptance (#66), provider restrictions (#48), private Plex credentials/device codec (#58). Await hosted unit/R8/cold-start and real owner-device QA; not cleared for 1.0.0.

## 2026-10-15 - Metadata-aware filters finishing work (#32)
- Implemented explicit Search > filter menu for available result tags/demographics, normalized source language, public catalog formats, and actual local history (opened/not opened), preserving choices via SavedStateHandle.
- Unsupported reading-direction metadata is deliberately not fabricated; controls appear only when at least one result exposes relevant metadata. Public external catalogs are excluded from local-history selection and genre selection when no genre metadata is supplied.
- Added `SearchMetadataFiltersTest`; still awaiting exact-commit GitHub-hosted unit tests, R8 APK and cold start. Do not count #32 fully DONE until those checks and unsupported direction behavior are reviewed.

## 2026-11-13 - Audit implementation Batch A (search UX) - A1 COMMITTED
- Base: devel `4ce6770ee16d5fbd08da604a279beabc43986487` (v1.9.0, still the newest `devel` when work started). Branch: `ccr-206cf2cb-3oxtfw`.
- Environment: cloud container, Android SDK 37.0 / build-tools 35.0.0 installed under /opt/android-sdk. "Tunnel to Surface" is not a tool in this session, so work is local git only; no GitHub-connector writes.
- Baseline `:app:testDebugUnitTest` on v1.9.0: 964 passed, 0 failed, 10 skipped (the only failure was in a new test of mine, fixed).
- A1 (UI-01/02/03/04/05): pure SearchPaneLayoutPolicy, SearchPaneController (drag/DPAD/a11y divider), one adaptive activity_search.xml (removed the forced-horizontal w600dp/w840dp copies), richer SearchTabletPreview driven by SearchPreviewState with lazy details via LatestSelectionLoader (stale requests cancelled), SearchContentFormat facet (Manga/Webtoon/Comics/Manhwa/Manhua + Include unclassified), in-place search-kind switching.
- A1 result: `:app:testDebugUnitTest` 975 passed / 0 failed / 10 skipped; scripts/validate-ui-a11y.py PASS. Not run: emulator/device UI, lint, release build.
- 2026-11-13 A2/B committed (707b918, 6037558). Active operation: `:app:lintDebug` (bounded, background) then `:app:assembleDebug`; results recorded below when finished.
- 2026-11-13 Batch A/B/C docs written: `docs/AUDIT_BATCH_REPORT_20261113.md` (completed/partial/blocked table, device checklist), `docs/UPSTREAM_REVIEW_20261113.md`. Lint (`:app:lintDebug`) is running in the background; `lintAnalyzeDebug` alone has exceeded 30 minutes. Not claimed as passed.
- 2026-11-13 FINAL for this session: lint INCOMPLETE (55 min timeout, exit 124). Final `:app:testDebugUnitTest :app:assembleDebug`: 981 pass / 0 fail / 2 skip, BUILD SUCCESSFUL. No release built or published. Remaining: owner device checklist, SRC-01 owner decision, UI-04/UI-06 follow-ups.
- 2026-11-13 Release prep 1.10.0 (versionCode 34) committed on the session branch; `:app:assembleRelease` BUILD SUCCESSFUL. Signed publish is done by `.github/workflows/publish-release.yml` (pushed `v*` tag or dispatch, needs repository signing secrets). NOT triggered: awaiting owner confirmation of the publish path.
