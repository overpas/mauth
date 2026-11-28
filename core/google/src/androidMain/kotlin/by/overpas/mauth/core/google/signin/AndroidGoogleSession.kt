package by.overpas.mauth.core.google.signin

import android.content.Context
import by.overpas.mauth.core.google.account.AccessToken
import by.overpas.mauth.core.google.account.GoogleAccountStore
import com.google.android.gms.auth.api.identity.ClearTokenRequest
import com.google.android.gms.auth.api.identity.Identity
import dev.zacsweers.metro.Inject

@Inject
internal class AndroidGoogleSession(
    private val context: Context,
    private val googleAccountStore: GoogleAccountStore,
) : GoogleSession {

    override suspend fun accessToken(): Result<AccessToken> =
        Identity.getAuthorizationClient(context)
            .authorize(authorizationRequest(googleAccountStore.read()))
            .await()
            .accessToken()

    override suspend fun invalidate(accessToken: AccessToken) {
        Identity.getAuthorizationClient(context)
            .clearToken(ClearTokenRequest.builder().setToken(accessToken.value).build())
            .await()
    }

    override suspend fun end() =
        Unit
}
