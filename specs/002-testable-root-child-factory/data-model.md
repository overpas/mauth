# Data Model: Testable Root Child Factory

This feature moves construction. It adds no stored data, no serialized form, and no state machine.
The entities below are code constructs.

## RootChildBuilder

Builds one root destination. New, `internal`, in
`shared/src/commonMain/kotlin/by/overpas/mauth/di/RootChildBuilder.kt`.

| Member | Shape |
|---|---|
| `build` | `(ComponentContext, RootGraphProviders) -> RootComponent.Child` |

**Rules**
- One implementation per destination. Two exist at the start, so Principle IV's bar is met without
  counting the fakes.
- An implementation MUST NOT branch on configuration. The registry has already selected it.
- All builders share this one type deliberately. That is what lets them arrive as a collection,
  which Principle VI requires of collaborators that share a type.

## Root child registry

The collection the factory looks up in. Not a declared type — it is the
`Map<KClass<*>, RootChildBuilder>` Metro assembles from the `@IntoMap` providers.

| Aspect | Value |
|---|---|
| Key | `KClass` of the `Config` subtype, from `@ClassKey` |
| Value | That destination's `RootChildBuilder` |
| Population | `@Provides @IntoMap @ClassKey(...)` in `AppGraphProviders`, one per destination |
| Miss | `getValue` throws, and the message names the key (FR-004) |

Adding a destination adds one provider and nothing else. No existing construct is edited, which is
what Principle VI asks of a kind that grows.

## DefaultRootChildFactory

Existing, `internal`, in `shared/src/commonMain/kotlin/by/overpas/mauth/DefaultRootChildFactory.kt`.

| Before | After |
|---|---|
| Takes `AppGraphProviders` | Takes the registry |
| `when` over `Config`, three `createGraphFactory` calls inline | One lookup, then delegation. No branch at all |
| Constructible only with the whole application graph | Constructible with a map of fakes |

## Unchanged

`RootChildFactory`, its `uiTest` fake, `RootComponent.Child`, `DefaultRootComponent.Config`,
`RootGraphProviders` and `RootStackNavigator` keep their present shape. FR-005 requires observable
behaviour to stay the same, and none of these is why the factory was untestable.
