# Balash UI direction

Goal: look like a 2026 flagship short-video app, not a social client.

## Foundations

- **Material 3 Expressive** (Compose Material3) with edge-to-edge layout.
- **Brand:** Balash emerald `#34D399` (dark) / `#059669` (light); coral `#FB7185` only for discounts.
- **Shape scale:** 8 / 12 / 18 / 26 / 32 dp (applied in `theme/Shape.kt`).
- **Type:** large, tight headlines (28–34 sp, semibold), 15–16 sp body, 12 sp labels.
- **Surfaces:** near-black `#0B0F0E` in dark mode, soft white in light; no pure black cards.
- **Motion:** spring transitions, shared-element media, subtle scale on press (0.97).

## Reels screen (Shorts)

- Full-bleed video, 9:16, edge-to-edge behind system bars.
- Bottom gradient scrim (transparent → 70% black) for legibility.
- Left column: shop avatar with a thin emerald ring, shop name, distance chip (`1.2 كم`).
- Price block: original price struck through, large emerald final price, coral `-35%` pill.
- Action rail (right): save, share, report, and a prominent `احصل على QR` button.
- Top: segmented `قريب مني` / `الأكثر خصماً` pills over a blurred header.

## Navigation

- Floating bottom bar (pill, 64 dp tall) with 3 items: ريلز، محلات، حسابي.
- Active item: emerald icon + small dot; inactive: 60% white.
- Hide the bar while the video is playing full-screen; reveal on tap.

## Screens to restyle

1. Shorts feed + player overlay.
2. Shop/deals list (reuse the Products screen).
3. Shop page (logo, address, map, active deals).
4. QR redemption sheet (big code, 3-hour countdown, success state).
5. Profile / savings wallet.

## 2026 trend alignment

- **Material 3 Expressive** is the right base for Android: bold shapes, pill groups, floating toolbars, springy motion, and shape change on press. Google reports users find primary actions up to 4x faster.
- **Glass belongs on navigation, not on data.** Use a translucent floating bottom bar and a blurred top header; keep prices, discounts and QR content on solid surfaces so they stay readable in sunlight and for low vision.
- **Massive typography** for the price and the discount pill, not for body copy.
- **Edge-to-edge** is mandatory on Android 16+; the reels video runs behind the system bars.
- Provide a **high-contrast fallback** when the user disables transparency or enables reduce-motion.

## Accessibility

- WCAG AA contrast on every overlay; never rely on transparency alone.
- 48 dp minimum touch targets.
- Respect system font scale and reduce-motion.
