# ListItem
One row of a `List`: leading icon or avatar, title, description, meta, trailing element, chevron.

**Provide** `title` (one line, ellipsised), and optionally `description` (up to two lines, `ink-secondary`; makes the title `body-strong`), `leading` (an icon name or node) or `avatar` (initials, or an image URL), `meta` (short trailing text such as a time), `trailing` (a Badge, Switch or IconButton), `chevron` (true when the row navigates), `onClick` or `href` (the whole row becomes one target), `selected`, `disabled`, and `key`.

**Rules** — a row is one target: no second clickable area except a `trailing` control, and then the row itself is not clickable. Meta is short (`Today`, `2 min`, `38 notes`). A row that navigates shows a chevron; a row that opens in place does not.

Tokens: `body` / `body-strong` (title), `body-small` (description, meta), `ink-secondary`, `ink-muted` (chevron), `ember-soft` (selected), `surface-sunken` (avatar ground).
