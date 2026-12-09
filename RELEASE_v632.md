# AnyNews v632 (3.42.147) — Play Store release

| Field | Value |
| --- | --- |
| `versionCode` | `632` |
| `versionName` | `3.42.147` |
| GMA | `play-services-ads:24.9.0`, Meta adapter `6.21.0.0`, Audience Network `6.21.0`, UMP `3.1.0` |

## Cricket / Daily Updates

- **APK (632):** Daily Updates cricket card uses national R2 `daily/lang/{lang}/page/0.json`; card shows only when `cricket_enabled` and `cricket_match_on` are both true (`DailyUpdatesConfigHelper.isCricketCardVisible`).
- **Production API (not deployed with this build):** Until you deploy `anynewsserver` with the cricket stale fixes (`cricketMatchSwitchOn` gated on `daily_updates.cricket_enabled`, purge `cricket/active_match.json` when master DU cricket is OFF), **live prod scores / match_on can stay stale** on the edge. The 632 client hides the card when national DU says cricket off; uploading 632 clears the **outdated GMA SDK** Play Console warning.

## Artifacts (Downloads)

- `AnyNews-release-v632-3.42.147-playstore-main.apk`
- `AnyNews-release-v632-3.42.147-playstore-main.aab`