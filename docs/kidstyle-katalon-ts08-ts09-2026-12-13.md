# KidStyle QA — TS_08 / TS_09 (2026-12-13)

Scope: original test plan pages 19–23: 16 order cases and 8 customer cases. Katalon keywords OrderChecks and CustomerChecks. Fixtures: unique QA customer accounts, internal mock shipping and COD, uniquely named QA products (except TC-08-08 uses specified QA-KS-001 and cancels its test order for stock restoration), no actual payment/shipping. Tests retain audit records, cancel only own eligible QA orders and hide own QA products after run. TC-09-07/08 use a fresh browser for login and never lock seed accounts.

Source corrections:
- 4470bc7: order state machine and serializable transaction, idempotent same-state request, search email, remove customer navigation from order detail to avoid password hash exposure.
- 965022b: admin order UI only allowed transitions, refresh modal from current data, pagination.
- ca0f831/dcad20f/ec2a2fd: Auth user active column, password login/2FA/refresh reject inactive.
- 94f76b4/342dad2/d71ba1b: normalize customer API DTO, real backend order history, completed-only expenditure, account status and lock/unlock UI.
- dad9f5b: local Development always uses mock email provider.
- 41dc26e: regression test for pending/confirmed cancellation, no repeated restock/coupon rollback, completed state protection.

Windows: source pull, backend + frontend build PASS, backend 22 warnings, Vite bundle warning; HTTP 200 frontend/gateway/products. Existing backend tests 15/15 PASS. New regression 3/3 PASS with BuildProjectReferences=false (first build failed from active server DLL lock; existing server outputs were already built).

Initial UI evidence:
- TC-08-01 smoke 20261213_085150 failed in registration setup because hidden checkbox was not interactable.
- TS_09 full run 20261213_085153: 5/8 PASS (TC09-01..05); TC09-06..08 failed on same registration setup checkbox before actual target action.
- Katalon fix: click visible checkbox wrapper, assert checkbox selected; keep actual registration and checkout.
- Retests launched: TC08-01 20261213_090021, TC09-07 20261213_090144, TC09-08 20261213_090148. Final outcomes not yet verified. TS08 suite created; full execution pending.

## Registration setup follow-up
- Retests 20261213_090021 / 20261213_090144 / 20261213_090148: ERROR, visible wrapper click hit the terms link, checkbox remained unchecked. Actual CSS hid both native checkbox and custom checkmark. Corrected in a07554f: native checkbox visible; Katalon restored direct check and asserts selected. Windows pull and frontend build passed. Existing original errors retained.
- Full Chrome runs of TS_08 and TS_09 after CSS fix: 20261213_090500 / 20261213_090504. Current final result not yet available. Full suites share database; if TC08-11 revenue delta is affected by concurrent order completion, retest it individually.

## Full suite results and final targeted retest
- TS_08 full run 20261213_090500: 16/16 PASS, completed 09:42:49 ICT.
- TS_09 full run 20261213_090504: 7/8 PASS, completed 09:17:25 ICT. TC09-07 failed at OrderChecks.groovy:32: expected .login-required-box, but /orders is protected by ProtectedRoute and redirects unauthenticated users to /login. The disabled-account login error was already verified before that step.
- Corrected Katalon assertion to require /login redirect, visible login form, and absence of order page/user details; no production source change needed for this issue. Retest 20261213_112710 hit a temporary Groovy compilation error during keyword editing; fixed duplicated source and malformed line, retest 20261213_112842 launched. Preserve initial failed and error results.
- Backend full regression: 18/18 PASS (no-build). Awaiting final TC09-07 result, consolidated UI count currently 23/24 PASS.

## Final acceptance
- TC09-07 retest 20261213_112842: 1/1 PASS, completed 11:29:42 ICT. Verified disabled-account error, redirect to login, and no order/user details displayed.
- TS_08: 16/16 PASS in full suite. TS_09: 8/8 PASS consolidated from 7 passing cases in full suite and isolated passing retest. Combined 24/24 PASS. Cumulative TS_01–TS_09: 100/280 PASS (35.71%); 9/25 suites accepted. Prior failure and error reports retained; no full TS_09 rerun after keyword-only redirect fix.
