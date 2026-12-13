# Design Tokens — Client (Refined, Phase 0.1)

> Planned specification only. No frontend code/CSS implementation in this phase. Server dashboard tokens remain defined separately and unchanged in `SERVER_DASHBOARD_UI_UX_SPEC.md` / prior section context.

## 1. Design decisions (why)
- **Blue primary (replaces red):** Red reads as error/urgency and was visually loud for a premium tool. A refined blue (`#2F6FED` / `#1E5CE6`) signals trust, clarity, and action (Apple-like restraint) while keeping the interface calm.
- **Neutral premium base:** Warm-cool neutrals (`#F5F6F8` / white / graphite) create a clean product surface and let data/widgets stand out.
- **Nothing-inspired restraint:** generous spacing, crisp type, mono technical data, and selective dot-matrix accents give a distinctive futuristic identity without clutter.
- **Apple-inspired polish:** soft surfaces, subtle borders/shadows, high legibility, and eased motion make interactions feel deliberate and premium.
- **Semantic colors are muted, not neon:** status is readable at small sizes and passes contrast on light surfaces.

## 2. Shared foundations
- **Spacing (8px grid):** 4, 8, 12, 16, 24, 32, 40, 48, 64, 80. (4px only for icon/label micro-alignment.)
- **Radius:** `xs 6px` (chips), `sm 8px` (inputs/buttons), `md 12px` (cards), `lg 16px` (modals/panels), `pill 999px`.
- **Border:** 1px default (`c.border`); 1.5px for focus/active emphasis where needed.
- **Shadow (subtle, Apple-like):** `shadow-0: none`; `shadow-1: 0 1px 2px rgba(17,24,39,0.04), 0 2px 6px rgba(17,24,39,0.03)` (resting card); `shadow-2: 0 8px 24px rgba(17,24,39,0.08), 0 2px 6px rgba(17,24,39,0.04)` (hover/floating); `shadow-focus: 0 0 0 3px rgba(47,111,237,0.24)`.
- **Accessibility:** WCAG AA contrast minimum for text/controls; visible focus ring; keyboard operable; `prefers-reduced-motion` respected.

## 3. Client colour palette (light default)

### Core neutrals & surfaces
| Token | Hex | Usage | Decision |
|---|---|---|---|
| `c.bg` | `#F5F6F8` | App background | Soft cool-neutral; premium, not sterile white |
| `c.bgSubtle` | `#EEF1F5` | Page section tint / sidebar backdrop | Gentle depth separation |
| `c.surface` | `#FFFFFF` | Primary cards, inputs, modals | Clean canvas (Apple-like) |
| `c.surface2` | `#F8F9FB` | Secondary surface, table header, hover fill | Quiet hierarchy |
| `c.surface3` | `#F1F3F6` | Pressed/selected surface | Tactile feedback |
| `c.border` | `#DCE2EA` | Default borders/dividers | Soft, low-contrast structure |
| `c.borderStrong` | `#BFC9D6` | Input hover/active border | Clear affordance |

### Typography / icon colours
| Token | Hex | Usage |
|---|---|---|
| `c.text` | `#1C1F26` | Primary text (charcoal, not pure black) |
| `c.textMuted` | `#5F6773` | Secondary/supporting text |
| `c.textSubtle` | `#7B8491` | Captions/meta/placeholders (AA on white for large/meta use; pair with muted for body) |
| `c.textInverse` | `#FFFFFF` | Text on primary/dark chips |
| `c.icon` | `#3A404A` | Default icons |
| `c.iconMuted` | `#6B7280` | Secondary icons |

### Primary accent (refined blue)
| Token | Hex | Usage |
|---|---|---|
| `c.accent` | `#2F6FED` | Primary actions, active nav, links, key focus |
| `c.accentHover` | `#1E5CE6` | Primary hover/pressed |
| `c.accentSoft` | `#EAF2FF` | Accent tint backgrounds, selected row/chip |
| `c.accentLine` | `#B9D1FA` | Accent borders/focus-adjacent lines |

### Semantic colours
| Token | Hex | Usage |
|---|---|---|
| `c.success` | `#2E9B6A` | Success state/icon |
| `c.successSoft` | `#EAF7F1` | Success background |
| `c.warning` | `#D89A2B` | Warning state/icon |
| `c.warningSoft` | `#FBF5E6` | Warning background |
| `c.danger` | `#E24A4A` | Error/danger state/icon |
| `c.dangerSoft` | `#FDECEC` | Error background |
| `c.info` | `#4A84D8` | Informational state |
| `c.infoSoft` | `#EDF4FD` | Info background |

### Data visualization (restrained)
| Token | Hex | Usage |
|---|---|---|
| `c.chart1` | `#2F6FED` | Primary series |
| `c.chart2` | `#7AA7F7` | Secondary series |
| `c.chart3` | `#1C1F26` | Contrast series (sparingly) |
| `c.chart4` | `#2E9B6A` | Positive/throughput |
| `c.chart5` | `#D89A2B` | Warning/latency |
| `c.grid` | `#E6EAF0` | Chart gridlines |
| `c.axis` | `#7B8491` | Axis labels |

### Dark mode (optional, reserved; not default)
| Token | Hex | Usage |
|---|---|---|
| `c.bg.dark` | `#111318` | Background |
| `c.surface.dark` | `#181C22` | Surface |
| `c.border.dark` | `#2A3038` | Border |
| `c.text.dark` | `#F3F5F7` | Text |
| `c.accent.dark` | `#5A93F5` | Accent on dark (lighter for contrast) |

## 4. Typography scale

### Font families
- **Primary UI:** `Inter` — highly legible UI/body, neutral.
- **Display/Headings:** `Space Grotesk` — distinctive geometric character for a futuristic Nothing-inspired feel (used for headings/hero numbers only).
- **Technical/Data:** `IBM Plex Mono` — clear numeric/ID/metric rendering; supports technical credibility.
- **Fallbacks:** `Inter, system-ui, -apple-system, Segoe UI, sans-serif`; `Space Grotesk, Inter, system-ui, sans-serif`; `IBM Plex Mono, ui-monospace, SFMono-Regular, Consolas, monospace`.

### Type scale
| Role | Font | Weight | Size / Line | Tracking | Use |
|---|---|---:|---:|---:|---|
| Display | Space Grotesk | 600 | 48 / 52 | -0.02em | Hero metric / landing moment (sparingly) |
| H1 Page heading | Space Grotesk | 600 | 32 / 40 | -0.01em | Page title |
| H2 Section heading | Space Grotesk | 600 | 24 / 32 | -0.01em | Section/panel title |
| H3 Card heading | Space Grotesk | 500 | 18 / 26 | 0 | Card/widget title |
| Body | Inter | 400 | 15 / 24 | 0 | Default content |
| Body Small / Secondary | Inter | 400 | 13 / 20 | 0 | Supporting text, helper copy |
| Label | Inter | 500 | 12 / 16 | 0.01em | Form labels, UI labels |
| Caption / Meta | Inter | 500 | 11 / 16 | 0.03em | Timestamps, metadata, badges |
| Overline (micro) | IBM Plex Mono / Inter | 500 | 10 / 14 | 0.08em | Dot-matrix-adjacent index/section tag (selective) |
| Numeric / Technical | IBM Plex Mono | 500 | 13 / 20 | 0 | PNR, IDs, metrics, addresses, bits |
| Metric Value | Space Grotesk | 600 | 28 / 32 | -0.01em | Card KPI number |

**Typography rules:** max ~65–75 chars for body line length; no all-caps for long text; use weight/size for hierarchy before color; minimum 12px for interactive/readable UI (11px meta only).

## 5. Dot-matrix detail (selective, Nothing-inspired)
- Use only for: product wordmark accent (`RAILCORE`), small section indices (`01`, `02`), or a tiny module tag.
- Implementation concept (later): dotted/grid glyph treatment or SVG wordmark accent; never applied to paragraphs, form labels, or data tables.
- Colour: `c.text` or `c.textSubtle` at low visual weight; never accent blue for large dotted fills.

## 6. Spacing & layout tokens
| Token | Value | Usage |
|---|---:|---|
| `space-1` | 4px | icon gap/micro |
| `space-2` | 8px | tight |
| `space-3` | 12px | compact |
| `space-4` | 16px | default inner |
| `space-5` | 24px | card padding/section gap |
| `space-6` | 32px | block gap |
| `space-7` | 40px | page section |
| `space-8` | 48px | major section |
| `space-9` | 64px | hero/large break |

Layout: content max width 1280px; 12-col grid desktop, 8-col tablet, 4-col mobile; page gutter 24px desktop / 16px mobile.

## 7. Motion tokens
| Token | Value | Use |
|---|---|---|
| `motion.micro` | 120ms `cubic-bezier(0.2,0.8,0.2,1)` | color/opacity hover |
| `motion.fast` | 160ms `cubic-bezier(0.2,0.8,0.2,1)` | button press, icon, toggle |
| `motion.base` | 220ms `cubic-bezier(0.2,0.8,0.2,1)` | inputs, dropdowns, chips |
| `motion.panel` | 280ms `cubic-bezier(0.16,1,0.3,1)` | cards, modals, drawers, toasts |
| `motion.page` | 320ms `cubic-bezier(0.16,1,0.3,1)` | page enter/exit |
| `motion.chart` | 400ms `cubic-bezier(0.2,0.8,0.2,1)` | chart draw/update |
| `motion.stagger` | 40ms | list/card stagger (max 6 items) |

**Easing rationale:** `cubic-bezier(0.2,0.8,0.2,1)` gives quick response and soft settle (Apple-like). `0.16,1,0.3,1` used for larger surfaces for a smooth, premium glide.

## 8. Iconography
- Lucide React icons, stroke 1.5px, sizes 16/20/24.
- Icon color follows text tokens; active uses `c.accent`.
- Always pair status icons with text labels.

## 9. Server dashboard note
Server dashboard keeps its own dark engineering tokens (dark navy/black, amber/teal). Do not apply client light-blue palette to dashboard. See `SERVER_DASHBOARD_UI_UX_SPEC.md`.
