# B22 — Fuel and odometer (D24)

`S-FLEET-07` fuel.

## Dashboard

Cost and mileage trends, bus filter, recent fills, budget and anomalies. Mileage is computed only from
**full-to-full** intervals and shown with the interval it was derived from; partial fills are stored but
produce no mileage claim. Different fuel units (litre/kg) are kept in separate series — never averaged
together.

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
| Mileage | (odometer_end − odometer_start) ÷ litres, full-to-full only |
| Cost per km | Fuel cost ÷ km covered in the same interval |
| Anomaly | Deviation beyond a configured threshold from the trailing average |

When the data to compute a metric is missing the metric shows `N/A`, with a note why.

## Task IDs

B22-01 dashboard + trends · B22-02 entry form + computed amount · B22-03 odometer validation ·
B22-04 duplicate receipt warning · B22-05 partial vs full handling · B22-06 detail + reverse ·
B22-07 odometer correction with reason · B22-08 fuel-unit separation · B22-09 export.

## Gate

Partial-fill and missing-data formulas ✓ · financial link to expense ✓ · no fabricated mileage ✓.
Runtime **NOT RUN**.
