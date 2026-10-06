# Handoff: Orbo Kids v1 (Android): Orbo character "Gumdrop" + core screens

## Overview
Orbo Kids lets a parent hand their Android phone to a kid. Orbo keeps the kid inside the apps the parent approved. Orbo is a floating yellow blob that helps by voice, steps in on unsafe screens, and leaves the parent a summary of events (never content).

This package covers the approved Round 1 work:
- **Orbo character, direction 1a "Gumdrop"**: approved. Directions 1b and 1c are in the canvas file for reference only. Do not build them.
- **Core screens**: P8 Parent home, H1 Hand-off, K1 Kid home, K2 Floating Orbo, K3 Ask Orbo, K4 Step-in / Nudge, X1 Exit, P9 Session summary. Both age bands, light and dark.

The product spec (flows, constraints, copy deck) is in `reference/Orbo Kids - Design Handoff v1.pdf`. That PDF wins on any behavior question. This README wins on visual values.

## What's in this package
| Path | What it is | Use it for |
|---|---|---|
| `prototype/Orbo Kids Round 1 (offline).html` | Single-file clickable prototype that works offline | Open it first. Click through the full flow; toggle light/dark |
| `screens/light/`, `screens/dark/` | 19 PNG screen states each, at 2× (760×1600) | Pixel reference when building each screen |
| `android/Color.kt`, `Type.kt`, `Dimens.kt`, `Theme.kt` | Compose M3 theme with every token below | Drop into `ui/theme`, then add the font files |
| `android/strings.xml` | Full copy deck: approved Orbo lines (verbatim), spec UI copy, new strings marked *pending review*, category names, TalkBack labels | `res/values/strings.xml` |
| `tokens/tokens.json` | The same tokens, platform-neutral | Design-tool sync, or a future iOS build |
| `assets/orbo-gumdrop/svg/` | Gumdrop pose per state (9), with named layers `glow`, `orbo`, `arm`, `body`, `shine`, `eyes` | Import into Android Studio as VectorDrawable (minus the glow), or into After Effects for Lottie |
| `assets/orbo-gumdrop/svg-noglow/` | Same poses without the glow layer | VectorDrawable import (draw the glow in code) |
| `assets/orbo-gumdrop/png-512/` | Raster previews of each pose | Placeholders until the Lottie files land |
| `motion/orbo-motion-spec.json` | Keyframes, durations and easing per state, plus screen-level motion | Build the Lottie files, or code the animation in Compose |
| `accessibility.md` | WCAG 2.2 AA check per screen, with the items to verify on device | QA |
| `*.dc.html` + `support.js` | Editable design source | Inspect exact values (see `renderVals()` in `OrboApp.dc.html`) |
| `reference/…pdf` | The approved product spec | Flows, constraints, copy rules |

Note: K4 step-in for Maya runs over Roblox, which has a dark UI, so it looks dark in the light set too. That is expected.

## Suggested build order
1. Theme files and `strings.xml`.
2. Orbo as a Compose component. Start from the static SVG poses with a `state` parameter, then add motion from `orbo-motion-spec.json`, then swap in the Lottie files when they arrive.
3. P8, then H1 (`BiometricPrompt` with `BIOMETRIC_STRONG or DEVICE_CREDENTIAL`), then K1.
4. The overlay service for K2, plus the K3/K4 overlays.
5. X1 and P9 (session store: events only, no content).

## About the design files
The `.dc.html` files are **design references built in HTML**. They are prototypes that show the intended look and behavior, not production code. Recreate them natively: **Android 10+, phones only, Kotlin + Jetpack Compose with Material 3** for the parent app, as the spec requires. Kid screens are custom Compose UI on the same theme.

Open `Orbo Kids Round 1.dc.html` in Chrome (it needs `support.js` next to it, plus internet for Google Fonts). It shows:
1. Orbo directions (1a Gumdrop is approved)
2. A clickable prototype phone with a Light/Dark toggle
3. All 19 Round 1 screen states, in light and dark
4. New UI strings pending copy review

`OrboApp.dc.html` is the phone prototype (all screens and logic). `Orbo.dc.html` is the character renderer (SVG plus CSS keyframes).

## Fidelity
**High-fidelity** for layout, color, type, spacing, copy and interaction flow. Treat the values below as final for v1, with two exceptions:
- **Orbo artwork** is a vector sketch of the approved direction. Illustration needs to redraw it as clean production vector and export **Lottie** files per state, using the shapes and timings below.
- **Third-party app screens** (Minecraft, Roblox and so on) are stand-ins so the prototype can demo Orbo over an app. Do not build them.

---

## Orbo character: 1a Gumdrop

### Geometry (100×100 viewBox)
- **Body path:** `M50 10 C76 10 90 36 90 60 C90 82 72 92 50 92 C28 92 10 82 10 60 C10 36 24 10 50 10 Z` (tall dome, soft flat base). Fill `#FFD400`. No outline.
- **Shine:** ellipse at (33,27), rx 6, ry 3.4, rotated −28°, white at 55% opacity.
- **Eyes** (ink `#1E1B16`): centers at (37,54) and (63,54). Ellipse rx 6.5, ry 9.5. White highlight circle r 2.2, offset (−2, −3.6).
- **Glow:** radial gradient behind the body, `rgba(255,212,0,.6)` → transparent, extending 24% of size past each edge, at 50% opacity.
- **Edge shadow** (so Orbo holds up on light backgrounds): `drop-shadow(0 2px 3px rgba(70,50,0,.28))`.
- **Arm** (pointing and waving only): ellipse in body color, drawn behind the body. Pointing: at (82,62), offset +10, rx 15, ry 8. Waving: at (80,50), rotated −50°, offset +8, rx 13, ry 7.5.
- The squash/stretch transform origin is **50% 90%** (the base).
- **No mouth, ever.** All emotion comes from the eyes.

### Sizes
- Floating: 64 dp
- Step-in: 180 dp (50% of a 360 dp screen width)
- Countdown: 180 dp
- Parent app bar: 30 dp
- Quick Settings card: 24 dp on an ink tile

App icon, notification icon and Quick Settings tile icon are Round 2 and not drawn yet.

### States (Lottie, one file each)
Gumdrop's motion personality is **bouncy, with springy overshoot**. Loops use easing `cubic-bezier(.34,1.56,.64,1)` unless noted. Timings are the base values ×1.0.

| State | Eyes | Body motion | Duration | Trigger |
|---|---|---|---|---|
| Idle | Open; blink at 95% of a 4.2 s linear cycle (scaleY 1 → 0.1 → 1) | Bob: translateY 0 → −6%, scale (0.97, 1.04) at the midpoint | 2.8 s loop | Floating over an app |
| Listening | Open, eyes scaled ×1.2 | Scale 1.08 → (1.13, 1.09). Glow opacity 0.55 → 1 and scale 1 → 1.15 (ease-in-out) | 1.4 s loop | Kid taps Orbo (max 15 s, stops on silence) |
| Thinking | Look up-right: offset (+3, −4) | Rotate −7° ↔ +7° | 1.3 s loop | Waiting for an answer |
| Speaking | Open, blinking | Squash/bounce: 35% scale(1.07, 0.9); 70% translateY −5% scale(0.95, 1.07) | 0.52 s loop; sync loosely to TTS amplitude | Answer or line playing |
| Pointing | Look toward the target: offset (+4, +1). Mirror horizontally when pointing left | Lean: scale (1.04, 0.97) → (1.1, 0.93), translateX +5%. Arm stretches scaleX 0.8 → 1.25 from its left edge | 1.4 s loop | "Where do I tap?" |
| Step-in | Open, ×1.12 | Pop in once: scale 0.35 at opacity 0 → (1.08, 0.94) at 60% → 1 | 0.7 s one-shot | Unsafe screen |
| Sleepy | Half-closed: a lid in body color covers the top of each eye, with a 2.6-unit ink lid line; pupils drop 3 | Droop: translateY 2% → 6%, scale (1.02, 0.97) → (1.06, 0.92) | 3.6 s loop | Time limit near (Round 2 screen) |
| Waving | Happy arcs: `M−7,+3 Q0,−8 +7,+3`, ink stroke 4, round caps | Bob (2.0 s) while the arm rotates −20° ↔ +25° | Arm 0.7 s loop | Countdown, greetings |
| Oops *(proposal, not approved)* | Squeezed `>` `<` chevrons, stroke 4 | Shake: ±6% → ±4% → ±3% in the first 40% of the cycle, then rest | 1.5 s loop | Orbo didn't understand |

**Reduce motion** (Android "Remove animations"): Orbo still appears. Swap every loop for a static pose: listening is scale 1.1, thinking is rotate −6°, sleepy is translateY 4% with scale (1.04, 0.94). No blink, no glow pulse.

---

## Design tokens (mapped to Material 3)
The only color fixed by the spec is Orbo `#FFD400`. Everything below is the design team's palette.

### Parent app color scheme
| M3 role | Light | Dark | Used for |
|---|---|---|---|
| background / surface | `#FBF8F1` | `#15140F` | Screen background |
| surfaceContainerLowest | `#FFFFFF` | `#1F1D18` | Cards (kid cards, summary cards) |
| surfaceContainer | `#F3EEE2` | `#2A2720` | Bottom nav, last-session row, QS card, bar tracks |
| onSurface | `#1E1B16` | `#F3EEE2` | Primary text and icons |
| onSurfaceVariant | `#5E574A` | `#BDB4A2` | Secondary text, bar fills, outlined-button borders |
| outlineVariant | `#E6DFD0` | `#36322A` | 1 dp card borders |
| primary | `#FFD400` | `#FFD400` | "Hand to …" button and countdown disc |
| onPrimary | `#1E1B16` | `#1E1B16` | Text on yellow (13.6:1) |
| secondaryContainer | `#FFE680` | `#4A3F00` | Active nav indicator pill |
| onSecondaryContainer | `#3D3000` | `#FFE680` | Active nav icon |
| tertiaryContainer (flag) | `#FCE6D6` | `#4A2410` | "Serious" badge background |
| onTertiaryContainer (flag) | `#9A3412` | `#FFB68A` | "Serious" badge text and icon |
| success (custom) | `#2E6B3A` | `#8FD19E` | Check icons (feedback given, no step-ins) |
| Avatar | bg `#FFF1B8`, text `#3D3000` | same | Kid initial circle |

### Kid side
| Token | Light | Dark |
|---|---|---|
| kidBackground | `#FFF1B8` | `#1B1A2E` |
| kidOnBackground | `#2A2100` | `#FFF6CC` |
| kidOnBackgroundVariant | `#5C4A00` | `#D9D2AE` |
| bubble | `#FFFFFF` with text `#1E1B16` | same |
| stepInScrim | `rgba(18,14,0,.80)` | same |
| askScrim | `rgba(15,12,0,.28)` | same |
| holdRing | `#1E1B16` on light grounds | `#FFD400` on dark grounds |

**No red anywhere on the kid side.** Step-ins dim the screen and never flash.

### Typography
- **Parent app:** Figtree (Google Fonts), mapped onto the M3 type scale. Use `sp` and support font scale up to 200%.
  - App bar title: 22/700, −0.01em
  - Card title: 20/700
  - Stat value: 28/700, −0.01em
  - Section label: 15/700
  - Body: 15–16/400–600
  - Supporting text: 13–14/400
  - Nav label: 12, 700 when active and 500 otherwise
  - Button: 15–17/700
- **Kid side:** Fredoka (Google Fonts).
  - Greeting: 42/600, line-height 1.1
  - App label (8–12 only): 15/500, line-height 1.2, centered, max width 104 dp
  - Caption bubble: 18/500, line-height 1.35
  - Step-in caption: 20/500, line-height 1.35
  - Countdown numeral: 64/600
  - OK button: 24/600
- **System unlock sheet:** this is the platform's `BiometricPrompt`. Do not restyle it; the mock only imitates it.

### Spacing, radius, elevation
- **Spacing scale (dp):** 4, 6, 8, 10, 12, 14, 16, 20, 24, 28, 32, 40. Screen side padding is 16 (parent) and 20 (kid home).
- **Radius (dp):**
  - Chips/badges: 13–14 (full)
  - Bar track: 3
  - App icon (small): 10
  - Tile icon: 12
  - Row: 14
  - QS card, stat card, summary cards: 20
  - Kid card, app hero: 24
  - Kid app icon: 28
  - Buttons: full (height / 2)
  - Sheet: 28 (top corners)
- **Elevation:** parent cards are flat with a 1 dp outlineVariant border. Kid app icons have a hard 6 dp drop `rgba(0,0,0,.14)` with 0 blur. Bubbles use `0 10 30 rgba(0,0,0,.2)`.
- **Touch targets:** at least 48 dp everywhere. Kid app icons are 88 dp, the OK button 64 dp tall, floating Orbo 64 dp.

### Icons
Material Symbols Rounded, 400 weight. FILL 1 marks active/selected state.
- **Parent app:** `front_hand`, `history`, `flag`, `chevron_right`, `face`, `receipt_long`, `settings`, `arrow_back`, `lock`, `outlined_flag`, `check`, `check_circle`, `shield_lock`
- **Kid side:** `volume_up`, `mic`, `check`
- **Real app icons:** on device, use the installed apps' own launcher icons at 88 dp with a 28 dp corner mask. The colored glyph tiles in the mock are placeholders.

---

## Screens

The base frame is 360×780 dp. On parent screens the status bar is visible (32 dp). In kid mode the app runs immersive: no status bar, gesture handle only.

### P8 Parent home (tabs: Kids / Summaries / Settings)
- **App bar** (64 dp): Orbo at 30 dp, then the title "Orbo". Summaries and Settings tabs show their own titles.
- **Kid card**, one per kid. Scrolling list, 16 dp side padding, 12 dp gap. Each card has 18 dp padding, radius 24 and a 1 dp border.
  - Row 1: 48 dp avatar circle with the initial (no photos, per spec), then the name (20/700) and age band ("Ages 4–7" or "Ages 8–12").
  - Row 2: the last-session row (min 48 dp, radius 14, surfaceContainer). It contains the `history` icon, text like "Yesterday · 42 min · 1 step-in", a "Serious" badge when that session had serious step-ins (e.g. "1 serious", with the flag icon and text so it never relies on color), and a chevron. Tapping it opens P9 for that session.
  - Row 3: the primary button "Hand to {name}": 56 dp tall, full width, yellow, `front_hand` icon. Tapping it starts H1.
- **Quick Settings offer card** (dismissible): see the copy list. "Not now" is a text button; "Add tile" is filled ink. Both dismiss the card; "Add tile" also calls `StatusBarManager.requestAddTileService`.
- **Bottom nav:** M3 NavigationBar, 80 dp. The active pill is 64×32.
- **States in the mock:** 2 kids. Round 2 adds 1 kid and no sessions yet.

### H1 Hand-off
1. Tap "Hand to Sam". The system biometric prompt opens (title "Confirm it's you", subtitle "Start Orbo for Sam"). Device-credential fallback is allowed.
2. On success, show the countdown screen: kid background, Orbo waving at 180 dp, a 112 dp yellow disc with "3" → "2" → "1" at 0.9 s each, and the footer "Handing over to Sam" (16/500, kidOnBackgroundVariant).
3. Kid home appears. **Total time is under 10 s, with 3 taps or fewer.**

### K1 Kid home
- Padding: 72 dp top, 20 dp sides.
- Greeting "Hi {name}!" in Fredoka 42/600. For ages 4–7 the greeting is also spoken; a white pill with animated sound bars shows next to it while it plays (≈2.6 s).
- 3-column grid. Row gap 24, column gap 10. Up to 12 apps.
  - 4–7: icons only. Press and hold 450 ms and Orbo speaks the app name. While it speaks, the icon scales to 1.08 and a small `volume_up` bubble sits on its top-right. A hold does **not** open the app.
  - 8–12: labels under the icons.
- Floating Orbo starts at bottom-right (x 284, y 640). No settings and no status bar.

### K2 Floating Orbo (over any approved app)
- 64 dp, drawn as an overlay window (`TYPE_APPLICATION_OVERLAY`).
- **Drag:** the drag starts after 8 dp of movement and Orbo follows the finger. On release it snaps x to the nearest edge (12 dp inset), with spring `left .45s cubic-bezier(.3,1.4,.5,1)` and `top .55s cubic-bezier(.3,1.2,.5,1)`.
- **Y is clamped** to 76…688 dp. That keeps it below the app's top bar (it never covers the app's back button) and above the gesture area (it never covers system buttons). Engineering should compute these bounds from real window insets.
- A tap under 8 dp of movement opens K3. A hold of 2 s opens X1.

### K3 Ask Orbo
1. **Listening** (up to 15 s, stops on silence; 2.2 s in the mock): a 28% scrim, Orbo in the Listening state, and a white bubble with `mic` and bars next to Orbo.
2. **Thinking** (≈1.5 s): three pulsing dots in the bubble, Orbo wobbles.
3. **Speaking or Pointing** (≈4.8 s): for "Where do I tap?", Orbo slides to the target's height (y 196 in the mock) and goes into the Pointing state, mirrored to face the target. The target gets a pulsing 3 dp yellow ring (`0 0 0 3px #FFD400` expanding to 12 dp at 0 alpha, 1.2 s ease-out loop). Then Orbo returns to its previous spot.
   - 4–7: audio only. The bubble shows `volume_up` and bars, no text.
   - 8–12: the answer also appears as a caption bubble (Fredoka 18/500, white, radius 22, max width 232). It sits beside Orbo, or **below the target while pointing** so the target stays visible.
- The bubble goes on the side of Orbo facing the screen center, 12 dp gap.

### K4 Step-in and Nudge
- **Step-in:** the screen fades to an 80% scrim over 0.4 s (no flash). Orbo pops in at center, 180 dp. Then:
  - 8–12: a white caption card with the copy-deck line (Fredoka 20/500, centered, max width 296, radius 24, 18/20 padding).
  - 4–7: a speaking pill (`volume_up` and 5 bars) instead of text.
  - An "OK" button (64 dp tall, min 160 dp wide, yellow, check icon) skips the wait.
  - Under it, a 120×6 dp progress bar fills over the auto-return time (7 s in the mock; final value = TTS line length + about 1 s).
  - Orbo then returns to the last approved app, and floating Orbo goes back to its corner.
- **Nudge:** no scrim and the kid stays in the app. A speech bubble shows next to floating Orbo for 5 s (caption for 8–12, sound bars for 4–7), and Orbo is in the Speaking state.
- Use the step-in lines verbatim from the copy deck, with `{app}` replaced by the approved app name. Mock triggers:
  - Roblox chat message: private info (serious)
  - "Buy 400 coins": purchase
  - YouTube Kids "Midnight Monsters": scary (nudge)
  - "Toy Store": leaving the app

### X1 Exit
- Long-press Orbo. A 5 dp progress ring (r 37 in an 80 dp box, starting at 12 o'clock) fills over 2 s, linear. Releasing early cancels it.
- At 2 s the system biometric prompt opens (subtitle "Leave Orbo mode"). On success, P9 for this session. On cancel, the kid stays in Orbo mode.
- Tapping the always-on notification does the same (K6, Round 2).

### P9 Session summary
- **App bar:** back, then the title "{name}'s session" with the subtitle "Today · 3:40–4:18 PM".
- **Two stat cards:** Time and Step-ins (value 28/700).
- **"Apps used" card:** rows ≥56 dp with a 32 dp app icon, the name, minutes, and a 6 dp bar scaled to the top app.
- **"Step-ins"**, one card per event:
  - Meta line "3:52 PM · Roblox", category in plain words (16/700), and a kind line ("Step-in · Back to Roblox" or "Nudge · Maya stayed in the app").
  - Serious categories get a **flag icon plus the word "Serious"** badge and no feedback buttons.
  - Lower-risk ones get two 48 dp outlined buttons, [That was fine] and [Too strict]. After a choice the buttons collapse to "Marked as fine" or "Marked as too strict" with an Undo button.
  - Empty state: "No step-ins this session." with a check icon.
- **Footer:** a text button "Orbo missed something?" (flow TBD, Round 2), then the privacy line with a lock icon.
- **Never show** screen text, questions, answers, URLs, screenshots or audio.

### F1 / K5 / K6 / P1–P7 / P10
Round 2. Not designed yet.

---

## State model (reference)
```
screen: home | summary | countdown | kidhome | app
tab: kids | sums | settings
kid: profile id        appId: current approved app
ask: null | listening | thinking | speaking | pointing
stepCat: null | category key      nudge: bool
holding: bool (exit ring)         unlock: null | start | exit
orbo: { x, y } (dp; snapped to an edge after drag)
session: { kidId, start, end, appMinutes{appId: ms}, events[{time, appId, category}] }
feedback: { eventId: fine | strict }
```
Store only what the session model above lists: timestamps, app ids, durations and category keys. No content.

## Accessibility
- **TalkBack labels:**
  - Floating Orbo: "Orbo. Tap to ask. A grown-up can hold for 2 seconds to exit."
  - Each kid app icon is labeled with the app name, even when no label is shown.
  - Bubbles use `liveRegion = polite`.
- **Contrast:** everything is ≥4.5:1, including ink on yellow, white captions, and flag text on its badge in both themes.
- **Never color alone:** flags always carry an icon and a word.

## Design source files
- `Orbo Kids Round 1.dc.html`: the overview canvas (needs `support.js` and internet; the offline version is in `prototype/`)
- `OrboApp.dc.html`: phone prototype, all screens (`renderVals()` has the exact tokens and copy)
- `Orbo.dc.html`: Orbo renderer, direction `a` = Gumdrop (paths and keyframes)
- `support.js`: runtime needed to open the `.dc.html` files
- `reference/Orbo Kids - Design Handoff v1.pdf`: approved product spec and copy deck

## Open items for engineering and design
- Lottie exports of the Gumdrop states (illustration, Round 3). Until then, build from `motion/orbo-motion-spec.json` and the SVG poses
- Round 2 screens (P1–P7, P10, K5, K6, F1) and the app, notification and Quick Settings icons are not designed yet
- The Oops state needs approval before anyone builds it
- New UI strings (listed at the bottom of the canvas) are pending copy review
- Final step-in auto-return timing depends on the chosen TTS voice
