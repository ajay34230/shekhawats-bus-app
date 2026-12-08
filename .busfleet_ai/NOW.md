# Current checkpoint

Phase B00 — audit and scope. Active task B00-05 semantic and mapping review; B00-06 gate BLOCKED.

Source: the two original prompts in `requirements/spec/blocks/original_reference_only/`.
Inventory: `requirements/REFERENCE_LINE_INVENTORY.tsv` (377 nonempty lines: 228 substantive
lines with candidate decomposition, 131 tentative headings, 18 research citations).
`docs/blueprint/01_REQUIREMENTS_TRACE.csv` contains 4,952 candidate rows and no remaining
coarse fragments. This is structural source coverage, not semantic completeness (E-045).
`requirements/SEMANTIC_REVIEW.tsv` tracks 210 unreviewed lines, four incomplete spot
checks and 14 reviewed with open issues; no full signoff (E-071).

This session corrected three question pointers, the B18 drawer-transfer formula and further
bank/negative-drawer/refund/print gaps found in independent review (E-041, E-046). No
production app code changed. All 23 blueprint paths exist, contents unfinished.
POS and settlement drafts have 43 action and 38 field rows; 14 candidate rows have draft
exact links (E-060). Other screens remain uncontracted.
53 canonical B01 IDs are inventoried; the earlier ≈78 estimate is unsupported (E-049).
The proposed print queue now has an A–H draft (E-064), without a canonical route or
action/field registry rows.

Blockers: complete semantic/source coverage, role/screen/action/state/data/test links and
blueprint gates; owner policies Q-01–Q-14; no Android SDK, Gradle, emulator, device or printer
in this workspace. Prior compile evidence is historical only.

The B21 reports/accounting and B10–B14 ticketing/printing UX drafts exist. Six
primary journeys and two optional paths bring the inventory to 18/23 required
blueprint paths (E-067); these are sketches, not tested or fully registered actions.

The scoped QA matrix contains all 65 planned scenario IDs in the POS, settlement,
printer, report and ticketing drafts; 8 exact draft links and 57 unlinked rows;
no row was executed (E-072). Three static POS
wireframes bring path inventory to 21/23, but only one of 53 catalogued screens has
visual variants; no Android prototype or user observation exists (E-069). Next:
complete exact action/state links, then remaining screen variants
and semantic trace review; B00-06 and B42 remain blocked.

All 23 required blueprint paths now exist. `18_PROTOTYPE_REVIEW.md` records static
inspection only and `19_BLUEPRINT_SIGNOFF.md` has `signoff_status: BLOCKED` (E-070).
The inventory checker intentionally exits 1; no B00/B42/B44 gate or APK is complete.

Next: semantically review candidate rows against exact source, resolve overlaps and map
screen/action/state/data/test contracts before B00-06. Read `docs/PLAN.md` and source slices.

Checkpoint E-073: all 10 state IDs used by the 14 draft links are explicitly defined in
`08_STATE_MACHINES.md`; the trace checker rejects unknown state IDs. A regression test
reproduced the old false acceptance and now passes. This closes only the ID-existence
gap; the 57 scoped QA rows without links and 4,938 candidate rows without exact links
remain, and no Android transition was implemented or executed. Continue semantic source
review and complete registered actions and screen contracts before requesting B44 signoff.

Checkpoint E-074: source line DEVREF-027 was compared clause by clause with its six
candidates. Its one-handed, driver-distraction, location and data-minimization tests
remain unverified; role and phase mappings need cross-phase review. Semantic queue is
209 unreviewed, four incomplete spot checks and 15 reviewed with open issues. Next:
continue source comparison without promoting draft candidates to approved requirements.

Checkpoint E-075: GitHub Actions main run 47989936819 successfully assembled and
uploaded the debug toolchain-probe APK (artifact 16135644085). This resolves access
to a build artifact only; it does not establish product behavior or B44/D phase
completion. Continue semantic review, screen contracts and the blueprint gate.

Checkpoint E-076–E-080: five independent batch reports now identify candidate/role
defects over the original prompt slices; they are an initial targeted audit, not
semantic signoff. Five missing fare/manual-income/profit candidates were added
(4,957 total). Three affected source lines are now reviewed with open issues:
207 unreviewed, 3 incomplete spot checks, 18 open. Print queue is a distinct
canonical draft route (54 IDs) with 13 actions/14 fields; ticket detail has an
A–H draft but no registered controls yet. Owner chose origin–destination fare
matrix, intends small ticket printers without a selected model, and has not
chosen business-day cutoff or financial-year start. Next: adjudicate batch
findings, exact links and remaining A–H screen contracts; B44 still BLOCKED.

Checkpoint E-081: UIREF-146's loan/EMI candidate roles were narrowed from a
maintenance topic to owner/granted accountant, and document reminder lead times
received a separate candidate. Total 4,958 candidates; queue 206 unreviewed,
3 incomplete spot checks and 19 open reviews. UIREF-142 staff wage access and
the remaining document actors still need reconciliation before implementation.

Checkpoint E-082: repaired three UI source omissions with four candidates: dashboard
KPI return reconciliation, committed route reversal as a new version, and separate
pause/resume reason guards. Total 4,962 candidate rows; queue 203 unreviewed, three
incomplete and 22 open. These remain unlinked and unimplemented; proceed with the
next highest-risk source/mapping gaps.

Checkpoint E-083: corrected UIREF-142's 34 `staff` role labels so each candidate
distinguishes permitted managers/owner/accountant from staff self-service and
record subject. UIREF-142 remains open because owner/manager field permissions
are not fully specified. Queue: 202 unreviewed, three incomplete, 23 open;
4,962 total candidate rows. Continue with UIREF-144 payroll and UIREF-179
action-matrix coverage; do not treat proposed actor metadata as authorization.

## User-directed core app implementation (2026-12-08)

The user explicitly changed the immediate order: implement the core app functions
before returning to the remaining blueprint audit. Priority: fleet, stops/routes,
origin–destination fares, income, expenses, cashbook, financial records, dashboard,
reminders and settings; other sections remain visibly marked as placeholders.

Checkpoint E-084: on branch `feature/core-business-app-mvp`, replaced the Compose
toolchain probe with the first native core workflow slice. Added local records and
forms for buses, stops, routes, fare rows, income, expenses and due-date reminders;
added dashboard, cashbook, financial-record and settings screens; financial
corrections append a reversal and replacement while retaining the original. Money
inputs are parsed as integer paise. Fare rows are excluded from collected-income
totals. Business-day cutoff and financial-year start remain unset; dashboard
"today" uses the device calendar. Remaining limits: the store is currently
SharedPreferences JSON, reminders have no scheduled notifications, fare rows are
not connected to ticket issue. At this checkpoint, build/unit tests/runtime checks
were NOT_RUN; the follow-up CI result is recorded in E-085. The workflow was
updated to run JVM tests and assemble a debug APK on feature branches. B00-05/B44
and full device acceptance remain open.

Checkpoint E-085: GitHub Actions run 48125696524 on commit
`8d9c6289bad713b37e9ca12cc2a50aa18880da53` passed both
`:app:testDebugUnitTest` and `:app:assembleDebug`; checksum generation and artifact
upload also succeeded. Debug artifact 16197184230 contains the core app APK and
checksum. APK SHA-256:
`703966c3cd81cb03d9d094e3a9daf4f1c7c7cae4215f3bed66b1119d836ad1a7`.
This verifies unit tests and compilation only; no install, emulator, device,
backup/restore or printer acceptance was run. Next: continue the requested core
flows, replace temporary JSON preferences with the durable database, and implement
scheduled reminder notifications. Preserve the remaining audit and policy gates.

Checkpoint E-086 (2026-12-08): user-directed accessibility and language pass on
`feature/core-business-app-mvp`. Added a persisted English/Hindi setting with a
one-tap header switch and a 163-string everyday-Hindi UI dictionary. Replaced
quick action tiles and hub rows with larger full-width or two-column outlined
buttons, and added short fade transitions between screens plus size easing on
buttons. Added the Compose animation dependency. `git diff --check` and
`python3 scripts/verify-master-spec.py` passed (133/133). GitHub Actions run
48130280136 on commit `cb94c9c1ee4fe6db2ff11935a125b6ce9bd75577` passed
`:app:testDebugUnitTest` and `:app:assembleDebug`; artifact 16200345464 uploaded.
APK SHA-256: `e685b469d2c635c3c3fe512ca826c2e603cbe4d7fbae9482db253a3d6b0c7058`.
No local Android SDK, emulator or phone was available; device appearance and
accessibility still need runtime review. Remaining: translation coverage review,
SharedPreferences-to-Room migration, notification scheduling, core workflow
completion and blueprint gates.

Checkpoint E-088 (2026-12-08): D02 durable local data and reminders are in
progress on `feature/durable-local-records`. Added a Room-backed entries table and
Flow DAO, asynchronous repository operations, crash-safe import of the previous
SharedPreferences JSON (stable IDs, database transaction, and migration marker only
after commit), and transactional correction/reversal writes. Added optional
user-entered reminder time with a WorkManager one-shot alert; no default alert time
is assumed, OS permission is requested in context, lock-screen content is generic,
and the in-app reminder list remains available when OS alerts are off. Added JVM
tests for reminder-time validation and required/optional fields. `git diff --check` and the 133/133 master-spec check pass. GitHub Actions run
48135593489 for PR #23 passed `:app:testDebugUnitTest` and `:app:assembleDebug`;
Room KSP generated schema version 1. Artifact 16202626532 has APK SHA-256
`33c52fdb87596e5b182610766eb690e5e1f667a850fad957f4d6ed75e5b72923`. The schema
was copied into `app/schemas/com.shekhawat.busfleet.data.BusFleetDatabase/1.json`.
No migration-on-device, reboot, permission, notification-timing or screen-reader
test has been run. D02 remains in progress until acceptance checks pass; existing
blueprint gates remain open.

Checkpoint E-090 (2026-12-08): core-entry usability batch on
`feature/simple-choice-forms`. Replaced free typing with large tap choices for
common income and expense categories, payment methods, fare types, route status,
and reminder status. Choice labels have everyday Hindi translations; when editing,
an older saved value remains available even if it is outside the new choices.
Added a JVM contract test for the common choices and the Cash default.
`git diff --check` and the master specification checker passed (133/133).
GitHub Actions run 48138605937 for PR #24 passed `:app:testDebugUnitTest` and `:app:assembleDebug`; debug artifact 16202866768 was uploaded. No Android runtime,
font-size, TalkBack, or uneducated-user observation has been performed. This is
a usability slice, not completion of D00 or any blueprint acceptance gate.

Checkpoint E-091 (2026-12-08): route and stop entry usability batch on
`feature/route-stop-pickers`. Route endpoints and fare route/origin/destination,
plus an expense's bus, now use saved fleet/route/stop choices when available.
Route stop order can be built by tapping saved stops, then moved with up/down
controls or removed; repeated occurrences remain valid for loop routes. When no
stops have been created, the existing comma-separated text entry remains as a
fallback. Added a pure domain helper and JVM tests for repeated stops and reorder
behavior. `git diff --check` and the master specification checker passed
(133/133). GitHub Actions run 48141647476 passed `:app:testDebugUnitTest` and `:app:assembleDebug`; artifact 16203098991 was uploaded. No phone accessibility review is available; no phase or blueprint gate is complete.

Checkpoint E-092 (2026-12-08): cashbook and financial-record filters on
`feature/simple-ledger-filters`. Added one-tap Today / This month / All time
filters and search across saved transaction fields. Cashbook totals now recalculate
from the visible period, and empty states offer a useful action to clear search or
return to all time. Added JVM coverage for date periods, search, and exclusion of
fare rows. `git diff --check` and the master specification checker passed
(133/133). GitHub Actions run 48144368840 passed `:app:testDebugUnitTest` and
`:app:assembleDebug`; artifact 16208616721 was uploaded. These totals still use the device calendar because the
business-day cutoff and financial-year start remain unset; no phase or blueprint
acceptance gate is complete.

Checkpoint E-093 (2026-12-08): safer fleet and master-data handling on
`feature/archive-master-records`. Expanded the bus profile with internal code,
model, vehicle type, fuel type, depot and status choices. Buses, stops, routes and
fare rows are archived/restored instead of hard-deleted; archived rows remain
visible with a label but are excluded from route/stop/bus pickers. Reminders retain
their explicit remove action, and financial history remains correction/reversal
only. Added a JVM test for archive/restore preserving entry identity and fields.
`git diff --check` and the master specification checker passed (133/133). CI is
pending. Active-trip/work-order dependency guards and device observation have not
been implemented or tested; no phase or blueprint gate is complete.
