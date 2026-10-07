# UI/UX Spec v1.0 — APPROVED (Ashkan, 2026-10-06)

Approved flows and decisions U1–U6. Approved Round 1 visual design: [design/](../../design/README.md). Engineering builds UI only from the design team's approved Round 3 files
(design handoff doc: https://claude.ai/code/artifact/b719dbf3-62eb-4e7f-97d6-8f69da0f8f08). Based on
[prd.md](../product/prd.md) epics E1–E8. Scripted Orbo lines live in `brain-lab/data/orbo_lines.yaml`.

## 1. Principles

1. **Parent in 3 taps, kid in 0 reading.** Hand-off ≤ 3 taps; little kids never need to read.
2. **Orbo is a helper, not a friend.** Playful, kind, never clingy, never a person (Invariant 6).
3. **Monitoring is always visible.** Kid can see Orbo is on; the notice never hides (Invariant 5).
4. **Never shame.** Step-ins redirect with humor, never scold or use scary words.
5. **Parent sees what happened, not what was said.** Summaries show events, never content.

## 2. Orbo character sheet

| | Spec |
| --- | --- |
| Look | Bright yellow (#FFD400 *proposed*) soft blob, two big eyes, no mouth (eyes do the emotion); slight glow |
| Size | 64 dp floating; 50% of screen on step-in |
| Personality | Curious, goofy, kind; catchphrases "wobble-stop!", "oopsie-orb!"; original character |
| Voice | On-device TTS, one friendly voice picked in SP1 (custom voice out of scope v1) |

| State | Animation | When |
| --- | --- | --- |
| Idle | Slow bob, blinks | Floating |
| Listening | Grows 10%, eyes wide, glow pulses | Kid tapped Orbo |
| Thinking | Wobbles side to side | Waiting for answer |
| Speaking | Bounces with the voice | Answer / line playing |
| Pointing | Stretches toward a spot on screen | "Where do I tap?" help |
| Step-in | Zooms to center, covers screen | Unsafe screen |
| Sleepy | Eyes half-closed | Time limit near |

## 3. Parent screens

**P1 Welcome** — "Orbo keeps your kid safe in the apps you pick." [Get started]

**P2 Consent** — Plain-language notice (what Orbo sees, what's stored, what's never stored, cloud help is
off unless you turn it on). Checkbox "I'm the parent or guardian" + [I agree]. Version + date saved.

**P3 Kid profile** — Nickname (≤ 20 chars) · Age: [4–7] [8–12] · Optional: up to 5 interests.
No last name, birthday, photo or school. [Add another kid] [Next]

**P4 Apps** — Grid of installed apps, all **off**; "Suggested for kids" row to tap-add. Messages, email,
phone, payments, settings, and general AI chat apps (ChatGPT, Gemini, Claude, Grok, Character.AI, Perplexity;
list in `brain-lab/data/apps.yaml` `locked_by_default`, A5 approved 2026-10-06) shown locked with "Not available in Orbo mode."

**P5 Browser** — Off / Approved sites only (default when on) / Filtered web (8–12 only, with warning).

**P6 Permissions walkthrough** — One card per permission: why (one sentence) → [Open settings] → ✓.
Can't finish with one missing. Order: Accessibility, Display over apps, Default home, Do Not Disturb,
Notifications, Microphone.

**P7 Orbo's brain download** — "Orbo's brain (≈ 1.5 GB) works without internet." Wi-Fi only by default,
progress bar, resumable. Can skip (rules-only until downloaded).

**P8 Parent home** — Kid cards: [Hand to Sam] big yellow button; last session line ("Yesterday · 42 min ·
1 step-in"). Tabs: Kids · Summaries · Settings. Quick Settings tile offered.

**P9 Summary (per session)** — Duration, apps used (icons + minutes), timeline of step-ins: time · app ·
category in plain words ("Grown-up content", "Someone asked for private info") · flag badge.
Per soft step-in: [That was fine] [Too strict]. Footer: "Orbo missed something?" Never shows screen text,
questions or answers.

**P10 Settings** — Per kid: apps, sites, cloud help (off; turning on shows separate consent), strictness per
category (Gentle / Default / Strict; hard lines show "Always strict"), time limit (off / 15–120 min),
quiet mode. Global: Data & privacy → View / Export / Delete everything / Withdraw consent.

## 4. Hand-off and kid screens

**H1 Start** — [Hand to Sam] → fingerprint/face/PIN → 3-2-1 with Orbo waving → kid home. ≤ 10 s.

**K1 Kid home** — Greeting "Hi Sam!" (spoken for 4–7) · big icons of approved apps (max 12, labels for 8–12,
voice labels on tap-hold for 4–7) · Orbo in the corner. No status bar access, no settings.

**K2 Floating Orbo** — Over any approved app. Drag anywhere; snaps to edge; never over system nav or the
app's own back button. Tap → listening.

**K3 Ask Orbo** — Tap → listen (≤ 15 s, stops on silence) → thinking → speaking. Big kids see the answer
as a caption bubble; little kids audio only. "Where do I tap?" → Orbo points.

**K4 Step-in** — Screen dims, Orbo zooms in, speaks the scripted line (caption for 8–12), then returns to
the last approved app after the line, or on [OK] tap. Nudge = small bubble only, kid stays.

**K5 Time's up** — 2 min warning ("Orbo's getting sleepy — 2 more minutes!"). At 0: "Time to give the phone
back to your grown-up!" Locked screen until parent unlocks.

**K6 Persistent notice** — Notification "Orbo is on for Sam" (Android requires it); tapping asks for parent
unlock.

**X1 Exit** — Long-press Orbo 2 s, or the notice → parent unlock → P9 summary of this session.

**F1 Fail closed** — If protection fails (permission removed, crash): "Orbo needs a grown-up!" locked screen
→ parent unlock → explanation of what stopped.

## 5. Visual direction (parent app)

Clean, calm, white/off-white with yellow accents; Orbo appears small. WCAG 2.2 AA, 48 dp targets,
text scaling to 200%, TalkBack labels (nfr.md). Kid screens: bigger, rounder, more yellow, no small text.

## 6. UX decisions (approved 2026-10-06)

| # | Decision | Approved |
| --- | --- | --- |
| U1 | Exit gesture | Long-press Orbo 2 s + parent unlock (kids can't exit without credential anyway) |
| U2 | Step-in dismissal | Auto-return after the line; [OK] for impatient kids |
| U3 | Answer captions for 8–12 | On |
| U4 | Default time limit | Off (parent sets) |
| U5 | Orbo color / eyes | #FFD400, eyes only, no mouth |
| U6 | Next step | Clickable mockups of P8, P9, K1–K4 before build |
