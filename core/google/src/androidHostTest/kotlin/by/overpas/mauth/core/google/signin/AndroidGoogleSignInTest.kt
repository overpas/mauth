package by.overpas.mauth.core.google.signin

import by.overpas.mauth.core.google.account.AccessToken
import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.google.account.GoogleUserInfoApi
import by.overpas.mauth.core.google.error.GoogleException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

internal class AndroidGoogleSignInTest {

    private val accessToken = AccessToken("token")
    private val noAccess = GoogleException.NoAccess()
    private val noConnection = GoogleException.NoConnection()

    @Test
    fun aRejectedTokenIsInvalidated() =
        runTest {
            val session = FakeGoogleSession(listOf(Result.success(accessToken)))
            val sut = AndroidGoogleSignIn(
                googleUserInfoApi = FakeGoogleUserInfoApi(Result.failure(noAccess)),
                googleSession = session,
            )
            val expected = listOf(accessToken)

            sut.complete(accessToken)
            val actual = session.invalidated

            assertEquals(expected, actual)
        }

    @Test
    fun aTokenStaysValidWhenThereIsNoConnection() =
        runTest {
            val session = FakeGoogleSession(listOf(Result.success(accessToken)))
            val sut = AndroidGoogleSignIn(
                googleUserInfoApi = FakeGoogleUserInfoApi(Result.failure(noConnection)),
                googleSession = session,
            )
            val expected = emptyList<AccessToken>()

            sut.complete(accessToken)
            val actual = session.invalidated

            assertEquals(expected, actual)
        }

    private class FakeGoogleUserInfoApi(private val account: Result<GoogleAccount>) :
        GoogleUserInfoApi {

        override suspend fun accountOf(accessToken: AccessToken): Result<GoogleAccount> =
            account
    }
}
