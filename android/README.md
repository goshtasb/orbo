# Android app (`android/app`)

## Overview
The Android shell around the shared brain (S-01 §1): Jetpack Compose + Hilt (ADR-002), min SDK 29, one activity,
seven vertical feature slices under `features/` and shared infrastructure under `shared/`. The brain decides;
this module observes the phone and acts. State 2026-10-06 (step 4): P8, H1, K1, K2, K3, K4, X1, P9 built with unit + Robolectric tests; K2's window service,
K3's recognizer and X1 from the overlay are NOT yet run on a device. No lock enforcement yet (SP2). K4 has no
trigger until the accessibility observer (M3).

## Layout
```
android/app/src/main/kotlin/com/orbo/
  OrboApplication.kt  MainActivity.kt
  features/{handoff,lock,overlay,ask,guardian,summary,setup}/   Api.kt + README.md each (S-01 §2)
  shared/theme/   Color, Type, Dimens, Theme — adapted from design/v1/android (ADR-008)
  shared/brain/   BrainModule: the only binding to :brain (S-01 §2.4)
android/app/src/main/res/values/strings.xml           approved copy only (see header comment)
android/app/src/debug/res/values/strings_pending_review.xml   debug-only until copy review
android/app/third-party-licenses/                     OFL texts for the bundled fonts
```

## Commands
```
export JAVA_HOME=…/openjdk@17 ANDROID_HOME=…   # docs/onboarding/dev-setup.md
./gradlew :android:app:assembleDebug          # debug APK
./gradlew :android:app:testDebugUnitTest      # JVM unit tests (BrainBindingTest)
```
CI: `.github/workflows/android.yml` runs both on every PR.

## Rules this module enforces mechanically
- **App id = brain launcher id (R7):** `BrainBindingTest` fails if `applicationId` and
  `brain-lab/data/apps.yaml` `orbo_launcher` drift apart.
- **Pending copy cannot ship:** strings marked "pending copy review" exist only in the `debug` source set;
  a release build that references one fails to compile.
- **Orbo lines never duplicated (Invariant 1):** no spoken step-in / nudge / sensitive / fallback line is in
  `strings.xml`; they arrive inside brain `Decision`, `Route` and `AnswerCheck` values.
- `allowBackup="false"` (S-06 §5); no permissions declared until a feature needs one (S-06 §1).

## Dependencies (S-06 §6: license and maintenance checked 2026-10-06)
| Dependency | Version | License | Why / notes |
| --- | --- | --- | --- |
| Android Gradle Plugin | 8.13.2 | Apache 2.0 | Latest 8.x; needs Gradle 8.13. **Follow-up:** move to AGP 9.x + compileSdk 37 so Hilt 2.59+, Compose 1.12+, lifecycle 2.11+, core 1.19+ become available (own PR, build verified) |
| Kotlin + Compose compiler | 2.2.21 | Apache 2.0 | Compose 1.11 needs stdlib ≥ 2.1.20; KGP 2.2 supports Gradle ≤ 8.14 |
| KSP | 2.2.21-2.0.5 | Apache 2.0 | Hilt annotation processing |
| Hilt (Dagger) | 2.58 | Apache 2.0 | DI (ADR-002). 2.59+ Gradle plugin requires AGP 9.0 (checked by trying 2.60.1 → 2.58) |
| Compose BOM | 2026.06.01 (ui 1.11.4, material3 1.4.0) | Apache 2.0 | UI. Compose 1.12 (BOM 2026.08.00+) needs AGP 9.1 + compileSdk 37 (AAR metadata) |
| activity-compose | 1.13.0 | Apache 2.0 | minCompileSdk 36 → compileSdk 36 |
| core-ktx | 1.18.0 | Apache 2.0 | 1.19.x needs AGP 9.1 |
| lifecycle runtime/viewmodel-compose | 2.10.0 | Apache 2.0 | State holders. 2.11.0 needs AGP 9.1 + compileSdk 37 |
| hilt-navigation-compose | 1.3.0 | Apache 2.0 | 1.4.0 needs AGP 9.1 |
| JUnit | 4.13.2 | EPL 1.0 | Unit tests (test scope only) |
| DataStore 1.2.1, kotlinx-serialization 1.11.0 | | Apache 2.0 | Encrypted stores (ADR-010) |
| biometric 1.1.0 | | Apache 2.0 | Parent unlock (S-06 §2) |
| material-icons-extended 1.7.8 | | Apache 2.0 | Material icons (design asks for Symbols Rounded; closest Compose set) |
| Robolectric 4.17, androidx.test core 1.7.0, coroutines-test 1.11.0 | | MIT / Apache 2.0 | Unit + Compose tests on the JVM (test scope only) |
| Figtree, Fredoka fonts | google/fonts `main` | SIL OFL 1.1 (`third-party-licenses/`) | Approved type (design/v1/README.md) |

No analytics, ads, attribution or crash SDK (S-05 §3). No network dependency yet (S-06 §4 comes with `shared/relay`).

## Data Handled
None yet. Each feature README declares its own as it is built (S-03 §3).

## Related ADRs
ADR-002, ADR-005, ADR-008. R7 (app id) open.
