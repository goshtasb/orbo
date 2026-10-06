# Developer Setup

Read first: [CLAUDE.md](../../CLAUDE.md), [standards/](../../standards/00-manifest.md),
[compliance](../compliance/data-inventory.md) (every contributor must know the kid-data rules).

## Toolchain (pinned 2026-10-06; versions verified on the first `:brain:jvmTest` run)

| Tool | Version | Use |
| --- | --- | --- |
| JDK | 17 (CI: Temurin 17; macOS: `brew install openjdk@17`, 17.0.20.1 verified) | Android / KMP builds |
| Gradle | 8.13 via `./gradlew` (never a system Gradle) | Build |
| Kotlin | 2.2.21 (`gradle/libs.versions.toml`) with the Multiplatform and Compose plugins | `brain/`, `android/` |
| Android | AGP 8.13.2; compileSdk 36, targetSdk 36, minSdk 29; build-tools 35.0.0; NDK later for llama.cpp | `android/` |
| Xcode | current stable | iOS framework builds (later) |
| Python | 3.12 in CI; 3.13.1 verified locally. PyYAML 6.0.3, pytest 8.4.1 | `brain-lab/`, `scripts/` |
| Node / Wrangler | 20+ (if Cloudflare Workers) | `relay/` |
| gitleaks | current | Local secret scan |

macOS without a system JDK: `export JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home`
before `./gradlew`. Android SDK without Android Studio: `brew install --cask android-commandlinetools`, then
`sdkmanager --licenses` and `sdkmanager "platform-tools" "platforms;android-36" "build-tools;35.0.0"`;
`export ANDROID_HOME=/opt/homebrew/share/android-commandlinetools` (or `sdk.dir` in `local.properties`). Without an SSH key, clone over HTTPS and set
`git config credential.helper '!gh auth git-credential'` in the repo.

## First run

```bash
git clone https://github.com/goshtasb/orbo && cd orbo
git checkout dev
ln -s ../../scripts/pre-commit .git/hooks/pre-commit     # standards gate before every commit
python3 scripts/check_standards.py
cd brain-lab && pip install pyyaml pytest && python -m pytest -q && python -m orbo_brain.evaluate
```

Claude Code picks up `.claude/settings.json`: the standards gate runs after every edit and at the end of
each turn.

## Branches and PRs

- Work on `feature/<ticket>` branches off `dev`; PR into `dev`; CI must be green.
- `main` = releases only, with Ashkan's written approval.
- PR description: ticket, invariants touched (CLAUDE.md), tests added, eval report link if brain changed.

## Secrets

None on developer machines except a personal relay-dev token. The Anthropic key lives only in the relay's
secret store. Never use real children's data anywhere.
