# Informativa sulla privacy — FXPouch

**Ultimo aggiornamento:** 27 dicembre 2026  
**Sviluppatore:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Indirizzo registrato:** 89 Queens Head Road, Birmingham, Regno Unito  
**ID pacchetto:** `com.northfield.fxpouch`

## 1. Memorizzazione locale offline
FXPouch è progettato per funzionare completamente offline. Tutti i viaggi, le buste di valuta, i tassi di cambio, i calcoli ATM e i registri delle spese sono memorizzati localmente sul dispositivo all'interno di un database Room cifrato e preferenze Jetpack DataStore.

## 2. Permessi utilizzati
- **Fotocamera (`android.permission.CAMERA`):** Utilizzata esclusivamente quando si apre lo scanner Pro per fotografare ricevute cartacee o scontrini ATM. Le immagini non vengono caricate a meno che non si attivi l'estrazione AI Gemini.
- **Internet (`android.permission.INTERNET`):** Utilizzato esclusivamente per la verifica degli acquisti Google Play, l'estrazione OCR Gemini 2.5 Flash opzionale e l'accesso Google / backup Cloud Firestore opzionale.

## 3. Account opzionale e sincronizzazione cloud
Non è necessario alcun account per utilizzare FXPouch. Se si sceglie di accedere con Google in **Impostazioni e Cloud Vault**, FXPouch utilizza Google Credential Manager e Firebase Authentication per archiviare il backup personale in Cloud Firestore.

## 4. Estrazione ricevute IA
Quando si richiede la scansione di una ricevuta come utente Pro, l'immagine o il testo vengono inviati a Firebase AI Logic (`gemini-2.5-flash`) esclusivamente per estrarre esercente, valuta, totale e commissioni.

## 5. Esportazione e cancellazione dei dati
È possibile esportare i dati in formato CSV, JSON o PDF in qualsiasi momento, oppure eliminare i record locali o richiedere la cancellazione del backup cloud contattando `maanindersinghsidhu@gmail.com`.

## 6. Contatti
Per richieste sulla privacy, contattare **Northfield Software LTD** all'indirizzo `maanindersinghsidhu@gmail.com`.
