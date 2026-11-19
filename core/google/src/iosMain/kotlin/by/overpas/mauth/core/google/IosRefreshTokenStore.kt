package by.overpas.mauth.core.google

import by.overpas.mauth.core.google.oauth.RefreshTokenStore
import com.russhwolf.settings.ExperimentalSettingsApi
import com.russhwolf.settings.ExperimentalSettingsImplementation
import com.russhwolf.settings.KeychainSettings
import dev.zacsweers.metro.Inject
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.CFBridgingRetain
import platform.Security.kSecAttrAccessible
import platform.Security.kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly
import platform.Security.kSecAttrService

private const val KEYCHAIN_SERVICE = "by.overpas.mauth.google"
private const val REFRESH_TOKEN_KEY = "google_refresh_token"

@Inject
@OptIn(
    ExperimentalForeignApi::class,
    ExperimentalSettingsApi::class,
    ExperimentalSettingsImplementation::class,
)
internal class IosRefreshTokenStore : RefreshTokenStore {

    private val settings = KeychainSettings(
        kSecAttrService to CFBridgingRetain(KEYCHAIN_SERVICE),
        kSecAttrAccessible to kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly,
    )

    override fun read(): Result<String?> =
        Result.success(settings.getStringOrNull(REFRESH_TOKEN_KEY))

    override fun write(token: String): Result<Unit> {
        settings.putString(REFRESH_TOKEN_KEY, token)
        return Result.success(Unit)
    }

    override fun clear(): Result<Unit> {
        settings.remove(REFRESH_TOKEN_KEY)
        return Result.success(Unit)
    }
}
