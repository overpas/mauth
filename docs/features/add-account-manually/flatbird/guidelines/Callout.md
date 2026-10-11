# Callout
A block of text set apart from the flow to carry a note, a fact, a caution or a failure — in place, where it applies.

**Provide** `children` (a sentence or two; strings become a paragraph, or pass your own `p`s), and optionally `tone` (`general` default · `info` · `success` · `warning` · `error`), `title` (in `title-3`; use it when the body is more than one sentence), `actions` (small Buttons), `onDismiss` (adds a close IconButton — only for callouts the person can act on and then forget), `icon` (`false` to hide, or a custom node), and `compact` for one-liners inside forms and cards.

**Tone means:** `general` — context, a tip, a definition; nothing has happened. `info` — something is true right now that changes what to expect. `success` — an action completed; say what is now the case. `warning` — something will go wrong if nothing changes; say what and what to do. `error` — something failed; say what, what was kept, and how to recover. Every tone carries its icon and a hidden word, so the meaning never rests on colour alone; `warning` and `error` are announced as alerts.

**Place it** where the text applies — under the field it concerns, above the list it explains, at the top of the section it changes. For something about the whole page, use a `Banner`; for a single line under a field, an `InlineMessage`.

**Don't** stack more than two, use `error` for validation (that is the field's `error` prop), or write a title that repeats the tone ("Warning: …").

Tokens: `*-soft` grounds, `*` icon colours, `ink` text, `line` border, `radius-md`, `space-4`/`space-5`, `size-reading-max`.
