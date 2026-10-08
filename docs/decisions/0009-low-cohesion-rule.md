# 0009. LowCohesion is active with error severity outside tests and page objects

- Status: accepted
- Date: 2026-10-08

## Context

The custom rule sets 0.4.0 add `LowCohesion`. It reports a class or an object whose properties and
the functions that use them form more than one unrelated group. The rule needs type resolution. On
the first run it reported 13 classes: 5 page objects, 6 test classes and 2 production classes. A page
object groups each screen element with its own actions, and a test class keeps its fixture apart
from the test cases, so both report by design.

## Decision

The rule is active with error severity in the type-resolution config. It excludes the test source
sets and the page-object modules, with the same paths as the other rules that skip test code. The
production findings were fixed without suppressions or a baseline: the worktree naming of an eval
run moved to its own class, and the test executor scope keeps its state and records in one store.

## Alternatives

- Active everywhere: forces page objects to split per screen element and test classes to drop
  their fixtures.
- Warning severity: shows the findings, but does not stop new ones.
- Inactive: classes with unrelated responsibilities stay unreported.

## Consequences

A production class can not hold unrelated groups of members, so new responsibilities go to new
classes. Test code and page objects are not checked.
