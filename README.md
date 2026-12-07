# Markov

A minimal, all-in-one Android toolbox — one calm shell for the small utilities a
power user reaches for. The visual world is **The Shadow Board**: a foam drawer
where every tool rests in its own cutout, lit from above, with one safety-orange
accent reserved for the active pocket.

## Build & verify (GitHub Actions only)

Per the project's hard rule, **no Gradle/Java runs locally**. Every compile happens
in GitHub Actions and you verify the artifact by hand.

1. Commit and push this branch (the remote is already `NullDonut/markov`).
2. Open the repo → **Actions → Android CI**. The workflow also runs on pull
   requests and can be started with **Run workflow**.
3. When the job finishes green, download the **markov-debug-apk** artifact.
4. Install it on a device/emulator (`adb install markov-debug.apk`) and verify.

The pipeline (`.github/workflows/android.yml`): JDK 17 → Gradle 8.7 →
Android SDK (platform 34, build-tools 34.0.0) → `gradle :app:assembleDebug` →
uploads the debug APK.

## Stack

- Kotlin 1.9.24 + Jetpack Compose (Material 3), AGP 8.5.2, compileSdk 34, minSdk 24.
- No navigation library, no image/camera-preview library yet: a small in-app
  state machine handles screens and honours system Back. QR generation uses the
  pure-Java ZXing `core` artifact.
- Dynamic Color is intentionally off so the committed Shadow Board palette
  survives; light and dark schemes share the brand.

## Tools

**Built**

- Calculator (offline expression parser)
- Units (length, mass, data, volume, temperature)
- Text tools (count, case, reverse, trim, copy)
- Clipboard (read/write)
- Notes (persisted on device)
- Make QR (ZXing)
- Colour picker (RGB + hex copy)
- Ruler (cm + inches, calibratable)
- Protractor (drag to measure)
- Level (accelerometer bubble)
- Compass (magnetometer heading)
- Sensors (live readout for every sensor)
- Sound (approximate dBFS)
- Torch (camera flash)
- Device info (build, battery, screen, network)
- Files (inspect any chosen file via the system picker)

**Empty pockets (planned)** — shown as dim cutouts that open an honest
"not built yet" screen:

- Scan code (CameraX + ZXing decode)
- Magnifier (CameraX loupe)

## Design notes

- Signature move: inset foam pockets with a single raking top-light; the active
  pocket lifts on its shadow and glows in the accent.
- Typography uses the Material type scale; labels carry light tracking. Touch
  targets stay at/above 48 dp.
- The finish review and `DESIGN.md` are produced after the first green build plus
  your on-device screenshots, since this sandbox has no emulator.

## Layout

```
app/src/main/java/com/markov/toolbox/
  MainActivity.kt            activity, screen state, Back handling
  ToolRegistry.kt            tool catalog + categories
  home/HomeScreen.kt         the shadow board home
  ui/ShadowBoard.kt          pocket + top-light components
  ui/ToolScaffold.kt         shared tool chrome
  ui/theme/                  colour, type, theme
  tools/                     one file per tool group
.github/workflows/android.yml
PRODUCT.md                   product truth (Impeccable)
.impeccable/surfaces/        direction contract for the home surface
```