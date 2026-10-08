Flatbird is a bird drawn with two rectangles. Everything here follows from that: say the thing with the fewest shapes, make them clearly shapes, and let one small curve carry the warmth.

## Principles

**Minimal.** One weight of line, one brand hue, one way to do each thing. Remove before adding; a screen with nothing to remove is finished.

**Clear.** Text is the interface. Every state has a word, every icon has a label, every colour has a meaning stated in its usage note. Nothing is communicated by colour or motion alone.

**Natural.** Paper and ink, not white and grey. Language reads as a person talking; dates are spelled out; numbers have units. Motion is short and decelerates like something set down.

**Authentic.** Native controls where the platform has them; Helvetica because the platforms have it; no shadows pretending to be depth. If something cannot be done well, it is not done.

**A hint of play.** The bird, the wing, `ember`, a sentence that smiles. Playfulness lives in the copy and the mark, never in the layout.

## Voice and content

Write as one considerate person to another. Sentence case everywhere: titles, buttons, labels, tabs — Flatbird does not shout in capitals. Use "you" for the person and "we" only when Flatbird itself did something ("We kept a local copy"). Contractions are fine. No exclamation marks in the interface; no emoji in the interface, ever.

Say what happens, not what the software is doing: "Save note", not "Submit"; "Sync pauses while you are offline", not "Sync service unavailable". Errors say what failed, what was kept and how to recover — in that order ("Could not save. Your text is still here; nothing is lost. Try again."). Empty states say what is empty and one next step ("No notes yet. Write the first one. It can be a sentence.").

Dates are written out (30 September, never 09/30); relative time is used only for the last week (Today, Yesterday, 3 days ago). Numbers are set with their unit after them (1.9 GB of 2 GB) and align right in tables with tabular figures.

Some real copy, for the tone: the tagline is *Small, clear, unhurried.* A shared workspace is a *nest*; a note is a *note*, never a *document*. The release banner reads "Flatbird 2.4 — shared nests and a calmer inbox."

## Colour

Two themes, `light` ("Paper", the default) and `dark` ("Night"); every screen is built in both from the same tokens and follows the system appearance unless the person overrides it in the app. Set `data-theme="dark"` on the root (or let the snippet in Platforms do it from `prefers-color-scheme`); nothing else changes. The ground is `surface`, sampled from the paper behind the mark; `surface-raised` is for cards, sheets and fields; `surface-sunken` for table headers, code and insets. Separate surfaces with `line`, never with shadow; `shadow-float` and `shadow-sheet` exist only for things that are momentarily above the page.

Text is `ink` (primary), `ink-secondary` (supporting) and `ink-muted` (quiet: timestamps, placeholders). `ink-muted` is not used on `surface-sunken` in Paper (4.1:1). Every text token clears 4.5:1 on the grounds its note names in both themes; `line-strong` is the border for anything that must be seen (3.3:1+); `line` is decorative.

`ember` is the only brand hue — a burnt orange, as bright as the paper allows for text, brightening to a true orange in Dark. It marks what can be acted on: links, selection (`ember-soft` behind a selected row), the checked Switch, the focus ring (`focus`, a solid 2px outline offset 2px on every control). Primary buttons are `ink`, like the mark — not ember; ember is spent, not spread. On a solid `ember` fill the text is `on-ember`, which turns dark in Dark because Dark lightens ember. On `surface-sunken` in Light it falls to 4.2:1, so there it is a mark or a large label, never body-size text.

The status hues — `info`, `success`, `warning`, `error`, each with a `-soft` ground — are used only inside the status components (Callout, Banner, InlineMessage, Badge) and as text beside their icon. `error` is a crimson, cooler than ember, so a link and an error are never confused; `success` is a teal, so it is never told apart from `error` by the red–green axis alone; and every status carries its icon and a word as well.

## Typography

Helvetica, one family, three weights (400, 600, 700). The stack is `"Helvetica Neue", Helvetica, "Nimbus Sans", "Liberation Sans", Roboto, Arial, sans-serif`: Helvetica Neue on Apple platforms, its metric clones on Linux, Roboto on Android (where Helvetica is not installed and licensing one is the app's decision), Arial as the last resort. No font files ship with the system; see the Platforms section. Code and identifiers are `mono` (`SF Mono`, Menlo, Roboto Mono, Consolas).

The scale: `display` (40/44, one per screen at most), `title-1` (28/34, the screen title), `title-2` (22/28, sections), `title-3` (17/24, cards and callouts), `body` (16/24, the default — 16px so no phone zooms a field), `body-strong`, `body-small` (14/20, descriptions and cells), `caption` (12/16, meta), `label` (13/16, medium, +0.02em: form labels, table headers, badges), `button` (15/20, semibold), `code` (13/20 mono). Headings track slightly tight (−0.01 to −0.02em); nothing else is tracked. Measure is capped at `size-reading-max` (680px).

## Spacing, shape and layout

A 4px base, `space-0.5` to `space-20`. Components use `space-2`–`space-6`; pages use `space-6`–`space-20`. Corners come from the mark: `radius-md` (8px) on controls and callouts, `radius-lg` (12px) on cards, lists, tables and sheets, `radius-sm` (4px) on badges and code, `radius-full` only on pills, avatars and the Switch. Borders are 1px hairlines in `line`. Control heights are `size-control-sm/md/lg` (32/40/48); every target is at least `size-touch` (44px; 48dp on Android).

Layouts respond to the window, never to the device: `bp-compact` (one column, `space-4` gutters, the primary action full-width at the bottom), `bp-medium` from 600px (`space-6` gutters, two-column forms), `bp-expanded` from 840px (list–detail with a `size-pane-side` list pane, a navigation rail), `bp-wide` from 1200px (content stops at `size-page-max`; extra width is margin). The Layout section has the patterns.

## Iconography

Thirty-four icons drawn for Flatbird on a 24px grid in the mark's geometry: 2px strokes, round caps, rounded rectangles instead of circles wherever a container is needed. They live in the Icons asset group and inside the bundle's `Icon` component, which paints them in `currentColor`. Use `size-icon` (20px) inside controls and rows, 24px alone, never smaller than 16px. A status icon is always paired with its colour and a word. When an icon Flatbird lacks is needed, draw it on the same grid with the same stroke rather than borrowing from another set; if one must be borrowed, use an outline icon at 2px and note it.

The mark (Logos group) appears on first-run screens, in the EmptyState by default, and in the app icon; it is never decoration inside a list or a card. It faces right, in `ink`, with clear space equal to its head height.

## Components

Actions: `Button`, `IconButton`, `Menu`. Inputs: `TextField`, `Switch`, `SegmentedControl`, `Select`. Content: `Text`, `Prose`. Feedback: `Callout`, `Banner`, `InlineMessage`, `Badge`, `Toast`. Layout: `Card`, `Divider`, `Sheet`, `Disclosure`. Lists and data: `List` with `ListItem`, `DataTable`, `KeyValueList`, `EmptyState`. Each guideline says what to provide, when to use it and what to avoid, and names the tokens it draws with.

The message components share one tone scale — `general`, `info`, `success`, `warning`, `error` — and one rule for choosing among them: a `Banner` is about the whole page, a `Callout` about the content beside it, an `InlineMessage` about one control, a `Badge` about one row. A `Toast` is the odd one out: it carries no tone, only confirms something the person just did, and leaves on its own, so it never holds an error or anything that must be read. On native platforms, use the platform's own controls for buttons, fields, switches and lists, styled from these tokens, and keep this library's content components (Callout, Banner, KeyValueList, EmptyState) as the shared vocabulary.
