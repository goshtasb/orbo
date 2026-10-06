# Flowcharts

## F1 — Hand-off: parent starts Orbo mode

```mermaid
flowchart TD
  A[Parent taps Orbo tile or app] --> B{Consent and profile set up?}
  B -- no --> S[Setup: notice, consent, kid profile, allowlist, permissions] --> C
  B -- yes --> C[Pick kid profile]
  C --> D{All permissions still granted?}
  D -- no --> P[Ask parent to re-grant; Orbo mode stays off] --> D
  D -- yes --> E[Parent confirms with biometric]
  E --> F[Lock on: Orbo launcher, allowlist, DND, persistent notice]
  F --> G[Orbo greets the kid and floats on screen]
```

## F2 — Guardian: every screen change

```mermaid
flowchart TD
  A[Screen changes] --> B{App on allowlist?}
  B -- no --> X[Step in: leaving_app] --> R[Return to last approved app]
  B -- yes --> C[Snapshot: package, URL, visible text in memory]
  C --> D[Rule detector]
  D --> E{Rules confident?}
  E -- unsafe --> H
  E -- unclear --> M[On-device model scores]
  M -- error or timeout --> FC[Fail closed: treat as unsafe] --> X
  M --> H[Decision engine: thresholds per age band]
  E -- clearly safe --> OK[Allow]
  H -- allow --> OK
  H -- nudge --> N[Orbo nudge line, kid stays]
  H -- step in --> SI[Cover screen, Orbo line] --> R
  H -- step in + flag --> SF[Same, and highlight in parent summary] --> R
  OK & N & SI & SF --> L[Session log: counts and categories only] --> Z[Drop snapshot]
```

## F3 — Ask Orbo: tap to talk

```mermaid
flowchart TD
  A[Kid taps Orbo] --> B[On-device speech to text]
  B --> C{Sensitive topic?}
  C -- yes --> S[Scripted gentle answer + parent flag]
  C -- no --> D{Cloud help on and question is hard?}
  D -- no --> L[On-device model answers]
  D -- yes --> R[Relay → Claude, text only]
  R -- error --> L
  L & R --> K{Answer passes safety check?}
  K -- no --> S
  K -- yes --> T[Orbo speaks the answer]
  S --> T
  T --> Z[Drop question and answer]
```

## F4 — Exit: parent takes the phone back

```mermaid
flowchart TD
  A[Parent taps exit on Orbo or notice] --> B[Biometric / device credential]
  B -- fail --> C[Stay in Orbo mode]
  B -- pass --> D[Lock off: normal launcher, DND restored]
  D --> E[Parent summary: time, apps, step-ins with one-line reasons]
```

## F5 — Failure paths (fail closed)

```mermaid
flowchart TD
  A[Accessibility service killed / permission revoked] --> X[End session to parent unlock screen]
  B[Overlay permission revoked] --> X
  C[App crash during Orbo mode] --> D[Restart into Orbo launcher, locked]
  E[Phone reboot during Orbo mode] --> D
  F[Model missing or corrupt] --> G[Rules only, stricter thresholds; notify parent at exit]
```
