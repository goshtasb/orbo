# ADR-009: iOS screen visibility — screen recording + Screen Time shields

## Status
Proposed (2026-10-06), recorded at Ashkan's request. Gated by Spike SP5 (iOS). Not started.

## Context
Ashkan: seeing app screens on iOS is a must. Predators pose as kids in apps like Roblox; kids search for adult
terms. Orbo must read chats, pages and searches to step in and flag. iOS gives third-party apps no
accessibility tree, no overlay, no way to run other apps inside ours, and Screen Time hands app selections
back as opaque tokens (no way to identify or launch an app from a token).

## Decision (proposed)
iOS Orbo = A + B + C.

**A. Screen recording + shields (primary).** During Orbo mode, Screen Time (`FamilyControls` +
`ManagedSettings`, `.all(except:)`) shields every app except Orbo. The parent or kid starts a ReplayKit
broadcast ("Start Orbo watch"); while it runs, approved apps unshield. A Broadcast Upload Extension samples
frames, runs Apple Vision text recognition on device, and feeds the text to the Orbo brain (KMP, same
rules as Android). Unsafe → shield the current app with an Orbo-branded `ShieldConfiguration` + local
notification + parent flag. Broadcast stops for any reason → shield everything again (fail closed).
Precedent: LivingRoom (App Store, Sept 2025) gates apps behind screen recording the same way, but uploads
screenshots to the cloud; Orbo analyzes on device only and sends nothing (Invariant 3).

**B. Safari Web Extension.** Reads page text and search terms in Safari directly; Apple's adult-website
filter (`ManagedSettings` web content) on; other browsers off the allowlist.

**C. In-app platform controls.** Setup walks parents through Roblox parental controls (age-based chat,
chat off by default under 9, global rollout Jan 2026) and Apple Communication Safety.

## Known limits
Red recording indicator always visible (acceptable: Invariant 5). No floating Orbo; step-in = shield screen +
notification. DRM apps (Disney+, Netflix) record black. v1 iOS checks text only (vision model won't fit the
~50 MB extension memory limit); Apple's on-device nudity detection for frames is unverified.

## Rejected
TLS interception / VPN filtering (breaks apps, can't read pinned chat, privacy harm); MDM supervision (gives no
screen content); jailbreak; cloud screenshot upload (Invariant 3).

## Spike SP5 exit criteria (1–2 weeks, test iPhone)
1. Extension applies a shield to the foreground app within 1.5 s of the unsafe frame.
2. Vision OCR + brain fit under the extension memory limit at ≥ 1 frame/s.
3. Battery ≤ 8%/h above baseline (nfr.md).
4. Broadcast stop → all apps shielded within 2 s.
5. App Review: Family Controls entitlement granted; no rejection on a TestFlight/internal build.

## Sources
[LivingRoom on App Store](https://apps.apple.com/us/app/livingroom-for-families/id6748762489) ·
[iPhone screenshot monitoring](https://www.techlockdown.com/articles/screenshot-monitoring-iphone) ·
[Apple forum: .all(except:)](https://developer.apple.com/forums/thread/750988) ·
[Apple forum: token → URL scheme](https://developer.apple.com/forums/thread/735602) ·
[Apple forum: broadcast extension limit](https://developer.apple.com/forums/thread/651367) ·
[Roblox age checks for chat](https://www.businesswire.com/news/home/20251118402513/en)
