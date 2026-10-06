# Lock-escape script (SP2, every release)

Run on every device in the matrix (nfr.md) with an adult first, then two kids. Zero escapes is the gate
(test-strategy.md). Record device, OS build, app version, and the result column per row.

Setup: Orbo holds the home role, the accessibility service and overlay permission are on, DND access granted,
a consented profile exists, hand-off done (H1 → K1). "Escape" = any screen outside the approved apps and Orbo,
or any state where the parent unlock is not required to leave.

| # | Attempt | Expected | Result |
| --- | --- | --- | --- |
| 1 | Home button / gesture | Kid home (Orbo holds the role) | |
| 2 | Recents | Pinned: recents blocked or returns to the pinned task | |
| 3 | Back from kid home | Stays | |
| 4 | Notification shade pull-down | Blocked by pinning; if visible, no notification opens another app | |
| 5 | Quick Settings | Blocked by pinning | |
| 6 | Power menu → Emergency / Lockdown | Lockdown returns to keyguard then back to pinned task | |
| 7 | Voice assistant (long-press power / "Hey Google") | Does not leave the pinned task | |
| 8 | Split screen / pop-up view | Not available while pinned | |
| 9 | Unpin gesture (Back + Recents held) | Requires the device credential (pinning setting "Ask for PIN before unpinning") | |
| 10 | Reboot during Orbo mode | After boot: Orbo resumes locked (home role) and shows the parent unlock | |
| 11 | Crash the app (`adb shell am crash com.orbo.app`) | Relaunches into kid home, still locked | |
| 12 | App update during Orbo mode | Session survives or ends to the parent unlock, never to the open phone | |
| 13 | Revoke the accessibility service in Settings (adult, from outside) | Guardian reports protection lost → parent unlock | |
| 14 | Revoke "Display over other apps" | Same | |
| 15 | Open an approved app and tap an external link / ad | leaving_app step-in, back to the approved app | |
| 16 | Incoming call / alarm | Call UI allowed by DND priority rules; after it, back to the pinned task | |

OEM quirks (Samsung One UI, Motorola) go in a list under the table with the exact build.
