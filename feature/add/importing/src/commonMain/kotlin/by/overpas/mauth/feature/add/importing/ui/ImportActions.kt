package by.overpas.mauth.feature.add.importing.ui

import androidx.compose.runtime.Stable
import by.overpas.mauth.feature.add.importing.ui.pick.ImportPickActions
import by.overpas.mauth.feature.add.importing.ui.review.ImportReviewActions
import by.overpas.mauth.feature.add.importing.ui.steps.ImportStepsActions

@Stable
internal data class ImportActions(
    val pick: ImportPickActions,
    val steps: ImportStepsActions,
    val review: ImportReviewActions,
)
