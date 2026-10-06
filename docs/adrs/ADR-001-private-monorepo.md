# ADR-001: Private monorepo, separate from openCouncil

## Status
Accepted (2026-10-06)

## Context
Orbo Kids started as the "charm" in the public, MIT-licensed openCouncil repo. The kids product is proprietary.

## Decision
Orbo lives in its own private monorepo (`orbo`): `brain/`, `android/`, `ios/`, `relay/`, `brain-lab/`,
`standards/`, `docs/`. Nothing from Orbo Kids is committed to openCouncil.

## Consequences
One place for the shared brain, both apps and the relay; one standards gate and CI. The adult charm work stays
parked on openCouncil's `feat/charm-bridge` branch.

## Alternatives Considered
Branch of openCouncil: rejected, public license. Separate repos per platform: rejected, the brain must be shared.
