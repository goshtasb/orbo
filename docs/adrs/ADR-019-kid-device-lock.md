# ADR-019: Kid-device lock on a normal install — HOME role + accessibility block + device admin + tamper watchdog

## Status
Proposed (2026-10-10), with work order K1 (`feat/kid-device-mode`). Parts marked K3 land with `feat/pin-tamper`.
Direction: Amendment 003 §3, PRD v2 E2.

## Context
PRD v2 makes the kid's own Android device the primary product. Hand-off mode locked the parent's phone with screen
pinning, which needs the parent's tap on every start and, on One UI 4.1, did not ask for a credential at the unpin
gesture (S10+ session 2). A kid's device needs protection that is on from boot, survives the kid's attempts, and
needs no parent action, without a factory reset or device-owner provisioning ("Max lock" is out for now).

## Decision
1. **HOME role.** Orbo is the launcher; `OrboHomeActivity` resumes the kid-device home at boot and on every Home
   press. The kid home shows only approved apps.
2. **Block screen through the guardian.** Every foreground change reaches the accessibility observer; an app or site
   outside the allowlist is the brain's `app_not_allowed` / `site_not_allowed` decision (deterministic, fail closed) and
   the K4 step-in returns the kid home through the kid-mode task root. No separate blocklist exists (Invariant 1).
3. **No screen pinning, no DND** in this role. Pinning stays hand-off mode's lock.
4. **Parent PIN** (PRD v2 S1.4): 4–6 digits, PBKDF2-SHA256 with a random salt, stored only in the Keystore-backed
   settings store; a successful entry opens a two-minute parent window held in memory. **K3:** lockout after 5 tries,
   and the PIN gates Settings, stores, uninstall and the protection toggles by blocking those screens.
5. **Device admin (K3).** `DeviceAdminReceiver` so uninstall requires deactivation, which the accessibility block keeps
   behind the PIN.
6. **Tamper watchdog (K3).** Lost accessibility, admin removed, force-stop detected on restart → "Orbo needs a
   grown-up" lock (line from `orbo_lines.yaml`) and, when paired (ADR-020), an alert.
7. **Day model.** One summary session per calendar day per kid device; step-ins and app time keep flowing into the
   existing events-only store, so P9 and later the parent app read one record type.

## Consequences
- Setup must grant the HOME role, the accessibility service and the overlay permission; K1's checklist enforces it.
- Block latency is the accessibility event path (budget ≤ 1 s, PRD S2.2); measured on the S10+ in K1, not assumed.
- Known limits (documented for parents): safe-mode boot and a factory reset bypass a normal install; Orbo detects the
  gap at the next normal boot and alerts. A device-owner mode would close them and stays a later option.
- Hand-off mode is untouched except that the parent credential is chosen by role (`RoleAwareParentUnlock`).

## Alternatives considered
Device owner (needs a reset or ADB provisioning); screen pinning (parent tap per start, OEM gaps); a kiosk SDK
(third-party, forbidden by S-05 §3).
