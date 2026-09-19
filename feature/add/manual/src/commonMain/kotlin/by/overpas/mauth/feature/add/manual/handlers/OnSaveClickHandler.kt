package by.overpas.mauth.feature.add.manual.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.db.IdGenerator
import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.OtpType
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.otp.base32DecodeNoPadding
import by.overpas.mauth.feature.add.manual.AddManualStore.Intent
import by.overpas.mauth.feature.add.manual.AddManualStore.Label
import by.overpas.mauth.feature.add.manual.AddManualStore.Message
import by.overpas.mauth.feature.add.manual.AddManualStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class OnSaveClickHandler(
    private val otpDb: OtpDb,
    private val idGenerator: IdGenerator,
) : IntentHandler<State, Message, Nothing, Label, Intent.OnSaveClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Label>.handle(event: Intent.OnSaveClick) {
        launch {
            val secretKey = state.secret.base32DecodeNoPadding()
            otpDb.insert(
                OtpInfo(
                    id = idGenerator.generate(),
                    name = state.name,
                    issuer = state.issuer,
                    note = state.note,
                    config = when (state.type) {
                        OtpType.HOTP -> {
                            HotpConfig(
                                hashingAlgorithm = state.hashingAlgorithm,
                                digits = state.digits,
                                secret = Secret(secretKey),
                                counter = state.counter ?: 0,
                            )
                        }

                        OtpType.TOTP -> {
                            TotpConfig(
                                hashingAlgorithm = state.hashingAlgorithm,
                                digits = state.digits,
                                secret = Secret(secretKey),
                                period = state.period,
                            )
                        }
                    },
                ),
            )
            safePublish(Label.OnSaved)
        }
    }
}
