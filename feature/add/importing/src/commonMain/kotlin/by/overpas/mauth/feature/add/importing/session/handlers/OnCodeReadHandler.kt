package by.overpas.mauth.feature.add.importing.session.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.otp.migration.GoogleMigrationParser
import by.overpas.mauth.core.otp.migration.GoogleMigrationResult
import by.overpas.mauth.feature.add.importing.ImportNotice
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Action
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Intent
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Label
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Message
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.State
import dev.zacsweers.metro.Inject

@Inject
internal class OnCodeReadHandler(private val parser: GoogleMigrationParser) :
    IntentHandler<State, Message, Action, Label, Intent.OnCodeRead> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnCodeRead,
    ) {
        val current = state
        if (!current.isMissingCodesShown && event.text != current.lastReadText) {
            dispatch(Message.CodeRead(event.text))
            when (val result = parser.parse(event.text)) {
                is GoogleMigrationResult.Batch -> {
                    handleBatch(current, result)
                }

                GoogleMigrationResult.NotATransferCode -> {
                    dispatch(Message.NoticeShown(ImportNotice.NotATransferCode))
                }
            }
        }
    }

    private fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handleBatch(
        current: State,
        batch: GoogleMigrationResult.Batch,
    ) {
        val isValid = batch.size > 0 && batch.index in 0..<batch.size
        val isOtherExport = current.batchId != null && current.batchId != batch.id
        val isNew = batch.index !in current.batches
        val isLast = current.batches.size + 1 == batch.size
        val isRetry = !isNew && current.review == null && current.batches.size == batch.size
        when {
            !isValid -> {
                dispatch(Message.NoticeShown(ImportNotice.NotATransferCode))
            }

            isOtherExport -> {
                dispatch(Message.NoticeShown(ImportNotice.AnotherExport))
            }

            isNew && isLast -> {
                dispatch(Message.BatchAdded(batch = batch, notice = null))
                forward(Action.PrepareReview)
            }

            isNew -> {
                val notice = ImportNotice.CodeRead(
                    number = batch.index + 1,
                    total = batch.size,
                    accounts = batch.accounts.size,
                )
                dispatch(Message.BatchAdded(batch = batch, notice = notice))
            }

            isRetry -> {
                forward(Action.PrepareReview)
            }
        }
    }
}
