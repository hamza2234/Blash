# Balash fork of Amethyst

Base: **Amethyst** (MIT) — https://github.com/vitorpamplona/amethyst

## Reused as-is (no development)

| Need | Amethyst component |
|---|---|
| Reels feed + vertical pager | `commonsUI/.../screen/loggedIn/shorts/ShortsScreen.kt`, `ShortsFeedLoaded.kt` |
| Video/HLS player + preloading | `ui/screen/loggedIn/video/hls/NewHlsVideoScreen.kt`, media3, `service/playback/playerPool` |
| Upload + compression | `service/uploads/VideoCompressionHelper.kt`, Blossom upload |
| Map / location | `ui/screen/loggedIn/geocaches/map/GeocacheMapTab.kt`, `GeohashLocationPickerDialog.kt` |
| QR scanning | `ui/screen/loggedIn/qrcode/ScanQrImageScreen.kt` |
| Bottom navigation | `commonsUI/.../bottombars/AppBottomBar.kt`, `NavBarCatalog` |

## Changes applied in this fork

- App name → **بلاش** (`amethyst/src/main/res/values/strings.xml`).
- Launcher icon → emerald price tag + play (adaptive vector in `drawable/ic_launcher_foreground.xml`, `drawable/amethyst_monochrome.xml`, `values/ic_launcher_background.xml`).
- Launch screen → `Route.Shorts()` (`commons/.../model/navigation/NavBackStacks.kt`).
- Default bottom bar → **Shorts / Products / Profile** (`commons/.../model/navigation/DefaultBottomBar.kt`).
- Manifest labels → `@string/app_name` (`AndroidManifest.xml`).
- Theme → Balash emerald default accent (`model/UiSettings.kt`, `UiSettingsStore.kt`, `UiSettingsFlow.kt`, `theme/Color.kt`).
- Shape scale → 8/12/18/26/32 dp for a modern, rounded look (`theme/Shape.kt`).
- UI direction → `BALASH-UI.md`.
- **Reels:** `ShortsFeedLoaded` is now a full-screen, snapping `LazyColumn` (one video per viewport), with `ContentScale.Crop`, a top/bottom scrim, author + caption overlay, and the real reactions row. No cards, dividers or spacers.
- **Top bar:** replaced the drawer/search/filter bar with a minimal Balash wordmark + city chip (`ShortsTopBar.kt`).
- **Bottom bar:** floating rounded pill instead of a full-width bar (`AppBottomBar.kt`).

- **Menu:** the drawer now lists only Profile, Shorts, Products and Settings (`DrawerSections.kt`).
- **Picker:** the bottom-bar settings screen only offers those four destinations (`BottomBarSettingsScreen.kt`).

> Other Amethyst features still exist in the code but are no longer reachable from the menu, the bottom bar or the picker. They can be re-enabled later by adding the row back.

## Still to do

1. **Feed source.** `ShortsFeedFilter` reads Nostr kinds 22 + 34236. Two options:
   - **A (recommended): bridge.** The Balash Worker publishes each approved deal as a kind-34236 event to our relay. Zero changes to the feed code; Amethyst renders deals as Shorts.
   - **B: direct API.** Replace the Shorts assembler with a Balash REST client (`/api/feed`).
2. **Deals overlay.** Add price, discount, shop name, distance and a “get QR” button on `ShortsFeedLoaded`.
3. **Merchant flow.** Reuse the existing upload/compression path; write the deal to the Balash backend.
4. **Geo filter.** Reuse geohash/map to filter deals by distance.
5. **Admin.** Approve/reject deals through the backend; approved deals become feed events.

## Build

- JDK 25, Android SDK 37, NDK (pinned in `tools/arti-build/ANDROID_NDK_VERSION`), Gradle 9.8.2.
- `./gradlew :amethyst:assembleDebug`
- `applicationId` is unchanged (`com.vitorpamplona.amethyst`) because `amethyst/google-services.json` is bound to it. Rename it together with a new Firebase project.
