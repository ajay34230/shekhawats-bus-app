# DEVREF-027 source review — open issues

Source: `requirements/spec/blocks/original_reference_only/BusFleet_Pro_Master_Prompt.txt:27`.
Compared the complete sentence and adjacent UX/offline/security rules with all six
`DEVATOM-027-01…06` candidate rows. Every explicit clause has a candidate, but none
has an exact screen/action/state/test mapping, so this is not a requirement signoff.

| Candidate | Source meaning and current contract | Missing acceptance evidence |
|---|---|---|
| 01 common fare | Conductor must issue routine fare from the POS without visiting multiple menus. `S-C-02` keeps destination, fare and Issue in one composition. | Device-measured taps/time for common sale, navigation Back, and no mandatory overflow/sheet. `POS-01` is only planned and linked to another candidate. |
| 02 one-handed | Screen action and destination controls must be reachable with one hand on the intended phone form factor. Static phone SVG is a proposal. | Actual device reachability and large-text, keyboard, left/right handed observations; do not claim this from a static drawing. |
| 03 driver driving | The driver is not required to operate ticketing or respond to alerts while driving. POS draft excludes driver issuance. | Role use-case denial and driver journey test; define safe parked-state tasks separately. |
| 04 distraction | Operational UI must not create unsafe driving prompts. This is broader than denying ticket issue. | Review all driver-visible alerts, notifications, attention demands and motion; no driver UI or driving simulation exists. |
| 05 location | No automatic location tracking without permission. Offline boundary rejects claims of live tracking. | Inventory location APIs, permission request/withdrawal behavior and default off state once implemented; no location feature is currently present. |
| 06 sensitive data | Collect only necessary sensitive information. | Define field purpose, retention/export/redaction for passenger and staff data; inspect schema and logs when implemented. |

Role/phase review: conductor/B10 for 01–02 is reasonable; driver/B34 for 03–04
captures the driving context but must include notification surfaces; staff/B38 for 05
does not exhaust passenger/device privacy; all users/B38 for 06 is broad. This needs
cross-phase B03/B38 review. Negative paths are absent from a complete trace, and
none of these six may be upgraded from `CANDIDATE_UNVERIFIED` yet.
