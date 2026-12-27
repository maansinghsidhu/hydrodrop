# Privacy Policy — HydroDrop

**Effective Date:** December 27, 2026  
**Developer:** Northfield Software LTD (Maani Singh)  
**Address:** 89 Queens Head Road, Birmingham, UK  
**Contact Email:** maanindersinghsidhu@gmail.com  
**Online Policy:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hydrodrop

## 1. Offline-First Architecture
HydroDrop performs all IPC/UPC WSFU/DFU demand conversions, Hazen-Williams pipe friction-loss calculations, CSV/PDF exports, and local Room database storage directly on your device with zero mandatory sign-in and zero third-party ad SDKs.

## 2. Optional Cloud Sync & AI Features (Pro)
- **Google Sign-In & Cloud Firestore:** If you optionally sign in via Google Credential Manager, HydroDrop stores your saved hydraulic jobs in an isolated tenant database (`hydrodrop`) scoped exclusively to your user ID (`/users/{uid}/...`).
- **AI Sketch & Spec Extractor:** When you choose to analyze a notepad sketch or spec note with Firebase AI Logic (`gemini-2.5-flash`), only the image/text you select for that request is transmitted over TLS to generate structured fixture counts.
- **Google Play Billing:** Subscription and lifetime purchases are processed securely by Google Play. HydroDrop does not collect or store payment card numbers.

## 3. Permissions & Data Deletion
HydroDrop requests zero sensitive runtime permissions (such as camera, contacts, or location) and uses the privacy-preserving Android Photo Picker for optional sketch imports. You can delete local jobs inside the app at any time or request cloud account deletion by emailing `maanindersinghsidhu@gmail.com`.
