# Ask

## Overview
K3 Ask Orbo: tap-to-talk, routing through the brain's AskGate, speaking the checked answer. Builds only what [docs/ux/README.md](../../../../../../../../../docs/ux/README.md) specifies
and [design/v1](../../../../../../../../../design/README.md) approves. Not started: scaffold only.

## Usage
`AskApi` in `Api.kt` (empty until the first screen lands).

## Key Components
`ui/` Compose screens · `state/` state holders · `platform/` Android adapters this feature owns. None yet.

## Data Handled
Microphone audio and the transcript in memory only, dropped after the answer (S-05 §3). Question text leaves the phone only through the relay when cloud help is on (S-05 §4). Nothing stored.

## Dependencies
`shared/theme`, `shared/brain` (the only path to the brain, S-01 §2.4). No other feature's internals.

## Related ADRs
ADR-002 (Compose, Hilt), ADR-005 (deterministic brain), ADR-008 (design handoff).
