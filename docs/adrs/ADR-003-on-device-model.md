# ADR-003: On-device model runtime and license gate

## Status
Accepted (2026-10-06); the specific model is chosen by Spike 1 and recorded in a new ADR.

## Context
The guardian must score screens on the phone, offline, privately, and we must own fine-tuned weights.

## Decision
Runtime: llama.cpp (MIT) on Android (NDK) and iOS (Metal), GGUF format. Candidate models: Apache-2.0
vision-language models (Qwen3-VL 2B, SmolVLM2). A model ships only if its license allows commercial use and
closed fine-tunes, verified from the license text, and its eval report meets S-05 §7.

## Consequences
Same model files and prompt contract on both platforms. Model size and battery are the main risks (Spike 1).

## Alternatives Considered
Google AI Edge / LiteRT (good, but ties to Gemma terms for the best models); cloud-only screening (rejected:
kid screens would leave the phone).
