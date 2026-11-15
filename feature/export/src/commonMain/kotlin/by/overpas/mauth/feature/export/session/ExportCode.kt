package by.overpas.mauth.feature.export.session

data class ExportCode(
    val text: String,
    val accountCount: Int,
) {

    override fun toString(): String =
        "ExportCode(accountCount=$accountCount, text=redacted)"
}
