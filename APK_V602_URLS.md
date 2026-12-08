# AnyNews v602 release APK — feed native unit fix

Production hosts + **HUD enabled** (same as v596/v601 release `build.gradle`).

| BuildConfig field | Value |
|-------------------|-------|
| `API_BASE_URL` | `https://api.anynews.co.in/` |
| `MAIN_FEED_PUBLIC_BASE_URL` | `https://feed.anynews.co.in` |
| `EDGE_DEBUG_HUD` | `true` |
| `DEV_EDGE_HUD` | `true` |
| `versionCode` | `602` |

## v602 AdMob feed fix

- `FeedAdConfig.isPlausibleFeedNativeUnitId` — **only** `ca-app-pub-<digits>/<digits>` (rejects `…/native`, GAM `/…`, literal `native`).
- `resolveLoadUnitId` falls back to `DEFAULT_UNIT_ID` / session `ad_code` when seat row junk.
- `ReadArticleStore.rebalanceAdSlots` overwrites invalid seat `ad_code`.
- HUD unit tail **8 chars** (expect `…1277505` for prod native `4901277505`).

**APK paths**

- Build: `gradle_build/.../AnyNews_3.42.128_-release.apk` (`versionCode` **602**)
- Sideload copies: `android/downloads/AnyNews_3.42.128_v602_release.apk` and `%USERPROFILE%\Downloads\AnyNews_3.42.128_v602_release.apk`