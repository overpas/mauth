package by.overpas.mauth.feature.add.importing

import by.overpas.mauth.feature.add.importing.session.ImportSessionStore

internal fun ImportSessionStore.State.toImportState(): ImportState =
    ImportState(
        step = when (step) {
            ImportSessionStore.Step.Pick -> ImportStep.Pick
            ImportSessionStore.Step.GoogleSteps -> ImportStep.GoogleSteps
            ImportSessionStore.Step.TransferScanner -> ImportStep.TransferScanner
            ImportSessionStore.Step.Review -> ImportStep.Review
        },
        review = toReviewState(),
    )
