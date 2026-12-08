# Known gaps and blockers

1. B00-05: original reference prompt sweep and atomic requirement mapping are incomplete. Candidate rows are not a verified final trace.
2. B00-06: earlier status said verified despite incomplete B00-05; task dependency and status were corrected. Existing phase-overview labels for B01–B27 still need a screen-contract audit.
3. Required blueprint files and contracts are missing; run `python3 scripts/check-blueprint-deliverables.py` for a current inventory. Existence alone does not prove content completeness.
4. Inspector access needed explicit record-scoped reads and was added to the design matrix/B01 navigation. There is no domain enforcement implementation yet.
5. Owner policies Q-01–Q-14 are unresolved. Payroll, tax, fares, refunds, printer details and finance reporting cannot assume settings.
6. This execution environment lacks Gradle, Android SDK, emulator and device; a previous build is historical. Physical printer behavior and release acceptance are unverified.
7. Business-day policy Q-07 is still unresolved; four phase documents had incorrectly referred to Q-04, which is luggage/parcel charges. The references were corrected, but policy configuration and behavior are unverified.
8. The earlier B02 overview proposes bright blue `#0B5FFF` for primary actions, while the original visual rule proposes navy `#132C46` and teal `#087E72`. The draft token file follows the original visual rule; design review and full component contrast checks remain pending.
9. B18 previously included deposits with the wrong sign in expected conductor cash. The written formula and example are corrected, but the ledger, database and UI still need implementation and tests.
10. The B02 token draft lacks success/warning/info/disabled/outline/focus/selection/chart roles, and its nine measured color pairs do not establish full contrast compliance. Native component states and motion feedback still need per-component contracts and rendered checks.
11. A mapping audit corrected 972 candidate destination cells that had assumed matching B and D phase numbers. Broad phase mapping is improved, but every cross-phase candidate and its exact screen/action/test link still requires review.
12. The action and field registries currently cover only conductor POS and cash settlement drafts. Their presence is not coverage of the remaining 51 catalogued IDs or missing screens; exact role/action/data/test links need individual review.
13. Printer queue canonical ID `S-PRINT-01` remains proposed; an A–H draft exists but its navigation/action/field registries and runtime implementation do not. Physical confirmation requires actual supported device acknowledgement. The B12 document separates pre-send retry from an audited COPY decision after unknown delivery; no hardware test exists.
14. Full-to-full fuel efficiency now includes intermediate partial fills and preserves unit type. The 200 km / 50 L fixture, zero-distance, meter reset and unlike-unit behavior need Android/DAO tests.
15. The immutable indexed B21 phase card incorrectly cites original development lines 129–130 (optional seats and passes). Actual finance/report sources are 108–109 and 140–143 plus UI/UX line 128. Preserve the hashed master file; use corrected pointers in `docs/blueprint/11_REPORTS_AND_ACCOUNTING_UX.md` until the source index is formally revised.
16. The QA matrix now indexes 65 of 65 planned scenarios in five draft areas, but 57 lack exact requirement/action/state/test trace links and the rest of the application has no complete QA matrix. The structural checker does not execute tests or prove semantic coverage; no Android runtime QA result exists.
17. Only `S-C-02` has static phone, expanded and large-text wireframes. The other 52 catalogued screens and proposed routes lack visual variants; these SVGs are not Compose screenshots, a clickable prototype, or accessibility verification.

Do not close an item by adding a document alone. Record the acceptance check and actual result in `.busfleet_ai/EVIDENCE.tsv`.
