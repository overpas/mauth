# EmptyState
What a list, table or pane shows when there is nothing in it: a short title, a reason or a next step, and at most two actions.

**Provide** `title` (say what is empty, plainly: "No notes yet", "Nothing matches"), and optionally `description` (one sentence: why, or what to do), `actions` (a primary Button and at most one secondary), `icon` (an icon name or node; the default is the small Flatbird mark, and `false` hides it), and `framed` (a dashed `line-strong` frame, for an empty region inside a page rather than a whole empty page).

**Tone** — plain and a little warm; never apologetic, never an exclamation mark. The mark appears here and on first-run screens only; it is not decoration for every empty list.

Tokens: `ink-secondary` (icon and description), `title-3`, `body-small`, `space-10`, `radius-lg`.
