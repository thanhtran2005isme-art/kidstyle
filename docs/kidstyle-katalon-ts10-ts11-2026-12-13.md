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
