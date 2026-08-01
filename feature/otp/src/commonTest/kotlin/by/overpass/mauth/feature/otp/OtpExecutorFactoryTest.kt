package by.overpass.mauth.feature.otp

import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.DefaultAsserter.assertTrue
import kotlin.test.Test

class OtpExecutorFactoryTest {

    private val testDispatcher = StandardTestDispatcher()

    private val otpExecutorFactory = OtpExecutorFactory(testDispatcher, testDispatcher, emptyMap())

    @Test
    fun testExecutorCreatedSuccessfully() {
        otpExecutorFactory()

        assertTrue("executor created without exceptions", true)
    }
}
