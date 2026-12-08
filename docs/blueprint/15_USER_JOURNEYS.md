# End to end user journeys — B42 draft

Status: planned interaction paths, not a clickable prototype or observed usability
result. Source: original UI/UX B42 line 172, B01 navigation and B10–B39 phase cards.
Each arrow names a proposed route, sheet or action; many destinations have no A–H
screen contract or registered control yet. A step is **blocked for implementation**
until its route, use case, permission and test IDs are reconciled. Examples use
synthetic names and amounts only; no production records or fabricated screenshots.

## Common navigation rules

Fresh install starts in onboarding; locked sessions unlock before data access. Every
entry from a notification, QR, search or report rechecks role and record scope at the
use case, then returns to its caller. Back from a dirty form offers Keep editing,
Save draft if supported, or Discard draft; it never deletes a posted record. Back
from conductor POS returns to current trip, not shift close. After permission loss,
return to a safe authorized root. Saved filters and scroll position should restore
on detail Back; sensitive data never appears in a denial message. A failed local
write leaves draft input and a safe retry but no success banner. All paths work in
airplane mode; printing/export depend on their actual local adapters.

## J1 — Owner setup through dispatch

| Step and intended click | Window and visible outcome | Back / failure path |
|---|---|---|
| 1. Complete first-run business, device and owner setup | `S-ONB-01`: company identity, local owner credential, business-day policy and device/serial identity saved only after validation | Back preserves a draft where supported; duplicate identity or storage failure blocks completion |
| 2. Fleet tab → Add bus → Save | `S-FLEET-01/02`: registration, capacity and status in local master list | Duplicate registration/invalid capacity inline; Back prompts for dirty draft |
| 3. More → Stops → Add, then Routes → Add ordered stops → Save version | `S-STOP-01`, `S-ROUTE-01/02`: unique stop identities and ordered route occurrences; published version retained | Missing/repeated occurrence and dependent edit use version/review; Back returns list with prior filter |
| 4. Fares → configure segment/category fares → Preview → Publish | `S-FARE-01/02/03`: effective version with complete eligible segments and explicit start | Missing fare blocks affected sales; no retroactive rewrite of issued ticket snapshots |
| 5. Trips → schedule/assign bus and crew → dispatch | `S-TRIP-01/02/04`: one active trip/shift per authoritative device as policy permits | Overlapping bus/crew, expired document, out-of-scope actor or stale route blocks dispatch with reason |
| 6. Open current trip and return | Authorized trip detail, bus/route/fare snapshot visible; Back returns Trips | Restart restores real persisted state, never auto-issues a ticket |

Screens beyond the two detailed POS/settlement contracts remain catalog placeholders;
the exact form and action registry for J1 must be written before implementation.

## J2 — Conductor sale, paper fault, correction and shift close

| Step and intended click | Window and visible outcome | Back / failure path |
|---|---|---|
| 1. Unlock → Start assigned shift → Current Trip | `S-C-06`, `S-C-01`: authoritative trip, stage and last ticket, no automatic sale | Wrong role/closed trip returns safe root; no route details leaked |
| 2. Issue Ticket → destination → Issue only | `S-C-02`: one adult cash, exact breakdown; committed serial, balanced journal and `NOT_REQUESTED` print intent | Missing fare/capacity blocks; uncertain commit looks up request key; Back keeps trip open |
| 3. Select child/group and valid concession → Issue & print | Same POS recalculates lines and allocation; one ticket plus durable requested job | Printer absent does not erase sale; optional category missing blocks only that choice |
| 4. Select pending UPI or permitted split → Issue | Actual payment allocation displayed as pending/credit until independent evidence | Return intent/screenshot does not confirm cash; save failure preserves draft/key |
| 5. Tap last ticket → Receipt/Print history → open queue | `S-TRIP-06`, proposed `S-PRINT-01`: persisted ticket and actual job state | Permission, paper out or disconnect names cause; Back restores POS/trip context |
| 6. Unknown output → Print COPY → reason/confirm | Audited COPY of same serial with duplicate-paper warning; no new sale | Cancel decision leaves unknown; never auto retries after possible output |
| 7. Ticket history → authorized refund → select passenger lines and reason | `S-TRIP-05/07`: preview eligible remaining, approval, pending versus actual disbursement and seat effect | Invalid amount/closed trip without approval blocked; Back preserves immutable original |
| 8. Settlement → count drawer → review variance → close | `S-C-04`, `S-FIN-05`: expected versus actual and linked transfers/approval; close uses one request key | Variance names reason and required approval; no double ledger posting on retry |

Routine common ticket goal is ≤3 measured taps after trip setup; the group and UPI
examples are deliberately longer. Exact seat effect depends on enabled B30 policy.
Physical output, scan, PDF and refund tests are pending.

## J3 — Accountant income, expense, fuel, cash and report

| Step and intended click | Window and visible outcome | Back / failure path |
|---|---|---|
| 1. Finance → Income → Add manual income → Save draft/Post | `S-FIN-02`: source/category, trip/route attribution and payment; ticket-origin income stays read-only linked source | Duplicate source warning; failed post leaves draft, not a second ticket journal |
| 2. Expenses → Add → split allocation and attach receipt → Post | `S-FIN-03`: integer-paise total, vendor, due/reimbursement and balanced journal source | Sum mismatch/missing permission inline; Back prompts draft decision |
| 3. Fleet → Fuel → Add fill with odometer, quantity and full/partial flag | `S-FLEET-05` candidate form: fuel event and linked expense exactly once | Meter reset or unlike unit gives N/A efficiency; unsafe edit uses linked reversal |
| 4. Cashbook → choose drawer → Record deposit/transfer | `S-FIN-04/05`: outgoing drawer/incoming or in-transit bank state, revenue unchanged | Failed transfer has no partial side; bank credit not confirmed without evidence |
| 5. Reports → select business period/route → open KPI/table/drill | `S-FIN-11`: definition, source, unallocated cost, N/A and exact entries | Missing policy/data named; Back restores report filters and scroll |
| 6. Export PDF/CSV → preview scope → choose destination/share | Real local artifact with period, definitions, totals and privacy warning | Cancellation/no storage leaves no success claim; permission revocation blocks data |

J3 requires actual journal/Room mappings and report/export screen contracts; the
financial fixture is a design oracle, not a live report test.

## J4 — Mechanic defect to service close

| Step and intended click | Window and visible outcome | Back / failure path |
|---|---|---|
| 1. Fleet → Defects → Add fault/photos → Save | `S-FLEET-07` or proposed `S-ISSUE-01`: bus, severity, reporter and time; safety block visible to dispatch | Storage failure retains draft; no fabricated photo upload |
| 2. Open defect → create work order → assign authorized mechanic | `S-FLEET-08` or proposed `S-WO-01`: linked issue, estimate, status, labor and due | Assignment denied by scope; Back retains issue link |
| 3. Select stock part → reserve/consume quantity | `S-FLEET-09` or proposed `S-STOCK-01`: real stock movement linked to order | Insufficient stock blocks; failed commit does not decrement twice |
| 4. Record labor/part cost → verify service → close work order | One posted expense source and service history, bus availability updated by authorization | Reopen/correction requires reason/audit; no double expense from inventory and order |

J4 route IDs are not adjudicated. No work order, stock or mechanic UI exists yet.

## J5 — Manager reminder through renewal

| Step and intended click | Window and visible outcome | Back / failure path |
|---|---|---|
| 1. Alerts → filter Due → open document renewal reminder | `S-ALERTS-01`: local source, due date/priority, correct bus and document | OS notification denial still leaves inbox; deep link checks scope |
| 2. Snooze permissible notice or open exact document | Snooze reschedules local alert; source detail shows old expiry/history | Critical safety alert cannot be permanently hidden; Back returns filtered inbox |
| 3. Attach replacement and review expiry → save/approve | `S-FLEET-04` or proposed `S-DOC-01`: versioned document, issuer and new due rule | Invalid expiry/attachment or role blocks; old document retained |
| 4. Complete reminder from source change | Source-linked completion shown once, future reminder recalculated | Duplicate OS delivery does not duplicate source action; timezone/reboot behavior pending test |

## J6 — Owner backup and restore

| Step and intended click | Window and visible outcome | Back / failure path |
|---|---|---|
| 1. More → Backup → choose local export destination/password | `S-BACKUP-01`: counts, organization/device identity, encrypted versioned archive, progress | Cancel/no permission/low storage reports failure and cleans incomplete output |
| 2. Select archive → enter recovery key → stage/validate | Restore preview checks authentication, manifest/checksums/schema, attachments, serial/device IDs and financial totals | Wrong key/corruption/newer schema stops before touching live DB |
| 3. Compare counts and choose explicit replace or reviewed merge | One atomic restore/swap with rollback plan; posted ledger never blindly merged | Back cancels staged attempt; original live DB remains on validation failure |
| 4. Reopen authorized reports and print queue | Same totals and pending jobs, no reissue or replayed print after uncertain dispatch | New device needs reassigned serial/device identity; old device conflict warned |

No backup encryption/restore implementation or fault injection test exists; the
wizard details and owner choices still need contracts.

## Optional and future paths

- B30 reserved seat booking: only after the feature flag, per-segment inventory,
  hold clock and single-writer/device policy are fully specified. An expired hold
  returns selection to available state; cancellation releases exact segments once.
- B40 cloud conflict: future gated UI presents local/pending/synced/conflict/error
  with source timestamps and manual financial/seat conflict preview. Offline core
  never requires sign-in or shows a fake sync success. No deployment is planned.

## Review and gate

These are journey sketches, not executable button traces. For B42, each route,
sheet, dialog, tap, Back and failure branch needs a registered action/field/permission,
wireframe and test; run real task observations and record counts, errors and
screenshots only after the prototype exists. No path above is claimed complete.
