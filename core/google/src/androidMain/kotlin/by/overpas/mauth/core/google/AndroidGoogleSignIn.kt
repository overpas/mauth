package by.overpas.mauth.core.google

import android.content.Context
import by.overpas.mauth.core.google.oauth.GoogleTokenApi
import by.overpas.mauth.core.google.oauth.TokenResponse
import com.google.android.gms.auth.api.identity.Identity
import kotlinx.coroutines.flow.first

internal class AndroidGoogleSignIn(
    private val context: Context,
    private val accountStore: GoogleAccountStore,
    private val tokenApi: GoogleTokenApi,
) : GoogleSignIn {

    override val isLauncherRequired: Boolean = true

    override suspend fun begin(loginHint: String?): Result<String> =
        Result.failure(GoogleException.NoAccess())

    override suspend fun finish(accessToken: String): Result<String> =
        tokenApi.emailOf(TokenResponse(accessToken = accessToken))

    override suspend fun accessToken(): Result<String> =
        Identity.getAuthorizationClient(context)
            .authorize(authorizationRequest(accountStore.email.first()))
            .await()
            .toAccessToken()

    override suspend fun clear() =
        Unit
}
