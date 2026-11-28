package by.overpas.mauth.core.google.signin

import by.overpas.mauth.core.google.account.GoogleAccount

sealed interface SignInStep {

    data object ConsentNeeded : SignInStep

    data class SignedIn(val account: GoogleAccount) : SignInStep
}
