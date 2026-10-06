# Handoff

## Overview
H1 Start (hand-off, countdown) and X1 Exit; the persistent notice K6 (Round 2). Builds only what [docs/ux/README.md](../../../../../../../../../docs/ux/README.md) specifies
and [design/v1](../../../../../../../../../design/README.md) approves. Not started: scaffold only.

## Usage
`HandoffApi` in `Api.kt` (empty until the first screen lands).

## Key Components
`ui/` Compose screens · `state/` state holders · `platform/` Android adapters this feature owns. None yet.

## Data Handled
Parent authentication result (never stored by Orbo; system BiometricPrompt). Kid nickname for the greeting, read from the settings store.

## Dependencies
`shared/theme`, `shared/brain` (the only path to the brain, S-01 §2.4). No other feature's internals.

## Related ADRs
ADR-002 (Compose, Hilt), ADR-005 (deterministic brain), ADR-008 (design handoff).
