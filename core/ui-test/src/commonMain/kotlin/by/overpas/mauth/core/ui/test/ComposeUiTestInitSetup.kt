package by.overpas.mauth.core.ui.test

import com.arkivanov.mvikotlin.core.utils.isAssertOnMainThreadEnabled

open class ComposeUiTestInitSetup {

    init {
        isAssertOnMainThreadEnabled = false
        configureCompose()
    }
}
