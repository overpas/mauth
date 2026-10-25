package by.overpas.mauth.feature.add.importing.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import by.overpas.mauth.core.camera.access.CameraAccessSheetTags
import by.overpas.mauth.core.design.ic_close
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.design.ui.Banner
import by.overpas.mauth.core.design.ui.BannerTone
import by.overpas.mauth.core.design.ui.FlatbirdIconButton
import by.overpas.mauth.core.design.ui.FlatbirdIconButtonSize
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.otp.OtpType
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.import_review_type_hotp
import by.overpas.mauth.core.strings.import_review_type_totp_digits
import by.overpas.mauth.core.strings.import_review_type_totp_period
import by.overpas.mauth.core.strings.import_scanner_notice_camera_error_message
import by.overpas.mauth.core.strings.import_scanner_notice_camera_error_title
import by.overpas.mauth.core.strings.import_scanner_notice_code_read_message
import by.overpas.mauth.core.strings.import_scanner_notice_code_read_title
import by.overpas.mauth.core.strings.import_scanner_notice_not_transfer_message
import by.overpas.mauth.core.strings.import_scanner_notice_not_transfer_title
import by.overpas.mauth.core.strings.import_scanner_notice_other_export_message
import by.overpas.mauth.core.strings.import_scanner_notice_other_export_title
import by.overpas.mauth.core.strings.scan_notice_info_description
import by.overpas.mauth.core.strings.scan_notice_warning_description
import by.overpas.mauth.feature.add.importing.ImportAccountType
import by.overpas.mauth.feature.add.importing.ImportNotice
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import by.overpas.mauth.core.design.Res as DesignRes

private const val DEFAULT_DIGITS = 6

internal fun importCameraAccessTags(): CameraAccessSheetTags =
    CameraAccessSheetTags(
        rationaleTitle = ImportTags.CAMERA_RATIONALE_TITLE,
        rationaleMessage = ImportTags.CAMERA_RATIONALE_MESSAGE,
        rationaleNote = ImportTags.CAMERA_RATIONALE_NOTE,
        rationaleDismissButton = ImportTags.CAMERA_RATIONALE_DISMISS_BUTTON,
        rationaleConfirmButton = ImportTags.CAMERA_RATIONALE_CONFIRM_BUTTON,
        offTitle = ImportTags.CAMERA_OFF_TITLE,
        offMessage = ImportTags.CAMERA_OFF_MESSAGE,
        offManualButton = ImportTags.CAMERA_OFF_MANUAL_BUTTON,
        offSettingsButton = ImportTags.CAMERA_OFF_SETTINGS_BUTTON,
    )

@Composable
internal fun ImportCloseTopBar(
    title: String,
    closeDescription: String,
    onCloseClick: () -> Unit,
    closeTag: String,
    titleTag: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(Dimens.topBar)
            .padding(horizontal = Dimens.space1),
        horizontalArrangement = Arrangement.spacedBy(Dimens.space1),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FlatbirdIconButton(
            icon = DesignRes.drawable.ic_close,
            contentDescription = closeDescription,
            onClick = onCloseClick,
            modifier = Modifier.testTag(closeTag),
            size = FlatbirdIconButtonSize.Large,
        )
        FlatbirdText(
            text = title,
            modifier = Modifier
                .semantics { heading() }
                .testTag(titleTag),
            style = FlatbirdTheme.typography.title2,
        )
    }
}

@Composable
internal fun ImportNoticeBanner(
    notice: ImportNotice,
    modifier: Modifier = Modifier,
) {
    val isInfo = notice is ImportNotice.CodeRead
    Banner(
        title = notice.title(),
        message = notice.message(),
        tone = if (isInfo) BannerTone.Info else BannerTone.Warning,
        toneDescription = if (isInfo) {
            stringResource(Res.string.scan_notice_info_description)
        } else {
            stringResource(Res.string.scan_notice_warning_description)
        },
        textTag = ImportTags.SCANNER_NOTICE,
        modifier = modifier,
    )
}

@Composable
private fun ImportNotice.title(): String =
    when (this) {
        is ImportNotice.CodeRead -> pluralStringResource(
            Res.plurals.import_scanner_notice_code_read_title,
            accounts,
            number,
            total,
            accounts,
        )

        ImportNotice.NotATransferCode -> stringResource(Res.string.import_scanner_notice_not_transfer_title)

        ImportNotice.AnotherExport -> stringResource(Res.string.import_scanner_notice_other_export_title)

        ImportNotice.CameraError -> stringResource(Res.string.import_scanner_notice_camera_error_title)
    }

@Composable
private fun ImportNotice.message(): String =
    when (this) {
        is ImportNotice.CodeRead -> stringResource(Res.string.import_scanner_notice_code_read_message)
        ImportNotice.NotATransferCode -> stringResource(Res.string.import_scanner_notice_not_transfer_message)
        ImportNotice.AnotherExport -> stringResource(Res.string.import_scanner_notice_other_export_message)
        ImportNotice.CameraError -> stringResource(Res.string.import_scanner_notice_camera_error_message)
    }

@Composable
internal fun ImportAccountType.text(): String =
    when {
        kind == OtpType.HOTP -> stringResource(Res.string.import_review_type_hotp)
        digits == DEFAULT_DIGITS -> stringResource(Res.string.import_review_type_totp_period, periodSeconds)
        else -> stringResource(Res.string.import_review_type_totp_digits, digits)
    }
