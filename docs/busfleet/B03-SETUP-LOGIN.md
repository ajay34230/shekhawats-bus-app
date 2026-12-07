# B03 — Setup and login (D04–05)

Entirely offline. No account, email verification or network call anywhere in this flow.

## Screens

`S-ONB-01` welcome → `S-ONB-02` language → `S-ONB-03` offline setup → `S-ONB-04` business details →
`S-ONB-05` branding → `S-ONB-06` operating defaults (business day/start time, currency, default
payment, default print behaviour) → `S-ONB-07` tax configuration (**shown as unconfigured**, see
Q-01) → `S-ONB-08` first owner account → `S-ONB-09` backup recovery offer → `S-ONB-10` completion.
Post-setup: `S-LOCK-01` unlock (PIN/biometric opt-in) · `S-ONB-11` reset via authorized recovery ·
`S-STAFF-02` user management.

## Wizard contract

Progress indicator top, content middle, Back/Next bottom. Each step validates before Next and
keeps prior entries. Back never loses data. Exiting mid-wizard saves a **secure draft** (no secrets
in the draft) that resumes at the same step after unlock. Optional fields are labelled "Optional".
Logo picker supports preview and remove; stored locally, never uploaded.

## Task IDs

| ID | Clause | Acceptance |
|---|---|---|
| B03-01 | Wizard scaffold + step validation | Cannot advance on invalid step; draft resumes |
| B03-02 | Language selection | Persists choice; applies immediately |
| B03-03 | Business details + branding (logo preview/remove) | Required fields enforced; logo removable |
| B03-04 | Operating defaults | Business date rule (Q-07) surfaced, not assumed |
| B03-05 | Tax configuration as explicitly unconfigured | Cannot fake a tax rate; ticket shows untaxed |
| B03-06 | First owner account | Password/PIN stored hashed locally; never shown back |
| B03-07 | Backup recovery offer | Skips cleanly; points at `S-BACKUP-01` |
| B03-08 | Unlock / biometric opt-in | Biometric optional; PIN fallback always available |
| B03-09 | Reset via authorized recovery | Requires recovery proof; audit entry |
| B03-10 | User list: status/role/search/add/edit scope | Role change takes effect at next authentication |
| B03-11 | Disable/reactivate/reset credentials | Disabled user cannot unlock; sessions revoked |
| B03-12 | Audit of account events | Create/disable/reset logged with actor and time |

## Rules and denials

- The last owner cannot be removed, disabled or demoted without naming a replacement owner.
- No screen ever displays a stored secret; credentials are entered, never echoed.
- All roles are created locally; role scope matches `requirements/ROLE_MATRIX.md`.
- Recovery is the only path back from a lost credential, and it is logged.

## Gate

Setup and login defined offline ✓ · recovery and denial mapped ✓ · wizard/validation/draft ✓ ·
last-owner protection ✓. Implementation verification **NOT RUN** (blueprint phase).
