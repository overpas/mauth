package by.overpas.mauth.feature.export

import by.overpas.mauth.core.arch.componentSharing
import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.instanceScope
import by.overpas.mauth.feature.export.session.ExportSessionStore
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.slot.ChildSlot
import com.arkivanov.decompose.router.slot.SlotNavigation
import com.arkivanov.decompose.router.slot.activate
import com.arkivanov.decompose.router.slot.childSlot
import com.arkivanov.decompose.router.slot.dismiss
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.bringToFront
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.value.Value
import com.arkivanov.decompose.value.subscribe
import com.arkivanov.essenty.backhandler.BackCallback
import com.arkivanov.essenty.lifecycle.doOnCreate
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn

private const val CODES_BACK_PRIORITY = 1

interface ExportComponent :
    ExportPickComponent,
    ExportChooseComponent,
    ExportWarningComponent,
    ExportCodesComponent {

    val state: StateFlow<ExportState>

    val stack: Value<ChildStack<*, Child>>

    val warning: Value<ChildSlot<*, Warning>>

    sealed interface Child {

        data object Pick : Child

        data object Choose : Child

        data object Codes : Child
    }

    fun interface Factory {

        fun create(
            componentContext: ComponentContext,
            sessionStore: Store<
                ExportSessionStore.Intent,
                ExportSessionStore.State,
                ExportSessionStore.Label,
                >,
        ): ExportComponent
    }

    data object Warning
}

@AssistedInject
internal class DefaultExportComponent(
    @Assisted componentContext: ComponentContext,
    @Assisted
    private val sessionStore: Store<
        ExportSessionStore.Intent,
        ExportSessionStore.State,
        ExportSessionStore.Label,
        >,
    private val navigator: ExportNavigator,
    @ComputationDispatcher computationDispatcher: CoroutineDispatcher,
) : ExportComponent,
    ComponentContext by componentContext {

    private val stackNavigation = StackNavigation<ExportComponent.Child>()

    private val warningNavigation = SlotNavigation<Unit>()

    private val codesBackCallback = BackCallback(
        isEnabled = false,
        priority = CODES_BACK_PRIORITY,
    ) {
        sessionStore.accept(ExportSessionStore.Intent.OnCloseClick)
    }

    override val stack: Value<ChildStack<*, ExportComponent.Child>> =
        childStack(
            source = stackNavigation,
            serializer = null,
            initialConfiguration = ExportComponent.Child.Pick,
            handleBackButton = true,
            childFactory = { child, _ -> child },
        )

    override val warning: Value<ChildSlot<*, ExportComponent.Warning>> =
        childSlot(
            source = warningNavigation,
            serializer = null,
            handleBackButton = true,
            childFactory = { _, _ -> ExportComponent.Warning },
        )

    override val state: StateFlow<ExportState> =
        sessionStore.stateFlow
            .map(ExportSessionStore.State::toExportState)
            .flowOn(computationDispatcher)
            .stateIn(
                scope = instanceScope,
                started = componentSharing,
                initialValue = ExportState(),
            )

    init {
        backHandler.register(codesBackCallback)
        stack.subscribe(lifecycle) { childStack ->
            codesBackCallback.isEnabled = childStack.active.instance == ExportComponent.Child.Codes
        }
        lifecycle.doOnCreate {
            sessionStore.labels
                .onEach(::handleSessionLabel)
                .launchIn(instanceScope)
        }
    }

    private fun handleSessionLabel(label: ExportSessionStore.Label) {
        when (label) {
            ExportSessionStore.Label.OpenWarning -> {
                warningNavigation.activate(Unit)
            }

            ExportSessionStore.Label.OpenCodes -> {
                warningNavigation.dismiss()
                stackNavigation.bringToFront(ExportComponent.Child.Codes)
            }

            ExportSessionStore.Label.Close -> {
                navigator.close()
            }
        }
    }

    override fun onCloseClick() {
        sessionStore.accept(ExportSessionStore.Intent.OnCloseClick)
    }

    override fun onTransferCodesClick() {
        stackNavigation.bringToFront(ExportComponent.Child.Choose)
    }

    override fun onBackClick() {
        stackNavigation.pop()
    }

    override fun onTickClick(id: String) {
        sessionStore.accept(ExportSessionStore.Intent.OnTickClick(id))
    }

    override fun onTickAllClick() {
        sessionStore.accept(ExportSessionStore.Intent.OnTickAllClick)
    }

    override fun onShowCodesClick() {
        sessionStore.accept(ExportSessionStore.Intent.OnShowCodesClick)
    }

    override fun onConfirmClick() {
        sessionStore.accept(ExportSessionStore.Intent.OnConfirmWarningClick)
    }

    override fun onCancelClick() {
        warningNavigation.dismiss()
    }

    override fun onPreviousClick() {
        sessionStore.accept(ExportSessionStore.Intent.OnPreviousClick)
    }

    override fun onNextClick() {
        sessionStore.accept(ExportSessionStore.Intent.OnNextClick)
    }

    override fun onDoneClick() {
        sessionStore.accept(ExportSessionStore.Intent.OnCloseClick)
    }

    @AssistedFactory
    internal abstract class Factory : ExportComponent.Factory {

        abstract override fun create(
            componentContext: ComponentContext,
            sessionStore: Store<
                ExportSessionStore.Intent,
                ExportSessionStore.State,
                ExportSessionStore.Label,
                >,
        ): DefaultExportComponent
    }
}
