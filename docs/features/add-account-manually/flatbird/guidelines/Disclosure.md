# Disclosure
A row that shows or hides a section of a page in place: closed it says what is inside, open it reveals the content right below.

**Provide** `title` (a noun phrase: "Additional properties"), `summary` (one line of the current values, so a closed section is never a mystery: "TOTP · SHA-1 · 6 digits · 30 s"), the content as `children`, and either `defaultOpen` or `open` with `onToggle(next)`.

**Use it** to keep rarely changed settings out of the way in a form or a details page — advanced options most people leave at their defaults. The content it reveals is ordinary page content (fields, text, a list) on the same `surface`, laid out as if the section were always there. Everything inside must still have sensible defaults, because many people will never open it.

**Rules** — the whole row is the target; the chevron turns over `duration-base` when it opens; the section is separated by `line` hairlines above and below, never boxed in a `Card`, and consecutive disclosures share one rule. Closed by default unless something inside needs attention, such as a field with an error, in which case it opens.

**Platform** — iOS: `DisclosureGroup` in a form; Android: an expandable row (a list item with a trailing chevron that reveals content below). Style both from these tokens.

**Don't** nest disclosures, hide anything required to finish the task, or use it for navigation (a row that goes somewhere else is a `ListItem` with a chevron pointing right).

Tokens: `line` (rules), `ink` (title, `body-strong`), `ink-secondary` (summary, `body-small`; chevron), `size-list-row` (row height), `space-2`–`space-6`, `duration-base`, `ease-standard`, `focus`.
