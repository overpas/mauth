# Sheet
A panel that rises from the bottom of a phone screen over a scrim, for a confirmation or a short task that must be finished or dismissed before going on; from `bp-medium` the same component becomes a centred dialog.

**Provide** `title` (for a confirmation, the question itself: "Remove GitHub from mAuth?"), `children` (one or two short paragraphs: what happens, what is kept, and that it can't be undone when it can't), `actions` (large, full-width Buttons: the safe one first and the action second, so the action sits nearest the thumb), and `onClose`, wired to a tap on the scrim, the back gesture and a swipe down. Optionally `handle: false` to hide the drag handle, `aria-label` when there is no title, and `inline` to draw it in the flow for mockups and docs.

**Use it** for destructive confirmations and for small focused tasks (two or three fields, a short choice) on compact screens. Name what will be destroyed in the title and on the action button ("Remove from mAuth", never "OK" or "Yes"); the action is a `danger` Button when it destroys something, `primary` otherwise. One sheet at a time; a sheet never opens another.

**Platform** — on Android build it with Material's `ModalBottomSheet`; on iOS a sheet with a medium detent, styled from these tokens. Both keep the handle, the 24px top corners and the stacked buttons, so the two apps behave alike. From `bp-medium` it is a centred dialog 480px wide with `radius-lg` corners and the buttons in a row, the action on the right.

**Motion** — the scrim fades in while the sheet slides up over `duration-slow` with `ease-standard`; it leaves faster, with `ease-exit`. With reduced motion, both fade.

**Don't** stack sheets, put a close button in the corner when Cancel is there, fill it with long content (that is a pushed screen), or use it for something the person did not ask to start.

Tokens: `surface-raised`, `scrim`, `shadow-sheet`, `radius-xl` (top corners), `radius-lg` (dialog), `line-strong` (handle), `ink` (title), `ink-secondary` (body), `space-2`–`space-6`, the `title-2` and `body` type styles, `duration-slow`, `ease-standard` / `ease-exit`.
