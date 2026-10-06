# Handoff

## Overview
H1 Start (hand-off, countdown) and X1 Exit; the persistent notice K6 (Round 2). Built 2026-10-06: P8 Parent home
(kid cards, Summaries tab, Quick Settings offer; Settings tab empty until P10 is designed) and H1 (system unlock →
3-2-1 countdown → kid mode). X1 lands with the overlay. Builds only what docs/ux and design/v1 approve.

## Usage
`HandoffApi` (X1 entry, wired with the overlay). MainActivity hosts `ParentHomeScreen` + `CountdownScreen` and
drives `HandoffViewModel.handOff(activity, profile)`; events `StartKidMode` / `Refused(reason)`.

## Key Components
`ui/ParentHomeScreen.kt`, `ui/KidCard.kt`, `ui/SummariesTab.kt` (P8) · `ui/CountdownScreen.kt` (H1) ·
`state/ParentHomeViewModel.kt` (profiles + last sessions) · `state/HandoffViewModel.kt` (unlock → consent check →
open session → countdown) · `platform/ParentUnlock.kt` (BiometricPrompt, BIOMETRIC_STRONG or DEVICE_CREDENTIAL).
Tests: `HandoffViewModelTest` (refusals, countdown, session), `ParentHomeScreenTest`.

## Data Handled
Parent authentication result (never stored by Orbo; system BiometricPrompt). Kid nickname for the greeting, read from the settings store.

## Dependencies
`shared/theme`, `shared/brain` (the only path to the brain, S-01 §2.4). No other feature's internals.

## Related ADRs
ADR-002 (Compose, Hilt), ADR-005 (deterministic brain), ADR-008 (design handoff).
