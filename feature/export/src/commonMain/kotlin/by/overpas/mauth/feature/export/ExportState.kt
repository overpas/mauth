package by.overpas.mauth.feature.export

data class ExportState(
    val choose: ExportChooseState = ExportChooseState(),
    val codes: ExportCodesState = ExportCodesState(),
)
