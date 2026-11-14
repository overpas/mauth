package by.overpas.mauth.feature.add.importing

import by.overpas.mauth.feature.add.importing.session.ImportSessionStore

internal fun ImportSessionStore.State.toScannerState(): ImportScannerState =
    ImportScannerState(
        notice = notice,
        isTorchOn = isTorchOn,
        isTorchAvailable = isTorchAvailable,
        readMarks = (0..<batchSize).map { index -> index in batches },
        accountsFound = batches.values.sumOf { accounts -> accounts.size },
        missingNumbers = (0..<batchSize)
            .filter { index -> index !in batches }
            .map { index -> index + 1 },
        isMissingCodesShown = isMissingCodesShown,
    )
