# KidStyle — TS_02 Dashboard UI testing

Date: 2026-12-12 (UTC+07:00). Katalon project: KidStyle, local website, Chrome.

Six planned test cases from KidStyle_280_TestCase_Katalon_25_Nhom.docx implemented in Test Cases/TS_02_Dashboard; Test Suites/TS_02_Dashboard and 12 test objects created. Existing valid-admin-login test case is reused in an explicitly scoped browser-retention mode for subsequent tests; standalone login still closes the browser, and no credential values were changed or copied into the repository.

| Test case | Execution ID | Result |
|---|---|---|
| TC-02-01 Product count | 20261212_230253 | PASS |
| TC-02-02 Customer count | 20261212_231233 | PASS |
| TC-02-03 Pending order count | 20261212_230917 | FAIL in prerequisite registration, dashboard assertion not reached |
| TC-02-04 Completed order revenue | — | NOT RUN (requires pending COD order) |
| TC-02-05 Low-stock alerts | 20261212_231320 | PASS for current seeded inventory and browser's existing settings |
| TC-02-06 Quick actions | 20261212_231359 | PASS |

At the end of this execution, a read-only local MySQL query confirmed total orders=0, pending=0, completed revenue=0. No actual customer order was created by the failed setup. The two remaining scripts have been updated to accept a newly created QA COD order code, with TC-02-03 using the observed pending baseline (0) and TC-02-04 processing that same order through confirmed, shipping, and completed, checking the real total and refreshing dashboard. Run TC-02-03 before TC-02-04. These revised cases have not yet been executed. No complete suite report is claimed.

Known limitation from source review: Dashboard currently counts active products with stock <=5 while alerts use configurable browser thresholds (default critical threshold 10, positive stock). The current data happens to agree, so passing TC-02-05 is not proof of agreement for arbitrary thresholds or statuses. The mismatch requires a targeted follow-up regression test and implementation review.

Progress: 4/6 verified in TS02, 14/280 overall including the accepted TS01. No password or token is included in this document.
