# 0023. Export flow as one root destination

- Status: accepted
- Date: 2026-11-15, amended 2026-11-16
- Feature: account-export

## Context

The export has three screens (Pick, Choose, Codes) and a warning sheet. Choose and Codes share the
accounts with their secrets, which must stay in memory and never reach the state keeper. No feature
may depend on another feature, so the export cannot live in `:feature:add:importing`.

## Decision

A new `:feature:export` module, with `tags` and `ui-test`, is one root destination
`Config.Export` with `RootExportNavigator`. A session store in the `InstanceKeeper` loads the
accounts from `OtpDb`, keeps the ticks, builds the transfer codes and holds the current step (Pick,
Choose, Codes) and whether the warning sheet shows. The component exposes only its state; the UI
shows the step and the sheet from it, and system back goes to the store as an intent. After process
death the export starts again at Pick.

Amendment: the first version had an inner child stack and a child slot on the component, as in
ADR 0017. That breaks the architecture rule that a component exposes at most one observable state
and one events property, so the step and the warning moved into the store state.

## Alternatives

- Three root destinations with the ticked account ids in the configs: three root configs and
  navigators, the counts computed twice, and a second pattern beside ADR 0017.
- An inner child stack and a child slot on the component: two more public properties than the
  architecture rule allows.

## Consequences

- Root gets one destination, one child builder and one navigator.
- `AccountsNavigator` gets `navigateToExport()`.
- Process death drops the ticks.
- The inner screens change with no Decompose stack animation.
