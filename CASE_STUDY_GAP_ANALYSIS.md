# BookNest Case Study Coverage Audit

This audit compares `Ecommerce App Case Study - Java (1).pdf` requirements against the current codebase.

## Implemented (Backend APIs present)

- Auth: register, login, refresh, profile update, password change, suspend/activate users.
- Books: catalog search/filter, featured/new arrivals, CRUD, stock/rating update.
- Cart: add/remove/update items, clear cart, total, admin list.
- Wishlist: get/add/remove/clear, admin list.
- Orders: place order, status updates, cancel, address CRUD, analytics.
- Wallet: create, add/deduct money, statements, admin list.
- Reviews: add/edit/delete, list by book/user, summary.
- Notifications: send, unread/read-all, summary, admin list.
- API Gateway + Eureka routing are configured.

## Partially Implemented / Needs Work

- Role enforcement is not consistently validated across all admin endpoints.
- OAuth provider support in case study mentions GitHub, while frontend currently has a Google login trigger.
- Deployment builds can fail in Docker on unstable network dependency downloads.

## Missing vs Case Study

- Complete website-controller layer (Spring MVC + Thymeleaf) described in the case study is not present.
- Invoice download functionality is not implemented.
- User account management endpoints do not include delete/suspend flows from a dedicated admin-user module beyond auth.
- Notification center badge/read state UI is not implemented in frontend.
- Full frontend modules (books/cart/wishlist/orders/wallet/reviews/admin dashboards) are missing or minimal.
- Review moderation workflow (approve/remove inappropriate content) is not fully represented as separate moderation states.
- Payment gateway integration extension (Razorpay/Stripe) is not implemented (wallet-only flow exists).
- CI/CD pipeline files (GitHub Actions/Jenkins) are not yet added.

## Registration Failure Root Cause (Current Project)

- Frontend had no actual email/password registration UI wired to backend auth API.
- Project now includes a proper register/login frontend flow connected to `/api/v1/auth/register` and `/api/v1/auth/login`.

