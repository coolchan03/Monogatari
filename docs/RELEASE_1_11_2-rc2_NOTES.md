# Monogatari v1.11.2-rc2 (prerelease line, signed GitHub build)

- Baseline is `v1.11.2-rc1` (Android 1.11 line plus the `devel` PWA/Windows app).
- Parser library updated to kotatsu-parsers-redo `c3b54f97f4` (contract v2): `ContentType.BOOK`, 27 added book/novel and image sources, no source removed, 39 retired ids unchanged. Upstream fixes included for Softkomik, Ikiru, Comix, MangaForFree, MangaK, Toonkotsu, AquaManga, MadaraDex and others. Live sites were not tested for this build.
- Online parser novel/book chapters open in the existing book reader; the chapter body is decoded from the parser `data:text/html;base64` URL.
- EPUB and TXT/HTML readers save a text anchor (paragraph, character offset, surrounding text) with the scroll fraction as fallback. Progress saves while reading, after scrolling, on chapter change and on pause/stop. Online novel reader still uses the scroll fraction.
- Web/Windows UI: desktop shell with SVG sidebar, top bar source search (Ctrl+K), Alt+1..5 shortcuts, light/dark/AMOLED polish, and a native Windows menu bar with window size/position memory.
- Added unit tests for contract v2, text data URLs, source id fixtures and reading anchors. Android unit tests: 1043 passed, 4 skipped. Web: 42 tests passed, typecheck and production build passed.
- Not included: backup restoration changes, Continue Reading changes, JS runtime changes, online-novel text anchors, device/emulator tests, live source tests.

Details: docs/MODERNIZATION_20261220.md and docs/SOURCE_FIX_TRACKER.md.
