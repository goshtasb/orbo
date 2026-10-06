# Glossary

| Term | Meaning |
| --- | --- |
| Orbo | The yellow blob character, and the product |
| Orbo mode | The locked hand-off session the parent starts and ends |
| Hand-off | Parent giving their phone to a child with Orbo mode on |
| Allowlist | Apps the parent approved for this kid profile |
| Brain | Shared safety logic (`brain/`, KMP); decides allow / nudge / step-in |
| Brain-lab | Python reference brain, eval set and model benchmarks |
| Guardian | Android feature that observes the screen and asks the brain |
| Step-in | Orbo covers the screen, says a scripted line, returns to an approved app |
| Nudge | A light Orbo remark; the kid stays where they are |
| Flag | A step-in highlighted in the parent summary as worth a chat |
| Age band | `little` (4–7) or `big` (8–12); sets actions and thresholds |
| Category | One of the 10 taxonomy ids (e.g. `stranger_contact`) |
| Detector | A scorer (rules, model) returning category scores 0..1 |
| Relay | Stateless cloud service forwarding opt-in questions to Claude |
| Fail closed | On any failure, return the kid to safety rather than allowing |
| Eval set | Labeled real screens and questions (adult-captured or licensed) that gate every brain change |
| Lock-escape suite | Scripted attempts to leave Orbo mode; must show zero escapes |
