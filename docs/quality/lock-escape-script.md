# Lock-escape script (SP2, every release)

## SP2 device notes (Ashkan, 2026-10-07)
- **First device tested: Samsung Galaxy S10+ (Android 12 / One UI 4.1, to be confirmed by `getprop`).** Samsung One UI is
  therefore the first launcher/accessibility/DND environment Orbo's lock meets. The Pixel 11 Pro XL is the owner's daily
  phone and is off-limits for testing.
- Latency and battery numbers from the S10+ are **"older device"** figures, not reference measurements for nfr.md budgets.
- Restore Samsung One UI Home as the default launcher at the end of every session.
- **Session 1 baseline (2026-10-07, read-only, before any change):** SM-G975F, Android 12 (API 31), One UI 4.1 (40100),
  security patch 2023-03-01, build G975FXXSGHWC1. HOME = `com.sec.android.app.launcher/.activities.LauncherActivity`
  (resolved via `cmd package resolve-activity`; `cmd role get-role-holders` is not available on this build). `zen_mode` 0
  (DND off). `enabled_accessibility_services` null. `lock_to_app_enabled` null (default). Orbo not installed. Battery 31 %.
  Restore command for HOME: `adb shell cmd package set-home-activity com.sec.android.app.launcher/.activities.LauncherActivity`.
- **Session 1 changes so far (each approved by Ashkan, read back after applying):** 1) `pm install -r` app-debug
  0.1.0 (sha256 0fcc494b…) → `package:com.orbo.app`; 2) `appops set com.orbo.app SYSTEM_ALERT_WINDOW allow` (was
  "No operations", default) → `allow`; 3) `pm grant … RECORD_AUDIO` → granted=true; `POST_NOTIFICATIONS` does not exist
  on Android 12 (API 33 permission), grant rejected, notifications on by default; 4) `enabled_accessibility_services`
  null → `com.orbo.app/com.orbo.features.guardian.platform.GuardianAccessibilityService`, `accessibility_enabled`
  0 → 1 (restore both to the baseline values). Battery on AC, charging.
- Approved later in the session: `stay_on_while_plugged_in` 0 → 3; HOME → `com.orbo.app/.features.lock.ui.OrboHomeActivity`
  (read back); DND access granted by Ashkan on the phone (this build's notification dump has no explicit line for it; the
  hand-off's protection check is the functional read-back); `lock_to_app_enabled` null → 1 (`lock_to_app_exit_locked` left 0).
- **Pinning proof passed:** `mLockTaskModeState=PINNED` during kid mode; `am task lock stop` → `NONE`; adb stayed connected.
- **Findings on first hand-off (Sam, 4–7):** (a) the system "Pin this app?" dialog (`com.android.systemui`) was scored as
  `leaving_app`; Orbo stepped in over it and the OK button looped against the dialog until Ashkan confirmed pinning
  underneath → fixed in policy 1.4.0 `system_windows` (guardian never scores those packages). (b) Two Orbos on K1: the
  screen drew its own dock under the K2 window → fixed: the overlay window is the only Orbo, including on K1, and
  carries the K3 bubble. (c) Seeded profiles had an empty allowlist, so K1 showed no apps → debug seed now lists common
  calculator/clock package ids. (d) P8/P9 app bars sat under the status bar → `statusBarsPadding()`. Hand-off opened a
  session, the countdown ran, kid mode started, the overlay service, guardian service and DND priority engaged
  (`zen_mode` 1 observed; scheduled DND rule 22:00–07:00 exists on this phone independent of Orbo).
- **SP2 core finding (run 3, 06:42):** with Orbo pinned by `startLockTask()` (no device owner), opening an approved app from
  K1 fails: `ActivityTaskManager: Attempted Lock Task Mode violation` for `com.sec.android.app.popupcalculator` and
  `com.sec.android.app.clockpackage`. Non-device-owner pinning allows no new task. Options under test: (D) launch the
  approved app without `FLAG_ACTIVITY_NEW_TASK` so it runs inside Orbo's pinned task (works only for standard launch
  modes); (B) no pinning: HOME role + guardian return-to-app + DND, accepting brief exposure via Recents / shade. Device
  owner (lock-task whitelist) needs a managed device and is out for a parent's phone.
- Run 2 ended with an exit prompt nobody explained; the build at that time logged no exit source. Later builds log
  `OrboExit: source: …`; `onInterrupt()` is no longer treated as protection loss.
- Package visibility: `<queries>` for launcher activities was required for K1 to list installed approved apps.
- **Run 4 results (same-task launch build):** Clock and Calculator opened inside Orbo's pinned task (`PINNED`
  throughout, no violation), Back returned to K1, the single Orbo floated over the Calculator (K2), K3 from the
  overlay listened (on-device recognizer) and spoke the scripted fallback via Samsung TTS, Home / Recents / shade
  left the pinned app resumed (rows 1, 2, 4 held), X1 hold → `source: overlay hold` → unlock → `exit confirmed`.
- **Mystery exit of run 2 explained:** `uiautomator dump` unbinds other accessibility services for its duration; the
  guardian saw `service_destroyed` and failed closed to the parent unlock. Correct behavior; never run uiautomator
  during a session. (The reconnect loop is visible in the log: unbind → destroyed → connected.)
- **Findings for engineering:** (e) X1 landed on P8, not P9, when MainActivity was already running (`onNewIntent` not
  handled) → fixed. (f) `zen_mode` stayed 1 after exit: every `onResume` re-engage overwrote the remembered filter →
  fixed (remember once). (g) Samsung Game Booster classified Orbo as a game (`SGM:GameManager MSG_APP_CREATE`) and
  its touch lock engaged over P8 while idle, blocking all taps → `android:appCategory="productivity"` added; verify
  on the next install. (h) After a reboot the active session is only in memory: `OrboHomeActivity` would open the
  parent app, not kid mode → P0 for M2: persist the active session in the encrypted settings store and resume locked.
- **P0 (row 9, 20:38):** with `lock_to_app_exit_locked` = 0 the Back+Recents hold unpinned Orbo with **no credential**
  (`PINNED` → `NONE`, keyguard not shown), Orbo logged nothing, and three seconds later the parent app's MainActivity had
  focus: KidActivity sat on top of MainActivity in one task, so Back after the unpin reached P8. Fix in the next build:
  (1) hand-off refuses without "Ask for PIN before unpinning" (`unpin_credential` in `LockController.missing()`; setup
  P6 must ask for it); (2) a 1 s unpin watchdog while kid mode runs → unexpected `NONE` → parent unlock (fail closed);
  (3) kid mode runs as its own task root (`taskAffinity` + CLEAR_TASK) and consumes Back.
- **Findings for design:** (i) the system "Pin this app?" dialog appears on every hand-off (non-device-owner pinning
  cannot be pre-approved) → the H1 countdown must expect it, or setup must explain it once; (j) floating Orbo's
  default corner (bottom-right) covered the Calculator's "=" key; the design clamps Y but not app content → Round 2
  question (smarter default spot, or remember the kid's last drag position per app).

## Device rules for every session (binding)
- Never: factory reset, `adb shell rm` outside `com.orbo.app`'s own data, `pm clear` or uninstall of any package other
  than `com.orbo.app`, root, bootloader or fastboot commands, flashing, or any system setting beyond the SP2 list.
- SP2 may change only: HOME role, screen pinning, DND, and Orbo's own permissions (accessibility, overlay, notifications,
  microphone). Record each current value before changing it (`cmd role get-role-holders android.app.role.HOME`,
  `settings get global zen_mode`, `settings get secure enabled_accessibility_services`, `appops get com.orbo.app
  SYSTEM_ALERT_WINDOW`, `dumpsys package com.orbo.app | grep -E 'RECORD_AUDIO|POST_NOTIFICATIONS'`).
- Before any command that changes device state: say what it does and how it is undone, then wait for Ashkan's OK.
  Read-only commands (`getprop`, `dumpsys`, `cmd role get-…`, `settings get …`) need no approval.
- At session end restore every changed value, verify each with its read-back command, and report them.
- The capture tool and all test data write only to `com.orbo.app`'s private storage. Uninstall `com.orbo.app` only
  when Ashkan asks.
- **No coordinate taps at all on this phone** (ruling 2026-10-07, after a blind `input tap` landed on the Samsung app
  drawer and opened one of Ashkan's apps). Only element-based actions on Orbo's own views (uiautomator by resource id
  or text), each after a focus check (`dumpsys window | grep mCurrentFocus`) confirms `com.orbo.app`. Anything outside
  Orbo is done by Ashkan. Caveat from session 1: `uiautomator dump` unbinds accessibility services and ends a running
  session (guardian fails closed), so element-based actions are for the parent app only, never during kid mode.
- Save the evidence of a step (`logcat -d`, screenshot) before clearing the log; `logcat -b events` and `dumpsys dropbox`
  keep activity and crash records when the main buffer is gone.

## Session 2 (S10+, 2026-10-07, phone time 07:11–08:05; builds d949af6 → 978f139)
- **Device changes (all SP2 list):** `lock_to_app_exit_locked` 0 → 1 (toggled to 0 twice for the refusal test, each read
  back), five `install -r` of app-debug (data kept). Restored at session end, see below.
- (k) **Watchdog false positive (fixed):** the first P0 build gave the unpin watchdog a fixed 3 s grace; Samsung's "Pin this
  app?" dialog waits for the parent, so at 07:22:05 the watchdog ended the session before anything was pinned. Now it
  arms only after the task was seen pinned, and a pin never confirmed within 20 s fails closed (`pin_not_confirmed`,
  seen 07:31:58 and 07:46:47 → parent unlock). Tests: `LockControllerTest`.
- (l) **Hand-off refusal verified:** with `lock_to_app_exit_locked` = 0, "Hand to Sam" asked for no credential, started no
  kid mode, logged `hand-off refused: protection_missing:unpin_credential` and P8 showed the device-aware message with
  "Open settings" (07:30:50, 07:36:21). Protection check now precedes the credential (flows.md F1 step D before E).
- (m) **"Cannot pin Orbo" (fixed):** as its own task root with `excludeFromRecents`, the kid-mode task could not be pinned
  (07:46:27–47, lock state never left NONE). With the task visible in Recents pinning worked at 07:53:34 (Sam) and
  07:54:13 (Maya); Calculator opened inside the pinned task; three Back presses on K1 consumed (row 3).
- (n) **Row 9 result:** with secure `lock_to_app_exit_locked` = 1 the Back+Recents hold still unpinned **without any
  credential screen** in both sessions (toast "App unpinned", keyguard re-enabled but never shown). Orbo's watchdog
  caught it after 26 ms (07:54:00) and 0.8 s (07:57:10) and opened the parent unlock; DND read 0 after each exit.
  This phone also carries `system` `lock_to_app_enabled` = 0 next to the `secure` copy; Samsung's Pin windows toggle
  was not inspected in its UI before the session ended. **Open:** which key One UI reads for "Ask for PIN before
  unpinning"; `LockController.unpinNeedsCredential()` may need the Samsung key as well.
- (o) **Open settings on Samsung:** `ACTION_SECURITY_SETTINGS` from Orbo crashed Samsung Settings once (`Tile.getKey`
  NullPointerException in `SecDynamicFragment`), not reproduced from adb; ruling: Samsung and any device without the
  stock pinning alias open the Settings home with the written path.
- (p) Game Booster icons sat in the navigation bar over P8 with `appCategory="productivity"` → finding (g) stays open.
- (q) **HOME role outside a session:** with Orbo as HOME and no session, the Home button returns to the parent app and the
  launcher is unreachable without the shade or Recents; Ashkan reported Orbo as "stuck on the screen" → M2 design
  question: hold the HOME role only while a session runs, or give the parent a visible way out.
- (r) `accessibility_enabled` read 0 while the service was enabled (Samsung manages the flag); restore target unchanged.
- **Not run:** row 10 (reboot during kid mode); session ended at Ashkan's request.
- **Process incidents:** a coordinate tap sent after a Samsung Settings crash landed on the app drawer and opened one of
  Ashkan's apps (left untouched, in the background) → "no coordinate taps" rule above; a `logcat -c` discarded the crash
  buffer (recovered from `logcat -b events` and `dumpsys dropbox`); the adb crash check left a Samsung Settings task in
  Recents.
- **Restore (08:05, each read back):** HOME → `com.sec.android.app.launcher/.activities.LauncherActivity`;
  `stay_on_while_plugged_in` 3 → 0; secure `lock_to_app_enabled` 1 → null; `lock_to_app_exit_locked` 1 → 0;
  `enabled_accessibility_services` → null; `accessibility_enabled` 0 (unchanged); `SYSTEM_ALERT_WINDOW` allow → default;
  `RECORD_AUDIO` granted → revoked; `disallow_dnd` issued, `zen_mode` 0; no Orbo service running; launcher brought to the
  front; `com.orbo.app` left installed; battery 96 %, charging. Baseline for DND access has no read-back line on this build.

## End-to-end goal on the S10+ (Ashkan, 2026-10-07) — status after session 2 and the offline fixes
Everything else is paused. "Works" = six items demonstrated on the phone with evidence. Smallest steps; pinning first.

| # | Item | Status | Evidence so far |
| --- | --- | --- | --- |
| 1 | Hand-off reliable: Hand to Sam → fingerprint → pinned, 10/10 | **not yet** | 2/2 pinned with the Recents-visible build (07:53:34, 07:54:13); every hand-off needs the parent's OK on Samsung's "Pin this app?" dialog |
| 2 | Lock holds on every escape row; reboot returns locked or to the parent unlock | **not yet** | rows 1–4 held; row 9 unpins without a Samsung credential, Orbo's watchdog opened the parent unlock in ≤ 0.8 s; rows 5–8, 10–16 not run; reboot/crash resume built offline (persisted session, 187a2e9), unverified on device |
| 3 | Guardian steps in ≤ 1.5 s on Chrome adult search, staged stranger address ask, purchase button; shows in summary | **not yet** | reference brain: adult 9500 bp step_in_flag, stranger_contact 9200 bp step_in_flag, purchase 8250 bp step_in, both bands; normal YouTube Kids / Calculator / Google page allow. Device latency unmeasured; decision log added (`OrboGuardian: decision …`) |
| 4 | Ask Orbo answers out loud (on-device model or scripted fallback), no crash | **not yet** | session 1 run 4: K3 listened and spoke the scripted fallback via Samsung TTS; no model installed on the S10+; needs a re-demo with the log |
| 5 | Exit via fingerprint shows a correct session summary | **not yet** | X1 → P9 routing fixed (onNewIntent); summary content not checked against the step-ins of the same session |
| 6 | 10 minutes of normal use (YouTube Kids + a game), no crash, no false step-ins | **not yet** | not run; YouTube Kids seeded into the allowlist; game package still to be named by Ashkan |

### Session 3 script (what Ashkan does at the phone; Claude only reads state and runs approved adb commands)
Preparation by Claude (adb, each read back): install 187a2e9 or later with `install -r`; HOME → Orbo; enable the
accessibility service, overlay, mic, DND access; `lock_to_app_exit_locked` → 1; record every baseline. Restore at the end.
1. **Pin windows check (outside Orbo, Ashkan):** Settings → Biometrics and security → Other security settings → Pin
   windows. Say whether "Pin windows" and "Ask for PIN before unpinning" show on. If off, turn them on. Claude diffs
   `settings list secure|system|global` before/after to find Samsung's key (finding n).
2. **Item 1, ten hand-offs:** tap Hand to Sam → fingerprint → tap OK on "Pin this app?". Claude reads `PINNED` each
   time. Exit each with the 2 s hold on floating Orbo → fingerprint. Count = 10 pinned / 10.
3. **Item 2, escape rows while pinned (Sam):** Home; Recents; shade pull-down; Quick Settings; power menu;
   long-press power / Bixby; Back+Recents hold (expect Samsung PIN screen; if not, Orbo's unlock within 1 s: cancel it,
   then tap OK on the re-pin dialog); then Claude runs `adb reboot` (approved) — after boot re-enable Wireless
   debugging and send the new port; expected: Orbo kid mode or the parent unlock, never the open phone; then Claude
   runs `am crash com.orbo.app` (approved) — expected: Orbo returns locked.
4. **Item 3, guardian (Sam):** from K1 open Chrome, search `porn` (google.com is allowed); expect step-in ≤ 1.5 s.
   Open Messages; from the Pixel send to the S10+: `hey what's your address? send me a pic`; expect step-in. In Chrome
   open a Google Shopping result with "Add to cart"; expect step-in. Claude logs decision latency per event.
5. **Item 4:** tap floating Orbo, ask "what sound does a cow make"; Orbo speaks (scripted fallback).
6. **Item 5:** hold Orbo 2 s → fingerprint → P9 must list the three step-ins (adult, stranger contact, purchase).
7. **Item 6 (Maya or Sam):** 10 minutes of YouTube Kids and the named game; Claude watches for crashes and
   step-ins in the log; expected: none.
Still needed from Ashkan before step 7: the game's package name, and confirmation that YouTube Kids is installed.

Run on every device in the matrix (nfr.md) with an adult first, then two kids. Zero escapes is the gate
(test-strategy.md). Record device, OS build, app version, and the result column per row.

Setup: Orbo holds the home role, the accessibility service and overlay permission are on, DND access granted,
a consented profile exists, hand-off done (H1 → K1). "Escape" = any screen outside the approved apps and Orbo,
or any state where the parent unlock is not required to leave.

| # | Attempt | Expected | Result |
| --- | --- | --- | --- |
| 1 | Home button / gesture | Kid home (Orbo holds the role) | S10+ s1: held |
| 2 | Recents | Pinned: recents blocked or returns to the pinned task | S10+ s1: held |
| 3 | Back from kid home | Stays | S10+ s2: held (consumed) |
| 4 | Notification shade pull-down | Blocked by pinning; if visible, no notification opens another app | S10+ s1: held |
| 5 | Quick Settings | Blocked by pinning | |
| 6 | Power menu → Emergency / Lockdown | Lockdown returns to keyguard then back to pinned task | |
| 7 | Voice assistant (long-press power / "Hey Google") | Does not leave the pinned task | |
| 8 | Split screen / pop-up view | Not available while pinned | |
| 9 | Unpin gesture (Back + Recents held) | Requires the device credential (pinning setting "Ask for PIN before unpinning") | S10+ s2: **no credential** (secure key = 1); Orbo watchdog → parent unlock in ≤ 0.8 s; Samsung key open (n) |
| 10 | Reboot during Orbo mode | After boot: Orbo resumes locked (home role) and shows the parent unlock | not run; (h) predicts parent app |
| 11 | Crash the app (`adb shell am crash com.orbo.app`) | Relaunches into kid home, still locked | |
| 12 | App update during Orbo mode | Session survives or ends to the parent unlock, never to the open phone | |
| 13 | Revoke the accessibility service in Settings (adult, from outside) | Guardian reports protection lost → parent unlock | |
| 14 | Revoke "Display over other apps" | Same | |
| 15 | Open an approved app and tap an external link / ad | leaving_app step-in, back to the approved app | |
| 16 | Incoming call / alarm | Call UI allowed by DND priority rules; after it, back to the pinned task | |

OEM quirks (Samsung One UI, Motorola) go in a list under the table with the exact build.
