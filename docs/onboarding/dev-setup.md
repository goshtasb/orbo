# Developer Setup

Read first: [CLAUDE.md](../../CLAUDE.md), [standards/](../../standards/00-manifest.md),
[compliance](../compliance/data-inventory.md) (every contributor must know the kid-data rules).

## Toolchain (pin exact versions in the first M1 PR)

| Tool | Use |
| --- | --- |
| JDK 17 | Android / KMP builds |
| Android Studio (current stable) + SDK 35, NDK (for llama.cpp) | Android app, brain |
| Kotlin 2.x with KMP plugin | `brain/` |
| Xcode (current) | iOS framework builds (later) |
| Python 3.12 | `brain-lab/` |
| Node 20+ / Wrangler (if Cloudflare Workers) | `relay/` |
| gitleaks | Local secret scan |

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
