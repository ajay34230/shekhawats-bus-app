# S-PRINT-01 — durable print queue (A–H draft)

Status: canonical ID and registered control/field draft; screen and route unimplemented. Source: original development
prompt D14 (line 89), UI/UX prompt printer queue (line 112), B12 contract and the
`DEVATOM-089-*` / `REVIEW-UIREF-112-*` candidate rows. Q-06 must identify actual
printer hardware and supported acknowledgement before any adapter capability is final.
No queue UI, printer adapter or hardware test has been implemented.

## A. Identity and permission

Conductor sees print jobs for assigned active or historical trips within record scope;
owner/manager sees authorized fleet scope. Printer profile administration and test print
require the separate printer-settings permission. A job is always linked to a persisted
ticket or other supported document; this screen cannot issue, void or alter a sale.
Unauthorized deep links reveal neither the serial nor passenger details.

## B. Entry and exit

Enter from `S-C-05` printer settings, `S-C-02` status chip or saved ticket detail
`S-TRIP-06`. Back returns to the actual authorized origin, then safe role root if the
origin is inaccessible. A ticket-specific link opens a temporary scoped view even if
the stored filter would hide those jobs; clearing the context restores that filter.
A locked session goes through `S-C-06`; scope is
rechecked after unlock and before each job action. Details are a sheet on this screen;
printer profile configuration stays in `S-C-05`. No duplicate queue instance is pushed
when reselecting the queue tab/shortcut.

## C. Arrangement

| Region | Phone | Expanded / landscape |
|---|---|---|
| Top | Back, title, actual connection/profile status and accessible filter | Same controls in a narrow header |
| Main | Single scroll list, newest first by persisted enqueue time; status, ticket serial, time and attempt count on every row | List and selected job detail in separate panes with one selection state |
| Job detail | Bottom sheet with event history, printer capability, safe action and exact reason | Adjacent detail pane; actions remain with the selected job |
| Empty/error | Local empty state or distinct paper, disconnect, permission and profile guidance | Same content, no blank pane |

Respect system/IME insets and 200% text; status is text plus icon, never color alone.
Use a list rather than dense columns at narrow widths. Filters are status, date and
authorized printer profile; clear filter restores all in-scope jobs, not history.
Long serials wrap or copy accessibly. Keep manual recovery adjacent to its job.

## D. Elements and values

| ID | Label / source | State and accessibility |
|---|---|---|
| PQ-E01 | Back / navigation origin | Always available, including disconnected/permission-denied states. |
| PQ-E02 | Printer status / observed adapter and chosen profile | Distinguish paired, connected, disconnected and unknown; no invented paper/battery status. |
| PQ-E03 | Filter / local job history | Status/date/profile options, clear and result count; announce active filters. |
| PQ-E04 | Job row / persisted job, ticket and attempt records | Serial, requested time, state, last error and attempt count; no passenger name in list. |
| PQ-E05 | Job detail / immutable ticket and append-only print events | Target profile, document version, status chronology and capability, with accessible timestamps. |
| PQ-E06 | Cancel queued / job state | Only unsent `queued`; confirm serial and consequence, audit actor and reason. |
| PQ-E07 | Retry safe pre-send failure / transport event | Only adapter-proven no-output pre-send failure; reuse job identity and guard concurrent dispatch. A byte count alone is insufficient proof. |
| PQ-E08 | Print COPY / explicit decision | For `unknown` or previously printed output, warn of possible duplicate paper, require reason, create audited COPY job with same serial and no sale. |
| PQ-E09 | Open saved ticket / scoped ticket ID | Authorized detail `S-TRIP-06`; no new issue. |
| PQ-E10 | Share PDF / saved ticket and renderer | Enabled when renderer and record scope are available; tap generates a real file, then opens Android recipient choice only after success. Label as fallback, never as printer success. |
| PQ-E11 | Printer setup / `S-C-05` | Open authorized profile settings for absent/disconnected printer. |
| PQ-E12 | Error guidance / recorded cause | Separate paper out, disconnect, permission denial, no profile, timeout and unknown delivery wording. |

`PQ-E01…12` are visual element identifiers, not acceptance tests. The draft action
registry defines `PQ-A01` Back, `PQ-A02…04` filter open/apply/reset,
`PQ-A05` job detail, `PQ-A06` cancel unsent, `PQ-A07` proven no-output retry,
`PQ-A08` audited COPY, `PQ-A09` saved ticket, `PQ-A10` real PDF share,
`PQ-A11` printer setup, `PQ-A12` sort, and `PQ-A13` clear temporary ticket context.
`PQ-F01…14` register profile and observed state, filters/context, linked job identity,
status, time, attempts, recorded error, verified acknowledgement capability, cancel
and COPY reasons, idempotency key and actual PDF availability. Error guidance itself
is read-only; no fake dismiss/retry or confirm-printed action is registered.

Proposed localized keys `print_queue_title`, `print_job_status`, `print_cancel_queued`,
`print_retry_before_send`, `print_copy_with_reason`, `print_open_ticket`,
`print_share_pdf`, `print_setup_printer`, `print_permission_help` need Hindi copy,
plural and TalkBack review. Values come from persisted local records and observed
adapter state; no mock confirmation is displayed. Focus moves to the opened detail,
then returns to its row. Actions have spoken label, state and disabled reason.

## E. State and data effects

Ticket issuance stores print intent atomically with the ticket. A worker dispatches
requested jobs off the main thread with a single writer per job. Persist a dispatch-start
marker before any bytes or device command. `queued` can become
`sent` after transport submission; `confirmed` requires an actual supported physical
output acknowledgement, not a successful byte write. Timeout after partial/unknown
delivery becomes `unknown`, never automatic retry. A crash or reboot with an in-flight
marker and no conclusive adapter no-output evidence recovers as `unknown`, never automatic
replay. A proven no-output pre-send failure may use
the same job for manual retry. A subsequent output attempt after unknown or confirmed
is a new audited COPY job tied to the original serial/document snapshot; it posts no
ticket, revenue, capacity or payment change. An explicit transport error after possible
output is uncertain, not a safe retry. Cancellation applies only to an unsent
queued job and records an event, never deletes history. Dispatch and cancel race under
one transaction/state guard: exactly one wins. Profile removal cannot erase jobs or
their historical device identity. Reboot restores the durable state and does not infer
physical success or safe replay from an interrupted send. Unsupported capability stays unavailable.

## F. Action applicability

Search/filter/sort/reset affect only the local authorized list. View ticket and
printer setup navigate to their canonical screens. Cancel, safe retry and COPY each
have distinct preconditions. Edit/delete/clear history, issue ticket, refund, reverse
payment, bulk retry and force-confirm are unavailable here. Export/share works only
through a real saved-document implementation. A generic retry button must not appear
for unknown delivery.

## G. Feedback and motion

Status updates use persistent text and an accessible live announcement once. A short
nonblocking progress indicator may show active dispatch, but leaving the screen does
not cancel the durable job. No animation represents paper output or success before
acknowledgement. Reduced motion removes transitions. Error sheets preserve the job
serial and a safe next action: open the saved ticket, share an available PDF or configure
a profile. The queue never offers another sale as print recovery. Permission denial
leaves the saved ticket and queue history accessible.

## H. Planned acceptance scripts (not run)

| ID | Setup / action | Expected result |
|---|---|---|
| PQ-01 | Queue offline; kill process/reboot before dispatch | Same persisted job and serial reappear; no second sale. |
| PQ-02 | Cancel queued while dispatcher starts | Exactly one state transition wins; no cancelled job bytes sent. |
| PQ-03 | Fail before first byte; manually retry | Same job is retried once with recorded attempt; sale unchanged. |
| PQ-04 | Timeout after possible send | State unknown; no auto retry or confirmed badge; COPY requires explicit audited reason. |
| PQ-05 | Byte write succeeds without physical acknowledgement | State sent/unknown as adapter warrants, never physically confirmed. |
| PQ-06 | Supported physical output acknowledgement | Confirmed only from that device signal; event retains device/model context. |
| PQ-07 | Paper out, disconnect, denied permission, no profile | Distinct explanation and safe recovery; ticket remains saved. |
| PQ-08 | Reprint confirmed/unknown ticket | COPY with original serial and new print event; no new ticket, income or occupancy. |
| PQ-09 | Other role/deep link/expired session | No out-of-scope job data or action; safe navigation after unlock. |
| PQ-10 | Hindi, 200% text, TalkBack, rotation and split screen | Every row/status/action and error guidance remains reachable and understandable. |
| PQ-11 | Actual selected 58/80mm hardware, Hindi, disconnect and 100 jobs | Record model/firmware, observed output, errors and recovery; pending physical access/Q-06. |
| PQ-12 | Crash before dispatch marker, after marker/before first byte, then after partial output | Only a proven never-started job can dispatch safely; in-flight uncertainty becomes unknown without auto replay or second sale. |
| PQ-13 | Ticket deep link while stored filter excludes its jobs | Temporary scoped jobs remain visible; clearing context restores the previous filter. |

The fake transport can validate state machine behavior, not physical output. No test
above has run; this draft does not close B12 or B01. Route registration and draft
controls do not settle record-scope policy, action correctness, real printer capability,
the remaining semantic trace links or the physical test matrix.
