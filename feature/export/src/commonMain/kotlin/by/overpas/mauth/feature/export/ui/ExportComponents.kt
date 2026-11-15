package by.overpas.mauth.feature.export.ui

import androidx.compose.runtime.Composable
import by.overpas.mauth.core.otp.OtpType
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.export_choose_type_hotp
import by.overpas.mauth.core.strings.export_choose_type_totp_digits
import by.overpas.mauth.core.strings.export_choose_type_totp_period
import by.overpas.mauth.feature.export.ExportAccountType
import org.jetbrains.compose.resources.stringResource

private const val DEFAULT_DIGITS = 6

@Composable
internal fun ExportAccountType.text(): String =
    when {
        kind == OtpType.HOTP -> stringResource(Res.string.export_choose_type_hotp)

        digits == DEFAULT_DIGITS -> stringResource(
            Res.string.export_choose_type_totp_period,
            periodSeconds,
        )

        else -> stringResource(Res.string.export_choose_type_totp_digits, digits)
    }
