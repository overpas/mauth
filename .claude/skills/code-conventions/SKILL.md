---
name: code-conventions
description: The conventions every change in this repo must meet - code, tests, architecture and resources. Use before writing or reviewing production code, a test, a module, a build file or a string in this project.
---

# Code conventions

The rules this project holds every change to. They sit under the constitution
(`.specify/memory/constitution.md`), which overrules them.

## Input

The change you are about to write, plan or review.

## Output

Code, tests and artifacts that meet these conventions, with no rule restated at the call site.

## Always

- Be concise.
- Write no comments in the code. Names carry the meaning (constitution, Principle I).
- Write tests first, code second. End-to-end tests are the one exception.
- Never name a piece of UI `…Screen`. What fills a phone display is a pane of a tablet layout, so
  name it after what it shows: `AddManualUi`, `MainMenuTags`, `OtpPage`.
- `git add` any file you create, as soon as you create it. New files left untracked are
  invisible to `git diff` and easy to lose. Whether you also commit is your agent's own rule.

## What to read

| If you are about to | Read |
|---|---|
| Write or change production code | `references/code.md` |
| Write, place, or run a test | `references/testing.md` |
| Add or wire a module, feature, or navigator | `references/architecture.md` |
| Add, move, or fix a dependency injection binding | the /metro-di-wiring skill |
| Edit a build file or the version catalog | `references/gradle.md` |
| Add a string, a test tag, or an icon glyph | `references/resources.md` |

Read only the rows that apply. A row you skipped is a rule you still owe.
