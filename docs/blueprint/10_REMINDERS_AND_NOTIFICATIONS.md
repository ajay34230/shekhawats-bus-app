# B23/B35 reminders and inbox — blueprint draft

Sources: original development prompt line 113, UI/UX prompt lines 134 and 158, B23/B35
cards and the global action policy. This is a design contract, not a scheduled Android
notification or exact-alarm guarantee. The inbox is local and works offline even when
Android notification permission is denied.

## Source and lifecycle

Each reminder has a stable ID, source record ID and version, trigger type (date/time,
odometer or both), lead times, recurrence policy, recipient scope, priority, enabled
state, and channel choice. A generated alert also records source occurrence/due key,
business date/timezone and last transition. A uniqueness key for source + trigger +
occurrence prevents duplicates across app reopen, reboot and worker retry. A revised
source date or odometer threshold recomputes due events; it does not silently mark an
old alert complete. A completed service task may advance its own next due; snoozing,
reading or dismissing a notification does not complete service, pay a loan, verify a
payment or cure an expired document.

For a service plan with both time and km intervals, the earliest reached condition
determines due/overdue state. Lead thresholds are owner-configurable; 30/7/1 days or
kilometers are examples, not fixed policy. Missing odometer data displays date-only
status and a missing-data explanation; it must not invent mileage. Repairs and safety
blocks remain visible in their source records regardless of inbox preferences.

## Inbox arrangement and actions

`S-ALERTS-01` is the canonical notification center. A top bar has title and separate
unread/critical counts; tabs All, Unread, Critical, Upcoming. Below them are type,
bus and date filters with applied chips and Reset. Each row shows an icon plus text
priority, title, due information, source and local timestamp. Tapping a row navigates
to its exact authorized source record and returns to the same filter/scroll position.
An invalid, removed or out-of-scope source yields an accessible explanation without
revealing private data. Compact width uses one list; expanded width may show a detail
pane without duplicating global navigation. Long Hindi labels wrap at 200% text.

| Action | Source effect and permission | Failure/recovery |
|---|---|---|
| Mark read/unread | Only inbox read state changes for a scoped recipient. | Retry local update; source task remains due. |
| Snooze | Authorized recipient chooses time/date within source policy; append snooze event, leave source due/compliance state intact. | Invalid/overdue or unsafe snooze blocked with reason; critical safety cannot be hidden. |
| Dismiss | Noncritical notification only, with preference history and restore. | Critical safety or statutory block remains visible; no silent disappearance. |
| Complete | Navigate to source's authorized completion use case and evidence fields; completion recalculates due once. | Failed source transaction leaves alert active. |
| Clear read | Show count and confirmation; clear inbox presentation only, never source record/audit. | Partial failure shows per-record result; critical visibility retained. |
| Add/edit/delete own reminder | `S-REM-01` proposed management destination, pending B01 adjudication; scope, date/km, recurrence, lead, priority and channel validated. | Linked system/safety reminders cannot be deleted through a personal reminder action. |
| Restore hidden preferences | Explicit Manage hidden items and reset; does not override safety locks. | Revalidate source role and policy before resurfacing. |

Short snooze choice is a sheet; a complex reminder form is a full-screen destination if
its A–H contract warrants one. Search/filter/sort are local and stable. Unread and
critical badge counts derive from persisted scoped alerts, never a remote push count.

## Triggers, channels and privacy

Predefined sources include service, vehicle documents, loans, dues, settlements,
low stock, unverified payments, schedule, backup and printer jobs. Each source owner
specifies what constitutes due and complete; a printer failure alert never changes
ticket revenue. OS notifications are optional, permission-gated and best effort under
Doze, reboot and force-stop behavior. The app may reschedule eligible work after
reboot/open but never promise an exact delivery time while powered off. Denial of OS
permission leaves the in-app inbox and source workflows functioning. Lock-screen text
defaults to generic and excludes passenger, payroll, payment reference and financial
amount details; a tap unlocks and rechecks record scope before showing them.

## Planned acceptance, not run

| ID | Input/action | Expected |
|---|---|---|
| REM-01 | Service due in time earlier than km | Due state at earliest condition; lead threshold only as configured. |
| REM-02 | Km crosses threshold earlier than time; meter missing/reset | Correct km due when valid; missing/reset data shows N/A and audit, no invented distance. |
| REM-03 | Reboot, reopen and retry worker on same due occurrence | One persisted alert by source/trigger/occurrence key; no duplicate badge. |
| REM-04 | Snooze or dismiss service alert | Service remains due; snooze history persists; critical safety notice cannot be permanently hidden. |
| REM-05 | Deny Android notification permission | In-app inbox remains usable offline; no claim of OS delivery. |
| REM-06 | Tap alert after role loss or source archival | Use-case denies or shows unavailable state; no sensitive record leak; return path preserved. |
| REM-07 | Change source due date, complete actual service, then reopen | Due recalculates once; old alert history remains; completion requires evidence. |
| REM-08 | Hindi, 200% text, TalkBack, dark mode, lock screen | Actions/priority readable; private details hidden on lock screen; focus and target sizes valid. |

Every specific reminder source still needs an A–H screen contract, field/action registry
rows and a scheduler test on emulator/device. No OS timing or real notification test has
been performed; B23/B35 gates are open.
