package by.overpas.mauth.feature.export.ui

import androidx.compose.runtime.Composable
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.export_choose_type_hotp
import by.overpas.mauth.core.strings.export_choose_type_totp_digits
import by.overpas.mauth.core.strings.export_choose_type_totp_period
import by.overpas.mauth.feature.export.ExportAccountType
import org.jetbrains.compose.resources.stringResource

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
