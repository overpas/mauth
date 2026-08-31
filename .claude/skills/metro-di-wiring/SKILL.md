---
name: metro-di-wiring
description: Use when adding, moving, or fixing a Metro binding in this repo — a new feature module or scope, a dependency a feature needs from another scope, or a failure such as DuplicateBinding, "cannot find binding", a graph that will not generate, or a StackOverflowError at launch.
---

# Metro DI wiring

In a module that uses DI, apply the `kmp-di` convention plugin if the module needs the
`generateAssistedFactories` property, otherwise apply `alias(libs.plugins.metro)`.

DI is located in the `/di` package inside each module that uses it.
Typical contents of the `/di` package in a feature module:

```text
- FeatureXDependencies.kt
    The interface that declares dependencies of this module, for example from AppScope or Root.
    Can be multiple.
- FeatureXBindings.kt
    The binding containers.
- FeatureXGraph.kt
    The dependency graph, possibly with a factory that `@Includes` FeatureXDependencies and
    `@Provides` additional dependencies. Declares the dependencies, the scope, and the binding
    containers.
- FeatureXScope.kt
    The custom scope for the feature.
```

A module that only contributes dependencies to AppScope might only have the `FeatureXBindings.kt`
file.

General rules of thumb:

- Use the component dependencies approach, not `@GraphExtension`.
- Do not declare a `@DependencyGraph` in a module that can do without it. For example, it only
  contributes bindings to `AppScope`.
- Prefer `@Binds` over `@Provides` if it is possible.
- Use `@BindingContainer` when binding or providing dependencies.
- `@BindingContainer`s should be kept `internal`.

Graphs are generated at compile time, so almost every wiring mistake is a compile error in
one module. Find the right home for the binding first, then verify with the narrowest
compile target — not `allTests`.

## Where the binding goes

| What you are adding                                              | Where it goes                                                                                                                                                                                                                     |
| ---------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Something every feature may use (db, otp generator, dispatchers) | `@BindingContainer @ContributesTo(AppScope::class)` in the owning `core/` module — e.g. `core/otp/.../di/OtpBindingContainer.kt`. Nothing to wire at `AppGraph`.                                                                  |
| Something used only inside one feature                           | A `@BindingContainer` in that feature's `di/` package, named in the graph's `bindingContainers` — e.g. `AddManualBindings`. (`@ContributesTo(<Feature>Scope::class)`, as `OtpProviders` uses, is the equivalent pull-based form.) |
| Something a feature needs *from the app*                         | A `val` on the feature's `<Feature>Dependencies` / `<Feature>AppDependencies`. `AppGraphProviders` extends those interfaces, so an AppScope binding must exist for it.                                                            |
| Something a feature needs *from another scope*                   | A `val` on a dependencies interface the feature owns for that scope.                                                                                                                                                              |

**One dependencies interface per source scope.** A feature declares
`<Feature>AppDependencies` for what comes from AppScope, `<Feature>RootDependencies` for what
comes from RootScope, and its graph factory takes one `@Includes` per interface — see
`AddManualGraph.Factory`, which takes both. The graph that owns each source scope extends the
matching interface (`AppGraphProviders`, `RootGraphProviders`).

### Visibility

Bind to the narrowest visibility that compiles, and keep it there:

- Concrete implementations stay `internal` — `DefaultAddManualComponent`, the intent
  handlers, the bindings container itself. `@Binds` reaches them from inside the module.
- Public is only for what another module must name: the component interface, the graph and
  its factory, and the `<Feature>*Dependencies` interfaces (`:shared` and the uiTest fakes
  implement them).
- **Never widen visibility to make DI compile.** A binding that cannot see an implementation
  means the container sits in the wrong module or scope — moving the container is the fix,
  making the class public is not.

## Scope

- General dependencies, such as the database, dispatchers, and other common things that do not
  change during the app lifecycle, must be singletons (single in AppScope) if possible.
- Feature dependencies must be scoped to the feature scope.
- Decompose Components are recreated on each configuration change, so they must not be singletons.

## Verify with the narrowest target

```bash
./gradlew :feature:<name>:compileKotlinJvm   # graph generation for the feature alone
./gradlew :shared:compileKotlinJvm           # app-level wiring
./gradlew :shared:jvmTest                    # behaviour
```

Metro failures surface at `compileKotlinJvm`; run the feature target first so the error
names the graph you just touched. Reach for `:androidApp:assembleDebug` only for
Android-specific bindings, and `allTests` only before pushing.

**A launch-time cycle passes every compile.** After touching root navigation, run the app —
`./gradlew :desktopApp:run` — and confirm it reaches the main menu.

## Symptom → cause

| Symptom                                             | Cause                                                                                                                                                                                     |
| --------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `DuplicateBinding` for a core type                  | A second AppScope `@DependencyGraph`, or the same container contributed twice. Only `AppGraph` and `:core:platform`'s per-platform graphs are AppScope.                                   |
| "cannot find binding" inside a feature graph        | The type is missing from the feature's dependencies interface for that scope, or the graph providers owning that scope do not extend it.                                                  |
| `StackOverflowError` at launch, everything compiles | A RootScope class injected `RootNavigator` instead of `StackNavigation<Config>`. `RootNavigator` builds the child stack eagerly, so the cycle spans two graphs and is invisible to Metro. |
| Feature types on every consumer's classpath         | `api()` where `implementation()` belongs, or a feature's `Dependencies` interface declared in `:shared` instead of in the feature.                                                        |

## Wiring in tests

**A graph is not the default.** When the subject takes one to three collaborators, construct
it directly — `OnSaveClickIntentHandlerTest` builds `OnSaveClickIntentHandler(otpDb = FakeOtpDb(),
idGenerator = IdGenerator { "test_id" })` and never touches Metro. Most of `commonTest` looks
like this.

**`*UiTest` classes are the opposite.** Use the real graph, or a test graph, and keep as many
dependencies real as possible — real store factory, real handlers, real component. The
database is the exception: fake it, seeded with the data the test needs.
`AddManualUiTest` is the model — real `AddManualGraph` via `createGraphFactory`, with
`FakeAddManualAppDependencies(otpDb = FakeOtpDb())`.

Fake bindings can be provided to replace the real ones:

```kotlin
private val graph = createDynamicGraphFactory<FeatureXGraph.Factory>(
    FakeBindings(
        // ...
    ),
)
```

## Common mistakes

- Chasing a Metro error with `./gradlew allTests` — it recompiles everything and buries the
  one message that matters.
- Adding a `@Provides` to `AppGraphProviders` when the binding belongs in a `core/` module's
  `@ContributesTo(AppScope::class)` container.
- Making a class or property public so a binding resolves, instead of moving the container
  to the module or scope that can already see it.
- Writing `@Provides` for something that is one implementation of one interface — that is a
  `@Binds`.
- Standing up a graph for a unit test that needs two constructor arguments.
