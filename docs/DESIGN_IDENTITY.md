# HydroDrop — Design Identity (`com.northfield.hydrodrop`)

## 1. Brand Archetype & Mood
- **Archetype:** *Precision Hydraulic Telemetry* — engineered for MEP plumbers, hydronic technicians, and estimators working in mechanical rooms, basements, and trenches.
- **Visual Metaphor:** Calibrated brass-and-steel pressure manifold meets digital sight-glass telemetry. Sharp technical grid cells, crisp hairline dividers (`1.dp`), high-contrast tabular numerals (`tnum`), and live hydraulic flow states that shift immediately from laminar teal to erosion crimson when pipe velocity crosses IPC/UPC limits (`5.0 ft/s` hot, `8.0 ft/s` cold).

## 2. Verified WCAG AA (`>= 4.5:1`) Color System
### Light Mode (`HydroLightColorScheme`)
- `background`: `#EAF3F8` (Cool Engineering Blueprint Paper)
- `surface`: `#F2F8FB` (Primary Surface)
- `surfaceContainerLow`: `#FFFFFF`
- `surfaceContainer`: `#E2EFF6`
- `surfaceContainerHigh`: `#D5E7F1`
- `onSurface`: `#0B1922` (Contrast > 15:1)
- `onSurfaceVariant`: `#354D5C` (Contrast ~7.9:1)
- `primary`: `#026BA8` (Precision Cobalt Blue; white text contrast 5.4:1, `#F2F8FB` contrast 5.0:1)
- `onPrimary`: `#FFFFFF`
- `primaryContainer`: `#CBE8FA`
- `onPrimaryContainer`: `#042C47`
- `secondary`: `#00796B` (Hydraulic Teal; white text contrast 5.1:1)
- `onSecondary`: `#FFFFFF`
- `secondaryContainer`: `#B8F2E8`
- `onSecondaryContainer`: `#002B25`
- `tertiary`: `#B45309` (Copper/Brass Warning Accent; white text contrast 5.0:1)
- `error`: `#B91C1C` (Velocity Erosion / Pressure Deficit; white text contrast 6.2:1)

### Dark Mode (`HydroDarkColorScheme`)
- `background`: `#071118`
- `surface`: `#0B1922` (Deep Manometer Slate)
- `surfaceContainerLow`: `#10222E`
- `surfaceContainer`: `#152B39`
- `surfaceContainerHigh`: `#1D3849`
- `onSurface`: `#EBF5FA` (Contrast > 14:1)
- `onSurfaceVariant`: `#9FC0D1` (Contrast ~8.1:1)
- `primary`: `#4FC3F7` (Luminous Telemetry Cyan; on `#0B1922` > 9:1)
- `onPrimary`: `#032436`
- `primaryContainer`: `#0A466B`
- `onPrimaryContainer`: `#CFEFFF`
- `secondary`: `#00BFA5` (High-Contrast Flow Teal; on `#0B1922` > 8:1)
- `onSecondary`: `#002923`
- `secondaryContainer`: `#004D42`
- `onSecondaryContainer`: `#B2F5EA`
- `tertiary`: `#FBBF24` (Copper/Amber Alert; on `#0B1922` > 10:1)
- `error`: `#F87171` (Erosion Velocity Alert; on `#0B1922` > 6.5:1)

## 3. Typography & Tabular Numerals
- **Display & Headings:** `Outfit` (`outfit_regular.ttf`, `outfit_semibold.ttf`, `outfit_bold.ttf`) — geometric precision with open apertures legible at a glance.
- **Telemetry & Matrix Numerals:** `Roboto Mono` (`roboto_mono_regular.ttf`, `roboto_mono_semibold.ttf`, `roboto_mono_bold.ttf`) with `fontFeatureSettings = "tnum"` on every PSI, GPM, FPS, WSFU, DFU, and nominal pipe size readout so values never jitter as counters step.
- **Font Scaling:** Tested up to `1.5x` `fontScale` with wrapping labels, flexible chip rows, and minimum `48.dp` touch targets.

## 4. Navigation Architecture: Matrix Grid Workbench
- **Top Telemetry Header (`statusBarsPadding()`):** Active job title chip, Free/Pro tier badge, quick Settings & Pro trigger.
- **Pinned 4-Cell Live KPI Matrix Strip:** Real-time `WSFU / DFU`, `Demand GPM`, `Velocity FPS` (with Safe/Erosion indicator), and `Residual PSI`.
- **4 Workbench Views:**
  1. **Fixtures (`Fixtures`)**: Tactile 2-column IPC/UPC fixture stepper grid + flush-tank/flush-valve selector + branch type (`Cold`, `Hot`, `DWV`) + supply/elevation/length controls.
  2. **Riser (`Riser`)**: Interactive multi-branch riser schematic `Canvas` with color-coded FPS velocity heat-bars and a touch-draggable Hazen-Williams head-loss curve scrubber across nominal pipe sizes (`1/2"` to `2"`).
  3. **Compare (`Compare`)**: PEX-A vs. PEX-B vs. Type L Copper vs. Type M Copper vs. CPVC comparison matrix + custom fitting/valve `Cv` presets + multi-building job history.
  4. **Takeoff (`Takeoff`)**: Pipe & fitting BOM summary, CSV/Text share & import, Pro PDF calculation sheet export, Firebase AI Logic (`gemini-2.5-flash`) plumbing sketch/spec extractor, and optional multi-tenant Cloud Sync.

## 5. Signature Motion, Haptics & Native Android Superpowers
- **Haptics:** `HapticFeedbackType.TextHandleMove` on fixture stepper increments and Hazen-Williams curve nominal-size scrub snapping; `HapticFeedbackType.LongPress` when velocity crosses the erosion threshold.
- **Motion:** `animateFloatAsState` spring transitions on riser heat-bar fill levels and `AnimatedContent` numeric transitions on primary KPI readouts.
- **Native Android Superpowers:**
  1. **Android Share Target (`ACTION_SEND` `text/plain` & `text/csv`)**: Accepts fixture lists pasted or shared directly from field notes apps and parses them straight into the active HydroDrop job.
  2. **Jetpack Glance Home Widget (`HydroDropWidget`)**: Instant field WSFU-to-pipe-diameter lookup widget displaying the active job's WSFU, peak GPM, and recommended PEX-A / Type L Copper diameter right on the home screen.
  3. **App Shortcuts (`shortcuts.xml`)**: Direct quick launch to Fixture Matrix or Riser Telemetry Canvas.
