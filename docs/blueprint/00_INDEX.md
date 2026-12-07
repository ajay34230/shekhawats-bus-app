# Blueprint index — work in progress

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
- [Information architecture](03_INFORMATION_ARCHITECTURE.md): 53 canonical IDs currently
  inventoried in the [screen catalog](05_SCREEN_CATALOG.csv); estimated distinct count pending.
- [Role matrix](02_ROLE_ACCESS_MATRIX.csv): 189 provisional role/capability mappings transcribed
  from the [source matrix](../../requirements/ROLE_MATRIX.md); authorization remains unverified.

Remaining mandatory outputs are listed in `requirements/spec/blocks/rules/B_DELIVERABLES_A.txt`
and `B_DELIVERABLES_B.txt`. Do not mark the overall blueprint gate passed until trace coverage,
roles, screen contracts, actions, fields, states, wireframes and tests have actually been audited.
