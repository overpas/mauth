# Menu
A short list of actions that opens over the screen for one thing — a row someone held, or a "more" button — and closes when one is chosen.

**Provide** `items` in order, each `{ label, icon?, onSelect, destructive?, disabled? }`, with `'divider'` between groups, and an `aria-label` naming the thing it acts on ("GitHub actions"). The menu does not position itself: anchor it where the person pressed, aligned to the row's trailing edge, and flip it above when there is no room below.

**Write** each label as a verb and its object, in sentence case: "Edit account", "Move to nest". Name what a destructive action does to the thing, not to the system ("Remove from mAuth", not "Delete"). Every item has a label; an icon is optional, and either every item in a menu has one or none does.

**Use it** for two to six actions on one thing that do not deserve space on screen. The thing it belongs to stays marked while it is open (`ember-soft` behind a held row). Choosing an item, tapping outside or going back closes it. Destructive items go last, after a divider, and still ask for confirmation in a dialog.

**Platform** — one look on both phones, so the two apps behave alike: on Android build it with Material's `DropdownMenu` styled from these tokens; on iOS use a popover drawn the same way rather than the system context menu with its lifted preview and blurred background. Items stay 48px high on both, which also meets Android's 48dp target.

**Motion** — opens over `duration-base` with `ease-standard`, scaling from 96% at its anchor corner; closes with a `duration-quick` fade. With reduced motion, a fade only.

**Don't** nest menus, put more than one destructive item in one, use it for choosing a value (that is a select or segmented control), or let it be the only way to reach a frequent action.

Tokens: `surface-raised`, `line` (border and divider), `shadow-float`, `radius-md`, `ink` / `ink-secondary` (label, icon), `error` (destructive), `surface` (hover), `surface-sunken` (pressed), `space-2`–`space-5`, the `body` type style, `focus`.
