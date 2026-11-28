# Handoff — POSMANA Android client (for Gemini)

Start here. This repository is a **scaffold**, not a built APK.

## Mission

A native Android client for the POSMANA WordPress site at `https://posmana.com/wp`, reading public content from its REST API. No WebView wrapper. Persian/RTL first.

## Verified facts

- The site uses plain permalinks. Working REST form is `https://posmana.com/wp/index.php?rest_route=/wp/v2/...`; pretty `/wp-json/...` returns LiteSpeed 404.
- Product custom post type is referenced by the frontend but is **not exposed** on the live REST API (`rest_no_route`). Verified working endpoints are `posts` and `pages` under `index.php?rest_route=/wp/v2/`, both with `per_page=20&_fields=id,title,excerpt,link`.
- This host has **no Android SDK/NDK**. Gradle cannot build here. No APK exists and none has been tested.

## What is implemented

- `app/src/main/java/com/imanbarati/posmana/PosmanaApi.kt` — plain `HttpURLConnection` + `org.json`, no third-party HTTP client. Strips HTML from rendered titles/excerpts.
- `app/src/main/java/com/imanbarati/posmana/MainActivity.kt` — Material 3 Compose UI with two tabs (posts, pages), search field, loading/empty/error states with retry, and an in-app detail dialog with an optional browser link.
- Gradle Kotlin DSL with a committed Gradle 8.14 wrapper, AGP 8.9.2, Kotlin 2.1.20, Compose BOM, minSdk 26, targetSdk/compileSdk 35.
- RTL is declared in the manifest (`android:supportsRtl="true"`).
- `app/src/test/.../PosmanaApiTest.kt` covers HTML stripping and whitespace collapsing.
- `.github/workflows/build.yml` installs SDK 35, runs `assembleDebug` and unit tests, and uploads the APK artifact.
- `.github/workflows/release.yml` builds and publishes a signed release APK on `v*` tags. Signing reads four repository secrets; no keystore is committed.

## Release process

Push a `v*` tag (for example `v0.1.0`). The workflow decodes `RELEASE_KEYSTORE_BASE64`, builds `:app:assembleRelease`, verifies the signature with `apksigner`, and attaches the APK to a GitHub Release. Keep all four signing secrets together; losing them blocks signed updates. Replace the generated keystore with your own before any public distribution if you need a different identity.

## Work for the next agent

1. Install Android Studio + SDK platform 35 + build-tools, set `ANDROID_HOME`, accept licenses.
2. Run `./gradlew :app:assembleDebug` (generate the wrapper first with Gradle 8.14 if `gradlew` is absent), install on an emulator and a real device.
3. Check first paint with network latency, RTL layout, scroll, tab switching, retry after airplane-mode failure, and external link opening.
4. Add a product detail screen using the full REST object; add pagination or `per_page` paging; add local caching so a failed request still shows last-known content.
5. Add an optional contact screen that posts to the existing WordPress endpoint only with explicit credentials — never hardcode keys.
6. Add unit tests for `plain()` HTML stripping and an instrumented test for the two-tab flow.
7. Update the GitHub Actions workflow to run `assembleDebug` and upload the APK artifact once the build is known green.

## Guardrails

- No credentials in source, logs or commits. Secrets stay in the vault or CI secrets.
- Keep approvals on for sends, payments, merges and deletes.
- Stop after two failed build attempts; report the exact error instead of switching toolchains blindly.
- Do not claim the app works until an APK has been installed and exercised on a device.

## "Neon"

The original brief ended with "handoff.md for gemini 4 neon". Neon is unresolved. Do **not** invent a third repository from that phrase. If Neon is this app's codename, write that decision here. If it is a separate project, get a one-line brief from the user before starting it.

## Status table

| Item | State | Evidence |
|---|---|---|
| REST endpoint research | done | `README.md`, TanStack frontend `wp.ts` |
| Gradle/Kotlin scaffold | builds in CI | Actions run `46130002218`, `assembleDebug` success |
| Unit tests | pass in CI | `:app:testDebugUnitTest` success |
| Debug APK | built, 8.3 MB | artifact `posmana-debug-apk` on the successful run |
| Signed release APK | published | Release `v0.1.0`, asset `posmana-0.1.0.apk` (6,476,612 bytes), apksigner verified |
| Offline cache | implemented | `PosmanaCache.kt` with JVM round-trip tests, CI green |
| Instrumented UI tests | compiled, not executed | runs `46147413069` / `46151146029`: emulator booted on macOS but instrumentation found 0 tests and crashed; workflow is manual-only |
| First paint on device | not verified | no emulator/device run yet |
