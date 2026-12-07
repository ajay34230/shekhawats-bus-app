# B01 distinct-screen reconciliation queue

The 53 IDs in `05_SCREEN_CATALOG.csv` are explicit navigation placeholders from B01,
not a complete screen inventory. The old ≈78 figure counted overlapping role entries
and optional modules without deduplication. The candidates below are **not new canonical
routes yet**. For each, write its A–H screen contract, decide whether it can share an
existing ID, then update the navigation, catalog, role/deep-link checks and action/field
registries together. Small choice sheets, filter/sort and confirmation dialogs belong in
their parent screen contract rather than automatically becoming separate screens.

| Phase | Distinct flow to adjudicate | Existing umbrella ID or candidate ID |
|---|---|---|
| B03 | Session lock/login; user and role administration | `S-C-06` conductor unlock; `S-AUTH-01`, `S-USER-01` proposed; `S-ONB-01` already inventoried |
| B08–09 | Schedule editor; trip close/dispatch detail | `S-TRIP-01/02/04`; `S-TRIP-10/11` proposed if separate |
| B11–12 | Digital ticket/QR preview; durable print queue/detail | `S-TRIP-06`, `S-C-05`; `S-TKT-01` proposed; `S-PRINT-01` has A–H draft but route and registries remain proposed |
| B15 | Account list, journal list/detail and draft editor | `S-FIN-01`; `S-FIN-12/13/14` proposed |
| B16–17 | Income and expense form/detail | `S-FIN-02/03`; `S-FIN-15/16` proposed |
| B19–21 | Payment detail; party statement; report detail/chart/table | `S-FIN-08/06/07/11`; `S-FIN-17`, `S-PARTY-01`, `S-REPORT-01` proposed |
| B22–26 | Fuel form, service plan, defect, work order, stock movement, tyre/battery asset detail | `S-FLEET-05…09`; `S-FUEL-01`, `S-SERVICE-01`, `S-ISSUE-01`, `S-WO-01`, `S-STOCK-01`, `S-ASSET-01` proposed |
| B27–29 | Staff/roster, attendance/leave, payroll period, document renewal, loan schedule | `S-STAFF-01`, `S-FIN-10`, `S-FLEET-04`, `S-FIN-09`; `S-STAFF-02/03`, `S-PAY-01`, `S-DOC-01`, `S-LOAN-01` proposed |
| B34–39 | Inspection checklist, incident form, reminder management, complex settings, restore wizard, CSV preview, export center, audit detail, help detail | `S-SAFETY-01/02`, `S-ALERTS-01`, `S-SET-01`, `S-BACKUP-01`, `S-AUDIT-01`, `S-SUPPORT-01`; further IDs only after contract review |

Feature-flagged B30–33 seating/booking, passes, parcels/charters and agents/depots need
blueprint IDs and contracts before activation. Future B40 cloud screens are separately
gated and not counted as current live offline routes. The current canonical count stays
53; this queue does not assign a revised count or pass the B01 gate.
