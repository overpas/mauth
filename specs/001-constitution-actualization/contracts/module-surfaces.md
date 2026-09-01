# Module Surface Contracts

This application exposes no network or command-line interface. Its contracts are the public surfaces
its modules present to each other, and the one manifest declaration it presents to Android. Both
change here, so both are recorded.

Principle III's check is the compiler: a declaration narrowed below is expected to keep compiling
because no other module names it. If narrowing one breaks the build, that declaration was genuinely
part of the module's surface, it stays public, and this file is corrected — the build decides, not
this document.

## `core:otp`

| Declaration | Before | After | Reason |
|---|---|---|---|
| `Secret` | — | public (new) | `core:db` builds one from a stored blob and reads it back to persist |
| `OtpConfig.key` | public `ByteArray` | removed | renamed, and a raw array published mutable state |
| `OtpConfig.secret` | — | public `Secret` | replaces `key` |
| `OtpGenerator<in Config>` | public | **stays public** | narrowing was attempted and the compiler rejected it: `OtpBindingContainer` is `@ContributesTo(AppScope::class)` and Metro generates that graph in `:shared`, so every binding type it names must be visible there. Its two implementations remain `internal`, and `CommonOtpGenerator` remains the facade callers use |
| `CommonOtpGenerator` | public | unchanged | the facade other modules call |
| `HotpConfig`, `TotpConfig`, `OtpInfo`, `HashingAlgorithm`, `OtpType`, `base32DecodeNoPadding` | public | unchanged | all named across module boundaries |

## `core:db`

| Declaration | Before | After | Reason |
|---|---|---|---|
| `OtpEntryMapper.map(OtpEntry)` | returns `OtpInfo` | returns `OtpInfo?` | an unrecognised stored value yields `null` rather than throwing |
| `OtpEntryMapper.map(OtpInfo)` | returns `OtpEntry` | unchanged | |
| `OtpDb` | public interface | unchanged | `all()`, `getAll()` and `insert()` keep their signatures; only unreadable rows stop appearing |
| `IdGenerator` | public `fun interface` | unchanged | a UI-test fake is its second implementation |
| `DbProviders` | public | unchanged | contributes to a graph aggregated in `:shared` |

## `core:arch`

| Declaration | Before | After | Reason |
|---|---|---|---|
| `TestSafeCoroutineExecutorScope.stateFlow` | public `MutableStateFlow` | read-only `StateFlow` view, with the mutable one held privately | Principle III forbids publishing mutable state |
| `TestSafeCoroutineExecutorScope.dispatchedMessages` / `.forwardedActions` / `.publishedLabels` | public `MutableList` | read-only `List` views | the three feature modules read these; only `dispatch`, `forward` and `publish` should write them |
| `ArchProviders`, `DispatcherProviders`, handler types, `SafeCoroutineExecutorScope` | public | unchanged | named across module boundaries |

## `feature:otp`, `feature:main-menu`, `feature:add:manual`

| Declaration | Before | After | Reason |
|---|---|---|---|
| `OtpStore`, `MainMenuStore`, `AddManualStore` | public objects | `internal` | referenced only inside their own module; the UI reads the separate state type, not the store's |
| `AddManualStoreFactory` | public `fun interface` | `internal` | matches `MainMenuStoreFactory` and `OtpStoreFactory`, already `internal` |
| nested `Factory` in `DefaultMainMenuComponent`, `DefaultAddManualComponent` | implicitly public inside an `internal` class | `internal` | matches `OtpComponent.kt:37`, which already declares it |
| `NameValidator`, `SecretValidator`, `CounterValidator` | `internal` interfaces with a nested `Impl` | `internal` classes under the same names | one implementation, no fake, no caller outside the module |
| `CounterError.OutOfRange` | `data object` | `data class OutOfRange(min, max)` | the error carries the range so the UI stops reading the validator's constants |
| `AddManualState`'s mapping constructor | public | `internal` | it takes the now-internal `AddManualStore.State`; the mapping is module-internal by nature, while `AddManualState` itself stays public for the UI |
| `On<Event>IntentHandler` ×11 | — | `On<Event>Handler` ×11 | two exceeded the class range; renaming all eleven keeps one concept under one name |
| `Secret` byte access | — | `bytes()` returning a copy | a property getter that allocates would surprise; a function says the copy is made |
| `OtpTags.OTP_TEXT` | public const | `OtpTags.TEXT` | the name restated its enclosing object |
| `<Feature>Component`, `<Feature>State`, `<Feature>Navigator`, `<Feature>Graph`, `<Feature>Tags` | public | unchanged | the composition root and the end-to-end tests name them |

## `:shared`

| Declaration | Before | After | Reason |
|---|---|---|---|
| `RootChildFactory<Any>` at four sites | `Any` type argument plus two unchecked casts | `RootChildFactory<DefaultRootComponent.Config>`, casts removed | nothing forced the `Any`; every type involved is `internal` in this module |
| `RootComponent.Child.MainMenu.mainMenuComponent` | property name repeats its class | `component` | matches its `AddManual` sibling |

## `core:platform`

| Declaration | Before | After | Reason |
|---|---|---|---|
| `AndroidPlatformApiGraph`, `JvmPlatformApiGraph`, `IosPlatformGraph` | two spellings of one concept | `AndroidPlatformGraph`, `JvmPlatformGraph`, `IosPlatformGraph` | one spelling for one concept, and the shorter form also brings all three inside Principle I's three-word interface range |

## Android manifest

| Declaration | Before | After |
|---|---|---|
| `<application android:allowBackup>` | `true` | `false` |
| `.MainActivity` `android:exported` | `true` with a launcher filter | unchanged — required of a launcher activity |
| permissions | none declared | unchanged |

This is the app's only declared surface to the platform, and FR-001 turns off its only route for
carrying the plaintext secret store off the device.
