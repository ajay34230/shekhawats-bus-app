# B01 distinct-screen reconciliation queue

The 66 IDs in `05_SCREEN_CATALOG.csv` include explicit B01 navigation placeholders and the 12 setup/login screens named in B03,
not a complete screen inventory. The old ≈78 figure counted overlapping role entries
and optional modules without deduplication. The candidates below are **not yet fully adjudicated or contracted**. IDs already named in B03 have been added as canonical inventory entries; remaining flows still need A–H contracts, deduplication, and synchronized navigation, role/deep-link, action and field registry updates. Small choice sheets, filter/sort and confirmation dialogs belong in
their parent screen contract rather than automatically becoming separate screens.

| Phase | Distinct flow to adjudicate | Existing umbrella ID or candidate ID |
|---|---|---|
| B03 | Session lock/login; user and role administration | `S-LOCK-01` general session unlock; `S-ONB-11` recovery; `S-STAFF-02` user management; `S-ONB-01…10` setup sequence. B01 labels `S-C-06` conductor shift unlock; credential reuse and transition details remain open. |
| B08–09 | Schedule editor; trip close/dispatch detail | `S-TRIP-01/02/04`; `S-TRIP-10/11` proposed if separate. B01 skips `S-C-03` while defining `S-C-01/02/04/05/06/07`; no source defines `S-C-03`, so do not infer a screen from the numbering. `S-C-06` is conductor shift unlock; B03 `S-LOCK-01` is general session unlock. Their separate intents are documented; credential reuse and transition contracts remain open. |
| B11–12 | Digital ticket/QR preview; durable print queue/detail | `S-TRIP-06`, `S-C-05`; `S-TKT-01` proposed; `S-PRINT-01` has A–H draft but route and registries remain proposed |
| B15 | Account list, journal list/detail and draft editor | `S-FIN-01`; `S-FIN-12/13/14` proposed |
| B16–17 | Income and expense form/detail | `S-FIN-02/03`; `S-FIN-15/16` proposed |
| B19–21 | Payment detail; party statement; report detail/chart/table | `S-FIN-08/06/07/11`; `S-FIN-17`, `S-PARTY-01`, `S-REPORT-01` proposed |
| B22–26 | Fuel form, service plan, defect, work order, stock movement, tyre/battery asset detail | `S-FLEET-05…09`; `S-FUEL-01`, `S-SERVICE-01`, `S-ISSUE-01`, `S-WO-01`, `S-STOCK-01`, `S-ASSET-01` proposed |
| B27–29 | Staff/roster, attendance/leave, payroll period, document renewal, loan schedule | `S-STAFF-01`, `S-FIN-10`, `S-FLEET-04`, `S-FIN-09`; `S-STAFF-02/03`, `S-PAY-01`, `S-DOC-01`, `S-LOAN-01` proposed |
| B34–39 | Inspection checklist, incident form, reminder management, complex settings, restore wizard, CSV preview, export center, audit detail, help detail | `S-SAFETY-01/02`, `S-ALERTS-01`, `S-SET-01`, `S-BACKUP-01`, `S-AUDIT-01`, `S-SUPPORT-01`; further IDs only after contract review |

B01 route reconciliation now reuses `S-FLEET-01` as the assigned-bus Mechanic root, `S-TRIP-03` as the scope-filtered Inspector root, and `S-FLEET-07`/`S-FIN-03` for Driver own-trip fuel/expense entry. These are draft routes; filters, typed arguments and action contracts remain open. Feature-flagged B30–33 seating/booking, passes, parcels/charters and agents/depots need
blueprint IDs and contracts before activation. Future B40 cloud screens are separately
gated and not counted as current live offline routes. The catalog now contains 66 IDs, including the 12 B03 setup/login destinations. Inventory reconciliation is still incomplete; this count does not pass the B01 gate.
