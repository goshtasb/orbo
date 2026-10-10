# System Architecture

The brain decides, the platform shells observe and act, and the relay is the only cloud piece.
v1 ships Android; iOS reuses the brain with a sandbox design (see "iOS" below).

## Components

```mermaid
flowchart LR
  subgraph Phone["Parent's phone (Android v1)"]
    direction TB
    subgraph Features
      setup[setup<br/>consent, profiles, allowlist]
      handoff[handoff<br/>start / exit Orbo mode]
      lock[lock<br/>launcher, DND, pinning]
      guardian[guardian<br/>accessibility observer]
      overlay[overlay<br/>floating Orbo]
      ask[ask<br/>tap-to-talk]
      summary[summary<br/>parent summary]
    end
    subgraph Shared["shared/"]
      brainBinding[brain binding]
      speech[speech: on-device STT / TTS]
      store[(encrypted store<br/>settings + summaries)]
      auth[parent auth<br/>BiometricPrompt]
      relayClient[relay client<br/>pinned TLS]
    end
    subgraph Brain["brain/ (Kotlin Multiplatform)"]
      rules[rule detector]
      model[model detector<br/>llama.cpp, open weights]
      engine[decision engine]
      policy[(policy data<br/>taxonomy, rules, lines)]
    end
  end
  relay[Orbo relay<br/>stateless, no logs of bodies]
  claude[Anthropic API<br/>Claude]
  cdn[(model host<br/>signed GGUF files)]

  guardian --> brainBinding --> engine
  ask --> brainBinding
  engine --> rules & model
  rules & engine --> policy
  overlay --> speech
  ask --> relayClient --> relay --> claude
  model -. download, verified .-> cdn
  handoff --> lock & auth
  summary --> store
```

## Module responsibilities

| Module | Owns | Never does |
| --- | --- | --- |
| `brain/` | Scoring, combining, thresholds, decisions, Orbo line choice, summary building | I/O, platform calls, network |
| `features/guardian` | Turning accessibility events into snapshots; acting on decisions | Deciding what is unsafe |
| `features/lock` | Launcher replacement, allowlist, Do Not Disturb, screen pinning | Talking to the kid |
| `features/overlay` | The floating Orbo, animation, tap target | Reading the screen |
| `features/ask` | Mic capture, routing a question through the brain, speaking the answer | Storing questions or answers |
| `features/summary` | Writing and showing the parent summary | Storing screen text |
| `features/setup` | Consent, profiles, allowlist, permission walkthrough | Starting Orbo mode without consent |
| `features/kiddevice` | Device role, parent PIN, kid-device setup, day session, always-on entry (amendment 003, ADR-019) | Reading screens, deciding what is unsafe |
| `relay/` | Authenticating installs, forwarding text questions to Claude, rate limits | Storing or logging bodies |

## Runtime

| Piece | Choice | Decision |
| --- | --- | --- |
| Shared brain | Kotlin Multiplatform, pure Kotlin | ADR-002 |
| On-device model | llama.cpp (Android NDK, iOS Metal), GGUF, Apache-2.0 weights, chosen by Spike 1 | ADR-003 |
| Android UI | Jetpack Compose, Hilt, min SDK 29 | ADR-002 |
| Cloud | Stateless relay (Cloudflare Workers or similar) → Claude Haiku | ADR-004 |
| Reference + eval | Python `brain-lab/` | ADR-002 |

## iOS (later, same brain)

iOS can't draw over or read other apps. The iOS shell keeps the child inside **Orbo World** (Orbo's own
browser, videos and activities). Screen Time (Family Controls, individual authorization) shields every
other app. The brain sees everything inside Orbo World. Requires Apple's Family Controls entitlement.
