package by.overpas.mauth.feature.export.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import by.overpas.mauth.feature.export.ExportComponent
import by.overpas.mauth.feature.export.ExportState
import by.overpas.mauth.feature.export.ExportStep
import by.overpas.mauth.feature.export.ui.choose.ExportChooseActions
import by.overpas.mauth.feature.export.ui.choose.ExportChooseContent
import by.overpas.mauth.feature.export.ui.codes.ExportCodesActions
import by.overpas.mauth.feature.export.ui.codes.ExportCodesContent
import by.overpas.mauth.feature.export.ui.pick.ExportPickActions
import by.overpas.mauth.feature.export.ui.pick.ExportPickContent
import by.overpas.mauth.feature.export.ui.warning.ExportWarningActions
import by.overpas.mauth.feature.export.ui.warning.ExportWarningContent

@Composable
fun ExportUi(
    component: ExportComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsStateWithLifecycle()
    val actions = remember(component) {
        ExportActions(
            pick = ExportPickActions(
                onCloseClick = component::onCloseClick,
                onTransferCodesClick = component::onTransferCodesClick,
                onSingleCodesClick = component::onSingleCodesClick,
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
        actions = actions,
        modifier = modifier,
    )
    if (state.isWarningShown) {
        ExportWarningContent(
            accountCount = state.choose.tickedCount,
            actions = actions.warning,
        )
    }
}

@Composable
private fun ExportContent(
    state: ExportState,
    actions: ExportActions,
    modifier: Modifier = Modifier,
) {
    when (state.step) {
        ExportStep.Pick -> ExportPickContent(
            actions = actions.pick,
            modifier = modifier,
        )

        ExportStep.Choose -> ExportChooseContent(
            state = state.choose,
            actions = actions.choose,
            modifier = modifier,
        )

        ExportStep.Codes -> ExportCodesContent(
            state = state.codes,
            actions = actions.codes,
            modifier = modifier,
        )
    }
}
