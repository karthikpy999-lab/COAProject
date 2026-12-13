# Client Frontend — Implementation Plan (Refined, Phase 0.1)

## 1. Location / stack (planned)
- Path: `client-frontend/`
- Stack: React + TypeScript + Vite + Tailwind CSS + Lucide React + Recharts + Motion
- Dev on Windows laptops. No scaffold/code in this phase.

## 2. Design alignment (must follow)
- Follow `../03-ui-ux-design/DESIGN_TOKENS.md` and `../03-ui-ux-design/CLIENT_UI_UX_SPEC.md`.
- Primary accent: refined blue `#2F6FED` (not red). Neutrals: `#F5F6F8/#FFFFFF/#1C1F26`.
- Typography: Space Grotesk (display/headings), Inter (body/UI), IBM Plex Mono (technical data).
- Dot-matrix: selective wordmark/index accents only.
- Motion: 120-400ms, soft easing, `prefers-reduced-motion` support.

## 3. Proposed route map
| Route | Page | Purpose |
|---|---|---|
| `/` | Home Dashboard | KPI metric cards, recent simulated activity, quick actions |
| `/search` | Train Search | Simulated train search widget + results |
| `/availability` | Seat Availability | Simulated seat availability check |
| `/booking` | Booking | Passenger booking flow (demo) |
| `/pnr` | PNR Enquiry | PNR status lookup |
| `/refund` | Refund | Refund request/status view |
| `/bookings` | My Bookings | Saved/recent bookings (after integration) |
| `/help` | Help & Support | Passenger help and FAQs |
| `/about` | About RAILCORE | Project/about and disclosure |

## 4. Component structure (proposed)
```text
src/
  app/ (router, layout, providers)
  components/
    ui/ (Button, Card, MetricCard, Input, Select, SearchField, Table, Modal, Toast, Badge, Skeleton, StatusDot)
    layout/ (AppShell, SidebarRail, TopBar, MobileNav)
    charts/ (LineChart, BarChart, ChartCard)
  features/
    dashboard/ search/ availability/ booking/ pnr/ refund/ bookings/ help/ about/
  services/ (api-client, endpoints)
  types/ (dto, domain)
  styles/ (tokens.css, tailwind-theme-map)
  lib/ (formatters, validators, motion)
```

## 5. UI implementation guidelines (for Phase 1)
- **Tokens first:** define CSS variables/Tailwind theme from `DESIGN_TOKENS.md` before building pages.
- **Primitives second:** Button/Input/Card/Badge/Table/Modal/Toast must match spec states.
- **Cards:** 12px radius, 1px border, shadow-1 rest / shadow-2 hover, 24px padding.
- **Forms:** 44px controls, visible labels, helper/error text, focus ring.
- **Charts:** Recharts with token colors, labeled axes, empty/loading states.
- **Data:** mono for PNR/IDs/metrics; Space Grotesk for KPI values.
- **No fake backend:** when disconnected, show "Backend not connected / simulated UI preview" state; never fabricate live results.

## 6. State/data strategy
- Server state: TanStack Query (proposal) or small fetch wrapper; cache/invalidate by endpoint.
- Local UI state: React state/useReducer for forms and UI controls.
- Forms: controlled inputs; schema validation (zod proposal) at submit.
- API base URL: `VITE_API_BASE_URL`.

## 7. Motion implementation (Phase 1)
- Use Motion (Framer Motion API) for page/card/modal/toast transitions.
- Durations/easing per tokens (120/160/220/280/320/400ms).
- Hover: color 120ms; card lift 2px at 220ms.
- Page enter: opacity 0->1 + y 8->0 (320ms); exit opacity only (200ms).
- Respect `prefers-reduced-motion`: disable transforms/staggers, keep opacity/minimal feedback.

## 8. Accessibility & quality checklist
- Keyboard navigation, visible focus, semantic labels/landmarks.
- Color contrast AA; status not color-only.
- Modal focus trap + Esc; toast aria-live.
- Responsive: mobile <640, tablet 640–1024, desktop >1024.
- Test states: loading, empty, error, disconnected, populated.

## 9. Phase 1 build order (after review)
1. Scaffold Vite React TS project.
2. Install Tailwind/Lucide/Recharts/Motion (when approved).
3. Implement token map (CSS vars + Tailwind config).
4. Build AppShell + nav.
5. Build UI primitives (Button/Input/Card/MetricCard/Table/Modal/Toast/Badge).
6. Build pages with labeled simulated placeholder states.
7. Add typed API client layer (feature-flagged/offline-safe).
8. Accessibility/responsive/reduced-motion pass.
