# SearchField
A text field that filters what is on the screen as the person types: a search icon, the text and a clear button.

**Provide** `label` (required: the accessible name, and the placeholder unless `placeholder` says otherwise, "Search accounts"), `value`, `onChange`, and `onClear`. Optionally `clearLabel` (default "Clear search") and `size` (`md` 40px default · `lg` 48px).

**Behaviour** — it filters live, with every change; there is no submit button. The clear button shows only while the field holds text, and empties it without moving focus. Say what was searched in the result: a count under the field ("3 accounts"), and when nothing matches, an `EmptyState` with the `search` icon that names the text ("No accounts match “figma”"), says what the search looks at, and offers "Clear search".

**Use it** at the top of a long list, under the screen title, usually inside a `CollapsingTitleScaffold`. One per screen.

**Don't** add a visible label, a search button, or a second clear control; don't use it for a field whose value is kept (that is a `TextField`).

Tokens: `surface-raised` (fill), `line` → `line-strong` (hover) → `ink` (focus) for the border, `ink-secondary` (icon, clear button), `ink-muted` (placeholder), `radius-md`, `size-control-md`, the `body` type style.
