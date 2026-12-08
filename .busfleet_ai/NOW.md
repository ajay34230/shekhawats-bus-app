# Current checkpoint

Owner-directed order: **implement the core app first, then perform comprehensive audits**.
The owner requested the APK before the next corrections. GitHub Actions successfully built
the current core checkpoint at commit `4eec2458ca30b2fbef18a031959a78b9c133b6c1`
(run `48118135174`, artifact `16192743046`). This APK includes pending ticket collection
and corrected posted-versus-due dashboard totals. Do not use the older toolchain-probe APK.

Current verified inventory: 133/133 indexed master blocks; 228 substantive source lines,
131 tentative headings and 18 citations across both original prompts. The candidate trace
has 4,962 structural rows. Semantic review queue is 201 unreviewed, 3 incomplete spot
checks, 24 reviewed with open issues; none is signed off. Fourteen draft exact links exist;
4,948 candidates remain unlinked. The 65 scoped QA scenarios are indexed, eight draft
trace-linked, and all NOT_RUN.

Blueprint coverage: 54 canonical IDs. POS, settlement and print queue have draft
contracts/registries; ticket detail has an A–H draft without action/field registry.
Three static POS wireframes exist; no interactive prototype or user observation. The owner has
asked to defer non-priority modules and focus on fleet, routes/stops/fares, income/expenses,
cashbook/financial records, dashboard, reminders and settings.

Owner decisions: station-to-station origin/destination fare matrix, with rates unset;
small thermal printers intended, exact model/protocol unknown; business-day cutoff and
financial year undecided. Preserve these as unconfigured.

Current code slice: offline SQLite-backed fleet, route/stops, versioned station-pair fares,
ticket sales with immutable snapshots, other income, expenses, reversible audited financial
corrections, cashbook and settlements, daily totals, add/edit/done/remove reminders with alarm
rescheduling, active fare table/editing, and blank-by-default business settings. Integer-paise and date utility
test sources were added; the current core APK builds in CI. Local Kotlin/JUnit execution is
still unavailable. Configured daily
cutoff applies to dashboard totals; fiscal-year report ranges remain open. Active fare rows and
reminder edit/remove controls are wired, and correction chains retain ledger/cashbook history.
See E-085–E-095; APK compilation is confirmed for the pending-collection workflow. A follow-up
preserves sale-time payment method for reversal chains and is pending the next CI run.

D00–D04 are marked IN_PROGRESS only. In particular, the current SQLiteOpenHelper is an interim
implementation; D02 still requires Room, exported/versioned schema, data-preserving migrations,
org scope and sync-ready metadata. See `BUG_TRACKER.md` CORE-02.

263 review scope: most plausible match is 263 candidate rows for UIREF-025–048, not source lines.
All are CANDIDATE_UNVERIFIED and each has a TO_REVIEW mapping; screen-count, theme, role matrix,
action/field completeness and stale sign-off counts remain open. See E-087. No semantic sign-off.

Latest core code batch: distinguish collected ticket income from outstanding dues in dashboard
totals, and add a transaction-backed cash/UPI collection action that updates ticket, ledger and
cashbook together. Local schema and diff checks and a CI APK build pass. The sale-time payment
method is now preserved during collection so correction chains can restore the original state;
rebuild this final safeguard, then continue owner-priority cashbook, history, dashboard and settings gaps.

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

Checkpoint E-084: corrected 31 UIREF-144 payroll candidate role labels from the
module name `payroll` to owner/granted accountant, with staff-own summary/payslip
read scope only where relevant. UIREF-144 is reviewed with open issues. Queue is
201 unreviewed, three incomplete, 24 open; 4,962 candidates. Next: audit UIREF-179
matrix cells and exact action applicability. Requested 263-line source review is
running separately; no phase signoff or app authorization is implied.
