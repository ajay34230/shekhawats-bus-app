# Implementation gaps and blockers

Status is a tracked continuation list, not a claim that the code-first pass is complete.

| ID | Priority | Gap | Next action |
|---|---|---|---|
| CORE-01 | Blocker | Kotlin/Android source has not compiled in this workspace; Gradle is unavailable in PATH. | Restore an authorized Gradle runner later, compile and fix all errors before release. |
| CORE-02 | High | Current local persistence uses SQLiteOpenHelper as an implementation slice; D02 requires Room, exported/versioned schema and data-preserving migrations, org scoping and sync-ready revision/outbox metadata. | Migrate repository/schema to Room and add DAO/transaction/migration tests. |
| CORE-03 | High | Route archival/addition exist, but immutable route version editing, schedules and trip dependency checks are incomplete. | Implement route versions, edit/reorder/compare and archive guards. |
| CORE-04 | High | Bus records support add/edit/archive, but trip/driver/maintenance assignments and related history are not implemented. | Continue fleet and operations phases after priority pass. |
| CORE-05 | High | Financial reversal exists for full reversal with reason; partial amount correction, payment confirmation/refund workflow and export/reconciliation remain incomplete. | Add auditable adjustment and reconciliation paths with ledger/cashbook integrity tests. |
| CORE-06 | High | Passenger ticket saved/issue paths exist; full register search/filter, correction views, share/print rendering and printer queue are not implemented. | Implement ticket history and printer abstraction after core operations. |
| CORE-07 | Medium | Reminders schedule local alarms and re-register after boot; Android notification permission/Doze/reboot behavior has not been device-tested. | Verify permission denial, reboot and due-notification behavior on supported Android versions. |
| CORE-08 | Medium | Business-day cutoff and financial-year start are configurable but blank; daily totals now honor a configured cutoff, while financial-year report boundaries are not implemented. | Preserve unset state until owner chooses values; apply financial-year setting to reports. |
| CORE-09 | Medium | No authentication/role authorization, backup/restore, or security audit has been completed. | Implement and audit those phases after code-writing pass. |
| CORE-10 | Medium | User-facing search/sort/export and full accessibility/large-text inspection remain pending. | Add after source feature coverage is complete, then audit every screen/action. |

See [TEST_RESULTS.md](TEST_RESULTS.md) for the exact verification limits.
