# AGENTS.md

## General

### Do

- Use ASD-STE100.
- Be concise.
- When presenting any information to the user, when breaking it down, you should use 1-4 base
  elements/points. It pertains to explaining what you did, explaining different options to choose,
  or anything else. Any complex piece of information should consist of 1-4 root level elements,
  which in their turn can be expanded or broken down further, if prompted or required.
- Always start work in a new git worktree and a new git branch from `develop`, unless the user
  names another base branch. Obey "Git".
- Don't leave any files unstaged and uncommitted. Either stage and commit or add to `.gitignore` if
  it makes sense.
- In a git worktree, search with `codegraph explore -p <worktree> "..."`. The
  `codegraph_explore` MCP tool is bound to the main tree and never sees the worktree. Reach for
  it before `cat`, `find` or `grep`.

### Don't

- Write any comments in the code

## Git

While the work continues, the user workspace must not change. When the work is done, it is a branch
that the user checks out and merges on demand.

- Create the worktree next to the workspace, on a new branch from `develop` (or the base branch
  that the user names): `git worktree add -b <branch> ../mauth-<branch> develop`. A worktree in the
  repository shows in the workspace `git status`, and `EnterWorktree` alone branches from
  `origin/main`; enter it with the tool's `path` parameter.
- Copy `local.properties` into the worktree before an Android build.
- At the end commit all the work, then `git worktree remove <path>` and `git worktree prune`. Keep
  the branch, do not merge it, and report its name.

## Verification

### L1: Static analysis

```shell
./gradlew detekt # runs automatically on pre-commit
```

### L2: Unit tests

For quick feedback run specific tests instead of all tests.

```shell
./gradlew allTests # unit tests on all targets. no need to run per platform if this passes
./gradlew testAndroidHostTest # android tests
./gradlew jvmTest # jvm tests
./gradlew iosSimulatorArm64Test # ios tests
```

### L3: UI tests

Compose UI tests are required when a UI functionality is added or modified.

Compose UI tests are run with the same commands as the unit tests.

### L4: Test coverage

```shell
./gradlew koverVerify
```

### L5: E2E tests

E2E tests are required when a UI functionality is added or modified.

```shell
./scripts/android-e2e-test.sh # needs a connected emulator or a device
./scripts/ios-e2e.sh # runs on iOS simulator
```

Warning: do not run platform e2e tests in parallel because of RAM constraints. Free the resources by
closing the emulator/simulator before executing the other platform e2e tests.

## Self-editing

When editing .md files, including this file:

- Use 1-3 sentences per entry: the rule, plus a short reason when the reason is not obvious. When
  a change sets a convention, propose the edit unprompted, in the same turn.
- Never write in the first person. Use "the user", "the workspace" or the imperative.
- When creating a new skill, a subagent description, or whatever related to the agentic setup, first
  check for templates
- Only make additions to the agentic setup docs if: 1) it is required by the current setup
  explicitly; 2) you can provide strong arguments that not having them will hinder or disrupt the
  project in any way
