# Runbook — Release (Android)

1. Freeze `dev`; confirm CI green on the release sha (all gates in test-strategy.md).
2. Run the lock-escape suite and the privacy canary suite on every matrix device; attach results.
3. Confirm the eval report for the shipped policy and model meets eval-spec.md gates.
4. Bump `versionCode`/`versionName` and `policy.version` if policy changed.
5. Get Ashkan's written approval; merge `dev` → `main`.
6. CI builds the signed AAB (Play App Signing); upload to the internal track, then closed testing.
7. Staged rollout 10% → 50% → 100% over at least 72 hours, watching observability alerts.

## Rollback
Halt the staged rollout in Play Console; ship the previous AAB with a higher `versionCode`. Relay: redeploy
the previous version (it is stateless). A rollback never re-enables a removed safety rule.
