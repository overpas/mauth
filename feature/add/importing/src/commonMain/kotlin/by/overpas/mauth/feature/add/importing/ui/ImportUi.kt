package by.overpas.mauth.feature.add.importing.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import by.overpas.mauth.feature.add.importing.ImportComponent
import by.overpas.mauth.feature.add.importing.ImportState
import by.overpas.mauth.feature.add.importing.ImportStep
import by.overpas.mauth.feature.add.importing.ui.pick.ImportPickActions
import by.overpas.mauth.feature.add.importing.ui.pick.ImportPickContent
import by.overpas.mauth.feature.add.importing.ui.review.ImportReviewActions
import by.overpas.mauth.feature.add.importing.ui.review.ImportReviewContent
import by.overpas.mauth.feature.add.importing.ui.steps.ImportStepsActions
import by.overpas.mauth.feature.add.importing.ui.steps.ImportStepsContent

@Composable
fun ImportUi(
    component: ImportComponent,
    scanner: @Composable (modifier: Modifier) -> Unit,
    sheets: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsStateWithLifecycle()
    val actions = remember(component) {
        ImportActions(
            pick = ImportPickActions(
                onCloseClick = component::onCloseClick,
                onGoogleClick = component::onGoogleClick,
                onScanQrClick = component::onScanQrClick,
                onEnterManuallyClick = component::onEnterManuallyClick,
            ),
            steps = ImportStepsActions(
                onBackClick = component::onBackClick,
                onScanClick = component::onScanTransferCodesClick,
            ),
            review = ImportReviewActions(
                onBackClick = component::onBackClick,
                onTickClick = component::onTickClick,
                onTickAllClick = component::onTickAllClick,
                onImportClick = component::onConfirmClick,
            ),
        )
    }
    ImportContent(
        state = state,
        actions = actions,
        modifier = modifier,
        scanner = scanner,
    )
    sheets()
}

@Composable
private fun ImportContent(
    state: ImportState,
    actions: ImportActions,
    modifier: Modifier = Modifier,
    scanner: @Composable (modifier: Modifier) -> Unit,
) {
    when (state.step) {
        ImportStep.Pick -> ImportPickContent(
            actions = actions.pick,
            modifier = modifier,
        )

        ImportStep.GoogleSteps -> ImportStepsContent(
            actions = actions.steps,
            modifier = modifier,
        )

        ImportStep.TransferScanner -> scanner(modifier)

        ImportStep.Review -> ImportReviewContent(
            state = state.review,
            actions = actions.review,
            modifier = modifier,
        )
    }
}
