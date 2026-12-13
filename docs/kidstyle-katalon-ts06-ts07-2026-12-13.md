# KidStyle QA — TS_06 / TS_07 (2026-12-13)

Scope: test plan pages 15–18: TS_06 Suppliers (8 cases) and TS_07 Stock Receipts (12 cases). UI scripts in local Katalon Studio, `SupplierChecks.groovy` and `ReceiptChecks.groovy`. Each modifying case uses an independent UUID-suffixed QA fixture. Seed supplier codes actually present in the SQL seed are QA-NCC-01, 02, 03 (plan says 001–003). Seed names and status checked without modification. Receipt seed codes QA-NHAP-001 through QA-NHAP-003 preserved. Supplier is optional in receipt form and API (TC-07-09); verify persisted blank supplier displayed as —. TC-07-12 creates and cancels its own receipt to avoid dependence on earlier execution.

Source corrections:
- `1eabe4c`: validate supplier name on create/update and reject duplicate nonempty codes (normalized uppercase, serializable transaction).
- `eb03ae2`: preserve invalid quantity or cost for explicit validation rather than silently converting to valid values; require positive integer quantity.
- `a04bab9`: serializable receipt creation/cancellation transaction, reject inactive suppliers, reuse tracked variant for duplicate lines, prevent insufficient-stock/reserved-stock rollback, preserve draft status.

Windows: fast-forward pull to a04bab9; backend build PASS (0 errors, 22 warnings); frontend build PASS (bundle warning); local gateway health, products API, frontend HTTP 200; existing backend regression project 15/15 PASS.

Katalon TS_06 full run started: `20261213_075536`. At this checkpoint no final result. TS_07 membership confirmed, 12 cases; execution pending. Do not claim PASS without actual report.
