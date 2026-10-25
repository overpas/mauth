package by.overpas.mauth.feature.add.importing.session.handlers

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.add.importing.ImportNotice
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Action
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Label
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Message
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.State
import by.overpas.mauth.feature.add.importing.session.ReviewBuilder
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch

@Inject
internal class PrepareReviewHandler(private val reviewBuilder: ReviewBuilder) :
    ActionHandler<State, Message, Action, Label, Action.PrepareReview> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(event: Action.PrepareReview) {
        val batches = state.batches
        launch {
            flow { emit(reviewBuilder.build(batches)) }
                .catch { safeDispatch(Message.NoticeShown(ImportNotice.ReviewFailed)) }
                .collect { review ->
                    safeDispatch(Message.ReviewPrepared(review))
                    safePublish(Label.OpenReview)
                }
        }
    }
}
