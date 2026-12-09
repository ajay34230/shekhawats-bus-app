# Known gaps and blockers

Last reconciled: 2026-12-09 (Asia/Kolkata). These are open unless a later
checkpoint in `.busfleet_ai/EVIDENCE.tsv` records evidence that closes them.

1. **B00 source review:** all 228 substantive lines have been compared and recorded as
   REVIEWED_WITH_OPEN_ISSUES; 0 unreviewed and 0 incomplete spot checks. No source-line
   review is approved requirement or B44 signoff. B00 scope gate passed; B01 screen/role
   reconciliation is active.

2. **Exact trace links:** only 14 draft requirement-to-screen/action/state/test links
   exist; 4,948 candidates lack exact links. Trace candidates are not approved
   requirements, authorization, implementation or test evidence.
3. **B01/B44 coverage:** 66 screen IDs and 23 required blueprint paths exist, but
   role reachability, deep links, content and A–H screen contracts are incomplete; all 66 catalog IDs now have provisional titles and intended roles, not verified authorization. B01 distinguishes general (`S-LOCK-01`) from conductor shift (`S-C-06`) unlock intent, but credential/transition details, `S-C-03` (no source-defined screen), Mechanic/Inspector assignment filters and Driver form arguments remain unverified. B44 signoff stays
   BLOCKED; do not mark a planned screen implemented from catalog presence.
4. **Action/field coverage:** 56 action rows and 52 field rows currently cover only
   S-C-02, S-FIN-05 and S-PRINT-01. The other catalogued/proposed screens need
   per-control/per-field contracts and role/state/test links.
5. **QA coverage:** 65 unique scenarios are listed; 8 are PLANNED and 57 are
   DRAFT_UNLINKED. Every evidence cell is NOT_RUN. No Android runtime, report,
   backup/restore or printer acceptance is established by the matrix.
6. **Visual review:** three static S-C-02 SVG variants cover one of 66 catalogued
   screens. No clickable prototype, app-wide wireframe set or observed usability
   session exists. Static diagrams do not establish Compose behavior.
7. **Owner policies:** actual fare amounts, printer model/protocol, business-day
   cutoff/fiscal-year start, payment confirmation, refund and allocation rules remain
   unresolved. Keep dependent features explicitly unconfigured.
8. **B02 design:** navy/teal source rules conflict with an earlier blue example; the
   full semantic palette, component states and contrast coverage are unfinished.
   Owner preference is a colorful, polished, animated, interactive UI with simple
   large controls and natural Hindi; record and test it in B02 with accessible
   contrast and reduced-motion behavior.
9. **Login/roles deliberately deferred:** the owner directed that this coding pass
    remain open for direct use, with no owner/driver/staff or other-person login or
    role-selection flow. The current local app does not enforce role-specific access;
    revisit the multi-role blueprint only if the owner requests it later.
10. **Partial D00 workflows:** native Compose screens now cover the requested core
    fleet, route/stop/fare, income/expense, cashbook, financial record, dashboard,
    reminder and settings areas. Route-collection income can estimate an amount from
    the selected route's effective adult fare and passenger count. This is not a
    completed app: ticket issue is not connected to configured fares, many other sections remain placeholders, and
    device/user acceptance is pending.
11. **D02 persistence:** Room, a legacy SharedPreferences import path and transactional
    corrections are in source; CI passed JVM tests and assembly. On-device migration,
    upgrade/restart/low-storage behavior and migration timing remain unverified.
12. **Reminder delivery:** optional WorkManager alerts and in-app reminder views are
    implemented in source; exact timing, reboot/force-stop/permission behavior and
    physical-device notifications have not been accepted. OS alerts remain best-effort.
13. **Reports:** KPI formulas and a financial fixture are design material, not a
    Room query or report UI result. Business-date, allocation, recognition and account
    mappings plus reconciliation/export tests remain open.
14. **Backup/restore and export:** on-device CSV financial export and versioned JSON
    record backup/merge-restore are in source; settings are not included, the backup
    is not encrypted, and no device recovery/overwrite/conflict acceptance has been
    completed. PDF export is not implemented.
15. **Printing:** S-PRINT-01 is catalogued with a draft contract, but no selected
    printer model or physical output evidence exists. `sent`, `confirmed` and
    `unknown` must reflect actual adapter evidence; reprint must remain a COPY of the
    existing ticket.
16. **Accounting history:** preserve posted money as linked corrections/reversals.
    Cashbook shows net movement by payment method, uses the configured opening cash/date
    until an actual count exists, then uses each saved closeout as the next checkpoint.
    Business-day closeouts store expected/count/variance without posting ledger changes;
    later cash entries are flagged for another close. Per-person shift assignment,
    formal variance approval, cash transfers and several B18 cases remain unimplemented.
17. **Business date:** the settings default leaves cutoff and fiscal-year start unset.
    New entries and reports follow the configured values when supplied; review and
    acceptance for edge cases remain open.
18. **B21 source pointer:** the indexed B21 phase card cites the wrong original
    development lines. Preserve the hashed source; use corrected source pointers in
    the report UX draft until the index is formally revised.
19. **CI boundary:** GitHub Actions run 48255602300 passed JVM unit tests and debug
    assembly for source commit `b1eba694cd6f368b9213109d15701af2062d6550` and
    produced artifact 16259913671. It predates current icon/UI source changes and
    does not verify emulator/phone rendering, TalkBack, large-font layout,
    backup/restore, printer output or full workflow correctness.
20. **Release order:** the user directed that coding, linking and integration come
    first, with testing deferred until coding is complete. APK packaging is deferred;
    do not treat an APK artifact as a signoff.

Do not close an issue by adding a document alone. Record the acceptance check and
actual result in `.busfleet_ai/EVIDENCE.tsv`. Current phase details are in
`.busfleet_ai/NOW.md`; source and order are in `docs/PLAN.md` and
`docs/REQUIREMENTS_TRACE.md`.
