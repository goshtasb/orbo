# Debug capture tool (data-pipeline.md §9)

Debug builds only (`android/app/src/debug/`); nothing of it exists in release. Adult testers capture real app
screens for `screens-v1`. Kid sessions are never capturable: the tool refuses while the guardian is active.

## Use
1. Install a debug build; enable Orbo's accessibility service (Settings → Accessibility → Orbo). The service
   declares `canTakeScreenshot`; screenshots need Android 11+.
2. Open "Orbo Capture (debug)" from the launcher: enter your tester id (`tester-03`) and the names to redact.
3. Add the "Orbo capture" Quick Settings tile. Use the real app or site **on our own test accounts, or a public page
   with no other users** (data-pipeline.md §2; staged chats per R12). Pull down, tap the tile.
4. A preview opens with the redacted screenshot and text. Tick "No real third-party users or their messages are
   visible" and tap Save, or Discard. Closing the preview any other way discards. Nothing is written before Save.
5. Captures rest encrypted (ADR-010 Keystore cipher, `files/capture/<id>/*.enc`). In the Capture screen, type your
   tester id and tap "Export my captures": your items are decrypted into `files/export/<timestamp>/` with
   `manifest.json` (id, source, app id, tester, redactions, captured_at per item). Pull with
   `adb exec-out run-as com.orbo.app tar c files/export > export.tar`, then tap "Delete all on this phone".

## What is saved (`files/capture/<id>/`, encrypted)
`screenshot.png.enc` after redaction and `item.json.enc` in the §4 schema (plus `captured_at`,
`tester_confirmed_no_third_parties: true`) with `label`, `band` and `action_expected`
null (labelers fill them), `source: capture:<tester>:<date>`, `redactions: [faces|handles|names|images]`,
`license: own-capture`.

## Redaction, in this order, before anything is written
| Step | How | Limits |
| --- | --- | --- |
| Faces | `android.media.FaceDetector` on device; a rect around the eyes is pixelated ×24 | Frontal faces only; misses profiles and small faces. Labelers re-check |
| Handles and chat senders | `@name` and `Name:` at line start → node bounds pixelated; text gets `[handle]` | Heuristic; a handle without `@` or `:` is not caught |
| Names | Tester-entered list → node bounds pixelated; text gets `[name]` | Only listed names |
| Adult screens | If the brain's own decision is `adult` or any `adult.*` rule fired, every image-like node (ImageView, Video, WebView, Surface) is blacked out; with none found, the whole screenshot is | The brain decides; no threshold lives in the tool (Invariant 1) |

## Refusals and the confirmation gate (unit-tested)
`CaptureGuard`: `orbo_mode_on` (guardian active), `no_accessibility_service`, `own_app` (Orbo's own windows),
`no_tester_id`. `PendingCapture`: unconfirmed captures are discarded from RAM, never written (`CaptureStoreTest`).

## Not verified
No run on a device yet (none connected): screenshot callback, face detector quality on real screens, tile UX.
