package by.overpas.mauth.core.google.signin

import by.overpas.mauth.core.google.account.AccessToken
import by.overpas.mauth.core.google.error.GoogleException
import com.google.android.gms.auth.api.identity.AuthorizationResult
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

internal class AuthorizationAccessTokenTest {

    @Test
    fun aResultWithTheDrivePermissionGivesTheToken() {
        val sut = Result.success(
            AuthorizationResult(
                null,
                "token",
                null,
                listOf("email", "https://www.googleapis.com/auth/drive.appdata"),
                null,
                null,
                null,
            ),
        )
        val expected = Result.success(AccessToken("token"))

        val actual = sut.accessToken()

        assertEquals(expected, actual)
    }

    @Test
    fun aResultWithoutTheDrivePermissionIsNoAccess() {
        val sut = Result.success(
            AuthorizationResult(
                null,
                "token",
                null,
                listOf("email"),
                null,
                null,
                null,
            ),
        )

        val actual = sut.accessToken().exceptionOrNull()

        assertIs<GoogleException.NoAccess>(actual)
    }
}
