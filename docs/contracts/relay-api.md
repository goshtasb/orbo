# Contract — Relay API v1

Stateless. Holds the Anthropic key. Keeps no request or response bodies (S-06 §4, ADR-004).

## POST /v1/token

Exchange a platform attestation for a short-lived install token.

```json
// request
{ "platform": "android", "attestation": "<Play Integrity token>", "appVersion": "1.0.0" }
// 200
{ "token": "<opaque, 24h>", "expiresAt": "2026-10-07T12:00:00Z" }
```

Errors: `401 attestation_invalid`, `426 app_version_unsupported`.

## POST /v1/ask

```json
// request (Authorization: Bearer <token>)
{
  "question": "why is the sky blue?",          // ≤ 500 chars
  "screen": "Drawing app, blank canvas",        // ≤ 800 chars, optional, text only
  "ageBand": "little",
  "policyVersion": "1.0.0"
}
// 200
{ "answer": "Sunlight bounces around in the air...", "model": "claude-haiku-4-5" }
```

| Status | Code | Meaning | App behavior |
| --- | --- | --- | --- |
| 400 | `too_long` | Size cap exceeded | Fall back to on-device |
| 401 | `token_expired` | Renew via /v1/token | Retry once |
| 429 | `rate_limited` | Per-install cap (default 60/hour) | On-device answer |
| 502 | `upstream_error` | Claude unavailable | On-device answer |

## Server rules

- System prompt = `prompts/orbo_system.md` with `{ages}` filled; the app can't send a system prompt.
- Only `question`, `screen`, `ageBand` reach Claude. No identifiers, no token, no IP forwarded.
- Logs: timestamp, status, latency, token hash prefix. Never bodies.
- No database. Rate limits in an in-memory or edge KV counter with 1-hour TTL.
- Anthropic request with zero data retention where the account has it.
- Responses are never written anywhere (training ban, S-05 §4).

## Versioning

Path-versioned (`/v1`). Breaking change → `/v2`, with `/v1` kept until all supported app versions migrate.
