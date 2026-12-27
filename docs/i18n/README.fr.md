# HydroDrop — Perte de charge des tuyaux & dimensionneur DFU/WSFU

**HydroDrop** (`com.northfield.hydrodrop`) est un établi hydraulique commercial Android fonctionnant hors ligne, conçu pour les plombiers, les ingénieurs hydroniques et les estimateurs MEP.

## Capacités principales
- **Matrice de grille IPC/UPC WSFU & DFU** : Comptabilisez les appareils à réservoir et robinet de chasse avec conversion de demande de la curva de Hunter en direct (`GPM`), dimensionnement des antennes eau froide/chaude/DWV et ajustements d'élévation statique.
- **Canevas de télémétrie de colonnes Hazen-Williams** : Schéma interactif de colonnes multi-branches avec barres thermiques de vitesse FPS codées par couleur (limites de `5 ft/s` chaud, `8 ft/s` froid) et épurateur de courbe de perte de charge de diamètre nominal tactile sur PEX-A, PEX-B, Cuivre Type L/M et CPVC.
- **Métré & Share Target** : Acceptez les notes d'appareils CSV/texte directement via Android Share Sheet, exportez des métrés CSV sécurisés pour les formules et consultez la correspondance WSFU vers tuyau en direct via le widget d'écran d'accueil Jetpack Glance.
- **Suite Pro** : Play Billing v8 (`monthly`, `yearly`, `lifetime`), Firebase AI Logic (`gemini-2.5-flash`) extracteur de croquis et de feuilles de spécifications de plomberie, fiches de calcul PDF de marque prêtes pour l'inspecteur, matrice complète de comparaison des matériaux, préréglages de `Cv` de vannes personnalisés et sauvegarde facultative Cloud Firestore multi-locataire.
