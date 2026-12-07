# Known gaps and blockers

1. B00-05: original reference prompt sweep and atomic requirement mapping are incomplete. Candidate rows are not a verified final trace.
2. B00-06: earlier status said verified despite incomplete B00-05; task dependency and status were corrected. Existing phase-overview labels for B01–B27 still need a screen-contract audit.
3. Required blueprint files and contracts are missing; run `python3 scripts/check-blueprint-deliverables.py` for a current inventory. Existence alone does not prove content completeness.
4. Inspector access needed explicit record-scoped reads and was added to the design matrix/B01 navigation. There is no domain enforcement implementation yet.
5. Owner policies Q-01–Q-14 are unresolved. Payroll, tax, fares, refunds, printer details and finance reporting cannot assume settings.
6. This execution environment lacks Gradle, Android SDK, emulator and device; a previous build is historical. Physical printer behavior and release acceptance are unverified.
7. Business-day policy Q-07 is still unresolved; four phase documents had incorrectly referred to Q-04, which is luggage/parcel charges. The references were corrected, but policy configuration and behavior are unverified.

Do not close an item by adding a document alone. Record the acceptance check and actual result in `.busfleet_ai/EVIDENCE.tsv`.
