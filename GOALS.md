# Goals — POSMANA Android client

Living list. Status is updated only after a verified run, never on intent.

## Achieved

| Goal | Evidence |
|---|---|
| Android client reads live WordPress REST data | `posts` and `pages` return HTTP 200; `PosmanaApi` uses `index.php?rest_route=/wp/v2/` |
| Debug build and unit tests pass in CI | Actions run `46130002218`; `assembleDebug` and `testDebugUnitTest` success |
| Signed release APK published automatically | Tag `v0.1.0`, asset `posmana-0.1.0.apk`, apksigner verified |
| Search, retry states and in-app detail view | Source in `MainActivity.kt`; build verified in CI |

## Current iteration

| Goal | Status | Verification planned |
|---|---|---|
| Each tagged release gets a higher `versionCode` | implemented | `v0.1.1` release log: `aapt dump badging` |
| Page-based "Load more" | implemented | CI build + unit tests |
| JVM test for REST JSON parsing | implemented | CI unit-test step |

## Next goals (not started)

1. Install the APK on an emulator and a device; verify first paint, RTL layout, scrolling, search, detail dialog, load more, and retry offline.
2. Add offline caching so the last successful page shows when the network fails.
3. Add an instrumented UI test run on a CI emulator.
4. Replace the generated signing keystore with the project's own key before public distribution.
5. Add deep links from the website to the app for acquisition attribution.
