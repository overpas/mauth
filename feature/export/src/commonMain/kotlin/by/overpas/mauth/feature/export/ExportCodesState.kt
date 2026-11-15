package by.overpas.mauth.feature.export

data class ExportCodesState(
    val text: String = "",
    val number: Int = 0,
    val total: Int = 0,
    val accountCount: Int = 0,
) {

    override fun toString(): String =
        "ExportCodesState(number=$number, total=$total, accountCount=$accountCount, text=redacted)"
}
