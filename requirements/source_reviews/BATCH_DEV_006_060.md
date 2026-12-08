# Independent review: development reference lines 006–060

Scope: the 42 substantive `DEVREF` source lines in 006–060, compared against 681
candidate rows in `docs/blueprint/01_REQUIREMENTS_TRACE.csv` and the exact original
text in `requirements/spec/blocks/original_reference_only/BusFleet_Pro_Master_Prompt.txt`.
Candidate ID namespaces vary: some rows use `DEVATOM-*`, others `DEVREF-*`; the
source-line pointer is authoritative. `DEVREF-027` already has its own focused review.

**Result: review with open issues, not semantic approval.** In this slice, all 681
candidate rows still have `TO_REVIEW` in screen, action, state and acceptance-test
columns and `CANDIDATE_UNVERIFIED` status. This review identifies concrete
decomposition, role and phase defects; no candidate is certified complete, no
implementation or UI/runtime test is implied, and the B00-05 gate remains open.

## Source comparison and exact corrections needed

| Source | Candidate(s) | Finding and next correction |
|---|---|---|
| 006 | `DEVATOM-006-01…19` | The high-level capabilities are represented, but owner issuance of physical tickets (07) depends on a persisted ticket and selected printer, not an independent physical sale. Map ticket issue, print, income, cost and profitability to actual screens, use cases and data tests separately. |
| 009 | `DEVATOM-009-17…22` | Explicit owner/adviser verification and no legal claim are preserved. Q-01/Q-07/Q-12 and passenger-field requirements remain unknown. Do not turn configurable GST or currency into a verified legal/tax policy. |
| 010 | `DEVATOM-010-06…14` | Source distinguishes one authoritative writer, multi-bus local data, explicit import and future sync. Candidate coverage exists, but a conflict/replay test for importing another offline device is missing from the exact trace. No live cross-device claim may pass. |
| 011 | `DEVATOM-011-01…15` | Original line calls D41–D46 “actual release” and Stage E D47–D52. Candidate 09 correctly reflects the controller's stricter D47–D48 release gate and D49–D52 lock; retain an explicit conflict-resolution decision instead of calling D46 final release. |
| 012–013 | `DEVATOM-012-01…11`, `DEVATOM-013-03`, `DEVATOM-013-11…14` | Named reservation is optional in initial scope; gating must agree with the reserved-seat flag. Walk-up name/phone should remain absent unless a real collection reason exists. Every enabled option needs complete test and rollback paths, not just a visible flag. |
| 016–019 | `DEVATOM-016-01…13`, `DEVATOM-017-01…10`, `DEVATOM-018-01…18`, `DEVATOM-019-01…13` | Process rules are decomposed, but many target only B44 instead of the relevant per-phase gate. The controller's bounded read supersedes the original “full prompt each phase” request. Preserve a visible exception/reason when a phase is blocked; do not mark CI compilation as a feature test. |
| 020 | `DEVATOM-020-01…28` | The “every operational screen” quantifier cannot pass from one generic candidate per action. Expand a per-screen applicability matrix; record N/A rationale and create/view/search/filter/edit/archive/void/correction behavior for all relevant record types. For posted records, reversal plus immutable original is required. |
| 021–022 | `DEVREF-021-01…18`, `DEVREF-022-01…16` | Money types, snapshots, atomicity, UUID and serial clauses are represented. Exact tests must include overflow, deterministic decimal rounding, business cutoff and collision/replay after restore. No human-readable serial allocation can rely on clock or internet. |
| 023–025 | `DEVREF-023-01…20`, `DEVREF-024-01…17`, `DEVREF-025-01…11` | Airplane-mode, KDF/rate-limit, Keystore, private file and dependency audit clauses are present as candidates. Their app-wide denial and recovery paths have no mapping or test. “Omit internet permission if feasible” is conditional, so document any actual exception rather than silently broadening permissions. |
| 026–030 | `DEVATOM-026-01…13`, `DEVATOM-027-01…06`, `DEVATOM-028-01…20`, `DEVATOM-029-01…11`, `DEVATOM-030-01…11` | Conductor one-hand and driver-distraction gaps are detailed in `DEVREF-027.md`. Payment denial 029-01…04 is assigned only `accountant`; POS conductor/owner payment selection and the domain authorization path must also be covered. For 030-06, distinguish operator policy authorization from accountant tax review and record both actors before effective date. |
| 031–035 | `DEVATOM-031-01…17`, `DEVATOM-032-01…10`, `DEVATOM-033-01…13`, `DEVATOM-034-01…13`, `DEVATOM-035-01…13` | 031 finance categories, 032 responsiveness and 034–035 release evidence are candidate-covered but untested. `DEVATOM-033-04` (“Represent deletions with tombstones”) is overbroad against source 047's “only where appropriate”; ledger and ticket history must remain append-only. Narrow by entity and retain acknowledged outbox events. |
| 038 | `DEVREF-038-01…45` | File and architecture checklist is decomposed, but all 44 non-module candidates share generic B00/B44/D00/D46 mapping. Reassign actual owners/gates by artifact and check content, not filename presence. `DEVREF-038-34` Gradle wrapper and 037 CI lint are still distinct from the successful debug CI build (036). Suggested modules in 045 are optional with an explicit fewer-modules rationale. |
| 041–046 | `DEVREF-041-01…15`, `DEVREF-042-01…23`, `DEVREF-043-01…23`, `DEVREF-044-01…20`, `DEVREF-045-01…20`, `DEVREF-046-01…24` | Minimum entities are indexed, but a name in a candidate is not a table/field/constraint contract. Split combined independently testable nouns: `042-16` make/model, `042-20` chassis/engine; `043-05` direction/pattern, `043-08` fare table/version; `044-06` refund/void, `044-09` print job/attempt, `044-12` pass/usage, `044-13` reservation/occupancy; `045-09` deposit/transfer, `045-13` receivable/payable, `045-17` loan/installment; `046-04` quantity/price, `046-18` tire/fitment. Keep optional clauses optional. |
| 047 | `DEVREF-047-01…28` | `047-06` combines actor and device ID in one row; split or give independent validation. All 28 rows inherit the same B00/B38/B40/D02/D42/D47 mapping, which hides schema ownership in B05–B30 and D phases. The archive/tombstone exception (08) and history prohibitions (09–12) must govern the broad 033-04 candidate. |
| 050 | `DEVREF-050-01…16` | Every candidate repeats the same three roles and 10 phase labels, including concepts that have different owners (fare, trip, duty, business day). Map each to its own B/D phase and use case. `050-16` is an omnibus “test these rules” row; replace it with negative cases for same-stop occurrence, missing fare, reverse fare and individual/group rounding. |
| 051–052 | `DEVATOM-051-01…10`, `DEVATOM-052-01…13` | Ticket/print idempotency and segment occupancy cases are represented. State whether the transaction creates a print intent for an unrequested print versus a dispatchable job; no phantom “confirmed” output. Reserved-seat overlap in 052-08…13 needs domain-level segment authority and concurrency tests, not only the `owner` role recorded there. |
| 053–054 | `DEVATOM-053-01…14`, `DEVATOM-054-01…10` | Reconcile integer-paise ledger, tax-inclusive/exclusive snapshots, pending UPI, cash drawer and transfers under separate recognition/payment tests. Candidates are broad enough to lose partial refund and bank-clearing negative paths without exact data-effect tests. Preserve the original cash count and linked correction history. |
| 055–057 | `DEVATOM-055-01…14`, `DEVATOM-056-01…10`, `DEVATOM-057-01…10` | Report allocation/denominator, full-to-full interval including partial fills, and restored sequence/clock rules are represented but have no acceptance tests linked. Add zero/no-data/partial-interval cases and one transaction/replay fixture. `057-03` alternative fresh series or reconciled counters needs a documented owner choice and uniqueness invariant. |

## Follow-up order

1. Fix overbroad/combined candidate rows and generic phase/role assignments above,
   retaining stable IDs or an explicit supersession map for existing references.
2. Define source-to-screen/action/state/data/test links with denied and recovery paths,
   beginning with finance, ticket serials, payment confirmation and restore.
3. Only then mark individual source lines reviewed; none of this batch is signed off.

Verification performed: candidate IDs, source line pointers and zero exact-link count
were checked against the local CSV. The repository's structural scripts establish
only file/row consistency, not semantic completeness or app behavior.
