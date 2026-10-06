# Runbook — Model or Policy Update

1. Change data files or the model only in a PR; never edit generated files.
2. Run the eval on holdout; save the report to `brain-lab/reports/<date>-<model>.md`.
3. Gates: meets eval-spec.md and does not regress vs. the current release (S-05 §7).
4. New model: ADR with license verification, size, latency and battery from the reference device.
5. Publish the model file to `models.orbo.app` with a signed manifest (SHA-256); the app verifies before load.
6. Ship through the release runbook; bump `policy.version`.
