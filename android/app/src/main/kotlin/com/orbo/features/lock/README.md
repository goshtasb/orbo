# Lock

## Overview
Launcher role, allowlist enforcement, screen pinning, Do Not Disturb (SP2 lock spike first). Built 2026-10-06:
K1 Kid home in `KidActivity` (immersive; greeting spoken for 4–7; hold-to-hear app names; labels for 8–12; icons
from the installed apps). NOT yet enforcing anything: opening an app leaves Orbo's screen until SP2 lands.

## Usage
`LockApi.kidModeIntent(context, profileId, sessionId)` → `KidActivity` (K1). Bound by `LockModule`.

## Key Components
`ui/KidActivity.kt`, `ui/KidHomeScreen.kt`, `state/KidHomeViewModel.kt`. Tests: `KidHomeScreenTest`.

## Data Handled
Allowlist and app ids from the settings store. No kid content.

## Dependencies
`shared/theme`, `shared/brain` (the only path to the brain, S-01 §2.4). No other feature's internals.

## Related ADRs
ADR-002 (Compose, Hilt), ADR-005 (deterministic brain), ADR-008 (design handoff).
