# shared/

Infrastructure used by three or more features (S-01 §3 promotion rule). Features depend on `shared/`; `shared/`
depends only on `:brain` and platform APIs, never on a feature.

| Package | What | Data handled |
| --- | --- | --- |
| `theme` | Compose M3 theme adapted from design/v1 (colors, type, dimens, shapes, motion constants) | None |
| `orbo` | The Orbo character: geometry, motion keyframes, `Orbo(state, size)` composable, reduce-motion | None |
| `brain` | `BrainModule` (the only binding to `:brain`), `KidProfile.toBrainProfile()` | Screen text passes through in memory only |
| `speech` | `Speaker` port and the system-TTS implementation | Spoken text is a scripted line or a gate-checked answer; never recorded |
| `store` | `BlobCipher` (Keystore AES-GCM) and `EncryptedJsonSerializer` for DataStore (ADR-010) | Whole store snapshots, encrypted at rest |
| `profile` | `KidProfile`, `ConsentRecord`, `SettingsSnapshot`, `ProfileRepository`; debug-only seed | Nickname, age band, allowlist, consent (S-05 §5) |

Tests sit beside the code in `src/test` (S-02 §6): serializer framing and failure paths, motion keyframes,
and Compose rendering under Robolectric.
