---
name: metro-di-wiring
description: Use when adding, moving, or fixing a Metro binding in this repo — a new feature module or scope, a dependency a feature needs from another scope, or a failure such as DuplicateBinding, "cannot find binding", a graph that will not generate, or a StackOverflowError at launch.
---

# Metro DI wiring

Graphs are generated at compile time, so almost every wiring mistake is a compile error in
one module. Find the right home for the binding first, then verify with the narrowest
compile target — not `allTests`.

## Where the binding goes

| What you are adding | Where it goes |
|---|---|
| Something every feature may use (db, otp generator, dispatchers) | `@BindingContainer @ContributesTo(AppScope::class)` in the owning `core/` module — e.g. `core/otp/.../di/OtpBindingContainer.kt`. Nothing to wire at `AppGraph`. |
| Something used only inside one feature | A `@BindingContainer` in that feature's `di/` package, named in the graph's `bindingContainers` — e.g. `AddManualBindings`. (`@ContributesTo(<Feature>Scope::class)`, as `OtpProviders` uses, is the equivalent pull-based form.) |
| Something a feature needs *from the app* | A `val` on the feature's `<Feature>Dependencies` / `<Feature>AppDependencies`. `AppGraphProviders` extends those interfaces, so an AppScope binding must exist for it. |
| Something a feature needs *from another scope* | A `val` on a dependencies interface the feature owns for that scope. |

**One dependencies interface per source scope.** A feature declares
`<Feature>AppDependencies` for what comes from AppScope, `<Feature>RootDependencies` for what
comes from RootScope, and its graph factory takes one `@Includes` per interface — see
`AddManualGraph.Factory`, which takes both. The graph that owns each source scope extends the
matching interface (`AppGraphProviders`, `RootGraphProviders`).

App and Root are the only two sources that exist today; the shape is not limited to them.
A feature nested under a parent feature declares a `<Feature><Parent>Dependencies` the same
way, and the parent's graph providers extend it. Route each `val` by the scope that owns the
binding, not by which of the two current interfaces is closer to hand.

Navigators are the usual RootScope case: implemented in `shared/.../nav/` as
`@Inject @ContributesBinding(RootScope::class)`, injecting `StackNavigation<Config>`.

## Adding a feature module

In `feature/<name>/src/commonMain/.../di/`, mirroring `feature/otp`:

1. `<Feature>Scope.kt` — `@Scope annotation class <Feature>Scope`.
2. `<Feature>AppDependencies.kt` — the `val`s the feature needs from AppScope, plus a
   separate `<Feature>RootDependencies` interface for its navigator, if it navigates.
3. `<Feature>Bindings.kt` — `@BindingContainer internal abstract class` with a `@Binds` for
   everything that is one implementation of one interface: the component factory
   (`@Binds abstract val DefaultXComponent.Factory.bind: XComponent.Factory`) and each
   `@IntoMap @ClassKey(Intent.Y::class)` handler. **Start here and try to bind everything
   this way** — `feature/add/manual` needs nothing else, and its graph lists only
   `bindingContainers = [AddManualBindings::class]`.
4. Only what `@Binds` cannot express — a construction call, a qualifier, a value from a type
   you do not own — goes in a *separate* `@BindingContainer object <Feature>Providers` with
   `@Provides`. Keep the two containers apart; do not fold a `@Binds` into a providers object.
5. `<Feature>Graph.kt` — `@DependencyGraph(scope = <Feature>Scope::class, bindingContainers = [...])`
   exposing the component factory, with a `@DependencyGraph.Factory` whose `create` takes one
   `@Includes` per source scope.
6. Wire it in `:shared`: add each dependencies interface to the supertypes of the graph
   providers that own it (`AppGraphProviders`, `RootGraphProviders`), then add the `Config`
   case and the `RootChildFactory` branch.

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

Never `GraphExtension`. Never a second `@DependencyGraph(AppScope::class)` in main source —
`AppGraph` is the only one, plus `:core:platform`'s per-platform graphs.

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

| Symptom | Cause |
|---|---|
| `DuplicateBinding` for a core type | A second AppScope `@DependencyGraph`, or the same container contributed twice. Only `AppGraph` and `:core:platform`'s per-platform graphs are AppScope. |
| "cannot find binding" inside a feature graph | The type is missing from the feature's dependencies interface for that scope, or the graph providers owning that scope do not extend it. |
| `StackOverflowError` at launch, everything compiles | A RootScope class injected `RootNavigator` instead of `StackNavigation<Config>`. `RootNavigator` builds the child stack eagerly, so the cycle spans two graphs and is invisible to Metro. |
| Feature types on every consumer's classpath | `api()` where `implementation()` belongs, or a feature's `Dependencies` interface declared in `:shared` instead of in the feature. |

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

Two graph shapes exist when you do need one:

- `feature/otp/src/commonTest/.../TestOtpGraph.kt` — a `@DependencyGraph(OtpScope::class)`
  with `fun inject(test: …)`, fed the real `OtpDependencies`.
- `feature/otp/src/uiTest/.../TestOtpDependenciesGraph.kt` — an AppScope graph that
  `excludes` the real containers (`DbProviders`, `DispatcherProviders`) and takes the
  substitutes as `@Provides` factory parameters. This `excludes` form is the sanctioned way
  to have an AppScope graph outside `AppGraph`, and it is test-only.

## Common mistakes

- Chasing a Metro error with `./gradlew allTests` — it recompiles everything and buries the
  one message that matters.
- Adding a `@Provides` to `AppGraphProviders` when the binding belongs in a `core/` module's
  `@ContributesTo(AppScope::class)` container.
- Using a production implementation (e.g. `CommonOtpGenerator`) as a test double instead of
  a fake or the test-graph pattern above.
- Making a class or property public so a binding resolves, instead of moving the container
  to the module or scope that can already see it.
- Writing `@Provides` for something that is one implementation of one interface — that is a
  `@Binds`.
- Standing up a graph for a unit test that needs two constructor arguments.
