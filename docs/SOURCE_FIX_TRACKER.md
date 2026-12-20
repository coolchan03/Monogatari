# Source fix tracker (updated 2026-12-20)

Status values: **in jar** = present in the pinned parser artifact (checked by inspecting the artifact, not by running it against the site);
**in app** = Monogatari-side code exists and compiled; **unit-tested** = JVM test ran; **live-tested** = a request to the real site
ran in this session; **not started** = no code written.

## Parser pin
- `gradle/libs.versions.toml`: `parsers = "c3b54f97f4"` (was `8e4b04f3df`). Exact upstream revision:
  Kotatsu-Redo/kotatsu-parsers-redo `c3b54f97f41a3e32c1a2d095a7f6d49dddf814bd` (HEAD of `master` on 2026-12-20).
  It is a fixed commit hash, not a moving branch name. JitPack serves the artifact
  `com.github.clquwu:kotatsu-parsers-redo:c3b54f97f4` (checked: pom 200, jar 10,807,910 bytes).
- Contract change between the two pins (`src/contract` diff): `ParsersApi.VERSION` 1 -> 2 and the new
  `ContentType.BOOK` (commit `5f2e793e Book update`). No other contract file changed.
- Artifact check with `javap`: `ParsersApi.VERSION == 2`; `ContentType` has `BOOK`; `ParsersBundleImpl` implements
  `apiVersion`, `version`, `revision`, `sources`, `findSource`, `newParser`, `resolveLink`.
- Source ids: 1376 -> 1403. 27 added (`ANNAS_ARCHIVE`, `WELIB`, `ZLIBRARY`, `LIBGEN` as `BOOK`; `NOVELPING`,
  `NOVELARCHIVE`, `CHIKARI_NOVELS`, `ASURASCANS_NOVELS`, `FENRIR_REALM` and others as `NOVEL`), **none removed**.
  The 39 retired ids in `RetiredSources` are unchanged and still resolve.
- Fixtures: `app/src/test/resources/sources/parser_ids_8e4b04f3df.txt` (previous pin) and
  `parser_ids_c3b54f97f4.txt` (this pin), checked by `ParserApiV2Test` and `RetiredSourcesTest`.
- NOT verified: live requests to any of the sources below. This environment has no browser/device and the
  source checks were not run against the sites.

## Monogatari-side adaptation to contract v2
| Item | Status | Where |
|---|---|---|
| `ContentType.BOOK` mapped to `MediaType.BOOK` (book reader) | in app, unit-tested | `core/media/MediaType.kt`, `MediaTypeFilterTest` |
| `ContentType.BOOK` title `Book` | in app | `core/model/MangaSource.kt`, `res/values/strings.xml` |
| Text chapter contract: parser `getPageUrl` returns `data:text/html;charset=utf-8;base64,...` | in app, unit-tested | `core/parser/TextPageData.kt`, `TextPageDataTest` |
| Parser text sources routed to the existing book reader (`ContinuousMediaProvider`) | in app, compiled | `core/parser/ParserMangaRepository.kt` (`getChapterHtml`, `getStreams`) |
| Legacy source ids and retired ids preserved | unit-tested | `ParserApiV2Test`, `RetiredSourcesTest` |

## Native fixes present in the pin `c3b54f97f4` (from upstream commits in `8e4b04f3df..c3b54f97f4`)
| Source | Upstream commit | Status |
|---|---|---|
| Softkomik (API/session rewrite) | `1101c196` (PR #291) | in jar. Not live-tested. |
| Ikiru (`v1.ikiru.wtf` API, Cloudflare handling) | `7fe2e877` (PR #300) | in jar. Not live-tested. |
| Comix (rewrite, image-key extraction, search) | `eb712108` (PR #358) | in jar. Not live-tested. Re-enable only after a live check. |
| MangaForFree (paginated `/ajax/chapters/`) | `dca6fade` (PR #345) | in jar. Not live-tested. |
| MangaK (page payloads, chapter URLs, retries) | `ae867a4e` (PR #340) | in jar. Not live-tested. |
| Toonkotsu (rebuilt site, chapter limits) | `ca36b52d` (PR #320) | in jar. Not live-tested. |
| AquaManga (domain `aquamanga.io`) | `6baf5b40` (PR #315) | in jar. Not live-tested. |
| MadaraDex | `50831d05`, `5a83c1f1` | in jar. Not live-tested. |
| Manhuaus | `27695ed1` | in jar. Not live-tested. |
| Azoromoon | `c3b54f97` | in jar. Not live-tested. |
| NovelCool, Fenrir Realm (new text parsers) | `7b591ed3`, `e3d39a8d` | in jar. Not live-tested. |

No upstream commit in this range touches `MangadotnetParser.kt`, `Baka`/`MiwuMh`, `MangaKatana.kt`, `Mangakakalot`/MangaBox,
HoneyManga, ZeistManga, DoujinDesu, MerlinScans, TempleScan, BanglaManga, ScanManga, GEDE Comix, Catharsis World, MangaLib,
LXManga, ProComic, DuaLeoTruyen, SoulScans or AinzScans by file name or commit subject. Their requested repairs are therefore
**not** claimed: they remain documented as not fixed upstream and not verified.

## Classification (compile/unit status only)
- `working` for a source is not claimed anywhere in this session: no live request ran.
- Upstream parser code for the sources in the table above compiles inside the pinned jar and links in the app build.
- All other named sources from the request: **not tested** in this session (some were marked broken/unavailable in
  `MODERNIZATION_STATUS_20261121.md`; that list stays valid until a live check runs).

## Still not started
- Live site checks for every repaired source (list, search, details, chapters, pages, pagination, saved URLs, auth, rate limit).
- Per-source Keiyoushi commits that have no counterpart in kotatsu-parsers-redo (Softkomik extra Keiyoushi fixes,
  MangaDotNet numeric chapter ids, MangaKatana empty-page retry, LXManga, ProComic, Temple Scan, BanglaManga, ScanManga,
  GEDE Comix, Catharsis World, MangaLib, Manganato, HoneyManga, ZeistManga, DoujinDesu, Merlin Scans, DuaLeoTruyen).
  Fixing those needs either an upstream parser change or a documented fork of the parser library.
