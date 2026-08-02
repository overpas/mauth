package by.overpass.mauth.feature.otp.test

import com.arkivanov.mvikotlin.core.utils.isAssertOnMainThreadEnabled
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.intArrayOf

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34])
actual abstract class ComposeUiTestBase actual constructor() {

    init {
        isAssertOnMainThreadEnabled = false
    }
}
