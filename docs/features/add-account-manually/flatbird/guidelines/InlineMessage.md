# InlineMessage
One line of status with its icon, for the space under a field, beside a control or at the end of a row.

**Provide** `children` (one sentence, no full stop when it is a fragment) and optionally `tone` (`general` default, in `ink-secondary` · `info` · `success` · `warning` · `error`), `icon: false`, and `id` (to reference from `aria-describedby`). `TextField` renders one for its `error` prop.

**Use it** where a Callout would be too heavy: validation, a consequence of a switch, a quiet confirmation. `error` is announced as an alert.

Tokens: the status colours as text (all ≥4.9:1 on `surface` and `surface-raised`), `body-small`, `space-1`.
