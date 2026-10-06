# Runbook — Incident

Severity: **P0** = possible kid-data exposure or a safety failure that let harmful content through at scale;
**P1** = lock escape or fail-closed storm; **P2** = degraded feature.

## P0 steps
1. Halt rollouts; disable cloud help at the relay (feature flag) if the relay is involved.
2. Preserve evidence (logs, builds, shas); do not delete anything relevant.
3. Name an incident lead (default: Ashkan) and open an incident log in `runs/incident-<date>/`.
4. Contain and fix; ship through the release runbook with a repro test.
5. Assess notification duties (COPPA, state laws, platforms) with counsel within 24 hours.
6. Post-mortem within 7 days: root cause, the single decision site, the class-closing fix, new tests.
