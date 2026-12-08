# UIREF-146 document and financing role correction — open

The original UI line 146 combines document/expiry behavior and a separate loan/EMI
workflow. All 32 prior candidate rows were marked `maintenance`, a module topic
rather than an authorized actor. The role matrix permits loans/EMI to owner and a
granted accountant, not mechanic or manager. Rows `REVIEW-UIREF-146-18…30` and
`-32` now reflect that narrower actor set; `-31` covers document expiry under
owner, scoped manager or assigned mechanic read-only. The new `-33` records the
source's configurable reminder lead times separately from scheduling a reminder.

This is a source-metadata correction, not an implemented permission check. The
document-side candidate rows `-01…17` still use the topic `maintenance`, staff
document scope and export redaction need exact rules, and the UIREF-142 wage/license
rows still say `staff` without an actor. Neither a candidate role string nor a
hidden button grants permission; use-case and direct/deep-link denial tests remain
mandatory. No B29 or B38 signoff is granted.
