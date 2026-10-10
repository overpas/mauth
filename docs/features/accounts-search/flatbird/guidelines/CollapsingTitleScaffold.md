# CollapsingTitleScaffold
The top of a long, scrolling screen: a large title that scrolls away and leaves a solid bar with the title in small type.

**Provide** `title` (the screen name, a noun: "Accounts"), `collapsed` (true once the large title has scrolled out of view; the consumer reads the scroll position), and optionally `action` (one `IconButton` at the end of the bar, such as search) and `children` (what sits under the large title and scrolls with it: a `SearchField`, a one-line hint).

**Behaviour** — at rest the title is `title-1` on the page ground with no bar. Once collapsed, a bar of `size-touch` below the safe area fades in over `duration-base`: `surface`, a `line` hairline at its foot, the title in `title-3` at the centre, the action at the end. A search action scrolls back to the top and focuses the `SearchField`. With reduced motion the bar appears without a fade.

**Use it** for screens that are one long list. Short screens and forms keep a plain title.

**Don't** put more than one action in the bar, add a back button to a top-level screen, or use a shadow under the bar; the hairline is the edge.

Tokens: `surface`, `line`, `ink`, `title-1`, `title-3`, `size-touch`, `space-2`–`space-4`, `duration-base`, `ease-standard`.
