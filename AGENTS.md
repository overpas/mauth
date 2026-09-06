# AGENTS.md

## Init

Always invoke /who-am-i skill at the start of a dialog/chat/thread

## Constitution

`.specify/memory/constitution.md` holds the non-negotiable principles of the project, and it
overrules this file.
Read it before you write a spec, a plan, or code. When a task conflicts with a principle, propose an
amendment - do not work around it.

## Spec-kit

Every feature runs the full path, and no stage is skipped: `/speckit-specify`, `/speckit-clarify`,
`/speckit-plan`, `/speckit-checklist`, `/speckit-tasks`, `/speckit-analyze`, `/speckit-implement`,
`/speckit-converge`. Repeat implement and converge until converge reports Converged.

`/speckit-implement` is the one stage no one invokes: `product-engineer` carries it out by
dispatching one `coder` per task.

The constitution names the stages and this file names the commands, so upgrading spec-kit changes
this list and not the rule.

Two stages leave no artifact to check. `/speckit-specify` writes `checklists/requirements.md`
itself, so that file never proves `/speckit-checklist` ran, and `/speckit-analyze` writes no file
at all. Read the transcript, not the feature directory, to tell what ran.

A completed `specs/` directory is an immutable record. New work opens a new numbered directory.

Debt against a constitution constraint is recorded as a file under `.debt/`, and closing it deletes
the file.

## General

### Do

- Use ASD-STE100
- Be concise
- When presenting any information to the user, when breaking it down, you should use 1-4 base
  elements/points. It pertains to explaining what you did, explaining different options to choose,
  or anything else. Any complex piece of information should consist of 1-4 root level elements,
  which in their turn can be expanded or broken down further, if prompted or required.
- Reinvoke /who-am-i when the work changes kind. An informational thread that turns into code, a
  spec, or a refactor needs the role reselected before the first edit.
- In a git worktree, search with `codegraph explore -p <worktree> "..."`. The
  `codegraph_explore` MCP tool is bound to the main tree and never sees the worktree. Reach for
  it before `cat`, `find` or `grep`.
- If you do create new files, always git add them

### Don't

- Be verbose
- Write any comments in the code

## Self-editing

When editing .md files, including this file:

- Use 1-3 sentences per entry: the gist of the matter, not the reasoning. When a change sets a
  convention, propose the edit unprompted, in the same turn.
- When creating a new skill, a subagent description, or whatever related to the agentic setup, first
  check for templates
- Only make additions to the agentic setup docs if: 1) it is required by the current setup
  explicitly; 2) you can provide strong arguments that not having them will hinder or disrupt the
  project in any way
- After editing .md files of agents or skills, run
  `uv run --with pyyaml python scripts/convert-claude.py` to generate equivalent config for .codex,
  and stage the files
