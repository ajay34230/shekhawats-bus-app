# Master specification reconciliation

Snapshot: `1001b4d` on `main`; subsequent changes on main must be rechecked. The uploaded
master and its 133 extracted blocks pass their recorded SHA-256 and byte-size checks with
`python3 scripts/verify-master-spec.py`. This is source integrity evidence only.

## Existing work

- Native Kotlin/Compose project has a toolchain probe in `MainActivity.kt`; the checked-in
  code is not a functioning ticketing or fleet management app.
- Blueprint documents B00–B27 exist. B27 task rows and E-026 exist, but NOW and PHASES
  still point to B26 / B27 not started. Their status needs reconciliation with current main.
- README reports a prior successful debug build, and says runtime testing was not run.
  No current build or device test has been performed as part of this reconciliation.
- The B00 audit says the original reference-prompt sweep (B00-05) is open and the gate is
  not passed. TASKS calls B00-05 `VERIFIED_SPEC` for a controller/rules/cards review; this
  does not itself demonstrate the separate reference-prompt sweep. Phase tracking reports
  B00 `VERIFIED_WITH_TRACKED_DEBT`. These statements need a clause-level evidence review.

## Work remaining

1. Inventory both original reference prompts and trace every mandatory clause to a requirement,
   role, blueprint destination and appropriate tests. Reconcile existing B00 evidence and status.
2. Audit existing blueprint documents against phase cards, original requirements and mandatory
   screen template; a document or VERIFIED_SPEC task row alone is not proof of full coverage.
3. Complete and verify the remaining B28–B44 blueprints in sequence and pass the blueprint gate.
4. Complete D00–D48 implementation and verification. D49–D52 remain locked under the master.
5. Run real-device, printer, finance and recovery checks as applicable; retain explicit blockers
   for unavailable hardware and unresolved business policies. Do not claim release readiness.

The other contributor may be actively updating `main`. This assessment does not change its state
files or assume that a document contains implemented features. Review and reconcile against the
latest commit before applying updates.

## Focused B27 check

Reviewed `blocks/phases/B/B27.txt`, `blocks/rules/B_SCREEN_TEMPLATE.txt` and
`B27-STAFF-DUTY.md`. The existing B27 document covers key business rules, restrictions and
states, but it is a phase overview, not the complete mandatory contract for every screen.
For example, the staff list lacks an annotated phone wireframe, an ordered element table,
explicit action-applicability matrix, motion/accessibility fallback and concrete acceptance
scripts with test IDs. Equivalent per-screen checks remain necessary for the other B27 flows.
Thus E-026 supports that the card and document were read, not a complete template-coverage gate
or runtime behavior. Do not promote B27 to a completed blueprint on that evidence alone.
