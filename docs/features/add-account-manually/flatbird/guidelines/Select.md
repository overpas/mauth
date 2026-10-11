# Select
A field that shows one chosen value and opens a list below it to change it, for a choice from a fixed set that does not need to be visible all the time.

**Provide** `options` (`{ value, label, disabled? }`), `value` and `onChange(next)`, a `label` (a noun: "Digits", "Sync every") or an `aria-label`, and optionally a `hint`, a `placeholder` for when nothing is chosen yet, `size` (`md` 40px · `lg` 48px on touch layouts), `disabled`, and `defaultOpen` for mockups and docs.

**Write** option labels the way a person would say them, with units after numbers: "30 seconds", not "30"; "6 digits" in the summary but "6" in a list whose label already says Digits.

**Use it** for a value with more than four options, long labels, or a sensible default most people never change (code length, refresh period, sort order). Two to four short options that people do change belong in a `SegmentedControl`; on/off is a `Switch`.

**Behaviour** — tapping the field opens the list just below it, the same width, with the chosen option marked by `ember-soft` and a check. Choosing an option, tapping outside or Escape closes it. The list scrolls past six options.

**Platform** — Android: Material's exposed dropdown menu (a read-only field with `ExposedDropdownMenuBox`); iOS: a pull-down button menu anchored to the field. Style both from these tokens so the closed field matches `TextField` and the open list matches `Menu`.

**Don't** use it for actions (that is a `Menu`), for a single option, or for free text with suggestions.

Tokens: as `TextField` for the closed field (`surface-raised`, `line` → `ink` when open, `radius-md`, the `label`, `body` and `caption` styles); as `Menu` for the list (`surface-raised`, `line`, `shadow-float`, `radius-md`); `ember-soft` and `ember` for the chosen option; `duration-base`.
