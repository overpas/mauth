package by.overpas.mauth.core.google

import by.overpas.mauth.core.network.NetworkResponse
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

internal class GoogleUserInfoApiTest {

    @Test
    fun `email is read from the user info with the access token`() =
        runTest {
            val network = FakeNetworkClient(
                listOf(Result.success(NetworkResponse(200, """{"email":"info@example.com"}"""))),
            )
            val sut = GoogleUserInfoApi(
                network = network,
                codec = TestJsonCodec(),
                url = "https://openidconnect.googleapis.com/v1/userinfo",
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
                network = FakeNetworkClient(listOf(Result.success(NetworkResponse(200, "{}")))),
                codec = TestJsonCodec(),
                url = "https://openidconnect.googleapis.com/v1/userinfo",
            )

            val actual = sut.emailOf("a").exceptionOrNull()

            assertIs<GoogleException.NoAccess>(actual)
        }
}
