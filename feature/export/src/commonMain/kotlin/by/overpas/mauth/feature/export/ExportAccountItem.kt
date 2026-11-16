package by.overpas.mauth.feature.export

data class ExportAccountItem(
    val id: String,
    val title: String,
    val subtitle: String?,
    val initial: String,
    val type: ExportAccountType,
    val isTicked: Boolean,
)
