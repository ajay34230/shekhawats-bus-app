# Blueprint index — work in progress

**Set version:** 0.3 (working draft)

**Status:** IN_PROGRESS; no B44 approval

**Updated:** 2026-12-09 (Asia/Kolkata)

## Reading order

1. Read this index and `../../requirements/OPEN_QUESTIONS.md`.
2. Review the source inventory, provisional requirements trace and role matrix.
3. Review information architecture, design system, screen catalog, action/field registries and state machines.
4. Review motion, reminders, accounting, ticketing/printing, accessibility and offline boundaries.
5. Review journeys, QA, wireframes, prototype observations and the blocked signoff last.

**Scope:** Offline-first Android blueprint through B44. D49–D52 remain locked future scope.
**Assumptions:** Unresolved owner policies remain unset; draft/candidate status does not mean verified or implemented. See the linked decisions and open questions.

The binding sources are the indexed master under `../../requirements/spec/` and the existing
phase documentation under `../busfleet/`. The project targets native offline Android. Existing
phase overviews are starting material; their status is not proof that every required screen,
action, field, state and test has a contract.

- [Provisional requirements trace](01_REQUIREMENTS_TRACE.csv): candidate decompositions replace
  coarse source fragments for the lines they address. All rows remain unverified. `TO_REVIEW`
  fields require screen, action, state and acceptance mappings. This trace is not evidence of
  implementation or blueprint acceptance.
- [Reference line inventory](../../requirements/REFERENCE_LINE_INVENTORY.tsv): all nonempty
  lines of both original prompts, with hashes and review status.
- [Original trace fragments](../../requirements/trace/): bounded source references.
- [Candidate decompositions](../../requirements/trace_review/): selected lines with finer
  requirements; each still needs semantic comparison to its source.
- [Owner questions](../../requirements/OPEN_QUESTIONS.md): unconfigured business policies.
- [Information architecture](03_INFORMATION_ARCHITECTURE.md): 66 canonical IDs currently inventoried in the [screen catalog](05_SCREEN_CATALOG.csv); distinct-screen reconciliation remains pending.
- [Role matrix](02_ROLE_ACCESS_MATRIX.csv): 189 provisional role/capability mappings transcribed
  from the [source matrix](../../requirements/ROLE_MATRIX.md); authorization remains unverified.
- [Reports and accounting UX](11_REPORTS_AND_ACCOUNTING_UX.md) and
  [ticketing/printing UX](12_TICKETING_PRINTING_UX.md): scoped draft contracts, not live reports
  or printing.
- [End-to-end journeys](15_USER_JOURNEYS.md): planned paths and failure/Back behavior;
  many routes and controls still lack contracts.
- [QA matrix](16_QA_MATRIX.csv): 65 of 65 planned scenarios in five draft areas;
  57 lack exact trace links and all are NOT_RUN. This is not app-wide QA coverage.
  [Structural check](../../scripts/check-qa-matrix.py) verifies IDs, sources and
  linked tuples, not test execution or semantic completeness.
- [Static wireframes](17_WIREFRAMES.md): three `S-C-02` variants in
  [wireframes/](wireframes/), not Android screenshots. Other screens remain open.
- [Prototype review record](18_PROTOTYPE_REVIEW.md): static visual inspection only;
  real interactive tasks and device observations NOT_RUN.
- [Blueprint gate record](19_BLUEPRINT_SIGNOFF.md): explicit BLOCKED decision and
  measured coverage; no approval or implementation handoff yet.

Remaining mandatory outputs are listed in `requirements/spec/blocks/rules/B_DELIVERABLES_A.txt`
and `B_DELIVERABLES_B.txt`. Do not mark the overall blueprint gate passed until trace coverage,
roles, screen contracts, actions, fields, states, wireframes and tests have actually been audited.
