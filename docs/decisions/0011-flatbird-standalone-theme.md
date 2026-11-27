# 0011. Flatbird as a standalone theme

- Status: accepted
- Date: 2026-10-07
- Feature: accounts-screen

## Context

- The architecture reference names the design system as Material3 plus the design module. Source:
  user (architecture reference, design system).
- Flatbird has tokens that Material has no slot for (sunken surface, hairline and strong lines,
  soft accent, muted ink), a type scale of its own and two themes. Source: user (accounts-screen
  spec Design, the Flatbird artifact).
- Flatbird uses the sans font that each platform has and ships no font files. Source: user
  (accounts-screen spec Design, the Flatbird guidelines).
- The add screen is not redesigned yet and depends on Material. Source: user (accounts-screen spec
  Scope).

## Decision

The design module holds a standalone Flatbird theme with its own colors, type, radii, motion,
spacing, sizes, icons and components. The default Material theme stays around the app, unchanged,
for the screens that are not refactored yet, and the Flatbird theme sits inside it. The font is the
platform default family with the Flatbird sizes, weights, line heights and tracking.

## Invariants

- Feature UI built on Flatbird never reads the Material theme, and the Flatbird tokens do not
  depend on Material. Why: the Material theme goes when the last screen moves to Flatbird, and the
  user rejected a Flatbird look that comes from Material. Source: user (ADR 0011).
  Enforced by: none.
- A Flatbird component may use a Material part inside only with explicit Flatbird colors and
  shapes. Why (inferred): else the default Material look shows through. Source: user (ADR 0011).
  Enforced by: none.
- The Flatbird colors follow the light or dark appearance of the system. Source: user
  (accounts-screen criterion 14). Enforced by: none.
- No font file ships. Why: Flatbird says to use the font of the platform and not to imitate it
  with a shipped font. Source: user (accounts-screen spec Design, the Flatbird guidelines).
  Enforced by: none.

## Left to code

How the theme holds and provides its tokens, how spacing and sizes are kept, how the icons are
packaged, and which components exist.

## Alternatives

- Map Flatbird onto the Material color scheme, typography and shapes: the user rejected it.
- Derive a Material theme from the Flatbird colors and type for the screens that are not
  refactored yet: it couples the Flatbird tokens to Material; the user chose to keep the default
  Material theme for those screens until they are redesigned.
- Bundle an open Helvetica clone: adds files and a license review, and Flatbird itself says not to
  imitate Helvetica with a shipped font.

## Consequences

- Two themes coexist until the last screen moves to Flatbird; then the Material theme goes and the
  architecture reference changes.
- Until then the screens that are not refactored stay light in dark appearance.
- The app looks the same in structure on every platform but uses each platform's own sans font.
