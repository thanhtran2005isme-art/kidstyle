# KidStyle — auth and route audit (2026-12-12)

Environment: Windows MCP, Chrome, http://localhost:5173, local stack running. This is an unauthenticated audit, not authenticated end-to-end acceptance.

## Observations
- Registration form rendered; attempt to enter and submit newly generated QA credentials was blocked by the tool safety checks before execution. No successful account creation verified. No valid admin/staff/customer credentials or authenticated session verified.
- Customer route protection: PASS 5/5 (/checkout, /orders, /wishlist, /account, /address), each navigated and verified visible customer login input.
- Admin route protection: PASS 33/33. Each navigated and verified visible admin login heading: /admin, dashboard, products, products/add, products/edit/999999, orders, customers, chat, categories, collections, attributes, inventory, inventory/history, inventory/alerts, suppliers, stock-receipts, stock-receipts/new, stock-receipts/999999, coupons, promotions, flash-sales, reviews, reports, homepage, banners, pages, menus, lookbook, profile, shipping, staff, roles, settings.
- Admin login submit displayed "Email hoặc mật khẩu không đúng"; actual submitted credentials were not verified. Console recorded two HTTP 401 responses; exact URLs not captured. Do not count this as a controlled wrong-password test.
- Registration empty-form validation initially did not show expected notification. Source inspection found react-hot-toast used throughout application but no mounted Toaster in App/main.
- Fix e916436: mount one global Toaster in main.tsx. Pulled to Windows. Fresh Chrome retests PASS: empty /login and /register forms both show "Vui lòng nhập đầy đủ thông tin"; no captured Console/page errors during these retests.
- Production build after toast change not rerun. No database seed or reset performed during this audit.

## Blocked
Authenticated user/admin/staff login, valid/invalid credential matrix, role-based authorization after login, logout, registration persistence, OTP/reset, admin CRUD and customer purchase/order/checkout remain unverified. Need legitimate test accounts and authenticated sessions before acceptance.
