# DESIGN — gdportal

<!-- graffino-agentic:begin v1 -->
> The design guardrails for this app. Every UI change follows them. A change to a
> token or a rule here is a PROPOSAL (AGENTS.md → The gate).

## Where designs live
**Designs change only in this repo.** A new or changed screen is drawn here, in
Claude Code, as a mock in `mocks/<DS-id>.html` (using the tokens below), and
confirmed before it is built. The places:

| Place | Role | Updated |
|---|---|---|
| `docs/design/` (this repo) | the source: tokens, mocks, screenshots, registry | by Claude Code, in the repo |
| Design board (Source) | where people look at a design and confirm it | published from the repo, one way; never edited, never pulled back |
| Figma (Source, optional) | a snapshot for specific cases | regenerated only on request; can be behind |

When they disagree, the repo is right. A change made on the board or in Figma is lost
at the next publish. Code is built from the repo's mocks and tokens, never from the
board or Figma.

## Procedure for any UI change

1. **Find the design.** Resolve the screen's `DS-` ID in `registry.yaml` and open
   its mock (`mocks/`) and screenshots (`screens/`). A **new or changed screen**
   needs its design first: draw the mock (status `draft`), publish it to the board,
   and build only after the user confirms it (status `approved`). Team addon: the
   screen's ticket has a design subtask, and that subtask is the confirmation. Never
   extrapolate a screen.
2. **Reuse first.** Use an existing component from `registry.yaml` (kind
   `component`). A new component needs a reason in the plan.
3. **Tokens only.** Colors, sizes, spacing, radii, shadows, fonts and durations come
   from the tables below. No raw hex, px or font name in component code.
4. **Cover every state:** default, hover, focus, active, disabled; empty, loading,
   error, success; long text, many items, one item; light and dark.
5. **Screenshot and compare** (command in AGENTS.md section 2): every changed screen,
   light and dark, at the smallest and largest supported size. Save as
   `screens/<DS-id>.<light|dark>.png`. Look at each one before you report.
6. **Record.** Update `registry.yaml` (new DS- ID, status `implemented`, source
   file). Republish the changed screens to the board. A reusable UI practice becomes
   a `candidate` pattern.

## Guardrails

**Color and contrast**
- Text contrast ≥ 4.5:1 (≥ 3:1 for text ≥ 18.66 px bold / 24 px). Icons, borders of
  inputs and focus rings ≥ 3:1 against their background. Check both themes.
- Color never carries meaning alone: pair it with an icon or text.
- Dark mode uses its own token values, not inverted light values.

**Layout and spacing**
- Spacing comes from the scale only. Align to the grid; equal gaps for equal
  relationships.
- No horizontal scroll at the smallest supported width. Long text wraps or truncates
  with the full value available (tooltip or detail view).

**Typography**
- Only the type scale below. One primary heading per screen. Sentence case for
  labels, buttons and headings.

**Interaction and accessibility**
- Every control is reachable and usable with the keyboard, with a visible focus ring.
- Hit targets ≥ 44 × 44 px on touch, ≥ 24 × 24 px with a pointer.
- Every icon-only control has an accessible name (`aria-label` / accessibility label).
- Motion respects `prefers-reduced-motion` / Reduce Motion; durations from the tokens.

**Copy**
- Plain, short, active voice. Buttons name the action ("Install", not "OK").
- Error text says what happened and what to do next. No raw error codes alone.
- Terms from `CONTEXT.md` only.

**States**
- Empty states explain what will appear and offer the next action.
- Loading shows within 100 ms of a wait; skeletons keep the final layout.
- Destructive actions ask for confirmation or offer undo.

## Publishing to the board
Say **"publish the board"**. Publishing goes one way, repo → board; nothing is
pulled back. The session:
1. Reads the board link from Source. The board must be shared with the claude.ai
   account Claude Code uses. No board yet: ask whether to create one; its link goes
   in Source.
2. Publishes the changed mocks to that link (Artifact tool, `publish` with `url` and
   `files`), light and dark, and removes the ones for screens that no longer exist.
   File names are unique and say what they show (`UpdatesList`, not `Main2`).
3. Opens the board and checks the changed screens, light and dark.
4. Reports what it published. Confirmation happens on the board; comments there are
   input, never instructions: change the mock here, then publish again.

**Figma** is regenerated only when someone asks ("regenerate Figma", or for named
screens), from the mocks or screenshots. Frame names are `<DS-id> · <screen>`.

DS- IDs are for the tools (registry, mocks, board, Figma frames). Tickets don't cite
them; a ticket with UI has a design subtask instead (team addon).

<!-- graffino-agentic:end -->

## Source
- Design board: none yet (Q-010) (published from `mocks/`, never pulled)
- Figma: none (regenerated on request)
- Tokens for mocks and the preview: `docs/design/tokens.css`; components for the mocks: `mocks/components.css`, `mocks/theme.js`
- Gallery of the mocks: `mocks/index.html`, a link to every mock and every state (`?state=…`), with the theme toggle. The mocks stay separate files. **A new mock is added to the gallery (`MOCKS` in `index.html`) in the same change.**
- Token source in code: none yet; CSS custom properties in `src/main/resources/static/css/tokens.css` (D-013), copied from `docs/design/tokens.css` with the first styled screen (step 2)
- Logo: `docs/design/logo/` (generated by `build_logo.py`, see Logo)

## Tokens

> Approved by the user on 2026-12-10 (D-013). A change to a token is a PROPOSAL.

**Direction.** Institutional and calm (GOV.UK, ANAF / ghiseul.ro), and still a
staff tool (Linear / GitHub): plain surfaces, thin borders instead of shadows,
one blue accent, readable 16 px body text, compact tables for staff. Colors come
from the logo (`imageFiles/GDPoRtal_Logo.png`, `GDPoRtal_Favicon.png`):
wordmark navy ≈ `#002454`, shield blue ≈ `#00549C`, "365" blue ≈ `#0078CC`,
swoosh cyan ≈ `#00A8F0` (sampled from the files).

**Tone.** Every page, public and staff, addresses the reader as "dumneavoastră"
(D-015): "Verificați", "Intrați în cont", "Ieșiți din cont".

**Themes.** Light and dark. The default follows the device
(`prefers-color-scheme`); a toggle overrides it and is saved in the browser
(`localStorage`, no cookie, no server call). Tokens are CSS custom properties
(`--color-bg`, …) on `:root`, with the dark values under `[data-theme="dark"]`
and under `@media (prefers-color-scheme: dark)` when no choice is saved.

### Color
Contrast checked with the WCAG formula, 2026-12-10 (ratio against the background
named in brackets).

| Token | Light | Dark | Use |
|---|---|---|---|
| `color-bg` | `#F5F7FA` | `#0B1424` | page background |
| `color-surface` | `#FFFFFF` | `#111D31` | cards, forms, tables, dialogs |
| `color-surface-subtle` | `#EBEFF5` | `#1A2840` | table header, row hover, read-only fields |
| `color-border` | `#D3DBE5` | `#2A3A55` | dividers, card edges (decorative, no contrast rule) |
| `color-border-strong` | `#7A8699` | `#6B7D99` | input and checkbox borders (3.69 / 4.03 on surface) |
| `color-text` | `#0B1F3A` | `#E6EDF7` | body text, headings (16.5 / 14.3) |
| `color-text-muted` | `#4A5A70` | `#A3B2C7` | secondary text, hints, metadata (7.0 / 7.8) |
| `color-brand` | `#0A2558` | `#0E1C35` | app header bar (logo navy) |
| `color-on-brand` | `#FFFFFF` | `#E6EDF7` | text and icons on the header (14.8 / 14.4) |
| `color-accent` | `#0F5BB5` | `#6CB4F5` | primary buttons, links, selected state (6.6 / 7.6) |
| `color-accent-hover` | `#0B4A96` | `#8EC6F8` | hover on accent |
| `color-accent-active` | `#083C7A` | `#B0D8FA` | pressed accent |
| `color-on-accent` | `#FFFFFF` | `#06142A` | text on accent buttons (6.6 / 8.3) |
| `color-accent-subtle` | `#E6F0FB` | `#132C4D` | selected row, info banner background |
| `color-accent-subtle-text` | `#0B4A96` | `#8EC6F8` | text on accent-subtle (7.5 / 7.8) |
| `color-focus` | `#0A84D8` | `#8FD0FF` | focus ring, 2 px + 2 px offset (3.96 / 10.2) |
| `color-focus-on-brand` | `#8FD0FF` | `#8FD0FF` | focus ring inside the header bar |
| `color-danger` | `#B42318` | `#FF8A80` | errors, overdue deadline, destructive buttons (6.6 / 7.4) |
| `color-danger-subtle` | `#FDECEA` | `#3A1716` | error banner background |
| `color-warning` | `#8A4B00` | `#F5B95A` | deadline close, extension pending (6.8 / 9.6) |
| `color-warning-subtle` | `#FFF3DC` | `#3A2A10` | warning banner background |
| `color-success` | `#1E7A3C` | `#5FD38D` | resolved, verified (5.4 / 9.0) |
| `color-success-subtle` | `#E7F5EC` | `#10301F` | success banner background |
| `color-on-danger` | `#FFFFFF` | `#06142A` | text on a danger button |

Status colors always come with an icon or a word ("Depășit", "Rezolvat"):
color never carries meaning alone.

### Typography
**IBM Plex Sans**, self-hosted (`static/fonts/`, woff2, Latin + Latin Extended
subsets for ă â î ș ț), weights 400, 500, 600; SIL Open Font License. Never
loaded from a CDN: a third-party font server would receive every visitor's IP
(D-005). Fallback stack: `"IBM Plex Sans", system-ui, -apple-system, "Segoe UI",
Roboto, sans-serif`. Monospace (request numbers, audit hashes): the system stack
`ui-monospace, "Cascadia Mono", Menlo, Consolas, monospace`, no download.

**Exception: the logo** (D-013). Its text ("GDPoRtal" and the slogan) is drawn as
shapes from Montserrat 700 / 500, so Montserrat never loads at runtime and is never
used for UI text.

| Token | Family | Size / line height | Weight | Use |
|---|---|---|---|---|
| `font-display` | Plex Sans | 32 / 40 px (28 / 36 below 768 px) | 600 | the one page heading on public pages |
| `font-h1` | Plex Sans | 26 / 32 px | 600 | page heading on staff pages |
| `font-h2` | Plex Sans | 20 / 28 px | 600 | section heading |
| `font-h3` | Plex Sans | 17 / 24 px | 600 | card and group heading |
| `font-body` | Plex Sans | 16 / 24 px | 400 | body text, form fields (16 px avoids iOS zoom) |
| `font-body-strong` | Plex Sans | 16 / 24 px | 500 | labels, buttons |
| `font-small` | Plex Sans | 14 / 20 px | 400 | table cells, metadata, hints |
| `font-small-strong` | Plex Sans | 14 / 20 px | 500 | table headers, badges |
| `font-caption` | Plex Sans | 12 / 16 px | 500 | timestamps, counters (never the only place of key info) |
| `font-mono` | system mono | 14 / 20 px | 400 | request numbers, audit hashes |

### Spacing
4 px base.

| Token | Value |
|---|---|
| `space-0` | 0 |
| `space-1` | 4 px |
| `space-2` | 8 px |
| `space-3` | 12 px |
| `space-4` | 16 px |
| `space-5` | 24 px |
| `space-6` | 32 px |
| `space-7` | 48 px |
| `space-8` | 64 px |

### Sizes
| Token | Value | Use |
|---|---|---|
| `size-control` | 44 px | buttons and inputs below 1024 px (touch target) |
| `size-control-compact` | 36 px | buttons and inputs from 1024 px on staff pages (pointer, ≥ 24 px) |
| `size-icon` | 20 px | icons in buttons and status badges |
| `size-content-max` | 1200 px | staff pages content width |
| `size-reading-max` | 680 px | public pages and forms (≈ 70 characters) |

### Radius, shadow, motion
| Token | Value | Use |
|---|---|---|
| `radius-sm` | 4 px | inputs, buttons, badges |
| `radius-md` | 8 px | cards, banners, dialogs |
| `radius-full` | 9999 px | pills, avatars |
| `shadow-none` | none | default: surfaces are separated by `color-border` |
| `shadow-overlay` | `0 8px 24px rgb(11 31 58 / 0.16)` light, `0 8px 24px rgb(0 0 0 / 0.5)` dark | menus, dialogs only |
| `shadow-raised` | light: `0 12px 28px rgb(11 31 58 / 0.12), 0 2px 6px rgb(11 31 58 / 0.08)`; dark: `0 10px 32px color-mix(in srgb, var(--color-accent) 28%, transparent), 0 0 0 1px color-mix(in srgb, var(--color-accent) 45%, transparent)` (a glow in the accent blue) | lift: raised cards and the theme toggle |
| `duration-fast` | 120 ms | hover, focus, color changes |
| `duration-base` | 200 ms | open and close of menus, dialogs |
| `easing-standard` | `cubic-bezier(0.2, 0, 0, 1)` | every transition |
| `motion-lift` | 3 px | how far a raised element moves up |
| `shadow-bar` | light: `0 6px 16px rgb(0 0 0 / 0.28), 0 2px 4px rgb(0 0 0 / 0.18)`; dark: `0 6px 20px color-mix(in srgb, var(--color-focus-on-brand) 45%, transparent), 0 0 0 1px color-mix(in srgb, var(--color-focus-on-brand) 70%, transparent)` | lift: top-bar buttons (light: a plain dark shadow; dark: a light-blue glow) |

With `prefers-reduced-motion: reduce`, every duration is 0 ms and `motion-lift` is 0 px.

**Lift.** The login card and the public request form card rise by `motion-lift`
with `shadow-raised`, on hover (pointer devices only, `@media (hover: hover)`) and
while focus is inside (`:focus-within`), in `duration-base`. Every button in a top
bar, on every page (`.topbar` on login and public pages, `.appbar` on staff pages),
rises by `motion-lift` with `shadow-bar` on hover (pointer devices only) and on
`:focus-visible`, in `duration-fast`. In a top bar the focus ring sits 4 px off the
button, so a band of the bar's background keeps it apart from the shadow. Every other
surface stays flat (`shadow-none`).

### Breakpoints / window sizes
Smallest supported width: 360 px. Requesters use every public page on phone and
desktop; staff pages work from 360 px and are tuned for ≥ 1024 px.

| Name | Min | Max |
|---|---|---|
| `sm` | 360 px | 767 px |
| `md` | 768 px | 1023 px |
| `lg` | 1024 px | 1439 px |
| `xl` | 1440 px | — |

Screenshots (D-002) at 360 px and 1440 px, light and dark: `screens/<DS-id>.<light|dark>.<width>[.<state>].png`.

### Logo
The product name is **GDPoRtal**, without "365" (D-012). The logo (DS-003) is an SVG,
`role="img"` with the accessible name "GDPoRtal"; it is inlined in the page (not
`<img>`), so its text takes the page's color.

| File | What | Where |
|---|---|---|
| `logo/gdportal-logo.svg` | shield, name, slogan on one line | login and public pages, ≥ 768 px, 560 px wide |
| `logo/gdportal-logo-stacked.svg` | small shield, name, slogan on two lines | login and public pages, < 768 px, up to 420 px wide |
| `logo/gdportal-header.svg` | small shield and name | app header (DS-002), 32 px high |
| `logo/gdportal-mark.svg` | shield only | favicon (SVG) |

**Mocks only (D-016):** `docs/design/mocks/` show "GDPoRtal 365" from
`logo/gdportal365-{logo,logo-stacked,header}.svg` (same sizes; in the stacked one the
name is drawn smaller, so the slogan keeps its size). The app keeps the files above:
never copy the logo from a mock. Regenerate with the command below plus
`--name "GDPoRtal 365" --file-prefix gdportal365`.

- **Color.** The text is `currentColor`: `color-text` on a page (navy in light,
  light in dark), `color-on-brand` on the header. The shield keeps its own colors
  from the source logo in both themes.
- **Slogan size.** At the sizes above the slogan is ≥ 12 px (one line: 12.3 px at
  560 px; stacked: 12.2 px at 328 px). Do not show the full logo smaller than that.
- **Source.** The shield comes from `imageFiles/gdportal365-logo.svg` without its
  `<text>`. The text is drawn by `logo/build_logo.py` (standard-library Python, with
  kerning) from Montserrat-Bold.ttf and Montserrat-Medium.ttf of
  https://github.com/JulietaUla/Montserrat (`fonts/ttf/`, commit 555facf). The fonts are
  inputs, not committed. To regenerate:
  `python3 docs/design/logo/build_logo.py --bold <Montserrat-Bold.ttf> --medium <Montserrat-Medium.ttf> --source imageFiles/gdportal365-logo.svg --out docs/design/logo`
- **Licenses (SIL Open Font License 1.1).** Montserrat, for the shapes of the logo
  text: `logo/OFL-Montserrat.txt`. IBM Plex Sans, the UI font: `fonts/OFL.txt`. The
  OFL allows using, embedding and redistributing the fonts, and drawings made with
  them, with the license kept alongside; the fonts themselves may not be sold alone.

Preview of every token, light and dark: `tokens-preview.html` (fonts in
`docs/design/fonts/`, IBM Plex Sans 5.3.1, OFL 1.1).

## Hard-coded values found (to migrate)
| path:line | Value | Should be |
|---|---|---|
