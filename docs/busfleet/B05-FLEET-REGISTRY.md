# B05 — Fleet registry (D06)

`S-FLEET-01` list · `S-FLEET-02` detail · `S-FLEET-03` form.

## List

Status chips: All / Active / Available / On trip / Maintenance / Retired. Search on registration or
internal code. Sort by name, registration, status, next service. Bus card shows name, seat capacity,
status pill, today's revenue (only if the role may see money), next service due.

## Detail

Header: registration, status, photo (optional). Tabs: **Overview** (capacity, type, fuel, depot,
odometer, acquisition), **Trips** (`S-TRIP-03` filtered), **Costs** (fuel, maintenance, tyres by bus),
**Maintenance** (`S-FLEET-05` filtered), **Documents** (`S-FLEET-04`). Assigned crew shown with
links. Odometer history is append-only with source (shift close, fuel entry, manual + reason).

## Form fields

Registration (unique, immutable after save), internal code, model, type (seater/sleeper/AC), seat
capacity, fuel kind, depot, current odometer, acquisition date and cost (optional), notes, image.

## Actions and state rules

| Action | Rule |
|---|---|
| Edit | Registration change forbidden; history preserved |
| Duplicate configuration | Copies non-identity fields only — never registration, trips, costs, odometer history |
| Archive / restore | Allowed only when not on an active trip; restores to prior status |
| Status change | Active → Maintenance/Retired needs a safe transition (no open trip, no open work order) |
| Share details | Text/PDF summary; never includes financial data |
| Delete | Not offered. Nothing hard-deletes a bus that has history |

Retiring a bus with an open trip or open work order is refused with the blocking record named.

## Task IDs

B05-01 list + chips + search/sort · B05-02 bus card · B05-03 detail header + tabs · B05-04 form +
validation · B05-05 duplicate configuration · B05-06 archive/restore + status transitions ·
B05-07 odometer history · B05-08 share/reminder.

## Gate

Bus detail links all related records ✓ · history preserved on every action ✓ ·
no hard delete ✓. Runtime verification **NOT RUN**.
