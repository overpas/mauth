# AGENTS.md

## General

### Do

- Use ASD-STE100.
- Be concise.
- When presenting any information to the user, when breaking it down, you should use 1-4 base
  elements/points. It pertains to explaining what you did, explaining different options to choose,
  or anything else. Any complex piece of information should consist of 1-4 root level elements,
  which in their turn can be expanded or broken down further, if prompted or required.
- Always start work in a new git worktree and a new git branch from the current branch. Obey
  "Git worktrees".
- Don't leave any files unstaged and uncommitted. Either stage and commit or add to `.gitignore` if
  it makes sense.
- In a git worktree, search with `codegraph explore -p <worktree> "..."`. The
  `codegraph_explore` MCP tool is bound to the main tree and never sees the worktree. Reach for
  it before `cat`, `find` or `grep`.

### Don't

- Be verbose
- Write any comments in the code

## Git worktrees

While the work continues, the user workspace must not change. When the work is done, it is a branch
that the user checks out and merges on demand.

- Create the worktree next to the workspace, on a new branch from the current branch:
  `git worktree add -b <branch> ../mauth-<branch> HEAD`. A worktree in the repository shows in the
  workspace `git status`, and `EnterWorktree` alone branches from `origin/main`; enter it with the
  tool's `path` parameter.
- Copy `local.properties` into the worktree before an Android build.
- At the end commit all the work, then `git worktree remove <path>` and `git worktree prune`. Keep
  the branch, do not merge it, and report its name.

## Self-editing

When editing .md files, including this file:

- Use 1-3 sentences per entry: the gist of the matter, not the reasoning. When a change sets a
  convention, propose the edit unprompted, in the same turn.
- Never write in the first person. Use "the user", "the workspace" or the imperative.
- When creating a new skill, a subagent description, or whatever related to the agentic setup, first
  check for templates
- Only make additions to the agentic setup docs if: 1) it is required by the current setup
  explicitly; 2) you can provide strong arguments that not having them will hinder or disrupt the
  project in any way
