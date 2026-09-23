package by.overpas.mauth.core.db

import java.util.Properties
import kotlin.test.Test
import kotlin.test.assertEquals

class AppDataPathProviderTest {

    @Test
    fun `windows app data path`() {
        val properties = Properties()
        properties.setProperty("os.name", "Windows 10")
        properties.setProperty("user.home", "home")
        val expected = """home\AppData\Local\mAuth"""
        val sut = AppDataPathProvider(properties)

        val actual = sut.invoke()

        assertEquals(actual, expected)
    }

    @Test
    fun `macos app data path`() {
        val properties = Properties()
        properties.setProperty("os.name", "Mac OS X")
        properties.setProperty("user.name", "username")
        val expected = "/Users/username/Library/Application Support/mAuth"
        val sut = AppDataPathProvider(properties)

        val actual = sut.invoke()

        assertEquals(actual, expected)
    }

    @Test
    fun `default app data path`() {
        val properties = Properties()
        properties.setProperty("os.name", "Ubuntu 20.04")
        properties.setProperty("user.home", "home")
        val expected = "home/.m_auth"
        val sut = AppDataPathProvider(properties)

        val actual = sut.invoke()

        assertEquals(actual, expected)
    }
}
