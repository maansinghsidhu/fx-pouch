# FXPouch — Gestione budget di viaggio multivaluta e registro spese FX

**FXPouch** (`com.northfield.fxpouch`) è un'applicazione Android offline per la gestione del budget di viaggio e dei tassi di cambio esteri, sviluppata con Kotlin e Jetpack Compose. Separa i contanti fisici dalle buste per carte, ammortizza le commissioni ATM e individua i ricarichi nascosti della Conversione Valuta Dinamica (DCC).

## Caratteristiche principali

### Versione gratuita (100% offline, zero annunci, nessun login obbligatorio)
- **Viaggi e buste illimitate:** Tieni traccia di contanti e buste per carte in oltre 20 valute.
- **Ammortamento commissioni ATM:** Incorpora le commissioni fisse e percentuali direttamente nel tasso di cambio effettivo della tua busta.
- **Quadrante DCC in tempo reale:** Confronta l'offerta in valuta d'origine di un terminale con il tasso medio di mercato per evitare spread nascosti.
- **Autonomia giornaliera:** Calcola le indennità locali e i giorni di autonomia nel fuso orario di destinazione.
- **Superpoteri nativi Android:** Widget Glance per la schermata iniziale + Tile Impostazioni rapide + Collegamenti app.
- **Esportazione CSV e JSON:** Esporta registri CSV e backup JSON in qualsiasi momento.

### FXPouch Pro (Aggiornamento opzionale)
- **OCR ricevute con Gemini 2.5 Flash:** Scansiona ricevute e scontrini ATM tramite CameraX convertendoli in dati strutturati.
- **Sincronizzazione cloud cifrata:** Backup opzionale su Cloud Firestore con autenticazione Google.
- **Rapporti PDF con marchio:** Genera report di audit professionali per rimborsi aziendali.

## Garanzia sulla privacy
Funziona completamente offline senza roaming dati. Nessun tracciamento comportamentale; la sincronizzazione cloud è facoltativa.
