# ADR-010: One encrypted DataStore per store; no Room/SQLCipher in v1

## Status
Accepted (Ashkan, 2026-10-06) with conditions, all met in PR #3: (1) a test proves the 30-day purge
(`SessionStoreTest`); (2) Keystore key loss wipes the stores and returns the parent to setup, never crashes,
never allows (`StoreKeyLossTest`: unreadable file → empty snapshot → hand-off refused `consent_missing`);
(3) a migration mechanism with a test exists now (`EncryptedJsonSerializer` `migrations`, `SnapshotMigrationTest`).
Implemented behind `ProfileRepository` / `SummaryApi` so a Room backend could replace it without touching features.

## Context
data-model.md listed `summaries` as "Room (SQLCipher or Keystore-wrapped)". Room cannot encrypt on its own:
SQLCipher adds a native library and a second encryption mechanism; "Keystore-wrapped" Room has no supported
form. The data is tiny: events only (no content, Invariant 3), 30-day retention, a few sessions a day.

## Decision
Every on-device store (`settings`, `summaries`) is a typed `androidx.datastore` file whose whole snapshot is
JSON (kotlinx.serialization) encrypted with AES-256-GCM under a non-exportable Android Keystore key
(`shared/store/KeystoreBlobCipher`, `EncryptedJsonSerializer`). Snapshots carry `schemaVersion`; migrations
are pure functions with tests. An unreadable file is replaced by the empty snapshot (fail closed), never
recovered as plaintext.

## Consequences
One encryption path, no native dependency, trivial export/delete for parental rights (one file per store).
Whole-snapshot writes: fine at this volume; revisit (Room + SQLCipher) if a store exceeds ~1 MB or needs queries.
Keystore key loss (device wipe, some OEM restores) empties the stores; the parent re-runs setup.

## Alternatives Considered
Room + SQLCipher (native lib, second crypto path, more surface); Room unencrypted (violates S-06 §5);
`security-crypto` EncryptedFile (library deprecated by AndroidX).
