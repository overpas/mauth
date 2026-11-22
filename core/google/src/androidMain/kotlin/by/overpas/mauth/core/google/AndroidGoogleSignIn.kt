package by.overpas.mauth.core.google

import android.content.Context
import com.google.android.gms.auth.api.identity.Identity
import dev.zacsweers.metro.Inject

@Inject
internal class AndroidGoogleSignIn(
    private val context: Context,
    private val accountStore: GoogleAccountStore,
    private val userInfo: GoogleUserInfoApi,
) : GoogleSignIn {

    override val isUiRequired: Boolean = true

    override suspend fun begin(loginHint: String?): Result<String> =
        Result.failure(GoogleException.NoAccess())

    override suspend fun finish(accessToken: String): Result<String> =
        userInfo.emailOf(accessToken)

    override suspend fun accessToken(): Result<String> =
        Identity.getAuthorizationClient(context)
            .authorize(authorizationRequest(accountStore.email()))
            .await()
            .toAccessToken()

    override suspend fun clear() =
        Unit
}
