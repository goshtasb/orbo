# PRD v2 — Orbo Kids (kid's own device first)

Status: **approved by Ashkan 2026-10-10.** Replaces PRD v1 (kept as [prd-v1.md](./prd-v1.md) for history). Direction: [Amendment 003](../strategy/amendment-003-kids-own-devices.md).
NFRs (`nfr.md`), invariants and standards still apply except where Amendment 003 changes them.

**One line:** Orbo lives on the kid's own tablet or phone. It keeps the kid in approved apps, helps them by voice,
steps in on unsafe screens in real time, and keeps the parent informed on their own phone, while everything the
kid sees or says stays on the kid's device.

## Users

| User | Need |
| --- | --- |
| Parent (owns or manages the kid's device; has their own phone) | Set up once in ≤ 10 minutes; trust it all day; get alerts and summaries on their own phone; approve requests remotely |
| Little kid 4–7 | Voice-first help; gentle redirection; no reading required |
| Big kid 8–12 | Real answers and help when stuck; clear, kind limits; a way to ask for more time or a new app |

## Modes

| Mode | Device | Status |
| --- | --- | --- |
| **Kid device (primary)** | Kid's own Android tablet or phone; always on | v1 |
| Hand-off (secondary) | Parent's phone lent to the kid | Kept as built; no new work beyond bug fixes |
| Kid device on iPhone/iPad | Kid's own iOS device | After spike SP5 (ADR-009) |
| Max lock (Android device owner) | New or reset devices | **Not now** |

## Epics and acceptance criteria

### E1 Setup on the kid's device (parent does it)
- S1.1 Parent installs Orbo on the kid's device, reads the plain-language notice, gives consent. AC: nothing runs before consent.
- S1.2 Parent creates the kid profile: nickname, age band (4–7 / 8–12), optional interests. AC: no last name, birthday, photo or school.
- S1.3 Parent picks approved apps and websites. AC: messaging, browsers, stores, settings and AI chat apps off by default.
- S1.4 Parent sets a **parent PIN** (4–6 digits) on the kid's device. AC: stored only as a salted hash in Keystore-backed storage.
- S1.5 Guided permission walkthrough (accessibility, overlay, notifications, mic, device admin, usage access). AC: setup cannot finish with one missing; each screen says why.
- S1.6 Parent pairs the kid's device with their own phone by scanning a QR code. AC: pairing works without accounts or email; it can be skipped and done later.

### E2 Always-on protection (kid device)
- S2.1 Orbo is the home screen and shows only approved apps. AC: protection active from boot, without any hand-off step.
- S2.2 A non-approved app or blocked site shows Orbo's "not in your apps" screen and returns home. AC: ≤ 1 s, no flash of the blocked app's content longer than one frame where measurable.
- S2.3 Settings, app stores, uninstall and protection toggles are guarded by the parent PIN. AC: kid cannot reach them without the PIN.
- S2.4 Tamper (accessibility or device admin turned off, Orbo force-stopped): fail closed. AC: device shows "Orbo needs a grown-up" until the PIN; the parent phone gets an alert when paired.
- S2.5 Persistent, visible "Orbo is on" indicator. AC: always present (Invariant 5).

### E3 Guardian (unchanged from v1 E6)
- Rules + optional on-device model; steps in with the scripted line; fail closed. AC: eval gates per band; step-in ≤ 1.5 s p95.

### E4 Floating Orbo and Ask Orbo (unchanged from v1 E4/E5)
- Tap to ask by voice; "where do I tap?" pointing; scripted answers for sensitive topics; optional cloud help through the relay, off by default.

### E5 Time
- S5.1 Daily time limit per day of week; S5.2 schedules (bedtime, school hours) with allowed-app exceptions (e.g. reading app);
  S5.3 warning at 5 and 2 minutes, then "time's up" lock. AC: limits survive reboot and clock changes.

### E6 Requests (kid → parent)
- S6.1 Kid asks Orbo for more time or a new app. S6.2 Parent approves or denies on their phone, or enters the PIN on the kid's device.
- AC: works offline on the kid's device by PIN; the remote path when paired; requests carry no content beyond app name and minutes asked.

### E7 Parent app (parent's phone)
- S7.1 Kid cards: today's time, apps used, step-ins. S7.2 Alerts for flagged step-ins and tamper, near real time when online.
- S7.3 Approve requests. S7.4 Change apps, sites, limits, schedules remotely. S7.5 One-time unlock code for the kid's device.
- AC: shows events only (time, app, category, minutes); never screen text, questions, answers, URLs, screenshots or audio.

### E8 Hand-off mode (secondary)
- As built in v1 (P8, H1, K1–K4, X1, P9). Bug fixes only.

### E9 Parental rights (COPPA)
- View, export and delete everything on both devices; withdraw consent deletes everything and unpairs. AC: deletion propagates to the relay queue.

## Out of scope (v1)
Max lock; iPhone/iPad until SP5 passes; location; message transcripts or screenshots to parents; open AI chat or
companionship; training on any user data; custom Orbo voice; Play Store launch (decided later).

## Success (local, before any pilot)
On the S10+ in kid-device mode: all E2 escape tests pass, guardian steps in on the three real screens, Ask Orbo
speaks, time limits enforce, a paired parent phone receives an alert and approves a request. Pilot planning only after that.
