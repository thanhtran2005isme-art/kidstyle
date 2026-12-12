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

## Follow-up: actual COD order and simulator defect

A persistent, already authenticated Chrome customer QA session was used to purchase one QA-KS-001 (white, size 100) via cart and checkout. Customer confirmation displayed `KS-20261212-A03573`, 129000 VND product price + 30000 VND internal mock shipping = 159000 VND, COD. A read-only MySQL query initially confirmed this was the only pending order. Both Katalon cases were configured with this order code and the recorded baseline 0 / total 159000.

Full TS02 execution `20261212_232620` ran 6 cases: TC-02-01/02/05/06 PASS; TC-02-03 FAIL (pending actual 0, expected 1); TC-02-04 FAIL (order no longer pending). JUnit report: `C:\Users\Admin\Videos\KidStyle\Reports\20261212_232620\TS_02_Dashboard\20261212_232620\JUnit_Report.xml`. Follow-up SQL showed the same order was already shipping. Source review found ShippingStatusSimulator advanced mock shipping and business status without requiring manual confirmation. Commit `f60f0c07c934dd40c8402fab82d4f9ab4ce16030` makes the automatic simulator opt-in through Shipping:Simulator:Enabled (default false); pulled to Windows successfully. The old server was still running; build/restart and retest of a fresh pending COD order remain outstanding. The existing order was not reset or modified to manufacture a passing result. No new PASS recorded. Before repeat, capture actual pending/revenue baseline and use the new COD order code; never roll back a completed order solely for testing.

## Final acceptance

User authorized restart of owned server session. Stopped old session successfully, launched new session b7bbd0a0-e2b0-4efd-8afb-1d6e82a000d8 using updated source f60f0c0. Backend build: 0 errors, 22 existing warnings; frontend build passed; health, products, frontend HTTP 200. Created fresh COD QA order KS-20261212-375816 via actual authenticated customer browser, total 159000 VND. Baseline pending 0, completed revenue 159000 VND; fresh order pending verified in database. Bound the fresh code and baseline to TC-02-03 and TC-02-04. Full Katalon execution 20261212_233717: 6/6 PASS, 0 failed/error/skipped/incomplete, 84 seconds, Chrome. TC-02-03 confirmed pending count 1; TC-02-04 processed the new order to completed and verified revenue increase 159000 VND, including refresh. Report C:\Users\Admin\Videos\KidStyle\Reports\20261212_233717\TS_02_Dashboard\20261212_233717\JUnit_Report.xml. This acceptance is for the six specified cases and current fixture data. The configurable alert threshold mismatch remains a separate known issue. Repeat runs of order cases require a fresh pending COD order and refreshed baseline; do not reuse completed orders. Cumulative accepted cases: 16/280.
