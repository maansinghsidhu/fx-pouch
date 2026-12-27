# Privacy Policy — FXPouch

**Last Updated:** December 27, 2026  
**Developer:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Registered Address:** 89 Queens Head Road, Birmingham, United Kingdom  
**Package ID:** `com.northfield.fxpouch`

## 1. Offline-First Local Storage
FXPouch is designed to operate completely offline. All trips, currency envelopes, exchange rate overrides, ATM withdrawal calculations, and expense ledgers are stored locally on your device inside an encrypted-at-rest Android Room database and Jetpack DataStore preferences.

## 2. Permissions Used
- **Camera (`android.permission.CAMERA`):** Used strictly when you open the optional Pro Receipt & ATM Slip Scanner to photograph paper receipts or ATM slips. Images are processed on demand and are not uploaded unless you trigger Gemini AI extraction.
- **Internet (`android.permission.INTERNET`):** Used strictly for optional Google Play Billing verification, optional Gemini 2.5 Flash receipt extraction, and optional Google Sign-In / Cloud Firestore backup.

## 3. Optional Account & Cloud Sync
You do not need an account to use FXPouch. If you opt in to Google Sign-In inside **Settings & Cloud Vault**, FXPouch uses Google Credential Manager and Firebase Authentication (isolated tenant `fx-pouch-gikgq`) to authenticate your account and store your personal backup under `/users/{uid}` in Cloud Firestore (`fx-pouch`). No other user can read or write your records.

## 4. AI Receipt Extraction
When you explicitly tap **Capture & Scan Receipt** or **Extract Structured Fields** as a Pro user, the receipt image or text is sent to Firebase AI Logic (`gemini-2.5-flash`) solely to extract merchant, currency, total, tax/tip, and ATM fee fields. FXPouch does not use your receipts for ad targeting.

## 5. Data Export, Retention & Deletion
You may export your data as CSV, JSON, or PDF at any time, delete individual trips or expenses locally, or sign out and request cloud backup deletion by contacting `maanindersinghsidhu@gmail.com`.

## 6. Contact
For privacy inquiries or data deletion requests, contact **Northfield Software LTD** at `maanindersinghsidhu@gmail.com`.
