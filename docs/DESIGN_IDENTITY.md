# Design Identity — FXPouch (`com.northfield.fxpouch`)

## 1. Visual Archetype & Brand Philosophy
**Passport Stamp & Tactile Travel Folio** — FXPouch blends the crisp warmth of archival linen currency envelopes with the precision of international airport departure boards and customs ink stamps. It avoids generic neon-purple fintech gradients in favor of tactile paper-toned cards, deep customs teal actions, and high-alert crimson stamps when hidden Dynamic Currency Conversion (DCC) spreads threaten a traveler's budget.

## 2. Color System (WCAG AA `>= 4.5:1` Verified)

### Light Theme ("Warm Linen Folio")
- `background` / `surface`: `#F9F6F0` (Warm Linen Paper)
- `surfaceContainerLowest`: `#FFFFFF` · `surfaceContainerLow`: `#F3EFE6` · `surfaceContainer`: `#ECE6DA` · `surfaceContainerHigh`: `#E4DDD0`
- `onBackground` / `onSurface`: `#181613` (Archival Ink — ~14.7:1 contrast on `#F9F6F0`)
- `onSurfaceVariant`: `#524B42` (~7.2:1 contrast on `#F9F6F0`)
- `primary`: `#0F766E` (Customs Teal — ~5.4:1 contrast with `#FFFFFF` `onPrimary`)
- `primaryContainer`: `#CCFBF1` · `onPrimaryContainer`: `#0D3D38`
- `secondary`: `#E11D48` (Passport Stamp Crimson — ~4.7:1 contrast with `#FFFFFF` `onSecondary`)
- `secondaryContainer`: `#FFE4E6` · `onSecondaryContainer`: `#881337`
- `tertiary`: `#92400E` (Brass Seal Amber — ~6.7:1 contrast with `#FFFFFF` `onTertiary`)
- `tertiaryContainer`: `#FEF3C7` · `onTertiaryContainer`: `#451A03`

### Dark Theme ("Night Boarding Ink")
- `background` / `surface`: `#141210` (Night Boarding Ink)
- `surfaceContainerLowest`: `#0E0C0A` · `surfaceContainerLow`: `#1D1A17` · `surfaceContainer`: `#24201C` · `surfaceContainerHigh`: `#2E2924`
- `onBackground` / `onSurface`: `#F5F1E8` (~15.5:1 contrast on `#141210`)
- `onSurfaceVariant`: `#C7BFB3` (~9.1:1 contrast on `#141210`)
- `primary`: `#2DD4BF` (Luminous Teal — ~10.2:1 contrast on `#141210`, `onPrimary` `#062E2A` > 9:1)
- `primaryContainer`: `#115E59` · `onPrimaryContainer`: `#CCFBF1`
- `secondary`: `#FB7185` (Stamp Coral — ~6.8:1 contrast on `#141210`, `onSecondary` `#4C0519` > 6:1)
- `secondaryContainer`: `#9F1239` · `onSecondaryContainer`: `#FFE4E6`
- `tertiary`: `#FBBF24` (Warm Brass — ~10.5:1 contrast on `#141210`, `onTertiary` `#3E1F00`)
- `tertiaryContainer`: `#78350F` · `onTertiaryContainer`: `#FEF3C7`

### Material You Dynamic Color
- Available as an **opt-in toggle** in Settings (default `false`) so the signature Passport Folio palette anchors first impressions and store visuals.

## 3. Typography Pairing
- **Display & Envelope Headlines:** `Space Grotesk` (SemiBold / Bold) — geometric airport-signage authority.
- **UI & Descriptions:** `Inter` (Regular / Medium / SemiBold) — crisp readability up to `150%` `fontScale`.
- **FX Rates, Balances & Spreads:** `Roboto Mono` (Regular / Medium / Bold) with `fontFeatureSettings = "tnum"` applied across every numeric metric, slider readout, dial percentage, and ledger amount.

## 4. Navigation Paradigm
**Card-Stack Currency Envelope Deck with Quick-Log Floating Action Dial**:
- **Top Passport Folio Header:** `statusBarsPadding()`, active trip selector pill (Trip Name + Home Currency + Timezone), and quick-access actions (Cloud Sync / Pro Vault, Settings).
- **Folio Mode Switcher:** Three tactile passport-tab segments (`Envelopes`, `DCC & Rates`, `Insights`).
- **Card-Stack Envelope Deck:** Interactive stacked currency envelopes distinguishing **Cash Pouch** (amortized ATM rate) vs **Card Envelope** (mid-market/bank rate) with tap-to-focus, drag/slide split preview, and runway badge.
- **Quick-Log Floating Action Dial:** Anchored bottom-end dial expanding into three instant actions (`Log Expense`, `ATM / Cash Swap`, `Scan Receipt AI`).

## 5. Signature Custom Compose `Canvas` Controls & Haptics
1. **Tactile Split-Currency Envelope Slider (`EnvelopeDeckCanvas.kt`):** Interactive horizontal Canvas track with notched currency ticks, live split ratio between Cash & Card allocation (or quick FX amount preview), and `HapticFeedbackType.TextHandleMove` ticks on notch crossings.
2. **Live DCC Markup Dial (`DccMarkupDialCanvas.kt`):** Semicircular instrument gauge comparing the terminal/ATM's offered home-currency total against the true mid-market value, sweeping an animated indicator needle from green-teal (`Fair Rate`) into crimson (`DCC Trap — Pay in Local Currency!`) with real-time hidden loss readout.

## 6. Native Android Superpowers
1. **Jetpack Glance Home Screen Widget (`FxPouchGlanceWidget`):** Shows active trip name, today's local-currency daily allowance, runway days remaining, and current mid-market FX rate directly on the home screen.
2. **Quick Settings Tile (`QuickFxLogTileService`):** `"Quick FX Log"` tile opens `MainActivity` directly into the Quick Expense Log sheet from anywhere on Android.
3. **Static App Shortcuts (`shortcuts.xml`):** One-tap launcher shortcuts for `"Quick FX Log"` and `"DCC Trap Check"`.

## 7. Accessibility & Polish Commitments
- Edge-to-edge enabled (`enableEdgeToEdge()`), `statusBarsPadding()` on custom headers, `navigationBarsPadding()` / `imePadding()` on sheets.
- Minimum `48.dp` touch targets on all interactive pills, dial actions, sliders, and icon buttons.
- Zero `testTag` nodes wrapped inside `semantics(mergeDescendants = true)`; `Modifier.semantics { testTagsAsResourceId = true }` applied on root AND inside every `ModalBottomSheet` and `AlertDialog`.
- Full `150%` `fontScale` resilience with `maxLines` + `overflow = TextOverflow.Ellipsis` or vertical wrapping (`FlowRow`).
