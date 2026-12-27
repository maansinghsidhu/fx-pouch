# Datenschutzrichtlinie — FXPouch

**Stand:** 27. Dezember 2026  
**Entwickler:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Registrierte Adresse:** 89 Queens Head Road, Birmingham, Vereinigtes Königreich  
**Paket-ID:** `com.northfield.fxpouch`

## 1. Lokale Offline-Speicherung
FXPouch ist für den vollständigen Offline-Betrieb konzipiert. Alle Reisen, Währungsumschläge, Kurs-Overrides, ATM-Berechnungen und Ausgabenbücher werden lokal auf Ihrem Gerät in einer verschlüsselten Room-Datenbank und DataStore-Präferenzen gespeichert.

## 2. Verwendete Berechtigungen
- **Kamera (`android.permission.CAMERA`):** Wird ausschließlich verwendet, wenn Sie den optionalen Pro-Belegscanner öffnen, um Papierbelege oder ATM-Quittungen zu fotografieren. Bilder werden bei Bedarf verarbeitet und nicht hochgeladen, es sei denn, Sie starten die Gemini-KI-Extraktion.
- **Internet (`android.permission.INTERNET`):** Wird ausschließlich für die optionale Google Play Billing-Überprüfung, die optionale Gemini 2.5 Flash Extraktion sowie den optionalen Google-Login / Cloud Firestore Backup verwendet.

## 3. Optionales Konto & Cloud-Sync
Sie benötigen kein Konto, um FXPouch zu nutzen. Wenn Sie sich in **Einstellungen & Cloud-Tresor** mit Google anmelden, verwendet FXPouch Google Credential Manager und Firebase Authentication (isolierter Mandant `fx-pouch-gikgq`), um Ihr Konto zu authentifizieren und Ihr Backup unter `/users/{uid}` in Cloud Firestore (`fx-pouch`) zu speichern. Kein anderer Benutzer kann Ihre Datensätze lesen oder schreiben.

## 4. KI-Belegextraktion
Wenn Sie als Pro-Benutzer explizit auf **Beleg erfassen & scannen** oder **Strukturierte Felder extrahieren** tippen, wird das Bild oder der Text an Firebase AI Logic (`gemini-2.5-flash`) gesendet, um Händler, Währung, Summe, Steuern/Trinkgeld und ATM-Gebühren zu extrahieren. FXPouch verwendet Ihre Belege nicht für zielgerichtete Werbung.

## 5. Datenexport, Aufbewahrung & Löschung
Sie können Ihre Daten jederzeit als CSV, JSON oder PDF exportieren, einzelne Reisen oder Ausgaben lokal löschen oder sich abmelden und die Löschung des Cloud-Backups unter `maanindersinghsidhu@gmail.com` anfordern.

## 6. Kontakt
Für Datenschutzanfragen oder Löschanträge wenden Sie sich an **Northfield Software LTD** unter `maanindersinghsidhu@gmail.com`.
