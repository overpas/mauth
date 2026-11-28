package by.overpas.mauth.core.storage

import kotlin.test.Test
import kotlin.test.assertNotSame
import kotlin.test.assertSame

internal class CachingSecureStorageFactoryTest {

    @Test
    fun `the same name gives the same storage`() {
        val sut = CachingSecureStorageFactory { StubSecureStorage() }
        val expected = sut.create("first")

        val actual = sut.create("first")

        assertSame(expected, actual)
    }

    @Test
    fun `another name gives another storage`() {
        val sut = CachingSecureStorageFactory { StubSecureStorage() }
        val first = sut.create("first")

        val second = sut.create("second")

        assertNotSame(first, second)
    }

    @Test
    fun `two callers that ask for a name at the same time get the same storage`() {
        val otherCallers = ArrayDeque(listOf("first"))
        val others = mutableListOf<SecureStorage>()
        lateinit var sut: SecureStorageFactory
        sut = CachingSecureStorageFactory {
            otherCallers.removeFirstOrNull()?.let { name -> others.add(sut.create(name)) }
            StubSecureStorage()
        }

        val actual = sut.create("first")
        val expected = others.single()

        assertSame(expected, actual)
    }
}
