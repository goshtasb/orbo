# Summary

## Overview
P9 Session summary and the events-only session store. Built 2026-10-06: `SessionStore` on an encrypted DataStore
(ADR-010), 30-day retention, per-event parent feedback; `SummaryScreen` (time, step-ins, apps used, event cards
with Serious badge or [That was fine] / [Too strict] + Undo). "Orbo missed something?" is a no-op until Round 2.

## Usage
`SummaryApi` (Api.kt): `sessions()`, `lastSessionByProfile()`, `startSession`, `recordStepIn`, `addAppTime`,
`endSession`; public models `SessionRecord`, `StepInEvent`. P9 is hosted by MainActivity via `SummaryViewModel`.

## Key Components
`data/SessionStore.kt` (+ `SummariesSnapshot`), `data/SummaryModule.kt`, `state/SummaryViewModel.kt`,
`ui/SummaryScreen.kt`, `ui/SummaryCards.kt`, `ui/CategoryNames.kt`. Tests: `SessionStoreTest`, `SummaryScreenTest`.

## Data Handled
Session rows and step-in events: duration, app ids, per-app minutes, counts, categories, timestamps, and the
parent's feedback per event. Never screen text, questions, answers or URLs. Encrypted at rest; dropped after 30 days.

## Dependencies
`shared/theme`, `shared/brain` (the only path to the brain, S-01 §2.4). No other feature's internals.

## Related ADRs
ADR-002 (Compose, Hilt), ADR-005 (deterministic brain), ADR-008 (design handoff).
