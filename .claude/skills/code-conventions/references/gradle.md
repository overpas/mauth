# Gradle configs

## Use implementation() by default

Use `implementation()` instead of `api()`. Both exceptions exist to feed the iOS framework:
`:shared` exports Decompose and Essenty from `iosMain`, and takes the `tags` modules as `api()` in
`commonMain` so it can `export()` them.

## Extract common configuration to convention plugins

Each convention plugin should be responsible for one thing, e.g. static analysis, code coverage,
etc.

## Sorting

The `GradleDeclarationOrder` detekt rule checks every module `build.gradle.kts`.

Applied plugins: `id()` plugins first, then `alias()` plugins, each group sorted alphabetically.
Exception: a convention plugin keeps a plugin that another one needs first (`kmp-di` applies
Kotlin before Metro).

The targets' dependencies blocks must be sorted alphabetically by target name.

The dependencies of one configuration stay together. Inside it, the order is projects, libs,
test-only libs, and each group is sorted alphabetically. A test-only lib is one listed in the rule's
`testLibraries` option in `config/detekt/detekt.yml`.
