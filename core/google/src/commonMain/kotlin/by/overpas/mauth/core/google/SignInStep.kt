package by.overpas.mauth.core.google

sealed interface SignInStep {

    data object ConsentNeeded : SignInStep

    data class SignedIn(val account: GoogleAccount) : SignInStep
}
