package by.overpas.mauth.core.ui.test

import com.arkivanov.mvikotlin.core.utils.isAssertOnMainThreadEnabled

abstract class MainThreadAssertionsDisabled {

    init {
        isAssertOnMainThreadEnabled = false
    }
}
