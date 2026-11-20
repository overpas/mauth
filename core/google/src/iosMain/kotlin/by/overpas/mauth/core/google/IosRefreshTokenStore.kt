package by.overpas.mauth.core.google

import by.overpas.mauth.core.arch.di.IoDispatcher
import by.overpas.mauth.core.google.oauth.RefreshTokenStore
import com.russhwolf.settings.ExperimentalSettingsApi
import com.russhwolf.settings.ExperimentalSettingsImplementation
import com.russhwolf.settings.KeychainSettings
import dev.zacsweers.metro.Inject
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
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
internal class IosRefreshTokenStore(@IoDispatcher private val ioDispatcher: CoroutineDispatcher) :
    RefreshTokenStore {

    private val settings by lazy {
        KeychainSettings(
            kSecAttrService to CFBridgingRetain(KEYCHAIN_SERVICE),
            kSecAttrAccessible to kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly,
        )
    }

    override suspend fun read(): Result<String?> =
        withContext(ioDispatcher) { Result.success(settings.getStringOrNull(REFRESH_TOKEN_KEY)) }

    override suspend fun write(token: String): Result<Unit> =
        withContext(ioDispatcher) {
            settings.putString(REFRESH_TOKEN_KEY, token)
            Result.success(Unit)
        }

    override suspend fun clear(): Result<Unit> =
        withContext(ioDispatcher) {
            settings.remove(REFRESH_TOKEN_KEY)
            Result.success(Unit)
        }
}
