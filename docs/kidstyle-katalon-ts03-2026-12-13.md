# KidStyle — TS03 Product management UI tests

Initial full execution 20261212_235302: 20 executed, 13 passed, 6 failed, 1 error. Report: C:\Users\Admin\Videos\KidStyle\Reports\20261212_235302\TS_03_Products\20261212_235303\JUnit_Report.xml.

Failed cases: 04 search reset; 05 missing child-category option; 06 status badge assertion (error); 12 missing duplicate SKU error; 16,17,19 product save did not return to catalog. All other cases passed including 20 deletion of QA-RUN-SP01. Read-only database check found the failed TC06 left one QA-TS03-DRAFT record and 12 original products.

Remediation: abe388b (correct original price on sale-product edit, remove false local create success and local duplicate check), 68e8848 (include subcategories in catalog filters), 8626932 (database uniqueness checks and catalog price validation, preserve stock on catalog edits). Katalon ProductChecks keyword updated to use actual clear button, assert status class, clean only the exact prior QA draft via UI, and wait for newly uploaded PNG. The server was expired; restarted using updated source, build successful, gateway and frontend HTTP 200. Full rerun still pending. These changes do not establish comprehensive API validation, concurrency safety, or inventory variant reconciliation. No additional PASS claimed yet.
