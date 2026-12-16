# Decisions · Design: screenshots, name, tokens and logo

> Topic file of `docs/agents/DECISIONS.md` (the index). Entries keep their IDs.

## D-002 · Screenshots with Playwright, light and dark
- **Status:** approved
- **Date:** 2026-12-09
- **Rule:** UI screenshots are taken with Playwright, in light and dark, saved as `docs/design/screens/<DS-id>.<light|dark>.png`.
- **Why:** the user's choice for Q-004; approved by the user on 2026-12-09.
- **Rejected:** none recorded.
- **Evidence:** user, chat 2026-12-09 (no code yet)
- **Source:** user · confidence high
- **Confirmed:** 2026-12-16

## D-012 · The product is named "GDPoRtal"
- **Status:** approved
- **Date:** 2026-12-10
- **Rule:** the product name is "GDPoRtal" (without "365") in page titles, the header and emails. Until the header has a logo that fits the navy header and the dark theme (Q-009), it shows the name as text in the app font (`docs/design/DESIGN.md` → Logo).
- **Why:** the user's answer to Q-009.
- **Rejected:** "GDPoRtal 365" (the name in the logo files).
- **Evidence:** user, chat 2026-12-10; `login.html` title "Autentificare · GDPoRtal"
- **Source:** user · confidence high
- **Confirmed:** 2026-12-10

## D-013 · Design tokens: the values in docs/design/DESIGN.md → Tokens
- **Status:** approved
- **Date:** 2026-12-10
- **Rule:** every UI value (color light and dark, typography, spacing, sizes, radius, shadow, motion, breakpoints) comes from `docs/design/DESIGN.md` → Tokens, as CSS custom properties. Font: IBM Plex Sans, self-hosted, never from a CDN (D-005). The logo is the one exception: an SVG with the shield from `imageFiles/gdportal365-logo.svg` and the text "GDPoRtal" and the slogan drawn as shapes from Montserrat 700 / 500 (OFL 1.1), so no second font loads at runtime; `role="img"`, accessible name "GDPoRtal". Header: shield + "GDPoRtal". Login and public pages: the full logo with the slogan. Favicon: the shield. Lift: the login card and the public request form card rise by `motion-lift` (3 px) with `shadow-raised` (light: a soft navy shadow; dark: a glow in `color-accent`) on hover (pointer devices only) and while focus is inside. Every button in a top bar, on every page, rises by `motion-lift` with `shadow-bar` (light: a plain dark shadow; dark: a light-blue glow from `color-focus-on-brand`) on hover (pointer devices only) and on keyboard focus; its focus ring stays visible, 4 px off the button, apart from the shadow. No movement with reduced motion; every other surface stays flat. Themes: follow `prefers-color-scheme`, with a toggle saved in `localStorage`. Supported widths: 360 px and up; requester pages work on phone and desktop, staff pages are tuned for ≥ 1024 px. A change to a token is a PROPOSAL.
- **Why:** the style interview of 2026-12-10 (logo colors, institutional and calm but a tool; references GOV.UK, ANAF / ghiseul.ro, Linear / GitHub); approved by the user after viewing `docs/design/tokens-preview.html`. The colors may be adjusted later to the organization's brand. The logo rule: the user's request to recreate the logo text as close to the original as possible; Montserrat was the closest of ten fonts compared (2026-12-10); approved the same day. Lift: the user's request (2026-12-10), with a brighter, accent-blue shadow in dark; approved the same day. Every top-bar button raised, the focus ring kept apart (Lab 1), with a light-blue glow in dark and a plain dark shadow in light: the user's request and approval, 2026-12-10.
- **Rejected:** system fonts, self-hosted Inter (the user chose IBM Plex Sans); Google Fonts CDN (sends visitors' IPs to a third party, D-005). For the logo: the original SVG's live `<text>` (renders per device, not in the app font, invisible on the navy header and in dark); Montserrat as a runtime web font (~80 KB more per visitor, only for the logo).
- **Evidence:** user, chat 2026-12-10; `docs/design/DESIGN.md`, `docs/design/tokens-preview.html`; WCAG contrast computed for every text, border and focus pair
- **Source:** user · confidence high
- **Confirmed:** 2026-12-10

## D-016 · The mocks show the logo as "GDPoRtal 365"; the app keeps "GDPoRtal"
- **Status:** approved
- **Date:** 2026-12-10
- **Rule:** in `docs/design/mocks/` the logo reads "GDPoRtal 365" everywhere it appears (header, full logo, stacked logo), with the accessible name "GDPoRtal 365". The files are `docs/design/logo/gdportal365-{logo,logo-stacked,header}.svg`, made by `build_logo.py --name "GDPoRtal 365" --file-prefix gdportal365`; in the stacked variant the longer name is drawn smaller, to the width of "GDPoRtal", so the slogan stays ≥ 12 px on a phone. The app (`src/`) keeps "GDPoRtal" (D-012, D-013): a screen built from a mock takes its logo from `docs/design/logo/gdportal-*.svg`, never from the mock. Page titles and text in the mocks stay "GDPoRtal".
- **Why:** the user's request, 2026-12-10 ("doar în mock, nu pe site-ul principal"; "365").
- **Rejected:** "GDPoRtal 360"; changing the app's name or logo (D-012 stays).
- **Related:** D-012, D-013
- **Evidence:** user, chat 2026-12-10
- **Source:** user · confidence high
- **Confirmed:** 2026-12-10

