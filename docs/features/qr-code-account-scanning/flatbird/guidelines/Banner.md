# Banner
A full-width strip at the top of a page or section for a message about the whole of it.

**Provide** `children` (one line; bold the subject with `strong`), and optionally `tone` (`general` default, which is `ink` on `ink-inverse` for announcements · `info` · `success` · `warning` · `error`), `action` (one small Button), `onDismiss`, and `icon: false`.

**Use it** for state that applies to everything below it: offline, read-only, a session that ended, a release note. It sits under the top bar, edge to edge, above the content — never floating, never stacked more than one at a time (the more severe replaces the less). A message about one thing in the content is a `Callout`.

**Platform** — on iOS and Android, place it below the navigation bar as part of the scroll content, or pinned if the state blocks work; it respects safe areas by inheriting the page gutter, not by adding its own.

Tokens: `*-soft` grounds with `*` icons, `ink` for `general`, `line` for the bottom rule, `space-3`/`space-4`.
