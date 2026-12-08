package by.overpas.mauth.feature.export.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.design.ui.FlatbirdText
import by.overpas.mauth.core.design.ui.FlatbirdTone
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.export_choose_type_hotp
import by.overpas.mauth.core.strings.export_choose_type_totp_digits
import by.overpas.mauth.core.strings.export_choose_type_totp_period
import by.overpas.mauth.feature.export.ExportAccountItem
import by.overpas.mauth.feature.export.ExportAccountType
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ExportAccountTexts(
    item: ExportAccountItem,
    modifier: Modifier = Modifier,
    titleTag: String? = null,
    subtitleTag: String? = null,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(Dimens.spaceHalf)) {
        FlatbirdText(
            text = item.title,
            modifier = titleTag?.let { tag -> Modifier.testTag(tag) } ?: Modifier,
            style = FlatbirdTheme.typography.bodyStrong,
        )
        item.subtitle?.let { subtitle ->
            FlatbirdText(
                text = subtitle,
                modifier = subtitleTag?.let { tag -> Modifier.testTag(tag) } ?: Modifier,
                style = FlatbirdTheme.typography.bodySmall,
                tone = FlatbirdTone.Secondary,
            )
        }
    }
}

@Composable
internal fun ExportAccountType.text(): String =
    when (this) {
        ExportAccountType.Hotp -> stringResource(Res.string.export_choose_type_hotp)

        is ExportAccountType.TotpPeriod -> stringResource(
            Res.string.export_choose_type_totp_period,
            seconds,
        )

        is ExportAccountType.TotpDigits -> stringResource(
            Res.string.export_choose_type_totp_digits,
            digits,
        )
    }
