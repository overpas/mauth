package by.overpas.mauth.core.google.signin.oauth

import by.overpas.mauth.core.google.FakeNetworkClient
import by.overpas.mauth.core.google.account.AccessToken
import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.google.account.GoogleUserInfoUrls
import by.overpas.mauth.core.google.account.NetworkGoogleUserInfoApi
import by.overpas.mauth.core.network.NetworkResponse
import by.overpas.mauth.core.test.TestJsonCodec
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

internal class GoogleAccountResolverTest {

    private val googleUserInfoUrls = GoogleUserInfoUrls(userInfo = "https://example.com/userinfo")
    private val userInfo = Result.success(NetworkResponse("""{"email":"info@example.com"}"""))

    @Test
    fun `an id token with the email gives the account`() =
        runTest {
            val sut = GoogleAccountResolver(
                jsonCodec = TestJsonCodec(),
                googleUserInfoApi = NetworkGoogleUserInfoApi(
                    networkClient = FakeNetworkClient(listOf(userInfo)),
                    jsonCodec = TestJsonCodec(),
                    googleUserInfoUrls = googleUserInfoUrls,
                ),
            )
            val expected = Result.success(GoogleAccount("user@example.com"))

            val actual = sut.resolve(
                accessToken = AccessToken("token"),
                idToken = "header.eyJlbWFpbCI6InVzZXJAZXhhbXBsZS5jb20ifQ.signature",
            )

            assertEquals(expected, actual)
        }

    @Test
    fun `an id token that is not base64 falls back to the user info`() =
        runTest {
            val sut = GoogleAccountResolver(
                jsonCodec = TestJsonCodec(),
                googleUserInfoApi = NetworkGoogleUserInfoApi(
                    networkClient = FakeNetworkClient(listOf(userInfo)),
                    jsonCodec = TestJsonCodec(),
                    googleUserInfoUrls = googleUserInfoUrls,
                ),
            )
            val expected = Result.success(GoogleAccount("info@example.com"))

            val actual = sut.resolve(
                accessToken = AccessToken("token"),
                idToken = "header.!!!.signature",
            )

            assertEquals(expected, actual)
        }

    @Test
    fun `an id token that is not json falls back to the user info`() =
        runTest {
            val sut = GoogleAccountResolver(
                jsonCodec = TestJsonCodec(),
                googleUserInfoApi = NetworkGoogleUserInfoApi(
                    networkClient = FakeNetworkClient(listOf(userInfo)),
                    jsonCodec = TestJsonCodec(),
                    googleUserInfoUrls = googleUserInfoUrls,
                ),
            )
            val expected = Result.success(GoogleAccount("info@example.com"))

            val actual = sut.resolve(
                accessToken = AccessToken("token"),
                idToken = "header.e25vdCBqc29u.signature",
            )

            assertEquals(expected, actual)
        }

    @Test
    fun `an id token with an email that is not text falls back to the user info`() =
        runTest {
            val sut = GoogleAccountResolver(
                jsonCodec = TestJsonCodec(),
                googleUserInfoApi = NetworkGoogleUserInfoApi(
                    networkClient = FakeNetworkClient(listOf(userInfo)),
                    jsonCodec = TestJsonCodec(),
                    googleUserInfoUrls = googleUserInfoUrls,
                ),
            )
            val expected = Result.success(GoogleAccount("info@example.com"))

            val actual = sut.resolve(
                accessToken = AccessToken("token"),
                idToken = "header.eyJlbWFpbCI6e319.signature",
            )

            assertEquals(expected, actual)
        }
}
