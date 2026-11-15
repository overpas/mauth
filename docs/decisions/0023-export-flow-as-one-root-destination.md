# 0023. Export flow as one root destination

- Status: accepted
- Date: 2026-11-15
- Feature: account-export

## Context

The export has three screens (Pick, Choose, Codes) and a warning sheet. Choose and Codes share the
accounts with their secrets, which must stay in memory and never reach the state keeper. No feature
may depend on another feature, so the export cannot live in `:feature:add:importing`.

## Decision

A new `:feature:export` module, with `tags` and `ui-test`, is one root destination
`Config.Export` with `RootExportNavigator`. Its component owns an inner child stack (Pick, Choose,
Codes) with no serializer and a child slot for the warning sheet. A session store in the
`InstanceKeeper` loads the accounts from `OtpDb`, keeps the ticks and builds the transfer codes.
After process death the export starts again at Pick. This is the pattern of ADR 0017.

## Alternatives

- Three root destinations with the ticked account ids in the configs: three root configs and
  navigators, the counts computed twice, and a second pattern beside ADR 0017.

## Consequences

- Root gets one destination, one child builder and one navigator.
- `AccountsNavigator` gets `navigateToExport()`.
- Process death drops the ticks.
