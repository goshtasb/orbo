# Network Map

Orbo talks to exactly three destinations. Nothing about the child goes anywhere unless the parent turned on
cloud help, and then only the question text.

```mermaid
flowchart LR
  subgraph Phone["Phone"]
    app[Orbo app]
  end
  subgraph OrboCloud["Orbo infrastructure"]
    relay[relay.orbo.app<br/>TLS 1.3, pinned]
    models[models.orbo.app<br/>signed model files]
  end
  anthropic[api.anthropic.com]
  integrity[Play Integrity / App Attest]

  app -- "1. opt-in question text + short screen description (HTTPS, pinned)" --> relay
  relay -- "2. Messages API, zero data retention where available" --> anthropic
  anthropic -- "3. answer text" --> relay -- "4. answer text" --> app
  app -- "install token attestation" --> integrity
  app -- "model download, SHA-256 verified" --> models
```

## Flows

| # | From → To | Data | When | Stored? |
| --- | --- | --- | --- | --- |
| N1 | App → relay | Kid's question text, ≤800 chars of screen description, age band, install token | Only if cloud help is on for the profile | No (relay keeps no bodies) |
| N2 | Relay → Anthropic | System prompt + question | Same | Per Anthropic terms; ZDR requested |
| N3 | App → model host | Nothing about the user; downloads a model file | First run, model updates | Model file on device |
| N4 | App → Play Integrity / App Attest | Device attestation | Relay token issue and renewal | Per platform |
| — | Anything else | — | Never | Blocked by allowlist (S-06 §4) |

## Not on the network, ever

Screenshots, raw accessibility trees, audio, transcripts of the kid, parent summaries, allowlists, app
usage, device identifiers beyond the attestation token.

## Controls

- Host allowlist enforced in code review and by `scripts/check_standards.py` (`ALLOWED_HOSTS`).
- Android `network_security_config.xml`: no cleartext, pinned keys for `relay.orbo.app` and `models.orbo.app`.
- Relay: request size cap, per-install rate limit, body logging disabled, no database.
- Offline: everything except cloud help works; the guardian never depends on the network.
