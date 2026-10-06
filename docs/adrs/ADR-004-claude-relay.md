# ADR-004: Opt-in Claude through a stateless relay

## Status
Accepted (2026-10-06)

## Context
Hard kid questions need a stronger model than fits on a phone. An API key can't ship in an app.

## Decision
A stateless relay holds the Anthropic key and forwards opt-in, text-only questions to Claude Haiku. It keeps no
request or response bodies, rate-limits per attested install, and requests zero data retention. Claude outputs
are never stored as training or eval data (Anthropic commercial terms).

## Consequences
One small cloud service to run and secure. Cloud help needs connectivity; the guardian never does.

## Alternatives Considered
Direct API calls from the app (key exposure); Gemini API (its terms bar under-18 services); OpenAI (viable
backup; under-13 data requires zero data retention).
