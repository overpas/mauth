package by.overpas.mauth.core.storage

import android.content.Context
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.preferences.core.PreferencesFileSerializer
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.tink.AeadSerializer
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

private const val KEY_TEMPLATE = "AES256_GCM"

internal class DataStoreSecureStorage(
    private val context: Context,
    private val serviceName: String,
    private val ioDispatcher: CoroutineDispatcher,
) : SecureStorage {

    private val dataStore by lazy {
        DataStoreFactory.create(
            serializer = AeadSerializer(aead(), PreferencesFileSerializer),
            produceFile = {
                context.filesDir.resolve("datastore/${serviceName}_key.preferences_pb")
            },
        )
    }

    override suspend fun read(key: String): Result<String?> =
        withContext(ioDispatcher) {
            Result.success(dataStore.data.first()[stringPreferencesKey(key)])
        }

    override suspend fun write(
        key: String,
        value: String,
    ): Result<Unit> =
        withContext(ioDispatcher) {
            dataStore.edit { preferences -> preferences[stringPreferencesKey(key)] = value }
            Result.success(Unit)
        }

    override suspend fun remove(key: String): Result<Unit> =
        withContext(ioDispatcher) {
            dataStore.edit { preferences -> preferences.remove(stringPreferencesKey(key)) }
            Result.success(Unit)
        }

    private fun aead(): Aead {
        AeadConfig.register()
        return AndroidKeysetManager.Builder()
            .withSharedPref(context, "${serviceName}_keyset", "${serviceName}_keyset_prefs")
            .withKeyTemplate(KeyTemplates.get(KEY_TEMPLATE))
            .withMasterKeyUri("android-keystore://${serviceName}_master_key")
            .build()
            .keysetHandle
            .getPrimitive(RegistryConfiguration.get(), Aead::class.java)
    }
}
