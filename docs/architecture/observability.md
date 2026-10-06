# Observability Without Kid Data

We need to know if Orbo works without learning anything about any child.

## Allowed signals (beta, opt-in by the parent)

| Signal | Example | Where |
| --- | --- | --- |
| Crash reports, scrubbed | Stack trace, app version, device model, OS | Self-hosted (e.g. Sentry self-hosted) with a scrubber |
| Counters | Sessions started, fail-closed count, step-ins per category, model load failures | Aggregated on device, sent daily as counts |
| Performance | p50/p95 decision latency, step-in latency, battery delta per hour | Same daily aggregate |
| Relay metrics | Requests, status codes, latency, rate-limit hits | Relay platform metrics |

## Forbidden

Screen text, URLs, questions, answers, audio, images, app usage timelines per kid, profile names,
advertising IDs, IMEI or any persistent device identifier (S-05 §3; Google Play Families data limits).

## Scrubber rules (crash reports)

- Drop all breadcrumbs, view hierarchies and screenshots.
- Strip exception messages that could contain user text; keep type and stack frames only.
- Unit tests feed known kid-text through the scrubber and assert it never survives.

## Alerting

| Alert | Threshold |
| --- | --- |
| Fail-closed rate | > 2% of sessions in a day |
| Crash-free sessions | < 99.5% |
| Relay 5xx | > 1% over 15 min |
| Step-in latency p95 | > 1.5 s |
