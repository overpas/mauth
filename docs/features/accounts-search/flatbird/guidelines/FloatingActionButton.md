# FloatingActionButton
The one primary action of a long, scrolling list, floating in the bottom-right corner: icon and label at the top of the list, the icon alone once it scrolls.

**Provide** `icon` (an icon name, usually `plus`), `label` (required: a verb first, "Add account"; the visible text when extended and the accessible name when compact), `extended` (true while the list is at its very top, false as soon as it scrolls), and `onClick` or `href`.

**Behaviour** — extended, it is a `size-fab` pill with a 20px icon and the label; compact, a `size-fab` circle with a 24px icon. The change animates over `duration-base` with `ease-standard`: the label slides shut and fades, the icon grows. With reduced motion the label only fades. It sits `space-4` from the side and `space-8` above the bottom safe area, over the content, with `shadow-float` because it is momentarily above the page. Hide it while it would make no sense, such as while a search is typed.

**Use it** only when a screen is one long list whose bottom bar would cost rows, at most one per screen. Otherwise the primary action is a full-width `Button` at the bottom (Layout).

**Don't** colour it `ember`, add a second floating button, put it over a sheet, or leave the list without `size-fab` plus `space-8` plus `space-4` of room below its last row.

Tokens: `ink` (fill), `ink-inverse` (icon and label), `shadow-float`, `radius-full`, `size-fab`, `size-icon`, `space-5`/`space-6`, the `button` type style at 16px, `duration-base`/`duration-quick`, `ease-standard`/`ease-exit`, `focus` ring.
