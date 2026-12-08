package by.overpas.mauth.feature.export.session

import by.overpas.mauth.feature.export.session.ExportSessionStore.Way

internal fun List<ExportAccount>.exportableIn(way: Way): List<ExportAccount> =
    when (way) {
        Way.TransferCodes -> filter(ExportAccount::isTransferExportable)
        Way.SingleCodes -> this
    }
