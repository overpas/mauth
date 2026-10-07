# 0008. HiddenAbstraction is active with error severity

- Status: accepted
- Date: 2026-10-07

## Context

The custom rule sets 0.3.0 add `HiddenAbstraction`. It reports a class, an object or the top level
of a file that has more helper functions than entry points. A helper is a function with a body that
the same scope calls. The rule needs type resolution. On the first run it reported 13 places, most
of them in the eval runner.

## Decision

The rule is active with the default error severity in the type-resolution config. The code was
changed to satisfy it, without suppressions or a baseline. The fixes inline one-line helpers, move
helpers to the types or files that they concern, and split large classes into small collaborators.

## Alternatives

- Inactive: keeps the code as it is, but large classes with many private helpers stay unreported.
- Warning severity: shows the findings, but does not stop new ones.

## Consequences

Files hold fewer functions, and some features are spread over more small files and classes. A scope
can not grow private helpers past its entry points. Each top-level function that a class in the same
file calls counts as a helper of the file.
