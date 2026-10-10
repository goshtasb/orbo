# Kid device

## Overview
Amendment 003 / PRD v2 E1–E2 (ADR-019 Proposed): the device role (`parent_phone` | `kid_device`), the kid this device
belongs to, the parent PIN, the one-session-per-day model and the always-on entry. The lock itself is the HOME role
(`lock`) plus the guardian's block screen (`guardian`); the floating Orbo is `overlay`.

## Usage
`KidDeviceApi` in `Api.kt`: `enroll`, `disable`, `verifyPin`, `confirmParentPin`, `homeIntent`, `missingProtections`,
`isParentWindowOpen`. `OrboHomeActivity` asks `homeIntent` first; `MainActivity` shows `KidDeviceRoot` for the role.

## Key Components
`state/KidDeviceController` (role, PIN, day session) · `state/ParentPinHasher` (PBKDF2, salted) ·
`state/KidDeviceSetupViewModel` · `ui/` role choice, setup, PIN pad, parent panel · `platform/PinPrompt` + `ui/PinUnlockActivity`.

## Data Handled
Role, profile id, PIN hash + salt, active day session: all in the encrypted settings store (ADR-010). Never screen
content, questions or answers (Invariant 3).

## Dependencies
`lock` (`LockApi`), `guardian` (`GuardianApi`), `summary` (`SummaryApi`), `shared/profile`, `shared/theme`, `shared/orbo`.

## Related ADRs
ADR-019 (kid-device lock), ADR-010 (encrypted store), ADR-005 (deterministic brain).
