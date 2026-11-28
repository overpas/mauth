package by.overpas.mauth.feature.add.manual

sealed interface SecretError {

    data object Empty : SecretError

    data object InvalidBase32 : SecretError

    data object Incomplete : SecretError
}
