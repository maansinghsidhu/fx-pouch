# Politique de Confidentialité — FXPouch

**Dernière mise à jour :** 27 décembre 2026  
**Développeur :** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Adresse enregistrée :** 89 Queens Head Road, Birmingham, Royaume-Uni  
**ID de Package :** `com.northfield.fxpouch`

## 1. Stockage Local Hors Ligne
FXPouch est conçu pour fonctionner entièrement hors ligne. Tous les voyages, enveloppes de devises, modifications de taux, calculs de distributeurs et livres de dépenses sont stockés localement sur votre appareil dans une base de données Room chiffrée et des préférences DataStore.

## 2. Autorisations Utilisées
- **Caméra (`android.permission.CAMERA`) :** Utilisée exclusivement lorsque vous ouvrez le scanner de reçus Pro pour photographier des tickets papier ou reçus DAB. Les images sont traitées à la demande et ne sont pas téléchargées, sauf si vous lancez l'extraction par IA Gemini.
- **Internet (`android.permission.INTERNET`) :** Utilisé strictement pour la vérification optionnelle de Google Play Billing, l'extraction optionnelle Gemini 2.5 Flash et la connexion Google / sauvegarde Cloud Firestore optionnelle.

## 3. Compte Optionnel & Synchronisation Cloud
Vous n'avez pas besoin de compte pour utiliser FXPouch. Si vous choisissez de vous connecter avec Google dans **Paramètres & Coffre Cloud**, FXPouch utilise Google Credential Manager et Firebase Authentication (locataire isolé `fx-pouch-gikgq`) pour authentifier votre compte et stocker votre sauvegarde sous `/users/{uid}` dans Cloud Firestore (`fx-pouch`). Aucun autre utilisateur ne peut lire ou écrire vos enregistrements.

## 4. Extraction de Reçus par IA
Lorsque vous appuyez explicitement sur **Capturer & Scanner le Reçu** ou **Extraire les Champs Structurés** en tant qu'utilisateur Pro, l'image ou le texte du reçu est envoyé à Firebase AI Logic (`gemini-2.5-flash`) uniquement pour extraire le commerçant, la devise, le total, les taxes/pourboires et les frais de distributeur. FXPouch n'utilise pas vos reçus pour la publicité ciblée.

## 5. Exportation, Conservation et Suppression des Données
Vous pouvez exporter vos données au format CSV, JSON ou PDF à tout moment, supprimer des voyages ou dépenses localement, ou vous déconnecter et demander la suppression de votre sauvegarde cloud en contactant `maanindersinghsidhu@gmail.com`.

## 6. Contact
Pour toute question relative à la confidentialité ou demande de suppression de données, contactez **Northfield Software LTD** à `maanindersinghsidhu@gmail.com`.
