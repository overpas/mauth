package by.overpas.mauth.feature.add.importing.session

import by.overpas.mauth.core.otp.migration.GoogleMigrationAccount
import by.overpas.mauth.core.otp.migration.GoogleMigrationResult
import by.overpas.mauth.feature.add.importing.ImportNotice
import by.overpas.mauth.feature.add.importing.di.ImportScope
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

object ImportSessionStore {

    internal val reducer: State.(Message) -> State = { message ->
        when (message) {
            is Message.CodeRead -> copy(lastReadText = message.text)

            is Message.NoticeShown -> copy(notice = message.notice)

            is Message.BatchAdded -> copy(
                batchId = message.batch.id,
                batchSize = message.batch.size,
                batches = batches + (message.batch.index to message.batch.accounts),
                notice = message.notice,
            )

            Message.ReviewFailed -> copy(notice = ImportNotice.ReviewFailed, lastReadText = null)

            Message.TorchToggled -> copy(isTorchOn = !isTorchOn)

            is Message.TorchAvailabilityChanged -> copy(
                isTorchAvailable = message.isAvailable,
                isTorchOn = isTorchOn && message.isAvailable,
            )

            Message.MissingCodesShown -> copy(isMissingCodesShown = true)

            Message.MissingCodesHidden -> copy(isMissingCodesShown = false)

            is Message.ReviewPrepared -> copy(
                review = message.review,
                tickedKeys = message.review.fresh.map(ReviewAccount::key).toSet(),
                isMissingCodesShown = false,
                hasImportFailed = false,
                step = Step.Review,
            )

            is Message.StepChanged -> copy(step = message.step)

            is Message.TickToggled -> copy(
                tickedKeys = if (message.key in tickedKeys) {
                    tickedKeys - message.key
                } else {
                    tickedKeys + message.key
                },
            )

            Message.AllTickToggled -> copy(
                tickedKeys = review?.fresh.orEmpty()
                    .map(ReviewAccount::key)
                    .toSet()
                    .let { allKeys -> if (tickedKeys == allKeys) emptySet() else allKeys },
            )

            Message.ImportStarted -> copy(isImporting = true, hasImportFailed = false)

            Message.ImportFailed -> copy(isImporting = false, hasImportFailed = true)

            Message.Cleared -> State()
        }
    }

    sealed interface Intent {

        data object OnGoogleClick : Intent

        data object OnCameraAccessGranted : Intent

        data object OnBackClick : Intent

        data class OnCodeRead(val text: String) : Intent

        data object OnTorchClick : Intent

        data class OnTorchAvailabilityChange(val isAvailable: Boolean) : Intent

        data object OnCameraError : Intent

        data object OnResume : Intent

        data object OnStopScanning : Intent

        data object OnScanMissingClick : Intent

        data object OnReviewFoundClick : Intent

        data object OnCancelImportClick : Intent

        data class OnTickClick(val key: Int) : Intent

        data object OnTickAllClick : Intent

        data object OnImportClick : Intent
    }

    internal sealed interface Action {

        data object PrepareReview : Action

        data object StopScanning : Action
    }

    internal sealed interface Message {

        data class CodeRead(val text: String) : Message

        data class NoticeShown(val notice: ImportNotice) : Message

        data class BatchAdded(
            val batch: GoogleMigrationResult.Batch,
            val notice: ImportNotice?,
        ) : Message

        data object ReviewFailed : Message

        data object TorchToggled : Message

        data class TorchAvailabilityChanged(val isAvailable: Boolean) : Message

        data object MissingCodesShown : Message

        data object MissingCodesHidden : Message

        data class ReviewPrepared(val review: ReviewData) : Message

        data class TickToggled(val key: Int) : Message

        data object AllTickToggled : Message

        data object ImportStarted : Message

        data object ImportFailed : Message

        data class StepChanged(val step: Step) : Message

        data object Cleared : Message
    }

    sealed interface Label {

        data object Close : Label

        data class Imported(val count: Int) : Label
    }

    data class State(
        val batchId: Int? = null,
        val batchSize: Int = 0,
        val batches: Map<Int, List<GoogleMigrationAccount>> = emptyMap(),
        val notice: ImportNotice? = null,
        val lastReadText: String? = null,
        val isTorchOn: Boolean = false,
        val isTorchAvailable: Boolean = false,
        val isMissingCodesShown: Boolean = false,
        val review: ReviewData? = null,
        val tickedKeys: Set<Int> = emptySet(),
        val isImporting: Boolean = false,
        val hasImportFailed: Boolean = false,
        val step: Step = Step.Pick,
    )

    enum class Step {

        Pick,
        GoogleSteps,
        TransferScanner,
        Review,
    }

    @Inject
    @ContributesBinding(ImportScope::class)
    internal class Factory(
        private val storeFactory: StoreFactory,
        private val executorFactory: ImportSessionExecutorFactory,
    ) : ImportSessionStoreFactory {

        override fun create(): Store<Intent, State, Label> =
            storeFactory.create(
                name = ImportSessionStore::class.qualifiedName,
                initialState = State(),
                executorFactory = executorFactory,
                reducer = reducer,
            )
    }
}
