package by.overpas.mauth.feature.export

import by.overpas.mauth.core.otp.HotpConfig
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.otp.migration.GoogleMigrationEncoder
import by.overpas.mauth.feature.export.session.ExportAccount
import by.overpas.mauth.feature.export.session.ExportSessionStore

private const val DEFAULT_DIGITS = 6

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
                marks = codes.indices.map { index -> index == codeIndex },
                isPreviousShown = codes.size > 1,
                isPreviousEnabled = codeIndex > 0,
                isLastCode = codeIndex == codes.lastIndex,
            )
        },
    )
}

private fun ExportAccount.toItem(isTicked: Boolean): ExportAccountItem {
    val title = (issuer ?: name).orEmpty()
    return ExportAccountItem(
        id = id,
        title = title,
        subtitle = name.takeIf { issuer != null },
        initial = title.take(1).uppercase(),
        type = when (config) {
            is HotpConfig -> ExportAccountType.Hotp

            is TotpConfig -> if (config.digits == DEFAULT_DIGITS) {
                ExportAccountType.TotpPeriod(seconds = config.period.inWholeSeconds)
            } else {
                ExportAccountType.TotpDigits(digits = config.digits)
            }
        },
        isTicked = isTicked,
    )
}
