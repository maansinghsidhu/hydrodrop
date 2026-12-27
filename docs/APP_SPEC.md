# HydroDrop (`hydrodrop`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #31 of 150 (Wave 2 · Position #1/30)
- **Package ID:** `com.northfield.hydrodrop`
- **Google Play Title (`<= 30` chars):** `HydroDrop: Pipe & DFU Sizer`
- **Cluster & Pillar:** `A1` — MEP Trades: Electrical, HVAC, Plumbing, Refrigeration & Solar Installers (Pillar A — Field Trade & Solo-Business Estimators/Inspectors)
- **Research Rubric Score:** **90/100**
- **Firebase Blaze Project:** `fleet-03-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `hydrodrop-ojrkl`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `hydrodrop`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hydrodrop`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Offline PEX & copper friction-loss, velocity check, and DFU/WSFU plumbing sizer
- **Competitor Gap Verified:** Play Store plumbing apps focus mostly on drain slope and 45-degree rolling offsets, while true Hazen-Williams pipe friction-loss and WSFU/DFU sizing are buried in desktop-style hydraulic suites (like PIPEsuite) with steep learning curves and poor mobile touch ergonomics.
- **Primary ASO Keyword:** `pipe friction loss calculator`
- **Secondary ASO Keywords:** `plumbing fixture unit calculator`, `pex pipe size calculator`, `water pressure drop app`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Matrix Grid Workbench**
- **Design Archetype:** Precision Hydraulic Telemetry
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F2F8FB` · Dark Surface: `#0B1922`
  - Primary Accent: `#0277BD` · Secondary Accent: `#00BFA5`
- **Typography Pairing:** Outfit (Headers) + Roboto Mono (PSI/GPM/FPS Matrix) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive multi-branch riser schematic canvas displaying color-coded FPS velocity heat-bars and a Hazen-Williams head-loss curve scrubber across pipe nominal sizes.
- **Native Android Superpower:** Android Share Target (accept CSV/text fixture lists from job notes) + Glance Home Widget for instant WSFU-to-pipe-diameter field lookup
- **Permissions Policy:** None (zero sensitive runtime permissions; use zero-permission Android Photo Picker where image import is needed)

## 3. Core Pure-Kotlin Domain Engine
Deterministic IPC/UPC Water Supply Fixture Unit (WSFU) and Drainage Fixture Unit (DFU) demand converter (Hunter's curve lookup for flush-tank vs. flush-valve) coupled with Hazen-Williams friction-loss solver (h_f = 10.67 * L * Q^1.852 / (C^1.852 * d^4.87)) across PEX-A, PEX-B, Type L/M Copper, and CPVC with velocity limits (5 ft/s hot, 8 ft/s cold) and static elevation pressure gain/loss.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline WSFU/DFU fixture-unit counter and PEX/Copper pipe friction-loss calculator with zero login or ads
- Interactive branch-riser schematic canvas with live FPS velocity erosion warnings and residual PSI readout
- Full single-building hot/cold & DWV branch schedule stored locally offline
- One-tap text & CSV pipe-and-fitting takeoff summary share

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`hydrodrop_pro_monthly`): `$4.99/mo`
  - Annual Subscription (`hydrodrop_pro_yearly`): `$29.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`hydrodrop_pro_lifetime`): `$59.99`
- **Pro Features:**
- Firebase AI Logic (gemini-2.5-flash) plumbing sketch/spec-sheet fixture extractor and pressure-drop audit
- Cloud Firestore multi-device job backup & master-plumber sync via Firebase Auth
- Branded inspector-ready PDF hydraulic calculation sheet with riser loss breakdown
- Unlimited multi-building job history, PEX-A vs. Copper comparison matrix, and custom valve/fitting Cv presets
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Structured JSON fixture-takeoff & isometric sketch parser via Firebase AI Logic (gemini-2.5-flash): import a plumber's notepad sketch or spec PDF page via Photo/Document Picker to auto-tally fixtures, branch lengths, and fitting equivalent-length allowances.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`plumbing_jobs`, `riser_branches`, `pipe_presets`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `backend-resilience`
- `android-qa-testing`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-dfu-fixture-matrix-tally.yaml`
- `.maestro/02-pex-copper-friction-loss.yaml`
- `.maestro/03-takeoff-csv-share.yaml`
