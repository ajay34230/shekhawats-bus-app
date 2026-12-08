# Progress checkpoint

Active phase: **B00-05 reference-prompt sweep, in progress**. B00-06 is blocked until B00-05 and the required mapping pass. B01–B27 phase overviews exist, but their reported completion labels do not establish mandatory per-screen contract coverage. B28–B44 and D00–D48 have not been completed in this branch. D49–D52 are locked future scope.

The uploaded master contains 133 indexed blocks, all checked by size and SHA-256 via `python3 scripts/verify-master-spec.py`. Both original reference prompts have 377 nonempty source lines in `requirements/REFERENCE_LINE_INVENTORY.tsv`: 228 substantive lines now have candidate decomposition, 131 are tentatively classified as headings, and 18 are research citations. The initial coarse source fragments cited 227 lines. `docs/blueprint/01_REQUIREMENTS_TRACE.csv` now has 4,952 candidate rows and no coarse remainder; semantic completeness has not passed review, and screen/action/state/test columns remain unresolved. It must not be counted as finished traceability.

The existing app still displays the temporary toolchain probe. A prior README reports a successful debug build in another environment; the current environment has Java but no Gradle, Android SDK, emulator or device. This session has not built or run an APK. B01 names 53 canonical screen IDs; its earlier approximate 78-screen count was an unsupported overlapping estimate. A missing-screen review queue is recorded for adjudication. All 23 mandatory blueprint paths now exist, but their content and signoff are incomplete. POS and settlement A–H drafts have 43 action and 38 field registry rows; proposed printer queue has an A–H draft without action/field registry. Most screens remain uncontracted. Design token, motion, state-machine and offline/cloud boundary drafts were added; no screen or transition has a runtime test.

The semantic review queue has 210 unreviewed source lines, four incomplete spot checks and 14 reviewed with open issues; none has full signoff. Fourteen POS/settlement candidates now have draft screen/action/state/test links, leaving 4,938 without exact links. The independent financial fixture supplies eight balanced expected journal entries and checks cash ₹350, pending UPI ₹300 and operating profit ₹800. It is not a Room or Android test.

The proposed `S-PRINT-01` queue now has an A–H screen draft with truthful physical-output
status and safe retry/COPY boundaries. It remains outside the 53 canonical routes and
has no action/field registry rows or runtime verification; B12 remains open.

The reports/accounting UX draft adds KPI source/period/reconciliation and scoped export
contracts; 16 of 23 mandatory blueprint paths now exist. Existence is not semantic
completion: actual schema mapping, authorization, owner policies and runtime tests
remain open.

The ticketing/printing UX synthesis describes issue, immutable receipt, local QR,
durable queue, COPY recovery and linked refunds. Seventeen of 23 required paths now
exist; actual screens, renderer, printer and transaction tests remain open.

The six primary end-to-end journeys and two gated optional paths are drafted with
visible outcomes, Back and failure behavior. Eighteen of 23 blueprint paths now exist;
these sketches are not clickable prototypes or registered per-control action traces.

The scoped QA matrix now indexes all 65 planned scenario IDs in five POS, settlement,
printer, report and ticketing drafts. Its validator checks unique IDs, candidates,
actions, sources and the 8 exact draft trace links, not test execution or semantic
correctness. Fifty-seven rows still lack exact links; the rest of the application
does not have a complete QA matrix. All Android/Room/device results remain NOT_RUN.
Printer element IDs were separated from test IDs to remove collisions.

Three static conductor POS SVG wireframes cover phone portrait, tablet landscape and
a 200% text concept. They were rendered with Inkscape and visually inspected locally;
they are not Android captures or a working prototype. The path inventory is 21/23,
with prototype review and blueprint signoff still absent; screen coverage is 1 of
53 catalogued IDs plus unresolved proposed routes. B42 and B44 remain open.

The prototype review record now documents the three actual static inspections and
lists usability tasks as NOT_RUN. The B44 gate record explicitly refuses signoff.
All 23 mandatory blueprint paths exist, but semantic/registry/wireframe/test content
is incomplete. `check-blueprint-deliverables.py` exits 1 while signoff is BLOCKED;
path count is not phase completion or Android implementation.

A focused D11–D15 source comparison found that the POS contract omitted the required
daily ticket count. It now defines a scoped, distinct issued-tickets-today value and
N/A query failure state, adds a field and planned QA scenario, and updates all three
static wireframes. Four source lines moved to reviewed-with-open-issues; none passed.

Next: review candidate semantics and classification against exact source, reconcile mappings to screens/actions/states/tests, then finish B00-06 only with evidence. Follow `.busfleet_ai/NOW.md` and `EVIDENCE.tsv` for exact details.

E-073: registered the 10 design-state IDs referenced by 14 draft exact links and made
`check-trace-links.py` reject a nonexistent ID. The regression test was observed failing
before the change and passing afterward. This is structural trace validation only;
semantic signoff, 57 remaining scoped QA links and Android runtime testing remain open.

E-074: reviewed source line DEVREF-027 against six candidate clauses and documented
missing device, driver-safety, location and sensitive-data acceptance evidence. The
queue now has 209 unreviewed lines, four incomplete spot checks and 15 reviews with
open issues. No candidate or blueprint gate was signed off.

E-075: GitHub Actions run 47989936819 on main built `:app:assembleDebug`, generated
an APK checksum and uploaded artifact 16135644085. This is the temporary Compose
toolchain probe, not a completed app. No emulator, device, printer or workflow test
was run, and the B44 blueprint gate remains blocked.

E-076–E-080: first-pass independent candidate audits documented five prompt ranges;
no semantic signoff was granted. Repaired five missing candidate effects (CSV
import/export, bulk fare application, manual ticket-income reconciliation and
operating profit) for 4,957 candidates total. The queue is 207 unreviewed, three
incomplete spot checks and 18 reviews with open issues. The 54th draft canonical
screen is the print queue, with 13 actions and 14 fields added; seven PQ QA rows
now reference registered actions but remain unlinked and NOT_RUN. Saved ticket
detail has an independently corrected A–H draft without registry/wireframe.
Owner answers established station-to-station fare structure and small ticket
printer intent; actual prices/model and Q-07 reporting boundaries remain unset.
All production Android/business workflow phases and the B44 gate remain open.

E-081: Corrected UIREF-146 financing candidates that had `maintenance` as a
misleading role, added a document reminder lead-time candidate and documented
unresolved document/staff access. Candidate total is 4,958; semantic queue is
206 unreviewed, three incomplete and 19 reviewed with open issues. B44 blocked.

E-082: Added dashboard KPI reconciliation, authorized route reversal commit and
distinct pause/resume reason candidates after reviewing original UI lines 96/100/106.
Total 4,962 candidates; 203 unreviewed, three incomplete and 22 open. Four new
candidate rows have no exact links or runtime tests; B44 remains blocked.

E-083: Replaced 34 ambiguous UIREF-142 `staff` actor labels with action-specific
proposed actor/subject scopes and documented unresolved access policy. Semantic
queue: 202 unreviewed, three incomplete and 23 reviewed with open issues. No
staff/payroll app permission is implemented; B44 remains blocked.

E-084: Replaced 31 UIREF-144 `payroll` topic labels with proposed owner/granted
accountant actors and limited staff-own reads. Approval separation and direct-call
tests remain open. Queue: 201 unreviewed, three incomplete, 24 open; candidate
trace 4,962 rows. B44 remains blocked.

## Owner-directed code-first pass (2026-12-08)

Per the owner's latest order, core implementation is proceeding ahead of the comprehensive
blueprint/code audit; B00/B44 remain blocked and draft trace items are not promoted. The first
native Android source slice now includes a local SQLite schema/repository, fleet register,
ordered route stops, station-pair fares with prior fare versions retained, ticket sale snapshots
and idempotency, other income, expense entries, financial records, cashbook receipts/payments and
settlements, daily dashboard totals, reminders/local notification scheduling, and configurable
blank business-day/fiscal-year settings. Monetary values use integer paise. Focused Money and
DateTimes unit-test sources were added, but neither compilation nor tests have run. The Gradle
command is unavailable in this execution environment; APK packaging remains deferred.

The requested “263-line” review appears to mean the 263 candidate rows mapped to UIREF-025–048,
not 263 original source lines. The read-only review found all 263 rows still unverified and all
retain at least one TO_REVIEW mapping. Key open conflicts: 53 vs 54 vs ~78 screen inventory,
provisional role-matrix schema, incomplete screen/action/field registries, source-vs-token theme
ambiguity, and stale signoff counts. No sign-off was granted.

Core source increment after the first pass: fleet records now support edit/archive, reusable stops
support add/rename/archive checks, route archive checks protect any route with ticket history, and
loop routes retain repeated stop occurrences by route position. Fare lookup and ticket issuance use
route-stop positions so repeated station names do not collapse. Tickets snapshot route/origin/
destination names and fare amounts; fare revisions retain previous values. Python sqlite3 executed
the extracted schema DDL and verified loop occurrences, fare revision retention and ticket name
snapshot retention (E-088). This is schema evidence only, not Kotlin compilation or Android testing.

The finance ledger now supports a reason-required reversal: original income/expense history is
retained with REVERSED status, an opposite-side correction is appended transactionally, cashbook
movement is counter-posted when the source was recorded as cash, and ticket history is marked
VOIDED without deletion. A unique partial index prevents duplicate corrections of one record.
The schema check was extended and passed these reversal constraints (E-088); Kotlin/JUnit execution
remains blocked by unavailable Gradle.

D00–D04 are now recorded IN_PROGRESS, not complete. The app still lacks the Room-backed, exported
and migration-tested schema required by D02; the SQLiteOpenHelper is an interim functional slice
and must be replaced before that phase can pass. See `BUG_TRACKER.md` for the specific remaining
core and release gaps.

Daily dashboard totals now read the configured business-day cutoff; an unset value explicitly uses
midnight. The financial-year start is validated and stored, but financial-year report ranges are still
pending. Device testing is required for reminder permission, reboot, notifications and Android UI.

Fare management now lists each active origin/destination rate and preloads the saved value when a
pair is selected for revision; route-position keys preserve repeated stop names on loops. Reminder
records now support edit/reschedule, mark-done, and soft-remove with pending alarm cancellation.
These operations still need Kotlin/unit and on-device notification tests.

Financial reversal handling now follows a correction chain: the first reversal voids a ticket and a
correction of that reversal restores its original cash/pending/due status; further reversals alternate
with explicit ledger entries. The schema regression script checks a two-step chain shape, but does
not execute the Android repository method. Kotlin/JUnit and UI behavior remain NOT_RUN.
