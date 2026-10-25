package by.overpas.mauth.feature.add.importing

data class ImportReviewState(
    val foundCount: Int = 0,
    val items: List<ImportReviewItem> = emptyList(),
    val skipped: List<ImportReviewItem> = emptyList(),
    val unsupported: List<ImportReviewItem> = emptyList(),
    val tickedCount: Int = 0,
    val isTickAllShown: Boolean = true,
    val isImportEnabled: Boolean = false,
    val hasFailed: Boolean = false,
)
