# KidStyle QA — TS_04 and TS_05 (2026-12-13)

Scope: Katalon UI plan pages 11–14, 8 category cases and 12 inventory cases. Local only, QA fixtures only.

## Baseline
- TS_04 Categories, Chrome, execution `20261213_070849`: 5/8 PASS; 3 FAIL (TC-04-01 hidden duplicate navigation locator; TC-04-06 child-category search loses parent; TC-04-08 generated SKU normalized uppercase by application but test expected lowercase).
- TC-05-02 isolated run `20261213_070100` previously PASS. This is not full-suite evidence.

## Changes
- `ac209b4`: retain category parents for matching child search, disable reorder on filtered subset.
- `badb613`, `07e450b`, `39bd157`, `0177dbb`, `29967af`: add permission-gated variant corrections (increase/decrease/absolute), transaction, validation of total consistency and reserved stock, reason and history.
- `a2a3cc4`: sold-out product detail remains visible; draft remains excluded.
- `e671fad`: prevent deletion of categories linked to children or products.
- `7418ceb`: regression tests covering corrections and linked-category protection.
- Katalon CategoryChecks: scoped home category selector, uppercase QA SKU, stronger linked-category assertion. InventoryChecks: physical stock via QA receipt, UI correction, history and invalid-input assertions; uppercase SKU and exact alert locator.

## Windows verification
- Fast-forward pull to `7418ceb`.
- Backend build: PASS, 0 errors, 22 warnings (including dependency vulnerability warnings; not remediated here).
- Frontend TypeScript and Vite build: PASS, chunk-size warning.
- Local gateway health, products API, frontend: HTTP 200.
- SQLite regression tests: targeted 2/2 PASS, full test project 15/15 PASS. Not evidence of all MariaDB UI tests passing.
- Retest TS_04 started, ID `20261213_071909`. At this checkpoint no final result.
- TS_05 full UI execution not yet confirmed. Do not mark PASS until actual Katalon result.
- Old TS_04 fixture `QA-TS04-CB2C574D` observed in storefront after first run. Exact QA-only cleanup is included in TS_05 precondition; cleanup not yet verified.

Test data: no seed deletion, no real orders/payments; QA receipts/history may be retained for traceability with products hidden from public catalog.
