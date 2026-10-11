# TextField
A single- or multi-line text input with its label, hint and error in one piece.

**Provide** `label` (always; hide it visually only with an `aria-label` alternative), and optionally `hint` (helper text under the field, `ink-muted`), `error` (a string: turns the border `error` and replaces the hint with an error `InlineMessage`, announced), `leading` / `trailing` (an icon name or node), `size` (`md` 40px · `lg` 48px for touch-first layouts), `required`, `disabled`, `multiline` with `rows`, and any input attribute (`type`, `value`, `onChange`, `placeholder`, `autoComplete`, `inputMode`).

**Write** the label as a noun in sentence case ("Email address"), the hint as one sentence that helps before typing, and the error as what to do, not what went wrong ("Enter a full address" rather than "Invalid email"). Placeholder text is never the only label.

**Search** is its own component, `SearchField`: no visible label, a leading search icon and a clear button.

**Platform** — on iOS and Android the native text field of the platform is the right choice inside native screens; match its height with `size-control-lg` and reuse this component's label/hint/error stack above and below it. The 16px input size stops mobile browsers from zooming on focus.

Tokens: `surface-raised` (fill), `line` → `line-strong` (hover) → `ink` (focus) → `error` (invalid) for the border, `radius-md`, the `label`, `body` and `caption` type styles.
