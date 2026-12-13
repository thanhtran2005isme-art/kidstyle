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

## UI acceptance results — final targeted retest
- TS_04 full Chrome run `20261213_071909`: 7 PASS / 1 FAIL (TC-04-06, restoring all categories after clearing search).
- TS_05 full Chrome run `20261213_072252`: 11 PASS / 1 FAIL (TC-05-03, restoring inventory list after clearing search). All stock mutation, invalid quantity, insufficient stock, sold-out, history and customer synchronization cases PASS.
- Remaining two cases used WebUI.clearText on controlled React search inputs. Updated Katalon CategoryChecks and InventoryChecks to send Ctrl+A and Backspace, assert empty input, then assert restoration of the expected category/product list. No additional website source change was required for these two failures.
- TC-04-06 individual Chrome retest `20261213_073441`: 1/1 PASS, completed 2026-12-13 07:36:21 ICT.
- TC-05-03 individual Chrome retest `20261213_073503`: 1/1 PASS, completed 2026-12-13 07:36:25 ICT.
- Consolidated latest result per test case: TS_04 8/8 PASS; TS_05 12/12 PASS; total 20/20 PASS, zero outstanding failures. This is a combination of full-suite runs and two individual retests, not a new single all-green full-suite execution. Original failed reports are retained.
- Dependency vulnerability warnings and frontend bundle warning remain outside this functional acceptance. Exact orphan-fixture cleanup precondition ran with passing TC-05-01; no separate post-run database audit was performed.
