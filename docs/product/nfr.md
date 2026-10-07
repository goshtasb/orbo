# Non-Functional Requirements — v1

Budgets are targets to confirm in Spike 1 and the beta; a miss is a release blocker unless an ADR accepts it.

## Performance

| Metric | Budget | Measured on |
| --- | --- | --- |
| Hand-off start (tap → locked) | ≤ 10 s, ≤ 3 taps | Pixel 8 and a 2023 mid-range device |
| Rule-layer decision per screen | ≤ 5 ms | Same |
| Model decision per screen (when invoked) | ≤ 800 ms p95 | Same |
| Step-in from unsafe screen appearing | ≤ 1.5 s p95 | Same |
| Ask Orbo, simple question, first audio | ≤ 2 s p95 on-device; ≤ 4 s via cloud | Same |
| Battery in Orbo mode | ≤ 8% per hour above baseline | 60-min scripted session |
| Memory (app + model) | ≤ 1.5 GB peak | Same |
| APK size (without model) | ≤ 40 MB | Release build |
| Model download | ≤ 2.5 GB, resumable, Wi-Fi by default | — |

## Devices and OS

- Android 10 (API 29) and newer; arm64 only.
- Test matrix: one Samsung Galaxy S-series, one mid-range Samsung A-series, one Motorola, plus a current Pixel
  as the reference device for budgets when one is available for testing (the owner's Pixel 11 Pro XL is not).
  Samsung One UI quirks (launcher, accessibility) are in scope. **First test device (2026-10-07): Samsung Galaxy S10+,
  Android 12 / One UI 4.1 (to confirm). Its latency and battery numbers are "older device" figures, not reference
  measurements for the budgets above.**

## Reliability

- Guardian uptime during Orbo mode: 100% or fail closed (S-05 §2). No silent degradation.
- Crash-free sessions ≥ 99.5% in beta.
- Survives: reboot, app update, low memory kill (returns locked).

## Accessibility

- Parent screens: WCAG 2.2 AA equivalents (contrast ≥ 4.5:1, touch targets ≥ 48 dp, TalkBack labels,
  dynamic text to 200%).
- Kid screens: voice-first; icons with labels; no reading required for little kids.

## Localization

- v1: English (US). All copy in resource files / brain data files (no strings in code).
- Built ready for other languages: ICU plurals, no concatenated sentences.

## Privacy and security

Defined in S-05 and S-06; verified by the checks in [security.md](../architecture/security.md).

## Maintainability

- All gates in CLAUDE.md acceptance criteria, enforced in CI.
- Brain policy changes require eval reports (eval-spec.md).
