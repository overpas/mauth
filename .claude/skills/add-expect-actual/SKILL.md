---
name: add-expect-actual
description: Scaffold a new expect/actual declaration for a platform-specific KMP feature
user-invocable: false
---

When adding a platform-specific capability:
1. Define `expect fun/class` in `shared/src/commonMain/kotlin/by/overpas/mauth/`
2. Add `actual fun/class` in all four targets:
   - `shared/src/androidMain/kotlin/by/overpas/mauth/`
   - `shared/src/iosMain/kotlin/by/overpas/mauth/`
   - `shared/src/jvmMain/kotlin/by/overpas/mauth/`
3. Run `./gradlew :shared:jvmTest` to verify the JVM actual compiles.
4. Remind the user to verify iOS in Xcode separately.
