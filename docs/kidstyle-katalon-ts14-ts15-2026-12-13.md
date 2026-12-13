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
