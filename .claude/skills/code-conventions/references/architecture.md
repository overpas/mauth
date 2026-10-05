# Architecture

This is a **Kotlin Multiplatform** project with **Compose Multiplatform** for shared UI across
Android, iOS, and Desktop.

```
mauth/
├── shared/                      # app shell: App(), root navigation (Decompose), root DI graph
├── core/                        # reusable libraries
│   ├── arch/                    # UDF primitives: handler types, executor, main-thread state scope
│   ├── db/                      # DB: SQLite schema, drivers, entry store
│   ├── design/                  # design system: themes, typography, icons, reusable UI components
│   ├── otp/                     # HOTP and TOTP generation, Secret, Base32 decoding
│   ├── platform/                # current platform and per-target services
│   ├── strings/                 # all user-visible strings as Compose resources
│   ├── system/                  # current time provider, replaceable in tests
│   ├── test/                    # unit-test helpers: assertions, flow collection
│   ├── ui-test/                 # Compose UI test base, Ultron config, matchers, e2e entry point
│   └── ...
│
├── feature/                     # one module per feature: otp, main-menu, add/manual
│   └── <feature>/               # the feature and its UI
│       ├── tags/                # test tags, exported to the iOS framework
│       └── ui-test/             # page objects of the feature
├── androidApp/                  # Android entry point: MainActivity → App()
├── desktopApp/                  # Desktop entry point: main → Window → App()
├── iosApp/                      # Xcode project, entry point calls MainViewController()
│   └── iosAppUITests/           # XCUITest e2e tests
├── build-logic/                 # convention plugins: kmp-lib.gradle.kts, …
└── gradle/
    └── libs.versions.toml       # single source of truth for all dependency versions
```

## Navigation

To handle user navigation to certain UI elements/screens/bottom sheets/dialogs and back use
`Navigator` concept. The `Navigator` interface is typically declared in feature dependencies, and
the implementation is provided by the parent feature/module that uses this feature. The
implementation is backed by Decompose's StackNavigation.

Navigator example:

```kotlin
@Inject
@ContributesBinding(RootScope::class)
internal class RootFeatureXNavigator(
    private val stackNavigation: StackNavigation<Config>,
) : FeatureXNavigator {

    override fun navigateToY() {
        stackNavigation.bringToFront(Config.Y)
    }
}
```

## Feature

A feature is three Gradle modules — the feature itself, a nested `tags` module (test tags) and a
nested `ui-test` module (page objects).

```
feature/<path>/
  src/commonMain/…/<package>/
    <Feature>Component.kt        component interface, default and preview implementations
    <Feature>State.kt            the UI state
    <Feature>Navigator.kt        outward navigation the parent implements
    <X>Store.kt                  Intent, Action, State, Label, Message, reducer of one store
    handlers/                    one handler per Intent and per Action
    di/                          scope, dependency interfaces, bindings, graph
    ui/<Feature>Ui.kt            the composable UI of the feature
    ui/<Feature>Components.kt    private composables of that UI
  src/commonTest/                handler, component and pure-logic tests
  src/uiTest/                    UI tests and their fakes
  tags/…/ui/<Feature>Tags.kt
  ui-test/…/ui/<Feature>Page.kt
```

Four parts, in one **unidirectional data flow (UDF)** loop: UI → component → store → UI.

- **UI** — stateless composables. It reads one state object and reports user events. It holds no
  logic and no navigation.
- **Component** — the feature's Decompose entry point. It owns the stores, exposes one UI state,
  and takes the UI events. It is the only part with a platform lifecycle. No feature logic here, it
  belongs to Store. A component constructor takes only its `ComponentContext`, store factories,
  navigators and dispatchers. A collaborator of any other type is feature logic that belongs in the
  store or in one of its handlers.
- **Store** — one **MVI** unit: `Intent` in, `Message` to a reducer, `State` out, `Label` for
  one-shot effects, `Action` for work the store starts itself. An `IntentHandler` holds the
  logic of one intent, an `ActionHandler` the logic of one action; both are the only place
  where a store touches the outside world. All feature logic must be implemented in the Store and
  the dependencies it uses.
- **Navigator** — the interface for leaving the feature. The parent implements it. Used by
  Component.

A component is not tied to one store. It owns as many stores as it has independent
responsibilities, and the UI state it exposes is its own type — a view of one, several or no
store states. Never expose a store state to the UI.

Add only what a feature needs: no navigation - no `Navigator`; no user input to check - no
validators or error types.

Build all of this on `:core:arch`, which holds the primitives and helpers of this
architecture — the handler types, the executor that dispatches to them, the component scope
and state helpers. Do not write a feature-local copy of anything it already gives you.

MviKotlin permits state changes on the main thread only. Handlers therefore work in a
`SafeCoroutineExecutorScope` from `:core:arch`, which reads the state and moves every
dispatch, forward and publish onto the main thread. Do the work on any dispatcher you need,
then go through that scope to change the state.

### Feature UI

Feature UI is typically implemented by 1-2 parts:

- `<feature>Ui.kt` - the semantic skeleton of the feature, its layout.
- `<feature>Components.kt` - the UI components comprising the feature layout.

Important: the `<feature>Components.kt` only delegate to design system components and combine them,
never implement the UI details, which is the design system responsibility.

Distinguishing between feature UI and design system responsibilities:

| Design system                    | Feature UI                                     |
|----------------------------------|------------------------------------------------|
| Colors                           | UI skeleton combining design system components |
| Fonts                            | Handling callbacks, e.g. `onClick`             |
| Dimensions                       | Supplying actual string resources              |
| Styles                           | Supplying test tags                            |
| `androidx.compose.ui.graphics.*` |                                                |
| `androidx.compose.ui.draw.*`     |                                                |
| `androidx.compose.ui.layout.*`   |                                                |
