# Layout

Screens respond to the window they are in, not to the device they are on — a phone in landscape, a tablet in split view and a narrow desktop window all get the layout that fits their width. Four window classes, from the `breakpoint` family:

| Class | From | Gutters | Columns | Navigation | Primary action |
| --- | --- | --- | --- | --- | --- |
| `bp-compact` | 0 | `space-4` | 1 | tab bar / bottom bar | full width, `size-control-lg`, at the bottom; over a long scrolling list, a `FloatingActionButton` |
| `bp-medium` | 600px | `space-6` | 1–2 | tab bar or rail | inline, right-aligned |
| `bp-expanded` | 840px | `space-10` | 2 (list–detail) | rail or sidebar | inline |
| `bp-wide` | 1200px | margin | 2–3, capped at `size-page-max` | sidebar | inline |

## Patterns

**Reading.** One centred column, `size-reading-max` (680px) wide, `space-16` above and below on expanded screens. Prose, long Callouts and forms of a few fields use this. Never widen the measure to fill the window.

**List–detail.** From `bp-expanded`: a `List` pane of `size-pane-side` (320px) on the left, the selected item's detail on the right, separated by `line`. Below that, the list is the page and the detail is a pushed screen. The selected row shows `ember-soft`; the detail's title is `title-1`.

**Cards.** A grid of `Card`s with `minmax(260px, 1fr)` columns and `space-4` gaps (`space-6` from `bp-medium`). Cards do not stretch to equal heights; they sit on their top edge. A single card on a page is a sign the page wants headings instead.

**Forms.** Labels above fields; one field per row on compact, related pairs side by side from `bp-medium` (first name / last name, city / postcode). Sections separated by `space-6` and a `title-3`. Validation appears on blur as the field's `error`, and once more as an `error` Callout at the top on submit when several fields fail. The primary Button is last, after a `Divider` on long forms.

**Tables.** `DataTable` from `bp-medium`, inside a `flush` Card or on its own frame; it scrolls sideways within its frame rather than breaking the page. On compact windows show the same rows as a `List` (title, meta, one Badge).

**Long lists.** A screen that is one long, scrolling list (accounts, notes) starts with a `CollapsingTitleScaffold`: the `title-1` title and a `SearchField` scroll away, and a solid bar with the `title-3` title and a search `IconButton` takes their place. The search button scrolls back to the top and focuses the field. The primary action is then a `FloatingActionButton` in the bottom-right corner, `space-4` from the side and `space-8` above the bottom safe area: extended while the list is at its very top, compact as soon as it scrolls, and hidden while a search is typed. Leave `size-fab` plus `space-8` plus `space-4` below the last row so the button never covers it.

**Empty and loading.** An `EmptyState` fills the region that would hold the content, `framed` when it is a region inside a page. Loading shows the layout's skeleton in `surface-sunken` blocks with `radius-sm`, no spinner, for up to one second; after that a single `InlineMessage` "Still loading…". A `Banner` reports an offline or read-only state above everything.

## Rhythm

Page title, then `space-8`, then content. Sections are `space-8` apart on compact and `space-12` on expanded. Inside a section, siblings are `space-4` apart, and a heading sits `space-3` above its first child. Safe areas add to the gutters; they never replace them.
