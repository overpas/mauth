package by.overpas.mauth.core.lock

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

internal class LockSettingsTest {

    @Test
    fun `a stored true reads as enabled`() =
        runTest {
            val sut = SecureLockSettings { FakeSecureStorage(mutableMapOf("enabled" to "true")) }
            val expected = Result.success(true)

            val actual = sut.isEnabled()

            assertEquals(expected, actual)
        }

    @Test
    fun `an empty storage reads as disabled`() =
        runTest {
            val sut = SecureLockSettings { FakeSecureStorage() }
            val expected = Result.success(false)

            val actual = sut.isEnabled()

            assertEquals(expected, actual)
        }

    @Test
    fun `a failed read is a failure`() =
        runTest {
            val failure = IllegalStateException("storage failed")
            val sut = SecureLockSettings { FakeSecureStorage(readFailure = failure) }
            val expected = Result.failure<Boolean>(failure)

            val actual = sut.isEnabled()

            assertEquals(expected, actual)
        }

    @Test
    fun `the flag is written under its key in the storage of the lock`() =
        runTest {
            val values = mutableMapOf("other" to "kept")
            val serviceNames = mutableListOf<String>()
            val sut = SecureLockSettings { serviceName ->
                serviceNames.add(serviceName)
                FakeSecureStorage(values)
            }
            val expected = mapOf("other" to "kept", "enabled" to "true") to
                listOf("by.overpas.mauth.lock")

            sut.setEnabled(true)
            val actual = values.toMap() to serviceNames

            assertEquals(expected, actual)
        }
}
