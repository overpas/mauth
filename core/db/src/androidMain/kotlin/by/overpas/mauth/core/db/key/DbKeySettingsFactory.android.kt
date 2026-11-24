package by.overpas.mauth.core.db.key

import android.content.Context
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.preferences.core.PreferencesFileSerializer
import androidx.datastore.tink.AeadSerializer
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import com.russhwolf.settings.ExperimentalSettingsApi
import com.russhwolf.settings.ExperimentalSettingsImplementation
import com.russhwolf.settings.coroutines.SuspendSettings
import com.russhwolf.settings.datastore.DataStoreSettings
import dev.zacsweers.metro.Inject

private const val KEYSET_NAME = "mauth_db_keyset"
private const val KEYSET_PREFS_NAME = "mauth_db_keyset_prefs"
private const val KEY_TEMPLATE = "AES256_GCM"
private const val MASTER_KEY_URI = "android-keystore://mauth_db_master_key"
private const val DATA_STORE_FILE = "datastore/mauth_db_key.preferences_pb"

@Inject
@OptIn(ExperimentalSettingsApi::class, ExperimentalSettingsImplementation::class)
internal class DbKeySettingsFactory(private val context: Context) {

    fun create(): SuspendSettings {
        val dataStore = DataStoreFactory.create(
            serializer = AeadSerializer(aead(), PreferencesFileSerializer),
            produceFile = { context.filesDir.resolve(DATA_STORE_FILE) },
        )
        return DataStoreSettings(dataStore)
    }

    private fun aead(): Aead {
        AeadConfig.register()
        return AndroidKeysetManager.Builder()
            .withSharedPref(context, KEYSET_NAME, KEYSET_PREFS_NAME)
            .withKeyTemplate(KeyTemplates.get(KEY_TEMPLATE))
            .withMasterKeyUri(MASTER_KEY_URI)
            .build()
            .keysetHandle
            .getPrimitive(RegistryConfiguration.get(), Aead::class.java)
    }
}
