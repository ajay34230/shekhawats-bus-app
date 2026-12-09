# Progress checkpoint

Last updated: 2026-12-09 (Asia/Kolkata). Read `.busfleet_ai/NOW.md` and
`.busfleet_ai/EVIDENCE.tsv` for the detailed chronological log.

## Current phase state

- **B00:** VERIFIED_SPEC at scope gate; B00-05 source sweep and B00-06 owner/destination/unknown checks are complete (E-317/E-318).
- **B01:** IN_PROGRESS; the 66-ID catalog has names, provisional roles and phase provenance (E-319–E-327); distinct-flow adjudication, specialist assignment filters, Driver form arguments, per-screen deep-link payloads, runtime route enforcement and A–H contracts remain open. Catalog type/action/dependency metadata is filled for all 66 screens from existing phase documents; entry and alternate-entry paths are filled for all 66 IDs (44 generic entry placeholders replaced). Component assets, payroll and depot/agent are optional modules; the tax step stays visible with GST as an optional section. All entries remain unverified, with feature-flag, scope and full A-H contract work open.
- **B44:** BLOCKED. Blueprint signoff is not approved.
- **D00 / D02:** IN_PROGRESS. A partial core app exists; neither phase is complete. The owner requested and received a debug APK built from commit `b1eba694cd6f368b9213109d15701af2062d6550`; current icon/UI edits are newer and not part of that APK.
- D49–D52 remain locked future scope. Continue coding/linking/integration before additional builds or device checks unless the owner requests a new build.
- No login or role-selection flow is to be added in this pass; keep direct open access as requested. Multi-role permissions are not implemented.

## Blueprint and source review

The indexed master has 133 verified blocks. The two original prompts contain 377
nonempty lines: 228 substantive, 131 tentative headings and 18 citations. The
candidate trace has 4,962 rows. All 228 substantive lines have now been compared
against the source and relevant phase/artifact evidence; all remain
REVIEWED_WITH_OPEN_ISSUES (0 unreviewed, 0 incomplete spot checks). This is not
requirement approval or B44 signoff. Fourteen draft exact trace links exist; 4,948
candidates still need exact screen/action/state/test links. B00 scope gate is verified; next is B01 screen/role/deep-link reconciliation.

All 23 required blueprint paths exist, but content and signoff are incomplete. The
catalog contains 66 screen IDs, including the 12 setup/login screens from B03. B01 defines separate general (`S-LOCK-01`) and conductor shift (`S-C-06`) unlock intents; credential reuse and transitions remain open. `S-C-03` remains unassigned because no source defines it. The action registry has 56 rows and the field
registry has 52, covering only S-C-02, S-FIN-05 and S-PRINT-01. The QA matrix has
65 unique cases: 8 PLANNED and 57 DRAFT_UNLINKED; all 65 evidence cells are NOT_RUN.
Three static wireframes cover S-C-02 in phone, tablet and large-text variants. No
interactive prototype or app-wide screen acceptance exists. B44 retains `BLOCKED`
status in its signoff record.

The 12 setup/login catalog entries are blueprint-only. The owner has directed that
no login or role-selection system be added in this coding pass; the app remains open
for direct use.

## App implementation and evidence

The native Compose app has partial local workflows for fleet, stops/routes,
origin–destination fares, income, expenses, cashbook, financial records, dashboard,
reminders and settings. Recent usability work added everyday Hindi, large tap
controls, saved route/stop choices, financial filters, archive/restore, record backup
and filtered CSV export. Cashbook now supports an owner-entered opening cash balance
and date, shows a cash-on-hand estimate from recorded cash movements, and stores
append-only actual cash counts with variance when expected cash can be calculated.
Business-day closeout records preserve the expected/actual amounts and use the latest
count as the next cash checkpoint; later cash transactions prompt another closeout.
Per-person shift assignment and variance approval are not included. D02 adds Room storage and optional
WorkManager reminders; migration, notification, accessibility and runtime checks
remain incomplete.

Financial reports now use the configured business date for Today and period anchors,
the configured financial-year start for This year and fiscal quarter/half-year bounds,
and show the exact active report date range. A blank fiscal-year setting keeps the
January-to-December default; a blank business-day cutoff uses the calendar date.

GitHub Actions run 48255602300 succeeded for source commit
`b1eba694cd6f368b9213109d15701af2062d6550`; the workflow ran
`:app:testDebugUnitTest` and `:app:assembleDebug` and uploaded artifact
`busfleet-core-debug-b1eba694cd6f368b9213109d15701af2062d6550` (expires after
14 days). The user requested the APK; it was downloaded from the artifact and
provided. It is a debug build and has not been installed or checked on a device.
This run predates the current branding/UI source changes and does not verify them.
Do not run additional tests or builds until the remaining coding pass is complete.

## Owner-directed design

For B02 and subsequent UI implementation, the interface should be colorful,
beautiful, professional, animated and interactive while remaining easy for
low-literacy users: simple large controls, natural everyday Hindi, readable status
text/icons, good contrast and purposeful motion that respects system/reduced-motion
settings. This preference is recorded; it is not yet a completed design system or
visual acceptance result.

## Active blockers and next work

Continue coding and integration of the prioritized core flows first, including
ticket integration and app-wide visual/UI completion. Basic opening cash balance,
daily closeout and business-day/fiscal report filtering are now implemented at source
level; per-person shift assignment and variance approval remain deferred. Route-collection income now offers an exact saved-fare estimate, but tickets are not linked to that fare ledger yet. Then
resume testing, device checks and remaining trace/role/screen contracts. Fare amounts
and printer model remain unset; acceptance is deferred by the user until coding is
complete.

Latest core coding changes are published on GitHub `main`: cashbook and report
integration at `f9097040fa023ca1df9a0fa97668350eb51eda7c`, followed by dashboard
drill-through at `bd735922f8733bcff1648620496000a3f03fe050`. These commits do not
close B01/B44 or open D00/D02 work. Canonical references:
`docs/PLAN.md`, `docs/REQUIREMENTS_TRACE.md`, `docs/DECISIONS.md`,
`docs/KNOWN_ISSUES.md`, `docs/blueprint/19_BLUEPRINT_SIGNOFF.md`.

## Coding continuation (2026-12-09; E-333)

Cash checkpoints now choose the latest eligible business date first and use save
time only to break ties, preventing a late-entered older count from rolling the
balance backward. Closeout persistence completes before the dialog dismisses;
failed saves leave the entered amount available for retry. Financial CSV filenames
use the configured business date. `git diff --check` passed; the Hindi dictionary
has 391 keys and no duplicates. Tests, builds and device checks remain deferred;
D00/D02 remain in progress.

## Coding continuation (2026-12-09; E-334)

Dashboard income and expense totals now open Financial Records filtered to the
selected total's type and the configured business day. The totals expose button
semantics for touch and accessibility, and the hint is translated in the Hindi
dictionary. Source-level work only; tests/build/device checks remain deferred.

## Coding continuation (2026-12-09; E-335)

Cashbook, financial records, income and expense filters now include a custom
inclusive start/end date range. The visible totals and exported CSV rows use the
same filtered entries. Reversed or invalid dates show an inline explanation and
produce no rows rather than silently falling back to all time. Source-level work
only; tests/build/device checks remain deferred.

## Coding continuation (2026-12-09; E-336)

Added the generated FleetBus Pro mark as the Android launcher icon at standard
densities and as an adaptive icon on Android 8.0+, and added root/web-ready ICO
and PNG favicons. The home screen now has a branded summary panel and larger
color-coded quick actions with clear symbols and animated size response. This is
a focused visual improvement, not completed app-wide design acceptance. No
build/test/device checks have run on these current UI/icon changes.

## Build delivery (2026-12-09; E-337)

At the owner's request, GitHub Actions run 48255602300 assembled a debug APK for
commit `b1eba694cd6f368b9213109d15701af2062d6550`. The workflow also ran the JVM
unit-test task. Artifact 16259913671 was downloaded and the APK/checksum matched:
`7e24b436b18f8a5ce642bb36e22a79783005abb5d96f9cdc44036cfc18847416`. Device
installation was not performed. This artifact predates E-336 branding/UI edits.
