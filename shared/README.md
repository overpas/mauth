# shared

The application shell. It holds the composable root, the Decompose root component and its navigation
stack, and the dependency graph that aggregates every `core:*` and `feature:*` contribution. It is
also where each feature's navigator interface is implemented, so no feature ever names another.

The three platform entry points call it, and it depends on every other module. A rule belonging to
one feature does not belong here.
