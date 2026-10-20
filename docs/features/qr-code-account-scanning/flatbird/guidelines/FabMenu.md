# FabMenu
The floating action button of a list screen, opened into two to four related ways to do its one action ("Scan QR code", "Enter manually"), with the button turned into a close button.

**Provide** `label` (required: the button's visible text when closed and the menu's accessible name, "Add account"), `items` (each `{ label, icon, onSelect }` or `href`, a verb first in sentence case, every item with an icon), `open` and `onOpenChange` (controlled), and optionally `icon` (default `plus`), `extended` (as `FloatingActionButton`: the pill at the top of the list, the circle once it scrolls), `closeLabel` (default "Close menu") and `inline` for mockups and docs.

**Behaviour** — closed, it is a `FloatingActionButton` in every way. A tap opens the menu: a `scrim` covers the screen, the items rise above the button, right-aligned, `space-3` apart and `space-4` above it, and the button becomes a `size-fab` circle with the `close` icon, `aria-expanded="true"`. Each item is a `size-control-lg` pill: `surface-raised`, a `line-strong` border, `shadow-float`, the label then the icon in `ink-secondary`, so the icons line up over the button. Choosing an item, a tap on the scrim or on the button, back or Escape closes it. List the items top to bottom with the one used most last, nearest the thumb.

**Use it** when the screen's one floating action has two to four ways to start it and none of them is a separate task; each item opens its own screen or sheet. With only one way left on a platform (desktop has no camera, so no scan), keep the plain `FloatingActionButton` there and go straight to that way.

**Platform** — on Android build it with Material 3's `FloatingActionButtonMenu` and `ToggleFloatingActionButton`, styled from these tokens; on iOS draw the same shapes over a dimming view, not a context menu. Back (predictive back on Android) closes it before it leaves the screen.

**Motion** — the scrim fades in and the items rise 8px and scale from 96% over `duration-base` with `ease-standard`, the nearest first, 24ms apart; the icon turns a quarter as it becomes `close`. It closes with a `duration-quick` fade. With reduced motion, a fade only.

**Don't** put a destructive or a settings item in it, nest a second level, use more than four items (that is a screen), use it as a general "more" menu (that is `Menu`), or show it over a sheet.

Tokens: `ink` / `ink-inverse` (button), `surface-raised`, `line-strong`, `ink` and `ink-secondary` (items), `scrim`, `shadow-float`, `radius-full`, `size-fab`, `size-control-lg`, `size-icon`, `space-3`–`space-5`, `space-8`, the `button` type style at 16px, `duration-base` / `duration-quick`, `ease-standard` / `ease-exit`, `focus`.
