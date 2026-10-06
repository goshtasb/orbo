# Test Strategy and Definition of Done

## Test layers

| Layer | What | Tool | Gate |
| --- | --- | --- | --- |
| Brain unit | Every category, band, threshold, combination, tie-break, fail-closed path | kotlin.test (commonTest) | CI, every PR |
| Parity | KMP brain vs Python reference on the full eval set: identical decisions | JUnit + exported fixtures | CI, every PR touching brain or data |
| Eval | Caught %, false-alarm %, right category, latency per band | `brain-lab/orbo_brain/evaluate.py` | CI on policy/model changes; report saved |
| Android unit | ViewModels, mappers, scrubber, data stores | JUnit, Turbine, Robolectric | CI |
| Integration | Accessibility snapshotter, overlay lifecycle, relay client contract | Instrumented tests (emulator) | CI nightly |
| Lock-escape suite | Home, recents, back, notification shade, quick settings, power menu, voice assistant, split screen, reboot, crash, update, accessibility revoked | UI Automator + manual script | Every release; zero escapes |
| UI | Parent flows, kid flows per UX spec | Compose UI tests | CI |
| Relay | Contract, size caps, rate limit, no-body logging, error mapping | Unit + contract tests | CI |
| Security | Secret scan, dependency audit, network allowlist, cleartext blocked | gitleaks, OWASP dep-check, proxy test | CI + release |
| Privacy | Known kid text injected end to end never appears in storage, logs, crash reports, network | Instrumented "canary" tests | Release |

## Device matrix

See [nfr.md](../product/nfr.md). Lock-escape and privacy canary suites run on every device in the matrix.

## Definition of Done (per ticket)

1. Acceptance criteria from the PRD story met and demonstrated.
2. Orbo Invariants touched are named in the PR and verified (CLAUDE.md).
3. Tests added at the right layer; all suites green; standards gate green.
4. README of the touched feature updated (S-03 §6); ADR added if a decision was made.
5. No new permission, network host, SDK or stored field without updating security.md / network.md /
   data-model.md in the same PR.
6. Reviewed and merged to `dev`.
