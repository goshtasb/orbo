# PRD — Orbo Kids v1 (Android)

> **Superseded by [PRD v2](./prd.md) on 2026-10-10 (kid's own device first, Amendment 003). Kept for history; hand-off mode (E2–E7 here) continues as PRD v2 E8, bug fixes only.**

**One line:** a parent turns Orbo on, hands over their phone, and Orbo keeps the child inside approved apps,
helps them, steps in on unsafe screens, and leaves the parent a short summary.

Non-functional requirements: [nfr.md](./nfr.md). Terms: [glossary.md](./glossary.md).
UI/UX is specified only in [docs/ux](../ux/README.md) (approved 2026-10-06).

## Users

| User | Need |
| --- | --- |
| Parent (phone owner, Android) | Hand off in under 10 s; private apps protected; know what happened without hovering |
| Little kid (4–7) | Voice help, simple steps, gentle redirection |
| Big kid (8–12) | Real answers, help when stuck, clear and kind limits |

## Epics, stories and acceptance criteria

### E1 Setup (first run)
- **S1.1** As a parent, I read a plain-language notice and give consent before anything runs.
  - AC: Orbo mode cannot start without a consent record (S-05 §5). Consent shows date and version.
- **S1.2** As a parent, I create a kid profile (first name or nickname, age band).
  - AC: no last name, birth date, photo or school is asked for.
- **S1.3** As a parent, I pick approved apps.
  - AC: messaging, email, phone, payments, browser, settings and general AI chat apps (`locked_by_default`) are off by
    default; parent can enable browser. AI chat apps stay locked (A5, 2026-10-06).
- **S1.4** As a parent, I grant required permissions in a guided walkthrough.
  - AC: each permission screen states why (security.md permission table); setup can't finish with one missing.

### E2 Hand-off
- **S2.1** As a parent, I start Orbo mode from the app or a Quick Settings tile in ≤ 3 taps.
  - AC: biometric/device credential confirms; lock, DND and the persistent notice turn on; under 10 s.
- **S2.2** As a kid, I see a home screen with only my approved apps and Orbo.

### E3 Lock
- **S3.1** The kid cannot leave approved apps.
  - AC: zero escapes in the lock-escape suite (test-strategy.md), including reboot and crash.
- **S3.2** Notifications don't appear during Orbo mode.

### E4 Floating Orbo
- **S4.1** Orbo floats over approved apps; the kid can drag it; it wobbles when listening and speaking.
- **S4.2** Orbo never covers system buttons the kid needs inside an approved app.

### E5 Ask Orbo
- **S5.1** The kid taps Orbo and asks a question by voice; Orbo answers aloud.
  - AC: simple asks answered in ≤ 2 s (nfr.md); sensitive topics get the scripted answer and a parent flag.
- **S5.2** The kid asks "what's this?" about the screen; Orbo explains in steps.
- **S5.3** If the parent enabled cloud help, hard questions go to Claude via the relay, text only.

### E6 Guardian
- **S6.1** On an unsafe screen, Orbo steps in with a scripted line and returns to an approved app.
  - AC: eval gates (eval-spec.md) met for both age bands; fail closed on any error.
- **S6.2** Little-kid and big-kid profiles behave per the taxonomy's age-band actions.

### E7 Exit and summary
- **S7.1** The parent exits with biometric/device credential from Orbo or the notice.
- **S7.2** The parent sees: duration, apps used, step-ins with category and time.
  - AC: never shows screen text, questions or answers. Summaries auto-delete after 30 days.

### E8 Parental rights (COPPA)
- **S8.1** The parent can view, export and delete all stored data, and withdraw consent (deletes everything).

## Out of scope for v1
iPhone; remote control from another phone; the kid's own device; open chat or companionship; training on
any user data; custom Orbo voice.

## Success metrics (beta)
See spec targets in [nfr.md](./nfr.md) and [eval-spec.md](../quality/eval-spec.md); product metric:
≥ 60% of parents reuse Orbo within 7 days.
