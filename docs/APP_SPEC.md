# FXPouch (`fx-pouch`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #57 of 150 (Wave 2 · Position #27/30)
- **Package ID:** `com.northfield.fxpouch`
- **Google Play Title (`<= 30` chars):** `FXPouch: Travel FX & Budget`
- **Cluster & Pillar:** `C4` — Personal Wealth Modeling, Tax/Freelance Ops, Home Lifecycle & Travel Planning (Pillar C — High-Habit Prosumer, Study, Mastery & Creator Workbenches)
- **Research Rubric Score:** **92/100**
- **Firebase Blaze Project:** `fleet-03-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `fx-pouch-gikgq`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `fx-pouch`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#fx-pouch`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Offline multi-currency cash/card envelope budget & ATM-fee trip ledger
- **Competitor Gap Verified:** Travel budget incumbents like TravelSpend restrict free users to a single trip and paywall CSV/PDF exports, while AI-first trackers like TravelBudget anger reviewers with token/ad quotas for receipt scanning. FXPouch supports unlimited offline trips and cash/card currency envelopes free, reserving AI multi-language receipt OCR and multi-device sync for Pro.
- **Primary ASO Keyword:** `travel budget multi currency`
- **Secondary ASO Keywords:** `offline currency budget app`, `atm fee fx calculator`, `travel cash envelope tracker`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Card-Stack Currency Envelope Deck with Quick-Log Floating Action Dial**
- **Design Archetype:** Passport Stamp & Tactile Travel Folio — warm linen envelope cards, crisp ink stamps, and airport-departure numeral clarity
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F9F6F0` · Dark Surface: `#141210`
  - Primary Accent: `#0F766E` · Secondary Accent: `#E11D48`
- **Typography Pairing:** Space Grotesk (Currency Display) + Inter (UI) + Roboto Mono (FX Rates) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Tactile Split-Currency Envelope Slider paired with a Live DCC Markup Dial exposing hidden card/ATM conversion spreads
- **Native Android Superpower:** Quick Settings Tile ("Quick FX Log") + Glance Home Widget showing today's local-currency daily allowance & rate
- **Permissions Policy:** `android.permission.CAMERA`

## 3. Core Pure-Kotlin Domain Engine
Offline-first multi-currency double-ledger engine tracking physical cash wallet balances vs card envelopes, cached mid-market FX rates with manual override, ATM flat/% fee amortization, Dynamic Currency Conversion (DCC) markup calculator, and timezone-aware daily burn-rate runway.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- Unlimited offline trips & cash/card multi-currency envelopes with zero ads or login wall
- Live DCC ("Pay in Local vs Home Currency") ATM & FX spread trap gauge
- Offline mid-market rate cache with custom street/exchange-booth rate override
- Quick trip spending breakdown & CSV ledger export

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`fxpouch_pro_monthly`): `$3.99/mo`
  - Annual Subscription (`fxpouch_pro_yearly`): `$24.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`fxpouch_pro_lifetime`): `$49.99`
- **Pro Features:**
- Gemini 2.5 Flash multilingual CameraX paper receipt & ATM slip OCR scanner
- Cross-device offline-first trip backup & sync via Firebase Auth & Cloud Firestore
- Branded PDF Expense Reimbursement & FX Audit Report export
- Multi-trip historical FX markup & category analytics dashboard
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Gemini 2.5 Flash Multilingual Receipt & ATM Slip Extractor: scans foreign paper receipts or ATM withdrawal slips via CameraX into structured currency, merchant, tax/tip, and ATM-fee fields regardless of script or language.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`trips`, `currency_envelopes`, `trip_expenses`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `android-release-aso`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-trip-envelope-creation.yaml`
- `.maestro/02-offline-fx-expense-log.yaml`
- `.maestro/03-dcc-fee-comparator.yaml`
