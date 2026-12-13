# KidStyle QA — TS_10 / TS_11 (2026-12-13)

Scope: KidStyle_280_TestCase_Katalon_25_Nhom(1).docx, pages 24–26. TS_10 Coupons (12 cases) and TS_11 Reviews (6 cases). Keywords CouponChecks and ReviewChecks in local Katalon project. Use QA10 as read-only baseline, unique QA-RUN-* coupons for changes, independent QA accounts and products, mock shipping and COD only. Reviews are submitted by the customer through a completed test order before moderation. TC11-02 uses three reviews; TC11-06 compares average 4.0 from 5/3 stars, then 3.0 after removal. Native date inputs set via browser DOM and verify value, not database/API bypass.

Source corrections:
- 7408c1a: server coupon validation, normalized unique code, valid dates, positive value and percentage <= 100, protect codes with order references and used count.
- dd0a4f9: explicit UI validation, preserve raw discount input including minus sign.
- dae3308: review list actual product name/customer email and approved-only rating recomputation after moderation/deletion.
- 3b89b92/91a3f40: frontend consumes actual review product/email metadata and paginates review list.
- e415fd6: two regression tests for coupon validation/deletion and review moderation/rating, pulled to Windows.

Windows source build: backend 0 errors, 22 warnings; frontend PASS with bundle-size warning; gateway, product API and frontend HTTP 200. Server session b2d7ef35-19a4-43b0-aa3b-54856f27fece.
New regression build attempts timed out while two UI suites were running (MSB4166). No PASS claimed for new regression tests.

Full Chrome executions started 11:37 ICT: TS_10 20261213_113751; TS_11 20261213_113755. Pending final results. TC10-12 total-order comparison can be affected by concurrent TS11 setup; if it fails from concurrent new orders, verify old order snapshots or rerun alone. Retain all failure records.

## Interrupted first execution and retest
- TS10 20261213_113751 terminated 12:35:42 ICT: 5 PASS (01,04,06,07,08), 3 FAIL (02,03,05), 09 incomplete, 10–12 not run. Failures were navigation/search element errors after coupon operations.
- TS11 20261213_113755 terminated at same time: 0 PASS, 3 FAIL (01 receipt list missing after setup, 02 inventory table not visible, 03 order status shipping instead of completed), 04 incomplete, 05–06 not run. No target review assertions reached in those failures.
- Website/gateway health HTTP 200 after interruption. New Katalon MarketingChecks extends OrderChecks with longer conditional UI waits, read-only navigation retry and persisted order status verification. CouponChecks clears search on same route rather than repeated navigation, verifies data after reload, checks modal closed. ReviewChecks waits longer, verifies public reply using actual markup. Original reports retained. Retest seven remaining coupon cases in TS_10_Coupons_Retest, execution 20261213_123941. TS11 to be executed separately to avoid concurrent browser load. New regression tests still not confirmed because previous MSBuild timed out.

## Coupon retest and sidebar overlap fix
- TS10 retest 20261213_123941: 6/7 PASS (02,03,05,09,10,12). TC10-11 ERROR due to CSS-uppercase text 'TẠM DỪNG' compared case-sensitively with 'Tạm dừng', before customer checkout assertion. Consolidated 11/12 PASS.
- User reported modal clipped behind sidebar. Root cause: main-content stacking context z-index 1 vs sidebar 1000, and conflicting global .modal max-width/transform/overflow rules. Commits eb18ac4, 1ab3738, 8ffc97d, 0052e9b: portal Coupon/Review dialog to admin-wrapper, reset overlay styles, responsive single scrolling body and fixed header/footer. Windows pull and frontend build PASS. Scope limited to these two page dialogs; other admin modals not verified.
- CouponChecks fixes case-insensitive label check (still checks paused class and actual checkout rejection) and adds browser geometry/elementFromPoint checks for 1024x900 and 480x850 windows. TC10-11 retest 20261213_125617 running. TS11 awaits sequential rerun. New backend regression tests still unverified.

## TS10 final targeted acceptance
- TC10-11 20261213_125617: 1/1 PASS, completed 12:59:12 ICT. Includes modal viewport and hit-test assertions at 1024x900 and 480x850 window sizes, paused coupon status, checkout rejection, and QA cleanup. Consolidated TS10: 12/12 PASS. Original failures retained; not a new full-suite run after modal fix.
- TS11 full sequential retest 20261213_130137 started at 13:01:37 ICT. No final result yet.
