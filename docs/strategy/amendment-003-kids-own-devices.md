# Amendment 003 — Kid's own device first

Status: **decided by Ashkan 2026-10-10.** ADRs named here are Proposed until he accepts them.
Repo path: `docs/strategy/amendment-003-kids-own-devices.md`. Updates Amendment 002's P0. Product spec: `docs/product/prd.md` (v2, in this package).

## 1. Decisions

1. Primary product = Orbo on the **kid's own device** (Android tablet/phone first; iPhone/iPad after SP5).
2. Hand-off on the parent's phone stays as a **secondary mode**: bug fixes only.
3. **Normal install only.** No factory reset, no Android device-owner "Max lock" for now.
4. The parent uses **their own phone** (parent app) paired to the kid's device: alerts, summaries, approvals, remote settings.
5. Everything is about getting it **working locally first**. No pilot, Play Store, crash servers or distribution work
   until the local success criteria in PRD v2 pass.

## 2. What stays, what changes

| Area | Status |
| --- | --- |
| Brain, policy data, golden parity, ask gate | Unchanged |
| Guardian observer, step-in, floating Orbo, Ask Orbo, voice | Unchanged; now runs always-on |
| Round 1 design (Gumdrop, K1–K4 visuals) | Reused |
| Session model (hand-off sessions) | Generalized: a kid device has a continuous "day", hand-off keeps sessions |
| Lock | From screen pinning to **always-on home + accessibility block screen + device admin** (ADR-019) |
| Exit/unlock | From parent fingerprint to **parent PIN** on the kid's device + remote unlock code |
| Parent experience | From summary on the same phone to **parent app on another phone** (ADR-020) |
| New features | Time limits and schedules (ADR-021), kid requests |
| Pinning work (WO-1) | Paused except what hand-off mode needs; watchdog kept |

## 3. Architecture changes

```text
android/app (one APK, two roles chosen at setup)
  features/
    kiddevice/   NEW  always-on mode: home, block screen, PIN gate, tamper watchdog, day model
    time/        NEW  limits, schedules, warnings, time's-up lock
    requests/    NEW  kid requests (more time, new app), PIN approval locally
    pairing/     NEW  QR pairing, key exchange, paired-device registry
    parent/      NEW  parent role: kid cards, alerts, approvals, remote settings
    handoff/          existing hand-off flow (secondary)
    guardian/ overlay/ ask/ summary/   existing, unchanged APIs
relay/           NEW (dev only): store-and-forward of encrypted envelopes between paired devices
```

**Kid device lock (ADR-019, normal install):**
- Orbo holds the HOME role; non-approved apps are caught by the accessibility observer → block screen → home.
- Device admin (`DeviceAdminReceiver`) so uninstall requires deactivation, which Orbo guards behind the parent PIN
  by blocking the Settings screens that deactivate it.
- Settings, stores and protection toggles: accessibility blocks those screens unless the PIN was entered in the last N minutes.
- Tamper watchdog: lost accessibility, admin removed or force-stop on restart → "Orbo needs a grown-up" lock + alert.
- Boot: Orbo starts at boot and resumes protection before any approved app opens.
- Known limit, documented: safe-mode boot and factory reset can bypass a normal install. On next normal boot, Orbo
  detects the gap and alerts the parent.

**Parent pairing and relay (ADR-020):**
- Pairing: the parent phone shows a QR code containing a one-time token and its public key; the kid's device scans it
  and both store each other's X25519 keys. No accounts, no email.
- Envelope: an event sealed for the paired device (libsodium sealed box or equivalent; library license verified
  first), posted to the relay. The relay stores ciphertext only, keeps it ≤ 7 days, never logs bodies, and deletes on fetch.
- Allowed event types only: `step_in{time, app_id, category, action, band}`, `tamper{time, kind}`,
  `usage{date, app_id, minutes}`, `request{id, kind, app_id?, minutes?}`, `approval{id, decision}`,
  `settings{version, diff}`, `unlock_code{hash, expires}`. **Never** screen text, URLs, questions, answers, audio or images.
- CI test: a schema check rejects any event field not on the list.
- Delivery: polling at first (no push SDK, since S-05 §3 forbids third-party SDKs); push decided later.
- Relay target: `relay-dev` only. Same Worker as the Claude relay or a sibling; propose in the ADR.

**Invariant 3 update (needs Ashkan's acceptance of ADR-020):** "Kid content never leaves the kid's device. Event
metadata from the allowed list may go end-to-end encrypted to the paired parent device, with consent." Update
CLAUDE.md and standards/05 only after acceptance.

**Time (ADR-021):** limits per weekday, schedules with exceptions, monotonic clock plus a wall-clock-change check;
state in the encrypted store.

**Data model additions:** `PairedDevice{id, role, publicKey, pairedAt}`, `DayUsage{date, appId, minutes}`,
`TimePolicy{...}`, `Request{id, kind, status}`, `ParentPin{hash, salt}`. Update `data-model.md`, `network.md`,
`security.md` (new threats: relay compromise, replay, pairing hijack, PIN brute force with lockout after 5 tries),
`data-inventory.md`.

## 4. UX and design

New screens: kid-device setup (S1.4–S1.6), block screen, PIN pad, tamper lock, time warnings and time's up,
request flow, parent app (kid cards, alerts, approvals, settings, unlock code), pairing.
Flows are approved by this PRD. Build them in the **Round 1 visual language** (Gumdrop, tokens, Material 3) and
mark them "pending Round 2 visual design" in `design/README.md`. New copy goes to the debug-only pending set until
copy review, except safety-critical lines, which go in `orbo_lines.yaml` per Invariant 1.

## 5. Work orders (in order; one branch + PR each; CLAUDE.md acceptance criteria apply)

| WO | Branch | Done when (on the S10+, normal install, device rules apply) |
| --- | --- | --- |
| K1 | `feat/kid-device-mode` | Setup in kid-device role; Orbo is home from boot; non-approved app → block screen in ≤ 1 s; persistent notice |
| K2 | `feat/guardian-proof` | The 3 real-screen step-ins (adult search, stranger asking for an address, add to cart) ≤ 1.5 s each, logged; Ask Orbo speaks; 10 min normal use, no false step-in, no crash |
| K3 | `feat/pin-tamper` | PIN gates settings, stores, uninstall; 5-try lockout; tamper rows (accessibility off, admin off, force-stop, reboot) all fail closed |
| K4 | `feat/time-limits` | Limit and schedule enforce; warnings at 5 and 2 min; survives reboot and clock change |
| K5 | `feat/pairing-relay` | ADR-020 drafted; parent role on a second device (emulator OK) pairs by QR; a step-in on the S10+ reaches the parent app on `relay-dev` within 60 s; relay stores ciphertext only (test) |
| K6 | `feat/parent-app` | Kid card, alerts, approvals, remote settings, unlock code working end to end |
| K7 | `feat/requests` | Kid asks for 15 more minutes; parent approves remotely; also approvable by PIN offline |
| — | SP5 (iOS) | Starts only after K1–K4 pass. Per ADR-009 |

**Paused:** WO-1 (except hand-off fixes), WO-2, and Amendment 002 WO-3 to WO-8 until K1–K7 pass.
Open PRs from 001/002 stay open and are rebased later; don't merge new work into them.

## 6. Decisions waiting on Ashkan
ADR-019 (kid-device lock), ADR-020 (pairing + E2E relay + Invariant 3 wording), ADR-021 (time),
relay host for dev (same Worker or separate), and whether a second Android device is available for the parent role
(else emulator).

## 7. Testing device
S10+ in normal install, kid-device role. **Before K1, Claude Code must list every setting and role it will change and
how each is restored, and get approval** (device rules). Personal data on the S10+ is not backed up: no resets, no wipes.
