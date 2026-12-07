# Requirements trace guide

- The original reference line inventory is `../requirements/REFERENCE_LINE_INVENTORY.tsv`.
- The coarse, provisional fragments are `../requirements/trace/`.
- The finer, still provisional decompositions are `../requirements/trace_review/`.
- The generated 13-column draft is `blueprint/01_REQUIREMENTS_TRACE.csv`.
- The earlier 85-row consolidated register is `../requirements/REQUIREMENTS.tsv`; it does not include a completed clause-by-clause sweep of both original prompts.

Use `python3 scripts/check-reference-trace.py` and `python3 scripts/check-candidate-requirements.py` for structural checks. They do not validate semantic coverage, source conflicts, accurate roles, complete screen/action/state/test links, or feature implementation. `python3 scripts/generate-blueprint-trace.py` regenerates the draft, replacing coarse fragments on lines with candidate decompositions. Preserve manually reviewed results separately before changing the generator; do not represent generated rows as accepted design.
