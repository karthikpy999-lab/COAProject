# Home Background Image Refinement Report

## Scope
Visual refinement only. Replaced the Home page ambient background with a wide Indian railway photograph while preserving the approved RAILCORE layout, glass UI, typography, drawer/header/search/form behavior, locomotive hero component, and intro animation. No backend, database, or server-dashboard implementation changes.

## Backups (created before edits)
- `client-frontend/.backups/20261207-211500-bg/client-frontend_src_components_dashboard_Dashboard.tsx`
- `client-frontend/.backups/20261207-211500-bg/client-frontend_src_components_dashboard_Dashboard.css`
- `client-frontend/.backups/20261207-211500-bg/client-frontend_src_styles_index.css`

## Files modified / added
- `client-frontend/src/components/dashboard/Dashboard.tsx` (ambient markup: photo + light overlay + subtle grid; removed previous blue orb layers)
- `client-frontend/src/components/dashboard/Dashboard.css` (photo background, light readability overlay, responsive positioning)
- `client-frontend/public/home-rail-bg.jpg` (new static image asset)

## Background image source
- Source: Wikimedia Commons file page — `Vande_Bharat_Express_around_Mumbai.jpg`
- Download URL used: `https://commons.wikimedia.org/wiki/Special:FilePath/Vande_Bharat_Express_around_Mumbai.jpg?width=1600`
- File page: `https://commons.wikimedia.org/wiki/File:Vande_Bharat_Express_around_Mumbai.jpg`
- Rationale: recognizable Indian passenger train (Vande Bharat) in a real railway environment; wide composition suitable for a hero/background treatment.
- Note: The image was downloaded as a local static demo asset. Before public distribution, confirm and retain the file's Wikimedia Commons license/attribution requirements.

## Implementation
- Replaced the previous pale blue ambient orbs with a fixed full-viewport photo layer (`/home-rail-bg.jpg`) behind all dashboard content.
- Added a subtle light translucent overlay (soft white linear gradients) to maintain text readability and keep the glass UI clear; no heavy dark overlay.
- Kept existing Liquid Glass panels/search/sidebar/header/buttons/typography/interactions unchanged.
- Kept the existing locomotive hero component unchanged (no layout redesign). The photo is positioned/cropped so the main content remains the focus; no intro animation changes.

## Responsive behavior
- Desktop: `background-size: cover; background-position: 62% 58%`; light left-weighted overlay preserves readability under nav/search/content.
- Tablet (<=980px): position `68% 55%`; overlay becomes slightly more uniform/light for readability.
- Mobile (<=640px): position `72% 50%`; stronger light overlay to keep search/header text readable over the image.

## Verification
- `npx tsc --noEmit` (client-frontend): PASS
- `npm run build` (client-frontend): PASS
- Intro animation not modified.
- No backend/database/server-dashboard files modified.

## Remaining limitation
- Live browser visual QA was not run in this terminal environment. Recommended: `npm run dev` and confirm photo crop/readability at desktop, tablet, and mobile widths, especially behind the search panel.
