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
import by.overpas.mauth.feature.add.manual.AddManualStore.Action
import by.overpas.mauth.feature.add.manual.AddManualStore.Intent
import by.overpas.mauth.feature.add.manual.AddManualStore.Label
import by.overpas.mauth.feature.add.manual.AddManualStore.Message
import by.overpas.mauth.feature.add.manual.AddManualStore.State
import by.overpas.mauth.feature.add.manual.normalizeSecret
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch

@Inject
internal class OnSaveClickHandler(
    private val otpDb: OtpDb,
    private val idGenerator: IdGenerator,
) : IntentHandler<State, Message, Action, Label, Intent.OnSaveClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnSaveClick,
    ) {
        launch {
            val current = state
            if (current.isSaveEnabled) {
                flow { emit(otpDb.insert(current.toOtpInfo(id = idGenerator.generate()))) }
                    .catch { safeDispatch(Message.SaveFailed) }
                    .collect { safePublish(Label.OnSaved) }
            }
        }
    }

    private fun State.toOtpInfo(id: String): OtpInfo {
        val decodedSecret = Secret(secret.normalizeSecret().base32DecodeNoPadding())
        return OtpInfo(
            id = id,
            name = name,
            issuer = issuer.ifBlank { null },
            note = note,
            config = when (type) {
                OtpType.HOTP -> HotpConfig(
                    hashingAlgorithm = hashingAlgorithm,
                    digits = digits,
                    secret = decodedSecret,
                    counter = counter,
                )

                OtpType.TOTP -> TotpConfig(
                    hashingAlgorithm = hashingAlgorithm,
                    digits = digits,
                    secret = decodedSecret,
                    period = period,
                )
            },
        )
    }
}
