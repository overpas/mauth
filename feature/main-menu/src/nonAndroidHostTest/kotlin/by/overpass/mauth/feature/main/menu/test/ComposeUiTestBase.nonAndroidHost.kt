package by.overpass.mauth.feature.main.menu.test

import com.arkivanov.mvikotlin.core.utils.isAssertOnMainThreadEnabled

actual abstract class ComposeUiTestBase {

    init {
        isAssertOnMainThreadEnabled = false
    }
}
