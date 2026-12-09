# Requirements trace guide

- The original reference line inventory is `../requirements/REFERENCE_LINE_INVENTORY.tsv`.
- The coarse, provisional fragments are `../requirements/trace/`.
- The finer, still provisional decompositions are `../requirements/trace_review/`.
- The generated 13-column draft is `blueprint/01_REQUIREMENTS_TRACE.csv`.
- The earlier 85-row consolidated register is `../requirements/REQUIREMENTS.tsv`; a separate semantic sweep now compares all 228 substantive source lines. Candidate rows remain unapproved and do not replace exact screen/action/state/test links.

Use `python3 scripts/check-reference-trace.py` and `python3 scripts/check-candidate-requirements.py` for structural checks. They do not validate semantic coverage, source conflicts, accurate roles, complete screen/action/state/test links, or feature implementation. `python3 scripts/generate-blueprint-trace.py` regenerates the draft, replacing coarse fragments on lines with candidate decompositions. Preserve manually reviewed results separately before changing the generator; do not represent generated rows as accepted design.

Current source review (2026-12-09): 228 substantive lines are REVIEWED_WITH_OPEN_ISSUES; 0 are unreviewed or incomplete spot checks. The 4,962 candidate rows remain structural/provisional, with 4,948 exact links still missing.

Current source review (2026-12-09): all 228 substantive lines are REVIEWED_WITH_OPEN_ISSUES; 0 are unreviewed or incomplete spot checks. This completes source comparison only. The B00 owner/destination/unknown scope gate is VERIFIED_SPEC; B01 inventory now has 66 catalogued IDs after registering the 12 B03 setup/login screens (E-319). The catalog is still provisional. 4,962 candidate rows remain provisional and 4,948 exact links are still missing.
