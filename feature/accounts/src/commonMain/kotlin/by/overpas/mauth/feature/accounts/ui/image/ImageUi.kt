package by.overpas.mauth.feature.accounts.ui.image

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import by.overpas.mauth.core.design.ic_info
import by.overpas.mauth.core.design.ic_warning
import by.overpas.mauth.core.design.ui.FlatbirdButton
import by.overpas.mauth.core.design.ui.FlatbirdButtonVariant
import by.overpas.mauth.core.design.ui.FlatbirdSheet
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.design.ui.FlatbirdToast
import by.overpas.mauth.core.design.ui.FlatbirdToastIcon
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.core.qrimage.PickedImage
import by.overpas.mauth.core.qrimage.rememberQrImagePicker
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.accounts_image_cancel_label
import by.overpas.mauth.core.strings.accounts_image_choose_another_label
import by.overpas.mauth.core.strings.accounts_image_done_label
import by.overpas.mauth.core.strings.accounts_image_reading_label
import by.overpas.mauth.feature.accounts.image.AccountsImageComponent
import by.overpas.mauth.feature.accounts.image.ImageProblem
import by.overpas.mauth.feature.accounts.ui.AccountsTags
import org.jetbrains.compose.resources.stringResource
import by.overpas.mauth.core.design.Res as DesignRes

@Composable
fun AccountsImageUi(
    component: AccountsImageComponent,
    modifier: Modifier = Modifier,
    rememberImagePicker: @Composable (
        onResult: (PickedImage?) -> Unit,
    ) -> () -> Unit = { onResult ->
        rememberQrImagePicker(onResult)
    },
) {
    val state by component.state.collectAsStateWithLifecycle()
    val requestImage = rememberImagePicker(component::onPicked)
    DisposableEffect(component) {
        onDispose { component.onPicked(null) }
    }
    LaunchedEffect(state.isPickerRequested) {
        if (state.isPickerRequested) {
            requestImage()
            component.onLaunch()
        }
    }
    state.problem?.let { problem ->
        ImageUi(
            problem = problem,
            onDismiss = component::onProblemDismiss,
            onChooseAnotherClick = component::onChooseAnotherClick,
            modifier = modifier,
        )
    }
}

@Composable
fun AccountsImageStatusUi(
    component: AccountsImageComponent,
    modifier: Modifier = Modifier,
) {
    val state by component.state.collectAsStateWithLifecycle()
    FlatbirdToast(
        text = if (state.isReadingShown) {
            stringResource(Res.string.accounts_image_reading_label)
        } else {
            null
        },
        modifier = modifier,
        icon = FlatbirdToastIcon.Progress,
        testTag = AccountsTags.IMAGE_READING,
    )
}

@Composable
internal fun ImageUi(
    problem: ImageProblem,
    onDismiss: () -> Unit,
    onChooseAnotherClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isInfo = problem is ImageProblem.Duplicate
    FlatbirdSheet(
        title = problem.title(),
        onDismissRequest = onDismiss,
        actions = {
            FlatbirdButton(
                text = if (isInfo) {
                    stringResource(Res.string.accounts_image_done_label)
                } else {
                    stringResource(Res.string.accounts_image_cancel_label)
                },
                onClick = onDismiss,
                modifier = Modifier.testTag(AccountsTags.IMAGE_PROBLEM_CLOSE_BUTTON),
                variant = FlatbirdButtonVariant.Secondary,
            )
            FlatbirdButton(
                text = stringResource(Res.string.accounts_image_choose_another_label),
                onClick = onChooseAnotherClick,
                modifier = Modifier.testTag(AccountsTags.IMAGE_PROBLEM_CHOOSE_ANOTHER_BUTTON),
            )
        },
        modifier = modifier,
        icon = if (isInfo) DesignRes.drawable.ic_info else DesignRes.drawable.ic_warning,
        iconTone = if (isInfo) FlatbirdTone.Info else FlatbirdTone.Warning,
        titleTag = AccountsTags.IMAGE_PROBLEM_TITLE,
    ) {
        FlatbirdText(
            text = problem.message(),
            modifier = Modifier.testTag(AccountsTags.IMAGE_PROBLEM_MESSAGE),
            tone = FlatbirdTone.Secondary,
        )
    }
}
