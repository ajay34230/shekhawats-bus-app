# B28 — Payroll (D30)

Source: `phases/B/B28.txt` and `phases/D/D30.txt` in the master specification, together with the financial and authorization rules. This is a blueprint, not a working payroll system. Payroll remains disabled until its policies are configured and the feature is implemented and verified.

## Periods and calculation

An authorized user sees pay periods, their status, staff rows and total, paid and due amounts. Search and filters are restricted to the user's scope. A draft run has a period, eligible staff and an itemized preview. Each employee's calculation shows the wage basis (salary, shift or trip), source attendance or trips, allowances, overtime, deductions, advance recoveries and reimbursements. Manual amounts and configurable rules show their source and version. Unknown attendance, overtime and advance rules stay unconfigured; no statutory deduction or tax rate is hardcoded. An owner or accountant reviews the policy before use.

Money is stored in integer paise. Gross pay, each deduction, reimbursement, net amount, paid amount and outstanding balance are separately visible. The preview explains the arithmetic and any missing inputs; unconfigured required rules block approval rather than silently estimating. Drafts may be changed or deleted with confirmation. Historical policy versions and source inputs are snapshotted when posting.

## Approval, payment and advances

Authorized approval and posting record the approver, time and links to the original run and accounting entries. Posting is atomic and idempotent: an existing posted run for the same employee and period cannot be posted again unless it is first corrected through the authorized reversal workflow. A retry or double tap must not create another payroll obligation. A new draft revision after reversal retains the link to its predecessor.

Record a partial or full payment against a posted obligation, with amount, method, date, unique operation ID and authorized actor. Validate a positive amount no greater than the current unpaid balance. Each payment updates due and paid totals atomically with its linked cash or bank transaction. Payment retries use the same operation ID; reprinting a payslip creates no payment. Present failed, pending or uncertain payment states honestly; never claim success without a committed record. Due reminders are based on the remaining balance and stop or update when it changes.

An advance is a distinct staff receivable and an actual cash outflow, not wages paid twice. The advance record includes staff, date, amount, outstanding balance and audit history. An authorized recovery in a payroll draft links to that advance and cannot exceed the available outstanding balance. On posting, apply each recovery exactly once, reduce that advance balance atomically, and link the recovery to the payroll obligation; do not create another cash outflow for the deduction. Multiple partial recoveries are permitted within the remaining balance. Any accounting treatment must follow the configured chart and accountant-reviewed policy.

## Payslips, privacy and correction

An authorized user can preview, print or generate a PDF payslip showing the itemized pay and payment state. Print status remains unknown unless the printer actually confirms it; a reprint does not post money. Export and share require explicit permissions, scoped selection and an audit event without recording the payslip contents in the audit log. Protect temporary files and share only via a user-selected destination; never expose payroll through an unrestricted path.

Restrict payroll visibility and mutation at navigation, domain and storage access layers. Conductors and other unauthorized roles cannot access another employee's pay or reach it by a direct navigation or data request. Sensitive results, reminders and exports follow the same policy. Never rely on hidden tabs as authorization.

A posted payroll or payment is never silently edited or deleted. An authorized user provides a reason and creates a linked reversal or correction. The operation preserves the original, actor, timestamp and accounting trail, updates obligations and advance balances consistently, and prevents a previously settled amount from being paid again. If a correction involves a payment already made, the operator must explicitly handle any resulting recovery or additional amount under the configured policy; do not invent a refund or erase the payment.

## Lifecycle and acceptance checks

Draft → approved → posted → partially paid / paid; reversal is a linked compensating event. The final state and payment state are separate: reversing a posted run does not pretend an actual payment was undone. State transitions, approval permissions, duplicate period rules and balances require atomic validation.

| ID | Acceptance criterion |
|---|---|
| B28-01 | Period list and scoped staff rows show totals, paid and outstanding. |
| B28-02 | Draft calculation supports configured salary, shift and trip basis with traceable inputs. |
| B28-03 | Itemized allowance, overtime, deduction and reimbursement preview uses integer paise; missing rules block approval. |
| B28-04 | Approval and posting are authorized, auditable, atomic and idempotent. |
| B28-05 | Partial and full payments update linked ledger and due once, reject excess, and support safe retries. |
| B28-06 | Advance creation, balance and recovery are linked; recoveries never count as another cash outflow or exceed balance. |
| B28-07 | Payslip preview, PDF and print show actual status; reprint creates no payment. |
| B28-08 | Posted payroll and payments use authorized linked reversal/correction with reason and retained history. |
| B28-09 | Due reminders reflect outstanding balances and permissions. |
| B28-10 | Payroll access and export are enforced in UI, domain and storage; sensitive exports are audited. |
| B28-11 | No statutory deduction is hardcoded; owner/accountant policy is explicit and versioned. |
| B28-12 | Gate: sample calculation, duplicate post/payment, advance recovery, reversal and confidentiality tests pass. |

## Verification boundary

The phase card and applicable financial/privacy rules were mapped to this document. No implementation, sample payroll calculation, database transaction, PDF, printer, permissions or runtime test has been executed. The functional gate remains open until D30 tests run; `VERIFIED_BLUEPRINT` means document coverage only.
