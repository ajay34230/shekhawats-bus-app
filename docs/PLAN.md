# BusFleet Pro plan

## Owner-directed execution order (2026-12-08)

The owner asked to complete the product code before the comprehensive audit and final
blueprint sign-off. This temporarily overrides the original blueprint-before-UI sequence:
continue implementation for the requested core modules first, preserve B00/B44 as blocked
where evidence is missing, then finish the broader development pass and perform the full
blueprint, code, financial, security and UI audits. Do not call draft contracts approved or
claim runtime/device verification from source work alone. Priority modules for this code-first
pass are fleet, stops/routes/fares, income, expenses, cashbook/settlements, financial records,
dashboard, reminders and settings. Other modules stay unimplemented until this priority pass
is complete. APK packaging remains deferred at the owner's request.

Source: `requirements/spec/BusFleet_Pro_Freebuff_Complete_Master.txt` and its 133 hash-checked blocks. Read the indexed phase packet and relevant rules before each task. The source's older startup text does not override the controller. Follow `AGENTS.md` and `.busfleet_ai/NOW.md` for the active checkpoint.

1. Finish B00: classify and reconcile both original reference prompts, split each substantive clause into atomic requirements, map the permitted role, B phase, screen, action, state, data effect and acceptance test, and resolve conflicts. Preserve open owner policies as explicit unknowns.
2. Audit and complete B01–B27 screen contracts using the A–H mandatory screen template; preserve valid phase summaries and revise inaccurate status labels after evidence. Continue B28–B44 in order, with the full blueprint deliverables listed in `requirements/spec/blocks/rules/B_DELIVERABLES_A.txt` and `B_DELIVERABLES_B.txt`.
3. Run the final blueprint coverage and quality gate. Do not begin production UI before that gate passes. An unavailable device is a later runtime limitation, not proof that a blueprint document is complete.
4. Implement D00–D48 sequentially in native Android Kotlin/Compose. Keep offline operation, integer-paise money, atomic posting, role enforcement, and audited corrections. Verify each phase with available unit/build/runtime checks and record the limits of each check.
5. Complete end-to-end, security, financial, accessibility, backup/restore, device and printer acceptance; label hardware-dependent release blockers honestly. D49–D52 remain locked future scope.

The immediate task is B00-05. The source inventory and candidate trace are a working index, not completed design or code. See `PROGRESS.md` for measured counts and `KNOWN_ISSUES.md` for the active gates.
