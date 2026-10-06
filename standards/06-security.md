# S-06 — Security Standards

> **Scope**: secure coding, secrets, permissions, network, dependencies and release integrity.
> The threat model and system-level measures live in [docs/architecture/security.md](../docs/architecture/security.md).

---

## 1. Least Privilege

- Request a permission only in the feature that needs it, at the moment it is needed, with a parent-facing
  explanation. Every permission is listed in `docs/architecture/security.md` with its reason.
- The accessibility service reads only what the guardian needs (window content, package name); it never
  performs gestures on the child's behalf except "go back to approved app".
- Exported Android components are explicitly declared `exported="false"` unless the system requires them
  (launcher, accessibility, tile), and those check the caller.

## 2. Parent Authority

- Exiting Orbo mode, changing the allowlist, enabling cloud help or changing profiles requires parent
  authentication: device biometric or device credential (Android `BiometricPrompt` with
  `DEVICE_CREDENTIAL` fallback; iOS LocalAuthentication). No custom PIN stored by Orbo.
- Failed parent-auth attempts are rate-limited by the system prompt; Orbo never shows a bypass.

## 3. Secrets

- No secret in the app binary, the repo, logs or CI output. The Anthropic key lives only in the relay's
  secret store.
- The app authenticates to the relay with a per-install token bound to the device (Play Integrity /
  App Attest), never a shared key.
- `scripts/check_standards.py` and a secret scanner (gitleaks) run on every PR.

## 4. Network

- One allowed destination for kid-related data: the Orbo relay over TLS 1.3 with certificate pinning.
- Model downloads come from one pinned host, verified by SHA-256 before load.
- Android `networkSecurityConfig` denies cleartext and limits trust to the pinned set; iOS ATS defaults.
- The relay: no request or response bodies in logs, no storage of prompts or completions, rate limits
  per install, request size caps, zero-data-retention with Anthropic where available.

## 5. Data at Rest

- Parent summaries and settings: encrypted at rest (Android Keystore-backed keys / iOS Keychain + Data
  Protection). Backups disabled (`allowBackup="false"`).
- Crash reports: scrubbed of any screen text, question, answer or identifier before leaving the device;
  off until the parent opts in.

## 6. Code and Dependencies

- Input from accessibility trees, speech and models is untrusted: bounded length, no `eval`, no dynamic
  code loading, no reflection on it.
- Prompts are built from data files and typed inputs; model output is parsed defensively (bounded, schema
  checked) and treated as untrusted text.
- Dependencies pinned with checksums (Gradle verification metadata, `requirements.lock`). New dependency
  = ADR or PR note with license and maintenance check. Dependabot alerts block release.
- No third-party SDK that collects data (S-05 §3).

## 7. Release Integrity

- Release builds: R8/obfuscation on, debug flags off, signing keys only in CI secrets (Play App Signing).
- Every release passes: unit + parity + eval gates, lock-escape suite, secret scan, dependency audit.
- Pushes go to `dev` only; `main` and store releases need explicit written approval from Ashkan.

## 8. Incidents

- Any suspected kid-data exposure is a P0: stop the release, preserve evidence, follow
  `docs/runbooks/incident.md`, and assess COPPA notification duties with counsel.

---

*Parent: [00-manifest.md](./00-manifest.md)*
