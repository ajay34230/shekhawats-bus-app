# BusFleet Pro — Role Matrix (B00-03)

Enforcement is in the domain/use-case layer, not only UI visibility (D_RULES_A 09). One row per role;
"scoped" means the role sees only the destinations listed plus read-only records tied to them.

| Capability | Owner | Manager | Conductor | Driver | Accountant | Mechanic |
|---|---|---|---|---|---|---|
| Onboarding / business setup | full | no | no | no | no | no |
| User management, roles, credentials | full | add/edit non-owner | no | no | no | no |
| Unlock / biometric opt-in | full | own | own | own | own | own |
| Dashboard, analytics, drill-down | full | scoped (no payroll/loans) | no | no | full finance view | no |
| Fleet registry, status, documents | full | full | read | read assigned | read | read assigned |
| Stops / routes / fare versions | full | edit, publish needs owner | read effective fare | no | read | no |
| Timetable, dispatch, crew roster | full | full | read own trips | read own trips | no | no |
| Start / close shift, trip lifecycle | full | full | own shift | no | no | no |
| Issue tickets, stage change | full | full | own trip only | no | no | no |
| Reprint / copy marking | full | full | own trip | no | no | no |
| Cancel / refund a posted ticket | full | request + approve | request only | no | approve if policy | no |
| Ledger corrections / reversals | full | no | no | no | full with audit | no |
| Income / expense entry | full | full | permitted trip expenses only | fuel/expense own trip | full | parts/labour |
| Cashbook, settlement, variance | full | full | own shift count | no | full | no |
| Receivables / payables / payments | full | scoped | no | no | full | no |
| Payroll, loans, EMI | full | no | no | no | full if granted | no |
| Fuel logs, efficiency | full | full | no | own trip entry | read | no |
| Maintenance, work orders, inventory | full | full | report issue | report issue | read cost | full |
| Tyres / batteries / vendors | full | full | no | no | read | full |
| Safety inspections / incidents | full | full | report | report | no | full |
| Reports / export | full | scoped | own trip report | no | full | no |
| Backup / restore | full | no | no | no | no | no |
| Printer profiles / diagnostics | full | full | own device | no | no | no |
| Audit log | full | read | no | no | read | no |
| Settings, branding, language, taxes | full | theme/language only | own preferences | own | tax policies | no |

## Hard constraints on the matrix

1. The last active owner cannot be removed, demoted or disabled without a named replacement owner.
2. No role can escalate its own permissions; owner-only capabilities are re-checked in use cases.
3. Conductor actions are additionally scoped to the shift/trip that is active on this device.
4. Money-touching corrections always write an audit record with actor, reason and timestamp.
5. Mechanic, driver and accountant navigation is scoped; unimplemented destinations are not exposed.

## Blueprint destinations

Role matrix is consumed by B01 (navigation trees), B03 (users/login), B41 (permissions) and
D42–D45 (authorization tests). Deviations require an owner-approved decision recorded in
`docs/busfleet/DECISIONS.md`.
