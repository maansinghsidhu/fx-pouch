# FXPouch — Offline Multi-Currency Cash/Card Envelope Budget & ATM-Fee Trip Ledger

**FXPouch** (`com.northfield.fxpouch`) is an offline-first Android travel budget and foreign-exchange ledger built with Kotlin and Jetpack Compose. It separates physical cash pouches from card envelopes, amortizes ATM flat and percentage fees into your true local spending rate, and exposes hidden Dynamic Currency Conversion (DCC) markups at airport terminals and ATMs.

## Core Features

### Free Forever (100% Offline, Zero Ads, Zero Forced Login)
- **Unlimited Trips & Multi-Currency Envelopes:** Track physical cash pouches alongside debit/credit card envelopes across 20+ currencies.
- **ATM Fee Amortization:** Fold flat ATM fees and bank FX percentages directly into your cash pouch's effective exchange rate.
- **Live DCC Markup Dial:** Compare a payment terminal's home-currency offer against the mid-market rate to spot hidden spreads before tapping **Pay in Local Currency**.
- **Timezone-Aware Daily Runway:** Calculate daily local-currency allowances and remaining runway days in your destination timezone.
- **Native Android Superpowers:** Glance Home Screen Widget for today's local allowance + Quick Settings Tile (**Quick FX Log**) + App Shortcuts.
- **Free CSV & JSON Portability:** Export formula-safe CSV ledgers and JSON backups anytime.

### FXPouch Pro (Optional Upgrade)
- **Gemini 2.5 Flash Multilingual Receipt & ATM Slip OCR:** Scan foreign paper receipts and ATM slips via CameraX into structured currency, merchant, tax/tip, and ATM fee fields.
- **Encrypted Multi-Device Cloud Sync:** Optional Google Sign-In and tenant-isolated Cloud Firestore backup.
- **Branded PDF Audit & Reimbursement Reports:** Generate multi-page PDF FX audit reports for client or employer reimbursement.

## Privacy Guarantee

| Guarantee | Details |
| :--- | :--- |
| Offline-First Core | Works on airplanes and without mobile roaming |
| Zero Ads & Trackers | No third-party ad networks or behavioral profiling |
| Optional Cloud Sync | Sign-in is strictly optional; data stays local by default |
| CSV Formula Safety | Escapes leading `=`, `+`, `-`, `@`, `\t`, `\r` cells |

## Build From Source

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

Licensed under the [Apache License 2.0](LICENSE).
