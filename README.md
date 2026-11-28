# POSMANA Android client

Native Android client for `https://posmana.com/wp`, reading public WordPress REST content directly. Persian/RTL, Material 3, Jetpack Compose.

Start with [`handoff.md`](handoff.md) — it is written for the next agent and states what is and is not working.

## Current status

Scaffold verified by CI. This host has no Android SDK, so no local build was attempted, but GitHub Actions installs SDK 35, runs `assembleDebug` and unit tests, and uploads a debug APK (8.3 MB on run `46130002218`). The app has not yet been installed or exercised on a device.

## Build when the SDK is available

```bash
./gradlew :app:assembleDebug
./gradlew :app:installDebug
./gradlew :app:testDebugUnitTest
```

Requirements: Android SDK platform 35, build-tools 35, JDK 17+, Android Studio or command-line tools with accepted licenses.

## Data source

`https://posmana.com/wp/index.php?rest_route=/wp/v2/posts` and `.../pages`, with `per_page=20&_fields=id,title,excerpt,link`. Verified live: these return HTTP 200. The `posmana_product` type currently returns `rest_no_route`, so the app does not depend on it. The pretty permalink form is not used because it returns 404.

## Automated release

Pushing a `v*` tag runs `.github/workflows/release.yml`: it decodes the signing keystore from secrets, builds `:app:assembleRelease`, verifies the APK signature with `apksigner`, and publishes the APK on a GitHub Release. `workflow_dispatch` does the same from the Actions tab.

Required repository secrets (already configured on this repo):

| Name | Purpose |
|---|---|
| `RELEASE_KEYSTORE_BASE64` | Base64 of the JKS signing keystore |
| `RELEASE_KEYSTORE_PASSWORD` | Keystore password |
| `RELEASE_KEY_ALIAS` | Key alias |
| `RELEASE_KEY_PASSWORD` | Key password |

The keystore is not in the repository. Keep these four values together — losing them prevents future signed updates.

## Structure

```
app/src/main/java/com/imanbarati/posmana/
  MainActivity.kt   Compose UI, tabs, search, paging, detail dialog, offline fallback
  PosmanaApi.kt     REST fetch and HTML stripping
  PosmanaCache.kt   last successful page stored in app files
app/src/androidTest/  Compose UI tests (compiled in CI; execution needs a device/emulator)
app/src/main/res/values/styles.xml
app/src/main/AndroidManifest.xml
handoff.md          Gemini handoff and open "Neon" question
.github/workflows/validate.yml
```

No credentials or API keys are needed for public read-only content.
