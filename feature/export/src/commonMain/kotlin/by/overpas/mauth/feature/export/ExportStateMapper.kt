package by.overpas.mauth.feature.export

import by.overpas.mauth.core.otp.OtpType
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.otp.migration.GoogleMigrationEncoder
import by.overpas.mauth.feature.export.session.ExportAccount
import by.overpas.mauth.feature.export.session.ExportSessionStore

internal fun ExportSessionStore.State.toExportState(encoder: GoogleMigrationEncoder): ExportState {
    val exportable = accounts.filter(ExportAccount::isExportable)
    val code = codes.getOrNull(codeIndex)
    return ExportState(
        step = when (step) {
            ExportSessionStore.Step.Pick -> ExportStep.Pick
            ExportSessionStore.Step.Choose -> ExportStep.Choose
            ExportSessionStore.Step.Codes -> ExportStep.Codes
        },
        isWarningShown = isWarningShown,
        choose = ExportChooseState(
            items = exportable.map { account ->
                account.toItem(
                    isTicked = account.id in tickedIds,
                )
            },
            unavailable = accounts
                .filterNot(ExportAccount::isExportable)
                .map { account -> account.toItem(isTicked = false) },
            tickedCount = tickedIds.size,
            totalCount = exportable.size,
            codeCount = encoder.codeCount(tickedIds.size),
            isTickAllAvailable = exportable.isNotEmpty(),
            isTickAllShown = tickedIds.size < exportable.size,
            isShowEnabled = tickedIds.isNotEmpty(),
        ),
        codes = if (code == null) {
            ExportCodesState()
        } else {
            ExportCodesState(
                text = code.text,
                number = codeIndex + 1,
                total = codes.size,
                accountCount = code.accountCount,
            )
        },
    )
}

private fun ExportAccount.toItem(isTicked: Boolean): ExportAccountItem =
    ExportAccountItem(
        id = id,
        issuer = issuer,
        name = name,
        type = ExportAccountType(
            kind = if (config is TotpConfig) OtpType.TOTP else OtpType.HOTP,
            digits = config.digits,
            periodSeconds = if (config is TotpConfig) config.period.inWholeSeconds else 0L,
        ),
        isTicked = isTicked,
    )
