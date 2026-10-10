# Dev Handoff Package

Everything a developer needs before writing code. Status: **ready; UX approved 2026-10-06, visual design in progress**. Legal review is parked by decision (self-research).

| Area | Doc | Status |
| --- | --- | --- |
| Rules for agents and humans | [CLAUDE.md](../CLAUDE.md), [standards/](../standards/00-manifest.md) | Ready |
| Product requirements | [product/prd.md](./product/prd.md) (v2, kid's own device first; [v1](./product/prd-v1.md) kept for history) | Approved 2026-10-10 |
| Non-functional requirements | [product/nfr.md](./product/nfr.md) | Ready (budgets confirmed in SP1) |
| Glossary | [product/glossary.md](./product/glossary.md) | Ready |
| UI/UX spec | [ux/](./ux/README.md) | Approved 2026-10-06 |
| Visual design (Round 1) | [design/](../design/README.md) | Approved 2026-10-06; Round 2 screens pending |
| System architecture | [architecture/system.md](./architecture/system.md) | Ready |
| Network map | [architecture/network.md](./architecture/network.md) | Ready |
| Security and threat model | [architecture/security.md](./architecture/security.md) | Ready |
| Flowcharts | [architecture/flows.md](./architecture/flows.md) | Ready |
| Data model and storage | [architecture/data-model.md](./architecture/data-model.md) | Ready |
| Observability | [architecture/observability.md](./architecture/observability.md) | Ready |
| Brain API contract | [contracts/brain-api.md](./contracts/brain-api.md) | Ready |
| Relay API contract | [contracts/relay-api.md](./contracts/relay-api.md) | Ready |
| Compliance package | [compliance/data-inventory.md](./compliance/data-inventory.md) | Self-maintained (counsel parked) |
| Test strategy and DoD | [quality/test-strategy.md](./quality/test-strategy.md) | Ready |
| Eval specification | [quality/eval-spec.md](./quality/eval-spec.md) | Ready (datasets to build) |
| Plan, spikes, backlog | [plan/milestones.md](./plan/milestones.md) | Ready |
| Rulings | [plan/rulings-needed.md](./plan/rulings-needed.md) | Updated 2026-10-06 |
| Competitor learnings (what we adopt, what we never copy) | [strategy/competitor-learnings.md](./strategy/competitor-learnings.md) | Ruled 2026-10-06; §3 binding |
| Amendment 001: data platform (benchmark A, label standard B; C + D pipeline) | [strategy/amendment-001-data-platform.md](./strategy/amendment-001-data-platform.md) | Direction approved 2026-10-07; partly superseded by Amendment 002 |
| **Amendment 002: trajectory reset and architecture** (P0 app → P1 dataset → P2 audit test → P3 C design; work orders WO-1..WO-8) | [strategy/amendment-002-trajectory-architecture.md](./strategy/amendment-002-trajectory-architecture.md) | Direction approved 2026-10-07; ADR-012/013/014 proposed with WO-3/6/7; R14–R20 open |
| New modules `standard/` (generated), `dataset/`, `bench/`, `telemetry/` (reserved) | Amendment 002 §3 | Built per work order; nothing published (R16); no data in git |
| **Amendment 003: kid's own device first** (always-on kid device, parent app on the parent's phone, PIN, time, pairing; work orders K1–K7; ADR-019/020/021 proposed with them) | [strategy/amendment-003-kids-own-devices.md](./strategy/amendment-003-kids-own-devices.md) | Decided 2026-10-10; everything else paused until K1–K7 pass |
| Anthropic cost estimate | [plan/anthropic-costs.md](./plan/anthropic-costs.md) | Ready |
| On-device engines | [plan/engines.md](./plan/engines.md) | Candidates verified; SP1 pending |
| ML architecture and processes (non-Claude models) | [ml/](./ml/README.md) | Design written; nothing trained or benchmarked (SP1) |
| Brain algorithm | [contracts/brain-algorithm.md](./contracts/brain-algorithm.md) | Implemented (Python + Kotlin) |
| Developer setup | [onboarding/dev-setup.md](./onboarding/dev-setup.md) | Ready |
| Runbooks | [release](./runbooks/release.md), [incident](./runbooks/incident.md), [model update](./runbooks/model-update.md) | Ready |
| Decisions | [adrs/](./adrs/) | ADR-001..005 accepted; ADR-006 proposed; ADR-008 design handoff; ADR-009 iOS screen visibility proposed; ADR-010 encrypted DataStore accepted; ADR-011 checker Api.kt symbols accepted; ADR-007 (models) after SP1 |
