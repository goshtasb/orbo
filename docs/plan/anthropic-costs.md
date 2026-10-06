# Anthropic API — Monthly Cost Estimate

Prices checked 2026-10-06 on [Anthropic's pricing page](https://platform.claude.com/docs/en/about-claude/pricing):

| Model | Input | Output | Cache read | Batch |
| --- | --- | --- | --- | --- |
| Claude Haiku 4.5 (planned for cloud help) | $1 / M tokens | $5 / M tokens | $0.10 / M | 50% off (not usable: answers are live) |
| Claude Sonnet 5.5 (upgrade option) | $2 / M tokens | $10 / M tokens | $0.20 / M | 50% off |

## What one cloud question costs

Cloud help is opt-in and only used for hard questions (ask gate routes the rest on-device or scripted).
Per question: ~600-token system prompt + ~300 tokens of question and screen description in, ~150 tokens out.

| Model | Cost per question | Per 1,000 questions |
| --- | --- | --- |
| Haiku 4.5 | $0.00165 | $1.65 |
| Sonnet 5.5 | $0.0033 | $3.30 |

Prompt caching would cut the system-prompt share, but only if the prompt meets the model's minimum cacheable
length; a ~600-token prompt likely doesn't, so the estimate assumes no caching.

## Monthly scenarios (Haiku 4.5)

Assumes 10 cloud questions per active kid per day, 30 days. Heavy use (30/day) triples the figure.

| Stage | Active kids | Questions / month | Haiku / month | Sonnet / month |
| --- | --- | --- | --- | --- |
| Our own testing (2–3 devices) | 3 | 900 | **~$1.50** | ~$3 |
| Beta | 50 | 15,000 | **~$25** | ~$50 |
| Early launch | 1,000 | 300,000 | ~$495 | ~$990 |
| Growth | 10,000 | 3,000,000 | ~$4,950 | ~$9,900 |

Per family: about **$0.50 a month** on Haiku at normal use, $1.50 at heavy use. The relay (Cloudflare Workers
free or $5/month tier at test scale) is the only other cost.

## Controls built into the design
- Per-install rate limit at the relay (default 60 questions/hour) caps abuse.
- Cloud help off by default; parents opt in per kid.
- Monthly spend limit set in the Anthropic console before connecting the key.
- Every cloud answer still passes the on-device answer gate.

Estimates are arithmetic on published prices and assumed usage, not quotes. Real usage replaces the assumptions
after the first week of testing.
