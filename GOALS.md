# Goals — POSMANA Android client

Living list. Status is updated only after a verified run, never on intent.

## Achieved

| Goal | Evidence |
|---|---|
| Android client reads live WordPress REST data | `posts` and `pages` return HTTP 200; `PosmanaApi` uses `index.php?rest_route=/wp/v2/` |
| Debug build and unit tests pass in CI | Actions run `46130002218`; `assembleDebug` and `testDebugUnitTest` success |
| Signed release APK published automatically | Tag `v0.1.0`, asset `posmana-0.1.0.apk`, apksigner verified |
| Search, retry states and in-app detail view | Source in `MainActivity.kt`; build verified in CI |

## Verified this iteration

| Goal | Status | Evidence |
|---|---|---|
| Each tagged release gets a higher `versionCode` | achieved | `v0.1.0` versionCode 1; `v0.1.1` aapt reports versionCode 2, versionName 0.1.1 |
| Page-based "Load more" | achieved | CI `assembleDebug` success on commit `ae18ffe` |
| JVM test for REST JSON parsing | achieved | CI unit-test step success on commit `ae18ffe` |
| Signed release for v0.1.1 | achieved | Release `v0.1.1`, `posmana-0.1.1.apk` (6,476,612 bytes), apksigner verified |
| Offline caching | achieved | `PosmanaCache.kt` + round-trip JVM tests; CI green on commit `c8b0a01` |
| Instrumented UI tests | compiled, not executed | CI runs `46147413069` and `46151146029`: emulator booted on macOS but "Starting 0 tests" then "Instrumentation run failed due to Process crashed"; workflow is manual-only until fixed |
| Signed release v0.1.2 | achieved | `posmana-0.1.2.apk` (6,476,616 bytes), versionCode 3, apksigner verified |

## Next goals (not started)

1. Install the APK on a physical arm64 device and verify first paint, RTL layout, scrolling, search, detail dialog, load more, and offline fallback.
2. Run the instrumented tests on a local emulator or macOS runner; GitHub Linux runners failed to boot an emulator twice.
3. Replace the generated signing keystore with the project's own key before public distribution.
4. Add deep links from the website to the app for acquisition attribution.
