package by.overpas.mauth.feature.accounts.image

sealed interface ImageProblem {

    data object NoCode : ImageProblem

    data object NotAnAccount : ImageProblem

    data class Duplicate(
        val issuer: String?,
        val name: String?,
    ) : ImageProblem

    data object Unreadable : ImageProblem

    data object SaveFailed : ImageProblem
}
