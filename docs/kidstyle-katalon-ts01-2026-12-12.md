# KidStyle — TS_01 Admin login acceptance

Date: 2026-12-12 (UTC+07:00). Runtime: local KidStyle, Chrome, Katalon Studio default profile.

Source tested: `4f1915fda6f98e20ac420eedc4c6c9bd03a3ad6c`. Build and pull succeeded. Frontend still reports the existing large bundle warning.

## Results

- Full suite `TS_01_Admin_Login`, execution `20261212_223346`: 9 passed, 1 failed (logout interaction).
- Isolated retest `20261212_224813`: TC-01-10 passed after fixing shared modal CSS.
- Final full suite `20261212_224938`: 10 executed, 10 passed, 0 failed, 0 error, 0 skipped, 0 incomplete. 22:49:38–22:51:06 local time (88 seconds).
- Report: `C:\Users\Admin\Videos\KidStyle\Reports\20261212_224938\TS_01_Admin_Login\20261212_224938\JUnit_Report.xml`.

| Case | Result |
|---|---|
| TC-01-01 valid login | PASS |
| TC-01-02 wrong password | PASS |
| TC-01-03 unknown email | PASS |
| TC-01-04 empty email | PASS |
| TC-01-05 empty password | PASS |
| TC-01-06 invalid email | PASS |
| TC-01-07 password visibility | PASS |
| TC-01-08 inactive staff | PASS |
| TC-01-09 unauthenticated access | PASS |
| TC-01-10 logout and protected-route revisit | PASS |

## Changes

Added password visibility control, local disabled-staff fixture, click-controlled accessible account menu, and scoped admin confirmation panel CSS. Updated Katalon logout locator and script. The user configured QA credentials locally; do not commit credentials or Katalon variable metadata containing passwords. TC-01-08 checks rejection due to disabled status before password verification, using a dummy password. This does not demonstrate login with the inactive account's correct password. Logout acceptance verifies client session removal and protected-route redirect, not server-side token revocation. Results cover the defined UI cases only, not comprehensive authentication security.

Next suite: TS_02 Dashboard (6 cases).
