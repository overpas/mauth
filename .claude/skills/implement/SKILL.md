---
name: implement
description: Run the short form of the feature factory for a small change or a refactoring - plan in plan mode and settle the open decisions with AskUserQuestion, then hand off to the feature-build workflow, which implements, verifies, reviews the change and builds a showcase of its essential parts without the user. No brainstorm, specs, UI design or technical design. Use only when the user calls /implement.
argument-hint: "<change intent>"
disable-model-invocation: true
---

# Implement

Take a change intent to a reviewed, committed branch and a local showcase. Steps 1 and 2 need the
user. After the hand-off in step 3, no step asks the user anything.

## Terms

- `<slug>`: the change name in lowercase words joined by hyphens, made from the intent.
- Feature factory templates: [../feature-factory/references/templates.md](../feature-factory/references/templates.md).
  They hold the gate catalog and the workflow `args`.

## 0. Set up

- Invoke `code-conventions`.
- Obey the Git rules of AGENTS.md: enter a worktree if the session is in the main checkout, then
  create the branch `<slug>` from `main`, or from the base that the user names.

## 1. Scope check

- `/implement` writes no spec and no decision record. When the intent adds a new screen or a new
  flow, or meets a technical design trigger of `/feature-factory` (a new library or Gradle plugin, a
  new architecture approach, a new module, a schema change or a migration, a security or crypto
  change, a root navigation or DI graph change), recommend `/feature-factory` with AskUserQuestion.
  Continue only when the user chooses to.

## 2. Plan

- Call EnterPlanMode.
- Explore with CodeGraph and the code-conventions references. Read the records in `docs/decisions/`
  that concern the change. Find facts in the code instead of asking for them.
- Ask each open decision with AskUserQuestion: the context in the question, the real options, the
  recommended option first. Continue the rounds until no decision is open.
- Write the plan in the plan file from the template below. Never write it inside the repository and
  never commit it.
- Choose the gates from the catalog. `integrity` is always mandatory. Added or changed UI makes
  `unit`, `e2e-desktop`, `e2e-android` and `e2e-ios` mandatory.
- Get approval with ExitPlanMode.

## 3. Hand-off

1. Run `python3 scripts/feature-factory/gates.py preflight --demo <platforms> <gates>`. On
   `env-error`, tell the user what to fix and continue only when the user confirms.
2. If the session is in manual permission mode, tell the user that the agents can stop on
   permission prompts, and recommend auto mode.
3. `baseSha` is `git rev-parse HEAD`. There is nothing to commit before the build.
4. Call the Workflow tool with `name: "feature-build"` and the `args` from the templates, with
   `kind: "change"` and without `featureDir` and `artifacts`. Pass the full plan text, and the
   Demo section of the plan as `demo.spec`.
5. Tell the user that no more input is necessary, that `/workflows` shows the progress, that a UI
   showcase uses and stops the emulator and the simulator, and that nobody may change the worktree
   until the run ends.

## 4. Completion

Do step 6 of `/feature-factory`, with one difference: a request that changes the scope is not a
defect. Make a new plan for it in step 2.

## Plan template

```markdown
# <Change name>: plan

## Approach

<The shape of the change in a few sentences.>

## Slices

1. <Observable increment>. Test: <file and expected failure>. Code: <files>. Check: `<focused command>`.

## Assumptions

- Assumed: <decision taken without the user>, or none

## Mandatory gates

<Gate IDs from the catalog, with the reason for each gate that is not always mandatory.>

## Protected-path exceptions

<Paths that the user approved for change, or "none".>

## Demo

- ui: added | changed | none
- Essential changes, 2 to 5: <code place or screen>: <why it matters>.
- <Changed screen>: Android test `<fully.qualified.Class>[#method]`, iOS test
  `iosAppUITests/<Class>/<testMethod>`, and the E2E tests that drive it on the base commit.
- Video: <the flow to show as a video>, or none.
```
