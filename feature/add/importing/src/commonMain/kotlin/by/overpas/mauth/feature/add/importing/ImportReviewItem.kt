package by.overpas.mauth.feature.add.importing

data class ImportReviewItem(
    val key: Int,
    val issuer: String?,
    val name: String?,
    val type: ImportAccountType?,
    val isTicked: Boolean,
)
