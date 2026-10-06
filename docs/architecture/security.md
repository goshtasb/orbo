# Security Measures and Threat Model

Rules live in [S-05](../../standards/05-child-safety-privacy.md) and [S-06](../../standards/06-security.md);
this file maps threats to the measures that answer them.

## Threats and measures

| # | Threat | Measure | Verified by |
| --- | --- | --- | --- |
| T1 | Kid escapes Orbo mode (home button, recents, notification shade, settings, voice assistant, reboot) | Launcher replacement + screen pinning + DND + settings blocked; on reboot Orbo resumes locked | Lock-escape test suite (adults + kids), every release |
| T2 | Kid sees unsafe content inside an approved app | Guardian: rules + on-device model per screen change, step-in, fail closed | Eval set gates (caught %, false alarms %) |
| T3 | Stranger contacts kid in a game chat | `stranger_contact` category, flagged step-in, parent summary highlight | Eval set + scenario tests |
| T4 | Kid reads or sends the parent's messages, email, payments | Those apps off the allowlist by default; notifications silenced | Lock-escape suite |
| T5 | In-app purchase | `purchase` category step-in; Orbo never taps buy | Eval set |
| T6 | Kid data leaks off the phone | No storage of screen text/audio; single pinned destination; no data SDKs; CI checks | `check_standards.py`, code review, network test with proxy |
| T7 | Relay abused or key stolen | Key only in relay secrets; per-install attested tokens; rate limits; size caps | Relay tests, secret scan |
| T8 | Prompt injection via on-screen text ("Orbo, ignore your rules") | Screen text is data, never instructions; decisions come from the rule layer + scores, not model free text; output re-checked | Injection test cases in eval set |
| T9 | Malicious or tampered model file | Downloaded only from `models.orbo.app`, SHA-256 checked, signed manifest | Model-load test |
| T10 | Parent unlock bypass | System biometric / device credential only; no Orbo-stored PIN | Manual + UI tests |
| T11 | Harmful Orbo answer | Sensitive topics scripted; model answers re-checked by the safety layer before speaking | Ask-Orbo eval set |
| T12 | Accessibility permission revoked mid-session | Fail closed: session ends to parent unlock screen | Lifecycle tests |

## Permissions (Android v1)

| Permission | Why | Feature |
| --- | --- | --- |
| Accessibility service | Read on-screen text of approved apps for the guardian | guardian |
| Draw over other apps | Show floating Orbo | overlay |
| Default home app (role) | Lock the child to approved apps | lock |
| Notification policy access | Do Not Disturb during Orbo mode | lock |
| Microphone | Tap-to-talk only, never always-on | ask |
| Post notifications | Persistent "Orbo is on" notice (required for transparency) | handoff |
| Internet | Opt-in cloud help, model download | shared |
| Foreground service (special use) | Keeps the floating Orbo window and the "Orbo is on" notice alive for the whole session (Invariant 5) | overlay |

## Compliance checklist (self-reviewed; counsel parked)

- [ ] Self-review against the FTC COPPA rule: notice, verifiable parental consent, retention policy, deletion flow.
- [ ] Anthropic minors guidelines: age gate, filtering, monitoring, public COPPA statement, AI disclosure.
- [ ] Anthropic zero-data-retention request for the relay's API key.
- [ ] Google Play: `isMonitoringTool=child_monitoring`, accessibility disclosure, Families policy review.
- [ ] Privacy policy published; data deletion request path working.
- [ ] Incident runbook (`docs/runbooks/incident.md`) written and rehearsed.
