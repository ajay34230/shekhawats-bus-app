# S-TRIP-06 — saved ticket detail (A–H draft)

Status: **design draft; no Android screen, renderer or test exists**. Sources: B11,
D13, original development prompt lines 86–87, original UI prompt line 110,
`12_TICKETING_PRINTING_UX.md`, `B_SCREEN_TEMPLATE.txt` and the role matrix. The
candidate requirement IDs and full action/field registry are still unreviewed.

## A. Identity and permission

One canonical detail for an already persisted ticket. Owner sees company scope;
manager sees granted trips; conductor sees own trips; accountant sees granted
read-only financial detail; inspector sees authorized read-only lookup. Driver and
unassigned roles are denied. Reprint/COPY is limited to owner, manager or the
conductor's own trip. Refund is a scoped request or approval in `S-TRIP-07` and
never edits the ticket here. Every direct read, deep link, share, print and child
record fetch rechecks session and record scope in a use case, not only the UI.

## B. Entry, exit and restoration

Enter with opaque `ticketId` from `S-TRIP-05` history, `S-C-02` last-ticket
result, `S-PRINT-01` job detail or authorized local QR/manual lookup. Resolve the
ID only after role/scope checks; invalid, missing, foreign or stale IDs display a
safe not-found/denied state without leaking serial or passenger data. The caller's
filter, scroll and selected row remain in its navigation state. Back returns to that
caller, then to the authorized role root if the caller has become inaccessible.
After unlock or process restart, recheck scope and reload the persisted ticket;
never reconstruct an issued result from a UI flag. This screen has no unsaved sale
draft or second top-level tab. An external share target returns to this detail with
focus restored to Share; a failed/cancelled export shows no success message.

## C. Placement and adaptation

| Region | Phone portrait | Tablet / landscape |
|---|---|---|
| Top inset | Back at start; serial, issued/amended/void/refund status and scoped overflow at end | Same app bar over detail pane; history list may stay at start |
| Context | Bus, route, direction, business date and local issue time | Context pinned above selected receipt, not copied into a fake second record |
| Main scroll | Receipt, Payment, Print history, Corrections in that order; section switch scrolls within one main container | Receipt and selected history side by side with one ticket selection and logical linear focus order |
| Bottom | Share and permitted Print/COPY near thumb reach; Refund link as a clearly separate correction action | Actions with selected receipt; none hidden by IME or system insets |

At 200% text, labels and money wrap without clipping, amounts remain associated
with their categories, and sections stack vertically. QR has a text equivalent and
manual ID/serial lookup path. Preview width selector (58 mm, 80 mm, A4) affects only
the rendition, never stored money. No passenger name/phone is required for a sale.

## D. Ordered elements and values

| ID | Label / key, placement and emphasis | Visible/active condition and persisted source / accessibility |
|---|---|---|
| TD-01 | Back / `ticket_back`, top start | Always; safe caller/root, including denied and export-error states. |
| TD-02 | Serial and status / `ticket_serial_status`, top title | Ticket serial and issued/amended/void/refund status from immutable ticket plus linked events; state spoken in text, not color. |
| TD-03 | Context / `ticket_journey`, beneath title | Saved business name/address/optional logo header, bus, trip, route direction, origin/destination occurrences, issue/journey time and business date; omit a logo if none was stored. |
| TD-04 | Receipt lines / `ticket_fare_lines`, main first | Passenger category, quantity, unit fare, line total and explicit total passenger count; saved fare/version, discount and tax only if configured; grand total in integer paise formatted as ₹. |
| TD-05 | Payment / `ticket_payment_status`, main second | Saved allocation and current linked evidence; cash/manual verified/pending/external confirmed/credit distinguished. QR display or intent return cannot mark paid. |
| TD-06 | QR and label / `ticket_local_lookup_qr`, receipt footer | Opaque local ticket ID only; text says local lookup, never authenticity or payment proof. Text ID remains selectable. |
| TD-07 | Footer / `ticket_footer`, receipt end | Historical business footer and renderer version; optional logo/versioned asset from saved snapshot. No passenger PII or secrets. |
| TD-08 | Print history / `ticket_print_history`, main third | NOT_REQUESTED intent for Issue only or job attempts, profile identity, COPY marker, timestamps, queued/sent/confirmed/unknown/failed status from persisted records; no invented paper result. |
| TD-09 | Corrections / `ticket_corrections`, main fourth | Linked amendment, void, refund obligation and actual disbursement with actor/time/amount/reason subject to role scope; original remains readable. |
| TD-10 | Preview / `ticket_preview`, scoped sheet | 58/80mm/A4, Hindi/English wrapping and QR quiet zone; only from a real saved renderer, unavailable if renderer is absent. |
| TD-11 | Share PDF/image / `ticket_share`, sticky or overflow | Enabled when authorized and a real renderer is available; tap generates the file and scoped content URI, then opens Android recipient selection only after generation succeeds. Show progress/error/cancel; no claimed delivery. |
| TD-12 | Print/COPY / `ticket_print_copy`, sticky | New requested job for saved ticket; if output may exist, explicit COPY warning and reason. Reuse serial and snapshot; no new fare/ledger/occupancy. |
| TD-13 | Refund/correction / `ticket_refund`, separate action | Eligible authorized actor and policy only; opens `S-TRIP-07` with original ID. No in-place edit here. |
| TD-14 | Open queue / `ticket_open_queue`, overflow | Scoped `S-PRINT-01` for this ticket; temporary context overrides stored queue filters without changing preference. |
| TD-15 | More / `ticket_more`, top end | Order: Preview, Open print queue, Share, Refund/correction (permission gated), Help. Disabled/unavailable actions explain why. |
| TD-16 | Error / `ticket_detail_error`, at affected section | Not found, denied, storage, generation, printer, invalid linked data distinguished; retry reads persisted state and does not issue a sale. |

Translation keys are proposals, not resources. English/Hindi copy and plurals need
native review. Selectable serial is permitted only after scope checks. No automatic
file generation, share or printer retry occurs on opening this screen.

## E. State, effects and error handling

Loading starts with no previous ticket's sensitive content visible. Scoped lookup
returns saved snapshots and linked event streams; empty/error/denied states retain
Back and safe Help. Receipt/preview switching is read-only. `GenerateTicketDocument`
uses the saved snapshot and renderer version, writes a private temporary file and
exposes a time-limited scoped content URI only after success; failure, cancellation
or low storage cleans a partial file and never reports a share. Android Sharesheet
opening is not proof the recipient delivered a message while offline.

`RequestTicketPrint` first looks up any in-flight request key; it creates one durable
job against the existing ticket and does not post a sale. A safe pre-send retry of
the same job belongs to the queue; uncertain or previously printed output requires
a new audited COPY request with duplicate-paper warning, reason and same serial.
Only supported physical device evidence can set confirmed. Refund link revalidates
scope and remaining eligibility in `S-TRIP-07`; a changed policy or corrected ticket
may disable the action, with reason. Repeated taps are guarded by request key and
busy state; a crash resumes from persisted ticket/job, never a guessed outcome.

## F. Action applicability

| Action | Here / destination / N/A reason |
|---|---|
| View, search, filter, sort, reset | View one scoped saved ticket and linked history; search/filter/sort/reset belong to `S-TRIP-05`, not this detail. |
| Create, add, save, edit, delete, archive, restore, duplicate, hide, pin, favorite, reorder, bulk | N/A for an issued ticket. A new sale is a separate reviewed POS action; originals and posted entries cannot be mutated or removed. |
| Print, reprint, retry | Request a durable job; COPY for possible prior output with reason; queue handles proven safe pre-send retry. No new sale or generic retry of unknown output. |
| Share, export | Generate actual scoped PDF/image before Sharesheet; unavailable with explicit reason until renderer exists. |
| Cancel, void, refund, reverse | Authorized linked workflow at `S-TRIP-07`; no destructive local action or inline ledger rewrite. |
| Pay, record payment, approve, reject | N/A here; permitted payment evidence, refund approval/disbursement and corrections belong to their authorized workflows. |
| Reminder, snooze, mark read | N/A for ticket detail; alerts belong to inbox. |

Overflow order is defined at TD-15. A hidden role action is still denied by the
use case on direct invocation; a missing renderer/printer never creates a fake button.

## G. Feedback, motion and accessibility

Back and section selection respond immediately; loading/processing is labelled.
Persisted status updates may use a short nonblocking fade; no animation suggests
paper output or verified payment. Reduced motion removes transitions. Screen reader
reads serial, amount, payment and print state once, with focus returned to the
origin after modal/share dismissal. QR has the equivalent local lookup text; every
icon has a spoken action, state and disabled reason. Printer disconnect leaves the
receipt and Back accessible.

## H. Planned acceptance (NOT RUN)

| Test | Setup / action | Expected UI and data effect |
|---|---|---|
| TD-T01 | Open a saved offline ticket from history and last-ticket result | Same immutable serial, snapshots and line totals; Back restores caller filter/scroll; no new journal or job. |
| TD-T02 | Pending UPI, later independently confirmed allocation, refund obligation and actual disbursement | Distinct labels and linked chronology; QR alone never indicates paid; original remains. |
| TD-T03 | Render Hindi/English, long stop name and footer at 58/80mm and A4; export/share | Real readable PDF/image, QR quiet zone, private scoped URI; low storage/cancel cleans partial output and shows no success. |
| TD-T04 | Print once, lose acknowledgement, request COPY with reason | Unknown remains truthful; COPY retains serial and snapshot, appends audit/job; ticket and revenue unchanged. |
| TD-T05 | Direct deep link with foreign ID, expired session or inspector trying Print | No sensitive data before scope check and no job/money mutation; Back reaches safe root. |
| TD-T06 | Kill process during generation and print request, reopen offline | Actual persisted ticket/job state restored; no duplicate sale, job or false confirmation. |
| TD-T07 | Hindi at 200% font, TalkBack, portrait/tablet, reduced motion | All sections, QR alternative, status, disabled reasons and safe Back reachable with logical focus. |
| TD-T08 | Return from authorized QR/manual lookup to this detail | Exact ticket ID and scope rechecked before detail opens; unknown IDs stay in lookup with not-locally-verifiable result. Lookup route ID and its camera/manual tests remain unresolved. |

These are contract targets, not executed tests. The QR/scan route ID, exact action and
field registries, renderer, wireframes and device observations remain outstanding;
this draft does not pass B11, B42 or the B44 blueprint gate.
