# Accessibility check per screen (WCAG 2.2 AA)

Legend: ✅ met in design · ⚠️ engineering must verify on device

| Screen | Contrast | Targets ≥48dp | TalkBack | Not color-only | Text 200% | Reduce motion |
|---|---|---|---|---|---|---|
| P8 Parent home | ✅ ink on #FFD400 13.6:1; secondary #5E574A on #FBF8F1 6.6:1 | ✅ Hand button 56, rows 48, nav 80 | ✅ "Hand to {name}"; last-session row labeled "Last session: …" | ✅ flag badge = icon + "N serious" | ⚠️ cards grow vertically; last-session row wraps | n/a |
| H1 Unlock | System BiometricPrompt | System | System | System | System | n/a |
| H1 Countdown | ✅ ink on yellow disc | n/a (no input) | ✅ numeral in polite live region | ✅ | ✅ | ⚠️ Orbo static waving pose |
| K1 Kid home | ✅ #2A2100 on #FFF1B8 13.9:1; dark #FFF6CC on #1B1A2E 15:1 | ✅ icons 88 | ✅ each icon labeled with app name even when no visible label (4–7) | ✅ | ⚠️ 8–12 labels wrap to 2 lines | ⚠️ sound bars static |
| K2 Floating Orbo | ✅ ring ink/yellow by background | ✅ 64 | ✅ "Orbo. Tap to ask. A grown-up can hold for 2 seconds to exit." + custom actions: Ask, Exit (parent) | ✅ | n/a | ⚠️ idle static pose |
| K3 Ask Orbo | ✅ #1E1B16 on white bubble 17:1 | n/a | ✅ states announced: listening / thinking / speaking; 8–12 caption read | ✅ mic / dots / bars icons | ⚠️ caption max 232dp grows in height | ⚠️ point ring static |
| K4 Step-in | ✅ caption on white; OK ink on yellow | ✅ OK 64 × ≥160 | ✅ caption in live region; OK labeled | ✅ no red, no flash | ⚠️ caption grows | ⚠️ no pop; fade only |
| K4 Nudge | ✅ | n/a | ✅ live region | ✅ | ⚠️ | ⚠️ |
| X1 Exit | ✅ | ✅ | ⚠️ TalkBack users can't long-press reliably: expose "Exit Orbo mode (grown-up)" custom action that goes straight to BiometricPrompt | ✅ | n/a | ✅ ring still fills (it's progress, not decoration) |
| P9 Summary | ✅ flag #9A3412 on #FCE6D6 6.1:1; dark #FFB68A on #4A2410 7.4:1 | ✅ feedback buttons 48, Undo 48, back 48 | ✅ each event card merged into one node: "{time}, {app}, {category}, {kind}, serious" | ✅ "Serious" word + icon | ⚠️ stat cards stack at large scale | n/a |
