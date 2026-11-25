package by.overpas.mauth.core.google.signin

import by.overpas.mauth.core.google.account.GoogleAccount
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
internal class AuthorizationRequestsTest {

    @Test
    fun aRequestWithNoAccountAsksToPickOne() {
        val sut = authorizationRequest(null)
        val expected = AuthorizationRequest.Prompt.SELECT_ACCOUNT

        val actual = sut.prompt

        assertEquals(expected, actual)
    }

    @Test
    fun aRequestWithAnAccountAsksNothing() {
        val sut = authorizationRequest(GoogleAccount("user@example.com"))
        val expected = AuthorizationRequest.Prompt.NOT_SET

        val actual = sut.prompt

        assertEquals(expected, actual)
    }
}
