package by.overpas.mauth.feature.accounts.ui.image

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.core.design.ui.FlatbirdToast
import by.overpas.mauth.core.design.ui.FlatbirdToastIcon
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.accounts_image_duplicate_message
import by.overpas.mauth.core.strings.accounts_image_duplicate_name_message
import by.overpas.mauth.core.strings.accounts_image_duplicate_title
import by.overpas.mauth.core.strings.accounts_image_no_code_message
import by.overpas.mauth.core.strings.accounts_image_no_code_title
import by.overpas.mauth.core.strings.accounts_image_not_account_message
import by.overpas.mauth.core.strings.accounts_image_not_account_title
import by.overpas.mauth.core.strings.accounts_image_reading_label
import by.overpas.mauth.core.strings.accounts_image_save_failed_message
import by.overpas.mauth.core.strings.accounts_image_save_failed_title
import by.overpas.mauth.core.strings.accounts_image_unreadable_message
import by.overpas.mauth.core.strings.accounts_image_unreadable_title
import by.overpas.mauth.feature.accounts.image.ImageProblem
import by.overpas.mauth.feature.accounts.ui.AccountsTags
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ImageReadingToast(
    isShown: Boolean,
    modifier: Modifier = Modifier,
) {
    FlatbirdToast(
        text = if (isShown) stringResource(Res.string.accounts_image_reading_label) else null,
        modifier = modifier.testTag(AccountsTags.IMAGE_READING),
        icon = FlatbirdToastIcon.Progress,
    )
}

@Composable
internal fun ImageProblem.title(): String =
    when (this) {
        ImageProblem.NoCode -> stringResource(Res.string.accounts_image_no_code_title)
        ImageProblem.NotAnAccount -> stringResource(Res.string.accounts_image_not_account_title)
        is ImageProblem.Duplicate -> stringResource(Res.string.accounts_image_duplicate_title, label())
        ImageProblem.Unreadable -> stringResource(Res.string.accounts_image_unreadable_title)
        ImageProblem.SaveFailed -> stringResource(Res.string.accounts_image_save_failed_title)
    }

@Composable
internal fun ImageProblem.message(): String =
    when (this) {
        ImageProblem.NoCode -> stringResource(Res.string.accounts_image_no_code_message)

        ImageProblem.NotAnAccount -> stringResource(Res.string.accounts_image_not_account_message)

        is ImageProblem.Duplicate -> if (issuer != null && name != null) {
            stringResource(Res.string.accounts_image_duplicate_message, name, issuer)
        } else {
            stringResource(Res.string.accounts_image_duplicate_name_message, label())
        }

        ImageProblem.Unreadable -> stringResource(Res.string.accounts_image_unreadable_message)

        ImageProblem.SaveFailed -> stringResource(Res.string.accounts_image_save_failed_message)
    }

private fun ImageProblem.Duplicate.label(): String =
    issuer ?: name.orEmpty()
