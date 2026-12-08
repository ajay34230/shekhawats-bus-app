# BusFleet Pro — Role Matrix (B00-03)

The domain/use-case layer enforces each capability and its record scope (D_RULES_A 09).

| Capability | Owner | Manager | Conductor | Driver | Accountant | Mechanic | Inspector (read-only) |
|---|---|---|---|---|---|---| --- |
| Onboarding / business setup | full | no | no | no | no | no | no |
| User management, roles, credentials | full | add/edit non-owner | no | no | no | no | no |
| Unlock / biometric opt-in | full | own | own | own | own | own | unlock own session |
| Dashboard, analytics, drill-down | full | scoped (no payroll/loans) | no | no | full finance view | no | no |
| Fleet registry, status, documents | full | full | read | read assigned | read | read assigned | no |
| Stops / routes / fare versions | full | edit, publish needs owner | read effective fare | no | read | no | no |
| Timetable, dispatch, crew roster | full | full | read own trips | read own trips | no | no | no |
| Trip record lookup | full | scoped | own trips | assigned trips | read | no | read authorized trip records |
| Start / close shift, trip lifecycle | full | full | own shift | no | no | no | no |
| Ticket lookup | full | scoped | own trips | no | read | no | read authorized tickets |
| Issue tickets, stage change | full | full | own trip only | no | no | no | no |
| Reprint / copy marking | full | full | own trip | no | no | no | no |
| Print queue job lookup / cancel unsent / safe retry | full | scoped | own trip | no | no | no | no |
| Cancel / refund a posted ticket | full | request + approve | request only | no | approve if policy | no | no |
| Ledger corrections / reversals | full | no | no | no | full with audit | no | no |
| Income / expense entry | full | full | permitted trip expenses only | fuel/expense own trip | full | parts/labour | no |
| Cashbook, settlement, variance | full | full | own shift count | no | full | no | no |
| Receivables / payables / payments | full | scoped | no | no | full | no | no |
| Payroll, loans, EMI | full | no | no | no | full if granted | no | no |
| Fuel logs, efficiency | full | full | no | own trip entry | read | no | no |
| Maintenance, work orders, inventory | full | full | report issue | report issue | read cost | full | no |
| Tyres / batteries / vendors | full | full | no | no | read | full | no |
| Safety inspections / incidents | full | full | report | report | no | full | read authorized inspections only |
| Reports / export | full | scoped | own trip report | no | full | no | no |
| Backup / restore | full | no | no | no | no | no | no |
| Printer profiles / diagnostics | full | full | own device | no | no | no | no |
| Audit log | full | read | no | no | read | no | no |
| Settings, branding, language, taxes | full | theme/language only | own preferences | own | tax policies | no | no |

## Hard constraints on the matrix

1. The last active owner cannot be removed, demoted or disabled without a named replacement owner.
2. No role can escalate its own permissions; owner-only capabilities are re-checked in use cases.
3. Conductor actions are additionally scoped to the shift/trip that is active on this device.
4. Money-touching corrections always write an audit record with actor, reason and timestamp.
5. Mechanic, driver and accountant navigation is scoped; unimplemented destinations are not exposed.
6. The Inspector may look up authorized tickets, view inspections and read relevant trip records. Every lookup, including a deep link, rechecks the session and record scope. Deny out-of-scope reads and all business-record mutations (B_NAVIGATION, line 3).

## Blueprint destinations

Role matrix is consumed by B01 (navigation trees), B03 (users/login), B38 (security and audit) and
D42–D45 (authorization tests). Deviations require an owner-approved decision recorded in
`docs/busfleet/DECISIONS.md`.
