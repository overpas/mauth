# 0010. Flatbird as a standalone theme

- Status: accepted
- Date: 2026-10-07
- Feature: accounts-screen

## Context

The architecture reference names the design system "Material3 plus `:core:design`". Flatbird has
tokens that Material has no slot for (sunken surface, hairline and strong lines, soft accent, muted
ink), a type scale of its own and two themes. The add screen is not redesigned yet and depends on
Material.

## Decision

`:core:design` holds a standalone `FlatbirdTheme`: its own CompositionLocals for colors (light and
dark, from the system appearance), typography, radii and motion, `Dimens` properties for spacing and
sizes, the Flatbird icons as vector drawables, and Flatbird components. A component may use a
Material primitive inside, with explicit Flatbird colors and shapes. Feature UI built on Flatbird
never reads `MaterialTheme`. The screens that are not refactored yet keep their Material
components inside `FlatbirdMaterialTheme`: a Material theme whose color scheme and typography are
derived from the active Flatbird colors and type, light and dark. `FlatbirdTheme` wraps it at the
app root, so those screens follow the system appearance with the Flatbird palette. The font is the platform default family with the Flatbird sizes, weights, line
heights and tracking; no font files ship.

## Alternatives

- Build Flatbird on top of Material, with Flatbird components reading `MaterialTheme` slots: the
  user rejected it. The derived Material theme is the reverse direction: Flatbird is the source, and
  Material only serves screens that are not refactored yet.
- Keep the default light Material theme for those screens: they would stay light in dark
  appearance and show no Flatbird colors, which the business spec does not allow.
- Bundle an open Helvetica clone: adds files and a license review, and Flatbird itself says not to
  imitate Helvetica with a shipped font.

## Consequences

- Two themes coexist until the last screen moves to Flatbird; then `FlatbirdMaterialTheme` goes
  and the architecture reference changes.
- The app looks the same in structure on every platform but uses each platform's own sans font.
