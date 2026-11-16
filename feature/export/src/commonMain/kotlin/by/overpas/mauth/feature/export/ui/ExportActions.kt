package by.overpas.mauth.feature.export.ui

import androidx.compose.runtime.Stable
import by.overpas.mauth.feature.export.ui.choose.ExportChooseActions
import by.overpas.mauth.feature.export.ui.codes.ExportCodesActions
import by.overpas.mauth.feature.export.ui.pick.ExportPickActions
import by.overpas.mauth.feature.export.ui.warning.ExportWarningActions

@Stable
internal data class ExportActions(
    val pick: ExportPickActions,
    val choose: ExportChooseActions,
    val warning: ExportWarningActions,
    val codes: ExportCodesActions,
)
