# Gradle configs

## Use implementation() by default

Use `implementation()` instead of `api()`. Both exceptions exist to feed the iOS framework:
`:shared` exports Decompose and Essenty from `iosMain`, and takes the `tags` modules as `api()` in
`commonMain` so it can `export()` them.

## Extract common configuration to convention plugins

Each convention plugin should be responsible for one thing, e.g. static analysis, code coverage,
etc.

## Sorting

Applied plugins must be sorted alphabetically.

The targets' dependencies blocks must be sorted alphabetically by target name.

The dependencies inside a block must be in the following order: projects, libs, test-only libs. Each
group is sorted alphabetically.
