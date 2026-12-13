# Client Dashboard Phase 3 Redesign Report

## Scope
- Refined `client-frontend/` into a more professional passenger-portal Home/dashboard experience (Liquid Glass + restrained blue).
- Preserved approved intro train animation (right-to-left, exit-before-reveal), reduced-motion handling, and existing glass foundation.
- Updated server-dashboard planning docs to absorb Workload Generator/Client Statistics (client no longer owns them).
- No backend/DB/Ubuntu/API implementation/simulation-engine changes.

## Files changed
- `client-frontend/src/App.tsx`
- `client-frontend/src/components/dashboard/Dashboard.tsx`
- `client-frontend/src/components/dashboard/Dashboard.css`
- `client-frontend/src/components/dashboard/LocomotiveHero.tsx` (new)
- `client-frontend/src/components/dashboard/timetableData.ts` (new)
- `documentation/04-frontend-planning/SERVER_DASHBOARD_PLAN.md` (planning update)
- `documentation/03-ui-ux-design/SERVER_DASHBOARD_UI_UX_SPEC.md` (planning update)
- `documentation/07-reports/CLIENT_DASHBOARD_PHASE3_REDESIGN_REPORT.md` (this report)

## Implemented

### 1) Top-right header controls (functional UI states)
- **Notification bell:** unread indicator + glass popover; includes clearly labeled preview notifications/empty-style demo messages (no fake live alerts).
- **My Account:** profile icon + dropdown (Profile, My Bookings, Account Details, Sign Out). Non-authenticated preview state; actions show honest preview notices or navigate to My Bookings.
- **Preferences:** panel with Appearance, Language, Notification Preferences, Accessibility, Display Preferences (local preview controls). Reduced-motion detection reflected.

### 2) Sidebar movable drawer
- Hamburger toggle in top-left header.
- Desktop: expanded/collapsible compact rail (smooth transition).
- Mobile: overlay drawer + backdrop; closes on nav selection, backdrop click, Escape.
- Active-page indication preserved; keyboard-focusable controls.
- Navigation updated to: Home, Train Search, Seat Availability, Booking, PNR Enquiry, Refund, My Bookings, Help & Support, About RAILCORE.
- Removed client nav items/routes: Workload Generator, Client Statistics (no dead links).

### 3) Professional booking terminology
- Renamed customer-facing labels: Booking Simulation -> Booking, Book Tickets actions, Refund Simulation -> Refund.
- Footer/About disclosure added: "Academic demonstration environment. No real railway booking, ticket issuance or payment is performed."
- No claim of official Indian Railways/IRCTC service.

### 4) Home train search (primary)
- Structured glass form with balanced fields: From station, To station, Journey date, Travel class, Quota, Passenger count.
- Passenger preference: General, Senior Citizen, Divyangjan/Persons with Disabilities, Ladies, Student (where applicable).
- Pass/concession: separate selection field only (no eligibility/discount rules invented).
- Accessibility requests (optional): wheelchair assistance, accessible boarding, lower-berth preference request, other accessibility requirements (preferences only).
- Behaviors: station suggestions (datalist), swap-stations control, missing-field validation, prevents same source/destination, date min=today, clear Search Trains action, accessible labels/keyboard.

### 5) Diesel locomotive hero (Home)
- New dedicated `LocomotiveHero` SVG/CSS component (no large video, no new deps).
- Indian diesel-locomotive-inspired side view (WDP-4 style label), stationary on tracks at platform with canopy/lighting/background.
- Subtle animation only: headlight glow pulse, platform-light pulse, gentle exhaust drift. Locomotive does not move/drive away.
- `prefers-reduced-motion` disables hero animations (static fallback via same SVG).
- Intro train animation unchanged.

### 6) Indian Railway Time + timetable
- IST clock widget (Asia/Kolkata) with date/day, updates every second; clearly labeled as system clock.
- Timetable section shows required columns (number, name, source, destination, departure, arrival, duration, running days).
- Data integrity: uses clearly labeled **illustrative preview records** only; no live status, no fabricated real/current schedule claims. Data separated in `timetableData.ts` for future verified API/backend integration.

### 7) Workload Generator / Client Statistics transfer (planning)
- Removed from client frontend navigation/UI.
- Added to server-dashboard planning: Workload Generator/Control (normal/peak profiles, rate/count/duration/seed/targets, data-locality controls proposal) and Client Statistics (aggregated + per-client stats, filters). Server-side only; no backend/simulation implementation.

## Verification
- `npx tsc --noEmit` (client-frontend): **PASS**
- `npm run build` (client-frontend): **PASS**
- Manual/code checks: route set has no workload/stats; drawer closes on mobile nav/Escape/backdrop; search validates required/same-station/date/passengers; swap works; IST uses `Asia/Kolkata`; timetable/notifications labeled preview; no backend connection claims.
- Not run: live browser visual QA/responsive screenshot pass (terminal environment). Recommended: `npm run dev` and verify mobile drawer, popovers, hero animation, reduced-motion, and no horizontal overflow.

## Awaiting backend/integration (intentionally not implemented)
- Real authentication/profile/account/bookings data.
- Real notifications.
- Real train search/availability/PNR/refund/booking processing.
- Verified live timetable/running-status data source.
- Server-dashboard workload/statistics backend endpoints and simulation engine.
- Persistence/database and payment/ticket issuance (out of scope; not implied).
