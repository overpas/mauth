# AGENTS.md

<!-- agent-kit:begin -->
## General

### Do

- Use ASD-STE100.
- Be concise.
- When presenting any information to the user, when breaking it down, you should use 1-4 base
  elements/points. It pertains to explaining what you did, explaining different options to choose,
  or anything else. Any complex piece of information should consist of 1-4 root level elements,
  which in their turn can be expanded or broken down further, if prompted or required.
- Always start work in a new git branch from the base branch, unless the user names another base
  branch. Obey "Git".
- Don't leave any files unstaged and uncommitted. Either stage and commit or add to `.gitignore` if
  it makes sense.
- Before planning a change, read the decision records in `docs/decisions/` that concern it. Write
  records there only in the technical design step of the feature factory, or when the user asks
  for a change to a record. A change to an accepted record keeps each decision and each rejected
  alternative.

### Don't

- Write any comments in the code. This rule overrides the comment rules of plugin skills.

## Docs

Applies to every markdown file in the repo that agents read: guidelines, skills, agents, hook and
workflow text, templates, specs, designs, decisions and investigations. Memory follows the same
writing rules, but it may keep names, versions and dated facts when they are the lesson.

- Write each claim as an invariant, as current state or as an assumption. An invariant says what
  must stay true, why, and its source: a user decision, an external constraint or a dated
  measurement; a reason that no record supports is marked "Why (inferred):". Current state is left
  to the code: specs, designs, decisions and investigations name code only in general terms, except
  the check in "Enforced by", and a guideline may name the code that its rule requires. An
  assumption binds nothing until the user confirms it.
- Before each sentence, ask: if the code changed this detail and each test and each behavior that
  the user sees stayed the same, would the doc be wrong? If yes, delete the sentence.
- A rule states its purpose first, then the means, and its scope or exit condition when it is not
  permanent. The case that caused it is an example, not the scope; session history, quotes and
  dates go to the commit message.
- When reading, rank the user's current words first, then recorded user decisions and the checks
  that enforce them, then code, then invariants with a reason; the rest is a hint, never a
  requirement. A spec, a design or a decision that comes before the code is the target, and the
  code follows it; a doc that describes existing code and disagrees with it is wrong, so flag the
  mismatch and do not change the code to match the description.
- Apply a rule by its purpose. When the letter and the purpose disagree, ask; an agent that cannot
  ask follows the letter and reports the conflict in its result. Where no rule applies, decide.
- When an invariant matters, enforce it in a test, a type, a lint rule or a hook, and name that
  check in the doc. Unenforced prose is softer and reads as such.
- Cite another doc; do not copy its text, because copies drift and gain authority.
- Create or expand a doc only when the user or a workflow step asks for it; memory follows its own
  rules. Prefer deleting a stale sentence to adding one.
- A lesson from one session goes to memory first, with the purpose first and the case as an
  example. It becomes a guideline only when it recurs and the user confirms the distilled text;
  merge it into a rule with the same purpose where one exists.
- `scripts/docs-lint.py` flags candidates: code names, counts, versions, "currently", transcript
  residue and rules with no reason; treat each one as a question. Its reference checks (a missing
  "Enforced by" test, a source that is not permitted, a broken link) are exact: fix each one.

## Git

- Work only in a linked worktree under `.claude/worktrees/`, never in the main checkout. Parallel
  sessions in one checkout break each other's branches and uncommitted changes.
- If the session is in the main checkout, call `EnterWorktree` first. If it is already in a
  worktree, stay there and do not create a nested worktree.
- The base branch is `baseBranch` in `.agent-kit/config.json`, else `main`. Each base and merge
  target of the kit rules is this branch, so that a project that develops on another branch has no
  rule that conflicts with it.
- In the worktree, create a new branch from the base branch (or the base branch that the user
  names): `git checkout -b <branch> <base branch>`.
- One branch per session, unless the user deviates from initial topic - in this case ask the user if
  you should continue working in the same branch or create a new one.
- At the end commit all the work. Keep the branch and report its name. Do not merge it, unless the
  user calls the branch-merging skill.
- Fixes, corrections, improvements belong in the same branch.

## Agent kit

- The workflows, agents, skills, hooks and agent scripts come from the agent kit, so that each
  project that uses the kit runs the same process. `.agent-kit/answers.yml` records the kit version.
- Kit-owned files are byte-identical in each project: change them in the kit repository, release
  a version and run `uvx copier update -a .agent-kit/answers.yml --vcs-ref <tag>`. Enforced by:
  `.agent-kit/check.py`, which the pre-commit hook and the integrity gate run.
- The project gives its stack details in `.agent-kit/config.json`, `.agent-kit/demo.md`, the
  code-conventions skill and the part of AGENTS.md after the kit block.

## Guideline files

- AGENTS.md, CLAUDE.md, `.claude/agents/`, `.claude/skills/`, `.claude/hooks/`,
  `.claude/workflows/`, `.claude/settings*.json`, `.agents/`, `.skills/`, `.codex/`,
  `.claude-plugin/` and `.agent-kit/` are read-only for agents. A PreToolUse hook denies writes to
  them.
- Do not change a guideline to fit the task. When the code breaks a guideline, fix the code or ask
  the user.
- When a change sets a convention, propose the text in chat. The user runs `/edit-guidelines` to
  allow the edit for one turn.
<!-- agent-kit:end -->

## Project

- Don't suppress static analysis findings with `@Suppress` and don't baseline them.
- Don't weaken the detekt rules configuration without an explicit user request.

## Setup

- The external skills are plugins from `.claude-plugin/marketplace.json`, pinned to commits. On a
  new machine trust the folder, then run `claude plugin install <skill> --scope project` for each.
- Install gitleaks (`brew install gitleaks`). The pre-commit hook and the feature-factory integrity
  gate fail without it.
- Set the pre-commit hook as README.md tells. It runs `.agent-kit/hooks/pre-commit`.

## Verification

### L1: Static analysis

```shell
./gradlew detekt # runs automatically on pre-commit
./gradlew lint # android lint, all checks on, warnings are errors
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
./scripts/desktop-e2e.sh # runs the desktop app offscreen on the JVM, needs no device
./scripts/android-e2e-test.sh # boots, configures and stops its own headless emulator
./scripts/ios-e2e.sh # runs on iOS simulator
```

Set `E2E_VISUAL=1` on the Android or iOS script to show the emulator or simulator window during
the run.

The e2e scripts share one device lock across all worktrees, so a second run waits until the first
one ends. Close the emulator/simulator before running the other platform e2e tests because of RAM
constraints.

### L6: Scripts and hooks

Run when `scripts/`, `.claude/hooks/`, `.claude/workflows/` or `.agent-kit/` change; they guard the
verification tooling itself.

```shell
python3 -m unittest discover -s scripts/tests
```

### L7: Run configurations

Run when `.run/` or a run script changes. Boots its own emulator and a simulator.

```shell
./scripts/run-configs-smoke.sh
```
