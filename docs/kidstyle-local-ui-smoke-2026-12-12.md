# KidStyle local UI smoke test — 2026-12-12

## Environment
Windows MCP workspace kidstyle; XAMPP MariaDB 10.4.32; database kidstyle (51 tables). Local Vite 5173; gateway 5155; auth 5053; admin 5089; customer 5265. No data reset or seed changes performed.

## Startup
- Initial launch at 6a5d438: backend and frontend build passed, all four backend ports listened, readiness failed with HTTP 404.
- Fix 83aea33: gateway health branch precedes terminal Ocelot middleware. f57d7ad adds readiness URL logging.
- Retest f57d7ad: backend build PASS (46 warnings, 0 errors); frontend build PASS (large chunk warning); GET /health, /api/products through gateway, and frontend / all HTTP 200.
- Managed local session running at end of smoke test (default max lifetime 3600000 ms).

## UI findings and retest
- Home overflow at viewport 375px: document width 408px. Fix 8527ed8 (newsletter/grid sizing). Retest document width 375px.
- Catalog overflow at viewport 375px: document width 509px. Fix 0b067b9 (toolbar wrap/grid). Retest document width 375px.
- Customer and admin login legacy branding: fixes 6759f21, 24e7c95; verified KidStyle text.
- /register blank because route missing: fixes edcd546 and ad3605d; retest displays create-account form.
- Catalog adult fallback sizes and stale storefront labels: fixes ab3f003, 9d41f92, f12e067, 6bdeac2; retest verifies size 160 and updated new-in/sale/lookbook text.
- Browser smoke routes: /, /kids, /products?category=Áo bé trai, /women (child catalog redirect), /men (child catalog redirect), /login, /register, /admin (login gate), /cart, /new-in, /sale, /bestseller, /collections, /lookbook. Rendered content checked; responsive measurements 375/768/1280 without horizontal overflow after relevant fixes. /women tested before catalog fix and shares same target component, no dedicated post-fix /women run.
- Click from desktop header to /kids and h1 assertion passed.
- Captured console/page errors: 0 on successful smoke runs. Network audit records at most 100 requests per run; records were dropped due to cap, so absence of captured errors is not proof all API endpoints succeeded.
- Edge launch failed; Chrome fallback worked.
- Final UI source commit 6bdeac2 was pulled; Vite dev server reflected fixes. Production build after these UI hot fixes has not been rerun.

## Remaining
No products or accounts seeded, so product detail, filter correctness on real products, successful login, registration submission, admin CRUD, checkout and order flows remain untested. Content is still a transitional design (placeholder graphics and empty catalog); full redesign, real child apparel size/variant data and broader regression are pending. Dependency vulnerabilities and large frontend bundle remain. This is a smoke-test pass, not full system acceptance.
