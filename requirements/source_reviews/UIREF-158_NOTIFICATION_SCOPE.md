# UIREF-158 notification and reminder review — open findings

Scope: the single substantive UI source line 158 in
`requirements/spec/blocks/original_reference_only/BusFleet_Pro_UI_UX_Blueprint_Prompt.txt`,
its 40 `REVIEW-UIREF-158-*` candidate rows in `docs/blueprint/01_REQUIREMENTS_TRACE.csv`,
and the existing reminders blueprint and catalog. This is a source comparison, not signoff,
implementation, a permission grant, or evidence of Android notification delivery.

## Inventory boundary

At this checkpoint `requirements/REFERENCE_LINE_INVENTORY.tsv` has 377 nonempty source-line
records: 228 `CANDIDATE_DECOMPOSED`, 131 tentative `SOURCE_HEADING`, 18
`REFERENCE_CITATION`. The semantic queue contains the 228 decomposed records: 202
`UNREVIEWED`, 3 `SPOT_CHECKED_INCOMPLETE`, 23 `REVIEWED_WITH_OPEN_ISSUES`.
The visible inventory and queue do not identify an exact separate set of 263 lines. The
263-row count mentioned elsewhere refers to a historical phase task register, not proof
that 263 original source lines were reviewed. Do not silently reinterpret 263 as 228 or
claim a full 263-line review. Heading/citation classifications also remain tentative.
These counts are a snapshot; concurrent changes require recounting before reuse.

## Clause comparison and discrepancies

- The 40 candidates collectively name the source line's separate badge counts, four tabs,
  filters, notification fields, source navigation, read/unread, snooze, noncritical dismissal,
  source completion, clear confirmation, restoration, own-reminder CRUD, scheduling fields,
  the ten named alert sources, critical-safety visibility, denied-permission inbox behavior,
  deduplication, timezone/reboot/OS constraints and default lock-screen privacy. Their presence
  is only a wording comparison; no individual mapping or behavior has been verified.
- Source specifies a **reminder management list**. Candidates `-18`–`-24` cover actions and
  fields, but do not explicitly require the list entry, its visible own-reminder records or an
  accessible return path. Add a distinct candidate and define a scoped list contract; avoid
  treating a generic inbox as an already-specified reminder-management list.
- All 40 rows use `notifications` in the actor/role field. This denotes a feature area, not
  a user or authorization decision. Define actor, recipient and source-record scope for each
  read, mutation, notification tap, source completion and preference restoration. In
  particular, “own reminder” does not imply permission to edit another person's reminder or
  mark another person's alert read. Resolve policy rather than inferring roles from this review.
- All 40 rows have `TO_REVIEW` in screen, action, state and acceptance-test columns. The
  catalog names `S-ALERTS-01` but leaves its metadata provisional; the blueprint describes
  `S-REM-01` only as a proposed destination, and that ID has no catalog row. Neither screen has
  its relevant action/field rows or scoped QA links established by this comparison. The
  eight illustrative `REM-01`–`REM-08` scenarios in the reminders document are planned, not
  executed or proof of complete coverage.
- Define expected behavior and negative tests for denied Android notification permission,
  stale or unauthorized deep links, per-recipient visibility, duplicate trigger/retry after
  reboot, timezone changes, critical dismissal/clear behavior and lock-screen redaction.
  The existing reminders document proposes several such rules, but tests and mappings remain
  unverified. Do not promise precise OS delivery or treat an unread-state change as completion
  of the source business operation.

Suggested disposition: add and trace the missing list candidate, decide permitted actor/scope
by owner policy, reconcile canonical destination(s), enumerate actual actions/fields/state
IDs, and link precise planned positive and negative test IDs. Keep UIREF-158 open until each
clause has been reviewed independently; the B00 gate remains blocked.
