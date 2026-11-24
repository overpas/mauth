package by.overpas.mauth.core.google.account

import by.overpas.mauth.core.google.FakeNetworkClient
import by.overpas.mauth.core.google.TestJsonCodec
import by.overpas.mauth.core.google.error.GoogleException
import by.overpas.mauth.core.network.NetworkResponse
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

internal class NetworkGoogleUserInfoApiTest {

    private val googleUserInfoUrls =
        GoogleUserInfoUrls(userInfo = "https://openidconnect.googleapis.com/v1/userinfo")

    @Test
    fun `email is read from the user info with the access token`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(Result.success(NetworkResponse(200, """{"email":"info@example.com"}"""))),
            )
            val sut = NetworkGoogleUserInfoApi(
                networkClient = network,
                jsonCodec = TestJsonCodec(),
                googleUserInfoUrls = googleUserInfoUrls,
            )
            val expected = Result.success(GoogleAccount("info@example.com")) to "Bearer a"

            val result = sut.accountOf(AccessToken("a"))
            val actual = result to network.requests.single().headers["Authorization"]

            assertEquals(expected, actual)
        }

    @Test
    fun `unreadable user info is an unknown failure`() =
        runTest {
            val sut = NetworkGoogleUserInfoApi(
                networkClient = FakeNetworkClient(
                    listOf(Result.success(NetworkResponse(200, "{not json"))),
                ),
                jsonCodec = TestJsonCodec(),
                googleUserInfoUrls = googleUserInfoUrls,
            )

            val actual = sut.accountOf(AccessToken("a")).exceptionOrNull()

            assertIs<GoogleException.Unknown>(actual)
        }

    @Test
    fun `user info without an email is no access`() =
        runTest {
            val sut = NetworkGoogleUserInfoApi(
                networkClient = FakeNetworkClient(
                    listOf(Result.success(NetworkResponse(200, "{}"))),
                ),
                jsonCodec = TestJsonCodec(),
                googleUserInfoUrls = googleUserInfoUrls,
            )

            val actual = sut.accountOf(AccessToken("a")).exceptionOrNull()

            assertIs<GoogleException.NoAccess>(actual)
        }
}
