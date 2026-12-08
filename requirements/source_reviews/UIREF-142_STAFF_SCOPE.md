# UIREF-142 staff roles and scope — review with open issues

Source: original UI prompt line 142 and `requirements/ROLE_MATRIX.md`. All 34
candidate rows previously named `staff` as the acting role, even for wage editing,
leave approval and archiving. That conflated the staff member who is the subject
of a record with the user allowed to act on it. The candidate actor column now
distinguishes owner/scoped manager/accountant permissions from staff self-service
such as own leave request, attendance, roster view and payslip view.

The role matrix is not yet detailed enough to approve every proposed scope. In
particular, it does not define who may edit license records, staff contacts/photos,
leave approvals, overtime, or documents, nor whether self check-in is enabled by
the operator. The candidate scopes in `UIREF-131-150.tsv` are a conservative
design proposal, not a permission grant. B27/B28 contracts must define each field
and action, require use-case scope checks on direct calls/deep links, and test
owner/manager/accountant/subject/other-staff denials. Payroll remains restricted;
no mechanic/driver access to another staff member's wage is implied.

No app authorization or staff screen has been implemented or tested. This review
does not sign off UIREF-142 or B27/B28/B38.
