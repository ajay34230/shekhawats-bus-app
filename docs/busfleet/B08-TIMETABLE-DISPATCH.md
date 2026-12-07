# B08 — Timetable and dispatch (D09)

`S-TRIP-01` schedule calendar · `S-TRIP-02` dispatch detail · `S-TRIP-03` trip list.

## Calendar and list

Date strip plus list toggle. Trip card: route, scheduled time, bus, driver/conductor, state
(scheduled / dispatched / active / completed / cancelled / delayed). Filters: date, route, bus, depot,
status. Search by trip code.

## New schedule wizard

Service days (weekday selection), direction, stop times (or offset from departure), frequency,
exception dates, preview of generated trips before saving. Saving generates trip instances that can be
edited individually or by scope.

## Dispatch detail

Assignment of bus + driver + conductor, planned time and km, waybill reference, pre-trip status
(checklist from `S-SAFETY-01`). Actions: assign/reassign, substitute vehicle, mark delay, cancel,
duplicate schedule, edit future recurrence.

Recurrence edit scope is explicit: **this trip only / this and future / all** — where allowed. The
dialog states what will change and how many trips are affected.

## Conflicts

Assigning a bus or crew member already committed returns a conflict dialog naming the overlapping
trip, time range and eligible alternatives. Overrides are possible only for roles with that
permission, with a reason and an audit entry.

## Business date

Overnight services are shown against the business date, not the wall-clock date, and the business date
is visible on the calendar header (depends on Q-07 cutoff).

## Task IDs

B08-01 calendar/date strip + list toggle · B08-02 trip card + filters · B08-03 schedule wizard +
preview · B08-04 dispatch assignment · B08-05 substitute/delay/cancel · B08-06 recurrence edit with
scope · B08-07 conflict dialog + eligible alternatives · B08-08 overnight business date display.

## Gate

Calendar navigation and conflict/cancellation consequences mapped ✓ (cancelled trips release crew and
bus for reassignment; a cancelled trip with a closed shift is refused). Runtime verification **NOT RUN**.
