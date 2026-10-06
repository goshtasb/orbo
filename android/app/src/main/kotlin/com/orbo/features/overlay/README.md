# Overlay

## Overview
K2 Floating Orbo over approved apps and the Orbo character animation states. Builds only what [docs/ux/README.md](../../../../../../../../../docs/ux/README.md) specifies
and [design/v1](../../../../../../../../../design/README.md) approves. Not started: scaffold only.

## Usage
`OverlayApi` in `Api.kt` (empty until the first screen lands).

## Key Components
`ui/` Compose screens · `state/` state holders · `platform/` Android adapters this feature owns. None yet.

## Data Handled
None. The overlay draws Orbo; it never reads the screen.

## Dependencies
`shared/theme`, `shared/brain` (the only path to the brain, S-01 §2.4). No other feature's internals.

## Related ADRs
ADR-002 (Compose, Hilt), ADR-005 (deterministic brain), ADR-008 (design handoff).
