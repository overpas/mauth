package by.overpas.mauth.feature.export

data class ExportChooseState(
    val way: ExportWay = ExportWay.TransferCodes,
    val items: List<ExportAccountItem> = emptyList(),
    val unavailable: List<ExportAccountItem> = emptyList(),
    val tickedCount: Int = 0,
    val totalCount: Int = 0,
    val codeCount: Int = 0,
    val isTickAllAvailable: Boolean = false,
    val isTickAllShown: Boolean = true,
    val isShowEnabled: Boolean = false,
)
