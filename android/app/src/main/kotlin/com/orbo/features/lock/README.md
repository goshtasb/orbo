# Lock

## Overview
Launcher role, allowlist enforcement, screen pinning, Do Not Disturb (SP2). Built 2026-10-06: K1 Kid home in
`KidActivity`; SP2 prep: `OrboHomeActivity` as the HOME-role entry (forwards to kid home while a session is active,
to the parent app otherwise, so the phone is never without a launcher), `LockController` (DND priority filter +
`startLockTask` while the session runs; released before the parent unlock and restored if the unlock is cancelled),
`KidModeState`. Hand-off refuses to start while `home_role` or `dnd_access` is missing. NOT yet run on a device:
the lock-escape script (docs/quality/lock-escape-script.md) is the SP2 gate.

Restoring the dev phone's launcher after a session: Orbo cannot hand the role back by code; the exit flow (M2) opens
Settings → Default apps → Home. Over adb: `adb shell cmd package set-home-activity <previous component>` (record it
first with `adb shell cmd role get-role-holders android.app.role.HOME`).

## Usage
`LockApi.kidModeIntent(context, profileId, sessionId, nickname)` → `KidActivity`; `LockApi.missingProtections()`.

## Key Components
`ui/KidActivity.kt`, `ui/KidHomeScreen.kt`, `ui/OrboHomeActivity.kt`, `state/KidHomeViewModel.kt`,
`state/KidModeState.kt`, `platform/LockController.kt`. Tests: `KidHomeScreenTest`, `KidModeStateTest`.

## Data Handled
Allowlist and app ids from the settings store. No kid content.

## Dependencies
`shared/theme`, `shared/brain` (the only path to the brain, S-01 §2.4). No other feature's internals.

## Related ADRs
ADR-002 (Compose, Hilt), ADR-005 (deterministic brain), ADR-008 (design handoff).
