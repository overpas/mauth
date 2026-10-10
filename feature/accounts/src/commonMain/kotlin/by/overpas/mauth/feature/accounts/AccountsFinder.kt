package by.overpas.mauth.feature.accounts

interface AccountsFinder {

    fun onSearchQueryChange(query: String)

    fun onSearchClear()
}
