# Guardian

## Overview
Accessibility observation of approved apps, brain decision per screen change, K4 Step-in / Nudge, fail closed.
Built 2026-10-06: `StepInPresenter` (Decision → `OrboPrompt` with the verbatim line, caption for 8–12, auto-return
≈ line length; records action/category/app id only). The accessibility observer and return-to-app are M3.

## Usage
`GuardianApi` in `Api.kt` (empty until the first screen lands).

## Key Components
`state/StepInPresenter.kt`. Tests: `StepInPresenterTest` (verbatim line, caption by band, allow renders nothing).

## Data Handled
Screen text, package name and URL in memory only, dropped after each decision (S-05 §3). Writes only action, category and app id to the session store.

## Dependencies
`shared/theme`, `shared/brain` (the only path to the brain, S-01 §2.4). No other feature's internals.

## Related ADRs
ADR-002 (Compose, Hilt), ADR-005 (deterministic brain), ADR-008 (design handoff).
