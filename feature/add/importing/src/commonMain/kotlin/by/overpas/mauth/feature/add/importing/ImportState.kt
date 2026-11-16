package by.overpas.mauth.feature.add.importing

data class ImportState(
    val step: ImportStep = ImportStep.Pick,
    val review: ImportReviewState = ImportReviewState(),
)
