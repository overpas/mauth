# List
A vertical list of items, each a `ListItem`, for content the person scans and picks from: notes, people, folders, settings.

**Provide** `items` (an array of `ListItem` props, each with a `key`) or `ListItem` children, and optionally `header` (a section label on `surface-sunken`), `divided` (default true: hairlines between rows), `inset` (default true: the rule starts at the content, past the leading icon), `dense` (40px rows, `body-small` titles), `plain` (no surface or border: for lists that fill a pane), and `aria-label`.

**Use it** whenever there are more than three of one kind of thing. On compact screens a list is the page; on expanded screens it is the left pane of a list–detail layout at `size-pane-side`, with the selected item's detail on the right.

**Platform** — the row heights and inset rules match `UITableView` (inset grouped) and Material lists; in native screens use those and keep the same content anatomy: leading, title, description, meta, trailing, chevron.

Tokens: `surface-raised`, `line`, `radius-lg`, `ember-soft` (selected), `surface-sunken` (header), `size-list-row`, `space-3`/`space-4`.
