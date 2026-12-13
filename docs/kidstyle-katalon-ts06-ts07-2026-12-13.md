# KidStyle QA — TS_06 / TS_07 (2026-12-13)

Scope: test plan pages 15–18: TS_06 Suppliers (8 cases) and TS_07 Stock Receipts (12 cases). UI scripts in local Katalon Studio, `SupplierChecks.groovy` and `ReceiptChecks.groovy`. Each modifying case uses an independent UUID-suffixed QA fixture. Seed supplier codes actually present in the SQL seed are QA-NCC-01, 02, 03 (plan says 001–003). Seed names and status checked without modification. Receipt seed codes QA-NHAP-001 through QA-NHAP-003 preserved. Supplier is optional in receipt form and API (TC-07-09); verify persisted blank supplier displayed as —. TC-07-12 creates and cancels its own receipt to avoid dependence on earlier execution.

Source corrections:
- `1eabe4c`: validate supplier name on create/update and reject duplicate nonempty codes (normalized uppercase, serializable transaction).
- `eb03ae2`: preserve invalid quantity or cost for explicit validation rather than silently converting to valid values; require positive integer quantity.
- `a04bab9`: serializable receipt creation/cancellation transaction, reject inactive suppliers, reuse tracked variant for duplicate lines, prevent insufficient-stock/reserved-stock rollback, preserve draft status.

Windows: fast-forward pull to a04bab9; backend build PASS (0 errors, 22 warnings); frontend build PASS (bundle warning); local gateway health, products API, frontend HTTP 200; existing backend regression project 15/15 PASS.

Katalon TS_06 full run started: `20261213_075536`. At this checkpoint no final result. TS_07 membership confirmed, 12 cases; execution pending. Do not claim PASS without actual report.

## Execution evidence
- TS_06 full run `20261213_075536` (local JUnit report): 7/8 PASS; TC-06-08 failed on repeated navigation during setup, before deletion. SupplierChecks now avoids redundant same-route navigation, resets search via UI and verifies loaded elements.
- TC-06-08 retest `20261213_081010`: PASS, completed 08:13:04 ICT. Consolidated TS_06: 8/8 PASS.
- TS_07 full Chrome run `20261213_081017`: 10/12 PASS; failed TC-07-07 and TC-07-08. Negative input was silently converted to positive (actual 1 vs -1 and 5000 vs -5000). Positive receipts, zero/empty rejection, optional supplier, search, cancellation and repeated cancellation all passed.
- `bf068e9`: preserve raw numeric input text and explicitly validate quantity/cost before converting to numeric payload. Windows fast-forward pull and frontend build passed. Targeted Chrome retests `20261213_082521` and `20261213_082524` started, final outcome pending.

## Final targeted acceptance — 13 December 2026
- TC-07-07 retest `20261213_082521`: 1/1 PASS, completed 08:36:43 ICT.
- TC-07-08 retest `20261213_082524`: 1/1 PASS, completed 08:36:44 ICT.
- Consolidated latest per-case evidence: TS_06 8/8 PASS; TS_07 12/12 PASS; combined 20/20 PASS. Cumulative TS_01–TS_07: 76/280 PASS (27.14%). Original failures retained. This is consolidated full-suite plus isolated retest evidence, not a new full-suite run after the final frontend change. A full regression run after that change remains unverified; build warnings from the earlier run remain outside this acceptance scope.
