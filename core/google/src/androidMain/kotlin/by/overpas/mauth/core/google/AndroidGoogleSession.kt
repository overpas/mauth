package by.overpas.mauth.core.google

import android.content.Context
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

    override suspend fun end(account: GoogleAccount) {
        Identity.getAuthorizationClient(context)
            .revokeAccess(revokeAccessRequest(account))
            .await()
    }
}
