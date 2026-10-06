# Setup

## Overview
P1–P7 setup: consent, kid profiles, allowlist, browser mode, permissions walkthrough (Round 2 design). Builds only what [docs/ux/README.md](../../../../../../../../../docs/ux/README.md) specifies
and [design/v1](../../../../../../../../../design/README.md) approves. Not started: scaffold only.

## Usage
`SetupApi` in `Api.kt` (empty until the first screen lands).

## Key Components
`ui/` Compose screens · `state/` state holders · `platform/` Android adapters this feature owns. None yet.

## Data Handled
Consent record, nickname (≤ 20 chars), age band, allowlist, cloud-help flag; encrypted settings store (S-06 §5).

## Dependencies
`shared/theme`, `shared/brain` (the only path to the brain, S-01 §2.4). No other feature's internals.

## Related ADRs
ADR-002 (Compose, Hilt), ADR-005 (deterministic brain), ADR-008 (design handoff).
