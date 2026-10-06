# Lock

## Overview
Launcher role, allowlist enforcement, screen pinning, Do Not Disturb (SP2 lock spike first). Builds only what [docs/ux/README.md](../../../../../../../../../docs/ux/README.md) specifies
and [design/v1](../../../../../../../../../design/README.md) approves. Not started: scaffold only.

## Usage
`LockApi` in `Api.kt` (empty until the first screen lands).

## Key Components
`ui/` Compose screens · `state/` state holders · `platform/` Android adapters this feature owns. None yet.

## Data Handled
Allowlist and app ids from the settings store. No kid content.

## Dependencies
`shared/theme`, `shared/brain` (the only path to the brain, S-01 §2.4). No other feature's internals.

## Related ADRs
ADR-002 (Compose, Hilt), ADR-005 (deterministic brain), ADR-008 (design handoff).
