# Toast
A one-line confirmation that floats briefly over the screen after an action, then leaves on its own.

**Provide** `children` (what is now the case, in a few words: "GitHub code copied", "Note saved"), and optionally `icon` (an icon name; default `check`; `false` hides it), `action` (one ghost `Button`, such as Undo), `placement` (`top` default · `bottom` · `inline` for mockups and docs), and `onClose` with `duration` (milliseconds before it leaves; default 2000; `null` keeps it until closed).

**Use it** to confirm something the person just did that has no other visible result: a copy, a background save, an undo. Name the thing and stop there. It carries no tone and is never the only record of an error or of anything the person must act on; that is a `Banner`, `Callout` or `InlineMessage`. One at a time: a new toast replaces the current one in place and restarts its timer, with no second entrance.

**Platform** — iOS has no system confirmation, so use this one at the top, below the safe area, where iOS shows its own. On Android 13 and later the system already confirms clipboard copies, so show nothing for a copy there; use this toast for other confirmations and for copies on Android 12L and earlier, or the platform's Snackbar at the bottom (`placement="bottom"`) styled from the same tokens. On the web, top centre.

**Motion** — enters over `duration-base` with `ease-standard`, 8px from its edge; holds about two seconds; leaves over `duration-quick` with `ease-exit`, 4px back towards the edge. With reduced motion it only fades.

**Don't** colour it by status, stack several, add a close button, give it more than one action, or end it with a full stop or an exclamation mark.

Tokens: `surface-raised`, `line-strong` (border), `ink`, `shadow-float`, `radius-full`, `size-touch` (height), `space-4`/`space-5`, the `button` type style, `duration-base`/`duration-quick`, `ease-standard`/`ease-exit`.
