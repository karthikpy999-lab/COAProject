# Client Frontend — UI/UX Specification (Refined, Phase 0.1)

## 1. Design direction
**Nothing-inspired minimal widgets/typography + Apple-inspired colour, polish, and motion.**

- Minimal, futuristic, premium, calm. Feels like a considered software product.
- Strong grid, generous whitespace, precise alignment, clear hierarchy.
- Distinctive but restrained: Space Grotesk headings, Inter body, IBM Plex Mono for technical data, dot-matrix used only for tiny brand/index accents.
- No copy of Nothing/Apple logos or proprietary assets.
- Every screen must read as a **rail-ticketing simulation tool** (not a real IRCTC clone).

### Major design decisions
| Decision | Rationale |
|---|---|
| Replace red accent with refined blue (`#2F6FED`) | Red implied danger/urgency; blue is calm, trustworthy, and premium for primary actions |
| Warm-cool neutral surfaces (`#F5F6F8`, `#FFFFFF`) | Premium product feel, reduces eye strain, lets content/data lead |
| Charcoal text (`#1C1F26`) instead of pure black | Softer contrast, more refined |
| Space Grotesk for headings only | Adds futuristic character without harming body readability |
| IBM Plex Mono for IDs/metrics | Technical clarity; reinforces COA/simulation context |
| Dot-matrix selective only | Keeps Nothing-inspired identity but avoids visual noise |
| Subtle shadows + 1px borders | Apple-like depth without heavy material effects |
| Motion 120–400ms with soft easing | Responsive but calm; reduced-motion supported |

## 2. Information architecture / navigation
Primary nav (left rail on desktop, collapsible; drawer/bottom on mobile):
- Home Dashboard
- Train Search
- Seat Availability
- Booking
- PNR Enquiry
- Refund
- My Bookings
- Request History
- Help & Support / About RAILCORE

Global elements: `RAILCORE / CLIENT` wordmark (small dot-matrix accent allowed on wordmark only), `SIMULATED` environment badge, current client ID, backend connection status (placeholder until integration), user/settings affordance.

## 3. Visual system
- Tokens: see `DESIGN_TOKENS.md` (source of truth).
- Background `#F5F6F8`, cards `#FFFFFF`, borders `#DCE2EA`, primary text `#1C1F26`.
- Accent blue used only for primary actions, active nav indicator, focus, selected state, key links.
- Icons: Lucide React, 1.5px stroke, 16/20/24px.
- No decorative gradients; no noisy textures. Depth comes from spacing, border, and subtle shadow.

## 4. Widget / component specifications

### 4.1 Metric cards
- **Use:** Home/Stats KPIs (simulated requests, cache hit rate, active scenario, backend status).
- **Structure:** overline label (Caption/Meta) + metric value (Space Grotesk 28/32, mono optional for numbers) + delta/context (Body Small) + optional tiny sparkline/icon.
- **Style:** surface `#FFFFFF`, border `#DCE2EA`, radius 12px, padding 24px, shadow-1 at rest.
- **States:** hover lifts to shadow-2 and `translateY(-2px)` (220ms); active returns to rest; loading shows skeleton value block.
- **Rules:** one primary metric per card; label always visible; value uses `c.text`; positive/negative delta uses semantic color + icon + text (not color alone).

### 4.2 Search widget
- **Use:** Train Search / PNR / History filters.
- **Structure:** input (left search icon) + optional filter chips/dropdowns + primary "Search" button.
- **Style:** input height 44px, radius 8px, surface white, border `#DCE2EA`; on focus border `#2F6FED` + focus shadow.
- **Behaviour:** submit on Enter/button; clear action appears when value present; loading shows spinner in button.
- **Validation:** inline helper/error below field; error border `#E24A4A` with message.

### 4.3 Booking cards
- **Use:** Train/seat option results and booking summary.
- **Structure:** train/name + route/time meta + class/seat info + fare (mono) + status badge + action (`Select`/`Book simulation`).
- **Style:** card radius 12px, padding 20–24px, border `#DCE2EA`; selected state uses `c.accentSoft` background + `c.accentLine` border.
- **States:** hover shadow-2; disabled action greyed with explanation; "Simulated" badge visible.
- **Rule:** show fare breakdown entry point but never imply real payment.

### 4.4 Input fields
- **Sizes:** 44px default height, 40px compact.
- **Structure:** label (Label 12/16, 500) above; field; helper/error caption below.
- **States:** default `#DCE2EA` border; hover `#BFC9D6`; focus `#2F6FED` + `shadow-focus`; error `#E24A4A`; disabled `#F1F3F6` bg + muted text.
- **Content:** placeholder `c.textSubtle`; user value `c.text`; mono for PNR/IDs/numeric technical inputs where appropriate.
- **Accessibility:** label `for`/`id`, error `aria-describedby`, required indicator.

### 4.5 Buttons
| Variant | Use | Default | Hover | Active | Disabled |
|---|---|---|---|---|---|
| Primary | main action | bg `#2F6FED`, text white | `#1E5CE6`, slight lift | pressed, no lift | bg `#DCE2EA`, text `#7B8491` |
| Secondary | secondary action | white bg, `#DCE2EA` border, text `#1C1F26` | `#F8F9FB` bg | `#F1F3F6` | muted |
| Ghost | tertiary | transparent, text `#2F6FED`/charcoal | `#F1F3F6` bg | pressed | muted |
| Danger (rare) | destructive confirm | `#E24A4A` text/border or fill in dialog | darker red | pressed | muted |

- Height 40px (default), 44px hero; padding 16–20px; radius 8px; label Inter 14/500.
- Loading: keep width stable, replace label with spinner + "Processing..." when space allows.
- Focus: visible blue focus ring.

### 4.6 Navigation
- **Desktop left rail:** 248px expanded / 72px collapsed; white/subtle bg, right border.
- **Item:** 40px height, radius 8px, icon + label; default muted, hover `c.surface2`, active `c.accentSoft` bg + `c.accent` icon/text + 2px left indicator.
- **Mobile:** top bar + drawer (or bottom nav for top 5); drawer slides in 280ms.
- **Wordmark:** "RAILCORE" Space Grotesk 18/600, "CLIENT" caption muted; optional tiny dot-matrix index `01` near wordmark.

### 4.7 Charts
- **Library:** Recharts (planned). Style via tokens.
- **Types:** line (latency/hit ratio over time), bar (hit/miss comparison), donut only if needed (simple proportion).
- **Style:** white card container; grid `#E6EAF0`; axis `#7B8491`; series use `c.chart1-5`; tooltip white surface with border/shadow.
- **Behaviour:** animate on first render (400ms); update animates value change; no bounce.
- **Rules:** label axes/units; legend when >1 series; empty chart shows "No simulation data yet" state; reduced-motion disables draw animation.

### 4.8 Status indicators
- **Pattern:** 8px dot + label + optional soft background pill.
- **Mapping:** Simulated = blue/info neutral (`c.info`/`c.accent` soft), Connected/Success = `c.success`, Warning = `c.warning`, Error/Offline = `c.danger`, Idle = muted.
- **Rule:** never color-only; always include text.

### 4.9 Dialogs / modals
- **Use:** confirm run, invalid config details, booking/refund confirmation summary.
- **Structure:** title, body, actions (secondary + primary), close icon.
- **Style:** surface white, radius 16px, max width 560px (or 720px for data), shadow-2, backdrop `rgba(28,31,38,0.32)`.
- **Motion:** fade + scale 0.98->1 / slight upward settle, 280ms; exit reverse 200ms.
- **Behaviour:** focus trap, Esc closes (unless destructive confirm), click outside closes non-critical modals.

### 4.10 Notifications (toasts)
- **Placement:** top-right, stacked, 12px gap.
- **Style:** white surface, border, left accent bar by status, radius 12px, shadow-2.
- **Content:** icon + title + short message; optional action.
- **Timing:** auto-dismiss 4s (success/info), 6s (warning), persist until dismissed (error) unless trivial.
- **Motion:** slide/fade in 280ms; pause timer on hover/focus.

### 4.11 Tables
- **Use:** Request history, search results, stats.
- **Style:** header `c.surface2`, sticky; row hover `#F8F9FB`; 1px row dividers; IDs/PNR/numeric in mono.
- **Behaviour:** sortable columns where useful; pagination or "load more"; responsive collapses to stacked cards on mobile.
- **States:** skeleton rows loading; empty state; inline error/retry.

### 4.12 Loading / empty / error states
- **Loading:** skeleton blocks matching layout (preferred) or spinner for actions. No flashy loaders.
- **Empty:** icon + "No simulated requests yet" + clear next action.
- **Error:** plain message + retry; no stack trace; preserve user input.

## 5. Key screens (wireframe intent)
### Home Dashboard
- KPI metric cards row; "Recent simulated requests" table; quick actions (Run search, Generate workload).
- All data labeled simulated/placeholder until API integration.

### Train Search / Seat Availability
- Search widget (source, destination, date, class/quota as applicable simulation inputs).
- Results as booking cards/table with `Simulated` badge.

### Booking / PNR / Refund
- Structured form + result panel. Refund shows IEEE 754 single-precision breakdown (sign/exponent/mantissa, stored value, rounded result) labeled educational/simulated.

### My Bookings / Help / About
- Profile (read-heavy/write-heavy/mixed/burst), rate, duration, seed.
- Run action disabled/annotated when backend not connected.

### Request History / Timetable / Status
- Filterable table; charts for latency/hit ratio/throughput from API (when available).

## 6. Content & microcopy
- Always label "Simulated operation" / "Simulation data".
- Tooltips for COA terms (AMAT, TLB, DMA, cache hit).
- Plain language, no fake urgency.

## 7. Accessibility
- Semantic landmarks/headings/labels.
- AA contrast minimum.
- Visible focus ring (`#2F6FED` focus shadow).
- Keyboard operable; modal focus trap only.
- `prefers-reduced-motion` disables non-essential transforms/animations.
- Errors associated with inputs.

## 8. Responsive behavior
- Desktop >1024px: left rail + content (max 1280px).
- Tablet 640–1024px: collapsed rail, 2-col cards.
- Mobile <640px: top bar + drawer/bottom nav; stacked cards; tables become cards.
