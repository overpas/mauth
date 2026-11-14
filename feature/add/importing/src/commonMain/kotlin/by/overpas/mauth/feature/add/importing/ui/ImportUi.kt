package by.overpas.mauth.feature.add.importing.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import by.overpas.mauth.feature.add.importing.ImportComponent
import by.overpas.mauth.feature.add.importing.ImportState
import by.overpas.mauth.feature.add.importing.ui.pick.ImportPickActions
import by.overpas.mauth.feature.add.importing.ui.pick.ImportPickContent
import by.overpas.mauth.feature.add.importing.ui.review.ImportReviewActions
import by.overpas.mauth.feature.add.importing.ui.review.ImportReviewContent
import by.overpas.mauth.feature.add.importing.ui.steps.ImportStepsActions
import by.overpas.mauth.feature.add.importing.ui.steps.ImportStepsContent
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.Value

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
        stack = component.stack,
        actions = actions,
        scanner = scanner,
        modifier = modifier,
    )
    sheets()
}

@Composable
private fun ImportContent(
    state: ImportState,
    stack: Value<ChildStack<*, ImportComponent.Child>>,
    actions: ImportActions,
    scanner: @Composable (modifier: Modifier) -> Unit,
    modifier: Modifier = Modifier,
) {
    Children(
        stack = stack,
        modifier = modifier,
    ) { createdChild ->
        when (createdChild.instance) {
            ImportComponent.Child.Pick -> ImportPickContent(
                actions = actions.pick,
                modifier = Modifier.fillMaxSize(),
            )

            ImportComponent.Child.GoogleSteps -> ImportStepsContent(
                actions = actions.steps,
                modifier = Modifier.fillMaxSize(),
            )

            ImportComponent.Child.TransferScanner -> scanner(Modifier.fillMaxSize())

            ImportComponent.Child.Review -> ImportReviewContent(
                state = state.review,
                actions = actions.review,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
