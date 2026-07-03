package by.overpas.mauth.test

import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

// @RunWith, @Config and @GraphicsMode are @Inherited, so common tests extending this
// class run under Robolectric on the Android host target.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
actual abstract class ComposeUiTestBase actual constructor()
