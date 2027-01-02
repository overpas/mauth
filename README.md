# mauth

A one-time-password authenticator for Android, iOS and desktop. It keeps accounts in a local
database and shows their codes, which refresh as time passes.

The user interface is shared across all targets with Compose Multiplatform. Navigation is
Decompose, each feature is a unidirectional data flow over MviKotlin, dependencies are wired with
Metro, and accounts are stored through SQLDelight.

## Layout

| Path | Holds |
|---|---|
| `shared/` | the application shell: root composable, root navigation, the aggregating graph |
| `core/` | capabilities several features share — see each module's own README |
| `feature/` | one screen or flow each, with its test tags and page objects beside it |
| `androidApp/`, `desktopApp/`, `iosApp/` | the platform entry points |
| `build-logic/` | the convention plugins every module applies |

## Prerequisites

Set the git hooks path to `config/git-hooks` for git hooks to work:

```bash
git config --local core.hooksPath config/git-hooks
```

The pre-commit hook blocks key files (`.jks`, `.keystore`, `.p8`, `.p12`, `.pfx`) and scans the staged
changes for secrets with gitleaks (rules in `.gitleaks.toml`):

```bash
brew install gitleaks
```

The commit-msg hook checks that each commit message has the
[Conventional Commits](https://www.conventionalcommits.org) format, for example
`fix(export): keep the order of the accounts`. The title of a pull request needs the same format,
because it becomes the commit message on `develop`.

## Releases

Open Actions, select "Release" and press "Run workflow". It computes the version from the commits
since the last release, and publishes the tag and the notes. "Dry run" only shows them.

## Running

```bash
./gradlew :androidApp:installDebug     # Android, onto a running device or emulator
./gradlew :desktopApp:run              # desktop
./gradlew :desktopApp:hotRun --auto    # desktop, with hot reload
```

For iOS, open `iosApp` in Xcode and run it there.

## Testing

```bash
./gradlew allTests                     # every module, every runnable target
./gradlew :shared:jvmTest              # fastest feedback on shared logic
./gradlew koverVerify                  # fails under the coverage threshold

./scripts/desktop-e2e.sh               # desktop end-to-end tests, with an Allure report
./scripts/android-e2e-test.sh          # Android end-to-end tests, with an Allure report
./scripts/ios-e2e.sh                   # iOS end-to-end tests, with an Allure report
```

## Security

Secrets leave the device only in an export that the user starts, or in the backup when the user turns
on sync. On Android and iOS the database is encrypted at rest with a key that the platform secure
store keeps on the device. On desktop the database is not encrypted.

## License

The code is available under the [Apache License 2.0](LICENSE).
