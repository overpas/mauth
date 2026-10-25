package by.overpas.mauth.feature.add.importing

import by.overpas.mauth.core.otp.OtpType
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore
import by.overpas.mauth.feature.add.importing.session.ReviewAccount

internal fun ImportSessionStore.State.toReviewState(): ImportReviewState {
    val data = review
    return if (data == null) {
        ImportReviewState()
    } else {
        val toItem = { reviewAccount: ReviewAccount ->
            val config = reviewAccount.account.config
            ImportReviewItem(
                key = reviewAccount.key,
                issuer = reviewAccount.account.issuer,
                name = reviewAccount.account.name,
                type = ImportAccountType(
                    kind = if (config is TotpConfig) OtpType.TOTP else OtpType.HOTP,
                    digits = config.digits,
                    periodSeconds = if (config is TotpConfig) config.period.inWholeSeconds else 0L,
                ),
                isTicked = reviewAccount.key in tickedKeys,
            )
        }
        ImportReviewState(
            foundCount = data.fresh.size + data.skipped.size + data.unsupported.size,
            items = data.fresh.map(toItem),
            skipped = data.skipped.map(toItem).map { item -> item.copy(isTicked = false) },
            unsupported = data.unsupported.mapIndexed { index, account ->
                ImportReviewItem(
                    key = index,
                    issuer = account.issuer,
                    name = account.name,
                    type = null,
                    isTicked = false,
                )
            },
            tickedCount = tickedKeys.size,
            isTickAllShown = tickedKeys.size < data.fresh.size,
            isImportEnabled = tickedKeys.isNotEmpty() && !isImporting,
            hasFailed = hasImportFailed,
        )
    }
}
