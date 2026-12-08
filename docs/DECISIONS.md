# Decisions and unresolved policy

- Target: native Android Kotlin/Jetpack Compose, offline core operation. `AGENTS.md` and the indexed master take precedence over older phase kickoff wording.
- One authoritative writer per trip until explicit device allocation or validated synchronization exists. Separate offline devices do not imply shared live data.
- Use a single canonical ledger, integer paise, idempotent sale/post operations, archived masters and linked corrections. A reprint must never become a new sale.
- Owner bottom navigation uses Home, Fleet, Trips, Finance, More; role-specific navigation follows the controller. Inspector is read-only and record-scoped.
- A successful build of the temporary probe is not application acceptance. Final release requires all mandatory gates and actual hardware checks.
- Business policies Q-01–Q-14 are unknown and remain in `../requirements/OPEN_QUESTIONS.md`; no rate, tax, printer model or statutory deduction may be guessed.
- Future cloud deployment phases D49–D52 remain locked.
- Provisional B02 theme tokens follow the original navy/teal visual rule. The earlier blue B02 example is a design discrepancy, not a verified Compose token or an approved final theme.
- Provisional POS interpretation: ticket issue atomically records a print intent for every sale. Issue only uses `NOT_REQUESTED` with no printer dispatch; Issue & print queues a real job. This reconciles D11's save-without-printing option with D12's atomic print-job/source link and still requires implementation tests.
- Provisional daily POS count: distinct posted issued ticket IDs for the current trip's assigned conductor on the persisted business date; a later refund/cancellation does not erase the original issue, and replay/drafts do not count. The header labels scope/date and shows N/A on query failure. This interpretation of D11's “daily count” needs owner review before production.

The above are existing master decisions and open questions, not claims of working application behavior.
