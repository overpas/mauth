package by.overpas.mauth.feature.add.manual.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.db.IdGenerator
import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.feature.add.manual.AddManualStore.Action
import by.overpas.mauth.feature.add.manual.AddManualStore.Intent
import by.overpas.mauth.feature.add.manual.AddManualStore.Label
import by.overpas.mauth.feature.add.manual.AddManualStore.Message
import by.overpas.mauth.feature.add.manual.AddManualStore.SaveFailure
import by.overpas.mauth.feature.add.manual.AddManualStore.State
import by.overpas.mauth.feature.add.manual.AddManualValidator
import by.overpas.mauth.feature.add.manual.toOtpInfo
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Inject
internal class OnSaveClickHandler(
    private val otpDb: OtpDb,
    private val idGenerator: IdGenerator,
    private val validator: AddManualValidator,
) : IntentHandler<State, Message, Action, Label, Intent.OnSaveClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(event: Intent.OnSaveClick) {
        launch {
            val current = state
            if (validator.validate(current).isEmpty) {
                try {
                    otpDb.insert(current.toOtpInfo(id = idGenerator.generate()))
                    safePublish(Label.OnSaved)
                } catch (cancellation: CancellationException) {
                    throw cancellation
                } catch (_: Exception) {
                    safeDispatch(Message.SaveFailed(SaveFailure.StoreError(current.failedSaveCount + 1)))
                }
            }
        }
    }
}
