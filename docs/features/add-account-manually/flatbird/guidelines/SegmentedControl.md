# SegmentedControl
A row of two to four options where exactly one is chosen, all visible at once, for a setting with few short choices.

**Provide** `options` (`{ value, label, disabled? }`, two to four, labels of one or two words), `value` and `onChange(next)`, a `label` (a noun, in the field label style) or an `aria-label`, and optionally a `hint`: one sentence under the track that explains the selected option, so the choice reads without knowing the jargon ("Time-based: a new code every period").

**Use it** in forms for a choice the person makes once and can see at a glance: TOTP or HOTP, SHA-1 / SHA-256 / SHA-512. The selection applies as part of the form; it is not an action. More than four options, long labels, or a value that is rarely changed from its default belong in a select. It is not a tab bar: it never switches the page.

**Platform** — Android: Material segmented buttons (single select); iOS: `UISegmentedControl`. Style both from these tokens so they read as this control: the track in `surface-sunken`, the selected segment raised in `surface-raised` with a `line-strong` edge and `ember` text. Keep segments at `size-touch` high on both (48dp on Android).

**Behaviour** — the group is a radio group: Tab reaches the selected segment, the arrow keys move the selection, disabled segments are skipped. Selection changes instantly, over `duration-quick`.

**Don't** mix icons and words across segments, use it for on/off (that is a `Switch`), or put an action in it.

Tokens: `surface-sunken` (track), `surface-raised` + `line-strong` + `ember` (selected), `ink-secondary` (unselected), `radius-md` (track), `radius-sm` (segment), `space-1`, `size-touch`, the `button`, `label` and `caption` type styles, `focus`.
