# Personalization — "Knows the kid", "Learns from parents" (ADR-006)

Status: design only. Implementing it changes the brain algorithm (`Profile` + §5 thresholds), so it waits for
ADR-006 acceptance and lands with new golden fixtures (Python + Kotlin parity).

## 1. What adapts, and from what

| Adapts | Source | Never from |
| --- | --- | --- |
| Soft thresholds per kid | Parent feedback buttons + parent sliders | Kid behavior, model outputs |
| Answer style (length, words) | Age band + parent-set reading level | Kid's past questions |
| Topics Orbo can bring up | Parent-entered interests (≤ 5, ≤ 20 chars each) | Inference from kid chats |
| Proactive help | In-session interaction counts (RAM only) | Anything stored across sessions |

**Consequence of Invariant 3:** Orbo does not learn about the kid from their conversations across sessions,
because questions and answers are never stored. Within one session, the last ≤ 6 turns stay in RAM.
This is a deliberate limit; changing it would need a new consent design and an ADR.

## 2. Threshold offsets (deterministic, integer)

New policy data (brain-lab/data/taxonomy.yaml, per category):

```yaml
adapt: { loosen_max: 0, tighten_max: 2000 }      # hard lines: adult, self_harm, stranger_contact
adapt: { loosen_max: 1000, tighten_max: 2000 }   # soft categories (proposed defaults)
adapt_step: { too_strict: 250, missed: 500 }     # tighten twice as fast as loosen
threshold_floor: 1000
```

Per kid: `offsets: Map<category, Int>` in basis points (positive = looser, negative = stricter).

```text
effective(cat, kid) = max(threshold_floor,
                          threshold[cat][band] + clamp(offset[kid][cat], -tighten_max[cat], +loosen_max[cat]))
```

- Used in brain-algorithm.md §5 in place of `threshold[cat][band]`. Everything else unchanged.
- Hard-line categories have `loosen_max = 0`: no feedback, slider or bug can loosen them (test-enforced).
- Allow/deny lists, lock, fail-closed and the answer gate are never affected by offsets.

## 3. Feedback events (parent summary screen)

| Parent action | Effect | Bounds |
| --- | --- | --- |
| "That was fine" / "too strict" on a step-in (soft category) | `offset += too_strict` | ≤ `loosen_max`; button hidden for hard lines |
| "Orbo missed something" (picks app + category) | `offset -= missed` | ≥ `-tighten_max` |
| Strictness slider per category (Gentle / Default / Strict) | Sets offset to `+loosen_max/2`, 0, `-tighten_max/2` | same |
| "Reset to defaults" | All offsets = 0 | — |

Each change appends `AdaptationChange` (below), visible to the parent with plain words ("You told Orbo
'scary' was too strict for Sam → Orbo is a bit more relaxed about scary cartoons").

No automatic drift: offsets change only on a parent action. No model in this loop.

## 4. Storage (adds to data-model.md)

```text
KidAdaptation   { profileId: UUID, offsets: Map<Category, Int /*bp*/>, interests: List<String(≤20)>(≤5),
                  readingLevel: early|fluent|strong?, updatedAt: Instant }
AdaptationChange{ profileId: UUID, at: Instant, category: Category, from: Int, to: Int,
                  cause: too_strict|missed|slider|reset }
```

Encrypted `settings` store; same parental rights (review, export, delete). Deleted with the profile.

## 5. Proactive help ("stuck" detector, deterministic)

Signals counted in RAM per app, reset on app switch: taps on the same region within 10 s, back→forward
loops, idle on a screen with a prompt-like text ("tap to continue") for 20 s. If count ≥ threshold
(policy data) and no step-in in the last 30 s and quiet mode off → Orbo offers: "Need a hand?" Kid taps →
vision `help_target` (prompts-and-contracts.md §1) → Orbo points. Orbo never taps for the kid.

## 6. Tests required before shipping

1. Property test: for every hard-line category, any sequence of feedback leaves effective threshold ≤ base.
2. Clamp tests at both bounds and the floor; integer-only arithmetic (no floats in the brain).
3. Golden parity: fixtures with non-zero offsets, Python == Kotlin.
4. Eval: run holdout with offsets at both extremes; report caught % / false alarms (eval-spec.md).
   Extremes may miss gates for soft categories by design (parent choice) — reported, hard lines must still
   meet ≥ 98%.
5. Privacy canary: no interest strings or offsets leave the device (network test).
