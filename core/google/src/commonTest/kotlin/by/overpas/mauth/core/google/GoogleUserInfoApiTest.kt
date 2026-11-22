package by.overpas.mauth.core.google

import by.overpas.mauth.core.network.NetworkResponse
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

internal class GoogleUserInfoApiTest {

    private val googleUserInfoUrls =
        GoogleUserInfoUrls(userInfo = "https://openidconnect.googleapis.com/v1/userinfo")

    @Test
    fun `email is read from the user info with the access token`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(Result.success(NetworkResponse(200, """{"email":"info@example.com"}"""))),
            )
            val sut = GoogleUserInfoApi(
                networkClient = network,
                jsonCodec = TestJsonCodec(),
                googleUserInfoUrls = googleUserInfoUrls,
            )
            val expected = Result.success("info@example.com") to "Bearer a"

            val result = sut.emailOf("a")
            val actual = result to network.requests.single().headers["Authorization"]

            assertEquals(expected, actual)
        }

    @Test
    fun `user info without an email is no access`() =
        runTest {
            val sut = GoogleUserInfoApi(
                networkClient = FakeNetworkClient(
                    listOf(Result.success(NetworkResponse(200, "{}"))),
                ),
                jsonCodec = TestJsonCodec(),
                googleUserInfoUrls = googleUserInfoUrls,
            )

            val actual = sut.emailOf("a").exceptionOrNull()

            assertIs<GoogleException.NoAccess>(actual)
        }
}
