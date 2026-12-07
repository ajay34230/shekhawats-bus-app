# B22 — Fuel and odometer (D24)

`S-FLEET-07` fuel.

## Dashboard

Cost and mileage trends, bus filter, recent fills, budget and anomalies. Mileage is computed only from
**full-to-full** intervals and shown with the interval it was derived from. Partial fills
inside an interval contribute their quantity to the next full-fill calculation but do
not produce a standalone mileage claim. Litres, kg and kWh have separate series and
unit labels; never aggregate or average unlike units.

## Entry

Bus, fuel type, station, time, odometer, quantity, unit price, total (computed, editable only with
reason), full/partial flag, payment method, receipt attachment.

Warnings before save: odometer lower than the bus's last reading, duplicate receipt number, implausible
quantity or price, fuel type mismatch with the bus.

## Detail and corrections

Edit draft; reverse a posted fuel expense (never edit it); attach receipt; mark full fill only through an
authorized correction that keeps the original; odometer correction or reset with reason; reminders;
export. A fuel entry posts its expense to the ledger once and links to it (B17 guard).

## Formulas

| Metric | Rule |
|---|---|
| Full-to-full efficiency | (ending full odometer − previous full odometer) ÷ sum of all same-unit partial fills plus the ending full quantity; display km/L, km/kg or km/kWh explicitly |
| Cost per km | Fuel cost ÷ km covered in the same interval |
| Anomaly | Deviation beyond a configured threshold from the trailing average |

Example: full at 10,000 km, partial 20 L at 10,100 km, full 30 L at 10,200 km
gives 200 ÷ (20 + 30) = 4 km/L. A zero/negative distance, missing fill quantity,
missing full endpoint, unlike unit, odometer replacement/reset or invalid gap shows
`N/A` with the reason, unless a reviewed correction establishes a valid new interval.

## Task IDs

B22-01 dashboard + trends · B22-02 entry form + computed amount · B22-03 odometer validation ·
B22-04 duplicate receipt warning · B22-05 partial vs full handling · B22-06 detail + reverse ·
B22-07 odometer correction with reason · B22-08 fuel-unit separation · B22-09 export.

## Gate

The full-to-full and missing-data rules are design drafts. Fuel expense/journal links,
unit-specific calculations and anomaly alerts require implementation tests. B22 gate
is **NOT VERIFIED**; runtime **NOT RUN**.
