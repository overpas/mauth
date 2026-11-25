package by.overpas.mauth.core.google.signin.oauth

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

internal class SecureRefreshTokenStoreTest {

    private val values = mutableMapOf("other" to "kept")

    private val sut = SecureRefreshTokenStore(
        secureStorageFactory = { serviceName ->
            values["service"] = serviceName
            FakeSecureStorage(values)
        },
    )

    @Test
    fun `the token is read under its key`() =
        runTest {
            values["refresh_token"] = "r1"
            val expected = Result.success("r1")

            val actual = sut.read()

            assertEquals(expected, actual)
        }

    @Test
    fun `the token is written under its key in the storage of the Google account`() =
        runTest {
            val expected = mapOf(
                "other" to "kept",
                "service" to "by.overpas.mauth.google",
                "refresh_token" to "r2",
            )

            sut.write("r2")
            val actual = values.toMap()

            assertEquals(expected, actual)
        }

    @Test
    fun `only the token is cleared`() =
        runTest {
            values["refresh_token"] = "r1"
            val expected = mapOf("other" to "kept", "service" to "by.overpas.mauth.google")

            sut.clear()
            val actual = values.toMap()

            assertEquals(expected, actual)
        }
}
