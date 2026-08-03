package by.overpas.mauth.feature.main.menu.test

import com.arkivanov.mvikotlin.core.utils.isAssertOnMainThreadEnabled
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
actual abstract class ComposeUiTestBase actual constructor() {

    init {
        isAssertOnMainThreadEnabled = false
    }
}
