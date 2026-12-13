# KidStyle QA — TS_14 / TS_15 (2026-12-13)

Source: KidStyle_280_TestCase_Katalon_25_Nhom(1).docx pages 31–35. TS14 staff and settings 16 cases; TS15 homepage/navigation 8 cases. Total authored 158/280, previous confirmed 133 PASS and 1 conditional BLOCKED. No new PASS counted before reports.

## Implementation
- StaffChecks uses local SQL fixtures with unique staff-qa-* addresses, synthetic passwords, non-super-admin roles, and separate Chrome sessions for actual staff authentication. Staff creation, edit, disable, re-enable and role permission change are UI operations. System-role and Super Admin identity/role/password fingerprints checked without exposing hash values. Test accounts and custom QA roles are disabled after tests, not deleted; no existing staff modified.
- Store settings tests snapshot the five general configuration values and restore them (including removing only the newly created general keys if initially absent). Payment config fingerprint is compared before/after general edits. TC14-15 requires COD enabled in baseline, creates cart fixture and checks COD at checkout; no order/payment is submitted. It tests enabled baseline, not the disabled-COD behavior.
- HomeChecks uses fresh guest browser, navigates actual menu/home/footer, checks catalog IDs against active child-product data for each filter, verifies prices and badges, uses dedicated TS12 QA PNG for banner and checks mobile viewport via Chrome DevTools metrics. Active catalog currently contains extra synthetic historical products, so category counts adapt to current data rather than assuming the original two. No seed products modified.
- New keywords versioned in qa/katalon/Keywords/kidstyle/qa, local Katalon suites TS_14_StaffSettings and TS_15_HomeNavigation created with original case IDs.
- fc51c7f/052f7e8: validate store email, scope general/payment saves and guard against saving before config loaded. 1b80b7b/ec1fd05: portal staff/role modals. 4c401be: show sale badge for products that are also new. Payment selector and backend enforcement when COD is disabled remain outside this run's checks. 

## Deployment / execution
Windows pulled 8510feb, frontend build PASS (bundle warning), backend rebuilt and all local services listening; gateway/public product API/frontend HTTP 200. Session ddf9c95d-5323-4a7a-ad0a-f355687d6b59. TS14 full Chrome execution 20261213_142506 started 14:25:06 ICT. TS15 pending sequential execution, no final results yet.

## Initial TS14 results and retest
- TS14 20261213_142506 completed 14:31:23 ICT: 10/16 PASS, 6 ERROR, 0 FAIL. Cases 02/05/07/08 had stale references while the debounced staff search refreshed its table, 06 checked row count before the search settled, 15 attempted visibility of the hidden native checkbox inside a styled switch. All role restriction/change, profile, settings persistence and invalid email cases passed.
- 34cf0ef: wait for exactly one matching filtered row with expected role/name/state, verify persistence via SQL, avoid retaining stale WebElements, and assert COD native checked state after its visible switch renders. No expected business assertions removed.
- Created TS_14_StaffSettings_Retest (02,05,06,07,08,15) and TSC_TS14_Retest_TS15 with verified SEQUENTIAL execution mode. Collection 20261213_143948 started 14:39:48 ICT, includes all six retest cases followed by all eight TS15 cases. Final results pending. Cumulative confirmed PASS 143/280, 1 conditional BLOCKED, 14 newly authored cases await acceptance.

## Collection launch issue
- Collection 20261213_143948 remained PREPARING/PENDING with no browser or execution log. Stop request accepted, but status still PENDING at last check; no test result claimed.
- Created ordinary sequential suite TS_14_15_Sequential_Retest (14 original case IDs: six TS14 errors followed by all eight TS15) and submitted Chrome run 20261213_144420. No new PASS results until reports complete. This is an execution workaround, not new test cases or a product fix.

## Second acceptance and final targeted retest
- 20261213_144420 completed 14:48:21 ICT: 12/14 PASS, 2 ERROR, 0 FAIL, duration 240.514s. TS14-05/06/07/08/15 PASS; TS15-01 through 07 PASS. TS14-02 created and persisted staff, but read the dashboard sidebar name before rendering. TS15-08 stopped at a class-identity assertion for the Katalon CChromeDriver (not a mobile UI failure).
- Consolidated TS14 15/16 PASS, TS15 7/8 PASS; total 155/280 accepted PASS, 1 conditional BLOCKED, 2 ERROR, 122 not authored.
- f3578e5: wait for the exact authenticated staff name. 4d4d3c7: verified actual CChromeDriver extends ChromeDriver using local javap; invoke executeCdpCommand through the actual runtime class, preserving 375x720 viewport assertions and menu checks.
- Final targeted suite TS_14_15_Final_Retest 20261213_150059 started at 15:00:59 ICT, original IDs TC14-02 and TC15-08. Pending final report.

## Final acceptance, 2026-12-13
- Final retest 20261213_150059: TC14-02 PASS; TC15-08 ERROR at viewport check. TS14 consolidated 16/16 PASS.
- ca2ed2e: reload in mobile emulation and verify CSS viewport metrics. TC15-08 20261213_150855 and diagnostic 20261213_151014 exposed real homepage horizontal overflow: viewport 375x720, scrollWidth 391px, product cards reached x=390px.
- 07496de: constrain grid tracks with minmax(0,1fr), allow price wrapping, retain cart touch target, and constrain product card min/max width. Pulled to Windows; frontend build PASS, existing large bundle warning. Retest 20261213_151154 passed viewport, catalog navigation and menu closure, but immediate post-close scroll assertion errored.
- d26473a: verify body/root scroll unlock and actual scrollable content; use instant scroll and wait for nonzero scroll position, preserving viewport/no-overflow assertions. Final isolated TC15-08 20261213_151329: 1/1 PASS, 0 FAIL/ERROR. Consolidated TS15 8/8 PASS. All 24 TS14/15 cases accepted using latest per-case evidence, not a fresh full-suite rerun. Older errors retained.
- Cumulative 157/280 PASS (56.07%), 1 conditional BLOCKED TC12-04, 122 not implemented. 158/280 authored across 15/25 suites. Full post-fixture regression of TS01-11 remains unexecuted; representative checks accepted. TC14-15 covers enabled COD only.
