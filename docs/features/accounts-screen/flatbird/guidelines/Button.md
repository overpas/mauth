# Button
The one way to trigger an action. Four variants, three sizes; the label is a verb.

**Provide** `children` (the label, sentence case, a verb first: "Save note", not "Note saving"), and optionally `variant` (`primary` · `secondary` · `ghost` · `danger`), `size` (`sm` 32px · `md` 40px · `lg` 48px), `icon` / `iconEnd` (an icon name from the Icons group or a node), `loading`, `fullWidth`, `href` (renders an `<a>`), and any button attribute (`onClick`, `disabled`, `type`).

**Use it** for the action a screen exists for (`primary`, at most one per view), for its alternative (`secondary`), for quiet actions inside cards, lists and toolbars (`ghost`), and for destructive actions that already sit behind a confirmation (`danger`). On compact screens the primary action is `size="lg"` and `fullWidth`, pinned to the bottom.

**Don't** put two primaries side by side, use an icon without a label (that is an `IconButton`), or label with "OK" / "Yes" — say what happens. `loading` keeps the button's width and disables it; it does not replace the label with a spinner in the layout.

Tokens: `ink` / `ink-inverse` (primary), `line-strong` (secondary border), `error` / `on-error` (danger), `radius-md`, `size-control-*`, the `button` type style, `focus` ring.
