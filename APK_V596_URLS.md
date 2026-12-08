# AnyNews v596 release APK — embedded URLs

Built for push-open ad debugging with **production** hosts and **HUD enabled**.

| BuildConfig field | Value |
|-------------------|-------|
| `API_BASE_URL` | `https://api.anynews.co.in/` |
| `MAIN_FEED_PUBLIC_BASE_URL` | `https://feed.anynews.co.in` |
| `PUSH_OPEN_METRICS_URL` | `https://push-metrics.anynews.co.in/push-open` |
| `VIEWS_BATCH_BASE_URL` | *(empty → `API_BASE_URL` + `app/v3/views/batch`)* |
| `USE_R2_MAIN_FEED` | `true` |
| `EDGE_DEBUG_HUD` | `true` |
| `DEV_EDGE_HUD` | `true` |
| `SESSION_NETWORK_DISABLED` | `false` |
| `IMPRESSIONS_SERVER_BATCH_ENABLED` | `true` |
| `PUBLIC_EDGE_TELEMETRY` | `true` |

No hardcoded `feed-dev` or `anynewsdevelopmentapi` in Java for feed/API — those strings live only in **debug** `build.gradle` and comments.

## v596 push-open ad fix

- `USE_R2_PUSHOPEN_PACK_FOR_PAINT = false` — sticky push uses **main** R2 `.../main/lang/{lang}/page/0.json` with pin (same deck as launcher), not thin `.../pushopen/.../page/0.json` alone.
- `ensureFeedAdsAfterPushOpen()` — rebalance seats, prefetch natives (includes current index), HUD line `push-open ad warm`.
- Notification **history** launcher fallback keeps sticky pin (same as tray tap).