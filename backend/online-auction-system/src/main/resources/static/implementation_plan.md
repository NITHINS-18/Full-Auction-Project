# Auction Platform Enhancement Plan

## Goal Description
Upgrade the existing auction web app to a premium, professional look and add post‑auction winner handling. When an auction ends, the system will:
- Determine the winning bidder.
- Mark the product as sold to the winner.
- Notify the winner via in‑app notification, email, and optionally SMS/voice call.
- Provide an admin view to manage notifications and product delivery.

## User Review Required
> [!IMPORTANT]
> The implementation introduces new dependencies (Spring Mail, optional Twilio) and requires configuration of SMTP credentials and/or Twilio API keys. Please confirm you have or can provide these details.

## Open Questions
> [!QUESTION]
> **Notification Preferences** – Which channels should be enabled?
> - Email only
> - Email + SMS
> - Email + SMS + Voice Call
>
> > (Recommended) Email is required; SMS/Call are optional.
>
> > Please provide SMTP server details (host, port, username, password) and, if SMS/Call are desired, Twilio Account SID, Auth Token, and a sender phone number.
>
> **Design Aesthetics** – Preferred primary color palette?
> - Dark teal with teal‑accent gradients (recommended for premium feel)
> - Vibrant purple‑blue gradient
> - Custom (specify HEX/HSL values)
>
> **Delivery Flow** – Should the product be automatically marked as shipped after winner notification, or should an admin manually confirm shipping?
> - Automatic shipping status update
> - Manual admin confirmation (recommended for control)

## Proposed Changes
---
### Backend (Spring Boot)
- **Winner Determination**: Add service `AuctionResultService` that runs after auction end (scheduled task or event listener) to compute the highest bid and update `Auction` entity with `winnerId` and `status = SOLD`.
- **Notification Service** `NotificationService` with methods:
  - `sendEmail(to, subject, body)` using Spring Mail (`JavaMailSender`).
  - `sendSms(to, message)` using Twilio (optional).
  - `makeCall(to, message)` using Twilio Voice (optional).
- **Controller Endpoints**:
  - `POST /api/auctions/{id}/finalize` – trigger winner processing (admin only).
  - `GET /api/auctions/{id}/winner` – return winner details for UI.
- **Entity Updates**:
  - Add fields `winnerId`, `status` (ENUM: ACTIVE, CLOSED, SOLD) to `Auction`.
- **Configuration**:
  - Add `application.yml` entries for `mail.smtp` and `twilio` (if enabled).
- **Scheduled Job**:
  - `@Scheduled(cron = "0 */5 * * * *")` runs every 5 minutes to finalize auctions that have passed end time.

---
### Frontend (React)
- **Design Refresh**:
  - Introduce a global CSS theme using CSS variables for colors, fonts (Google Font *Inter*), dark mode toggle.
  - Apply glassmorphism cards for auction listings (`backdrop-filter: blur(10px)`), gradient backgrounds, hover animations.
  - Add responsive layout, mobile‑first.
- **Winner UI**:
  - New page `/auction/:id/winner` showing winner info and product delivery status.
  - In‑app toast notification (`react-hot-toast`) when user becomes winner.
- **Notification Preferences** UI:
  - Settings page for users to add email and phone number, opt‑in for SMS/Call.
- **Admin Dashboard Enhancements**:
  - Section to view finalized auctions, resend notifications, mark as shipped.
- **API Integration**:
  - Call `/api/auctions/{id}/winner` after auction ends to fetch winner data.
  - Use WebSocket (`/topic/auction/{id}`) to push real‑time winner announcement to clients.

---
### DevOps / Build
- Update `frontend/package.json` scripts to include `npm run build` for production.
- Add Dockerfile changes to expose SMTP/Twilio env vars.

## Verification Plan
### Automated Tests
- Backend unit tests for `AuctionResultService` to verify winner selection logic.
- Integration test for `NotificationService` using mock SMTP server.
- Frontend Jest tests for winner page rendering and toast notification.

### Manual Verification
- Simulate an auction, place multiple bids, let it expire, and verify:
  1. Auction status changes to **SOLD**.
  2. Winner receives email (check inbox).
  3. (If enabled) SMS/Call received.
  4. UI shows winner banner and product delivery status.
  5. Admin can resend notifications and mark as shipped.

---
*This plan is ready for your review and approval.*
