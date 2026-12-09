# UIREF-008–090 source comparison — independent draft review

Scope: original `BusFleet_Pro_UI_UX_Blueprint_Prompt.txt` lines 8–90 whose inventory
status is `CANDIDATE_DECOMPOSED`. Compared literal source sentences, the 1,046
`REVIEW-UIREF-*` rows for these 67 substantive lines in
`docs/blueprint/01_REQUIREMENTS_TRACE.csv`, and the controlling navigation text.
No trace row, semantic-review status or blueprint signoff was changed. Candidate
presence is structural coverage, not implemented UI or verified semantics.

| Range | Source IDs examined | Candidate rows | Assessment |
|---|---:|---:|---|
| UIREF-008–023 | 16 | 255 | Explicit warnings represented as candidate clauses; per-screen enforcement unverified. |
| UIREF-025–048 | 24 | 263 | Deliverable fields and required files represented; line 031 has weakened wording. |
| UIREF-051–058 | 8 | 133 | A–H screen template represented; actual screen contracts far from complete. |
| UIREF-061–069 | 5 | 218 | Tokens/navigation mostly represented; line 069 loses exact motion details. |
| UIREF-072–082 | 11 | 122 | Global action categories represented; line 081 narrows context for metadata. |
| UIREF-085–090 | 3 | 55 | Blueprint phase instructions represented; completion gate still open. |

Source IDs in scope: UIREF-008–023; UIREF-025–048; UIREF-051–058;
UIREF-061, 064–066, 069, 072–082, 085, 088, 090. All 67 have at least one
candidate row; lines 024, 049–050, 059–060, 062–063, 067–068, 070–071, 083–084,
086–087 and 089 are headings/blank lines outside this substantive comparison.

## Specific semantic issues

1. **UIREF-031, `REVIEW-UIREF-031-01…26`:** The source requires both
   `04_DESIGN_SYSTEM.md` **and** `design_tokens.json` to define the semantic system
   with theme, responsive and accessibility variants. Each of the 26 candidate
   summaries says “as applicable,” which could make one file's coverage optional.
   Resolve which definitions must be machine readable and which can remain prose;
   check both artifacts against the full mandatory set before signing off. This is
   an atomization wording risk, not a finding that the files are absent.
2. **UIREF-069, `REVIEW-UIREF-069-G04…G15`, `G16`, `G28`, `G42`:** The broad
   candidates retain motion categories but omit several source-specific targets:
   ease-out entry/ease-in exit/Material state easing; dialog initial scale `0.98`;
   160–220ms list movement; optional 120ms error emphasis; 150ms snackbar entrance;
   200–350ms chart update; and reduced-motion immediate/brief-opacity fallback.
   `G28` says “brief” but drops the ticket-success 120–180ms range. Add exact
   traceable timing/behavior requirements or explicit references to a versioned
   motion contract, with low-end device measurement deferred until a real build.
3. **UIREF-081, `REVIEW-UIREF-081-01`:** The source groups
   approve/reject/lock/unlock and says show actor, scope, amount and reason; the
   candidate limits this display to an “approval action.” The applicability for
   rejection, lock and unlock needs distinct review. Amount may be N/A for a
   nonfinancial lock, but actor/scope/reason/history and denial must stay visible
   as relevant. The other six candidates cover permission, atomicity, deep links,
   rejection and reopen at a general level.
4. **UIREF-064–065, `REVIEW-UIREF-064-01` and `065-01`:** These deliberately
   replace older tab labels with `CONTROLLER.txt:16` / `B_NAVIGATION.txt:2–3`:
   owner **Home | Fleet | Trips | Finance | More**, conductor **Current Trip |
   Issue Ticket | Ticket History | Settlement | Settings**. The rest of the
   source's behaviors are retained as candidates (32 and 27 rows respectively).
   During B01 check that old Ticketing/Operations and Sell/Trip/Tickets/More
   destinations remain reachable through the new canonical tree without duplicate
   roots; place close shift under Settlement and allowed printer/help under
   Settings. The two label candidates are a documented override, not a reason to
   discard older functions.
5. **UIREF-008–023, 025–048, 051–058, 061, 066, 072–080, 082, 085, 088,
   090:** Candidate summaries visibly enumerate the explicit source clauses.
   This comparison did not validate the claimed roles, all phase destinations,
   per-screen controls, negative acceptance tests or runtime behavior. In
   particular `REVIEW-UIREF-034-20…25` obliges a registry row for every kind of
   clickable surface, and `REVIEW-UIREF-033-01…04` demands a separate contract
   for each distinct screen, sheet, dialog and complex component. The current
   43 action rows and two A–H screen drafts cannot establish that requirement.

## Proposed next review steps

- UIREF-031 wording reconciliation is recorded in `requirements/trace_review/UIREF-025-035.tsv`; its 26 stable candidate IDs are retained. The other wording gaps remain open.
- Adjudicate the controller navigation overrides in the canonical B01 graph, then
  map each applicable candidate to screen, action, state, role and acceptance test.
- Audit each finished screen against A–H and action registry, and run actual
  phone/tablet/large-text tests before promoting any row to verified.

This report is an independent source comparison. None of the 67 lines is signed off;
the B00/B44 gates and production UI remain blocked by broader traceability and
acceptance work.
