package by.overpas.mauth.feature.export

data class ExportChooseState(
    val items: List<ExportAccountItem> = emptyList(),
    val unavailable: List<ExportAccountItem> = emptyList(),
    val tickedCount: Int = 0,
    val totalCount: Int = 0,
    val codeCount: Int = 0,
    val isTickAllShown: Boolean = true,
    val isShowEnabled: Boolean = false,
)
