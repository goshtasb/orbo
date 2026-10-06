# Data Model and Storage

Everything lives on the phone, encrypted at rest (S-06 §5). The relay stores nothing.

## On-device stores

| Store | Tech | Contents | Retention |
| --- | --- | --- | --- |
| `settings` | DataStore (Proto), Keystore-encrypted | Consent record, profiles, allowlists, cloud-help flag, policy version | Until parent deletes |
| `summaries` | Room (SQLCipher or Keystore-wrapped) | Session rows + step-in event rows | 30 days default (parent can set 1–30) |
| `model` | App-private files | GGUF model + signed manifest | Until replaced |
| In memory only | — | Screen snapshots, audio, transcripts, questions, answers | Dropped after use |

## Schemas

```text
ConsentRecord   { version: String, acceptedAt: Instant, noticeHash: String, trainingOptIn: Boolean=false }
KidProfile      { id: UUID, nickname: String(≤20), ageBand: little|big, allowlist: Set<AppId>,
                  cloudHelp: Boolean=false, sessionLimitMin: Int? }
Session         { id: UUID, profileId: UUID, startedAt: Instant, endedAt: Instant?, appsUsed: Set<AppId>,
                  policyVersion: String, endReason: parent_exit|fail_closed|time_limit }
StepInEvent     { sessionId: UUID, at: Instant, action: nudge|step_in|step_in_flag,
                  category: String?, appId: AppId }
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

Room schema exported to `android/app/schemas/`; every version has a migration test. Never destructive
migrations on `settings`.
