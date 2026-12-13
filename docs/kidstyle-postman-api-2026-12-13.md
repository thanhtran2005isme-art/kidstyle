# KidStyle – Postman API QA (2026-12-13)

## Scope
10 core functional groups, 120 cases. The planned 45 endpoint estimate was refined against actual controllers/DTOs: 43 distinct HTTP method/path templates, plus one chained duplicate-registration assertion and setup requests. Tests run sequentially against the real local API Gateway, http://localhost:5155. No live payments or external mail. UI tests remain in Katalon; concurrency/load tests remain in JMeter.

## Reproduce on Windows
1. Start XAMPP MySQL and run `& .\BACKEND\scripts\run-kidstyle-local.ps1 -RequireRegistrationOtp` in a separate local terminal. Development email mock is required.
2. Install Newman if absent: `npm.cmd install --prefix "$env:TEMP\KidStyle-Newman" newman@6.2.3 --no-audit --no-fund`.
3. From repository root: `node qa/postman/run-postman-local.cjs`.
4. Read reports/postman/<run>/summary.json, summary.csv and index.html. The runner creates distinct synthetic QA customers, admin and products, verifies local DB seeds, uses ephemeral credentials/OTP in memory, disables QA accounts, hides products, releases cart reservations and retains audited QA orders. Never run against production. Collection Runner alone needs the local fixture variables; skipped requests do not count as PASS.

## Verified run D1611627
Newman 6.2.3, local Gateway, 2026-12-13 17:30–17:31 ICT. Exit 0.
Report directory: `reports/postman/2026-12-13T10-30-28-263Z_D1611627`.
| Group | Cases | PASS | Assertions |
|---|---:|---:|---:|
| API_01 Auth | 15 | 15 | 29 |
| API_02 Admin products | 15 | 15 | 25 |
| API_03 Categories | 8 | 8 | 13 |
| API_04 Inventory | 12 | 12 | 23 |
| API_05 Customers | 8 | 8 | 14 |
| API_06 Catalog filters | 10 | 10 | 19 |
| API_07 Cart | 12 | 12 | 20 |
| API_08 Coupons | 12 | 12 | 23 |
| API_09 COD orders | 16 | 16 | 29 |
| API_10 Admin orders | 12 | 12 | 22 |
| Total | 120 | 120 | 217 |

0 failed assertions, 0 FAIL, 0 ERROR, 0 NOT RUN. All 11 database checks passed: one verified registration; exactly one cancelled customer order with total 262,200; one customer order overall; empty cart; stock 16, white variant 12, held 0; QA10 use restored to 0; admin order completed, other admin order cancelled, admin stock 11. Runner reported no cleanup errors. Additional independent post-run cleanup SQL verification was denied by the local agent security policy; no attempt to bypass it. Existing backend dependency warnings were not remediated in this task.

Cloud collection verified 120 requests in 10 folders and shared test/prerequest scripts, workspace KidStyle, UID 49996508-735f6e97-c5b1-4944-8833-4396e039acdc. Actual run evidence is local Newman, not cloud Postman execution.
