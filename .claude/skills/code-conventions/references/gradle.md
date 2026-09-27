## Gradle configs

### Use implementation() by default

Use `implementation()` everywhere. Both exceptions exist to feed the iOS framework: `:shared`
exports Decompose and Essenty from `iosMain`, and takes the three `tags` modules as `api()` in
`commonMain` so it can `export()` them. `:feature:add:manual:tags` likewise needs
`api(projects.core.otp)`, because its `typeMenuItem`/`hashingAlgorithmMenuItem` signatures name
those enums.
