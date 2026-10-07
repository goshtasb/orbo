# Compliance Package — Data Inventory and COPPA Plan

Self-researched compliance file (Ashkan, 2026-10-06: no counsel at this stage). Not legal advice. We keep it
current ourselves and revisit counsel when the company can justify it.

## Data inventory

| Data | Whose | Collected? | Where | Purpose | Shared with | Retention |
| --- | --- | --- | --- | --- | --- | --- |
| Screen text/images | Child | Processed in memory only | Phone RAM | Safety decision | No one | Dropped immediately |
| Voice audio | Child | Processed in memory only | Phone RAM (on-device STT) | Answer questions | No one | Dropped immediately |
| Question text | Child | Only if cloud help on | Phone RAM → relay → Anthropic | Answer hard questions | Anthropic (processor) | Not stored by Orbo; Anthropic per its terms / ZDR |
| Nickname, age band | Child | Yes | Phone, encrypted | Personalize behavior | No one | Until parent deletes |
| Session summaries | Child | Yes | Phone, encrypted | Parent oversight | No one | 30 days default |
| Consent record | Parent | Yes | Phone, encrypted | Prove consent | No one | Until withdrawn |
| Crash/metric counts | Device | Opt-in | Self-hosted service | Reliability | No one | 90 days |

## COPPA checklist (from the FTC rule as amended, compliance date June 23, 2026)

- [ ] Privacy policy describing all of the above, operators, and parental rights.
- [ ] Direct notice to the parent before collection (setup consent screen).
- [ ] Verifiable parental consent method chosen with counsel (the parent is the device owner and
      authenticates with device credential; counsel to confirm sufficiency).
- [ ] Separate consent for disclosure to third parties (Anthropic, only with cloud help) and for any
      AI training (v1: none).
- [ ] Parent review, deletion and consent-withdrawal flows (data-model.md).
- [ ] Written information-security program and written retention/deletion policy.
- [ ] Designated compliance owner: Ashkan (until delegated).
- [ ] Processor agreement / terms review with Anthropic; zero-data-retention request.
- [ ] Staff and contractor training on these rules (onboarding/dev-setup.md links them).

## Platform policies

- Anthropic guidelines for organizations serving minors: age gate, filtering, monitoring, published COPPA
  statement, AI disclosure.
- Google Play: `isMonitoringTool=child_monitoring`; accessibility disclosure and consent; Families policy
  data limits (no advertising ID, no persistent identifiers, no precise location) applied even if the app is
  listed for parents.
- **Play accessibility disclosure (A6, before SP3):** write Orbo's AccessibilityService declaration form answers
  and the in-app prominent disclosure modeled on the wording Play accepted for approved monitoring apps
  (Bark, Qustodio); keep both texts in this folder (`play-accessibility-disclosure.md`, to write) and link them
  from the SP3 upload checklist. The in-app disclosure is shown in P6 before the Accessibility permission.

## Open legal questions (self-research backlog)

1. Is on-device-only processing of screen text "collection" under COPPA?
2. Is device-credential authentication by the phone owner sufficient verifiable consent?
3. State laws (e.g. California companion-chatbot and age-appropriate design rules): what applies?
4. Store listing category: parental control (adult audience) vs. Families program.
5. Each platform's terms of service (Roblox, YouTube, Minecraft, TikTok, app stores, websites we capture): do they
   allow using captured screens of their UI and content to train and evaluate our models? Check per platform before
   `screens-v1` is frozen; record the answer and date next to the source in data-pipeline.md §2.
