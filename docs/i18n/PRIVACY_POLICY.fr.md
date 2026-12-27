# Politique de confidentialité — HydroDrop

**Date d'entrée en vigueur :** 27 décembre 2026  
**Développeur :** Northfield Software LTD (Maani Singh)  
**Adresse :** 89 Queens Head Road, Birmingham, Royaume-Uni  
**E-mail de contact :** maanindersinghsidhu@gmail.com  
**Politique en ligne :** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hydrodrop

## 1. Architecture hors ligne
HydroDrop effectue toutes les conversions de demande IPC/UPC WSFU/DFU, calculs de perte de charge Hazen-Williams, exportations CSV/PDF et stockage de base de données locale Room directement sur votre appareil, sans connexion obligatoire et sans SDK publicitaire tiers.

## 2. Synchronisation cloud facultative & fonctionnalités IA (Pro)
- **Google Sign-In & Cloud Firestore :** Si vous vous connectez facultativement via Google Credential Manager, HydroDrop stocke vos projets hydrauliques enregistrés dans une base de données de locataire isolée (`hydrodrop`) rattachée exclusivement à votre ID utilisateur (`/users/{uid}/...`).
- **Extracteur de croquis & spécifications par IA :** Lorsque vous choisissez d'analyser un croquis de carnet ou une note de spécification avec Firebase AI Logic (`gemini-2.5-flash`), seule l'image/le texte que vous sélectionnez pour cette requête est transmis via TLS pour générer des comptages d'appareils structurés.
- **Google Play Billing :** Les abonnements et achats à vie sont traités en toute sécurité par Google Play. HydroDrop ne collecte ni ne stocke de numéros de carte de paiement.

## 3. Autorisations & Suppression des données
HydroDrop ne demande aucune autorisation d'exécution sensible (telle que l'appareil photo, les contacts ou la localisation) et utilise le sélecteur de photos Android respectueux de la vie privée pour les importations facultatives de croquis. Vous pouvez supprimer des projets locaux dans l'application à tout moment ou demander la suppression de votre compte cloud en envoyant un e-mail à `maanindersinghsidhu@gmail.com`.
