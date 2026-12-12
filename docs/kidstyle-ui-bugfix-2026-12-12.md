# KidStyle — UI bug fixes and retest (2026-12-12)

Source commit: 04501b7dc28696ecf13a58cb1c8b9f212176b8a7. Windows pull succeeded.
- BUG-001 search mobile width 499 at 375 viewport: fixed grid sizing/stacked filter; retest 375/375, also 768 and 1280 no overflow.
- BUG-002 search fallback size S–XXL: changed to 56–160; verified rendered options (real product facets not tested).
- BUG-003 register link: header routes /register, legacy /login?tab=register honored; both retested with create-account form.
- BUG-004/005 terms/privacy: public informational pages rendered and responsive, cross-link tested. Content is draft for QA; no production legal approval.
- BUG-006 unknown URL renders 404 UI; client-side fallback, not an HTTP status guarantee.
- BUG-007 footer placeholder links removed/replaced; actual clicks footer→terms, footer→contact and terms→privacy verified. Unverified social/app/contact destinations removed. Footer newsletter now calls existing API instead of fake success, with consent; home consent associated with its form. No subscription submitted during retest, so persistence remains unverified.
- BUG-008 translated homepage headings and lookbook navigation/title, verified text. Not a full language audit.
- First retest blocked by stopped local server. Restart with previously approved launcher passed: Backend build 0 errors/46 warnings, frontend TypeScript/Vite build passed with large chunk warning, gateway health/products and FE root HTTP 200.
- 8 browser route checks passed: search, legacy registration URL, register, terms, privacy, unknown route, home, lookbook. No overflow at 375/768/1280 for these checks. No console/page errors or HTTP errors in captured network records; audit capped at 100 records, dropped records remain.
- An immediate navigation assertion and one browser-controller click timed out; repeated terms-to-privacy check with wait passed.
- No database reset or new seed; no account, product or order workflows tested. Existing dependency warnings, full redesign, real product sizing/filters, newsletter write test and remaining UI/regression tests pending.
- Managed local dev server running after startup, default session lifetime 1 hour.
