# IconButton
A button that is only an icon, for actions whose meaning the icon carries alone.

**Provide** `icon` (a name from the Icons group, or a node) and `label` (required: the accessible name and the tooltip). Optionally `variant` (`ghost` default · `secondary` adds a `line-strong` border), `size` (`md` 40px · `sm` 32px), `round` (a `radius-full` shape for close buttons and floating actions), and any button attribute.

**Use it** in toolbars, card headers, list rows and table rows, and for dismissing things. Keep the hit area at `size-touch` even at `sm` — pad the container, not the glyph.

**Don't** use it for the primary action of a screen, or for anything a first-time user could not name from the icon (search, close, edit, delete, more are fine; a bespoke concept is not).
