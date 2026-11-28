package by.overpas.mauth.core.google.signin.oauth

import by.overpas.mauth.core.google.account.AccessToken
import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.google.error.GoogleException
import by.overpas.mauth.core.google.error.mapRequestFailure
import by.overpas.mauth.core.google.signin.GoogleSignIn
import by.overpas.mauth.core.google.signin.SignInStep
import by.overpas.mauth.core.google.signin.oauth.response.TokenResponse
import by.overpas.mauth.core.google.url.queryParameters
import by.overpas.mauth.core.kotlinx.result.flatMap
import dev.zacsweers.metro.Inject

private const val ACCESS_DENIED = "access_denied"

@Inject
internal class GoogleOAuthSignIn(
    private val googleTokenApi: GoogleTokenApi,
    private val browserAuthorizer: BrowserAuthorizer,
    private val oAuthSession: OAuthSession,
    private val googleAccountResolver: GoogleAccountResolver,
    private val oAuthClientCredentials: OAuthClientCredentials,
    private val googleOAuthConfig: GoogleOAuthConfig,
) : GoogleSignIn {

    override suspend fun begin(loginHint: GoogleAccount?): Result<SignInStep> =
        if (oAuthClientCredentials.id.isEmpty()) {
            Result.failure(GoogleException.NoAccess())
        } else {
            val attempt = AuthorizationAttempt.create(loginHint?.email)
            browserAuthorizer
                .authorize { redirectUri ->
                    attempt.url(
                        googleOAuthConfig = googleOAuthConfig,
                        clientId = oAuthClientCredentials.id,
                        redirectUri = redirectUri,
                    )
                }
                .mapRequestFailure()
                .flatMap { response ->
                    codeOf(response, attempt.state).map { code -> code to response }
                }
                .flatMap { (code, response) ->
                    googleTokenApi.exchange(
                        code = code,
                        verifier = attempt.verifier,
                        redirectUri = response.redirectUri,
                    )
                }
                .flatMap { token ->
                    if (token.refreshToken != null && token.isDriveGranted()) {
                        Result.success(token)
                    } else {
                        Result.failure(GoogleException.NoAccess())
                    }
                }
                .flatMap { token ->
                    googleAccountResolver
                        .resolve(
                            accessToken = AccessToken(token.accessToken),
                            idToken = token.idToken,
                        )
                        .flatMap { account ->
                            if (loginHint == null || loginHint == account) {
                                Result.success(account)
                            } else {
                                Result.failure(GoogleException.Unknown())
                            }
                        }
                        .onSuccess { oAuthSession.start(token) }
                }
                .map { account -> SignInStep.SignedIn(account) }
        }

    override suspend fun complete(accessToken: AccessToken): Result<GoogleAccount> =
        googleAccountResolver.resolve(accessToken = accessToken, idToken = null)

    private fun TokenResponse.isDriveGranted(): Boolean =
        scope == null || googleOAuthConfig.driveScope in scope.split(' ')

    private fun codeOf(
        response: BrowserResponse,
        state: String,
    ): Result<String> {
        val parameters = response.callbackUrl.queryParameters()
        val code = parameters["code"]
        return when {
            parameters["error"] == ACCESS_DENIED -> Result.failure(GoogleException.NoAccess())
            code != null && parameters["state"] == state -> Result.success(code)
            else -> Result.failure(GoogleException.Unknown())
        }
    }
}
