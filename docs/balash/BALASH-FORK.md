# Balash on Amethyst — fork notes

The mobile client is a fork of **Amethyst** (MIT): https://github.com/vitorpamplona/amethyst

It lives in `app/amethyst` as its own git repository (it is a full Android project and is not vendored into this backend repo).

## Why Amethyst

It already ships every video/location primitive we need, so we do not build them:

- **Reels:** `ShortsScreen` + `ShortsFeedLoaded` (vertical short-video feed).
- **Player/preloading:** media3 + the playback pool + HLS screen.
- **Upload/compression:** `VideoCompressionHelper` + Blossom upload.
- **Location/map:** geohash picker and `GeocacheMapTab`.
- **QR:** `ScanQrImageScreen`.
- **Navigation:** configurable bottom bar + navigation rail.

## What the fork changes

1. Name → **بلاش** and new emerald price-tag + play icon.
2. Launch screen → `Route.Shorts()`.
3. Default bottom bar → **Shorts / Products / Profile**.
4. Manifest labels → `@string/app_name`.

See `app/amethyst/BALASH.md` for the file-level map.

## Integration with this backend

Two options for the feed:

- **A (recommended) — Nostr bridge.** When a deal is approved, the Worker publishes a kind-34236 short-video event to our relay. Amethyst's existing Shorts feed renders it with no feed-code changes.
- **B — direct API.** Replace the Shorts assembler with a client for `GET /api/feed`.

The deals/QR/geo/merchant logic stays in this Cloudflare Worker + D1 backend.

## Build

JDK 25, Android SDK 37, the pinned NDK, Gradle 9.8.2:

```bash
cd app/amethyst
./gradlew :amethyst:assembleDebug
```

`applicationId` is unchanged because `amethyst/google-services.json` is bound to it; rename it together with a new Firebase project.
