# UI reference lines 091–187: independent review notes

Scope: `requirements/spec/blocks/original_reference_only/BusFleet_Pro_UI_UX_Blueprint_Prompt.txt`,
lines 91–187, compared against `REVIEW-UIREF-*` candidate rows in
`docs/blueprint/01_REQUIREMENTS_TRACE.csv` and the corresponding
`requirements/trace_review/UIREF-*.tsv` packets. This is a **candidate and
mapping audit**, not a reviewed requirement set or B44 signoff. No shared status
table was changed.

Structural sweep: the inventory marks 48 lines `CANDIDATE_DECOMPOSED` and 46
lines `SOURCE_HEADING` in this range. The 48 substantive lines have 1,502
candidate rows; no substantive line is wholly without a candidate. The 46
heading classifications have not been independently adjudicated here.

## Exact discrepancies to reconcile

| Source | Existing candidates | Finding and required disposition |
|---|---|---|
| UIREF-100 | `REVIEW-UIREF-100-17`, `-18`, `-21…24`, new `-28` | Source explicitly lists **reverse** among route-detail actions. `-17` covers reverse *preview* and `-18` a variant; new `-28` separately requires committing an authorized new version while retaining history and repeated-stop occurrences. Role, action/state/test links and runtime proof remain open. |
| UIREF-096 | `REVIEW-UIREF-096-21…22`, new `-35` | New `-35` specifies restoring period/scope/definition and reconciling refreshed dashboard value to the same authorized source set. Data refresh timing, exact definitions, role and test mappings remain open. |
| UIREF-106 | `REVIEW-UIREF-106-08…09`, new `-26…27` | Separate pause/resume actor and nonblank reason candidates were added; end-trip reason remains separate. The draft state machine names reasons, but none of these candidates links to an executable test. |
| UIREF-142 | `REVIEW-UIREF-142-05…08`, `-16` | License/expiry and wage basis have `role=staff`, and edit authorization is explicit only for contact data. This role field describes the subject, not an authorized actor; it must not be used to grant all staff access to wage or license editing. Resolve per-field editor/viewer roles and restricted payroll scope in use cases and negative tests. |
| UIREF-146 | `REVIEW-UIREF-146-15`, `-18…32` | `-15` covers scheduling an expiry reminder but does not explicitly cover configurable **reminder lead times**. More critically, every loan/EMI candidate `-18…32` has `role=maintenance`, including installment posting and payoff. This is a module label, not a finance permission. Reassign distinct owner/accountant permissions and denial tests before any access contract is implemented. |
| UIREF-172 | `REVIEW-UIREF-172-01…23` | Source makes a clickable prototype **optional** while requiring annotated wireframes and complete workflow click/state/back-path descriptions. `-03…14` say “Prototype” without distinguishing a static annotated journey from an interactive prototype. Clarify which deliverables are mandatory; do not mark a static SVG as a tested clickable flow. |
| UIREF-179 | `REVIEW-UIREF-179-01…95` | Candidate rows enumerate matrix columns/entities and demand per-cell reason/action/test IDs, but they are not the matrix itself. Verify an actual cell-level disposition for each entity/action pairing, including denied and N/A states, before claiming the quality gate. |

## Cross-cutting mapping gap

All 1,502 candidate rows in this range remain `CANDIDATE_UNVERIFIED`; only eight
have a non-placeholder screen link, leaving 1,494 without one. The
source-to-screen/action/state/test fields are `TO_REVIEW` for the sampled rows
above. The role column frequently contains a topic rather than an actor:
`finance` for UIREF-118/122/124/126, `inventory` for UIREF-138, `staff` for
UIREF-142, `payroll` for UIREF-144, `maintenance` for UIREF-146, `data` for
UIREF-162, `qa` for UIREF-179 and `ticketing` for UIREF-182. These are not
authorization rules. In particular, a `B29` destination is not a permission
role for a loan, nor does a candidate reading “test X” establish a test
implementation or result.
High-risk paths still need exact IDs and negative acceptance for role denial,
financial correction, backup/restore, printer uncertainty and optional cloud
visibility. The examples above are the concrete discrepancies found in this
pass; they do not exhaust the 48 lines or approve the remaining candidates.

## Follow-up order

1. Resolve `UIREF-146` loan authorization and `UIREF-142` wage access before any
   financial/staff screen contracts rely on these role fields.
2. Add the missing route reverse action/guards and reconcile the stage pause/resume
   reason clauses against B06/B09 state contracts.
3. Define optional prototype terminology and the source/KPI return reconciliation.
4. Review each of the other candidate rows against its source and owner/permission
   policy, then link a screen, action, state, data effect and planned test.

No Android action was implemented or tested by this review.

Follow-up E-084: all 31 UIREF-144 payroll candidate role labels have been changed
from the module name `payroll` to proposed owner/granted-accountant actors, with
staff-own summary/payslip reads limited to relevant rows. This narrows metadata but
does not settle approval segregation or implement confidentiality; those tests and
exact links remain open.
