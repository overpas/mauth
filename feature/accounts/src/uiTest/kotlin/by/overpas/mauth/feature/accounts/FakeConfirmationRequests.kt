package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.lock.confirmation.ConfirmationRequests
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow

class FakeConfirmationRequests : ConfirmationRequests {

    private val confirmed = MutableSharedFlow<String>(extraBufferCapacity = 1)

    val requestKeys = mutableListOf<String>()

    override val confirmedRequestKeys: Flow<String> =
        confirmed

    override fun request(requestKey: String) {
        requestKeys.add(requestKey)
    }

    fun confirm(requestKey: String) {
        confirmed.tryEmit(requestKey)
    }
}
