# Icons

Thirty-four glyphs on a 24px grid, drawn for Flatbird in the mark's geometry: 2px strokes, round caps and joins, rounded rectangles with `radius-sm` corners in place of circles wherever a container is needed (info, success, error, general, copy, calendar, inbox, the pupil of eye, the bow of key). Every icon is a single ink, `#1c1a14` = `ink` in Paper.

Because an `<img>` cannot recolour an SVG, components inline these paths and paint them with `currentColor`: the `Icon` component in the bundle carries the same drawings. Use the files here for design tools, native asset catalogs (import as template images on iOS, as vector drawables tinted with `?attr/colorOnSurface` on Android) and documentation.

Size: `size-icon` (20px) inside controls and list rows; 24px standing alone; never below 16px. Pair a status icon with its status colour and a word — the icon alone never carries the meaning.

Status set: `general`, `info`, `success`, `warning`, `error`. Navigation: `chevron-*`, `arrow-*`, `menu`, `close`, `external`. Actions: `plus`, `minus`, `check`, `edit`, `trash`, `copy`, `search`, `filter`, `settings`, `more`, `refresh` (get a new value: the next code, reload). Visibility: `eye` (show a hidden value), `eye-off` (hide it again); the button carrying them is labelled with the action, "Show secret key" / "Hide secret key". Objects: `note`, `folder`, `inbox`, `calendar`, `clock`, `user`, `key` (a secret, a credential, an empty list of keys).
