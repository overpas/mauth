package by.overpas.mauth.core.lock

import by.overpas.mauth.core.storage.SecureStorageFactory
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

private const val SERVICE_NAME = "by.overpas.mauth.lock"
private const val ENABLED_KEY = "enabled"

@Inject
@ContributesBinding(AppScope::class)
internal class SecureLockSettings(secureStorageFactory: SecureStorageFactory) : LockSettings {

    private val secureStorage = secureStorageFactory.create(SERVICE_NAME)

    override suspend fun isEnabled(): Result<Boolean> =
        secureStorage.read(ENABLED_KEY).map { value -> value.toBoolean() }

    override suspend fun setEnabled(isEnabled: Boolean): Result<Unit> =
        secureStorage.write(key = ENABLED_KEY, value = isEnabled.toString())
}
