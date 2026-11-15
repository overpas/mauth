package by.overpas.mauth.feature.export

data class ExportAccountItem(
    val id: String,
    val issuer: String?,
    val name: String?,
    val type: ExportAccountType,
    val isTicked: Boolean,
)
