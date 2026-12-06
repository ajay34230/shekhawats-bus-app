# BusFleet Pro — Unknown / owner-decision business rules (flagged, NOT assumed)

Every item below is explicitly UNKNOWN. Per CONTROLLER precedence and D_RULES_A 01–14, the app must
not encode an assumed answer. Each becomes a configurable policy with an "unconfigured" state, and the
owner (with an accountant/adviser where legal) supplies the value before it is used in any calculation.

| ID | Unknown rule | Why it cannot be assumed | App behaviour until answered |
|---|---|---|---|
| Q-01 | GST / tax rate and applicability to passenger fares | Legal/tax status varies by operator, vehicle and state | Tax section shows "Not configured"; no tax line on receipts |
| Q-02 | Fare structure: flat stage fare vs distance-based vs slabs | Operator-specific tariff | Fare editor supports all three; none pre-filled |
| Q-03 | Child fare rule (age vs height vs free) | No default is legally safe | Category exists, requires owner rate |
| Q-04 | Luggage / parcel charges | Route and operator specific | Feature-flagged off |
| Q-05 | Refund and cancellation policy | Cash-handling policy is owner's decision | Refund requires explicit permission + reason; policy text configurable |
| Q-06 | Printer models actually owned (58/80 mm, BT classic vs BLE, USB, Wi-Fi) | Protocol compatibility cannot be assumed | Adapter/profile framework; no model claims until tested on real hardware |
| Q-07 | Financial year start and business-day cutoff time | Affects every report boundary | Settings, default Asia/Kolkata but unconfirmed |
| Q-08 | Depreciation method for vehicles | Accounting policy | Field exists; no auto calculation until chosen |
| Q-09 | Loan interest method (flat vs reducing) and EMI rounding | Changes ledgers | Entered schedule stored verbatim; no invention |
| Q-10 | Payroll: attendance basis, overtime, advances | Labour policy | Payroll feature-flagged off |
| Q-11 | Depot/agent commission and settlement cadence | Contractual | Configurable %, off by default |
| Q-12 | Permit, insurance, fitness, PUC document requirements and expiry rules | Statutory per state | Document types configurable; reminders use owner-set dates |
| Q-13 | Reserved-seat pricing and seat layout per bus type | Vehicle specific | Optional module, locked off |
| Q-14 | Multi-tenant (multiple companies on one device) need and org scoping | Future scope D49–D52 | Schema carries org id; single company in UI |

## Cross-cutting unknowns already resolved by the spec (not open)

- Offline-first, no mandatory server, no LLM, no paid API: binding.
- Money as integer paise; no float: binding.
- Reprint ≠ sale; QR ≠ confirmed payment; loan/transfer principal ≠ income: binding.
- Native Android Kotlin/Compose is the target platform: binding (see B00-AUDIT.md platform decision).
