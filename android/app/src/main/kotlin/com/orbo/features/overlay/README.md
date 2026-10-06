# Overlay

## Overview
K2 Floating Orbo over approved apps, K3 bubbles, K4 step-in / nudge rendering, X1 hold ring. Built 2026-10-06:
`OrboOverlayService` (TYPE_APPLICATION_OVERLAY window + special-use foreground service with the K6 notice),
drag/snap/clamp geometry, 2 s hold ring, step-in scrim with [OK] and auto-return bar, nudge bubble. The overlay
never reads the screen and never decides (S-01 §2.4). NOT yet run on a device: window behavior, touch
pass-through and the special-use FGS need the Pixel (SP2 session).

## Usage
`OverlayApi.start(context, profileId, sessionId, nickname, onTap, onHoldComplete)` / `stop(context)`;
`present(OrboPrompt.StepIn | Nudge)` / `dismiss()`; `OrboFloatingDock(...)` for hosts that draw Orbo in their own
window (K1). Prompts carry the brain's line verbatim.

## Key Components
`platform/OrboOverlayService.kt`, `platform/OverlayLifecycleOwner.kt`, `state/OverlayController.kt`,
`ui/OverlayRoot.kt`, `ui/FloatingOrbo.kt`, `ui/FloatingGeometry.kt`, `ui/HoldRing.kt`, `ui/StepInOverlay.kt`.
Tests: `FloatingGeometryTest` (start position, snapping, Y clamp, drag slop, hold progress, bubble side).

## Data Handled
None. The overlay draws Orbo and the brain's lines; it never reads the screen.

## Dependencies
`shared/theme`, `shared/brain` (the only path to the brain, S-01 §2.4). No other feature's internals.

## Related ADRs
ADR-002 (Compose, Hilt), ADR-005 (deterministic brain), ADR-008 (design handoff).
