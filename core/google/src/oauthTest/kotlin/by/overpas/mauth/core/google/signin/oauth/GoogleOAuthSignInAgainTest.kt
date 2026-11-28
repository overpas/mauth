package by.overpas.mauth.core.google.signin.oauth

import by.overpas.mauth.core.google.FakeNetworkClient
import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.google.account.GoogleUserInfoUrls
import by.overpas.mauth.core.google.account.NetworkGoogleUserInfoApi
import by.overpas.mauth.core.google.error.GoogleException
import by.overpas.mauth.core.google.signin.SignInStep
import by.overpas.mauth.core.google.url.queryParameters
import by.overpas.mauth.core.network.NetworkResponse
import by.overpas.mauth.core.test.TestJsonCodec
import kotlinx.coroutines.test.runTest
import kotlin.io.encoding.Base64
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Instant

internal class GoogleOAuthSignInAgainTest {

    private val googleUserInfoUrls =
        GoogleUserInfoUrls(userInfo = "https://openidconnect.googleapis.com/v1/userinfo")
    private val now = Instant.fromEpochSeconds(1_000_000L)
    private val driveScope = "https://www.googleapis.com/auth/drive.appdata"
    private val googleOAuthConfig = GoogleOAuthConfig(
        authorizeUrl = "https://accounts.google.com/o/oauth2/v2/auth",
        tokenUrl = "https://oauth2.googleapis.com/token",
        driveScope = driveScope,
        accountScopes = "openid email",
    )
    private val base64Url = Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT)
    private val idToken = "e30." +
        base64Url.encode("""{"email":"user@example.com"}""".encodeToByteArray()) +
        ".sig"
    private val redirectUri = "http://127.0.0.1:5000"
    private val approve: (String) -> Result<String> = { url ->
        Result.success(
            "$redirectUri/?code=the-code&state=${url.queryParameters().getValue("state")}",
        )
    }

    @Test
    fun `sign in again with the same account keeps the refresh token`() =
        runTest {
            val tokens = FakeRefreshTokenStore()
            val network = FakeNetworkClient(
                listOf(
                    Result.success(
                        NetworkResponse(
                            """{"access_token":"a","refresh_token":"r","id_token":"$idToken"}""",
                        ),
                    ),
                ),
            )
            val sut = GoogleOAuthSignIn(
                googleTokenApi = GoogleTokenApi(
                    networkClient = network,
                    jsonCodec = TestJsonCodec(),
                    oAuthClientCredentials = OAuthClientCredentials(id = "client", secret = null),
                    googleOAuthConfig = googleOAuthConfig,
                ),
                browserAuthorizer = FakeBrowserAuthorizer(redirectUri, approve),
                oAuthClientCredentials = OAuthClientCredentials(id = "client", secret = null),
                googleOAuthConfig = googleOAuthConfig,
                oAuthSession = DefaultOAuthSession(
                    googleTokenApi = GoogleTokenApi(
                        networkClient = network,
                        jsonCodec = TestJsonCodec(),
                        oAuthClientCredentials = OAuthClientCredentials(
                            id = "client",
                            secret = null,
                        ),
                        googleOAuthConfig = googleOAuthConfig,
                    ),
                    refreshTokenStore = tokens,
                    currentTime = { now },
                ),
                googleAccountResolver = GoogleAccountResolver(
                    jsonCodec = TestJsonCodec(),
                    googleUserInfoApi = NetworkGoogleUserInfoApi(
                        networkClient = network,
                        jsonCodec = TestJsonCodec(),
                        googleUserInfoUrls = googleUserInfoUrls,
                    ),
                ),
            )
            val expected = Result.success(
                SignInStep.SignedIn(GoogleAccount("user@example.com")),
            ) to "r"

            val result = sut.begin(GoogleAccount("user@example.com"))
            val actual = result to tokens.read().getOrNull()

            assertEquals(expected, actual)
        }

    @Test
    fun `sign in again with another account is an unknown failure and keeps no token`() =
        runTest {
            val tokens = FakeRefreshTokenStore()
            val network = FakeNetworkClient(
                listOf(
                    Result.success(
                        NetworkResponse(
                            """{"access_token":"a","refresh_token":"r","id_token":"$idToken"}""",
                        ),
                    ),
                ),
            )
            val sut = GoogleOAuthSignIn(
                googleTokenApi = GoogleTokenApi(
                    networkClient = network,
                    jsonCodec = TestJsonCodec(),
                    oAuthClientCredentials = OAuthClientCredentials(id = "client", secret = null),
                    googleOAuthConfig = googleOAuthConfig,
                ),
                browserAuthorizer = FakeBrowserAuthorizer(redirectUri, approve),
                oAuthClientCredentials = OAuthClientCredentials(id = "client", secret = null),
                googleOAuthConfig = googleOAuthConfig,
                oAuthSession = DefaultOAuthSession(
                    googleTokenApi = GoogleTokenApi(
                        networkClient = network,
                        jsonCodec = TestJsonCodec(),
                        oAuthClientCredentials = OAuthClientCredentials(
                            id = "client",
                            secret = null,
                        ),
                        googleOAuthConfig = googleOAuthConfig,
                    ),
                    refreshTokenStore = tokens,
                    currentTime = { now },
                ),
                googleAccountResolver = GoogleAccountResolver(
                    jsonCodec = TestJsonCodec(),
                    googleUserInfoApi = NetworkGoogleUserInfoApi(
                        networkClient = network,
                        jsonCodec = TestJsonCodec(),
                        googleUserInfoUrls = googleUserInfoUrls,
                    ),
                ),
            )
            val expected = true to null

            val failure = sut.begin(GoogleAccount("other@example.com")).exceptionOrNull()
            val actual = (failure is GoogleException.Unknown) to tokens.read().getOrNull()

            assertEquals(expected, actual)
        }
}
