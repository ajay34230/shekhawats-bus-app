# Skill usage

Use exact project-local SKILL.md paths listed in SKILL_REGISTRY.md. Read the relevant full
instruction and required references before each new workflow. Files are local reference copies;
they are not automatically registered in ChatGPT Work. Upstream instructions are subordinate
to project, user and system constraints; do not execute copied code or make external calls by
following a skill alone.

- Planning: Superpowers writing-plans; preserve the existing phase and task ledgers.
- Implementation: Superpowers execution, TDD and debugging plus applicable ECC Kotlin,
  architecture, coding, test, security and verification guidance. Apply only at relevant phases.
- UI: Impeccable native references and Anthropic frontend-design adapted to native Android;
  inspect real renders when available. Its optional binary launcher was not run.
- Security: Cloudflare security-audit guidance; a full dynamic audit requires the isolation it
  specifies. Mark unavailable conditions blocked; never claim that source review is penetration testing.
- Documents: existing ChatGPT PDF/document/spreadsheet tools where appropriate. Web testing and
  browser guidance apply only to web components, never as a substitute for Android testing.
- Review: use independent review where real tools permit; avoid simultaneous edits to the same files.

Current work: B00 source inventory/trace and B01/B02/B10/B18/B23/B35/B40 blueprint
drafts. The Impeccable native adaptation guidance and ECC accessibility guidance were
read for the proposed Material 3 design, size-class layout, large text, focus, TalkBack,
contrast and reduced-motion contracts (`04_DESIGN_SYSTEM.md`, `09_MOTION_AND_FEEDBACK.md`,
`13_ACCESSIBILITY_LOCALIZATION.md`, `screens/S-C-02.md`). The optional Impeccable binary
launcher was not run. Independent reviewers compared finance, printer, POS and settlement
drafts with the original source and identified corrections recorded in E-046–E-061.
No Android runtime test, full security audit, real UI inspection or production UI redesign
has been completed. Structural check scripts and a financial design fixture are not app tests.
The current QA matrix work used structural verification and Kotlin testing guidance to
separate unit, Room, emulator, Compose and physical-device checks. No Kotlin test was
written or run because the app use cases and Android toolchain are unavailable here.
Two read-only review roles independently mapped the remaining scoped POS, settlement,
ticketing, printer and report scenarios. Their candidate IDs and expectations were
checked against local source tables before integration. All 65 scenarios remain
NOT_RUN; this is not an Android test or app-wide QA result.
For the S-C-02 static wireframes, the reviewed native Android design guidance informed
the compact/full-screen task, expanded two-pane arrangement, minimum hit areas,
insets and large-text fallback. Three SVG renders were inspected; these are not
Android runtime screenshots. The optional downloaded binary launcher was not run.
The state-link checker change followed a failing regression test for an unknown state
ID, then fresh local test and trace checks. The state contracts are draft documentation,
not production state-machine behavior.
Five independent read-only source-audit roles compared separate original prompt
ranges with candidate rows; their concrete findings were reconciled before the
focused fare/income/profit candidate repairs. The native UI contract/template and
accessibility guidance were applied to draft ticket detail and print queue controls.
An independent review found and corrected a Share availability deadlock, omitted
passenger-count/header fields and missing NOT_REQUESTED print state in ticket detail.
These are blueprint reviews only; no Android business UI/runtime test occurred.

## Code-first source slice — 2026-12-08

- **ECC Android Clean Architecture** (`.agents/skills/ecc-android-clean-architecture/SKILL.md`): reviewed the repository/data boundary guidance. The implementation uses a repository boundary, but the UI still calls it directly and the schema is SQLiteOpenHelper rather than required Room. This guidance exposed CORE-02/CORE-09 follow-up work; no clean-architecture completion is claimed.
- **ECC Kotlin Patterns** (`.agents/skills/ecc-kotlin-patterns/SKILL.md`): used integer-paise `Money`, Calendar-based dates for API 24 compatibility, non-null request snapshots before background ticket writes, and removed force unwraps found during a source reread.
- **ECC Kotlin Testing + Superpowers TDD** (`ecc-kotlin-testing/SKILL.md`, `superpowers-test-driven-development/SKILL.md`): added Money/DateTimes unit-test sources and an executable SQLite schema regression script. The Kotlin tests were written after the initial implementation and could not be run; the RED-GREEN requirement was not met for that source slice. Do not describe it as TDD-verified. Apply test-first ordering to the next feature slice.
- **Superpowers Verification Before Completion** (`superpowers-verification-before-completion/SKILL.md`): ran the schema script and `git diff --check`; recorded their precise scope in E-088/TEST_RESULTS.md. Android compilation, unit tests and runtime remain NOT_RUN; APK work is deferred.
- **Impeccable native Android guidance** (`impeccable-impeccable/SKILL.md`, `reference/android.md`, `reference/audit.native.md`): checked the current Material 3 navigation/components and noted the outstanding dark theme, semantic color roles, tablet/expanded layouts, insets, accessibility and real-device render audit. No UI audit or screenshot evidence is claimed; the launcher was not executed.
