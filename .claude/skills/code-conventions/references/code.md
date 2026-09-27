# Writing code

## Do

- Be concise
- Write tests first, code second (TDD). You can omit this in case of e2e tests.

## Don't

- Write any comments in the code
- Use the word "screen" when naming or describing UI. A piece of UI that fills the display on
  a phone is a pane of a larger layout on a tablet, so name it after what it shows — `AddManualUi`,
  `MainMenuTags`, `OtpPage` — never `AddManualScreen`.

## Kotlin

When writing kotlin code load skills:

- /kotlin-control-flow
- /kotlin-api-design

When using kotlin concurrency features, coroutines, suspend functions, Flow, use
/kotlin-concurrency-and-flow skill.

## Compose

When writing compose code always load skills:

- /compose-component-design
- /compose-state-and-effects

When working on animations in compose load /compose-animations skill.

When working on compose UI performance load /compose-performance skill.

When writing or reviewing Jetpack Compose UI for TV, keyboard, desktop, accessibility focus, D-pad
navigation, FocusRequester, focusProperties, key events, or initial focus behavior, load
/compose-focus-navigation skill.
