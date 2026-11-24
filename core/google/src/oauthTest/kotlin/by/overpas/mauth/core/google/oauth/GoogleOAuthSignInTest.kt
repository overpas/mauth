package by.overpas.mauth.core.google.oauth

import by.overpas.mauth.core.google.FakeNetworkClient
import by.overpas.mauth.core.google.GoogleException
import by.overpas.mauth.core.google.GoogleUserInfoUrls
import by.overpas.mauth.core.google.NetworkGoogleUserInfoApi
import by.overpas.mauth.core.google.TestJsonCodec
import by.overpas.mauth.core.network.NetworkException
import by.overpas.mauth.core.network.NetworkResponse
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
    private val googleOAuthUrls = GoogleOAuthUrls(
        authorize = "https://accounts.google.com/o/oauth2/v2/auth",
        token = "https://oauth2.googleapis.com/token",
        scopes = "https://www.googleapis.com/auth/drive.appdata openid email",
    )
    private val base64Url = Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT)
    private val idToken = "e30." +
        base64Url.encode("""{"email":"user@example.com"}""".encodeToByteArray()) + ".sig"
    private val redirectUri = "http://127.0.0.1:5000"
    private val cancellation = IllegalStateException("cancelled")
    private val revoked = NetworkException.Http(
        status = 400,
        body = """{"error":"invalid_grant"}""",
    )
    private val lost = NetworkException.NoConnection(null)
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
                            200,
                            """{"access_token":"a","refresh_token":"r","id_token":"$idToken"}""",
                        ),
                    ),
                ),
            )
            val sut = GoogleOAuthSignIn(
                googleTokenApi = GoogleTokenApi(
                    networkClient = network,
                    jsonCodec = TestJsonCodec(),
                    oAuthClient = OAuthClient(id = "client", secret = null),
                    googleOAuthUrls = googleOAuthUrls,
                    googleUserInfoApi = NetworkGoogleUserInfoApi(
                        networkClient = network,
                        jsonCodec = TestJsonCodec(),
                        googleUserInfoUrls = googleUserInfoUrls,
                    ),
                ),
                browserAuthorizer = browser,
                refreshTokenStore = FakeRefreshTokenStore(),
                oAuthClient = OAuthClient(id = "client", secret = null),
                googleOAuthUrls = googleOAuthUrls,
                currentTime = { now },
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

            sut.begin("me@example.com")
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
                            200,
                            """{"access_token":"a","refresh_token":"r","id_token":"$idToken"}""",
                        ),
                    ),
                ),
            )
            val sut = GoogleOAuthSignIn(
                googleTokenApi = GoogleTokenApi(
                    networkClient = network,
                    jsonCodec = TestJsonCodec(),
                    oAuthClient = OAuthClient(id = "client", secret = "secret"),
                    googleOAuthUrls = googleOAuthUrls,
                    googleUserInfoApi = NetworkGoogleUserInfoApi(
                        networkClient = network,
                        jsonCodec = TestJsonCodec(),
                        googleUserInfoUrls = googleUserInfoUrls,
                    ),
                ),
                browserAuthorizer = browser,
                refreshTokenStore = FakeRefreshTokenStore(),
                oAuthClient = OAuthClient(id = "client", secret = null),
                googleOAuthUrls = googleOAuthUrls,
                currentTime = { now },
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
                            200,
                            """{"access_token":"a","refresh_token":"r","id_token":"$idToken"}""",
                        ),
                    ),
                ),
            )
            val sut = GoogleOAuthSignIn(
                googleTokenApi = GoogleTokenApi(
                    networkClient = network,
                    jsonCodec = TestJsonCodec(),
                    oAuthClient = OAuthClient(id = "client", secret = null),
                    googleOAuthUrls = googleOAuthUrls,
                    googleUserInfoApi = NetworkGoogleUserInfoApi(
                        networkClient = network,
                        jsonCodec = TestJsonCodec(),
                        googleUserInfoUrls = googleUserInfoUrls,
                    ),
                ),
                browserAuthorizer = FakeBrowserAuthorizer(redirectUri, approve),
                refreshTokenStore = tokens,
                oAuthClient = OAuthClient(id = "client", secret = null),
                googleOAuthUrls = googleOAuthUrls,
                currentTime = { now },
            )
            val expected = Result.success("user@example.com") to "r"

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
                        NetworkResponse(200, """{"access_token":"a","refresh_token":"r"}"""),
                    ),
                    Result.success(NetworkResponse(200, """{"email":"info@example.com"}""")),
                ),
            )
            val sut = GoogleOAuthSignIn(
                googleTokenApi = GoogleTokenApi(
                    networkClient = network,
                    jsonCodec = TestJsonCodec(),
                    oAuthClient = OAuthClient(id = "client", secret = null),
                    googleOAuthUrls = googleOAuthUrls,
                    googleUserInfoApi = NetworkGoogleUserInfoApi(
                        networkClient = network,
                        jsonCodec = TestJsonCodec(),
                        googleUserInfoUrls = googleUserInfoUrls,
                    ),
                ),
                browserAuthorizer = FakeBrowserAuthorizer(redirectUri, approve),
                refreshTokenStore = FakeRefreshTokenStore(),
                oAuthClient = OAuthClient(id = "client", secret = null),
                googleOAuthUrls = googleOAuthUrls,
                currentTime = { now },
            )
            val expected = Result.success("info@example.com") to "Bearer a"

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
                    oAuthClient = OAuthClient(id = "", secret = null),
                    googleOAuthUrls = googleOAuthUrls,
                    googleUserInfoApi = NetworkGoogleUserInfoApi(
                        networkClient = FakeNetworkClient(),
                        jsonCodec = TestJsonCodec(),
                        googleUserInfoUrls = googleUserInfoUrls,
                    ),
                ),
                browserAuthorizer = browser,
                refreshTokenStore = FakeRefreshTokenStore(),
                oAuthClient = OAuthClient(id = "", secret = null),
                googleOAuthUrls = googleOAuthUrls,
                currentTime = { now },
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
                    oAuthClient = OAuthClient(id = "client", secret = null),
                    googleOAuthUrls = googleOAuthUrls,
                    googleUserInfoApi = NetworkGoogleUserInfoApi(
                        networkClient = FakeNetworkClient(),
                        jsonCodec = TestJsonCodec(),
                        googleUserInfoUrls = googleUserInfoUrls,
                    ),
                ),
                browserAuthorizer = browser,
                refreshTokenStore = FakeRefreshTokenStore(),
                oAuthClient = OAuthClient(id = "client", secret = null),
                googleOAuthUrls = googleOAuthUrls,
                currentTime = { now },
            )

            val actual = sut.begin(null).exceptionOrNull()

            assertIs<GoogleException.NoAccess>(actual)
        }

    @Test
    fun `sign in with a callback of another state is no access`() =
        runTest {
            val browser = FakeBrowserAuthorizer(
                redirectUri,
            ) { Result.success("$redirectUri/?code=c&state=other") }
            val sut = GoogleOAuthSignIn(
                googleTokenApi = GoogleTokenApi(
                    networkClient = FakeNetworkClient(),
                    jsonCodec = TestJsonCodec(),
                    oAuthClient = OAuthClient(id = "client", secret = null),
                    googleOAuthUrls = googleOAuthUrls,
                    googleUserInfoApi = NetworkGoogleUserInfoApi(
                        networkClient = FakeNetworkClient(),
                        jsonCodec = TestJsonCodec(),
                        googleUserInfoUrls = googleUserInfoUrls,
                    ),
                ),
                browserAuthorizer = browser,
                refreshTokenStore = FakeRefreshTokenStore(),
                oAuthClient = OAuthClient(id = "client", secret = null),
                googleOAuthUrls = googleOAuthUrls,
                currentTime = { now },
            )

            val actual = sut.begin(null).exceptionOrNull()

            assertIs<GoogleException.NoAccess>(actual)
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
                    oAuthClient = OAuthClient(id = "client", secret = null),
                    googleOAuthUrls = googleOAuthUrls,
                    googleUserInfoApi = NetworkGoogleUserInfoApi(
                        networkClient = FakeNetworkClient(),
                        jsonCodec = TestJsonCodec(),
                        googleUserInfoUrls = googleUserInfoUrls,
                    ),
                ),
                browserAuthorizer = browser,
                refreshTokenStore = FakeRefreshTokenStore(),
                oAuthClient = OAuthClient(id = "client", secret = null),
                googleOAuthUrls = googleOAuthUrls,
                currentTime = { now },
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
                    oAuthClient = OAuthClient(id = "client", secret = null),
                    googleOAuthUrls = googleOAuthUrls,
                    googleUserInfoApi = NetworkGoogleUserInfoApi(
                        networkClient = network,
                        jsonCodec = TestJsonCodec(),
                        googleUserInfoUrls = googleUserInfoUrls,
                    ),
                ),
                browserAuthorizer = FakeBrowserAuthorizer(redirectUri, approve),
                refreshTokenStore = FakeRefreshTokenStore(),
                oAuthClient = OAuthClient(id = "client", secret = null),
                googleOAuthUrls = googleOAuthUrls,
                currentTime = { now },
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
                        NetworkResponse(200, """{"access_token":"a","id_token":"$idToken"}"""),
                    ),
                ),
            )
            val sut = GoogleOAuthSignIn(
                googleTokenApi = GoogleTokenApi(
                    networkClient = network,
                    jsonCodec = TestJsonCodec(),
                    oAuthClient = OAuthClient(id = "client", secret = null),
                    googleOAuthUrls = googleOAuthUrls,
                    googleUserInfoApi = NetworkGoogleUserInfoApi(
                        networkClient = network,
                        jsonCodec = TestJsonCodec(),
                        googleUserInfoUrls = googleUserInfoUrls,
                    ),
                ),
                browserAuthorizer = FakeBrowserAuthorizer(redirectUri, approve),
                refreshTokenStore = FakeRefreshTokenStore(),
                oAuthClient = OAuthClient(id = "client", secret = null),
                googleOAuthUrls = googleOAuthUrls,
                currentTime = { now },
            )

            val actual = sut.begin(null).exceptionOrNull()

            assertIs<GoogleException.NoAccess>(actual)
        }

    @Test
    fun `access token is refreshed with the refresh token`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(
                    Result.success(
                        NetworkResponse(200, """{"access_token":"fresh","expires_in":3600}"""),
                    ),
                ),
            )
            val sut = GoogleOAuthSignIn(
                googleTokenApi = GoogleTokenApi(
                    networkClient = network,
                    jsonCodec = TestJsonCodec(),
                    oAuthClient = OAuthClient(id = "client", secret = null),
                    googleOAuthUrls = googleOAuthUrls,
                    googleUserInfoApi = NetworkGoogleUserInfoApi(
                        networkClient = network,
                        jsonCodec = TestJsonCodec(),
                        googleUserInfoUrls = googleUserInfoUrls,
                    ),
                ),
                browserAuthorizer = FakeBrowserAuthorizer(redirectUri, approve),
                refreshTokenStore = FakeRefreshTokenStore("r1"),
                oAuthClient = OAuthClient(id = "client", secret = null),
                googleOAuthUrls = googleOAuthUrls,
                currentTime = { now },
            )
            val expected = Result.success("fresh") to listOf("refresh_token", "r1")

            val token = sut.accessToken()
            val form = ("?" + network.requests.single().body.orEmpty()).queryParameters()
            val actual = token to listOf(form["grant_type"], form["refresh_token"])

            assertEquals(expected, actual)
        }

    @Test
    fun `a valid access token is reused`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(
                    Result.success(
                        NetworkResponse(200, """{"access_token":"fresh","expires_in":3600}"""),
                    ),
                ),
            )
            val sut = GoogleOAuthSignIn(
                googleTokenApi = GoogleTokenApi(
                    networkClient = network,
                    jsonCodec = TestJsonCodec(),
                    oAuthClient = OAuthClient(id = "client", secret = null),
                    googleOAuthUrls = googleOAuthUrls,
                    googleUserInfoApi = NetworkGoogleUserInfoApi(
                        networkClient = network,
                        jsonCodec = TestJsonCodec(),
                        googleUserInfoUrls = googleUserInfoUrls,
                    ),
                ),
                browserAuthorizer = FakeBrowserAuthorizer(redirectUri, approve),
                refreshTokenStore = FakeRefreshTokenStore("r1"),
                oAuthClient = OAuthClient(id = "client", secret = null),
                googleOAuthUrls = googleOAuthUrls,
                currentTime = { now },
            )
            val expected = Result.success("fresh") to 1

            sut.accessToken()
            val token = sut.accessToken()
            val actual = token to network.requests.size

            assertEquals(expected, actual)
        }

    @Test
    fun `an expired access token is refreshed again`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(
                    Result.success(
                        NetworkResponse(200, """{"access_token":"first","expires_in":0}"""),
                    ),
                    Result.success(
                        NetworkResponse(200, """{"access_token":"second","expires_in":0}"""),
                    ),
                ),
            )
            val sut = GoogleOAuthSignIn(
                googleTokenApi = GoogleTokenApi(
                    networkClient = network,
                    jsonCodec = TestJsonCodec(),
                    oAuthClient = OAuthClient(id = "client", secret = null),
                    googleOAuthUrls = googleOAuthUrls,
                    googleUserInfoApi = NetworkGoogleUserInfoApi(
                        networkClient = network,
                        jsonCodec = TestJsonCodec(),
                        googleUserInfoUrls = googleUserInfoUrls,
                    ),
                ),
                browserAuthorizer = FakeBrowserAuthorizer(redirectUri, approve),
                refreshTokenStore = FakeRefreshTokenStore("r1"),
                oAuthClient = OAuthClient(id = "client", secret = null),
                googleOAuthUrls = googleOAuthUrls,
                currentTime = { now },
            )
            val expected = Result.success("second") to 2

            sut.accessToken()
            val token = sut.accessToken()
            val actual = token to network.requests.size

            assertEquals(expected, actual)
        }

    @Test
    fun `a revoked refresh token is no access and is forgotten`() =
        runTest {
            val tokens = FakeRefreshTokenStore("r1")
            val network = FakeNetworkClient(
                listOf(
                    Result.failure(revoked),
                ),
            )
            val sut = GoogleOAuthSignIn(
                googleTokenApi = GoogleTokenApi(
                    networkClient = network,
                    jsonCodec = TestJsonCodec(),
                    oAuthClient = OAuthClient(id = "client", secret = null),
                    googleOAuthUrls = googleOAuthUrls,
                    googleUserInfoApi = NetworkGoogleUserInfoApi(
                        networkClient = network,
                        jsonCodec = TestJsonCodec(),
                        googleUserInfoUrls = googleUserInfoUrls,
                    ),
                ),
                browserAuthorizer = FakeBrowserAuthorizer(redirectUri, approve),
                refreshTokenStore = tokens,
                oAuthClient = OAuthClient(id = "client", secret = null),
                googleOAuthUrls = googleOAuthUrls,
                currentTime = { now },
            )
            val expected = true to null

            val failure = sut.accessToken().exceptionOrNull()
            val actual = (failure is GoogleException.NoAccess) to tokens.read().getOrNull()

            assertEquals(expected, actual)
        }

    @Test
    fun `no connection while refreshing keeps the refresh token`() =
        runTest {
            val tokens = FakeRefreshTokenStore("r1")
            val network = FakeNetworkClient(
                listOf(Result.failure(lost)),
            )
            val sut = GoogleOAuthSignIn(
                googleTokenApi = GoogleTokenApi(
                    networkClient = network,
                    jsonCodec = TestJsonCodec(),
                    oAuthClient = OAuthClient(id = "client", secret = null),
                    googleOAuthUrls = googleOAuthUrls,
                    googleUserInfoApi = NetworkGoogleUserInfoApi(
                        networkClient = network,
                        jsonCodec = TestJsonCodec(),
                        googleUserInfoUrls = googleUserInfoUrls,
                    ),
                ),
                browserAuthorizer = FakeBrowserAuthorizer(redirectUri, approve),
                refreshTokenStore = tokens,
                oAuthClient = OAuthClient(id = "client", secret = null),
                googleOAuthUrls = googleOAuthUrls,
                currentTime = { now },
            )
            val expected = true to "r1"

            val failure = sut.accessToken().exceptionOrNull()
            val actual = (failure is GoogleException.NoConnection) to tokens.read().getOrNull()

            assertEquals(expected, actual)
        }

    @Test
    fun `an unreadable token while refreshing keeps the refresh token`() =
        runTest {
            val tokens = FakeRefreshTokenStore("r1")
            val network = FakeNetworkClient(
                listOf(Result.success(NetworkResponse(200, "{not json"))),
            )
            val sut = GoogleOAuthSignIn(
                googleTokenApi = GoogleTokenApi(
                    networkClient = network,
                    jsonCodec = TestJsonCodec(),
                    oAuthClient = OAuthClient(id = "client", secret = null),
                    googleOAuthUrls = googleOAuthUrls,
                    googleUserInfoApi = NetworkGoogleUserInfoApi(
                        networkClient = network,
                        jsonCodec = TestJsonCodec(),
                        googleUserInfoUrls = googleUserInfoUrls,
                    ),
                ),
                browserAuthorizer = FakeBrowserAuthorizer(redirectUri, approve),
                refreshTokenStore = tokens,
                oAuthClient = OAuthClient(id = "client", secret = null),
                googleOAuthUrls = googleOAuthUrls,
                currentTime = { now },
            )
            val expected = true to "r1"

            val failure = sut.accessToken().exceptionOrNull()
            val actual = (failure is GoogleException.Unknown) to tokens.read().getOrNull()

            assertEquals(expected, actual)
        }

    @Test
    fun `access token with no refresh token is no access`() =
        runTest {
            val sut = GoogleOAuthSignIn(
                googleTokenApi = GoogleTokenApi(
                    networkClient = FakeNetworkClient(),
                    jsonCodec = TestJsonCodec(),
                    oAuthClient = OAuthClient(id = "client", secret = null),
                    googleOAuthUrls = googleOAuthUrls,
                    googleUserInfoApi = NetworkGoogleUserInfoApi(
                        networkClient = FakeNetworkClient(),
                        jsonCodec = TestJsonCodec(),
                        googleUserInfoUrls = googleUserInfoUrls,
                    ),
                ),
                browserAuthorizer = FakeBrowserAuthorizer(redirectUri, approve),
                refreshTokenStore = FakeRefreshTokenStore(),
                oAuthClient = OAuthClient(id = "client", secret = null),
                googleOAuthUrls = googleOAuthUrls,
                currentTime = { now },
            )

            val actual = sut.accessToken().exceptionOrNull()

            assertIs<GoogleException.NoAccess>(actual)
        }

    @Test
    fun `sign out forgets the refresh token`() =
        runTest {
            val tokens = FakeRefreshTokenStore("r1")
            val sut = GoogleOAuthSignIn(
                googleTokenApi = GoogleTokenApi(
                    networkClient = FakeNetworkClient(),
                    jsonCodec = TestJsonCodec(),
                    oAuthClient = OAuthClient(id = "client", secret = null),
                    googleOAuthUrls = googleOAuthUrls,
                    googleUserInfoApi = NetworkGoogleUserInfoApi(
                        networkClient = FakeNetworkClient(),
                        jsonCodec = TestJsonCodec(),
                        googleUserInfoUrls = googleUserInfoUrls,
                    ),
                ),
                browserAuthorizer = FakeBrowserAuthorizer(redirectUri, approve),
                refreshTokenStore = tokens,
                oAuthClient = OAuthClient(id = "client", secret = null),
                googleOAuthUrls = googleOAuthUrls,
                currentTime = { now },
            )
            val expected = null

            sut.clear()
            val actual = tokens.read().getOrNull()

            assertEquals(expected, actual)
        }
}
