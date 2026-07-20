package by.overpass.mauth.feature.otp

import com.arkivanov.mvikotlin.core.store.Store

interface OtpStore : Store<Nothing, OtpStore.State, Nothing> {

    data class State(
        val otp: String,
    )
}
