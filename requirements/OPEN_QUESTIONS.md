# BusFleet Pro — Unknown / owner-decision business rules (flagged, NOT assumed)

The table records unresolved or partly answered owner policies. Per CONTROLLER precedence
and D_RULES_A 01–14, the app must not encode an assumed amount or legal rule. Each
needs a configurable unconfigured state until its remaining values are supplied.

| ID | Unknown rule | Why it cannot be assumed | App behaviour until answered |
|---|---|---|---|
| Q-01 | GST / tax rate and applicability to passenger fares | Legal/tax status varies by operator, vehicle and state | Tax section shows "Not configured"; no tax line on receipts |
| Q-02 | Partly answered 2026-12-08: station-to-station fares differ for origin and destination, including small stops between two main stations | Actual route/stops, direction-specific amounts, categories and effective dates not supplied | Use a route/direction/versioned origin–destination fare matrix; leave every price unconfigured until entered and published; other policies remain optional rather than assumed |
| Q-03 | Child fare rule (age vs height vs free) | No default is legally safe | Category exists, requires owner rate |
| Q-04 | Luggage / parcel charges | Route and operator specific | Feature-flagged off |
| Q-05 | Refund and cancellation policy | Cash-handling policy is owner's decision | Refund requires explicit permission + reason; policy text configurable |
| Q-06 | Partly answered 2026-12-08: owner intends small ticket printers; exact model, width and connection remain unknown | Protocol and physical-output acknowledgement cannot be assumed | Keep adapter/profile framework; no model-specific or paper-output claim until device identified and tested |
| Q-07 | Owner undecided as of 2026-12-08: financial-year start and business-day cutoff | Affects every report boundary | Settings remain configurable but unset; require explicit configuration before dependent reports/period close, with Asia/Kolkata as time zone only |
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
