# B27 — Staff and duty (D29)

Staff are people with a role, a depot and a wage basis — never a raw user account and never a
biometric profile. Every sensitive action is authorized by role, and every change to a duty
record is reversible with a reason. Source: the `phases/B/B27.txt` card, read in full this
session.

## Staff list

The staff list is filterable by role, depot and status and is searchable by name, phone and
employee code. Each row shows role, depot, status and the next expiry that matters (license or
document). Archive hides a person from pickers while their history, attendance and payroll
links stay intact; restore brings them back. Archive is blocked while the person is on an open
shift or has an unposted payroll draft.

## Add and edit staff

Adding a staff member captures contact details, license number and expiry, wage basis (salary,
per-shift, per-trip or hourly), depot, role and an optional photo. Editing is authorized by
role: a depot manager may edit their own depot's staff, while payroll fields are restricted to
finance/admin. License expiry is a first-class field, not a free-text note, so reminders can
key off it. A photo is optional and may be removed without affecting the record.

## Staff detail

Detail is split into five tabs, each gated by role:

- **Overview** — identity, contact, role, depot, status, wage basis, photo.
- **Duty** — current and upcoming shifts, swap history, leave balance.
- **Attendance** — check-in/out history with corrections and overtime notes.
- **Documents** — license and other documents with expiry and versions.
- **Payroll** — restricted: visible only to roles that may view pay; shows a summary link to
  B28, never the full payslip ledger here.

No tab leaks data the viewer is not authorized to see; the tab is hidden, not merely disabled.

## Roster and shifts

Shifts are shown on a calendar by depot and role. Assigning a shift captures staff, bus or
route, start and end time, and a reason for any manual change. Swapping two staff members
records both sides and the approver. Conflicts are detected before commit: overlapping shifts
for the same person, a person assigned to two buses at once, and a shift that violates the
minimum rest gap. A conflict is reported with the clashing shift, not a generic error.

## Leave

Leave is requested by staff or on their behalf, with type, dates and reason. Approval and
rejection both require a reason and record who decided. Approved leave blocks new shift
assignment for those dates and surfaces in the roster. Rejection does not delete the request;
it stays as a record with the decision.

## Attendance

Check-in and check-out are recorded with time, location and the device or method used. A manual
correction is always possible but requires a reason and records the original value, the
corrected value, the corrector and the time of correction. Overtime is recorded as a note
against the shift with hours and reason, and feeds B28 without being auto-posted as pay.
Reminders fire for missed check-in, missed check-out and overdue corrections.

## Privacy and tracking limits

No forced biometrics, no continuous location tracking and no silent background collection.
Attendance may use a single check-in event captured at the moment of action; anything more
requires explicit consent and a visible indicator. Staff may see their own attendance and
leave history. Biometric or device data, if ever used, is stored locally and never exported
by default.

## Rules

| Condition | Behaviour |
|---|---|
| Staff archived while on an open shift or with an unposted payroll draft | Blocked until the shift closes or the draft is posted |
| Shift assignment that overlaps an existing shift for the same person | Blocked with the clashing shift identified |
| Shift assignment that violates the minimum rest gap | Blocked unless an authorized override records a reason |
| Leave approved for dates that already have an assigned shift | Shift must be reassigned or cancelled before approval commits |
| Manual attendance correction without a reason | Blocked |
| Manual correction that changes a posted payroll input | Blocked — B28 must reverse and re-post |
| Payroll tab viewed by a role without pay permission | Tab hidden; no data leaked |
| Biometric or continuous tracking enabled without explicit consent | Blocked |
| Photo removed | Record and history unaffected |
| Staff reassigned to a new depot | Historical crew links to old trips and buses retained |

## States

- Staff: `ACTIVE → ARCHIVED → RESTORED`; archived staff keep history, attendance and payroll links.
- Shift: `DRAFT → ASSIGNED → SWAPPED | CANCELLED`; only `ASSIGNED` counts for duty.
- Leave: `REQUESTED → APPROVED | REJECTED`; approved leave blocks assignment.
- Attendance: `CHECKED_IN → CHECKED_OUT`; a correction creates a `CORRECTED` entry, never an edit.
- Overtime: `NOTED → POSTED` (posting happens in B28).

## Task IDs

B27-01 staff list filters by role, depot and status with search · B27-02 add/edit staff:
contact, license, expiry, wage basis, optional photo · B27-03 archive/restore with dependency
checks · B27-04 detail tabs Overview/Duty/Attendance/Documents/Payroll (restricted) ·
B27-05 roster calendar shift view · B27-06 assign and swap shifts with conflict detection ·
B27-07 leave request, approve and reject · B27-08 attendance check-in and check-out ·
B27-09 manual attendance correction with reason · B27-10 overtime notes · B27-11 reminders for
license expiry, leave and shifts · B27-12 privacy limits: no intrusive tracking, no forced
biometrics · B27-13 scope and overlap rules for roster · B27-14 historical crew links to trips
and buses · B27-15 restricted Payroll tab by role · B27-16 scope, overlap, privacy and
historical-crew reconciliation.

## Gate

Scope and overlap enforced ✗ (documented only) · privacy limits recorded ✗ · historical crew
links retained ✗ · restricted Payroll tab ✗ · runtime **NOT RUN** — no emulator or device
(E-009).
