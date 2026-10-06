# Guardian

## Overview
Accessibility observation of approved apps, brain decision per screen change, K4 Step-in / Nudge, fail closed
(docs/architecture/flows.md F2, F5). Built 2026-10-06 (M3 start): `GuardianAccessibilityService` feeds package +
visible text + address-bar URL, in memory, to `ScreenObserver`, which asks the brain, records events only, tells the
overlay what to show, and returns the kid to the last approved app after a step-in. Hand-off refuses to start while
the accessibility service or the overlay permission is missing; losing the service mid-session opens the parent
unlock (F1 screen itself is Round 2). Rules only until SP1 wires a `Detector`. NOT yet run on a device.

## Usage
`GuardianApi.start(profileId, sessionId, onProtectionLost)`, `stop()`, `missingProtections(context)`.

## Key Components
`state/ScreenObserver.kt` (decision loop, debounce, app time, return target) · `state/SnapshotExtractor.kt`
(bounded text walk, URL field detection) · `state/StepInPresenter.kt` · `state/GuardianController.kt` ·
`platform/GuardianAccessibilityService.kt` · `platform/ReturnToApp.kt` · `res/xml/accessibility_service_config.xml`.
Tests: `ScreenObserverTest`, `SnapshotExtractorTest`, `StepInPresenterTest`.

## Data Handled
Screen text, package name and URL in memory only, dropped after each decision (S-05 §3). Writes only action,
category, app id and per-app time to the session store. Never logs screen content.

## Dependencies
`shared/brain`, `shared/apps`, `overlay` (Api), `summary` (Api), `lock` (Api, kid home intent).

## Related ADRs
ADR-005 (deterministic brain), ADR-006 (proposed: stricter-only model later), ADR-010 (store).
