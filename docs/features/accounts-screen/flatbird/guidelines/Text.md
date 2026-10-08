# Text
One element for every piece of text, bound to the type scale and the ink tones.

**Provide** `style` (a type style name: `display`, `title-1`, `title-2`, `title-3`, `body` (default), `body-strong`, `body-small`, `caption`, `label`, `button`, `code`), optionally `tone` (`default` · `secondary` · `muted` · `ember` · `info` · `success` · `warning` · `error` · `inverse`), `as` to override the element (each style has a sensible default: titles are headings, body is a paragraph, caption and label are spans), `truncate` for a single ellipsised line, and `children`.

**Use it** wherever text is not inside another component that already sets its style. Headings follow document order: one `title-1` per screen, `title-2` for sections, `title-3` inside cards. `muted` is for the quietest text and never on `surface-sunken` in the Paper theme (contrast).

**Don't** set font sizes by hand, and don't use colour tones to decorate: `info` … `error` text belongs beside an icon or inside a status component, so the meaning does not rest on colour alone.
