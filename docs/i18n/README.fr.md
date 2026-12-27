# FXPouch — Portefeuille Multidevise et Grand Livre avec Enveloppes Espèces et Carte

**FXPouch** (`com.northfield.fxpouch`) est une application de budget de voyage et grand livre de change hors ligne pour Android, développée avec Kotlin et Jetpack Compose. Elle sépare les enveloppes d'espèces des cartes, amortit les frais fixes et en pourcentage des distributeurs (DAB) dans le taux de change réel, et expose les marges cachées de Conversion Dynamique de Devise (DCC) dans les aéroports et distributeurs.

## Fonctionnalités Principales

### Gratuit & Illimité (100% Hors Ligne, Sans Publicité, Sans Compte Obligatoire)
- **Voyages et Enveloppes Multidevises Illimités :** Gérez des enveloppes d'espèces et de cartes dans plus de 20 devises.
- **Amortissement des Frais DAB :** Intégrez les frais fixes et taux bancaires des distributeurs directement dans le taux de change effectif.
- **Cadran DCC en Direct :** Comparez les offres des terminaux avec le taux interbancaire pour repérer les marges cachées avant de payer.
- **Allocation Quotidienne en Fuseau :** Calculez vos budgets locaux journaliers et jours restants dans votre fuseau de destination.
- **Superpouvoirs Android Natifs :** Widget d'écran d'accueil pour l'allocation quotidienne + Vignette Paramètres Rapides (**Journal FX**) + Raccourcis.
- **Portabilité CSV & JSON :** Exportez des grands livres CSV et des sauvegardes JSON à tout moment.

## FXPouch Pro (Mise à Niveau Optionnelle)
- **OCR de Reçus Gemini 2.5 Flash :** Scannez des reçus papier et tickets DAB via CameraX pour extraire les champs structurés.
- **Sauvegarde Cloud Chiffrée :** Connexion Google optionnelle et synchronisation Cloud Firestore.
- **Rapports d'Audit PDF :** Générez des rapports PDF professionnels pour vos voyages d'affaires.

## Garantie de Confidentialité

| Garantie | Détails |
| :--- | :--- |
| Cœur 100% Hors Ligne | Fonctionne en avion et sans itinérance mobile |
| Zéro Publicité ni Traqueur | Aucun réseau publicitaire tiers ni suivi comportemental |
| Sauvegarde Cloud Optionnelle | La connexion est strictement optionnelle ; les données restent locales |
| Sécurité des Formules CSV | Protège contre les injections sur les cellules débutant par `=`, `+`, `-`, `@` |

## Compiler depuis le Code Source

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

Distribué sous [Licence Apache 2.0](LICENSE).
