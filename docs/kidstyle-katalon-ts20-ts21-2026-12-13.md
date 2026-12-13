# KidStyle QA — TS_20 / TS_21 (2026-12-13)

Source: KidStyle_280_TestCase_Katalon_25_Nhom(1).docx pages 45–50. TS20 cart 14 cases; TS21 checkout 18 cases. Total authored 244/280 across 21/25 planned suites. Prior accepted 210 PASS, 2 conditional BLOCKED.

## Implementation and fixture boundaries
- CartCheckoutChecks cbb6470/0726647 implements 32 original cases. Fresh verified QA customer accounts substitute C1/C2, isolated browser sessions. Actual cart add/update/remove uses UI; compare quantity, variant, price, line/subtotal and DB. Checkout checks summary, saved/new address, phone/address rejection, 30,000 shipping, actual QA10 discount/cap/removal, and invalid coupon fixtures (QA-RUN-TS21-*). Synthetic account cleanup releases only its own held cart quantity; disables account; no original account edited. Invalid coupon fixtures disabled after test.
- TC21-16/17 use isolated QA product equivalent to P1 (129,000, size 110/white, stock 8), actual QA10, internal mock shipping and local COD. Validate one pending order for 262,200 with 2 units, exact line, cart empty, stock -2, coupon +1; cancel through customer UI and assert restoration. Retain cancelled QA order for audit, hide product afterward. Double-click UI test is not an independent multi-client concurrency/load test. Address selector uses local seed address equivalent and existing province API.
- 1777176 CartService returns total available to current cart line including its own reservation. a4a733d refreshes cart after quantity updates. 30daa3e server checks phone format; aabfa7e checkout validates phone, guards duplicate confirmation with ref, refreshes after order consumption rather than blindly clearing, adds remove coupon and summary props. 435f501 summary includes exact lines/quantity/unit price, remove code. e463898 address selector waits for province options before initial default selection.
- Windows pulled e463898, frontend build passed (existing bundle warning), restarted all four local backend services; gateway/product/frontend HTTP 200. Session a09d7dd0-da64-458d-869f-fb2552e4a8be. No real payment.
- Local suites TS_20_Cart (14), TS_21_Checkout (18) and combined TS_20_21_Sequential (same IDs).
## Execution
- TC20-02 20261213_163001 PASS 1/1.
- TC21-16 20261213_163054 PASS 1/1, includes cancellation and restoration assertions.
- Full sequential run 20261213_163241 submitted 16:32:41 ICT. Final report pending. Cumulative accepted 212/280 PASS (including two smoke cases), 2 conditional BLOCKED, 30 await acceptance, 36 not implemented.

## Final acceptance
- Full sequential execution 20261213_163241 completed 16:42:56 ICT: 31/32 PASS, 1 ERROR, 0 FAIL, duration 615.196s. TS20 14/14 PASS; TS21 17/18 PASS, including COD and duplicate confirmation. TC21-13 stopped during bulk cart preparation on the second plus-button clickability wait; SQL confirmed P1 size 110/white stock 6, held 0, QA10 maximum 50,000 and used count 0 after run. This did not establish a coupon defect, and the repeated clickability cause was not conclusively isolated.
- 4cc6c52: prepare bulk quantity using the actual product quantity input, retaining exact quantity, cart subtotal, shipping and discount-cap assertions; add verification after each small-quantity plus click. Targeted TC21-13 execution 20261213_164458 PASS 1/1, 0 ERROR/FAIL. Subtotal 645,000, shipping 30,000, cap 50,000, total 625,000. No order placed for coupon-cap case.
- Consolidated latest per-case evidence: TS20 14/14 PASS, TS21 18/18 PASS, not a fresh full-suite rerun after final keyword change. Total accepted 242/280 PASS (86.43%), 2 conditional BLOCKED (TC12-04, TC16-12), 36 not implemented. Authored 244/280 across 21/25 planned suites. Next TS22 (10) and TS23 (12).
