package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.google.account.GoogleAccount

data class SignInRequest(val loginHint: GoogleAccount?)
