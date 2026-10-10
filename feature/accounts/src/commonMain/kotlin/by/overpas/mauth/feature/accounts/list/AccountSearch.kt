package by.overpas.mauth.feature.accounts.list

internal fun List<AccountItem>.search(query: String): List<AccountItem> {
    val text = query.trim()
    return if (text.isEmpty()) {
        this
    } else {
        filter { item ->
            item.issuer.orEmpty().contains(text, ignoreCase = true) ||
                item.name.orEmpty().contains(text, ignoreCase = true)
        }
    }
}
