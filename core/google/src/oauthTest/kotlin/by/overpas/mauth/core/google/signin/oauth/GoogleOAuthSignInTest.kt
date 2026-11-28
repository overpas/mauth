package by.overpas.mauth.core.google.signin.oauth

import by.overpas.mauth.core.google.FakeNetworkClient
import by.overpas.mauth.core.google.account.AccessToken
import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.google.account.GoogleUserInfoUrls
import by.overpas.mauth.core.google.account.NetworkGoogleUserInfoApi
import by.overpas.mauth.core.google.error.GoogleException
import by.overpas.mauth.core.google.signin.SignInStep
import by.overpas.mauth.core.google.url.queryParameters
import by.overpas.mauth.core.network.NetworkException
import by.overpas.mauth.core.network.NetworkResponse
import by.overpas.mauth.core.test.TestJsonCodec
import kotlinx.coroutines.test.runTest
import kotlin.io.encoding.Base64
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Instant

internal class GoogleOAuthSignInTest {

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
    private val cancellation = GoogleException.NoAccess()
    private val browserFailure = IllegalStateException("broken")
    private val revoked = NetworkException.Http(
        status = 400,
        body = """{"error":"invalid_grant"}""",
    )
    private val approve: (String) -> Result<String> = { url ->
        Result.success(
            "$redirectUri/?code=the-code&state=${url.queryParameters().getValue("state")}",
        )
    }

    @Test
    fun `sign in asks for the app data scope with a proof key`() =
        runTest {
            val browser = FakeBrowserAuthorizer(redirectUri, approve)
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
                browserAuthorizer = browser,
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
                    refreshTokenStore = FakeRefreshTokenStore(),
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
            val expected = listOf(
                "https://accounts.google.com/o/oauth2/v2/auth",
                "code",
                "client",
                redirectUri,
                "https://www.googleapis.com/auth/drive.appdata openid email",
                "S256",
                "me@example.com",
            )

            sut.begin(GoogleAccount("me@example.com"))
            val url = browser.urls.single()
            val parameters = url.queryParameters()
            val actual = listOf(
                url.substringBefore('?'),
                parameters["response_type"],
                parameters["client_id"],
                parameters["redirect_uri"],
                parameters["scope"],
                parameters["code_challenge_method"],
                parameters["login_hint"],
            )

            assertEquals(expected, actual)
        }

    @Test
    fun `sign in exchanges the code with the verifier of the challenge`() =
        runTest {
            val browser = FakeBrowserAuthorizer(redirectUri, approve)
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
                    oAuthClientCredentials = OAuthClientCredentials(
                        id = "client",
                        secret = "secret",
                    ),
                    googleOAuthConfig = googleOAuthConfig,
                ),
                browserAuthorizer = browser,
                oAuthClientCredentials = OAuthClientCredentials(id = "client", secret = null),
                googleOAuthConfig = googleOAuthConfig,
                oAuthSession = DefaultOAuthSession(
                    googleTokenApi = GoogleTokenApi(
                        networkClient = network,
                        jsonCodec = TestJsonCodec(),
                        oAuthClientCredentials = OAuthClientCredentials(
                            id = "client",
                            secret = "secret",
                        ),
                        googleOAuthConfig = googleOAuthConfig,
                    ),
                    refreshTokenStore = FakeRefreshTokenStore(),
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
            val expected = listOf<Any?>(
                "authorization_code",
                "the-code",
                "client",
                "secret",
                redirectUri,
                true,
            )

            sut.begin(null)
            val challenge = browser.urls.single().queryParameters().getValue("code_challenge")
            val form = ("?" + network.requests.single().body.orEmpty()).queryParameters()
            val actual = listOf(
                form["grant_type"],
                form["code"],
                form["client_id"],
                form["client_secret"],
                form["redirect_uri"],
                codeChallenge(form.getValue("code_verifier")) == challenge,
            )

            assertEquals(expected, actual)
        }

    @Test
    fun `sign in gives the email of the id token and keeps the refresh token`() =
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

            val result = sut.begin(null)
            val actual = result to tokens.read().getOrNull()

            assertEquals(expected, actual)
        }

    @Test
    fun `sign in reads the email from the user info without an id token`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(
                    Result.success(
                        NetworkResponse("""{"access_token":"a","refresh_token":"r"}"""),
                    ),
                    Result.success(NetworkResponse("""{"email":"info@example.com"}""")),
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
                    refreshTokenStore = FakeRefreshTokenStore(),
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
                SignInStep.SignedIn(GoogleAccount("info@example.com")),
            ) to "Bearer a"

            val result = sut.begin(null)
            val actual = result to network.requests.last().headers["Authorization"]

            assertEquals(expected, actual)
        }

    @Test
    fun `sign in with no client id is no access and opens no browser`() =
        runTest {
            val browser = FakeBrowserAuthorizer(redirectUri, approve)
            val sut = GoogleOAuthSignIn(
                googleTokenApi = GoogleTokenApi(
                    networkClient = FakeNetworkClient(),
                    jsonCodec = TestJsonCodec(),
                    oAuthClientCredentials = OAuthClientCredentials(id = "", secret = null),
                    googleOAuthConfig = googleOAuthConfig,
                ),
                browserAuthorizer = browser,
                oAuthClientCredentials = OAuthClientCredentials(id = "", secret = null),
                googleOAuthConfig = googleOAuthConfig,
                oAuthSession = DefaultOAuthSession(
                    googleTokenApi = GoogleTokenApi(
                        networkClient = FakeNetworkClient(),
                        jsonCodec = TestJsonCodec(),
                        oAuthClientCredentials = OAuthClientCredentials(id = "", secret = null),
                        googleOAuthConfig = googleOAuthConfig,
                    ),
                    refreshTokenStore = FakeRefreshTokenStore(),
                    currentTime = { now },
                ),
                googleAccountResolver = GoogleAccountResolver(
                    jsonCodec = TestJsonCodec(),
                    googleUserInfoApi = NetworkGoogleUserInfoApi(
                        networkClient = FakeNetworkClient(),
                        jsonCodec = TestJsonCodec(),
                        googleUserInfoUrls = googleUserInfoUrls,
                    ),
                ),
            )
            val expected = true to 0

            val result = sut.begin(null).exceptionOrNull()
            val actual = (result is GoogleException.NoAccess) to browser.urls.size

            assertEquals(expected, actual)
        }

    @Test
    fun `sign in cancelled in the browser is no access`() =
        runTest {
            val cancelled = Result.failure<String>(cancellation)
            val browser = FakeBrowserAuthorizer(redirectUri) { cancelled }
            val sut = GoogleOAuthSignIn(
                googleTokenApi = GoogleTokenApi(
                    networkClient = FakeNetworkClient(),
                    jsonCodec = TestJsonCodec(),
                    oAuthClientCredentials = OAuthClientCredentials(id = "client", secret = null),
                    googleOAuthConfig = googleOAuthConfig,
                ),
                browserAuthorizer = browser,
                oAuthClientCredentials = OAuthClientCredentials(id = "client", secret = null),
                googleOAuthConfig = googleOAuthConfig,
                oAuthSession = DefaultOAuthSession(
                    googleTokenApi = GoogleTokenApi(
                        networkClient = FakeNetworkClient(),
                        jsonCodec = TestJsonCodec(),
                        oAuthClientCredentials = OAuthClientCredentials(
                            id = "client",
                            secret = null,
                        ),
                        googleOAuthConfig = googleOAuthConfig,
                    ),
                    refreshTokenStore = FakeRefreshTokenStore(),
                    currentTime = { now },
                ),
                googleAccountResolver = GoogleAccountResolver(
                    jsonCodec = TestJsonCodec(),
                    googleUserInfoApi = NetworkGoogleUserInfoApi(
                        networkClient = FakeNetworkClient(),
                        jsonCodec = TestJsonCodec(),
                        googleUserInfoUrls = googleUserInfoUrls,
                    ),
                ),
            )

            val actual = sut.begin(null).exceptionOrNull()

            assertIs<GoogleException.NoAccess>(actual)
        }

    @Test
    fun `sign in with a broken browser is an unknown failure`() =
        runTest {
            val broken = Result.failure<String>(browserFailure)
            val browser = FakeBrowserAuthorizer(redirectUri) { broken }
            val sut = GoogleOAuthSignIn(
                googleTokenApi = GoogleTokenApi(
                    networkClient = FakeNetworkClient(),
                    jsonCodec = TestJsonCodec(),
                    oAuthClientCredentials = OAuthClientCredentials(id = "client", secret = null),
                    googleOAuthConfig = googleOAuthConfig,
                ),
                browserAuthorizer = browser,
                oAuthClientCredentials = OAuthClientCredentials(id = "client", secret = null),
                googleOAuthConfig = googleOAuthConfig,
                oAuthSession = DefaultOAuthSession(
                    googleTokenApi = GoogleTokenApi(
                        networkClient = FakeNetworkClient(),
                        jsonCodec = TestJsonCodec(),
                        oAuthClientCredentials = OAuthClientCredentials(
                            id = "client",
                            secret = null,
                        ),
                        googleOAuthConfig = googleOAuthConfig,
                    ),
                    refreshTokenStore = FakeRefreshTokenStore(),
                    currentTime = { now },
                ),
                googleAccountResolver = GoogleAccountResolver(
                    jsonCodec = TestJsonCodec(),
                    googleUserInfoApi = NetworkGoogleUserInfoApi(
                        networkClient = FakeNetworkClient(),
                        jsonCodec = TestJsonCodec(),
                        googleUserInfoUrls = googleUserInfoUrls,
                    ),
                ),
            )

            val actual = sut.begin(null).exceptionOrNull()

            assertIs<GoogleException.Unknown>(actual)
        }

    @Test
    fun `sign in with a callback of another state is an unknown failure`() =
        runTest {
            val browser = FakeBrowserAuthorizer(
                redirectUri,
            ) { Result.success("$redirectUri/?code=c&state=other") }
            val sut = GoogleOAuthSignIn(
                googleTokenApi = GoogleTokenApi(
                    networkClient = FakeNetworkClient(),
                    jsonCodec = TestJsonCodec(),
                    oAuthClientCredentials = OAuthClientCredentials(id = "client", secret = null),
                    googleOAuthConfig = googleOAuthConfig,
                ),
                browserAuthorizer = browser,
                oAuthClientCredentials = OAuthClientCredentials(id = "client", secret = null),
                googleOAuthConfig = googleOAuthConfig,
                oAuthSession = DefaultOAuthSession(
                    googleTokenApi = GoogleTokenApi(
                        networkClient = FakeNetworkClient(),
                        jsonCodec = TestJsonCodec(),
                        oAuthClientCredentials = OAuthClientCredentials(
                            id = "client",
                            secret = null,
                        ),
                        googleOAuthConfig = googleOAuthConfig,
                    ),
                    refreshTokenStore = FakeRefreshTokenStore(),
                    currentTime = { now },
                ),
                googleAccountResolver = GoogleAccountResolver(
                    jsonCodec = TestJsonCodec(),
                    googleUserInfoApi = NetworkGoogleUserInfoApi(
                        networkClient = FakeNetworkClient(),
                        jsonCodec = TestJsonCodec(),
                        googleUserInfoUrls = googleUserInfoUrls,
                    ),
                ),
            )

            val actual = sut.begin(null).exceptionOrNull()

            assertIs<GoogleException.Unknown>(actual)
        }

    @Test
    fun `sign in with a callback of another error is an unknown failure`() =
        runTest {
            val browser = FakeBrowserAuthorizer(
                redirectUri,
            ) { Result.success("$redirectUri/?error=server_error") }
            val sut = GoogleOAuthSignIn(
                googleTokenApi = GoogleTokenApi(
                    networkClient = FakeNetworkClient(),
                    jsonCodec = TestJsonCodec(),
                    oAuthClientCredentials = OAuthClientCredentials(id = "client", secret = null),
                    googleOAuthConfig = googleOAuthConfig,
                ),
                browserAuthorizer = browser,
                oAuthClientCredentials = OAuthClientCredentials(id = "client", secret = null),
                googleOAuthConfig = googleOAuthConfig,
                oAuthSession = DefaultOAuthSession(
                    googleTokenApi = GoogleTokenApi(
                        networkClient = FakeNetworkClient(),
                        jsonCodec = TestJsonCodec(),
                        oAuthClientCredentials = OAuthClientCredentials(
                            id = "client",
                            secret = null,
                        ),
                        googleOAuthConfig = googleOAuthConfig,
                    ),
                    refreshTokenStore = FakeRefreshTokenStore(),
                    currentTime = { now },
                ),
                googleAccountResolver = GoogleAccountResolver(
                    jsonCodec = TestJsonCodec(),
                    googleUserInfoApi = NetworkGoogleUserInfoApi(
                        networkClient = FakeNetworkClient(),
                        jsonCodec = TestJsonCodec(),
                        googleUserInfoUrls = googleUserInfoUrls,
                    ),
                ),
            )

            val actual = sut.begin(null).exceptionOrNull()

            assertIs<GoogleException.Unknown>(actual)
        }

    @Test
    fun `sign in with a denied callback is no access`() =
        runTest {
            val browser = FakeBrowserAuthorizer(
                redirectUri,
            ) { Result.success("$redirectUri/?error=access_denied") }
            val sut = GoogleOAuthSignIn(
                googleTokenApi = GoogleTokenApi(
                    networkClient = FakeNetworkClient(),
                    jsonCodec = TestJsonCodec(),
                    oAuthClientCredentials = OAuthClientCredentials(id = "client", secret = null),
                    googleOAuthConfig = googleOAuthConfig,
                ),
                browserAuthorizer = browser,
                oAuthClientCredentials = OAuthClientCredentials(id = "client", secret = null),
                googleOAuthConfig = googleOAuthConfig,
                oAuthSession = DefaultOAuthSession(
                    googleTokenApi = GoogleTokenApi(
                        networkClient = FakeNetworkClient(),
                        jsonCodec = TestJsonCodec(),
                        oAuthClientCredentials = OAuthClientCredentials(
                            id = "client",
                            secret = null,
                        ),
                        googleOAuthConfig = googleOAuthConfig,
                    ),
                    refreshTokenStore = FakeRefreshTokenStore(),
                    currentTime = { now },
                ),
                googleAccountResolver = GoogleAccountResolver(
                    jsonCodec = TestJsonCodec(),
                    googleUserInfoApi = NetworkGoogleUserInfoApi(
                        networkClient = FakeNetworkClient(),
                        jsonCodec = TestJsonCodec(),
                        googleUserInfoUrls = googleUserInfoUrls,
                    ),
                ),
            )

            val actual = sut.begin(null).exceptionOrNull()

            assertIs<GoogleException.NoAccess>(actual)
        }

    @Test
    fun `sign in with a rejected code is no access`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(
                    Result.failure(revoked),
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
                    refreshTokenStore = FakeRefreshTokenStore(),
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

            val actual = sut.begin(null).exceptionOrNull()

            assertIs<GoogleException.NoAccess>(actual)
        }

    @Test
    fun `sign in without a refresh token is no access`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(
                    Result.success(
                        NetworkResponse("""{"access_token":"a","id_token":"$idToken"}"""),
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
                    refreshTokenStore = FakeRefreshTokenStore(),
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

            val actual = sut.begin(null).exceptionOrNull()

            assertIs<GoogleException.NoAccess>(actual)
        }

    @Test
    fun `sign in without the Drive permission is no access and keeps no token`() =
        runTest {
            val tokens = FakeRefreshTokenStore()
            val network = FakeNetworkClient(
                listOf(
                    Result.success(
                        NetworkResponse(
                            """{"access_token":"a","refresh_token":"r","id_token":"$idToken",""" +
                                """"scope":"openid email"}""",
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

            val failure = sut.begin(null).exceptionOrNull()
            val actual = (failure is GoogleException.NoAccess) to tokens.read().getOrNull()

            assertEquals(expected, actual)
        }

    @Test
    fun `sign in with the Drive permission signs the account in`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(
                    Result.success(
                        NetworkResponse(
                            """{"access_token":"a","refresh_token":"r","id_token":"$idToken",""" +
                                """"scope":"openid $driveScope"}""",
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
                    refreshTokenStore = FakeRefreshTokenStore(),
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
            )

            val actual = sut.begin(null)

            assertEquals(expected, actual)
        }

    @Test
    fun `a given access token is completed with the account of the user info`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(Result.success(NetworkResponse("""{"email":"info@example.com"}"""))),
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
                    refreshTokenStore = FakeRefreshTokenStore(),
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
            val expected = Result.success(GoogleAccount("info@example.com"))

            val actual = sut.complete(AccessToken("a"))

            assertEquals(expected, actual)
        }
}
