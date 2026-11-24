package by.overpas.mauth.core.google.signin.oauth

import by.overpas.mauth.core.google.account.AccessToken
import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.google.error.GoogleException
import by.overpas.mauth.core.google.signin.GoogleSignIn
import by.overpas.mauth.core.google.signin.SignInStep
import by.overpas.mauth.core.google.url.queryParameters
import by.overpas.mauth.core.kotlinx.result.flatMap
import dev.zacsweers.metro.Inject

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
            val session = AuthorizationSession.start(loginHint?.email)
            browserAuthorizer
                .authorize { redirectUri ->
                    session.url(
                        googleOAuthConfig = googleOAuthConfig,
                        clientId = oAuthClientCredentials.id,
                        redirectUri = redirectUri,
                    )
                }
                .fold(
                    onSuccess = { response ->
                        codeOf(
                            response,
                            session.state,
                        ).map { code -> code to response }
                    },
                    onFailure = { Result.failure(GoogleException.NoAccess()) },
                )
                .flatMap { (code, response) ->
                    googleTokenApi.exchange(
                        code = code,
                        verifier = session.verifier,
                        redirectUri = response.redirectUri,
                    )
                }
                .flatMap { token ->
                    token.refreshToken?.let {
                        Result.success(
                            token,
                        )
                    } ?: Result.failure(GoogleException.NoAccess())
                }
                .flatMap { token ->
                    googleAccountResolver
                        .resolve(
                            accessToken = AccessToken(token.accessToken),
                            idToken = token.idToken,
                        )
                        .onSuccess { oAuthSession.start(token) }
                }
                .map { account -> SignInStep.SignedIn(account) }
        }

    override suspend fun complete(accessToken: AccessToken): Result<GoogleAccount> =
        googleAccountResolver.resolve(accessToken = accessToken, idToken = null)

    private fun codeOf(
        response: BrowserResponse,
        state: String,
    ): Result<String> {
        val parameters = response.callbackUrl.queryParameters()
        val code = parameters["code"]
        return if (code != null && parameters["state"] == state) {
            Result.success(
                code,
            )
        } else {
            Result.failure(GoogleException.NoAccess())
        }
    }
}
