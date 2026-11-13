package by.overpas.mauth.feature.add.scan.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import by.overpas.mauth.core.design.ic_close
import by.overpas.mauth.core.design.ic_key
import by.overpas.mauth.core.design.ic_torch
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.design.ui.Banner
import by.overpas.mauth.core.design.ui.BannerTone
import by.overpas.mauth.core.design.ui.FlatbirdButton
import by.overpas.mauth.core.design.ui.FlatbirdButtonVariant
import by.overpas.mauth.core.design.ui.FlatbirdIconButton
import by.overpas.mauth.core.design.ui.FlatbirdIconButtonSize
import by.overpas.mauth.core.design.ui.FlatbirdIconButtonVariant
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.scan_close_description
import by.overpas.mauth.core.strings.scan_enter_manually_label
import by.overpas.mauth.core.strings.scan_notice_camera_error_message
import by.overpas.mauth.core.strings.scan_notice_camera_error_title
import by.overpas.mauth.core.strings.scan_notice_duplicate_account_label
import by.overpas.mauth.core.strings.scan_notice_duplicate_message
import by.overpas.mauth.core.strings.scan_notice_duplicate_title
import by.overpas.mauth.core.strings.scan_notice_info_description
import by.overpas.mauth.core.strings.scan_notice_not_account_message
import by.overpas.mauth.core.strings.scan_notice_not_account_title
import by.overpas.mauth.core.strings.scan_notice_save_error_message
import by.overpas.mauth.core.strings.scan_notice_save_error_title
import by.overpas.mauth.core.strings.scan_notice_warning_description
import by.overpas.mauth.core.strings.scan_title
import by.overpas.mauth.core.strings.scan_torch_description
import by.overpas.mauth.feature.add.scan.ScanNotice
import org.jetbrains.compose.resources.stringResource
import by.overpas.mauth.core.design.Res as DesignRes

@Composable
internal fun ScanTopBar(
    isTorchAvailable: Boolean,
    isTorchOn: Boolean,
    onCloseClick: () -> Unit,
    onTorchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
            )
            .height(Dimens.topBar)
            .padding(horizontal = Dimens.space2),
        horizontalArrangement = Arrangement.spacedBy(Dimens.space3),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FlatbirdIconButton(
            icon = DesignRes.drawable.ic_close,
            contentDescription = stringResource(Res.string.scan_close_description),
            onClick = onCloseClick,
            modifier = Modifier.testTag(ScanTags.CLOSE_BUTTON),
            size = FlatbirdIconButtonSize.Large,
        )
        FlatbirdText(
            text = stringResource(Res.string.scan_title),
            modifier = Modifier
                .weight(1f)
                .semantics { heading() }
                .testTag(ScanTags.TITLE),
            style = FlatbirdTheme.typography.title2,
        )
        if (isTorchAvailable) {
            FlatbirdIconButton(
                icon = DesignRes.drawable.ic_torch,
                contentDescription = stringResource(Res.string.scan_torch_description),
                onClick = onTorchClick,
                modifier = Modifier.testTag(ScanTags.TORCH_BUTTON),
                size = FlatbirdIconButtonSize.Large,
                variant = FlatbirdIconButtonVariant.Secondary,
                isActive = isTorchOn,
            )
        }
    }
}

@Composable
internal fun ScanBottomBar(
    onEnterManuallyClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FlatbirdButton(
        text = stringResource(Res.string.scan_enter_manually_label),
        onClick = onEnterManuallyClick,
        modifier = modifier
            .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
            .padding(horizontal = Dimens.space4, vertical = Dimens.space4)
            .testTag(ScanTags.ENTER_MANUALLY_BUTTON),
        variant = FlatbirdButtonVariant.Secondary,
        icon = DesignRes.drawable.ic_key,
    )
}

@Composable
internal fun ScanNoticeBanner(
    notice: ScanNotice,
    modifier: Modifier = Modifier,
) {
    val isInfo = notice is ScanNotice.Duplicate
    Banner(
        title = notice.title(),
        message = notice.message(),
        tone = if (isInfo) BannerTone.Info else BannerTone.Warning,
        toneDescription = if (isInfo) {
            stringResource(Res.string.scan_notice_info_description)
        } else {
            stringResource(Res.string.scan_notice_warning_description)
        },
        textTag = ScanTags.NOTICE,
        modifier = modifier,
    )
}

@Composable
private fun ScanNotice.title(): String =
    when (this) {
        ScanNotice.NotAnAccount -> stringResource(Res.string.scan_notice_not_account_title)

        is ScanNotice.Duplicate -> stringResource(
            Res.string.scan_notice_duplicate_title,
            accountLabel(),
        )

        ScanNotice.CameraError -> stringResource(Res.string.scan_notice_camera_error_title)

        ScanNotice.SaveFailed -> stringResource(Res.string.scan_notice_save_error_title)
    }

@Composable
private fun ScanNotice.message(): String =
    when (this) {
        ScanNotice.NotAnAccount -> stringResource(Res.string.scan_notice_not_account_message)
        is ScanNotice.Duplicate -> stringResource(Res.string.scan_notice_duplicate_message)
        ScanNotice.CameraError -> stringResource(Res.string.scan_notice_camera_error_message)
        ScanNotice.SaveFailed -> stringResource(Res.string.scan_notice_save_error_message)
    }

@Composable
private fun ScanNotice.Duplicate.accountLabel(): String =
    if (issuer != null && name != null) {
        stringResource(Res.string.scan_notice_duplicate_account_label, issuer, name)
    } else {
        issuer ?: name.orEmpty()
    }
