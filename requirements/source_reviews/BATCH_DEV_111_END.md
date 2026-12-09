# Development reference semantic review: DEVREF-111–220

**Status: focused comparison with open issues, not source signoff.** Compared all 46
substantive `DEVREF-*` lines at or after line 111 of the original development prompt
against their `DEVATOM-*` candidates in `01_REQUIREMENTS_TRACE.csv`. Candidate presence
does not prove completeness, mapping accuracy, implementation, or test coverage.
The 46 lines contain 1,244 unique candidate rows as checked against the trace CSV.
The high-risk mismatches below need explicit correction before
moving a source line to an approved state. All rows still lack complete exact
screen/action/state/test contracts and runtime evidence.

Reviewed line IDs: DEVREF-111, DEVREF-113, DEVREF-115, DEVREF-117, DEVREF-119,
DEVREF-121, DEVREF-123, DEVREF-125, DEVREF-129, DEVREF-131, DEVREF-133,
DEVREF-135, DEVREF-137, DEVREF-139, DEVREF-141, DEVREF-143, DEVREF-145,
DEVREF-149, DEVREF-151, DEVREF-153, DEVREF-155, DEVREF-157, DEVREF-159,
DEVREF-163, DEVREF-165, DEVREF-167, DEVREF-169, DEVREF-171, DEVREF-173,
DEVREF-176, DEVREF-179, DEVREF-180, DEVREF-181, DEVREF-184, DEVREF-187,
DEVREF-188, DEVREF-189, DEVREF-190, DEVREF-191, DEVREF-192, DEVREF-193,
DEVREF-194, DEVREF-195, DEVREF-196, DEVREF-199, DEVREF-220.

## Specific semantic and scope defects

| Source and candidates | Finding | Required resolution |
|---|---|---|
| DEVREF-155 / DEVATOM-155-01 | Source names a representative **3–4 GB RAM** low/mid-range phone target where available; candidate only says low/mid range. | Preserve the RAM target and measured device spec in performance test acceptance, with emulator separately labelled. |
| DEVREF-181 / DEVATOM-181-01…16 | Source labels the ticket's operator, helpline, line items and example amounts **illustrative data only**. Candidates turn each illustrative field into unconditional “Print” requirements. Some fields are independently required by B11/B12, but this line cannot alone prove that status. | Distinguish example layout and conditional fields from mandatory ticket schema; cross-link the actual ticket requirement and owner policy for helpline, tax, QR and conductor code. |
| DEVREF-184 / DEVATOM-184-25 | The 4 km/L output appears, but its source fixture inputs (full at 10,000 km; 20 L partial at 10,100 km; 30 L full at 10,200 km) are omitted from the atomic acceptance row. | Pin these exact boundary values in the fuel fixture/test, including the partial fill being counted once. |
| DEVREF-184 / DEVATOM-184-26…28 | Seat and fare result candidates omit the full A-B-C-D / A-C fixture setup and the explicit old ₹40 versus new ₹45 fare input; resulting assertions could pass with an unrelated fixture. | Bind all exact fixture inputs and expected outputs in test data, including old ticket snapshot. |
| DEVREF-179 / DEVATOM-179-01…08 | Choice and visual examples are split into unconditional palette/color obligations. “Light ivory/white or charcoal” permits themes; positive/warning/critical must use icons/text, not hue alone. | Treat palettes as theme alternatives and check semantic tokens in both modes; do not infer that every theme must use all surfaces simultaneously. |
| DEVREF-176 / DEVATOM-176-01…92 | Long navigation inventory split into 92 “Provide screen” rows, but some are views/forms of one route, optional modules, or actions within a screen. Generic candidate 92 cannot show per-list/detail permissions and archive/reversal rules. | Reconcile with 53 provisional canonical IDs and screen A–H contracts; map each owner/conductor action, optional flag, empty/error state and disabled feature separately. Do not report 92 finished screens. |
| DEVREF-188 / DEVATOM-188-01…04 | Add/edit/archive candidate rows each group buses, routes, stops, fares, crew and categories; a single test could pass one entity while missing five. | Expand a six-entity by permitted-action coverage matrix and explicitly retain historical references after archive. |
| DEVREF-190 / DEVATOM-190-01 | Cash, pending UPI, credit and refund states are combined in one candidate. | Bind distinct lifecycle and financial effects for all four, with denial/retry tests and report reconciliation. |
| DEVREF-167/169/171/173 / all associated candidates | D49–D52 are **future locked cloud scope** in this same source. They are decomposed and labelled `D49 future` etc., but must not silently become mandatory offline release gates or appear implemented. | Keep separate future-only register, retain explicit owner authorization before backend, multi-device sync, web or passenger product development. |
| DEVREF-220 / DEVATOM-220-04 | Candidate says reread “relevant master prompt”, source says reread “the master prompt”; project index may be used to avoid needless context, but cannot lose the exact source and hashed block at the phase boundary. | Confirm relevant indexed block and source pointer before implementing each phase. |

## Clause-by-clause queue disposition

“Represented” here means the principal source nouns, gates and negatives have
candidate text after manual comparison. It does **not** approve candidate phrasing,
role scope or a phase transition. Every line remains open for exact trace mapping.

| Source line(s) | Candidate-level comparison and remaining work |
|---|---|
| 111 | Fuel kinds, unit separation, full-to-full partials, meter audit, ledger-once and negative gates represented by 01–29; existing review status has open issues. Exact physical-unit and report/test mapping unresolved. |
| 113 | Intervals, 30/7/1 defaults, service list, snooze, notification permission and restart gates represented by 01–28. OS notification timing and permission-denial test unresolved. |
| 115 | Defect, work-order states, out-of-service/release, substitution, downtime and ledger-once represented by 01–30. Safety approver/reinspection and expense transaction tests unresolved. |
| 117 | SKU movements, stock ledger, costing choice, nonnegative stock, 10−3+1=8 and no double expense represented by 01–22. Stock/costing policy and work-order atomicity unresolved. |
| 119 | Tyre/battery IDs, position history, inspections, warranty, lifespan and no dual fitment represented by 01–24. Position overlap and odometer reset cases unresolved. |
| 121 | Staff, roster, leave, payroll restriction, conflict, archive and no intrusive attendance represented by 01–22. Authorization per staff record/action unresolved. |
| 123 | Optional pay modes, approvals, advances, deductions, pay status and reversal represented by 01–23. Owner-reviewed rules and advance-vs-ledger fixture unresolved. |
| 125 | Documents, expiry warning/block override, acquisition, EMI and principal/interest represented by 01–35. Lawfulness of override and installment transaction test unresolved. |
| 129 | Seat layout, segment holds, no-show, privacy and single offline writer represented by 01–34. Optional activation, clock-anomaly policy and overlap test unresolved. |
| 131 | Pass products, quota, validation, duplicate use and revenue-once represented by 01–23. Optional product policy and repeat-scan test unresolved. |
| 133 | Parcel/charter, minimum contact, prohibited acknowledgement, deposits and bus conflict represented by 01–30. Optional-module/privacy, earned-vs-cash recognition unresolved. |
| 135 | Depot/agent scope, dated commission, credit, remittance, reversal and offline limits represented by 01–19. Actor permissions and commission ledger fixture unresolved. |
| 137 | Pre/post checks, critical hold, repair/reinspect release, incident and driver distraction represented by 01–34. Safety role, no-routine-bypass and restricted incident details unresolved. |
| 139 | KPIs, cards, anomalies, offline/scope labels and ledger drill-down represented by 01–38. Canonical formulas and per-card navigation tests unresolved. |
| 141 | Report dimensions, passenger-km, denominator, N/A, reversals and comparison represented by 01–52. Allocation versions and independent arithmetic fixtures unresolved. |
| 143 | PDF/CSV formats, optional XLSX, SAF, formula injection and guarded import represented by 01–52. Authorized scope, malicious input and round-trip test unresolved. |
| 145 | Localized native UI, TalkBack, 48dp, adaptive layouts, motion and full action audit represented by 01–37. Actual devices and translated strings not checked. |
| 149 | Authenticated portable backup, staging restore, series collision and adverse cases represented by 01–47. Merge policy, real device restore and cryptographic library review unresolved. |
| 151 | Threats, domain authorization, key/data retention, append-only audit and MASVS represented by 01–48. Role/source authorization matrix and independent security evidence unresolved. |
| 153 | Unit, Room, UI and negative suites, fixed clocks and honest skip gate represented by 01–48. Every runtime test remains unexecuted. |
| 155 | Performance/physical print/offline stress represented by 01–45, with 3–4 GB omission noted above. No actual benchmark or selected printer result. |
| 157 | Two-bus pilot, finance fixture, owner/accountant settings and signoff represented by 01–38. Hardware/owner walkthrough still pending. |
| 159 | Release signing, checksum, manuals, migration and provisional gates represented by 01–33. Current CI APK is only a debug probe and does not meet these. |
| 163 | Offline-safe API contract and DTO/outbox components represented by 01–30. Exact versioning, replay and contract test unresolved. |
| 165 | No-op offline adapter, queue/cursor, conflict policy and migration rehearsal represented by 01–46. D48 gate must stop before D49–52. |
| 167,169,171,173 | Backend, multi-device, web and passenger rollout candidates cover the main listed clauses. All are future locked, not current implementation. |
| 176 | Owner/conductor navigation candidates cover listed nouns, but screen identity/actions are overexpanded as noted above. |
| 179,180,181 | Owner visual and conductor POS concepts represented; distinguish illustrative ticket fields and theme alternatives, then validate on native renders/real printer. |
| 184 | Main ₹350 cash/₹800 operating-profit expected outputs represented. Exact fuel, seat and fare input fixtures missing as above; prior review remains incomplete. |
| 187–196 | Each acceptance checklist line has candidates, but compound matrices (notably 188 and 190) require per-entity/per-state tests. None is signed off by the checklist. |
| 199 | Mutable sources, licensing/endorsement and local rules represented by 01–04. Recheck authoritative current references at implementation. |
| 220 | Sequential mandatory phases and future cloud lock represented by 01–07; source reread scope needs preservation as above. |

## Next integration actions

1. Independently verify this review's line coverage and candidate count against
   `SEMANTIC_REVIEW.tsv` and `01_REQUIREMENTS_TRACE.csv`; correct any count discrepancy.
2. Split or condition the specific overbroad/illustrative candidates above in an
   owner-reviewed trace update. Keep unknown owner policies Q-01–Q-14 open.
3. Map per-screen/action/state/data/test contracts and write negative acceptance
   scenarios. Do not mark B00-05/B00-06 complete from this review file.


## Follow-up to exact-fixture findings

E-314 corrected DEVREF-184-09…11 and DEVATOM-184-25…28 with the exact route,
seat, fare, odometer, partial-fill and ending-fill inputs. The design fixture now
records these cases and explicitly labels them NOT_RUN; this closes the wording/input
omission only, not the Room/domain acceptance gate.
