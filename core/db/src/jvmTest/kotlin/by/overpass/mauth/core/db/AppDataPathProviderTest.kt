package by.overpass.mauth.core.db

import java.util.Properties
import kotlin.test.Test
import kotlin.test.assertEquals

class AppDataPathProviderTest {

    @Test
    fun testWindowsAppDataPath() {
        val properties = Properties()
        properties.setProperty("os.name", "Windows 10")
        properties.setProperty("user.home", "home")
        val expected = "home\\AppData\\Local\\mAuth"

        val actual = AppDataPathProvider(properties).invoke()

        assertEquals(actual, expected)
    }

    @Test
    fun testMacosAppDataPath() {
        val properties = Properties()
        properties.setProperty("os.name", "Mac OS X")
        properties.setProperty("user.name", "username")
        val expected = "/Users/username/Library/Application Support/mAuth"

        val actual = AppDataPathProvider(properties).invoke()

        assertEquals(actual, expected)
    }

    @Test
    fun testDefaultAppDataPath() {
        val properties = Properties()
        properties.setProperty("os.name", "Ubuntu 20.04")
        properties.setProperty("user.home", "home")
        val expected = "home/.m_auth"

        val actual = AppDataPathProvider(properties).invoke()

        assertEquals(actual, expected)
    }
}
