# FXPouch — Offline-Multi-Währungs-Reisebudget & ATM-Gebühren-Kassenbuch

**FXPouch** (`com.northfield.fxpouch`) ist eine Offline-Reisebudget- und Devisen-App für Android mit Kotlin und Jetpack Compose. Sie trennt Bargeldumschläge von Kartenkonten, amortisiert ATM-Fix- und Prozentgebühren in den echten lokalen Wechselkurs und deckt versteckte DCC-Aufschläge an Terminals und Geldautomaten auf.

## Hauptfunktionen

### Kostenlos & Unbegrenzt (100% Offline, Keine Werbung, Kein Anmeldezwang)
- **Unbegrenzte Reisen & Währungsumschläge:** Verwalten Sie Bargeldumschläge und Kartenkonten in über 20 Währungen.
- **ATM-Gebühren-Amortisation:** Integrieren Sie ATM-Pauschalen und Bankgebühren direkt in den effektiven Wechselkurs.
- **Live-DCC-Rechner:** Vergleichen Sie Terminalangebote mit dem Devisenmittelkurs, um versteckte Aufschläge vor dem Bezahlen zu erkennen.
- **Zeitzonen-gerechtes Tagesbudget:** Berechnen Sie tägliche lokale Budgets und verbleibende Tage in der Zielzeitzone.
- **Android-Superkräfte:** Homescreen-Widget für das Tagesbudget + Schnelleinstellungen-Kachel (**Schnellprotokoll**) + App-Verknüpfungen.
- **CSV- & JSON-Portabilität:** Exportieren Sie tabellenkonforme CSV-Bücher und JSON-Backups jederzeit.

## FXPouch Pro (Optionales Upgrade)
- **Gemini 2.5 Flash Beleg-OCR:** Scannen Sie Papierbelege und Quittungen per CameraX in strukturierte Felder ein.
- **Verschlüsseltes Cloud-Backup:** Optionaler Google-Login und Cloud Firestore Synchronisation.
- **Geprüfte PDF-Spesenberichte:** Erstellen Sie professionelle PDF-Berichte für Geschäftsreisen.

## Datenschutzgarantie

| Garantie | Details |
| :--- | :--- |
| 100% Offline-Kern | Funktioniert im Flugzeug und ohne mobiles Roaming |
| Keine Werbung oder Tracker | Keine Drittanbieter-Werbenetzwerke oder Tracking |
| Optionales Cloud-Backup | Der Login ist streng optional; Daten bleiben lokal |
| CSV-Formelsicherheit | Schützt Zellen vor Injektionen bei Zeichen wie `=`, `+`, `-`, `@` |

## Aus dem Quellcode bauen

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

Lizenziert unter der [Apache License 2.0](LICENSE).
