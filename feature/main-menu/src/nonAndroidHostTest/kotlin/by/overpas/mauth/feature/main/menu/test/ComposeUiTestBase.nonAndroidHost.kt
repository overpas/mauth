package by.overpas.mauth.feature.main.menu.test

import com.arkivanov.mvikotlin.core.utils.isAssertOnMainThreadEnabled

actual abstract class ComposeUiTestBase actual constructor() {

    init {
        isAssertOnMainThreadEnabled = false
    }
}
