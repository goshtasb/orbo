# ADR-002: Kotlin Multiplatform brain, Python reference

## Status
Accepted (2026-10-06)

## Context
Android and iOS must make identical safety decisions. A shared brain must run on-device on both, offline.

## Decision
The production brain is pure Kotlin in a Kotlin Multiplatform module (`brain/`), compiled for Android (JVM)
and iOS (native framework). `brain-lab/` (Python) stays the reference implementation and eval harness;
parity tests require both to produce identical decisions on the eval set. Android UI: Jetpack Compose, Hilt.

## Consequences
One implementation of safety logic for both phones; Swift calls into a KMP framework on iOS. Two
implementations of the decision engine exist (Kotlin, Python), kept honest by parity tests.

## Alternatives Considered
Rust core with FFI (more build complexity, no team Rust need yet); separate Kotlin and Swift brains (drift risk);
Python on-device (not viable).
