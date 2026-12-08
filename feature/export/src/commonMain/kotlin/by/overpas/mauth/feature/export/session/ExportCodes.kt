package by.overpas.mauth.feature.export.session

import by.overpas.mauth.core.otp.OtpAuthUriEncoder
import by.overpas.mauth.core.otp.migration.GoogleMigrationAccount
import by.overpas.mauth.core.otp.migration.GoogleMigrationEncoder

internal fun List<ExportAccount>.buildTransferCodes(
    migrationEncoder: GoogleMigrationEncoder,
): List<ExportCode> =
    migrationEncoder.encode(
        map { account ->
            GoogleMigrationAccount.Supported(
                name = account.name,
                issuer = account.issuer,
                config = account.config,
            )
        },
    ).map { code -> ExportCode.Transfer(text = code.text, accountCount = code.accountCount) }

internal fun List<ExportAccount>.buildSingleCodes(uriEncoder: OtpAuthUriEncoder): List<ExportCode> =
    map { account ->
        ExportCode.Single(
            text = uriEncoder.encode(
                name = account.name,
                issuer = account.issuer,
                config = account.config,
            ),
            account = account,
        )
    }
