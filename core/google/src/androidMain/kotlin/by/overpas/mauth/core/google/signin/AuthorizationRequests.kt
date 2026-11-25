package by.overpas.mauth.core.google.signin

import android.accounts.Account
import by.overpas.mauth.core.google.account.GoogleAccount
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.common.Scopes
import com.google.android.gms.common.api.Scope

private const val GOOGLE_ACCOUNT_TYPE = "com.google"

private val scopes = listOf(Scope(Scopes.DRIVE_APPFOLDER), Scope(Scopes.EMAIL))

internal fun authorizationRequest(account: GoogleAccount?): AuthorizationRequest =
    AuthorizationRequest.builder()
        .setRequestedScopes(scopes)
        .apply {
            if (account == null) {
                setPrompt(AuthorizationRequest.Prompt.SELECT_ACCOUNT)
            } else {
                setAccount(Account(account.email, GOOGLE_ACCOUNT_TYPE))
            }
        }
        .build()
