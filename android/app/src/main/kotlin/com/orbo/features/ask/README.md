# Ask

## Overview
K3 Ask Orbo: tap-to-talk, routing through the brain's AskGate, speaking the checked answer. Built 2026-10-06:
`AskTurn` (listen → sensitive? scripted line + parent flag → route → speak), Android on-device recognizer as the
baseline listener, K3 bubble (mic + bars, dots, caption or volume + bars). No local model (SP1) and no relay yet:
every non-sensitive question ends in the scripted fallback line. "Where do I tap?" pointing waits for the vision model.

## Usage
`AskApi.ask(profileId, sessionId)` runs one turn; `AskApi.phase` drives Orbo's state; `AskOrboBubble(phase)` and
`orboStateForAsk(phase)` for in-window hosts (K1).

## Key Components
`state/AskTurn.kt`, `state/AskCoordinator.kt`, `state/SpeechListener.kt`, `platform/AndroidSpeechListener.kt`,
`ui/AskBubble.kt`, `AskModule.kt`. Tests: `AskTurnTest` (sensitive → scripted + flag; ordinary → fallback, no flag;
nothing heard → scripted line, caption while speaking, Idle after).

## Data Handled
Microphone audio and the transcript in memory only, dropped after the answer (S-05 §3). Question text leaves the phone only through the relay when cloud help is on (S-05 §4). Nothing stored.

## Dependencies
`shared/theme`, `shared/brain` (the only path to the brain, S-01 §2.4). No other feature's internals.

## Related ADRs
ADR-002 (Compose, Hilt), ADR-005 (deterministic brain), ADR-008 (design handoff).
