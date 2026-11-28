package by.overpas.mauth.core.google.signin.oauth

import by.overpas.mauth.core.google.FakeNetworkClient
import by.overpas.mauth.core.google.account.AccessToken
import by.overpas.mauth.core.google.error.GoogleException
import by.overpas.mauth.core.google.url.queryParameters
import by.overpas.mauth.core.network.NetworkException
import by.overpas.mauth.core.network.NetworkResponse
import by.overpas.mauth.core.test.TestJsonCodec
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.time.Instant

internal class DefaultOAuthSessionTest {

    private val now = Instant.fromEpochSeconds(1_000_000L)
    private val googleOAuthConfig = GoogleOAuthConfig(
        authorizeUrl = "https://accounts.google.com/o/oauth2/v2/auth",
        tokenUrl = "https://oauth2.googleapis.com/token",
        driveScope = "https://www.googleapis.com/auth/drive.appdata",
        accountScopes = "openid email",
    )
    private val revoked = NetworkException.Http(
        status = 400,
        body = """{"error":"invalid_grant"}""",
    )
    private val badRequest = NetworkException.Http(
        status = 400,
        body = """{"error":"invalid_request"}""",
    )
    private val lost = NetworkException.NoConnection(null)

    @Test
    fun `access token is refreshed with the refresh token`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(
                    Result.success(
                        NetworkResponse("""{"access_token":"fresh","expires_in":3600}"""),
                    ),
                ),
            )
            val sut = DefaultOAuthSession(
                googleTokenApi = GoogleTokenApi(
                    networkClient = network,
                    jsonCodec = TestJsonCodec(),
                    oAuthClientCredentials = OAuthClientCredentials(id = "client", secret = null),
                    googleOAuthConfig = googleOAuthConfig,
                ),
                refreshTokenStore = FakeRefreshTokenStore("r1"),
                currentTime = { now },
            )
            val expected = Result.success(AccessToken("fresh")) to listOf("refresh_token", "r1")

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
                        NetworkResponse("""{"access_token":"fresh","expires_in":3600}"""),
                    ),
                ),
            )
            val sut = DefaultOAuthSession(
                googleTokenApi = GoogleTokenApi(
                    networkClient = network,
                    jsonCodec = TestJsonCodec(),
                    oAuthClientCredentials = OAuthClientCredentials(id = "client", secret = null),
                    googleOAuthConfig = googleOAuthConfig,
                ),
                refreshTokenStore = FakeRefreshTokenStore("r1"),
                currentTime = { now },
            )
            val expected = Result.success(AccessToken("fresh")) to 1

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
                        NetworkResponse("""{"access_token":"first","expires_in":0}"""),
                    ),
                    Result.success(
                        NetworkResponse("""{"access_token":"second","expires_in":0}"""),
                    ),
                ),
            )
            val sut = DefaultOAuthSession(
                googleTokenApi = GoogleTokenApi(
                    networkClient = network,
                    jsonCodec = TestJsonCodec(),
                    oAuthClientCredentials = OAuthClientCredentials(id = "client", secret = null),
                    googleOAuthConfig = googleOAuthConfig,
                ),
                refreshTokenStore = FakeRefreshTokenStore("r1"),
                currentTime = { now },
            )
            val expected = Result.success(AccessToken("second")) to 2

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
            val sut = DefaultOAuthSession(
                googleTokenApi = GoogleTokenApi(
                    networkClient = network,
                    jsonCodec = TestJsonCodec(),
                    oAuthClientCredentials = OAuthClientCredentials(id = "client", secret = null),
                    googleOAuthConfig = googleOAuthConfig,
                ),
                refreshTokenStore = tokens,
                currentTime = { now },
            )
            val expected = true to null

            val failure = sut.accessToken().exceptionOrNull()
            val actual = (failure is GoogleException.NoAccess) to tokens.read().getOrNull()

            assertEquals(expected, actual)
        }

    @Test
    fun `a bad request that is not a revoked token keeps the refresh token`() =
        runTest {
            val tokens = FakeRefreshTokenStore("r1")
            val network = FakeNetworkClient(listOf(Result.failure(badRequest)))
            val sut = DefaultOAuthSession(
                googleTokenApi = GoogleTokenApi(
                    networkClient = network,
                    jsonCodec = TestJsonCodec(),
                    oAuthClientCredentials = OAuthClientCredentials(id = "client", secret = null),
                    googleOAuthConfig = googleOAuthConfig,
                ),
                refreshTokenStore = tokens,
                currentTime = { now },
            )
            val expected = true to "r1"

            val failure = sut.accessToken().exceptionOrNull()
            val actual = (failure is GoogleException.Unknown) to tokens.read().getOrNull()

            assertEquals(expected, actual)
        }

    @Test
    fun `an invalidated access token is refreshed again`() =
        runTest {
            val tokens = FakeRefreshTokenStore("r1")
            val network = FakeNetworkClient(
                listOf(
                    Result.success(
                        NetworkResponse("""{"access_token":"rejected","expires_in":3600}"""),
                    ),
                    Result.success(
                        NetworkResponse("""{"access_token":"fresh","expires_in":3600}"""),
                    ),
                ),
            )
            val sut = DefaultOAuthSession(
                googleTokenApi = GoogleTokenApi(
                    networkClient = network,
                    jsonCodec = TestJsonCodec(),
                    oAuthClientCredentials = OAuthClientCredentials(id = "client", secret = null),
                    googleOAuthConfig = googleOAuthConfig,
                ),
                refreshTokenStore = tokens,
                currentTime = { now },
            )
            val expected = Result.success(AccessToken("fresh"))

            sut.accessToken()
            sut.invalidate(AccessToken("rejected"))
            val actual = sut.accessToken()

            assertEquals(expected, actual)
        }

    @Test
    fun `an older invalidated access token does not drop the current one`() =
        runTest {
            val tokens = FakeRefreshTokenStore("r1")
            val network = FakeNetworkClient(
                listOf(
                    Result.success(
                        NetworkResponse("""{"access_token":"current","expires_in":3600}"""),
                    ),
                ),
            )
            val sut = DefaultOAuthSession(
                googleTokenApi = GoogleTokenApi(
                    networkClient = network,
                    jsonCodec = TestJsonCodec(),
                    oAuthClientCredentials = OAuthClientCredentials(id = "client", secret = null),
                    googleOAuthConfig = googleOAuthConfig,
                ),
                refreshTokenStore = tokens,
                currentTime = { now },
            )
            val expected = Result.success(AccessToken("current"))

            sut.accessToken()
            sut.invalidate(AccessToken("older"))
            val actual = sut.accessToken()

            assertEquals(expected, actual)
        }

    @Test
    fun `no connection while refreshing keeps the refresh token`() =
        runTest {
            val tokens = FakeRefreshTokenStore("r1")
            val network = FakeNetworkClient(
                listOf(Result.failure(lost)),
            )
            val sut = DefaultOAuthSession(
                googleTokenApi = GoogleTokenApi(
                    networkClient = network,
                    jsonCodec = TestJsonCodec(),
                    oAuthClientCredentials = OAuthClientCredentials(id = "client", secret = null),
                    googleOAuthConfig = googleOAuthConfig,
                ),
                refreshTokenStore = tokens,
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
                listOf(Result.success(NetworkResponse("{not json"))),
            )
            val sut = DefaultOAuthSession(
                googleTokenApi = GoogleTokenApi(
                    networkClient = network,
                    jsonCodec = TestJsonCodec(),
                    oAuthClientCredentials = OAuthClientCredentials(id = "client", secret = null),
                    googleOAuthConfig = googleOAuthConfig,
                ),
                refreshTokenStore = tokens,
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
            val sut = DefaultOAuthSession(
                googleTokenApi = GoogleTokenApi(
                    networkClient = FakeNetworkClient(),
                    jsonCodec = TestJsonCodec(),
                    oAuthClientCredentials = OAuthClientCredentials(id = "client", secret = null),
                    googleOAuthConfig = googleOAuthConfig,
                ),
                refreshTokenStore = FakeRefreshTokenStore(),
                currentTime = { now },
            )

            val actual = sut.accessToken().exceptionOrNull()

            assertIs<GoogleException.NoAccess>(actual)
        }

    @Test
    fun `a token that cannot be read is no access and is kept`() =
        runTest {
            val tokens = FakeRefreshTokenStore(
                token = "r1",
                readFailure = IllegalStateException("locked"),
            )
            val sut = DefaultOAuthSession(
                googleTokenApi = GoogleTokenApi(
                    networkClient = FakeNetworkClient(),
                    jsonCodec = TestJsonCodec(),
                    oAuthClientCredentials = OAuthClientCredentials(id = "client", secret = null),
                    googleOAuthConfig = googleOAuthConfig,
                ),
                refreshTokenStore = tokens,
                currentTime = { now },
            )
            val expected = true to "r1"

            val failure = sut.accessToken().exceptionOrNull()
            val actual = (failure is GoogleException.NoAccess) to tokens.token

            assertEquals(expected, actual)
        }

    @Test
    fun `the end of the session forgets the refresh token`() =
        runTest {
            val tokens = FakeRefreshTokenStore("r1")
            val sut = DefaultOAuthSession(
                googleTokenApi = GoogleTokenApi(
                    networkClient = FakeNetworkClient(),
                    jsonCodec = TestJsonCodec(),
                    oAuthClientCredentials = OAuthClientCredentials(id = "client", secret = null),
                    googleOAuthConfig = googleOAuthConfig,
                ),
                refreshTokenStore = tokens,
                currentTime = { now },
            )
            val expected = null

            sut.end()
            val actual = tokens.read().getOrNull()

            assertEquals(expected, actual)
        }
}
