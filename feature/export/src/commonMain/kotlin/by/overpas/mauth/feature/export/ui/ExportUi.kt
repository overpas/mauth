package by.overpas.mauth.feature.export.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import by.overpas.mauth.feature.export.ExportComponent
import by.overpas.mauth.feature.export.ExportState
import by.overpas.mauth.feature.export.ui.choose.ExportChooseActions
import by.overpas.mauth.feature.export.ui.choose.ExportChooseContent
import by.overpas.mauth.feature.export.ui.codes.ExportCodesActions
import by.overpas.mauth.feature.export.ui.codes.ExportCodesContent
import by.overpas.mauth.feature.export.ui.pick.ExportPickActions
import by.overpas.mauth.feature.export.ui.pick.ExportPickContent
import by.overpas.mauth.feature.export.ui.warning.ExportWarningActions
import by.overpas.mauth.feature.export.ui.warning.ExportWarningContent
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.Value

@Composable
fun ExportUi(
    component: ExportComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsStateWithLifecycle()
    val warning by component.warning.subscribeAsState()
    val actions = remember(component) {
        ExportActions(
            pick = ExportPickActions(
                onCloseClick = component::onCloseClick,
                onTransferCodesClick = component::onTransferCodesClick,
            ),
            choose = ExportChooseActions(
                onBackClick = component::onBackClick,
                onTickClick = component::onTickClick,
                onTickAllClick = component::onTickAllClick,
                onShowCodesClick = component::onShowCodesClick,
            ),
            warning = ExportWarningActions(
                onConfirmClick = component::onConfirmClick,
                onCancelClick = component::onCancelClick,
            ),
            codes = ExportCodesActions(
                onCloseClick = component::onCloseClick,
                onPreviousClick = component::onPreviousClick,
                onNextClick = component::onNextClick,
                onDoneClick = component::onDoneClick,
            ),
        )
    }
    ExportContent(
        state = state,
        stack = component.stack,
        actions = actions,
        modifier = modifier,
    )
    if (warning.child != null) {
        ExportWarningContent(
            accountCount = state.choose.tickedCount,
            actions = actions.warning,
        )
    }
}

@Composable
private fun ExportContent(
    state: ExportState,
    stack: Value<ChildStack<*, ExportComponent.Child>>,
    actions: ExportActions,
    modifier: Modifier = Modifier,
) {
    Children(
        stack = stack,
        modifier = modifier,
    ) { createdChild ->
        when (createdChild.instance) {
            ExportComponent.Child.Pick -> ExportPickContent(
                actions = actions.pick,
                modifier = Modifier.fillMaxSize(),
            )

            ExportComponent.Child.Choose -> ExportChooseContent(
                state = state.choose,
                actions = actions.choose,
                modifier = Modifier.fillMaxSize(),
            )

            ExportComponent.Child.Codes -> ExportCodesContent(
                state = state.codes,
                actions = actions.codes,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
