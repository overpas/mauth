package by.overpass.mauth.feature.codes.test

/**
 * Base class for Compose UI tests declared in `commonTest`.
 *
 * On the Android host (JVM) test target the `actual` applies the Robolectric test
 * runner so that [androidx.compose.ui.test.v2.runComposeUiTest] runs inside a working
 * Android environment. Without it `android.os.Build.FINGERPRINT` is `null` and the
 * Compose test runtime throws a NullPointerException. On JVM (desktop) and iOS the
 * `actual` is a plain no-op base class.
 */
expect abstract class ComposeUiTestBase()
