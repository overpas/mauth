# Contract: Adding a root destination

Internal to the `shared` module. The audience is a maintainer adding a destination.

## Steps

1. Add a subtype to `DefaultRootComponent.Config`.
2. Add a `@Provides @IntoMap @ClassKey(Config.YourThing::class)` function in `AppGraphProviders`
   returning a `RootChildBuilder` that builds it.

That is the whole list. `DefaultRootChildFactory` is not edited, and neither is any other
destination. Principle VI requires exactly this: "adding one MUST touch only that member and the
single place it registers".

## Rules for a builder

- It is called only for its own configuration. The registry has already selected it, so a builder
  MUST NOT check which configuration it was handed.
- It MUST NOT branch on configuration type.
- It receives the `ComponentContext` for the child and the `RootGraphProviders` of the live root
  graph.
- Every declaration stays `internal` (Principle III).

## Failure

A configuration with no registration fails at lookup, and the message names the key. It is a wiring
bug, so it surfaces where it happens rather than as an absent screen.

## The trade this makes

The compiler no longer forces you to handle a new configuration, because there is no exhaustive
`when` left to break. That guarantee is traded for the one Principle VI asks for: a destination
that joins by registering itself, touching nothing that already exists. A registration you forget
fails at the moment the destination is opened, with its name in the message.
