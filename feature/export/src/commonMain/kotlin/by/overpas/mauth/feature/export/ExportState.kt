package by.overpas.mauth.feature.export

data class ExportState(
    val step: ExportStep = ExportStep.Pick,
    val isWarningShown: Boolean = false,
    val choose: ExportChooseState = ExportChooseState(),
    val codes: ExportCodesState = ExportCodesState(),
)
