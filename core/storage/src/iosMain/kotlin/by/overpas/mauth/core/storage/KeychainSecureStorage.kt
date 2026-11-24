package by.overpas.mauth.core.storage

import com.russhwolf.settings.ExperimentalSettingsApi
import com.russhwolf.settings.ExperimentalSettingsImplementation
import com.russhwolf.settings.KeychainSettings
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import platform.Foundation.CFBridgingRetain
import platform.Security.kSecAttrAccessible
import platform.Security.kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly
import platform.Security.kSecAttrService

@OptIn(
    ExperimentalForeignApi::class,
    ExperimentalSettingsApi::class,
    ExperimentalSettingsImplementation::class,
)
internal class KeychainSecureStorage(
    serviceName: String,
    private val ioDispatcher: CoroutineDispatcher,
) : SecureStorage {

    private val settings by lazy {
        KeychainSettings(
            kSecAttrService to CFBridgingRetain(serviceName),
            kSecAttrAccessible to kSecAttrAccessibleAfterFirstUnlockThisDeviceOnly,
        )
    }

    override suspend fun read(key: String): Result<String?> =
        withContext(ioDispatcher) { Result.success(settings.getStringOrNull(key)) }

    override suspend fun write(
        key: String,
        value: String,
    ): Result<Unit> =
        withContext(ioDispatcher) { Result.success(settings.putString(key, value)) }

    override suspend fun remove(key: String): Result<Unit> =
        withContext(ioDispatcher) { Result.success(settings.remove(key)) }
}
