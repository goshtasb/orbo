# Data Model and Storage

Everything lives on the phone, encrypted at rest (S-06 §5). The relay stores nothing.

## On-device stores

| Store | Tech | Contents | Retention |
| --- | --- | --- | --- |
| `settings` | Typed DataStore, JSON snapshot encrypted with a Keystore AES-GCM key (ADR-010, proposed) | Consent record, profiles, allowlists, cloud-help flag, policy version | Until parent deletes |
| `summaries` | Same mechanism, own file (ADR-010; was "Room (SQLCipher)") | Session rows + step-in event rows + per-event parent feedback | 30 days default (parent can set 1–30) |
| `model` | App-private files | GGUF model + signed manifest | Until replaced |
| In memory only | — | Screen snapshots, audio, transcripts, questions, answers | Dropped after use |

## Schemas

```text
ConsentRecord   { version: String, acceptedAt: Instant, noticeHash: String, trainingOptIn: Boolean=false }
KidProfile      { id: UUID, nickname: String(≤20), ageBand: little|big, allowlist: Set<AppId>,
                  cloudHelp: Boolean=false, sessionLimitMin: Int?, allowedSites: Set<Host>=∅ }   // R1 allowlist mode
ActiveSession   { profileId: UUID, sessionId: UUID, nickname: String, startedAt: Instant }   // in `settings`; null
                  when no Orbo mode runs; a reboot or crash resumes locked from it (lock-escape rows 10–11);
                  on a kid device it is today's day session (amendment 003)
DeviceRole      parent_phone | kid_device (+ kidDeviceProfileId)   // in `settings`; null until chosen (amendment 003)
ParentPin       { hashHex, saltHex, iterations }   // PBKDF2-SHA256; in `settings` only; never the PIN (PRD v2 S1.4)
Session         { id: UUID, profileId: UUID, startedAt: Instant, endedAt: Instant?, appsUsed: Set<AppId>,
                  policyVersion: String, endReason: parent_exit|fail_closed|time_limit }
StepInEvent     { id: UUID, sessionId: UUID, at: Instant, action: nudge|step_in|step_in_flag,
                  category: String?, appId: AppId, feedback: fine|too_strict? }   // feedback: parent's P9 button
SensitiveFlag   { sessionId: UUID, at: Instant, kind: sensitive_question }   // never the question itself
```

Proposed with ADR-006 (not built; see [personalization.md](../ml/personalization.md) §4):

```text
KidAdaptation   { profileId: UUID, offsets: Map<Category, Int /*bp*/>, interests: List<String(≤20)>(≤5),
                  readingLevel: early|fluent|strong?, updatedAt: Instant }
AdaptationChange{ profileId: UUID, at: Instant, category: Category, from: Int, to: Int,
                  cause: too_strict|missed|slider|reset }
```

Not modeled on purpose: screen text, URLs visited, questions, answers, audio, images, contacts, location.

## Parental rights (COPPA)

| Right | How |
| --- | --- |
| Review | Summary screens show every stored row |
| Export | JSON export of the stores above |
| Delete | Per-session delete; "delete everything" wipes all stores and the model cache |
| Withdraw consent | Deletes everything and disables Orbo mode until consent is given again |

## Migrations

Each snapshot carries `schemaVersion`; a migration is a pure function `(oldJson) -> newSnapshot` with a test
per version (ADR-010). Never destructive migrations on `settings`.
